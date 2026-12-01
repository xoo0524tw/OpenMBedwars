package de.marcely.bedwars.storage.inventory;

import java.util.ArrayList;
import java.util.UUID;
import java.util.Map.Entry;
import java.util.function.BiFunction;
import java.util.function.Function;
import lombok.Generated;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import de.marcely.bedwars.compat.BukkitUtil;
import de.marcely.bedwars.compat.Version;
import de.marcely.bedwars.core.Console;
import de.marcely.bedwars.nbt.BooleanValue;
import de.marcely.bedwars.nbt.value.ByteValue;
import de.marcely.bedwars.nbt.value.CollectionValue;
import de.marcely.bedwars.nbt.CompoundValue;
import de.marcely.bedwars.nbt.value.FloatValue;
import de.marcely.bedwars.nbt.value.IntValue;
import de.marcely.bedwars.nbt.value.LongValue;
import de.marcely.bedwars.nbt.value.StringValue;
import de.marcely.bedwars.nbt.ValueBase;
import de.marcely.bedwars.nbt.ValueType;
import de.marcely.bedwars.nms.Attribute;
import de.marcely.bedwars.nms.handler.VersionHandler20;
import de.marcely.bedwars.util.ReflectionUtil;

public final class InventoryData {
   private final InventoryDataProvider provider;
   private final UUID id;
   private boolean storedIngame = false;
   private CompoundValue data;

   public InventoryData(InventoryDataProvider var1, UUID var2) {
      this(var1, var2, new CompoundValue());
   }

   public InventoryData(InventoryDataProvider var1, UUID var2, CompoundValue var3) {
      this.provider = var1;
      this.id = var2;
      this.data = var3;
   }

   public void save() {
      this.provider.save(this);
   }

   public void captureSafe(Player var1) {
      try {
         this.capture(var1);
      } catch (Exception var3) {
         var3.printStackTrace();
      }
   }

   private static boolean usesItemComponents() {
      return Version.getInfo().isAtLeast(Version.R4_20);
   }

   public void capture(Player var1) { try {
      this.data.clear();
      this.data.put("Username", new StringValue(var1.getName()));
      this.data.put("FetchTime", new LongValue(System.currentTimeMillis()));
      this.data.put("UsesItemComponents", new BooleanValue(usesItemComponents()));
      CompoundValue var2 = new CompoundValue();
      var2.put("GameMode", new StringValue(var1.getGameMode().name()));
      var2.put("Health", new FloatValue((float)var1.getHealth()));
      var2.put("MaxHealth", new FloatValue((float)var1.getMaxHealth()));
      var2.put("Hunger", new IntValue(var1.getFoodLevel()));
      var2.put("Exhaustion", new FloatValue(var1.getExhaustion()));
      var2.put("Saturation", new FloatValue(var1.getSaturation()));
      var2.put("Level", new IntValue(var1.getLevel()));
      var2.put("LevelEXP", new FloatValue(var1.getExp()));
      var2.put("FallDistance", new FloatValue(var1.getFallDistance()));
      var2.put("FireTicks", new IntValue(var1.getFireTicks()));
      CollectionValue var3 = new CollectionValue();

      for (Attribute var6 : Version.getHandler().getAttributes(var1)) {
         var3.add(var6.toNbt());
      }

      var2.put("Attributes", var3);
      var2.put("Abilities", Version.getHandler().getPlayerAbilities(var1));
      var3 = new CollectionValue();

      for (PotionEffect var15 : var1.getActivePotionEffects()) {
         CompoundValue var17 = new CompoundValue();
         var17.put("Type", new StringValue(var15.getType().getName()));
         var17.put("Duration", new IntValue(var15.getDuration()));
         var17.put("Amplifier", new IntValue(var15.getAmplifier()));
         var17.put("IsAmbient", new BooleanValue(var15.isAmbient()));
         var17.put("HasParticles", new BooleanValue(var15.hasParticles()));
         if (Version.getInfo().getMajorVersion() >= 13) {
            boolean var7 = (Boolean)PotionEffect.class.getMethod("hasIcon").invoke(var15);
            var17.put("HasIcon", new BooleanValue(var7));
         }

         var3.add(var17);
      }

      var2.put("ActiveEffects", var3);
      CompoundValue var12 = new CompoundValue();
      PlayerInventory var14 = var1.getInventory();
      ItemStack[] var16 = var14.getArmorContents();
      CollectionValue var18 = new CollectionValue();
      CollectionValue var19 = new CollectionValue();
      BiFunction<ItemStack, Integer, CompoundValue> var8 = (var0, var1x) -> {
         if (var0 != null && var0.getType() != Material.AIR) {
            CompoundValue var2x = new CompoundValue();
            var2x.put("Slot", new ByteValue((byte)(var1x & 0xFF)));
            if (usesItemComponents()) {
               var2x.put("Data", ((VersionHandler20)Version.getHandler()).getItemComponentsNbt(var0));
            } else {
               var2x.put("Data", Version.getHandler().getItemNbt(var0));
            }

            return var2x;
         } else {
            return null;
         }
      };
      var12.put("Size", new ByteValue((byte)(var14.getSize() & 0xFF)));

      for (int var9 = 0; var9 < var14.getSize(); var9++) {
         CompoundValue var10 = (CompoundValue)var8.apply(var14.getItem(var9), var9);
         if (var10 != null) {
            var18.add(var10);
         }
      }

      for (int var20 = 0; var20 < var16.length; var20++) {
         CompoundValue var21 = (CompoundValue)var8.apply(var16[var20], var20);
         if (var21 != null) {
            var19.add(var21);
         }
      }

      var12.put("Content", var18);
      var12.put("ArmorContent", var19);
      var2.put("Inventory", var12);
      this.data.put("WorldData", var2);
    } catch (Throwable _st) { throw InventoryData._sneakyThrow(_st); } }

