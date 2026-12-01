package de.marcely.bedwars.nms.v1_21_R6;

import com.mojang.brigadier.StringReader;
import com.mojang.serialization.Dynamic;
import java.util.Optional;
import net.minecraft.SharedConstants;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.DynamicOpsNBT;
import net.minecraft.nbt.MojangsonParser;
import net.minecraft.nbt.NBTBase;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagString;
import net.minecraft.resources.MinecraftKey;
import net.minecraft.util.datafix.DataConverterRegistry;
import net.minecraft.util.datafix.fixes.DataConverterTypes;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ITileEntity;
import net.minecraft.world.level.block.entity.TileEntityTypes;
import net.minecraft.world.level.block.state.IBlockData;
import org.bukkit.entity.EntityType;

public final class DataUpgraderR6_21 {
   public NBTTagCompound upgradeBlockHologram(NBTTagCompound var1, int var2) {
      NBTTagString var3 = (NBTTagString)var1.a("type");
      if (var3 == null) {
         return var1;
      }

      int var4 = SharedConstants.b().a().b();
      MinecraftKey var5 = MinecraftKey.a(var3.k());
      Optional var6 = BuiltInRegistries.e.b(var5);
      if (!var6.isPresent()) {
         Dynamic var7 = new Dynamic(DynamicOpsNBT.a, NBTTagString.a(var5.toString()));
         Dynamic var8 = DataConverterRegistry.a().update(DataConverterTypes.G, var7, var2, var4);
         var5 = MinecraftKey.a((String)((NBTBase)var8.getValue()).r_().get());
         var6 = BuiltInRegistries.e.b(var5);
         if (!var6.isPresent()) {
            return var1;
         }

         var1.a("type", (NBTBase)var8.getValue());
      }

      NBTTagCompound var12 = (NBTTagCompound)var1.a("hologram");
      if (var12 != null && var6.get() instanceof ITileEntity) {
         MinecraftKey var13 = var5;
         if (!BuiltInRegistries.k.d(var13)) {
            final IBlockData var0 = ((Block)var6.get()).m();
            var13 = ((java.util.stream.Stream<TileEntityTypes>)BuiltInRegistries.k.s())
               .filter(var1x -> var1x.a(var0))
               .findFirst()
               .map(var2x -> (MinecraftKey)BuiltInRegistries.k.b(var2x))
               .orElse(null);
            if (var13 == null) {
               return var1;
            }
         }

         NBTTagCompound var9 = var12.l();
         var9.a("id", var13.toString());
         Dynamic var10 = new Dynamic(DynamicOpsNBT.a, var9);
         Dynamic var11 = DataConverterRegistry.a().update(DataConverterTypes.u, var10, var2, var4);
         var1.a("hologram", (NBTBase)var11.getValue());
         return var1;
      } else {
         return var1;
      }
   }

   public NBTTagCompound upgradeEntity(EntityType var1, NBTTagCompound var2, int var3) {
      int var4 = SharedConstants.b().a().b();
      Dynamic var5 = new Dynamic(DynamicOpsNBT.a, var2).set("id", new Dynamic(DynamicOpsNBT.a, NBTTagString.a(var1.getKey().toString())));
      Dynamic var6 = DataConverterRegistry.a().update(DataConverterTypes.F, var5, var3, var4);
      return (NBTTagCompound)var6.getValue();
   }

   public NBTTagCompound upgradeLegacyItem(NBTTagCompound var1, String var2, int var3) {
      NBTTagCompound var4 = new NBTTagCompound();
      var4.a("id", var2);
      var4.a("Count", (byte)var3);
      var4.a("tag", var1);
      return this.upgradeItemStack(var4);
   }

   public NBTTagCompound upgradeItemStack(NBTTagCompound var1) {
      return this.upgradeItemStack(var1, 3818);
   }

   public NBTTagCompound upgradeItemStack(NBTTagCompound var1, int var2) {
      int var3 = SharedConstants.b().a().b();
      Dynamic var4 = new Dynamic(DynamicOpsNBT.a, var1);
      Dynamic var5 = DataConverterRegistry.a().update(DataConverterTypes.v, var4, var2, var3);
      NBTTagCompound var6 = (NBTTagCompound)var5.getValue();
      if (var6.b("components")) {
         this.upgradeItemComponents((NBTTagCompound)var6.m("components").get());
      }

      return var6;
   }

   public void upgradeItemComponents(NBTTagCompound var1) {
      this.upgradeItemComponents(var1, 3819);
   }

   public void upgradeItemComponents(NBTTagCompound var1, int var2) {
      int var3 = SharedConstants.b().a().b();

      for (String var5 : var1.e()) {
         Dynamic var6 = new Dynamic(DynamicOpsNBT.a, var1.a(var5)).set("id", new Dynamic(DynamicOpsNBT.a, NBTTagString.a(var5)));
         Dynamic var7 = DataConverterRegistry.a().update(DataConverterTypes.y, var6, var2, var3);
         NBTBase var8 = (NBTBase)var7.getValue();
         if (var8 instanceof NBTTagCompound) {
            ((NBTTagCompound)var8).r("id");
         }

         var1.a(var5, var8);
      }
   }

   public NBTTagCompound parseComponents(String var1) {
      try {
         NBTTagCompound var2 = new NBTTagCompound();
         MojangsonParser var3 = MojangsonParser.a(DynamicOpsNBT.a);
         StringReader var4 = new StringReader(var1);
         var4.expect('[');

         while (var4.canRead() && var4.peek() != ']') {
            var4.skipWhitespace();
            if (var4.canRead() && var4.peek() == '!') {
               var4.skip();
               MinecraftKey.a(var4);
               var4.skipWhitespace();
            } else {
               MinecraftKey var5 = MinecraftKey.a(var4);
               var4.skipWhitespace();
               var4.expect('=');
               var4.skipWhitespace();
               NBTBase var6 = (NBTBase)var3.b(var4);
               if (var6.b() == 8) {
                  String var7 = (String)var6.r_().get();
                  if (var7.startsWith("{\"") && var7.endsWith("}")) {
                     var6 = (NBTBase)var3.b(new StringReader(var7));
                  }
               }

               var2.a(var5.toString(), var6);
               var4.skipWhitespace();
            }

            if (!var4.canRead() || var4.peek() != ',') {
               break;
            }

            var4.skip();
            var4.skipWhitespace();
         }

         var4.expect(']');
         return var2;
      } catch (Exception var8) {
         throw new IllegalStateException(var8);
      }
   }
}
