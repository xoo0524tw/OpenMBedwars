package de.marcely.bedwars.api.impl.shop.upgrade;

import de.marcely.bedwars.core.Registry.PluginEntry;
import de.marcely.bedwars.api.GameAPI;
import de.marcely.bedwars.api.arena.Arena;
import de.marcely.bedwars.api.arena.Team;
import de.marcely.bedwars.api.game.spawner.DropType;
import de.marcely.bedwars.api.game.upgrade.Upgrade;
import de.marcely.bedwars.api.game.upgrade.UpgradeLevel;
import de.marcely.bedwars.api.game.upgrade.UpgradeState;
import de.marcely.bedwars.api.game.upgrade.UpgradeTriggerHandler;
import de.marcely.bedwars.tools.Validate;
import java.util.Optional;
import lombok.Generated;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import de.marcely.bedwars.compat.BukkitUtil;
import de.marcely.bedwars.config.shop.UpgradeShopConfig;
import de.marcely.bedwars.core.Registry;

public final class ImplUpgradeLevel implements UpgradeLevel {
   private final Upgrade upgrade;
   private final int level;
   private String triggerHandlerId = "UNDEFINED";
   private UpgradeTriggerHandler triggerHandler;
   private ItemStack icon;
   private DropType priceDropType;
   private Integer forceSlot;
   private int regularPriceAmount = 1;
   private int duration = 0;
   private double amplifier = 1.0;

   public ImplUpgradeLevel(Upgrade var1, int var2, String var3, ItemStack var4, DropType var5, int var6, int var7, double var8) {
      this.upgrade = var1;
      this.level = var2;
      this.icon = var4;
      this.priceDropType = var5;
      this.regularPriceAmount = var6;
      this.duration = var7;
      this.amplifier = var8;
      this.setTriggerHandlerId(var3);
   }

   public ImplUpgradeLevel(Upgrade var1, int var2) {
      this.upgrade = var1;
      this.level = var2;
   }

   public ItemStack getIcon() {
      return this.icon == null ? null : this.icon.clone();
   }

   public void setIcon(ItemStack var1) {
      Validate.notNull(var1, "icon");
      Validate.isTrue(var1.getType() != Material.AIR, "icon may not be AIR");
      this.icon = var1.clone();
   }

   public void setPriceDropType(DropType var1) {
      Validate.notNull(var1, "dropType");
      this.priceDropType = var1;
   }

   public int getPriceAmount(Player var1) {
      Validate.notNull(var1, "player");
      Arena var2 = GameAPI.get().getArenaByPlayer(var1);
      Team var3 = var2 != null ? var2.getPlayerTeam(var1) : null;
      return var2 != null && var3 != null ? this.getPriceAmount(var2, var3) : this.regularPriceAmount;
   }

   public int getPriceAmount(Arena var1, Team var2) {
      Validate.notNull(var1, "arena");
      Validate.notNull(var2, "team");
      if (!this.upgrade.isPriceAutoScaling()) {
         return this.regularPriceAmount;
      }

      UpgradeState var3 = var1.getUpgradeState(var2);
      int var4 = var3 != null ? var3.getQueuedTraps().size() : 0;
      if (var3 != null && var4 >= 1) {
         boolean var5 = var4 >= UpgradeShopConfig.maxTrapsQueueable;
         int var6 = var5 ? var4 : var4 + 1;
         int var7 = this.regularPriceAmount;

         for (int var8 = 1; var8 < var6; var8++) {
            var7 += var7;
         }

         return var7;
      } else {
         return this.regularPriceAmount;
      }
   }

   public boolean isTrap() {
      UpgradeTriggerHandler var1 = this.getTriggerHandler();
      return var1 != null && var1.isTrap();
   }

   public void setTriggerHandler(UpgradeTriggerHandler var1) {
      Validate.notNull(var1, "handler");
      Validate.isTrue(var1.isRegistered(), "handler is not registered");
      this.triggerHandler = var1;
      this.triggerHandlerId = var1.getId();
   }

   public void setTriggerHandlerId(String var1) {
      Validate.notNull(var1, "handlerId");
      Optional var2 = Registry.UPGRADE_TRIGGER_HANDLER.get(var1);
      if (var2.isPresent()) {
         this.setTriggerHandler((UpgradeTriggerHandler)((PluginEntry)var2.get()).get());
      } else {
         this.triggerHandler = null;
         this.triggerHandlerId = var1;
      }
   }

   public boolean canAfford(Player var1) {
      Validate.notNull(var1, "player");
      if (this.priceDropType == null) {
         return false;
      }

      if (this.priceDropType.getCustomHandler() != null) {
         try {
            return this.priceDropType.getCustomHandler().getHoldingAmount(var1) >= this.getPriceAmount(var1);
         } catch (Exception var9) {
            var9.printStackTrace();
            return false;
         }
      } else {
         ItemStack[] var2 = BukkitUtil.getAllPlayerItems(var1);
         int var3 = Integer.MAX_VALUE;

         for (ItemStack var7 : this.priceDropType.getDroppingMaterials()) {
            int var8 = BukkitUtil.countItems(var2, var7);
            if (var8 == 0) {
               return false;
            }

            var3 = Math.min(var3, var8);
         }

         return var3 >= this.getPriceAmount(var1);
      }
   }

   @Generated
   public Upgrade getUpgrade() {
      return this.upgrade;
   }

   @Generated
   public int getLevel() {
      return this.level;
   }

   @Generated
   public String getTriggerHandlerId() {
      return this.triggerHandlerId;
   }

   @Generated
   public UpgradeTriggerHandler getTriggerHandler() {
      return this.triggerHandler;
   }

   @Generated
   public DropType getPriceDropType() {
      return this.priceDropType;
   }

   @Generated
   public Integer getForceSlot() {
      return this.forceSlot;
   }

   @Generated
   public int getRegularPriceAmount() {
      return this.regularPriceAmount;
   }

   @Generated
   public int getDuration() {
      return this.duration;
   }

   @Generated
   public double getAmplifier() {
      return this.amplifier;
   }

   @Generated
   public void setForceSlot(Integer var1) {
      this.forceSlot = var1;
   }

   @Generated
   public void setRegularPriceAmount(int var1) {
      this.regularPriceAmount = var1;
   }

   @Generated
   public void setDuration(int var1) {
      this.duration = var1;
   }

   @Generated
   public void setAmplifier(double var1) {
      this.amplifier = var1;
   }
}
