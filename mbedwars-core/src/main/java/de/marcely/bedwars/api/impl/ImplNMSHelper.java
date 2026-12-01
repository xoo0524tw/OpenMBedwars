package de.marcely.bedwars.api.impl;

import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.ItemBuilder;
import de.marcely.bedwars.tools.LazyReference;
import de.marcely.bedwars.tools.NMSHelper;
import de.marcely.bedwars.tools.Validate;
import java.util.UUID;
import org.bukkit.Location;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.block.Skull;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.SkullMeta;
import org.bukkit.util.Vector;
import de.marcely.bedwars.compat.BukkitUtil;
import de.marcely.bedwars.compat.material.ItemStackUtil;
import de.marcely.bedwars.compat.Version;
import de.marcely.bedwars.nms.handler.VersionHandler12;

public final class ImplNMSHelper implements NMSHelper {
   public int getVersion() {
      return Version.getInfo().getMajorVersion();
   }

   public int getPatchVersion() {
      return Version.getInfo().getPatchVersion();
   }

   public int getRevision() {
      return Version.getInfo().getRevision();
   }

   public String getLocale(Player var1) {
      Validate.notNull(var1, "player");
      return Version.getHandler().getLocale(var1);
   }

   public ItemStack setGlowEffect(ItemStack var1, boolean var2) {
      Validate.notNull(var1, "is");
      LazyReference var3 = new LazyReference(var1::getItemMeta);
      ItemStackUtil.setGlowing(var1, var3, var2);
      if (var3.isCached()) {
         var1.setItemMeta((ItemMeta)var3.get());
      }

      return var1;
   }

   public void showTitle(Player var1, String var2, String var3, int var4, int var5, int var6) {
      Validate.notNull(var1, "player");
      Validate.notNull(var2, "title");
      Validate.notNull(var3, "subtitle");
      BukkitUtil.sendTitle(var1, var2, var3, var4, var5, var6);
   }

   public void showTitle(Player var1, String var2, String var3) {
      Validate.notNull(var1, "player");
      Validate.notNull(var2, "title");
      Validate.notNull(var3, "subtitle");
      BukkitUtil.sendTitle(var1, var2, var3);
   }

   public void showActionbar(Player var1, String var2) {
      Validate.notNull(var1, "player");
      Validate.notNull(var2, "text");
      Version.getHandler().sendActionBar(var1, var2);
   }

   public void setSkullTexture(Skull var1, String var2) {
      Validate.notNull(var1, "skull");
      Validate.notNull(var2, "texture");
      Version.getHandler().setSkullTexture(var1, var2, UUID.randomUUID());
   }

   @Nullable
   public String getSkullTexture(Skull var1) {
      Validate.notNull(var1, "skull");
      return Version.getHandler().getSkullTexture(var1);
   }

   public void setSkullTexture(SkullMeta var1, String var2) {
      Validate.notNull(var1, "skullMeta");
      Validate.notNull(var2, "texture");
      Version.getHandler().setSkullTexture(var1, var2, UUID.randomUUID());
   }

   @Nullable
   public String getSkullTexture(SkullMeta var1) {
      Validate.notNull(var1, "skullMeta");
      return Version.getHandler().getSkullTexture(var1);
   }

   public String getVanillaDeathMessage(Player var1) {
      Validate.notNull(var1, "player");
      return Version.getHandler().getDeathMessage(var1);
   }

   public void setEntityTarget(Entity var1, @Nullable Location var2) {
      Validate.notNull(var1, "hologram");
      Version.getHandler().navigateTo(var1, var2);
   }

   public void sendPacket(Player var1, Object var2) {
      Validate.notNull(var1, "player");
      Validate.notNull(var2, "message");
      Version.getHandler().sendPacket(var1, var2);
   }

   public float getAttackDamage(Player var1) {
      Validate.notNull(var1, "player");
      return Version.getHandler().getAttackDamage(var1);
   }

   @Nullable
   public Entity getEntityById(World var1, int var2) {
      Validate.notNull(var1, "world");
      return Version.getHandler().getEntityById(var1, var2);
   }

