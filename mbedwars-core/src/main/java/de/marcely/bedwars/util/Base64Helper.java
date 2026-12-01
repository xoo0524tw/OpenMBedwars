package de.marcely.bedwars.util;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.util.Base64;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.util.io.BukkitObjectInputStream;
import org.bukkit.util.io.BukkitObjectOutputStream;

@Deprecated
public class Base64Helper {
   public static String encodeItemStacks(ItemStack[] var0) {
      try {
         ByteArrayOutputStream var1 = new ByteArrayOutputStream();
         BukkitObjectOutputStream var2 = new BukkitObjectOutputStream(var1);
         var2.writeInt(var0.length);

         for (ItemStack var6 : var0) {
            var2.writeObject(var6);
         }

         var2.close();
         return Base64.getEncoder().encodeToString(var1.toByteArray());
      } catch (Exception var7) {
         var7.printStackTrace();
         return null;
      }
   }

   public static ItemStack[] decodeItemStacks(String var0) {
      try {
         ByteArrayInputStream var1 = new ByteArrayInputStream(decodeBytes(var0));
         BukkitObjectInputStream var2 = new BukkitObjectInputStream(var1);
         int var3 = var2.readInt();
         ItemStack[] var4 = new ItemStack[var3];

         for (int var5 = 0; var5 < var3; var5++) {
            var4[var5] = (ItemStack)var2.readObject();
         }

         var2.close();
         return var4;
      } catch (Exception var6) {
         var6.printStackTrace();
         return null;
      }
   }

   public static byte[] decodeBytes(String var0) {
      char[] var1 = new char[var0.length()];
      int var2 = 0;

      for (int var3 = 0; var3 < var0.length(); var3++) {
         char var4 = var0.charAt(var3);
         if (var4 != ' ' && var4 != '\r' && var4 != '\n' && var4 != '\t') {
            var1[var2++] = var4;
         }
      }

      return Base64.getDecoder().decode(new String(var1, 0, var2));
   }

   public static String encodePotionEffect(PotionEffect var0) {
      String var1 = var0.getType().getId() + "." + var0.getDuration() + "." + var0.getAmplifier();
      return Base64.getEncoder().encodeToString(var1.getBytes());
   }

   public static PotionEffect decodePotionEffect(String var0) {
      try {
         String var1 = new String(Base64.getDecoder().decode(var0));
         String[] var2 = var1.split("\\.");
         return new PotionEffect(PotionEffectType.getById(Integer.valueOf(var2[0])), Integer.valueOf(var2[1]), Integer.valueOf(var2[2]));
      } catch (Exception var3) {
         var3.printStackTrace();
         return null;
      }
   }
}
