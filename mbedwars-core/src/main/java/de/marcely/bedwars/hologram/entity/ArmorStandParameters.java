package de.marcely.bedwars.hologram.entity;

import de.marcely.bedwars.api.world.hologram.HologramEquipment.Slot;
import de.marcely.bedwars.libraries.com.google.gson.JsonArray;
import de.marcely.bedwars.libraries.com.google.gson.JsonElement;
import de.marcely.bedwars.libraries.com.google.gson.JsonObject;
import java.util.Map.Entry;
import org.bukkit.entity.ArmorStand;
import org.bukkit.inventory.ItemStack;
import org.bukkit.util.EulerAngle;
import de.marcely.bedwars.compat.material.ItemStackUtil;
import de.marcely.bedwars.compat.Version;
import de.marcely.bedwars.core.Console;
import de.marcely.bedwars.util.Util;
import de.marcely.bedwars.hologram.packet.PacketHologramEquipment;
import de.marcely.bedwars.hologram.packet.PacketHologramParameters;

public final class ArmorStandParameters extends PacketHologramParameters {
   public String name = "";
   public final String rawJson;
   public float[] bodyRotation;
   public float[] leftLegRotation;
   public float[] rightLegRotation;
   public float[] leftArmRotation;
   public float[] rightArmRotation;
   public ItemStack helmetItem;
   public ItemStack chestplateItem;
   public ItemStack leggingsItem;
   public ItemStack bootsItem;
   public ItemStack leftHandItem;
   public ItemStack rightHandItem;
   public Boolean invisible;
   public Boolean noBasePlate;
   public Boolean small;
   public Boolean showArms;
   public Boolean marker;

   public ArmorStandParameters() {
      this(null);
   }

   public ArmorStandParameters(String var1) {
      this.rawJson = var1;
   }

   public ArmorStandParameters name(String var1) {
      this.name = var1;
      return this;
   }

   public ArmorStandParameters invisible(boolean var1) {
      this.invisible = var1;
      return this;
   }

   public ArmorStandParameters small(boolean var1) {
      this.small = var1;
      return this;
   }

   public String toJsonString() {
      JsonObject var1 = new JsonObject();
      this.writeFloatArray(var1, "body-rot", this.bodyRotation);
      this.writeFloatArray(var1, "left-leg-rot", this.leftLegRotation);
      this.writeFloatArray(var1, "right-leg-rot", this.rightLegRotation);
      this.writeFloatArray(var1, "left-arm-rot", this.leftArmRotation);
      this.writeFloatArray(var1, "right-arm-rot", this.rightArmRotation);
      if (this.helmetItem != null) {
         var1.addProperty("helmet-item", ItemStackUtil.serializeItemStack(this.helmetItem));
      }

      if (this.chestplateItem != null) {
         var1.addProperty("chestplate-item", ItemStackUtil.serializeItemStack(this.chestplateItem));
      }

      if (this.leggingsItem != null) {
         var1.addProperty("leggings-item", ItemStackUtil.serializeItemStack(this.leggingsItem));
      }

      if (this.bootsItem != null) {
         var1.addProperty("boots-item", ItemStackUtil.serializeItemStack(this.bootsItem));
      }

      if (this.leftHandItem != null) {
         var1.addProperty("left-hand-item", ItemStackUtil.serializeItemStack(this.leftHandItem));
      }

      if (this.rightHandItem != null) {
         var1.addProperty("right-hand-item", ItemStackUtil.serializeItemStack(this.rightHandItem));
      }

      if (this.invisible) {
         var1.addProperty("invisible", true);
      }

      if (this.noBasePlate) {
         var1.addProperty("no-base-plate", true);
      }

      if (this.small) {
         var1.addProperty("small", true);
      }

      if (this.showArms) {
         var1.addProperty("show-arms", true);
      }

      return Util.GSON.toJson(var1);
   }

   private void writeFloatArray(JsonObject var1, String var2, float[] var3) {
      for (float var7 : var3) {
         if (var7 != 0.0F) {
            JsonArray var8 = new JsonArray();

            for (float var12 : var3) {
               var8.add(var12);
            }

            var1.add(var2, var8);
         }
      }
   }

   public static ArmorStandParameters parseJson(String var0) {
      return fromJson((JsonObject)Util.GSON.fromJson(var0, JsonObject.class));
   }

   public static ArmorStandParameters fromJson(JsonObject var0) {
      ArmorStandParameters var1 = new ArmorStandParameters(var0.toString());
      var1.marker = false;

      for (Entry var3 : var0.entrySet()) {
         String var4 = ((String)var3.getKey()).toLowerCase();

         try {
            applyJsonProperty(var1, var4, (JsonElement)var3.getValue());
         } catch (ClassCastException var6) {
            Console.warnConfig("ENTITY TYPE ARMORSTAND: The parameter '" + var4 + "' has a wrong type. Please read the wiki for proper installation", "Main");
         } catch (Exception var7) {
            Console.warnConfig("ENTITY TYPE ARMORSTAND: An error occurred while parsing parameter '" + var4 + "':", "Main");
            var7.printStackTrace();
         }
      }

      return var1;
   }

