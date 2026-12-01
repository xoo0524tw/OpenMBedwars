package de.marcely.bedwars.api.world.hologram;

import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.NMSHelper;
import org.bukkit.inventory.ItemStack;

public interface HologramEquipment {
   HologramSkin getSkin();

   void setItem(HologramEquipment.Slot var1, @Nullable ItemStack var2);

   @Nullable
   ItemStack getItem(HologramEquipment.Slot var1);

   enum Slot {
      HELMET,
      CHESTPLATE,
      LEGGINGS,
      BOOTS,
      MAIN_HAND,
      OFF_HAND;

      public boolean isSupported() {
         switch (this) {
            case OFF_HAND:
               return NMSHelper.get().getVersion() >= 9;
            default:
               return true;
         }
      }

      public int getInternalIdV8() {
         switch (this) {
            case HELMET:
               return 4;
            case CHESTPLATE:
               return 3;
            case LEGGINGS:
               return 2;
            case BOOTS:
               return 1;
            case MAIN_HAND:
               return 0;
            default:
               throw new UnsupportedOperationException("Not supported for " + this);
         }
      }

      public String getInternalIdV9() {
         switch (this) {
            case HELMET:
               return "HEAD";
            case CHESTPLATE:
               return "CHEST";
            case LEGGINGS:
               return "LEGS";
            case BOOTS:
               return "FEET";
            case MAIN_HAND:
               return "MAINHAND";
            case OFF_HAND:
               return "OFFHAND";
            default:
               throw new UnsupportedOperationException("Not supported for " + this);
         }
      }

      public String getInternalIdV17() {
         switch (this) {
            case HELMET:
               return "head";
            case CHESTPLATE:
               return "chest";
            case LEGGINGS:
               return "legs";
            case BOOTS:
               return "feet";
            case MAIN_HAND:
               return "mainhand";
            case OFF_HAND:
               return "offhand";
            default:
               throw new UnsupportedOperationException("Not supported for " + this);
         }
      }
   }
}
