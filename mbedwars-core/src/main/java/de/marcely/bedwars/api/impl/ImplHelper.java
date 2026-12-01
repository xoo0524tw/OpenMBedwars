package de.marcely.bedwars.api.impl;

import de.marcely.bedwars.api.hook.NicknamingHook;
import de.marcely.bedwars.libraries.com.google.gson.JsonObject;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.Either;
import de.marcely.bedwars.tools.Helper;
import de.marcely.bedwars.tools.ItemBuilder;
import de.marcely.bedwars.tools.Pair;
import de.marcely.bedwars.tools.Skin;
import de.marcely.bedwars.tools.Validate;
import java.io.InputStream;
import java.io.OutputStream;
import java.math.BigDecimal;
import java.util.Collection;
import java.util.Iterator;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.Consumer;
import java.util.function.Predicate;
import org.bukkit.ChatColor;
import org.bukkit.Chunk;
import org.bukkit.DyeColor;
import org.bukkit.Effect;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.OfflinePlayer;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.potion.PotionType;
import de.marcely.bedwars.compat.BukkitUtil;
import de.marcely.bedwars.compat.material.ItemStackUtil;
import de.marcely.bedwars.compat.material.MaterialDyeGroup;
import de.marcely.bedwars.compat.material.MaterialTag;
import de.marcely.bedwars.compat.material.MaterialUtil;
import de.marcely.bedwars.compat.Version;
import de.marcely.bedwars.compat.VersionInfo;
import de.marcely.bedwars.core.Registry;
import de.marcely.bedwars.core.Service;
import de.marcely.bedwars.hook.bedrock.BedrockHook;
import de.marcely.bedwars.hook.placeholder.PlaceholderHook;
import de.marcely.bedwars.nbt.CompoundValue;
import de.marcely.bedwars.nbt.ValueJSON;
import de.marcely.bedwars.nms.handler.VersionHandler19;
import de.marcely.bedwars.nms.handler.VersionHandler9;
import de.marcely.bedwars.util.BlockUtil;
import de.marcely.bedwars.util.ColorUtil;
import de.marcely.bedwars.util.io.IOUtil;
import de.marcely.bedwars.util.StringUtil;
import de.marcely.bedwars.util.Util;

public final class ImplHelper implements Helper {
   public int getJavaVersion() {
      return Util.getJavaVersion();
   }

   @Nullable
   public Integer parseInt(String var1) {
      return StringUtil.parseInt(var1);
   }

   @Nullable
   public Long parseLong(String var1) {
      return StringUtil.parseLong(var1);
   }

   @Nullable
   public Double parseDouble(String var1) {
      return StringUtil.parseDouble(var1);
   }

   public String formatNumber(long var1) {
      return StringUtil.formatNumber(var1);
   }

   public String formatNumber(double var1) {
      return StringUtil.formatNumber(var1);
   }

   public String formatNumber(BigDecimal var1) {
      Validate.notNull(var1, "number");
      return StringUtil.formatNumber(var1);
   }

   public String formatDuration(long var1) {
      return StringUtil.formatDuration(var1);
   }

   @Nullable
   public Double evaluateString(String var1) {
      Validate.notNull(var1, "string");
      return StringUtil.evalDouble(var1);
   }

   @Nullable
   public ItemStack parseItemStack(String var1) {
      Validate.notNull(var1, "string");
      return ItemStackUtil.parseItemStack(var1);
   }

   public String composeItemStack(ItemStack var1) {
      return ItemStackUtil.serializeItemStack(var1);
   }

   public ItemStack dye(ItemStack var1, DyeColor var2) {
      Validate.notNull(var1, "itemStack");
      Validate.notNull(var2, "color");
      return ItemBuilder.of(var1).dye(var2).build();
   }

   public void setUnbreakable(ItemMeta var1, boolean var2) {
      Validate.notNull(var1, "itemMeta");
      ItemStackUtil.setUnbreakable(var1, var2);
   }

