package de.marcely.bedwars.nms;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.UUID;
import lombok.Generated;
import de.marcely.bedwars.nbt.value.ByteValue;
import de.marcely.bedwars.nbt.value.CollectionValue;
import de.marcely.bedwars.nbt.CompoundBase;
import de.marcely.bedwars.nbt.CompoundValue;
import de.marcely.bedwars.nbt.value.DoubleValue;
import de.marcely.bedwars.nbt.value.StringValue;
import de.marcely.bedwars.nbt.ValueBase;

public final class Attribute {
   private final String name2;
   private final double baseValue;
   private final List<Attribute.AttributeModifier> modifiers;

   public Attribute(String var1, double var2, List<Attribute.AttributeModifier> var4) {
      this.name2 = var1;
      this.baseValue = var2;
      this.modifiers = var4;
   }

   public <T extends Attribute.AttributeModifier> Iterator<T> getModifiers(Class<T> var1) {
      return this.modifiers.stream().filter(var1::isInstance).map(var1::cast).iterator();
   }

   public CompoundBase toNbt() {
      CompoundValue var1 = new CompoundValue();
      var1.put("Name", new StringValue(this.name2));
      var1.put("BaseValue", new DoubleValue(this.baseValue));
      CollectionValue var2 = new CollectionValue();

      for (Attribute.AttributeModifier var4 : this.modifiers) {
         var2.add(var4.toNbt());
      }

      var1.put("Modifiers", var2);
      return var1;
   }

   public static Attribute fromNbt(CompoundBase var0) {
      String var1 = var0.get("Name").asString();
      double var2 = var0.get("BaseValue").asDouble();
      ArrayList var4 = new ArrayList();

      for (ValueBase var7 : var0.get("Modifiers").asList()) {
         var4.add(Attribute.AttributeModifier.fromNbt((CompoundBase)var7));
      }

      return new Attribute(var1, var2, var4);
   }

   @Generated
   public String getName() {
      return this.name2;
   }

   @Generated
   public double getBaseValue() {
      return this.baseValue;
   }

   @Generated
   public List<Attribute.AttributeModifier> getModifiers() {
      return this.modifiers;
   }

   public interface AttributeModifier {
      CompoundBase toNbt();

      void loadFromNbt(CompoundBase var1);

      static Attribute.AttributeModifier fromNbt(CompoundBase var0) {
         Attribute.AttributeModifier.a_ var1;
         if (var0.get("UUID") != null) {
            var1 = new Attribute.AttributeModifier.UuidModifier();
         } else {
            if (var0.get("Key") == null) {
               throw new UnsupportedOperationException("Unknown attribute modifier type");
            }

            var1 = new Attribute.AttributeModifier.KeyedModifier();
         }

         var1.loadFromNbt(var0);
         return var1;
      }

      abstract class a_ implements Attribute.AttributeModifier {
         private double amount;
         private Attribute.AttributeModifier.Operation operation;

         @Override
         public CompoundBase toNbt() {
            CompoundValue var1 = new CompoundValue();
            var1.put("Amount", new DoubleValue(this.amount));
            var1.put("Operation", new ByteValue((byte)this.operation.ordinal()));
            return var1;
         }

         @Override
         public void loadFromNbt(CompoundBase var1) {
            this.amount = var1.get("Amount").asDouble();
            this.operation = Attribute.AttributeModifier.Operation.values()[var1.get("Operation").asByte()];
         }

         @Generated
         public a_(double var1, Attribute.AttributeModifier.Operation var3) {
            this.amount = var1;
            this.operation = var3;
         }

         @Generated
         public a_() {
         }

         @Generated
         public double getAmount() {
            return this.amount;
         }

         @Generated
         public Attribute.AttributeModifier.Operation getOperation() {
            return this.operation;
         }
      }

      class UuidModifier extends Attribute.AttributeModifier.a_ {
         private UUID id;
         private String name;

         public UuidModifier() {
         }

         public UuidModifier(UUID var1, String var2, double var3, Attribute.AttributeModifier.Operation var5) {
            super(var3, var5);
            this.id = var1;
            this.name = var2;
         }

         @Override
         public CompoundBase toNbt() {
            CompoundBase var1 = super.toNbt();
            var1.put("UUID", new StringValue(this.id.toString()));
            var1.put("Name", new StringValue(this.name));
            return var1;
         }

         @Override
         public void loadFromNbt(CompoundBase var1) {
            super.loadFromNbt(var1);
            this.id = UUID.fromString(var1.get("UUID").asString());
            this.name = var1.get("Name").asString();
         }

         @Generated
         public UUID getId() {
            return this.id;
         }

         @Generated
         public String getName() {
            return this.name;
         }
      }

      enum Operation {
         ADD_NUMBER,
         ADD_SCALAR,
         MULTIPLY_SCALAR_1;
      }

      class KeyedModifier extends Attribute.AttributeModifier.a_ {
         private String key;
         private String equipmentSlotGroup;

         public KeyedModifier() {
         }

         public KeyedModifier(String var1, double var2, Attribute.AttributeModifier.Operation var4, String var5) {
            super(var2, var4);
            this.key = var1;
            this.equipmentSlotGroup = var5;
         }

         @Override
         public CompoundBase toNbt() {
            CompoundBase var1 = super.toNbt();
            var1.put("Key", new StringValue(this.key));
            var1.put("EquipmentSlotGroup", new StringValue(this.equipmentSlotGroup));
            return var1;
         }

         @Override
         public void loadFromNbt(CompoundBase var1) {
            super.loadFromNbt(var1);
            this.key = var1.get("Key").asString();
            this.equipmentSlotGroup = var1.get("EquipmentSlotGroup").asString();
         }

         @Generated
         public String getKey() {
            return this.key;
         }

         @Generated
         public String getSlotGroup() {
            return this.equipmentSlotGroup;
         }
      }
   }
}