   private static void applyJsonProperty(ArmorStandParameters var0, String var1, JsonElement var2) {
      switch (var1) {
         case "body-rot":
            var0.bodyRotation = parseFloatArray(3, var2);
            break;
         case "left-leg-rot":
            var0.leftLegRotation = parseFloatArray(3, var2);
            break;
         case "right-leg-rot":
            var0.rightLegRotation = parseFloatArray(3, var2);
            break;
         case "left-arm-rot":
            var0.leftArmRotation = parseFloatArray(3, var2);
            break;
         case "right-arm-rot":
            var0.rightArmRotation = parseFloatArray(3, var2);
            break;
         case "helmet-item":
            var0.helmetItem = ItemStackUtil.parseItemStack(var2.getAsString());
            break;
         case "chestplate-item":
            var0.chestplateItem = ItemStackUtil.parseItemStack(var2.getAsString());
            break;
         case "leggings-item":
            var0.leggingsItem = ItemStackUtil.parseItemStack(var2.getAsString());
            break;
         case "boots-item":
            var0.bootsItem = ItemStackUtil.parseItemStack(var2.getAsString());
            break;
         case "left-hand-item":
            var0.leftHandItem = ItemStackUtil.parseItemStack(var2.getAsString());
            break;
         case "right-hand-item":
            var0.rightHandItem = ItemStackUtil.parseItemStack(var2.getAsString());
            break;
         case "invisible":
            var0.invisible = var2.getAsBoolean();
            break;
         case "no-base-plate":
            var0.noBasePlate = var2.getAsBoolean();
            break;
         case "small":
            var0.small = var2.getAsBoolean();
            break;
         case "show-arms":
            var0.showArms = var2.getAsBoolean();
            break;
         default:
            Console.warnConfig("ENTITY TYPE ARMORSTAND: Unknown parameter '" + var1 + "':", "Main");
      }
   }

   private static float[] parseFloatArray(int var0, JsonElement var1) {
      JsonArray var2 = var1.getAsJsonArray();
      if (var2.size() != var0) {
         throw new ClassCastException();
      }

      float[] var3 = new float[var0];

      for (int var4 = 0; var4 < var0; var4++) {
         var3[var4] = var2.get(var4).getAsFloat();
      }

      return var3;
   }

   public void applyTo(ArmorStand var1, de.marcely.bedwars.hologram.entity.ArmorStand var2) {
      PacketHologramEquipment var3 = var2.getEquipmentImpl();
      if (this.bodyRotation != null) {
         var1.setBodyPose(new EulerAngle(this.bodyRotation[0], this.bodyRotation[1], this.bodyRotation[2]));
      }

      if (this.leftLegRotation != null) {
         var1.setLeftLegPose(new EulerAngle(this.leftLegRotation[0], this.leftLegRotation[1], this.leftLegRotation[2]));
      }

      if (this.rightLegRotation != null) {
         var1.setRightLegPose(new EulerAngle(this.rightLegRotation[0], this.rightLegRotation[1], this.rightLegRotation[2]));
      }

      if (this.leftArmRotation != null) {
         var1.setLeftArmPose(new EulerAngle(this.leftArmRotation[0], this.leftArmRotation[1], this.leftArmRotation[2]));
      }

      if (this.rightArmRotation != null) {
         var1.setRightArmPose(new EulerAngle(this.rightArmRotation[0], this.rightArmRotation[1], this.rightArmRotation[2]));
      }

      if (this.helmetItem != null) {
         var3.setItem(Slot.HELMET, this.helmetItem);
      }

      if (this.chestplateItem != null) {
         var3.setItem(Slot.CHESTPLATE, this.chestplateItem);
      }

      if (this.leggingsItem != null) {
         var3.setItem(Slot.LEGGINGS, this.leggingsItem);
      }

      if (this.bootsItem != null) {
         var3.setItem(Slot.BOOTS, this.bootsItem);
      }

      if (Version.getInfo().getMajorVersion() >= 9 && this.leftHandItem != null) {
         var3.setItem(Slot.OFF_HAND, this.leftHandItem);
      }

      if (this.rightHandItem != null) {
         var3.setItem(Slot.MAIN_HAND, this.rightHandItem);
      }

      if (this.invisible != null && this.invisible) {
         var1.setVisible(false);
      }

      if (this.noBasePlate != null && this.noBasePlate) {
         var1.setBasePlate(false);
      }

      if (this.small != null && this.small) {
         var1.setSmall(true);
      }

      if (this.showArms != null && this.showArms) {
         var1.setArms(true);
      }

      if (this.marker != null && this.marker) {
         var1.setMarker(true);
      }
   }
}
