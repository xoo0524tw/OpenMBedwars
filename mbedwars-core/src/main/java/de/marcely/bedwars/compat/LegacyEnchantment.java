package de.marcely.bedwars.compat;

import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import org.bukkit.enchantments.Enchantment;
import de.marcely.bedwars.util.StringUtil;
import de.marcely.bedwars.util.Util;

public enum LegacyEnchantment {
   PROTECTION_ENVIRONMENTAL(0, "PROTECTION"),
   PROTECTION_FIRE(1, "FIRE_PROTECTION"),
   PROTECTION_FALL(2, "FEATHER_FALLING"),
   PROTECTION_EXPLOSIONS(3, "BLAST_PROTECTION"),
   PROTECTION_PROJECTILE(4, "PROJECTILE_PROTECTION"),
   OXYGEN(5, "RESPIRATION"),
   WATER_WORKER(6, "AQUA_AFFINITY"),
   THORNS(7),
   DEPTH_STRIDER(8),
   FROST_WALKER(9),
   BINDING_CURSE(10, "CURSE_OF_BINDING"),
   DAMAGE_ALL(16, "SHARPNESS"),
   DAMAGE_UNDEAD(17, "SMITE"),
   DAMAGE_ARTHROPODS(18, "BANE_OF_ARTHROPODS"),
   KNOCKBACK(19),
   FIRE_ASPECT(20),
   LOOT_BONUS_MOBS(21, "LOOTING"),
   SWEEPING_EDGE(22),
   DIG_SPEED(32, "EFFICIENCY"),
   SILK_TOUCH(33),
   DURABILITY(34, "UNBREAKING"),
   LOOT_BONUS_BLOCKS(35, "FORTUNE"),
   ARROW_DAMAGE(48, "POWER"),
   ARROW_KNOCKBACK(49, "PUNCH"),
   ARROW_FIRE(50, "FLAME"),
   ARROW_INFINITE(51, "INFINITY"),
   LUCK(61, "LUCK_OF_THE_SEA"),
   LURE(62),
   MENDING(70),
   VANISHING_CURSE(71, "CURSE_OF_VANISHING");

   private static final LegacyEnchantment[] VALUES = values();
   private final byte id;
   private final String[] aliases;

   LegacyEnchantment(int var3, String... var4) {
      this.id = (byte)var3;
      this.aliases = (String[])Util.concatArrays(new String[]{this.name()}, var4);
   }

   @Nullable
   public Enchantment toBukkit() {
      return Enchantment.getByName(this.aliases[0]);
   }

   @Nullable
   public static LegacyEnchantment parse(String var0) {
      Integer var1 = StringUtil.parseInt(var0);
      if (var1 != null) {
         for (LegacyEnchantment var14 : VALUES) {
            if (var14.id == var1) {
               return var14;
            }
         }

         return null;
      } else {
         var0 = var0.replace(' ', '_').toUpperCase();

         for (LegacyEnchantment var5 : VALUES) {
            for (String var9 : var5.aliases) {
               if (var9.equals(var0)) {
                  return var5;
               }
            }
         }

         return null;
      }
   }
}
