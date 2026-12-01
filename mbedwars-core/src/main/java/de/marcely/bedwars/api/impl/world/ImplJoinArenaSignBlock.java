package de.marcely.bedwars.api.impl.world;

import de.marcely.bedwars.api.arena.AddPlayerCause;
import de.marcely.bedwars.api.remote.RemoteArena;
import de.marcely.bedwars.api.world.block.BlockType;
import de.marcely.bedwars.api.world.block.JoinArenaSignBlock;
import de.marcely.bedwars.libraries.com.google.gson.JsonObject;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.CommandSenderWrapper;
import de.marcely.bedwars.tools.Validate;
import java.time.Duration;
import java.util.EnumSet;
import java.util.Set;
import lombok.Generated;
import org.bukkit.DyeColor;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.Sign;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import de.marcely.bedwars.config.ConfigValue;
import de.marcely.bedwars.core.Service;
import de.marcely.bedwars.hook.placeholder.PlaceholderReplacer;
import de.marcely.bedwars.util.BlockUtil;
import de.marcely.bedwars.util.StringUtil;

public final class ImplJoinArenaSignBlock extends ImplSpecialBlock implements JoinArenaSignBlock {
   public static final Set<de.marcely.bedwars.event.ArenaUpdateListener.UpdateType> SUBSCRIBED_UPDATES = EnumSet.of(
      de.marcely.bedwars.event.ArenaUpdateListener.UpdateType.STATUS,
      de.marcely.bedwars.event.ArenaUpdateListener.UpdateType.ADD,
      de.marcely.bedwars.event.ArenaUpdateListener.UpdateType.REMOVE,
      de.marcely.bedwars.event.ArenaUpdateListener.UpdateType.PLAYER_ADD,
      de.marcely.bedwars.event.ArenaUpdateListener.UpdateType.PLAYER_REMOVE,
      de.marcely.bedwars.event.ArenaUpdateListener.UpdateType.TEAMS_CHANGE,
      de.marcely.bedwars.event.ArenaUpdateListener.UpdateType.RENAME
   );
   private String arenaName = "%UNDEFINED";
   private boolean dynamicQuery = false;
   private ImplJoinArenaSignBlock.CachedArenaEntry cachedArena;

   public ImplJoinArenaSignBlock(ImplWorldStorage var1, int var2, short var3, int var4) {
      super(var1, var2, var3, var4);
   }

   public BlockType getType() {
      return BlockType.JOIN_ARENA_SIGN;
   }

   public void setArenaName(String var1) {
      Validate.notNull(var1, "name");
      this.arenaName = var1;
      this.dynamicQuery = var1.charAt(0) == '%' && var1.chars().filter(var0 -> var0 == 37).count() >= 2L;
   }

   public void update() {
      this.asBukkitAsync(this::updateSignBlock);
   }

   private void updateSignBlock(Block var1) {
      if (!BlockUtil.isSign(var1)) {
         this.remove();
      } else {
         RemoteArena var2 = this.getArena();
         if (var2 != null) {
            Sign var3 = (Sign)var1.getState();
            Block var4 = BlockUtil.getAttachedBlock(var1);
            String[] var5 = formatSignLines(var2, null);

            for (int var6 = 0; var6 <= 3; var6++) {
               var3.setLine(var6, var5[var6]);
            }

            if (ConfigValue.signblock_enabled) {
               var4.setType(Material.STONE);
            }

            var3.update();
            if (ConfigValue.signblock_enabled) {
               ConfigValue.signblock_material.place(var4, false);
               DyeColor var7 = DyeColor.WHITE;
               switch (var2.getStatus()) {
                  case STOPPED:
                  case END_LOBBY:
                     var7 = ConfigValue.signblock_color_stopped;
                     break;
                  case LOBBY:
                     var7 = ConfigValue.signblock_color_lobby;
                     break;
                  case RUNNING:
                     var7 = ConfigValue.signblock_color_running;
                     break;
                  case RESETTING:
                     var7 = ConfigValue.signblock_color_reseting;
               }

               BlockUtil.dyeBlock(var4, var7);
            }
         }
      }
   }

   public void onInteract(Player var1, PlayerInteractEvent var2) {
      if (var2.getAction() == Action.RIGHT_CLICK_BLOCK) {
         Service.joinManager.joinByQuery(CommandSenderWrapper.wrap(var1), this.arenaName, AddPlayerCause.SIGN);
      }
   }

   @Override
   public void deserializeData(JsonObject var1) {
      this.arenaName = var1.get("arena-name").getAsString();
   }

   @Override
   public void serializeData(JsonObject var1) {
      var1.addProperty("arena-name", this.arenaName);
   }

   @Nullable
   public RemoteArena getArena() {
      if (this.dynamicQuery) {
         return Service.arenasContainer.resolveRemoteArena(this.arenaName);
      }

      if (this.cachedArena != null && !this.cachedArena.isExpired()) {
         return this.cachedArena.arena;
      }

      RemoteArena var1 = Service.arenasContainer.resolveRemoteArena(this.arenaName);
      this.cachedArena = new ImplJoinArenaSignBlock.CachedArenaEntry(var1);
      return var1;
   }

   public void invalidateArenaCache() {
      this.cachedArena = null;
   }

   private static String[] formatSignLines(RemoteArena var0, @Nullable CommandSender var1) {
      String[] var2 = new String[]{ConfigValue.sign_line1, ConfigValue.sign_line2, ConfigValue.sign_line3, ConfigValue.sign_line4};

      for (int var3 = 0; var3 <= 3; var3++) {
         var2[var3] = PlaceholderReplacer.of(var2[var3])
            .set("arena", var0::getDisplayName)
            .set("players", () -> StringUtil.formatNumber(var0.getPlayersCount()))
            .set("maxplayers", () -> StringUtil.formatNumber(var0.getMaxPlayers()))
            .set("status", () -> var0.getStatus().getSignName(var1))
            .set("teams", () -> StringUtil.formatNumber(var0.getEnabledTeams().size()))
            .set("teamsize", () -> StringUtil.formatNumber(var0.getPlayersPerTeam()))
            .done();
      }

      return var2;
   }

   @Generated
   public String getArenaName() {
      return this.arenaName;
   }

   public static final class CachedArenaEntry {
      private static final long CACHE_TTL_MS = Duration.ofMinutes(1L).toMillis();
      @Nullable
      private final RemoteArena arena;
      private final long createdAt = System.currentTimeMillis();

      public boolean isExpired() {
         return System.currentTimeMillis() - this.createdAt > CACHE_TTL_MS;
      }

      @Generated
      public CachedArenaEntry(@Nullable RemoteArena var1) {
         this.arena = var1;
      }
   }
}
