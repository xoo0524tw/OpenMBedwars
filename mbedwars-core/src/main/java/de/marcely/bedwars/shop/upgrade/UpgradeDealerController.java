package de.marcely.bedwars.shop.upgrade;

import de.marcely.bedwars.api.arena.ArenaStatus;
import de.marcely.bedwars.api.game.upgrade.UpgradeShopOpenCause;
import de.marcely.bedwars.api.world.hologram.HologramControllerType;
import de.marcely.bedwars.libraries.com.google.gson.JsonObject;
import org.bukkit.entity.Player;
import de.marcely.bedwars.arena.stats.PlayerRecord;
import de.marcely.bedwars.config.ConfigValue;
import de.marcely.bedwars.core.Service;
import de.marcely.bedwars.hologram.packet.PacketHologramController;
import de.marcely.bedwars.message.Message;
import de.marcely.bedwars.message.Messages;

public final class UpgradeDealerController extends PacketHologramController {
   @Override
   public HologramControllerType getType() {
      return HologramControllerType.UPGRADE_DEALER;
   }

   @Override
   public void handleInteract(Player var1) {
      PlayerRecord var2 = Service.arenasContainer.getPlayerRecord(var1);
      if (var2 == null || var2.getArena().getStatus() != ArenaStatus.RUNNING || Service.spectatorsContainer.isSpectating(var1)) {
         Message.of(Messages.Not_Ingame).send(var1);
      } else if (var2.getTeam() != null) {
         UpgradeShop.open(var1, var2.getArena(), var2.getTeam(), UpgradeShopOpenCause.UPGRADE_DEALER);
      }
   }

   @Override
   public void applyProperties() {
      this.getHologramImpl().setDisplayName(ConfigValue.upgradedealer_title);
   }

   @Override
   public void serialize(JsonObject var1) {
   }

   @Override
   public void deserialize(JsonObject var1) {
   }
}
