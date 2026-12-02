package de.marcely.bedwars.tools;

import de.marcely.bedwars.api.BedwarsAPI;
import de.marcely.bedwars.libraries.com.google.gson.JsonObject;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.location.XYZ;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.math.BigDecimal;
import java.time.Duration;
import java.util.Collection;
import java.util.Set;
import java.util.UUID;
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

public interface Helper {
   int getJavaVersion();

   @Nullable
   Integer parseInt(String var1);

   @Nullable
   Long parseLong(String var1);

   @Nullable
   Double parseDouble(String var1);

   String formatNumber(long var1);

   String formatNumber(double var1);

   String formatNumber(BigDecimal var1);

   default String formatDuration(Duration var1) {
      return this.formatDuration(var1.toMillis());
   }

   String formatDuration(long var1);

   @Nullable
   Double evaluateString(String var1);

   @Nullable
   ItemStack parseItemStack(String var1);

   String composeItemStack(ItemStack var1);

   @Deprecated
   ItemStack dye(ItemStack var1, DyeColor var2);

   @Deprecated
   void setUnbreakable(ItemMeta var1, boolean var2);

   @Deprecated
   default void setUnbreakable(ItemStack var1, boolean var2) {
      ItemMeta var3 = var1.getItemMeta();
      this.setUnbreakable(var3, var2);
      var1.setItemMeta(var3);
   }

   String replacePAPIPlaceholders(String var1, Player var2);

   @Nullable
   String getPlayerNickName(Player var1);

   String replaceFirst(String var1, String var2, String var3);

   String replaceLast(String var1, String var2, String var3);

   String[] split(String var1, char var2);

   String remove(String var1, char var2);

   String getNickedPlayerRealName(Player var1);

   String getPlayerDisplayName(Player var1);

   @Nullable
   Player getPlayerByName(String var1);

   boolean isBedrockPlayer(UUID var1);

   boolean isBedrockPlayer(OfflinePlayer var1);

   @Nullable
   EntityType getEntityTypeByName(String var1);

   int copy(InputStream var1, OutputStream var2) throws IOException;

   @Deprecated
   JsonObject parseSNBTAsJson(String var1) throws IllegalArgumentException;

   @Deprecated
   String composeJsonAsSNBT(JsonObject var1);

   boolean setPlayerArmor(Player var1, ItemStack var2, boolean var3);

   void givePlayerItem(Player var1, ItemStack var2);

   @Nullable
   Material getMaterialByName(String var1);

   @Nullable
   Effect getEffectByName(String var1);

   @Nullable
   PotionType getPotionTypeByName(String var1);

   @Nullable
   Sound getSoundByName(String var1);

   @Nullable
   Enchantment getEnchantmentByName(String var1);

   Material getBlockVariant(Material var1);

   Material getInventoryVariant(Material var1);

   void synchronize(Runnable var1);

   int getMinHeight(World var1);

   @Deprecated
   @Nullable
   Pair<String, String> getPlayerSkinData(Player var1);

   @Nullable
   Skin getPlayerSkin(Player var1);

   ChatColor getBukkitChatColorFromBungee(net.md_5.bungee.api.ChatColor var1);

   default void getBlockAsync(Location var1, Consumer<Block> var2) {
      this.getBlockAsync(var1.getWorld(), var1.getBlockX(), var1.getBlockY(), var1.getBlockZ(), var2);
   }

   default void getBlockAsync(World var1, XYZ var2, Consumer<Block> var3) {
      this.getBlockAsync(var1, var2.getBlockX(), var2.getBlockY(), var2.getBlockZ(), var3);
   }

   void getBlockAsync(World var1, int var2, int var3, int var4, Consumer<Block> var5);

   void getChunkAsync(World var1, int var2, int var3, Consumer<Chunk> var4);

   void teleportAsync(Entity var1, Location var2, @Nullable Runnable var3);

   void playSound(Player var1, Location var2, Sound var3, float var4, float var5);

   void playSound(Location var1, Sound var2, float var3, float var4);

   void playCustomSound(Player var1, Location var2, String var3, float var4, float var5);

   void playCustomSound(Location var1, String var2, float var3, float var4);

   @Deprecated
   boolean isInteractableBlock(Material var1);

   int takeItems(Player var1, ItemStack var2, int var3);

   int takeItems(Player var1, Predicate<ItemStack> var2, int var3);

   int giveItems(Player var1, ItemStack var2, boolean var3);

   @Deprecated
   boolean isTransparent(Material var1);

   boolean isWorldLoaded(Location var1);

   void playPickupItemSound(Player var1);

   void playPickupItemSound(Location var1);

   @Nullable
   Collection<Material> getColorGroupMaterials(Material var1);

   void addAllColors(Set<Material> var1);

   boolean isSword(Material var1);

   boolean isAxe(Material var1);

   boolean isPickaxe(Material var1);

   boolean isArmor(Material var1);

   static Helper get() {
      return BedwarsAPI.getHelper();
   }
}
