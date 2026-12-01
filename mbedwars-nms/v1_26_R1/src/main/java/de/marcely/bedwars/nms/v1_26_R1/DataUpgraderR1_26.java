package de.marcely.bedwars.nms.v1_26_R1;

import com.mojang.brigadier.StringReader;
import com.mojang.serialization.Dynamic;
import java.util.Optional;
import net.minecraft.SharedConstants;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.nbt.TagParser;
import net.minecraft.resources.Identifier;
import net.minecraft.util.datafix.DataFixers;
import net.minecraft.util.datafix.fixes.References;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.bukkit.entity.EntityType;

public final class DataUpgraderR1_26 {
   public CompoundTag upgradeBlockHologram(CompoundTag var1, int var2) {
      StringTag var3 = (StringTag)var1.get("type");
      if (var3 == null) {
         return var1;
      }

      int var4 = SharedConstants.getCurrentVersion().dataVersion().version();
      Identifier var5 = Identifier.parse(var3.value());
      Optional var6 = BuiltInRegistries.BLOCK.getOptional(var5);
      if (!var6.isPresent()) {
         Dynamic var7 = new Dynamic(NbtOps.INSTANCE, StringTag.valueOf(var5.toString()));
         Dynamic var8 = DataFixers.getDataFixer().update(References.BLOCK_NAME, var7, var2, var4);
         var5 = Identifier.parse((String)((Tag)var8.getValue()).asString().get());
         var6 = BuiltInRegistries.BLOCK.getOptional(var5);
         if (!var6.isPresent()) {
            return var1;
         }

         var1.put("type", (Tag)var8.getValue());
      }

      CompoundTag var12 = (CompoundTag)var1.get("hologram");
      if (var12 != null && var6.get() instanceof EntityBlock) {
         Identifier var13 = var5;
         if (!BuiltInRegistries.BLOCK_ENTITY_TYPE.containsKey(var13)) {
            final BlockState var0 = ((Block)var6.get()).defaultBlockState();
            var13 = ((java.util.stream.Stream<BlockEntityType>)BuiltInRegistries.BLOCK_ENTITY_TYPE
               .stream())
               .filter(var1x -> var1x.isValid(var0))
               .findFirst()
               .map(var2x -> (Identifier)BuiltInRegistries.BLOCK_ENTITY_TYPE.getKey(var2x))
               .orElse(null);
            if (var13 == null) {
               return var1;
            }
         }

         CompoundTag var9 = var12.copy();
         var9.putString("id", var13.toString());
         Dynamic var10 = new Dynamic(NbtOps.INSTANCE, var9);
         Dynamic var11 = DataFixers.getDataFixer().update(References.BLOCK_ENTITY, var10, var2, var4);
         var1.put("hologram", (Tag)var11.getValue());
         return var1;
      } else {
         return var1;
      }
   }

   public CompoundTag upgradeEntity(EntityType var1, CompoundTag var2, int var3) {
      int var4 = SharedConstants.getCurrentVersion().dataVersion().version();
      Dynamic var5 = new Dynamic(NbtOps.INSTANCE, var2).set("id", new Dynamic(NbtOps.INSTANCE, StringTag.valueOf(var1.getKey().toString())));
      Dynamic var6 = DataFixers.getDataFixer().update(References.ENTITY, var5, var3, var4);
      return (CompoundTag)var6.getValue();
   }

   public CompoundTag upgradeLegacyItem(CompoundTag var1, String var2, int var3) {
      CompoundTag var4 = new CompoundTag();
      var4.putString("id", var2);
      var4.putByte("Count", (byte)var3);
      var4.put("tag", var1);
      return this.upgradeItemStack(var4);
   }

   public CompoundTag upgradeItemStack(CompoundTag var1) {
      return this.upgradeItemStack(var1, 3818);
   }

   public CompoundTag upgradeItemStack(CompoundTag var1, int var2) {
      int var3 = SharedConstants.getCurrentVersion().dataVersion().version();
      Dynamic var4 = new Dynamic(NbtOps.INSTANCE, var1);
      Dynamic var5 = DataFixers.getDataFixer().update(References.ITEM_STACK, var4, var2, var3);
      CompoundTag var6 = (CompoundTag)var5.getValue();
      if (var6.contains("components")) {
         this.upgradeItemComponents((CompoundTag)var6.getCompound("components").get());
      }

      return var6;
   }

   public void upgradeItemComponents(CompoundTag var1) {
      this.upgradeItemComponents(var1, 3819);
   }

   public void upgradeItemComponents(CompoundTag var1, int var2) {
      int var3 = SharedConstants.getCurrentVersion().dataVersion().version();

      for (String var5 : var1.keySet()) {
         Dynamic var6 = new Dynamic(NbtOps.INSTANCE, var1.get(var5)).set("id", new Dynamic(NbtOps.INSTANCE, StringTag.valueOf(var5)));
         Dynamic var7 = DataFixers.getDataFixer().update(References.DATA_COMPONENTS, var6, var2, var3);
         Tag var8 = (Tag)var7.getValue();
         if (var8 instanceof CompoundTag) {
            ((CompoundTag)var8).remove("id");
         }

         var1.put(var5, var8);
      }
   }

   public CompoundTag parseComponents(String var1) {
      try {
         CompoundTag var2 = new CompoundTag();
         TagParser var3 = TagParser.create(NbtOps.INSTANCE);
         StringReader var4 = new StringReader(var1);
         var4.expect('[');

         while (var4.canRead() && var4.peek() != ']') {
            var4.skipWhitespace();
            if (var4.canRead() && var4.peek() == '!') {
               var4.skip();
               Identifier.read(var4);
               var4.skipWhitespace();
            } else {
               Identifier var5 = Identifier.read(var4);
               var4.skipWhitespace();
               var4.expect('=');
               var4.skipWhitespace();
               Tag var6 = (Tag)var3.parseAsArgument(var4);
               if (var6.getId() == 8) {
                  String var7 = (String)var6.asString().get();
                  if (var7.startsWith("{\"") && var7.endsWith("}")) {
                     var6 = (Tag)var3.parseAsArgument(new StringReader(var7));
                  }
               }

               var2.put(var5.toString(), var6);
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
