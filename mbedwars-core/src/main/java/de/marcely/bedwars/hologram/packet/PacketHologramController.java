package de.marcely.bedwars.hologram.packet;

import de.marcely.bedwars.api.world.hologram.HologramController;
import de.marcely.bedwars.api.world.hologram.HologramControllerType;
import de.marcely.bedwars.libraries.com.google.gson.JsonObject;
import lombok.Generated;
import org.bukkit.entity.Player;

public abstract class PacketHologramController implements HologramController {
   private PacketHologram hologram;

   protected PacketHologramController() {
   }

   public abstract HologramControllerType getType();

   public abstract void handleInteract(Player var1);

   public abstract void applyProperties();

   public abstract void serialize(JsonObject var1);

   public abstract void deserialize(JsonObject var1);

   public void setHologram(PacketHologram var1) {
      this.hologram = var1;
   }

   public void onRemove() {
   }

   public boolean isActive() {
      return this.hologram.getControllerImpl() == this;
   }

   @Generated
   public PacketHologram getHologramImpl() {
      return this.hologram;
   }

   @Override
   public de.marcely.bedwars.api.world.hologram.HologramEntity getHologram() {
      return this.getHologramImpl();
   }
}
