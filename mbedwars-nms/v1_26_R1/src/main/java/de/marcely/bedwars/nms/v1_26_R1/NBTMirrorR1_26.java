package de.marcely.bedwars.nms.v1_26_R1;

import com.google.common.collect.Iterators;
import java.util.Iterator;
import java.util.List;
import java.util.Optional;
import java.util.AbstractMap.SimpleEntry;
import java.util.Map.Entry;
import java.util.stream.Collectors;
import lombok.Generated;
import net.minecraft.nbt.ByteArrayTag;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.IntArrayTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.LongArrayTag;
import net.minecraft.nbt.NumericTag;
import net.minecraft.nbt.Tag;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import de.marcely.bedwars.nbt.CompoundBase;
import de.marcely.bedwars.nbt.ValueBase;
import de.marcely.bedwars.nbt.ValueType;

public final class NBTMirrorR1_26 {
   public static ValueBase wrapValue(Tag var0) {
      switch (var0.getId()) {
         case 10:
            return new NBTMirrorR1_26.CompoundMirror((CompoundTag)var0);
         default:
            return new NBTMirrorR1_26.ValueMirror(var0);
      }
   }

   public static CompoundBase wrapCompound(CompoundTag var0) {
      return new NBTMirrorR1_26.CompoundMirror(var0);
   }

   static @Nullable public Tag unwrapValue(ValueBase var0) {
      return var0 instanceof NBTMirrorR1_26.ValueMirror ? ((NBTMirrorR1_26.ValueMirror)var0).tag : null;
   }

   static @Nullable public CompoundTag unwrapCompound(CompoundBase var0) {
      return var0 instanceof NBTMirrorR1_26.CompoundMirror ? ((NBTMirrorR1_26.CompoundMirror)var0).compound : null;
   }

   public static final class CompoundMirror extends CompoundBase.AbstractCompound {
      private final CompoundTag compound;

      public boolean isEmpty() {
         return this.compound.isEmpty();
      }

      public int size() {
         return this.compound.size();
      }

      public @Nullable ValueBase get(String var1) {
         Tag var2 = this.compound.get(var1);
         return var2 != null ? NBTMirrorR1_26.wrapValue(var2) : null;
      }

      public void put(String var1, ValueBase var2) {
         this.compound.put(var1, HelperR1_26.toNmsNbtTag(var2));
      }

      @Override
      public void remove(String var1) {
         this.compound.remove(var1);
      }

      public @Nullable ValueBase removeAndGet(String var1) {
         Tag var2 = this.compound.remove(var1);
         return var2 != null ? NBTMirrorR1_26.wrapValue(var2) : null;
      }

      public @NonNull Iterator<Entry<String, ValueBase>> iterator() {
         return Iterators.transform(this.compound.entrySet().iterator(), var0 -> new SimpleEntry<>((String)var0.getKey(), NBTMirrorR1_26.wrapValue((Tag)var0.getValue())));
      }

      @Override
      public String toString() {
         return this.compound.toString();
      }

      @Generated
      public CompoundMirror(CompoundTag var1) {
         this.compound = var1;
      }
   }

   public static final class ValueMirror extends ValueBase.AbstractValue {
      private final Tag tag;

      public ValueType getType() {
         return ValueType.fromNbtId(this.tag.getId());
      }

      public byte asByte() {
         return ((NumericTag)this.tag).byteValue();
      }

      public short asShort() {
         return ((NumericTag)this.tag).shortValue();
      }

      public int asInt() {
         return ((NumericTag)this.tag).intValue();
      }

      public long asLong() {
         return ((NumericTag)this.tag).longValue();
      }

      public float asFloat() {
         return ((NumericTag)this.tag).floatValue();
      }

      public double asDouble() {
         return ((NumericTag)this.tag).doubleValue();
      }

      public String asString() {
         return (String)this.tag.asString().get();
      }

      public boolean asBoolean() {
         return this.asByte() == 1;
      }

      public <T2 extends ValueBase> List<T2> asList() {
         ListTag var1 = (ListTag)this.tag;
         return (List<T2>)(List<?>)var1.stream().map(NBTMirrorR1_26::wrapValue).collect(Collectors.toList());
      }

      public List<String> asStringList() {
         ListTag var1 = (ListTag)this.tag;
         return var1.stream().map(var0 -> var0.asString()).filter(Optional::isPresent).map(Optional::get).collect(Collectors.toList());
      }

      public byte[] asByteArray() {
         return ((ByteArrayTag)this.tag).getAsByteArray();
      }

      public int[] asIntArray() {
         return ((IntArrayTag)this.tag).getAsIntArray();
      }

      public long[] asLongArray() {
         return !(this.tag instanceof LongArrayTag) ? super.asLongArray() : ((LongArrayTag)this.tag).getAsLongArray();
      }

      @Override
      public String toString() {
         return this.tag.toString();
      }

      @Generated
      public ValueMirror(Tag var1) {
         this.tag = var1;
      }
   }
}