   public String replacePAPIPlaceholders(String var1, Player var2) {
      Validate.notNull(var1, "str");

      for (PlaceholderHook var4 : Service.hookManager.getHooks(PlaceholderHook.class)) {
         var1 = var4.replacePlaceholders(var2, var1);
      }

      return var1;
   }

   @Nullable
   public String getPlayerNickName(Player var1) {
      Validate.notNull(var1, "player");

      for (NicknamingHook var3 : Registry.NICKNAMING_HOOK.getKeys()) {
         String var4 = var3.getNickname(var1);
         if (var4 != null) {
            return var4;
         }
      }

      return null;
   }

   public String replaceFirst(String var1, String var2, String var3) {
      Validate.notNull(var1, "str");
      Validate.notNull(var2, "target");
      Validate.notNull(var3, "replace");
      return StringUtil.replaceFirst(var1, var2, var3);
   }

   public String replaceLast(String var1, String var2, String var3) {
      Validate.notNull(var1, "str");
      Validate.notNull(var2, "target");
      Validate.notNull(var3, "replace");
      return StringUtil.replaceLast(var1, var2, var3);
   }

   public String[] split(String var1, char var2) {
      Validate.notNull(var1, "str");
      return StringUtil.split(var1, var2);
   }

   public String remove(String var1, char var2) {
      Validate.notNull(var1, "str");
      return StringUtil.remove(var1, var2);
   }

   public String getNickedPlayerRealName(Player var1) {
      Validate.notNull(var1, "player");
      return BukkitUtil.getRealName(var1);
   }

   public String getPlayerDisplayName(Player var1) {
      Validate.notNull(var1, "player");
      return BukkitUtil.getPlayerDisplayName(var1);
   }

   @Nullable
   public Player getPlayerByName(String var1) {
      Validate.notNull(var1, "name");
      return BukkitUtil.getPlayerByRealName(var1);
   }

   public boolean isBedrockPlayer(UUID var1) {
      Validate.notNull(var1, "uuid");
      Iterator var2 = Service.hookManager.getHooks(BedrockHook.class).iterator();
      if (var2.hasNext()) {
         BedrockHook var3 = (BedrockHook)var2.next();
         return var3.isBedrockPlayer(var1);
      } else {
         return false;
      }
   }

   public boolean isBedrockPlayer(OfflinePlayer var1) {
      Validate.notNull(var1, "player");
      return this.isBedrockPlayer(var1.getUniqueId());
   }

   @Nullable
   public EntityType getEntityTypeByName(String var1) {
      Validate.notNull(var1, "name");
      return BukkitUtil.parseEntityType(var1);
   }

   public int copy(InputStream var1, OutputStream var2) {
      Validate.notNull(var1, "is");
      Validate.notNull(var2, "os");
      return IOUtil.copy(var1, var2);
   }

   public JsonObject parseSNBTAsJson(String var1) {
      Validate.notNull(var1, "nbt");

      try {
         return (JsonObject)ValueJSON.toJson(Version.getHandler().parseNbt(var1));
      } catch (Exception var3) {
         throw new IllegalArgumentException(var3);
      }
   }

   public String composeJsonAsSNBT(JsonObject var1) {
      Validate.notNull(var1, "json");
      return Version.getHandler().nbtToString((CompoundValue)ValueJSON.fromJson(var1));
   }

   public boolean setPlayerArmor(Player var1, ItemStack var2, boolean var3) {
      Validate.notNull(var1, "player");
      Validate.notNull(var2, "armor");
      return BukkitUtil.equipArmor(var1, var2, var3);
   }

   public void givePlayerItem(Player var1, ItemStack var2) {
      Validate.notNull(var1, "player");
      Validate.notNull(var2, "itemStack");
      BukkitUtil.giveItem(var1, var2);
   }

