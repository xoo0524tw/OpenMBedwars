package de.marcely.bedwars.hologram.packet;

import de.marcely.bedwars.api.world.hologram.HologramSkinType;
import java.util.function.Supplier;
import org.bukkit.Location;
import de.marcely.bedwars.hologram.Hologram;
import de.marcely.bedwars.hologram.HologramParameters;
import de.marcely.bedwars.hologram.StatsHologram;
import de.marcely.bedwars.hologram.entity.ArmorStand;
import de.marcely.bedwars.hologram.entity.ArmorStandParameters;
import de.marcely.bedwars.hologram.entity.LivingEntity;
import de.marcely.bedwars.hologram.entity.LivingEntityParameters;
import de.marcely.bedwars.hologram.entity.NPC;
import de.marcely.bedwars.hologram.entity.NPCParameters;

public enum PacketHologramType {
   ARMOR_STAND(ArmorStand::new, ArmorStandParameters::new),
   HOLOGRAM(Hologram::create, HologramParameters::new),
   HOLOGRAM_STATS((var0, var1) -> {
      Hologram var2 = Hologram.create(var0, var1);
      var2.setPlayerSpecificLinesSupplier(StatsHologram.LINES_SUPPLIER);
      return var2;
   }, HologramParameters::new),
   NPC(de.marcely.bedwars.hologram.entity.NPC::create, NPCParameters::new),
   NPC_SELF((var0, var1) -> {
      NPC var2 = de.marcely.bedwars.hologram.entity.NPC.create(var0, var1);
      var2.setSelfSkinSupplier();
      return var2;
   }, NPCParameters::new),
   VILLAGER(LivingEntity::new, LivingEntityParameters::villagerDefault),
   LIVING(LivingEntity::new, LivingEntityParameters::new);

   private final PacketHologramType.SkinFactory skinFactory;
   private final Supplier<PacketHologramParameters> parametersSupplier;

   PacketHologramType(PacketHologramType.SkinFactory var3, Supplier<PacketHologramParameters> var4) {
      this.skinFactory = var3;
      this.parametersSupplier = var4;
   }

   public PacketHologramSkin<?> createSkin(PacketHologramListener var1, Location var2) {
      return this.skinFactory.construct(var1, var2);
   }

   public PacketHologramParameters createDefaultParameters() {
      return this.parametersSupplier.get();
   }

   public HologramSkinType toSkinType() {
      switch (this) {
         case ARMOR_STAND:
            return HologramSkinType.ARMOR_STAND;
         case HOLOGRAM:
         case HOLOGRAM_STATS:
            return HologramSkinType.HOLOGRAM;
         case NPC:
         case NPC_SELF:
            return HologramSkinType.NPC;
         case VILLAGER:
         case LIVING:
            return HologramSkinType.LIVING;
         default:
            throw new SecurityException("Missing support for " + this.name());
      }
   }

   public static PacketHologramType fromSkinType(HologramSkinType var0) {
      switch (var0) {
         case ARMOR_STAND:
            return ARMOR_STAND;
         case HOLOGRAM:
            return HOLOGRAM;
         case NPC:
            return NPC;
         case VILLAGER:
         case LIVING:
            return LIVING;
         default:
            throw new SecurityException("Missing support for " + var0.name());
      }
   }

   public interface SkinFactory {
      PacketHologramSkin<?> construct(PacketHologramListener var1, Location var2);
   }
}
