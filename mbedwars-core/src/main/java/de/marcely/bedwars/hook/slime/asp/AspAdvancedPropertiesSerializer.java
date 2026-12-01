package de.marcely.bedwars.hook.slime.asp;

import com.infernalsuite.asp.api.world.properties.SlimePropertyMap;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Map;
import java.util.AbstractMap.SimpleEntry;
import java.util.Map.Entry;
import java.util.stream.Collectors;
import net.kyori.adventure.nbt.BinaryTag;
import net.kyori.adventure.nbt.BinaryTagIO;
import net.kyori.adventure.nbt.ByteArrayBinaryTag;
import net.kyori.adventure.nbt.ByteBinaryTag;
import net.kyori.adventure.nbt.CompoundBinaryTag;
import net.kyori.adventure.nbt.DoubleBinaryTag;
import net.kyori.adventure.nbt.FloatBinaryTag;
import net.kyori.adventure.nbt.IntArrayBinaryTag;
import net.kyori.adventure.nbt.IntBinaryTag;
import net.kyori.adventure.nbt.LongArrayBinaryTag;
import net.kyori.adventure.nbt.LongBinaryTag;
import net.kyori.adventure.nbt.ShortBinaryTag;
import net.kyori.adventure.nbt.StringBinaryTag;
import de.marcely.bedwars.nbt.CompoundBase;
import de.marcely.bedwars.nbt.ValueBase;
import de.marcely.bedwars.util.io.ExpandedDataInputStream;
import de.marcely.bedwars.util.Named;
import de.marcely.bedwars.hook.slime.PropertiesSerializer;

public final class AspAdvancedPropertiesSerializer extends PropertiesSerializer {
   public AspAdvancedPropertiesSerializer(@Nullable Object var1) {
      super(var1);
   }

   @Override
   public boolean isSupported(Object var1) {
      return var1 instanceof SlimePropertyMap;
   }

   @Override
   public byte[] serialize() {
      if (!this.isPresent()) {
         return new byte[0];
      }

      SlimePropertyMap var1 = (SlimePropertyMap)this.get();
      ByteArrayOutputStream var2 = new ByteArrayOutputStream();
      CompoundBinaryTag var3 = CompoundBinaryTag.from(var1.getProperties());
      BinaryTagIO.writer().writeNamed(new SimpleEntry<>("", var3), var2);
      return var2.toByteArray();
   }

   @Override
   public void deserialize(byte[] var1) {
      if (var1.length == 0) {
         this.set(null);
      } else {
         try { if (false) throw (IOException)null;
            Entry var2 = BinaryTagIO.reader().readNamed(new ByteArrayInputStream(var1));
            Map var3 = ((CompoundBinaryTag)var2.getValue()).stream().collect(Collectors.toMap(Entry::getKey, Entry::getValue));
            this.set(new SlimePropertyMap(var3));
         } catch (IOException var4) {
            this.deserializeLegacy(var1);
         }
      }
   }

   private void deserializeLegacy(byte[] var1) {
      ExpandedDataInputStream var2 = new ExpandedDataInputStream(new ByteArrayInputStream(var1));
      Named var3 = Named.read(var2);
      CompoundBinaryTag var4 = (CompoundBinaryTag)toAdventureTag((ValueBase)var3.getValue());
      SlimePropertyMap var5 = new SlimePropertyMap(var4.stream().collect(Collectors.toMap(Entry::getKey, Entry::getValue)));
      this.set(var5);
   }

   private static BinaryTag toAdventureTag(ValueBase var0) {
      switch (var0.getType()) {
         case BYTE:
            return ByteBinaryTag.byteBinaryTag(var0.asByte());
         case SHORT:
            return ShortBinaryTag.shortBinaryTag(var0.asShort());
         case INTEGER:
            return IntBinaryTag.intBinaryTag(var0.asInt());
         case LONG:
            return LongBinaryTag.longBinaryTag(var0.asLong());
         case FLOAT:
            return FloatBinaryTag.floatBinaryTag(var0.asFloat());
         case DOUBLE:
            return DoubleBinaryTag.doubleBinaryTag(var0.asDouble());
         case ARRAY_BYTE:
            return ByteArrayBinaryTag.byteArrayBinaryTag(var0.asByteArray());
         case STRING:
            return StringBinaryTag.stringBinaryTag(var0.asString());
         case COMPOUND:
            return CompoundBinaryTag.from(((CompoundBase)var0).stream().collect(Collectors.toMap(Entry::getKey, var0x -> toAdventureTag((ValueBase)var0x.getValue()))));
         case ARRAY_INTEGER:
            return IntArrayBinaryTag.intArrayBinaryTag(var0.asIntArray());
         case ARRAY_LONG:
            return LongArrayBinaryTag.longArrayBinaryTag(var0.asLongArray());
         default:
            throw new IllegalArgumentException("Unsupported tag " + var0.getType());
      }
   }
}
