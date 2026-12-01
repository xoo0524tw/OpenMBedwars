package de.marcely.bedwars.game.inventory;

import de.marcely.bedwars.util.Base64Helper;
import de.marcely.bedwars.game.location.XYZW;
import de.marcely.bedwars.tools.NMSHelper;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

@Deprecated
public class PlayerData implements Serializable {
   private static final long serialVersionUID = -6702784113641141250L;
   private UUID uuid;
   private String inventory;
   private String inventory_armor;
   private boolean flying = false;
   private boolean ingame = false;
   private GameMode gamemode = GameMode.ADVENTURE;
   private int level = 0;
   private int food = 20;
   private float exp = 0.0F;
   private double health = 20.0;
   private List<String> activePotions = new ArrayList<>();
   private XYZW compassTarget = new XYZW((World)Bukkit.getWorlds().get(0), 0.0, 0.0, 0.0);

   public void applyToPlayer(Player var1) {
      int var2 = NMSHelper.get().getVersion() >= 9 ? 37 : 36;
      ItemStack[] var3 = Base64Helper.decodeItemStacks(this.inventory);
      if (var3.length > var2) {
         var3 = Arrays.copyOfRange(var3, 0, var2);
      }

      var1.getInventory().setContents(var3);
      var1.getInventory().setArmorContents(Base64Helper.decodeItemStacks(this.inventory_armor));
      var1.updateInventory();
      var1.setAllowFlight(this.flying);
      var1.setGameMode(this.gamemode);
      var1.setLevel(this.level);
      var1.setFoodLevel(this.food);
      var1.setExp(this.exp);
      var1.setHealth(this.health <= var1.getHealth() ? this.health : var1.getMaxHealth());
      var1.setCompassTarget(new Location(Bukkit.getWorld(this.compassTarget.world), this.compassTarget.x, this.compassTarget.y, this.compassTarget.z));
      if (this.activePotions.size() != 0) {
         for (String var5 : this.activePotions) {
            var1.addPotionEffect(Base64Helper.decodePotionEffect(var5));
         }
      }
   }

   public void setInventoryContents(ItemStack[] var1) {
      this.inventory = Base64Helper.encodeItemStacks(var1);
   }

   public void setInventoryArmorContents(ItemStack[] var1) {
      this.inventory_armor = Base64Helper.encodeItemStacks(var1);
   }

   public void setFlying(boolean var1) {
      this.flying = var1;
   }

   public void setGameMode(GameMode var1) {
      this.gamemode = var1;
   }

   public void setLevel(int var1) {
      this.level = var1;
   }

   public void setFoodLevel(int var1) {
      this.food = var1;
   }

   public void setExp(float var1) {
      this.exp = var1;
   }

   public void setHealth(double var1) {
      this.health = var1;
   }

   public void setActivePotions(List<String> var1) {
      this.activePotions = var1;
   }

   public void setIngame(boolean var1) {
      this.ingame = var1;
   }

   public UUID getUniqueId() {
      return this.uuid;
   }

   public ItemStack[] getInventoryContents() {
      return Base64Helper.decodeItemStacks(this.inventory);
   }

   public ItemStack[] getInventoryArmorContents() {
      return Base64Helper.decodeItemStacks(this.inventory_armor);
   }

   public boolean isFlying() {
      return this.flying;
   }

   public GameMode getGameMode() {
      return this.gamemode;
   }

   public int getLevel() {
      return this.level;
   }

   public int getFoodLevel() {
      return this.food;
   }

   public float getExp() {
      return this.exp;
   }

   public double getHealth() {
      return this.health;
   }

   public List<String> getActivePotions() {
      return this.activePotions;
   }

   public boolean isIngame() {
      return this.ingame;
   }
}
