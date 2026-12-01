package de.marcely.bedwars.api.impl.world;

import de.marcely.bedwars.api.command.SubCommand;
import de.marcely.bedwars.api.world.block.BlockType;
import de.marcely.bedwars.api.world.block.RankingSkullBlock;
import de.marcely.bedwars.libraries.com.google.gson.JsonObject;
import de.marcely.bedwars.tools.Either;
import de.marcely.bedwars.tools.Skin;
import lombok.Generated;
import org.bukkit.block.Block;
import org.bukkit.block.Skull;
import org.bukkit.entity.Player;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import de.marcely.bedwars.arena.stats.PlayerStats;
import de.marcely.bedwars.arena.stats.RankingCalculator;
import de.marcely.bedwars.compat.Version;
import de.marcely.bedwars.config.SkullTexture;
import de.marcely.bedwars.core.Service;
import de.marcely.bedwars.util.BlockUtil;

public final class ImplRankingSkullBlock extends ImplSpecialBlock implements RankingSkullBlock {
   private int place = 2;

   public ImplRankingSkullBlock(ImplWorldStorage var1, int var2, short var3, int var4) {
      super(var1, var2, var3, var4);
   }

   public BlockType getType() {
      return BlockType.RANKING_SKULL;
   }

   public void setPlace(int var1) {
      this.place = Math.max(1, Math.min(10, var1));
   }

   public void update() {
      this.asBukkitAsync(this::updateSkullBlock);
   }

   private void updateSkullBlock(Block var1) {
      if (!BlockUtil.isPlayerHead(var1)) {
         this.remove();
      } else {
         Skull var2 = (Skull)var1.getState();
         PlayerStats var3 = RankingCalculator.TOP_STATS[this.place - 1];
         if (var3 == null) {
            SkullTexture.DARK_QUESTIONMARK.applyToBlock(var2);
            var2.update(true, false);
         } else {
            Service.skinFetcher.fetchAsync(Either.left(var3.getPlayerUUID()), var2x -> {
               if (var2x.isPresent()) {
                  Version.getHandler().setSkullTexture(var2, ((Skin)var2x.get()).getTexture(), var3.getPlayerUUID());
               } else {
                  SkullTexture.IRON_STEVE.applyToBlock(var2);
               }

               var2.update(true, false);
            });
         }
      }
   }

   public void onInteract(Player var1, PlayerInteractEvent var2) {
      if (var2.getAction() == Action.RIGHT_CLICK_BLOCK) {
         PlayerStats var3 = RankingCalculator.TOP_STATS[this.place - 1];
         String var4 = RankingCalculator.TOP_NAMES[this.place - 1];
         if (var3 != null) {
            SubCommand var5 = Service.baseCommandExecutor.getCommandsCollection().getCommand("stats");
            if (var5 != null && var4 != null) {
               var5.getHandler().onFire(var1, "/mbedwars stats [player]", new String[]{var4});
            }
         }
      }
   }

   @Override
   public void deserializeData(JsonObject var1) {
      this.setPlace(var1.get("place").getAsInt());
   }

   @Override
   public void serializeData(JsonObject var1) {
      var1.addProperty("place", this.place);
   }

   @Generated
   public int getPlace() {
      return this.place;
   }
}
