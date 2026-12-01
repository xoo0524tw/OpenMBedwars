package de.marcely.bedwars.arena.spawner;

import de.marcely.bedwars.core.Registry.PluginEntry;
import de.marcely.bedwars.api.arena.PerArenaExpression;
import de.marcely.bedwars.api.game.spawner.CustomDropTypeHandler;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.Validate;
import de.marcely.bedwars.tools.VarParticle;
import de.marcely.bedwars.tools.VarSound;
import java.util.Optional;
import lombok.Generated;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import de.marcely.bedwars.compat.BukkitUtil;
import de.marcely.bedwars.compat.material.ItemStackUtil;
import de.marcely.bedwars.core.Registry;
import de.marcely.bedwars.message.Message;

public final class DropType implements de.marcely.bedwars.api.game.spawner.DropType {
   private static final ItemStack DEFAULT_ICON = new ItemStack(Material.STONE);
   private final String id;
   private String configName;
   private String configPluralName;
   private ItemStack icon = DEFAULT_ICON;
   public ItemStack[] droppingMaterials = new ItemStack[0];
   private ItemStack[] configDroppingMaterials = new ItemStack[0];
   private ItemStack hologramMaterial;
   private PerArenaExpression<Double> dropDuration = PerArenaExpression.constNumber(1.0);
   private PerArenaExpression<Integer> dropAmount = PerArenaExpression.constNumber(1);
   private PerArenaExpression<Integer> maxNearbyItems = PerArenaExpression.constNumber(-1);
   private PerArenaExpression<Integer> spawnAtStart = PerArenaExpression.constNumber(0);
   private VarSound spawnSound;
   private VarParticle spawnEffect;
   private int spawnRadius;
   private boolean tranquil;
   private boolean merging;
   private CustomDropTypeHandler customHandler;
   private String customHandlerId;
   private ConfigurationSection customHandlerConfig;

   public DropType(String var1, String var2, String var3) {
      Validate.notNull(var1, "id");
      Validate.notNull(var2, "configName");
      this.id = var1;
      this.configName = var2;
      this.configPluralName = var3 != null ? var3 : var2;
   }

   public String getName(CommandSender var1) {
      return Message.ofString(this.configName).done(var1);
   }

   public String getName(@Nullable CommandSender var1, int var2) {
      return var2 > 1 ? this.getPluralName(var1) : this.getName(var1);
   }

   public String getPluralName(@Nullable CommandSender var1) {
      return Message.ofString(this.configPluralName).done(var1);
   }

   public void setConfigName(String var1) {
      Validate.notNull(var1, "name");
      if (!this.configName.equals(var1)) {
         this.configName = var1;
         this.setConfigDroppingMaterials(this.configDroppingMaterials);
      }
   }

   public void setConfigPluralName(String var1) {
      Validate.notNull(var1, "name");
      if (!this.configPluralName.equals(var1)) {
         this.configPluralName = var1;
         this.setConfigDroppingMaterials(this.configDroppingMaterials);
      }
   }

   public ItemStack[] getDroppingMaterials() {
      ItemStack[] var1 = new ItemStack[this.droppingMaterials.length];

      for (int var2 = 0; var2 < this.droppingMaterials.length; var2++) {
         var1[var2] = this.droppingMaterials[var2].clone();
      }

      return var1;
   }

   public ItemStack[] getConfigDroppingMaterials() {
      ItemStack[] var1 = new ItemStack[this.configDroppingMaterials.length];

      for (int var2 = 0; var2 < this.configDroppingMaterials.length; var2++) {
         var1[var2] = this.configDroppingMaterials[var2].clone();
      }

      return var1;
   }

   public void setConfigDroppingMaterials(ItemStack[] var1) {
      Validate.notNullDeep(var1, "droppingMaterials");
      this.configDroppingMaterials = new ItemStack[var1.length];
      this.droppingMaterials = new ItemStack[var1.length];

      for (int var2 = 0; var2 < var1.length; var2++) {
         ItemStack var3 = (this.configDroppingMaterials[var2] = var1[var2].clone()).clone();
         ItemMeta var4 = var3.getItemMeta();
         if (var4.hasDisplayName()) {
            if (var4.getDisplayName().equals("%VANILLA%")) {
               var4.setDisplayName("");
            }
         } else {
            var4.setDisplayName(this.getName());
         }

         var3.setItemMeta(var4);
         this.droppingMaterials[var2] = var3;
      }
   }

   public ItemStack getIcon() {
      return this.icon.clone();
   }

   public void setDropDuration(PerArenaExpression<Double> var1) {
      Validate.notNull(var1, "perArenaExpression");
      this.dropDuration = var1;
   }

   public void setDropAmount(PerArenaExpression<Integer> var1) {
      Validate.notNull(var1, "perArenaExpression");
      this.dropAmount = var1;
   }

   public void setIcon(ItemStack var1) {
      Validate.notNull(var1, "icon");
      this.icon = var1.clone();
   }

   public ItemStack getHologramMaterial() {
      return this.hologramMaterial != null ? this.hologramMaterial.clone() : null;
   }

   public void setHologramMaterial(ItemStack var1) {
      this.hologramMaterial = var1 != null ? var1.clone() : null;
   }