   public void applySafe(Player var1) {
      try {
         this.apply(var1);
      } catch (Exception var3) {
         var3.printStackTrace();
      }
   }

   public void apply(Player var1) {
      ValueBase var2 = this.data.get("UsesItemComponents", ValueType.BOOLEAN);
      boolean var3 = var2 != null && var2.asBoolean();

      for (Entry var5 : this.data.asEntries()) {
         switch ((String)var5.getKey()) {
            case "WorldData":
               this.applyWorldData(var1, (CompoundValue)var5.getValue(), var3);
         }
      }
   }

   private void applyWorldData(Player var1, CompoundValue var2, boolean var3) {
      for (Entry var5 : var2.asEntries()) {
         switch ((String)var5.getKey()) {
            case "GameMode":
               GameMode var9 = BukkitUtil.parseGameMode(((ValueBase)var5.getValue()).asString());
               if (var9 != null) {
                  var1.setGameMode(var9);
               } else {
                  var1.setGameMode(GameMode.ADVENTURE);
               }
               break;
            case "Health":
               float var8 = ((ValueBase)var5.getValue()).asFloat();
               if (var1.getMaxHealth() < var8) {
                  var1.setMaxHealth(var8);
               }

               var1.setHealth(var8);
               break;
            case "MaxHealth":
               var1.setMaxHealth(((ValueBase)var5.getValue()).asFloat());
               break;
            case "Hunger":
               var1.setFoodLevel(((ValueBase)var5.getValue()).asInt());
               break;
            case "Exhaustion":
               var1.setExhaustion(((ValueBase)var5.getValue()).asFloat());
               break;
            case "Saturation":
               var1.setSaturation(((ValueBase)var5.getValue()).asFloat());
               break;
            case "Level":
               var1.setLevel(((ValueBase)var5.getValue()).asInt());
               break;
            case "LevelEXP":
               var1.setExp(((ValueBase)var5.getValue()).asFloat());
               break;
            case "FallDistance":
               var1.setFallDistance(((ValueBase)var5.getValue()).asFloat());
               break;
            case "FireTicks":
               var1.setFireTicks(((ValueBase)var5.getValue()).asInt());
               break;
            case "Attributes":
               this.applyAttributes(var1, (CollectionValue)var5.getValue());
               break;
            case "Abilities":
               Version.getHandler().setPlayerAbilities(var1, (CompoundValue)var5.getValue());
               break;
            case "ActiveEffects":
               this.applyPotionEffects(var1, (CollectionValue)var5.getValue());
               break;
            case "Inventory":
               this.applyInventory(var1, (CompoundValue)var5.getValue(), var3);
         }
      }
   }

