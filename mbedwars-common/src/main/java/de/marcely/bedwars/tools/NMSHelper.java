package de.marcely.bedwars.tools;

import de.marcely.bedwars.api.BedwarsAPI;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import org.bukkit.Location;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.Skull;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.SkullMeta;
import org.bukkit.util.Vector;

public interface NMSHelper {
   int getVersion();

   int getPatchVersion();

   int getRevision();

   boolean isRunningPaper();

   String getLocale(Player var1);

   @Deprecated
   ItemStack setGlowEffect(ItemStack var1, boolean var2);

   void showTitle(Player var1, String var2, String var3, int var4, int var5, int var6);

   void showTitle(Player var1, String var2, String var3);

   void showActionbar(Player var1, String var2);

   void setSkullTexture(Skull var1, String var2);

   @Nullable
   String getSkullTexture(Skull var1);

   void setSkullTexture(SkullMeta var1, String var2);

   @Nullable
   String getSkullTexture(SkullMeta var1);

   String getVanillaDeathMessage(Player var1);

   void setEntityTarget(Entity var1, @Nullable Location var2);

   void sendPacket(Player var1, Object var2);

   float getAttackDamage(Player var1);

   @Nullable
   Entity getEntityById(World var1, int var2);

   void simulateChestOpening(World var1, int var2, int var3, int var4);

   default void simulateChestOpening(Block var1) {
      Validate.notNull(var1, "block");
      this.simulateChestOpening(var1.getWorld(), var1.getX(), var1.getY(), var1.getZ());
   }

   void simulateChestClosing(World var1, int var2, int var3, int var4);

   default void simulateChestClosing(Block var1) {
      Validate.notNull(var1, "block");
      this.simulateChestClosing(var1.getWorld(), var1.getX(), var1.getY(), var1.getZ());
   }

   void setServerMotd(String var1);

   void playItemPickupAnimation(Entity var1, Entity var2, int var3);

   void simulatePlayerClickingRespawn(Player var1);

   void setEntityMovementSpeed(LivingEntity var1, double var2);

   void setEntityFollowRange(LivingEntity var1, double var2);

   void setEntitySilent(Entity var1, boolean var2);

   void teleportWithoutEvent(Entity var1, Location var2);

   double getItemDamage(ItemStack var1);

   @Deprecated
   ItemStack hideAttributes(ItemStack var1);

   void sendWorldTimePacket(Player var1, long var2);

   @Nullable
   Sound getEntityDamageSound(Entity var1);

   @Nullable
   Sound getEntityDeathSound(Entity var1);

   @Nullable
   Sound getSoundByMinecraftName(String var1);

   float getEntityWidth(Entity var1);

   float getEntityHeight(Entity var1);

   int getEffectInfiniteDuration();

   void setFireballDirection(Entity var1, Vector var2, double var3);

   boolean useFireworkBoost(Player var1, ItemStack var2);

   static NMSHelper get() {
      return BedwarsAPI.getNMSHelper();
   }
}
