package de.marcely.bedwars.shop.upgrade.handler;

import de.marcely.bedwars.api.event.player.PlayerUseSpecialItemEvent;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import de.marcely.bedwars.MBedwars;
import de.marcely.bedwars.arena.Arena;
import de.marcely.bedwars.config.ConfigValue;
import de.marcely.bedwars.message.Message;
import de.marcely.bedwars.message.Messages;
import de.marcely.bedwars.specialitem.DefaultSpecialItemUseSession;

public final class MagicMilkHandler extends DefaultSpecialItemUseSession {
   public final Arena arena;
   public final Player player;

   public MagicMilkHandler(PlayerUseSpecialItemEvent var1) {
      super(var1);
      this.arena = (Arena)var1.getArena().getNative();
      this.player = var1.getPlayer();
   }

   @Override
   public void handleUse(PlayerUseSpecialItemEvent var1) {
      this.takeItem();
      Message.of(Messages.MagicMilk_Use).withPlaceholder("time", ConfigValue.magic_milk_duration).send(this.player);
      this.arena.addPlayerTrapBypass(this.player, this.arena.isPlayerTrapBypassKeepOnDeath(this.player));
      Bukkit.getScheduler().runTaskLater(MBedwars.instance, this::stop, 20L * ConfigValue.magic_milk_duration);
   }

   @Override
   public void handleStop() {
      if (!this.arena.isPlayerTrapBypassKeepOnDeath(this.player)) {
         this.arena.removePlayerTrapBypass(this.player);
      }
   }
}