   @Nullable
   public Material getMaterialByName(String var1) {
      Validate.notNull(var1, "name");
      return MaterialUtil.parseMaterial(var1);
   }

   @Nullable
   public Effect getEffectByName(String var1) {
      Validate.notNull(var1, "name");
      return BukkitUtil.parseEffect(var1);
   }

   @Nullable
   public PotionType getPotionTypeByName(String var1) {
      Validate.notNull(var1, "name");
      return BukkitUtil.parsePotionType(var1);
   }

   @Nullable
   public Sound getSoundByName(String var1) {
      Validate.notNull(var1, "name");
      return BukkitUtil.parseSound(var1);
   }

   @Nullable
   public Enchantment getEnchantmentByName(String var1) {
      Validate.notNull(var1, "name");
      return BukkitUtil.parseEnchantment(var1);
   }

   public Material getBlockVariant(Material var1) {
      Validate.notNull(var1, "material");
      return MaterialUtil.toBlockMaterial(var1);
   }

   public Material getInventoryVariant(Material var1) {
      Validate.notNull(var1, "material");
      return MaterialUtil.toItemMaterial(var1);
   }

   public void synchronize(Runnable var1) {
      Validate.notNull(var1, "runn");
      Service.synchronizer.runOnMainThread(var1);
   }

   public int getMinHeight(World var1) {
      Validate.notNull(var1, "world");
      return BukkitUtil.getMinHeight(var1);
   }

   @Nullable
   public Pair<String, String> getPlayerSkinData(Player var1) {
      Skin var2 = this.getPlayerSkin(var1);
      return var2 == null ? null : new Pair(var2.getTexture(), var2.getSignature());
   }

   @Nullable
   public Skin getPlayerSkin(Player var1) {
      Validate.notNull(var1, "player");
      return Service.skinFetcher.fetchSync(Either.right(var1));
   }

   public ChatColor getBukkitChatColorFromBungee(net.md_5.bungee.api.ChatColor var1) {
      Validate.notNull(var1, "chatColor");
      return ColorUtil.toBukkitChatColor(var1);
   }

   public void getBlockAsync(World var1, int var2, int var3, int var4, Consumer<Block> var5) {
      Validate.notNull(var1, "world");
      Validate.notNull(var5, "callback");
      BukkitUtil.getBlockAsync(var1, var2, var3, var4, var5);
   }

   public void getChunkAsync(World var1, int var2, int var3, Consumer<Chunk> var4) {
      Validate.notNull(var1, "world");
      Validate.notNull(var4, "callback");
      BukkitUtil.getChunkAsync(var1, var2, var3, var4);
   }

   public void teleportAsync(Entity var1, Location var2, @Nullable Runnable var3) {
      Validate.notNull(var1, "entity");
      Validate.notNull(var2, "location");
      if (var3 == null) {
         Service.teleportationProcessor.teleport(var1, var2);
      } else {
         Service.teleportationProcessor.teleport(var1, var2, var3);
      }
   }

   public void playSound(Player var1, Location var2, Sound var3, float var4, float var5) {
      Validate.notNull(var1, "player");
      Validate.notNull(var2, "location");
      Validate.notNull(var3, "sound");
      VersionInfo var6 = Version.getInfo();
      if (var6.getMajorVersion() >= 19) {
         ((VersionHandler19)var6.getHandler()).playSoundWithSeed(var1, var2, var3, var4, var5, ThreadLocalRandom.current().nextLong());
      } else {
         var1.playSound(var2, var3, var4, var5);
      }
   }

   public void playSound(Location var1, Sound var2, float var3, float var4) {
      Validate.notNull(var1, "location");
      Validate.notNull(var2, "sound");
      VersionInfo var5 = Version.getInfo();
      if (var5.getMajorVersion() >= 19) {
         ((VersionHandler19)var5.getHandler()).playSoundWithSeed(var1, var2, var3, var4, ThreadLocalRandom.current().nextLong());
      } else {
         var1.getWorld().playSound(var1, var2, var3, var4);
      }
   }

