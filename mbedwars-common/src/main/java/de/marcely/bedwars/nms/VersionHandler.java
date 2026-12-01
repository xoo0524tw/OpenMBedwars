package de.marcely.bedwars.nms;

import de.marcely.bedwars.annotation.DontObfuscate.b;
import de.marcely.bedwars.api.world.hologram.HologramEquipment.Slot;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.Helper;
import de.marcely.bedwars.tools.Skin;
import de.marcely.bedwars.tools.gui.type.AnvilGUI;
import de.marcely.bedwars.tools.gui.type.VillagerGUI;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.function.Function;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.Skull;
import org.bukkit.command.Command;
import org.bukkit.entity.Arrow;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.entity.EntityDamageEvent.DamageCause;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerItemConsumeEvent;
import org.bukkit.generator.BlockPopulator;
import org.bukkit.generator.ChunkGenerator;
import org.bukkit.help.HelpMap;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.SkullMeta;
import org.bukkit.util.Vector;
import de.marcely.bedwars.nbt.CompoundBase;
import de.marcely.bedwars.nbt.ValueBase;
import de.marcely.bedwars.util.RectBox;
import de.marcely.bedwars.util.TeamInfo;

public abstract class VersionHandler {
   public VersionHandler(int var1) {
   }

   public abstract void forceRespawn(Player var1);

   public abstract void setFollowRange(Entity var1, double var2);

   public abstract void setMovementSpeed(Entity var1, double var2);

   public abstract void navigateTo(Entity var1, Location var2);

   public abstract ItemStack setSpawnEggType(ItemStack var1, EntityType var2);

   public abstract EntityType getSpawnEggType(ItemStack var1);

   public abstract void sendWorldTimePacket(Player var1, long var2);

   public abstract void sendScoreboardTeam(Collection<Player> var1, TeamInfo var2);

   public abstract void removeScoreboardTeam(Collection<Player> var1, String var2);

   public abstract void sendGameModePacket(Player var1, int var2);

   public void sendGameModePacket(Player var1, GameMode var2) {
      this.sendGameModePacket(var1, var2.getValue());
   }

   public abstract void sendPlayerInfoGameMode(Player var1, List<Player> var2, int var3);

   public void sendPlayerInfoGameMode(Player var1, List<Player> var2, GameMode var3) {
      this.sendPlayerInfoGameMode(var1, var2, var3.getValue());
   }

   public abstract void openVillagerGUI(VillagerGUI var1, Player var2);

   public abstract void sendTitle(Player var1, String var2, String var3, int var4, int var5, int var6);

   public abstract String getServerProperty(String var1);

   public abstract Inventory openAnvilGUI(AnvilGUI var1, Player var2);

   public abstract void setEntitySilent(Entity var1, boolean var2);

   public abstract void teleportWithoutEvent(Entity var1, Location var2);

   public abstract void sendActionBar(Player var1, String var2);

   public abstract void sendPacket(Player var1, Object var2);

   public abstract void setSkullTexture(Skull var1, String var2, UUID var3);

   @Nullable
   public abstract String getSkullTexture(Skull var1);

   public abstract void setSkullTexture(SkullMeta var1, String var2, UUID var3);

   @Nullable
   public abstract String getSkullTexture(SkullMeta var1);

   public abstract CompoundBase getEntityNbt(Entity var1);

   @Nullable
   public abstract CompoundBase getBlockNbt(Location var1);

   public abstract boolean setBlockFromNbt(Location var1, Object var2, Function<String, Collection<String>> var3);

   public abstract Entity spawnEntityFromNbt(World var1, EntityType var2, Object var3);

   @Nullable
   public abstract String getLocale(Player var1);

   public abstract void disableSitting(Entity var1);

   @Nullable
   public abstract Skin getPlayerSkin(Player var1);

   public abstract Collection<Player> getPlayersTrackingChunk(World var1, int var2, int var3);

   public abstract List<Attribute> getAttributes(Player var1);

   public abstract void setAttributes(Player var1, List<Attribute> var2);

   @Nullable
   public abstract CompoundBase getItemNbt(ItemStack var1);

   public abstract ItemStack itemFromNbt(CompoundBase var1);

   @Nullable
   public abstract CompoundBase getPlayerAbilities(Player var1);

   public abstract void setPlayerAbilities(Player var1, CompoundBase var2);

   public abstract String getDeathMessage(Player var1);

   public abstract void simulateChestOpening(World var1, int var2, int var3, int var4);

   public abstract void simulateChestClosing(World var1, int var2, int var3, int var4);