   public void setMaxNearbyItems(PerArenaExpression<Integer> var1) {
      Validate.notNull(var1, "perArenaExpression");
      this.maxNearbyItems = var1;
   }

   public void setSpawnAtStart(PerArenaExpression<Integer> var1) {
      Validate.notNull(var1, "perArenaExpression");
      this.spawnAtStart = var1;
   }

   public void setCustomHandlerId(String var1) {
      if (var1 == null) {
         this.customHandler = null;
         this.customHandlerId = null;
      } else {
         Optional<PluginEntry<CustomDropTypeHandler>> var2 = Registry.CUSTOM_DROP_TYPE_HANDLER.get(var1);
         this.customHandlerId = var1;
         this.customHandler = var2.map(PluginEntry::get).orElse(null);
      }
   }

   public void setCustomHandler(CustomDropTypeHandler var1) {
      if (var1 == null) {
         this.customHandler = null;
         this.customHandlerId = null;
      } else {
         Optional var2 = Registry.CUSTOM_DROP_TYPE_HANDLER.get(var1.getId());
         if (!var2.isPresent() || ((CustomDropTypeHandler)((PluginEntry)var2.get()).get()).equals(var1)) {
            this.customHandler = var1;
            this.customHandlerId = var1.getId();
         }
      }
   }

   public int getHoldingAmount(Player var1) {
      if (this.customHandler != null) {
         try {
            return this.customHandler.getHoldingAmount(var1);
         } catch (Exception var3) {
            var3.printStackTrace();
            return 0;
         }
      } else {
         return this.countMatchingSets(BukkitUtil.getAllPlayerItems(var1));
      }
   }

   private int countMatchingSets(ItemStack[] var1) {
      int var2 = Integer.MAX_VALUE;

      for (ItemStack var6 : this.droppingMaterials) {
         int var7 = BukkitUtil.countItems(var1, var6);
         int var8 = var7 / var6.getAmount();
         if (var8 == 0) {
            return 0;
         }

         var2 = Math.min(var2, var8);
      }

      return var2 != Integer.MAX_VALUE ? var2 : 0;
   }

   public boolean isRegistered() {
      return Registry.DROP_TYPE.containsEntry(this.id, this);
   }

   @Nullable
   public static DropType findByNameOrId(String var0, @Nullable CommandSender var1) {
      Optional var2 = Registry.DROP_TYPE.get(var0);
      if (var2.isPresent()) {
         return (DropType)var2.get();
      }

      for (DropType var4 : Registry.DROP_TYPE.getValues()) {
         if (ChatColor.stripColor(var4.getName(var1)).equalsIgnoreCase(var0)) {
            return var4;
         }
      }

      return null;
   }

   @Nullable
   public static DropType findByItemStack(ItemStack var0) {
      for (DropType var2 : Registry.DROP_TYPE.getValues()) {
         for (ItemStack var6 : var2.getDroppingMaterials()) {
            if (ItemStackUtil.isSimilarItem(var6, var0)) {
               return var2;
            }
         }
      }

      return null;
   }

   @Generated
   public String getId() {
      return this.id;
   }

   @Generated
   public String getConfigName() {
      return this.configName;
   }

   @Generated
   public String getConfigPluralName() {
      return this.configPluralName;
   }

   @Generated
   public PerArenaExpression<Double> getDropDuration() {
      return this.dropDuration;
   }

   @Generated
   public PerArenaExpression<Integer> getDropAmount() {
      return this.dropAmount;
   }

   @Generated
   public PerArenaExpression<Integer> getMaxNearbyItems() {
      return this.maxNearbyItems;
   }

   @Generated
   public PerArenaExpression<Integer> getSpawnAtStart() {
      return this.spawnAtStart;
   }

   @Generated
   public VarSound getSpawnSound() {
      return this.spawnSound;
   }

   @Generated
   public void setSpawnSound(VarSound var1) {
      this.spawnSound = var1;
   }

   @Generated
   public VarParticle getSpawnEffect() {
      return this.spawnEffect;
   }

   @Generated
   public void setSpawnEffect(VarParticle var1) {
      this.spawnEffect = var1;
   }

   @Generated
   public int getSpawnRadius() {
      return this.spawnRadius;
   }

   @Generated
   public void setSpawnRadius(int var1) {
      this.spawnRadius = var1;
   }

   @Generated
   public boolean isTranquil() {
      return this.tranquil;
   }

   @Generated
   public void setTranquil(boolean var1) {
      this.tranquil = var1;
   }

   @Generated
   public boolean isMerging() {
      return this.merging;
   }

   @Generated
   public void setMerging(boolean var1) {
      this.merging = var1;
   }

   @Generated
   public CustomDropTypeHandler getCustomHandler() {
      return this.customHandler;
   }

   @Generated
   public String getCustomHandlerId() {
      return this.customHandlerId;
   }

   @Generated
   public ConfigurationSection getCustomHandlerConfig() {
      return this.customHandlerConfig;
   }

   @Generated
   public void setCustomHandlerConfig(ConfigurationSection var1) {
      this.customHandlerConfig = var1;
   }
}