   private void applyAttributes(Player var1, CollectionValue var2) {
      ArrayList var3 = new ArrayList(var2.asList().size());

      for (ValueBase var5 : var2.asList()) {
         var3.add(Attribute.fromNbt((CompoundValue)var5));
      }

      Version.getHandler().setAttributes(var1, var3);
   }

   private void applyPotionEffects(Player var1, CollectionValue var2) { try {
      for (PotionEffect var4 : var1.getActivePotionEffects()) {
         var1.removePotionEffect(var4.getType());
      }

      for (ValueBase var18 : var2.asList()) {
         CompoundValue var5 = (CompoundValue)var18;
         PotionEffectType var6 = null;
         int var7 = 0;
         int var8 = 0;
         boolean var9 = false;
         boolean var10 = false;
         boolean var11 = false;

         for (Entry var13 : var5.asEntries()) {
            ValueBase var14 = (ValueBase)var13.getValue();
            switch ((String)var13.getKey()) {
               case "Type":
                  var6 = BukkitUtil.parsePotionEffectType(var14.asString());
                  break;
               case "Duration":
                  var7 = var14.asInt();
                  break;
               case "Amplifier":
                  var8 = var14.asInt();
                  break;
               case "IsAmbient":
                  var9 = var14.asBoolean();
                  break;
               case "HasParticles":
                  var10 = var14.asBoolean();
                  break;
               case "HasIcon":
                  var11 = var14.asBoolean();
            }
         }

         if (var6 != null) {
            PotionEffect var19 = new PotionEffect(var6, var7, var8, var9);
            if (var10) {
               ReflectionUtil.getDeclaredField(var19.getClass(), "particles").set(var19, var10);
            }

            if (Version.getInfo().getMajorVersion() >= 13 && var11) {
               ReflectionUtil.getDeclaredField(var19.getClass(), "icon").set(var19, var11);
            }

            var1.addPotionEffect(var19, true);
         }
      }
    } catch (Throwable _st) { throw InventoryData._sneakyThrow(_st); } }

   private void applyInventory(Player var1, CompoundValue var2, boolean var3) {
      if (var3 && !usesItemComponents()) {
         Console.warn("Failed to apply stored player inventory as it has been downgraded from 1.20.5 where item components aren't supported.");
      } else {
         if (!var3 && usesItemComponents()) {
            Console.info("Stored player inventory uses NBT instead of components. We are converting them over to 1.20.5's new system...");
         }

         PlayerInventory var4 = var1.getInventory();
         CollectionValue var5 = (CollectionValue)var2.get("Content", CollectionValue.class);
         CollectionValue var6 = (CollectionValue)var2.get("ArmorContent", CollectionValue.class);
         ItemStack[] var7 = new ItemStack[var4.getArmorContents().length];
         Function<CompoundValue, ItemStack> var8 = var1x -> {
            CompoundValue var2x = (CompoundValue)var1x.get("Data", CompoundValue.class);
            return var3 ? ((VersionHandler20)Version.getHandler()).itemFromComponentsNbt(var2x) : Version.getHandler().itemFromNbt(var2x);
         };
         var4.clear();

         for (ValueBase var10 : var5.asList()) {
            CompoundValue var11 = (CompoundValue)var10;
            int var12 = var11.get("Slot").asByte() & 255;
            if (var12 < var4.getSize() && var12 >= 0) {
               var4.setItem(var12, (ItemStack)var8.apply(var11));
            }
         }

         for (ValueBase var14 : var6.asList()) {
            CompoundValue var15 = (CompoundValue)var14;
            int var16 = var15.get("Slot").asByte() & 255;
            if (var16 < var7.length && var16 >= 0) {
               var7[var16] = (ItemStack)var8.apply(var15);
            }
         }

         var4.setArmorContents(var7);
      }
   }

   @Generated
   public UUID getId() {
      return this.id;
   }

   @Generated
   public boolean isStoredIngame() {
      return this.storedIngame;
   }

   @Generated
   public void setStoredIngame(boolean var1) {
      this.storedIngame = var1;
   }

   @Generated
   public CompoundValue getData() {
      return this.data;
   }

   @Generated
   public void setData(CompoundValue var1) {
      this.data = var1;
   }

   @SuppressWarnings("unchecked")
   private static <E extends Throwable> RuntimeException _sneakyThrow(Throwable _e) throws E {
      throw (E)_e;
   }
}
