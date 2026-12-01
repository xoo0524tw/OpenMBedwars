package de.marcely.bedwars.nms.v1_17_R1;

import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.Optional;
import net.minecraft.core.IRegistry;
import net.minecraft.network.protocol.game.PacketPlayOutGameStateChange;
import net.minecraft.network.protocol.game.PacketPlayOutGameStateChange.a;
import net.minecraft.resources.MinecraftKey;
import net.minecraft.server.level.EntityPlayer;
import net.minecraft.server.network.PlayerConnection;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.ai.attributes.AttributeBase;
import net.minecraft.world.inventory.Containers;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.IBlockData;
import net.minecraft.world.level.block.state.properties.IBlockState;
import org.bukkit.craftbukkit.v1_17_R1.entity.CraftPlayer;
import org.bukkit.entity.Player;

public final class HelperR1_17 {
   public static <T extends Comparable<T>> String getBlockStatePropertyName(IBlockState<T> var0, Comparable<?> var1) {
      return var0.a(var1);
   }

   public static <T extends Comparable<T>, V extends T> IBlockData withBlockStateProperty(IBlockData var0, Object var1, Object var2) {
      return (IBlockData)var0.set((IBlockState)var1, (Comparable)var2);
   }

   public static PlayerConnection getConnection(EntityPlayer var0) {
      return var0.b;
   }

   @Nullable
   private static AttributeBase getAttributeByName(String var0) {
      return IRegistry.al.g().filter(var1 -> var1.getName().equals(var0)).findAny().orElse(null);
   }

   @Nullable
   private static DamageSource getDamageSourceByName(String var0) {
      try {
         for (Field var4 : DamageSource.class.getFields()) {
            if (Modifier.isStatic(var4.getModifiers())) {
               DamageSource var5 = (DamageSource)var4.get(null);
               if (var5.u().equals(var0)) {
                  return var5;
               }
            }
         }

         return null;
      } catch (Exception var6) {
         throw new RuntimeException(var6);
      }
   }

   private static Item getItemByKey(String var0) {
      return (Item)IRegistry.Z.get(new MinecraftKey(var0));
   }

   private static MinecraftKey getItemKey(Item var0) {
      return IRegistry.Z.getKey(var0);
   }

   public static Optional<Block> getBlockOptional(MinecraftKey var0) {
      return IRegistry.W.getOptional(var0);
   }

   public static MinecraftKey getBlockKey(Block var0) {
      return IRegistry.W.getKey(var0);
   }

   public static EntityTypes<?> getEntityTypeByKey(String var0) {
      return (EntityTypes<?>)IRegistry.Y.get(new MinecraftKey(var0));
   }

   public static Containers<?> getContainerTypeByKey(String var0) {
      return (Containers<?>)IRegistry.ai.get(new MinecraftKey(var0));
   }

   public static void sendGameStatePacket(Player var0, a var1, float var2) {
      getConnection(((CraftPlayer)var0).getHandle()).sendPacket(new PacketPlayOutGameStateChange(var1, var2));
   }
}
