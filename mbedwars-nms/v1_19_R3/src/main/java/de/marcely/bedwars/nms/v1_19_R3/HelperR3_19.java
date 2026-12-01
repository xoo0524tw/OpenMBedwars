package de.marcely.bedwars.nms.v1_19_R3;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.protocol.game.PacketPlayOutGameStateChange;
import net.minecraft.network.protocol.game.PacketPlayOutGameStateChange.a;
import net.minecraft.resources.MinecraftKey;
import net.minecraft.server.level.EntityPlayer;
import net.minecraft.server.network.PlayerConnection;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.IBlockData;
import net.minecraft.world.level.block.state.properties.IBlockState;
import org.bukkit.craftbukkit.v1_19_R3.entity.CraftPlayer;
import org.bukkit.entity.Player;

public final class HelperR3_19 {
   public static <T extends Comparable<T>> String getBlockStatePropertyName(IBlockState<T> var0, Comparable<?> var1) {
      return var0.a(var1);
   }

   public static <T extends Comparable<T>, V extends T> IBlockData withBlockStateProperty(IBlockData var0, Object var1, Object var2) {
      return (IBlockData)var0.a((IBlockState)var1, (Comparable)var2);
   }

   public static PlayerConnection getConnection(EntityPlayer var0) {
      return var0.b;
   }

   public static MinecraftKey getBlockKey(Block var0) {
      return BuiltInRegistries.f.b(var0);
   }

   public static EntityTypes<?> getEntityTypeByKey(String var0) {
      return (EntityTypes<?>)BuiltInRegistries.h.a(new MinecraftKey(var0));
   }

   public static void sendGameStatePacket(Player var0, a var1, float var2) {
      getConnection(((CraftPlayer)var0).getHandle()).a(new PacketPlayOutGameStateChange(var1, var2));
   }
}
