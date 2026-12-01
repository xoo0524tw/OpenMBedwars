package de.marcely.bedwars.gui.item.handler;

import de.marcely.bedwars.util.collection.WeakMetadataStore.Key;
import de.marcely.bedwars.api.arena.Arena;
import de.marcely.bedwars.api.arena.ArenaStatus;
import de.marcely.bedwars.api.arena.RegenerationType;
import de.marcely.bedwars.api.arena.Team;
import de.marcely.bedwars.api.event.player.PlayerOpenUIEvent;
import de.marcely.bedwars.api.event.player.PlayerQuitArenaEvent;
import de.marcely.bedwars.api.event.player.PlayerTeamChangeEvent;
import de.marcely.bedwars.api.event.player.PlayerOpenUIEvent.UIType;
import de.marcely.bedwars.api.game.lobby.LobbyItem;
import de.marcely.bedwars.api.game.lobby.LobbyItemHandlerType;
import de.marcely.bedwars.tools.ItemBuilder;
import de.marcely.bedwars.tools.gui.CenterFormat;
import de.marcely.bedwars.tools.gui.GUI;
import de.marcely.bedwars.tools.gui.type.ChestGUI;
import java.util.List;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.inventory.ItemStack;
import de.marcely.bedwars.MBedwars;
import de.marcely.bedwars.compat.BukkitUtil;
import de.marcely.bedwars.config.ConfigValue;
import de.marcely.bedwars.config.Sounds;
import de.marcely.bedwars.core.Service;
import de.marcely.bedwars.hook.placeholder.PlaceholderReplacer;
import de.marcely.bedwars.message.Message;
import de.marcely.bedwars.message.Messages;
import de.marcely.bedwars.util.Util;

public final class SelectTeamItemHandler extends DefaultLobbyItemHandler implements Listener {
   public SelectTeamItemHandler() {
      super(LobbyItemHandlerType.SELECT_TEAM);
      Bukkit.getPluginManager().registerEvents(this, MBedwars.instance);
   }

   @Override
   public void handleUse(Player var1, Arena var2, LobbyItem var3) {
      Sounds.LOBBY_SELECTTEAM_OPEN.play(var1);
      this.openTeamSelector((de.marcely.bedwars.arena.Arena)var2.getNative(), var1);
   }

   @Override
   public boolean isVisible(Player var1, Arena var2, LobbyItem var3) {
      de.marcely.bedwars.arena.Arena var4 = (de.marcely.bedwars.arena.Arena)var2.getNative();
      return var4.getRegenerationType() != RegenerationType.VOTING;
   }

   @EventHandler
   public void onPlayerTeamChange(PlayerTeamChangeEvent var1) {
      if (var1.getOldTeam() != var1.getNewTeam()) {
         GUI var2 = (GUI)Service.weakMetadataStore.get(var1.getPlayer(), Key.OPEN_GUI);
         if (var2 instanceof SelectTeamItemHandler.SelectTeamGUI) {
            var1.getPlayer().closeInventory();
         }

         this.refreshOpenGUIs((de.marcely.bedwars.arena.Arena)var1.getArena().getNative());
      }
   }

   @EventHandler
   public void onPlayerQuitArena(PlayerQuitArenaEvent var1) {
      this.refreshOpenGUIs((de.marcely.bedwars.arena.Arena)var1.getArena().getNative());
   }

   private void openTeamSelector(de.marcely.bedwars.arena.Arena var1, Player var2) {
      ItemStack var3 = var2.getItemInHand();
      if (var3 != null && var3.hasItemMeta()) {
         Service.asyncSpontaneousProcessor.supplyAsync(() -> new SelectTeamItemHandler.SelectTeamGUI(var2, var1).populate(), var2x -> {
            if (var1.getStatus() == ArenaStatus.LOBBY && var1.getPlayersHandler().contains(var2)) {
               if (BukkitUtil.hasRegisteredListeners(PlayerOpenUIEvent.getHandlerList())) {
                  PlayerOpenUIEvent var3x = new PlayerOpenUIEvent(var2, var2x, UIType.LOBBY_SELECT_TEAM);
                  Bukkit.getPluginManager().callEvent(var3x);
                  if (var3x.isCancelled()) {
                     return;
                  }
               }

               var2x.open(var2);
            }
         });
      }
   }

