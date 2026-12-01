package de.marcely.bedwars.shop;

import de.marcely.bedwars.api.arena.ArenaStatus;
import de.marcely.bedwars.api.game.shop.ShopOpenCause;
import de.marcely.bedwars.api.world.hologram.HologramControllerType;
import de.marcely.bedwars.libraries.com.google.gson.JsonObject;
import org.bukkit.entity.Player;
import de.marcely.bedwars.arena.Arena;
import de.marcely.bedwars.config.ConfigValue;
import de.marcely.bedwars.core.Service;
import de.marcely.bedwars.hologram.packet.PacketHologramController;
import de.marcely.bedwars.message.Message;
import de.marcely.bedwars.message.Messages;

public final class DealerController extends PacketHologramController {
   @Override
   public HologramControllerType getType() {
      return HologramControllerType.DEALER;
   }

   @Override
   public void handleInteract(Player var1) {
      Arena var2 = Service.arenasContainer.getArenaByPlayer(var1);
      if (var2 != null && var2.getStatus() == ArenaStatus.RUNNING && !Service.spectatorsContainer.isSpectating(var1)) {
         Shop.open(var1, var2, ShopOpenCause.VILLAGER);
      } else {
         Message.of(Messages.Not_Ingame).send(var1);
      }
   }

   @Override
   public void applyProperties() {
      this.getHologramImpl().setDisplayName(ConfigValue.dealer_title);
   }

   @Override
   public void serialize(JsonObject var1) {
   }

   @Override
   public void deserialize(JsonObject var1) {
   }
}
