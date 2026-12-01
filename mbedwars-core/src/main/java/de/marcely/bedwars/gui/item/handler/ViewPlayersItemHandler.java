package de.marcely.bedwars.gui.item.handler;

import de.marcely.bedwars.api.arena.Team;
import de.marcely.bedwars.api.event.player.PlayerOpenUIEvent;
import de.marcely.bedwars.api.event.player.PlayerOpenUIEvent.UIType;
import de.marcely.bedwars.api.game.spectator.SpectateReason;
import de.marcely.bedwars.api.game.spectator.Spectator;
import de.marcely.bedwars.api.game.spectator.SpectatorItem;
import de.marcely.bedwars.api.game.spectator.SpectatorItemHandlerType;
import de.marcely.bedwars.tools.ItemBuilder;
import de.marcely.bedwars.tools.gui.CenterFormat;
import de.marcely.bedwars.tools.gui.type.ChestGUI;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import de.marcely.bedwars.arena.Arena;
import de.marcely.bedwars.compat.BukkitUtil;
import de.marcely.bedwars.compat.material.ItemStackUtil;
import de.marcely.bedwars.config.ConfigValue;
import de.marcely.bedwars.config.Sounds;
import de.marcely.bedwars.core.Service;
import de.marcely.bedwars.message.Message;
import de.marcely.bedwars.message.Messages;

public final class ViewPlayersItemHandler extends DefaultSpectatorItemHandler {
   public ViewPlayersItemHandler() {
      super(SpectatorItemHandlerType.VIEW_PLAYERS);
   }

   @Override
   public void handleUse(Spectator var1, SpectatorItem var2) {
      Player var3 = var1.getPlayer();
      Arena var4 = (Arena)var1.getArena().getNative();
      Service.asyncSpontaneousProcessor.supplyAsync(() -> {
         ChestGUI var4x = new ChestGUI(1, Message.of(Messages.GUI_Spectator_Teleporter).done(var3));

         for (Team var6 : var4.getTeamsHandler().getEnabledTeams()) {
            for (Player var9 : var4.getPlayersHandler().getPlayersInTeam(var6)) {
               ItemStack var10 = ItemBuilder.of(ItemStackUtil.createPlayerHead(var9, 1)).name(var6.getBungeeChatColor() + BukkitUtil.getPlayerDisplayName(var9)).build();
               var4x.addItem(var10, (var4xx, var5, var6x) -> this.teleportToPlayer(var4, var1, var9));
            }
         }

         if (ConfigValue.gui_spectatortp_centered) {
            var4x.formatAnyRow(CenterFormat.CENTRALIZED_EVEN);
         }

         var4x.fillSpace(ItemBuilder.of(ConfigValue.gui_spectatortp_backgroundmaterial).cloned().emptyName().build());
         return var4x;
      }, var2x -> {
         if (var1.isPresent()) {
            if (BukkitUtil.hasRegisteredListeners(PlayerOpenUIEvent.getHandlerList())) {
               PlayerOpenUIEvent var3x = new PlayerOpenUIEvent(var3, var2x, UIType.SPECTATOR_VIEW_PLAYERS);
               Bukkit.getPluginManager().callEvent(var3x);
               if (var3x.isCancelled()) {
                  return;
               }
            }

            Sounds.SPECTATOR_TELEPORT_OPEN.play(var3);
            var2x.open(var3);
         }
      });
   }

   @Override
   public boolean isVisible(Spectator var1, SpectatorItem var2) {
      return var1.getReason() != SpectateReason.DEATH || ConfigValue.spectator_tp_gui_visible_on_death_spectate;
   }

   private void teleportToPlayer(Arena var1, Spectator var2, Player var3) {
      Player var4 = var2.getPlayer();
      if (var1.getPlayersHandler().contains(var3)) {
         if (Service.spectatorsContainer.isSpectating(var3)) {
            Message.of(Messages.Spectator_Teleporter_DeadPlayer).send(var4);
         } else {
            Team var5 = var1.getPlayersHandler().getTeam(var4);
            Team var6 = var1.getPlayersHandler().getTeam(var3);
            if (var5 != null && var5 == var6) {
               Message.of(Messages.Spectator_Teleporter_OnlyMembers).send(var4);
            } else {
               var1.teleport(var4, var3.getLocation());
               Sounds.SPECTATOR_TELEPORT_USE.play(var4);
            }
         }
      }
   }
}
