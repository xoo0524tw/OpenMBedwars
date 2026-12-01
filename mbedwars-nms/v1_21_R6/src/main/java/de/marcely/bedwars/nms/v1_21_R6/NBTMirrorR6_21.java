package de.marcely.bedwars.nms.v1_21_R6;

import com.google.common.collect.Iterators;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import java.util.Iterator;
import java.util.List;
import java.util.Optional;
import java.util.AbstractMap.SimpleEntry;
import java.util.Map.Entry;
import java.util.stream.Collectors;
import lombok.Generated;
import net.minecraft.nbt.NBTBase;
import net.minecraft.nbt.NBTNumber;
import net.minecraft.nbt.NBTTagByteArray;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagIntArray;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.nbt.NBTTagLongArray;
import de.marcely.bedwars.nbt.CompoundBase;
import de.marcely.bedwars.nbt.ValueBase;
import de.marcely.bedwars.nbt.ValueType;

public final class NBTMirrorR6_21 {
   public static ValueBase wrapValue(NBTBase var0) {
      switch (var0.b()) {
         case 10:
            return new NBTMirrorR6_21.CompoundMirror((NBTTagCompound)var0);
         default:
            return new NBTMirrorR6_21.ValueMirror(var0);
      }
   }

   public static CompoundBase wrapCompound(NBTTagCompound var0) {
      return new NBTMirrorR6_21.CompoundMirror(var0);
   }

   @Nullable
   public static NBTBase unwrapValue(ValueBase var0) {
      return var0 instanceof NBTMirrorR6_21.ValueMirror ? ((NBTMirrorR6_21.ValueMirror)var0).tag : null;
   }

   @Nullable
   public static NBTTagCompound unwrapCompound(CompoundBase var0) {
      return var0 instanceof NBTMirrorR6_21.CompoundMirror ? ((NBTMirrorR6_21.CompoundMirror)var0).compound : null;
   }

   public static final class CompoundMirror extends CompoundBase.AbstractCompound {
      private final NBTTagCompound compound;

      public boolean isEmpty() {
         return this.compound.j();
      }

      public int size() {
         return this.compound.i();
      }

      @Nullable
      public ValueBase get(String var1) {
         NBTBase var2 = this.compound.a(var1);
         return var2 != null ? NBTMirrorR6_21.wrapValue(var2) : null;
      }

      public void put(String var1, ValueBase var2) {
         this.compound.a(var1, HelperR6_21.toNmsNbtTag(var2));
      }

      @Override
      public void remove(String var1) {
         this.compound.r(var1);
      }

      @Nullable
      public ValueBase removeAndGet(String var1) {
         NBTBase var2 = this.compound.a(var1);
         if (var2 == null) {
            return null;
         }

         this.compound.r(var1);
         return NBTMirrorR6_21.wrapValue(var2);
      }

      public Iterator<Entry<String, ValueBase>> iterator() {
         return Iterators.transform(this.compound.g().iterator(), var0 -> new SimpleEntry<>((String)var0.getKey(), NBTMirrorR6_21.wrapValue((NBTBase)var0.getValue())));
      }

      @Override
      public String toString() {
         return this.compound.toString();
      }

      @Generated
      public CompoundMirror(NBTTagCompound var1) {
         this.compound = var1;
      }
   }

   public static final class ValueMirror extends ValueBase.AbstractValue {
      private final NBTBase tag;

      public ValueType getType() {
         return ValueType.fromNbtId(this.tag.b());
      }

      public byte asByte() {
         return ((NBTNumber)this.tag).j();
      }

      public short asShort() {
         return ((NBTNumber)this.tag).i();
      }

      public int asInt() {
         return ((NBTNumber)this.tag).h();
      }

      public long asLong() {
         return ((NBTNumber)this.tag).g();
      }

      public float asFloat() {
         return ((NBTNumber)this.tag).l();
      }

      public double asDouble() {
         return ((NBTNumber)this.tag).k();
      }

      public String asString() {
         return (String)this.tag.r_().get();
      }

      public boolean asBoolean() {
         return this.asByte() == 1;
      }

      public <T2 extends ValueBase> List<T2> asList() {
         NBTTagList var1 = (NBTTagList)this.tag;
         return (List<T2>)(List<?>)var1.stream().map(NBTMirrorR6_21::wrapValue).collect(Collectors.toList());
      }

      public List<String> asStringList() {
         NBTTagList var1 = (NBTTagList)this.tag;
         return var1.stream().map(var0 -> var0.r_()).filter(Optional::isPresent).map(Optional::get).collect(Collectors.toList());
      }

      public byte[] asByteArray() {
         return ((NBTTagByteArray)this.tag).e();
      }

      public int[] asIntArray() {
         return ((NBTTagIntArray)this.tag).g();
      }

      public long[] asLongArray() {
         return !(this.tag instanceof NBTTagLongArray) ? super.asLongArray() : ((NBTTagLongArray)this.tag).g();
      }

      @Override
      public String toString() {
         return this.tag.toString();
      }

      @Generated
      public ValueMirror(NBTBase var1) {
         this.tag = var1;
      }
   }
}