   public abstract void setCustomTag(ItemMeta var1, String var2, ValueBase var3);

   @Nullable
   public abstract ValueBase getCustomTag(ItemMeta var1, String var2);

   public abstract void playPickupAnimation(Entity var1, Entity var2, int var3);

   public abstract boolean isChunkSectionEmpty(World var1, int var2, int var3, int var4);

   public abstract CompoundBase parseNbt(String var1);

   public abstract ItemStack applyItemNbt(ItemStack var1, CompoundBase var2);

   @Nullable
   public abstract String getItemNbtString(ItemStack var1);

   @Nullable
   public abstract String nbtToString(CompoundBase var1);

   public abstract void setFireballDirection(Entity var1, Vector var2, double var3);

   public abstract void setMotd(String var1);

   public abstract float getAttackDamage(Player var1);

   @Nullable
   public abstract Entity getEntityById(World var1, int var2);

   public abstract Object[] createEquipmentPackets(int var1, Map<Slot, ItemStack> var2);

   public abstract double getItemDamage(ItemStack var1);

   public double getEffectiveItemDamage(ItemStack var1) {
      if (var1.getType() == Material.BOW) {
         int var2 = var1.getEnchantmentLevel(Helper.get().getEnchantmentByName("POWER"));
         return var2 >= 1 ? 2.5 + var2 * 0.5 : 2.0;
      } else {
         return this.getItemDamage(var1);
      }
   }

   public abstract void registerCommand(String var1, Command var2);

   public abstract HelpMap wrapHelpMap(HelpMap var1, Runnable var2);

   public abstract void setHelpMap(HelpMap var1);

   @Nullable
   public abstract String getHurtSound(Entity var1);

   @Nullable
   public abstract String getDeathSound(Entity var1);

   @Nullable
   public abstract Sound getSound(String var1);

   public abstract float getEntityWidth(Entity var1);

   public abstract float getEntityHeight(Entity var1);

   public abstract boolean cancelBlockTick(World var1, int var2, int var3, int var4);

   public abstract Object toNmsNbt(ValueBase var1);

   public abstract void setArrowPickupable(Arrow var1, boolean var2);

   @Nullable
   public abstract RectBox getBlockBoundingBox(Block var1);

   public void processWorld(World var1, int var2, Consumer<String> var3) {
   }

   public void refreshPlayer(Player var1) {
   }

   public PlayerDeathEvent createPlayerDeathEvent(Player var1) {
      try {
         return PlayerDeathEvent.class.getConstructor(Player.class, List.class, int.class, String.class).newInstance(var1, Collections.emptyList(), 0, "");
      } catch (Throwable var3) {
         throw new RuntimeException("Failed to construct PlayerDeathEvent!", var3);
      }
   }

   public EntityDamageEvent createEntityDamageEvent(Player var1, DamageCause var2, double var3) {
      return new EntityDamageEvent(var1, var2, var3);
   }

   public void hidePlayer(Player var1, Player var2) {
      var1.hidePlayer(var2);
   }

   public void showPlayer(Player var1, Player var2) {
      var1.showPlayer(var2);
   }

   public boolean isMainHandInteract(PlayerInteractEvent var1) {
      return true;
   }

   public boolean isMainHandInteractEntity(PlayerInteractEntityEvent var1) {
      return true;
   }

   public boolean isMainHandConsume(PlayerItemConsumeEvent var1) {
      return true;
   }

   public ChunkGenerator createVoidChunkGenerator() {
      return new VersionHandler.VoidChunkGenerator();
   }

   public boolean isWorldLoaded(Location var1) {
      World var2 = var1.getWorld();
      return var2 == null ? false : var2.equals(Bukkit.getWorld(var2.getUID()));
   }

   protected static String getNbtNamespace() {
      return "marcelys-bedwars";
   }

   protected static ItemStack createAnvilInputItem(AnvilGUI var0) {
      ItemStack var1 = new ItemStack(Material.PAPER);
      ItemMeta var2 = var1.getItemMeta();
      var2.setDisplayName(var0.getDefaultMessage());
      var1.setItemMeta(var2);
      return var1;
   }

   @b
   public static class VoidChunkGenerator extends ChunkGenerator {
      private VoidChunkGenerator() {
      }

      public List<BlockPopulator> getDefaultPopulators(World var1) {
         return Collections.emptyList();
      }

      public boolean canSpawn(World var1, int var2, int var3) {
         return true;
      }

      public byte[] generate(World var1, Random var2, int var3, int var4) {
         return new byte[32768];
      }
   }
}