   public void simulateChestOpening(World var1, int var2, int var3, int var4) {
      Validate.notNull(var1, "world");
      Version.getHandler().simulateChestOpening(var1, var2, var3, var4);
   }

   public void simulateChestClosing(World var1, int var2, int var3, int var4) {
      Validate.notNull(var1, "world");
      Version.getHandler().simulateChestClosing(var1, var2, var3, var4);
   }

   public void setServerMotd(String var1) {
      Validate.notNull(var1, "motd");
      Version.getHandler().setMotd(var1);
   }

   public void playItemPickupAnimation(Entity var1, Entity var2, int var3) {
      Validate.notNull(var1, "entity");
      Validate.notNull(var2, "item");
      Version.getHandler().playPickupAnimation(var1, var2, var3);
   }

   public void simulatePlayerClickingRespawn(Player var1) {
      Validate.notNull(var1, "player");
      Version.getHandler().forceRespawn(var1);
   }

   public void setEntityMovementSpeed(LivingEntity var1, double var2) {
      Validate.notNull(var1, "entity");
      Version.getHandler().setMovementSpeed(var1, var2);
   }

   public void setEntityFollowRange(LivingEntity var1, double var2) {
      Validate.notNull(var1, "entity");
      Version.getHandler().setFollowRange(var1, var2);
   }

   public void setEntitySilent(Entity var1, boolean var2) {
      Validate.notNull(var1, "entity");
      Version.getHandler().setEntitySilent(var1, var2);
   }

   public void teleportWithoutEvent(Entity var1, Location var2) {
      Validate.notNull(var1, "entity");
      Validate.notNull(var2, "location");
      Version.getHandler().teleportWithoutEvent(var1, var2);
   }

   public double getItemDamage(ItemStack var1) {
      Validate.notNull(var1, "itemStack");
      return Version.getHandler().getEffectiveItemDamage(var1);
   }

   public ItemStack hideAttributes(ItemStack var1) {
      Validate.notNull(var1, "itemStack");
      return ItemBuilder.of(var1).hideAttributes().build();
   }

   public void sendWorldTimePacket(Player var1, long var2) {
      Validate.notNull(var1, "player");
      Version.getHandler().sendWorldTimePacket(var1, var2);
   }

   @Nullable
   public Sound getEntityDamageSound(Entity var1) {
      Validate.notNull(var1, "entity");
      String var2 = Version.getHandler().getHurtSound(var1);
      return var2 == null ? null : Version.getHandler().getSound(var2);
   }

   @Nullable
   public Sound getEntityDeathSound(Entity var1) {
      Validate.notNull(var1, "entity");
      String var2 = Version.getHandler().getDeathSound(var1);
      return var2 == null ? null : Version.getHandler().getSound(var2);
   }

   @Nullable
   public Sound getSoundByMinecraftName(String var1) {
      Validate.notNull(var1, "vanillaName");
      return Version.getHandler().getSound(var1);
   }

   public float getEntityWidth(Entity var1) {
      Validate.notNull(var1, "entity");
      return Version.getHandler().getEntityWidth(var1);
   }

   public float getEntityHeight(Entity var1) {
      Validate.notNull(var1, "entity");
      return Version.getHandler().getEntityHeight(var1);
   }

   public int getEffectInfiniteDuration() {
      return BukkitUtil.INFINITE_POTION_DURATION;
   }

   public void setFireballDirection(Entity var1, Vector var2, double var3) {
      Validate.notNull(var1, "fireball");
      Validate.notNull(var2, "direction");
      Version.getHandler().setFireballDirection(var1, var2, var3);
   }

   public boolean useFireworkBoost(Player var1, ItemStack var2) {
      Validate.notNull(var1, "player");
      Validate.notNull(var2, "is");
      if (Version.getInfo().isOlderThan(Version.R1_12)) {
         return false;
      }

      ((VersionHandler12)Version.getHandler()).fireworkBoost(var1, var2);
      return true;
   }

   public boolean isRunningPaper() {
      return Version.getInfo().isPaper();
   }
}
