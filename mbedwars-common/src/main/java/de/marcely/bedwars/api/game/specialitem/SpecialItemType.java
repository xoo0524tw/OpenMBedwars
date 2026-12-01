package de.marcely.bedwars.api.game.specialitem;

import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;

public enum SpecialItemType {
   TELEPORTER("Teleporter"),
   MINI_SHOP("MiniShop"),
   RESCUE_PLATFORM("RescuePlatform"),
   TNT_SHEEP("TNTSheep"),
   MAGNETIC_SHOES("MagnetShoes"),
   TRAP("Trap"),
   BRIDGE("Bridge"),
   GUARD_DOG("GuardDog"),
   TRACKER("Tracker"),
   FIREBALL("Fireball"),
   MAGIC_MILK("MagicMilk"),
   PLUGIN(null);

   private final String id;
   public final SpecialItem item = null;

   SpecialItemType(@Nullable String var3) {
      this.id = var3;
   }

   @Nullable
   public SpecialItem getItem() {
      return this.item;
   }

   @Nullable
   public String getId() {
      return this.id;
   }
}
