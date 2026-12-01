package de.marcely.bedwars.nms.handler;

import de.marcely.bedwars.nms.Attribute.AttributeModifier.UuidModifier;
import de.marcely.bedwars.nms.Attribute.AttributeModifier.Operation;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.function.BiPredicate;
import java.util.function.Function;
import org.bukkit.NamespacedKey;
import org.bukkit.Registry;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.attribute.AttributeModifier;
import org.bukkit.block.Block;
import org.bukkit.block.BlockState;
import org.bukkit.block.Lidded;
import org.bukkit.entity.Player;

public abstract class VersionHandler16 extends VersionHandler15 {
   public VersionHandler16(int var1) {
      super(var1);
   }

   public abstract Set<Object> getAttributeModifierKeys(AttributeInstance var1);

   @Nullable
   @Override
   protected Attribute getBukkitAttribute(NamespacedKey var1) {
      return (Attribute)Registry.ATTRIBUTE.get(var1);
   }

   protected List<de.marcely.bedwars.nms.Attribute> collectAttributes(
      Player var1, BiPredicate<AttributeModifier, Collection<Object>> var2, Function<AttributeModifier, de.marcely.bedwars.nms.Attribute.AttributeModifier> var3
   ) {
      ArrayList var4 = new ArrayList();
      Registry.ATTRIBUTE.forEach(var5 -> {
         AttributeInstance var6 = var1.getAttribute(var5);
         if (var6 != null) {
            Set var7 = this.getAttributeModifierKeys(var6);
            ArrayList var8 = new ArrayList(var6.getModifiers().size());

            for (AttributeModifier var10 : var6.getModifiers()) {
               if (!var2.test(var10, var7)) {
                  return;
               }

               var8.add((de.marcely.bedwars.nms.Attribute.AttributeModifier)var3.apply(var10));
            }

            var4.add(new de.marcely.bedwars.nms.Attribute("attribute.name." + this.getKey(var5).getKey(), var6.getBaseValue(), var8));
         }
      });
      return var4;
   }

   @Override
   public List<de.marcely.bedwars.nms.Attribute> getAttributes(Player var1) {
      return this.collectAttributes(
         var1,
         (var0, var1x) -> var1x.contains(var0.getUniqueId()),
         var0 -> new UuidModifier(var0.getUniqueId(), var0.getName(), var0.getAmount(), Operation.valueOf(var0.getOperation().name()))
      );
   }

   @Override
   public void simulateChestOpening(World var1, int var2, int var3, int var4) {
      Block var5 = var1.getBlockAt(var2, var3, var4);
      BlockState var6 = var5.getState();
      if (var6 instanceof Lidded) {
         ((Lidded)var6).open();
         var6.update(true);
      }
   }

   @Override
   public void simulateChestClosing(World var1, int var2, int var3, int var4) {
      Block var5 = var1.getBlockAt(var2, var3, var4);
      BlockState var6 = var5.getState();
      if (var6 instanceof Lidded) {
         ((Lidded)var6).close();
         var6.update(true);
      }
   }

   @Nullable
   @Override
   public Sound getSound(String var1) {
      var1 = var1.toLowerCase(Locale.ENGLISH);
      NamespacedKey var2 = NamespacedKey.fromString(var1);
      if (var2 != null) {
         return (Sound)Registry.SOUNDS.get(var2);
      }

      if (var1.indexOf(46) == -1) {
         for (Sound var3 : Registry.SOUNDS) {
            NamespacedKey var4 = this.getKey(var3);
            if (equalsSoundKey(var1, var4.getKey())) {
               return var3;
            }
         }
      }

      return null;
   }

   private static boolean equalsSoundKey(String var0, String var1) {
      int var2 = var0.length();
      if (var2 != var1.length()) {
         return false;
      }

      for (int var3 = 0; var3 < var2; var3++) {
         char var4 = var0.charAt(var3);
         char var5 = var1.charAt(var3);
         if (var4 != var5) {
            boolean var6 = var4 == '_' || var4 == '.';
            boolean var7 = var5 == '_' || var5 == '.';
            if (!var6 || !var7) {
               return false;
            }
         }
      }

      return true;
   }
}