   public void playCustomSound(Player var1, Location var2, String var3, float var4, float var5) {
      Validate.notNull(var1, "player");
      Validate.notNull(var2, "location");
      Validate.notNull(var3, "sound");
      VersionInfo var6 = Version.getInfo();
      if (var6.getMajorVersion() >= 9) {
         if (var6.getMajorVersion() >= 19) {
            ((VersionHandler19)var6.getHandler()).playSoundWithSeed(var1, var2, var3, var4, var5, ThreadLocalRandom.current().nextLong());
         } else {
            ((VersionHandler9)var6.getHandler()).playSound(var1, var2, var3, var4, var5);
         }
      }
   }

   public void playCustomSound(Location var1, String var2, float var3, float var4) {
      Validate.notNull(var1, "location");
      Validate.notNull(var2, "sound");
      VersionInfo var5 = Version.getInfo();
      if (var5.getMajorVersion() >= 9) {
         if (var5.getMajorVersion() >= 19) {
            ((VersionHandler19)var5.getHandler()).playSoundWithSeed(var1, var2, var3, var4, ThreadLocalRandom.current().nextLong());
         } else {
            ((VersionHandler9)var5.getHandler()).playSound(var1, var2, var3, var4);
         }
      }
   }

   public boolean isInteractableBlock(Material var1) {
      Validate.notNull(var1, "material");
      return MaterialTag.INTERACTABLE_BLOCKS.contains(var1) || MaterialTag.REDSTONE_INTERACTABLES.contains(var1);
   }

   public int takeItems(Player var1, ItemStack var2, int var3) {
      Validate.notNull(var1, "player");
      Validate.notNull(var2, "itemStack");
      return BukkitUtil.takeItems(var1, var2, var3);
   }

   public int takeItems(Player var1, Predicate<ItemStack> var2, int var3) {
      Validate.notNull(var1, "player");
      Validate.notNull(var2, "matcher");
      return BukkitUtil.takeItems(var1, var2, var3);
   }

   public int giveItems(Player var1, ItemStack var2, boolean var3) {
      Validate.notNull(var1, "player");
      Validate.notNull(var2, "itemStack");
      return BukkitUtil.giveItem(var1, var2, var3);
   }

   public boolean isTransparent(Material var1) {
      Validate.notNull(var1, "material");
      return BlockUtil.isTransparent(var1);
   }

   public boolean isWorldLoaded(Location var1) {
      Validate.notNull(var1, "location");
      return BukkitUtil.isWorldLoaded(var1);
   }

   public void playPickupItemSound(Player var1) {
      Validate.notNull(var1, "player");
      BukkitUtil.playPickupSound(var1);
   }

   public void playPickupItemSound(Location var1) {
      Validate.notNull(var1, "location");
      BukkitUtil.playPickupSound(var1);
   }

   @Nullable
   public Collection<Material> getColorGroupMaterials(Material var1) {
      Validate.notNull(var1, "material");
      MaterialDyeGroup var2 = MaterialDyeGroup.fromMaterial(var1);
      return var2 != null ? var2.getMaterials() : null;
   }

   public void addAllColors(Set<Material> var1) {
      Validate.notNull(var1, "materials");
      MaterialUtil.addAllColors(var1);
   }

   public boolean isSword(Material var1) {
      Validate.notNull(var1, "material");
      return MaterialTag.SWORDS.contains(var1);
   }

   public boolean isAxe(Material var1) {
      Validate.notNull(var1, "material");
      return MaterialTag.AXES.contains(var1);
   }

   public boolean isPickaxe(Material var1) {
      Validate.notNull(var1, "material");
      return MaterialTag.PICKAXES.contains(var1);
   }

   public boolean isArmor(Material var1) {
      Validate.notNull(var1, "material");
      return MaterialTag.ARMOR.contains(var1);
   }
}