   private void refreshOpenGUIs(de.marcely.bedwars.arena.Arena var1) {
      for (Player var3 : var1.getPlayersHandler().getAll()) {
         GUI var4 = (GUI)Service.weakMetadataStore.get(var3, Key.OPEN_GUI);
         if (var4 instanceof SelectTeamItemHandler.SelectTeamGUI) {
            this.openTeamSelector(var1, var3);
         }
      }
   }

   public static final class SelectTeamGUI extends ChestGUI {
      private final Player player;
      private final de.marcely.bedwars.arena.Arena arena;

      public SelectTeamGUI(Player var1, de.marcely.bedwars.arena.Arena var2) {
         super(1, Message.of(Messages.GUI_SelectTeam_Title).done(var1));
         this.player = var1;
         this.arena = var2;
      }

      public SelectTeamItemHandler.SelectTeamGUI populate() {
         Team[] var1 = (Team[])Util.sortByOrder(this.arena.getTeamsHandler().getEnabledTeams(), ConfigValue.gui_selectteam_sortation, Team.class);

         for (Team var5 : var1) {
            List<Player> var6 = this.arena.getPlayersHandler().getPlayersInTeam(var5);
            ItemBuilder var7 = ItemBuilder.of(ConfigValue.gui_selectteam_teammaterial)
               .cloned()
               .name(var5.getBungeeChatColor() + var5.getDisplayName(this.player))
               .dye(var5)
               .hideAttributes();

            for (String var10 : var6.isEmpty() ? ConfigValue.gui_selectteam_teammaterial_lore_empty : ConfigValue.gui_selectteam_teammaterial_lore) {
               Message var11 = Message.ofString(var10)
                  .withPlaceholder("players", "" + var6.size())
                  .withPlaceholder("allplayers", "" + this.arena.getPlayersCount())
                  .withPlaceholder("maxplayers", "" + this.arena.getMaxPlayers())
                  .withPlaceholder("maxplayersperteam", "" + this.arena.getPlayersPerTeam())
                  .withPlaceholder("teams", "" + var1.length);
               if (var10.contains("{eachplayer}")) {
                  for (Player var13 : var6) {
                     String var14 = PlaceholderReplacer.of(ConfigValue.gui_selectteam_teammaterial_lore_eachplayer)
                        .set("name", () -> BukkitUtil.getPlayerDisplayName(var13))
                        .done();
                     var11.withPlaceholder("eachplayer", var14);
                     var7.addLore(var11.done(this.player, false));
                  }

                  var11.free();
               } else {
                  var7.addLore(var11.done(this.player));
               }
            }

            if (this.arena.getPlayersHandler().getTeam(this.player) != null && this.arena.getPlayersHandler().getTeam(this.player) == var5) {
               var7.glowing();
            }

            this.addItem(var7.build(), (var2, var3, var4) -> this.toggleTeam(var5));
         }

         if (ConfigValue.gui_selectteam_centered) {
            this.formatAnyRow(CenterFormat.CENTRALIZED_EVEN);
         }

         this.fillSpace(ItemBuilder.of(ConfigValue.gui_selectteam_backgroundmaterial).cloned().emptyName().build());
         return this;
      }

      private void toggleTeam(Team var1) {
         if (this.arena.getPlayersHandler().getTeam(this.player) == var1) {
            this.arena.getPlayersHandler().leaveTeam(this.player);
         } else {
            this.arena.getPlayersHandler().selectTeam(this.player, var1);
         }
      }
   }
}
