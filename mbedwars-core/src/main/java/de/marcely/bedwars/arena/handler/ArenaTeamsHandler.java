package de.marcely.bedwars.arena.handler;

import com.google.common.collect.Sets;
import de.marcely.bedwars.event.ArenaUpdateListener.UpdateType;
import de.marcely.bedwars.api.arena.Team;
import de.marcely.bedwars.api.event.arena.ArenaPropertyChangeEvent.Property;
import de.marcely.bedwars.api.game.scoreboard.ScoreboardUpdateCause;
import de.marcely.bedwars.api.game.upgrade.TeamEnchantment;
import de.marcely.bedwars.api.world.hologram.skin.HolographicHologramSkin.PlayerSpecificLinesSupplier;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.Pair;
import de.marcely.bedwars.tools.location.IntXYZ;
import de.marcely.bedwars.tools.location.XYZ;
import de.marcely.bedwars.tools.location.XYZD;
import de.marcely.bedwars.tools.location.XYZYP;
import de.marcely.bedwars.tools.location.XYZD.Direction;
import java.time.Instant;
import java.util.Collection;
import java.util.Collections;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Consumer;
import java.util.stream.Collectors;
import lombok.Generated;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Bed;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import de.marcely.bedwars.api.impl.shop.upgrade.ImplUpgradeState;
import de.marcely.bedwars.compat.BukkitUtil;
import de.marcely.bedwars.compat.material.MaterialUtil;
import de.marcely.bedwars.compat.V13BlockData;
import de.marcely.bedwars.compat.Version;
import de.marcely.bedwars.config.ConfigValue;
import de.marcely.bedwars.core.Console;
import de.marcely.bedwars.core.Service;
import de.marcely.bedwars.hologram.HologramParameters;
import de.marcely.bedwars.hologram.packet.PacketHologram;
import de.marcely.bedwars.hologram.packet.PacketHologramFactory;
import de.marcely.bedwars.hologram.packet.PacketHologramType;
import de.marcely.bedwars.hook.placeholder.PlaceholderReplacer;
import de.marcely.bedwars.message.Message;
import de.marcely.bedwars.message.Messages;
import de.marcely.bedwars.nms.handler.VersionHandler13;
import de.marcely.bedwars.shop.upgrade.ActiveTeamEnchantments;
import de.marcely.bedwars.util.BlockUtil;
import de.marcely.bedwars.util.StringUtil;
import de.marcely.bedwars.arena.Arena;

public final class ArenaTeamsHandler {
   private final Arena arena;
   private Set<Team> enabledTeams;
   private Set<Team> unmodifiableEnabledTeams;
   private final Map<Team, XYZYP> spawnLocations = new EnumMap<>(Team.class);
   private final Map<Team, XYZD> bedLocations = new EnumMap<>(Team.class);
   private final Map<IntXYZ, Team> bedBlockLookup = new HashMap<>();
   private final Map<Team, Pair<Instant, Player>> destroyedBeds = new EnumMap<>(Team.class);
   private final Map<Team, PacketHologram> bedHolograms = new EnumMap<>(Team.class);
   private final Map<Team, Inventory> teamChests = new EnumMap<>(Team.class);
   private final Map<Team, ImplUpgradeState> upgradeStates = new EnumMap<>(Team.class);
   private final Map<Team, ActiveTeamEnchantments> activeEnchantments = new EnumMap<>(Team.class);
   private final Map<Team, Map<PotionEffect, Boolean>> potionEffects = new EnumMap<>(Team.class);
   private final Map<Team, Set<Player>> playersInBases = new EnumMap<>(Team.class);

   public ArenaTeamsHandler(Arena var1) {
      this.arena = var1;
      this.enabledTeams = EnumSet.noneOf(Team.class);
      this.unmodifiableEnabledTeams = Collections.unmodifiableSet(this.enabledTeams);
   }

   public void resetTeams(boolean var1) {
      this.destroyedBeds.clear();
      this.teamChests.clear();
      this.upgradeStates.clear();
      this.bedHolograms.values().forEach(PacketHologram::remove);
      this.bedHolograms.clear();
      this.activeEnchantments.clear();
      this.potionEffects.clear();
      this.playersInBases.clear();

      for (Team var3 : this.enabledTeams) {
         if (var1 && !this.arena.getPlayersHandler().getPlayersInTeam(var3).isEmpty()) {
            this.setBedDestroyed(var3, false);
            this.placeBedBlocks(var3);
            this.spawnBedHologram(var3);
         } else {
            this.setBedDestroyed(var3, true);
            this.destroyBedBlocks(var3);
         }
      }
   }

   public boolean setTeamEnabled(Team var1, boolean var2) {
      if (var2) {
         if (this.enabledTeams.add(var1)) {
            this.arena.fireUpdateEvent(UpdateType.TEAMS_CHANGE);
            this.arena.firePropertyChangeEvent(Property.ENABLED_TEAMS);
            this.arena.firePropertyChangeEvent(Property.MAX_PLAYERS);
            return true;
         } else {
            return false;
         }
      } else {
         if (!this.enabledTeams.remove(var1)) {
            return false;
         }

         this.bedLocations.remove(var1);
         this.spawnLocations.remove(var1);
         this.upgradeStates.remove(var1);
         this.destroyedBeds.remove(var1);
         this.teamChests.remove(var1);
         this.arena.fireUpdateEvent(UpdateType.TEAMS_CHANGE);
         this.arena.firePropertyChangeEvent(Property.ENABLED_TEAMS);
         this.arena.firePropertyChangeEvent(Property.MAX_PLAYERS);
         return true;
      }
   }

   public void setEnabledTeams(Collection<Team> var1) {
      this.enabledTeams = new HashSet<>(var1);
      this.unmodifiableEnabledTeams = Collections.unmodifiableSet(this.enabledTeams);
      Consumer<Set<Team>> var2 = var1x -> var1x.removeIf(var1xx -> !var1.contains(var1xx));
      var2.accept(this.bedLocations.keySet());
      var2.accept(this.spawnLocations.keySet());
      var2.accept(this.upgradeStates.keySet());
      var2.accept(this.destroyedBeds.keySet());
      var2.accept(this.teamChests.keySet());
      this.arena.fireUpdateEvent(UpdateType.TEAMS_CHANGE);
      this.arena.firePropertyChangeEvent(Property.ENABLED_TEAMS);
      this.arena.firePropertyChangeEvent(Property.MAX_PLAYERS);
   }

   public boolean isTeamEnabled(Team var1) {
      return this.enabledTeams.contains(var1);
   }

   public Set<Team> getEnabledTeams() {
      return this.unmodifiableEnabledTeams;
   }

   @Nullable
   public Inventory getTeamChestOrNull(Team var1) {
      return this.teamChests.get(var1);
   }

   public Inventory getOrCreateTeamChest(Team var1) {
      return this.teamChests
         .computeIfAbsent(
            var1,
            var1x -> Bukkit.createInventory(
               null, InventoryType.CHEST, Message.of(Messages.TeamChest_Title).withPlaceholder("team", var1.getDisplayName()).withPlaceholder("teamcolor", var1.getBungeeChatColor()).done()
            )
         );
   }

   @Nullable
   public ImplUpgradeState getUpgradeStateOrNull(Team var1) {
      return this.upgradeStates.get(var1);
   }

   public ImplUpgradeState getOrCreateUpgradeState(Team var1) {
      return this.upgradeStates.computeIfAbsent(var1, var2 -> new ImplUpgradeState(this.arena, var1));
   }

   public void destroyBedBlocks(Team var1) {
      this.getBedBlocksAsync(var1, var0 -> {
         for (Block var4 : var0) {
            var4.setType(Material.AIR, false);
         }
      });
   }

   public void placeBedBlocks(Team var1) {
      XYZD var2 = this.bedLocations.get(var1);
      if (var2 != null && this.arena.getGameWorld() != null) {
         this.getBedBlocksAsync(var1, var3 -> {
            if (var3.length == 2) {
               this.placeBedPart(var3[0], var1, var2, false);
               this.placeBedPart(var3[1], var1, var2, true);
               if (Version.getInfo().getMajorVersion() >= 13) {
                  var3[0].getState().update(true);
               }
            } else {
               ConfigValue.bed_block.place(var3[0], false);
               if (ConfigValue.bed_block_dye) {
                  BlockUtil.dyeBlock(var3[0], var1.getDyeColor());
               }
            }
         });
      }
   }

   private void placeBedPart(Block var1, Team var2, XYZD var3, boolean var4) {
      if (Version.getInfo().getMajorVersion() <= 12) {
         var1.setType(Material.BED_BLOCK, false);
         var1.setData((byte)(var3.getDirection().toLegacy() + (var4 ? 8 : 0)), false);
         if (ConfigValue.bed_block_dye && Version.getInfo().getMajorVersion() == 12) {
            Bed var5 = (Bed)var1.getState();
            var5.setColor(var2.getDyeColor());
            var5.update();
         }
      } else {
         if (ConfigValue.bed_block_dye) {
            String var7 = var2.getDyeColor().name().toLowerCase() + "_bed";
            V13BlockData var6 = V13BlockData.parse(var7);
            if (var6 != null) {
               var6.place(var1, false);
            } else {
               Console.warnArena("Internal error: Failed to place bed \"" + var7 + "\"", this.arena);
            }
         } else {
            ConfigValue.bed_block.place(var1, false);
         }

         ((VersionHandler13)Version.getHandler()).setBedBlock(var1, var3.getDirection().asBlockFace(), var4);
      }
   }

   public boolean setBedDestroyed(Team var1, boolean var2) {
      return this.setBedDestroyed(null, var1, var2);
   }

   public boolean setBedDestroyed(@Nullable Player var1, Team var2, boolean var3) {
      if (var3) {
         if (this.destroyedBeds.containsKey(var2)) {
            return false;
         }

         this.destroyedBeds.put(var2, new Pair(Instant.now(), var1));
         this.arena.updateScoreboard(ScoreboardUpdateCause.BED_DESTROY, var2);
         this.removeBedHologram(var2);
      } else {
         if (this.destroyedBeds.remove(var2) == null) {
            return false;
         }

         this.arena.updateScoreboard(ScoreboardUpdateCause.BED_REVIVE, var2);
         this.spawnBedHologram(var2);
      }

      return true;
   }

   public boolean isBedDestroyed(Team var1) {
      return this.destroyedBeds.containsKey(var1);
   }

   public Set<Team> getDestroyedBedTeams() {
      return this.destroyedBeds.keySet();
   }

   @Nullable
   public Instant getBedDestructionTime(Team var1) {
      return this.destroyedBeds.containsKey(var1) ? (Instant)this.destroyedBeds.get(var1).getKey() : null;
   }

   @Nullable
   public Player getBedDestroyer(Team var1) {
      return this.destroyedBeds.containsKey(var1) ? (Player)this.destroyedBeds.get(var1).getValue() : null;
   }

   public boolean setBedLocation(XYZD var1, Team var2) {
      if (!this.enabledTeams.contains(var2)) {
         return false;
      }

      if (var1 != null) {
         this.bedLocations.put(var2, var1);
      } else {
         this.bedLocations.remove(var2);
      }

      this.rebuildBedBlockLookup();
      return true;
   }

   @Nullable
   public XYZD getBedLocation(Team var1) {
      return this.bedLocations.get(var1);
   }

   public boolean setSpawnLocation(XYZYP var1, Team var2) {
      if (!this.enabledTeams.contains(var2)) {
         return false;
      }

      if (var1 != null) {
         this.spawnLocations.put(var2, var1);
      } else {
         this.spawnLocations.remove(var2);
      }

      this.arena.fireUpdateEvent(UpdateType.TEAM_SPAWN_SET);
      return true;
   }

   @Nullable
   public XYZYP getSpawnLocation(Team var1) {
      return this.spawnLocations.get(var1);
   }

   @Nullable
   public PacketHologram getBedHologram(Team var1) {
      return this.bedHolograms.get(var1);
   }

   private void spawnBedHologram(Team var1) {
      if (ConfigValue.bed_hologram_enabled && !ConfigValue.bed_hologram_message_alive.isEmpty()) {
         XYZD var2 = this.bedLocations.get(var1);
         this.removeBedHologram(var1);
         if (var2 != null) {
            Location var3 = var2.toLocation(this.arena.getGameWorld()).add(0.5, -0.5, 0.5);
            if (MaterialUtil.isBed(ConfigValue.bed_block.getMaterial(), false)) {
               BlockFace var4 = var2.getDirection().asBlockFace();
               var3.add(var4.getModX() / 2.0F, 0.0, var4.getModZ() / 2.0F);
            }

            HologramParameters var6 = new HologramParameters().small(false);
            if (ConfigValue.bed_hologram_message_alive.equals(ConfigValue.bed_hologram_message_enemy)) {
               var6.lines(formatBedHologramLines(var1, false));
            } else {
               var6.linesSupplier(PlayerSpecificLinesSupplier.bedHologram(var1));
            }

            PacketHologram var5 = PacketHologramFactory.spawn(PacketHologramType.HOLOGRAM, var6, var3);
            var5.setMinVisibilityRadius(6);
            this.bedHolograms.put(var1, var5);
         }
      }
   }

   public static String[] formatBedHologramLines(Team var0, boolean var1) {
      String var2 = var1 ? ConfigValue.bed_hologram_message_alive : ConfigValue.bed_hologram_message_enemy;
      var2 = PlaceholderReplacer.of(var2)
         .set("teamcolor", () -> "" + var0.getBungeeChatColor())
         .set("team", var0::getDisplayName)
         .set("heart", ConfigValue.scoreboard_heart_alive)
         .done();
      return StringUtil.splitNewlines(var2);
   }

   private void removeBedHologram(Team var1) {
      PacketHologram var2 = this.bedHolograms.remove(var1);
      if (var2 != null) {
         var2.remove();
      }
   }

   public Block[] getBedBlocks(Team var1) {
      World var2 = this.arena.getGameWorld();
      if (var2 == null) {
         return new Block[0];
      }

      XYZ[] var3 = this.getBedPositions(var1);
      Block[] var4 = new Block[var3.length];

      for (int var5 = 0; var5 < var3.length; var5++) {
         var4[var5] = var3[var5].getBlock(var2);
      }

      return var4;
   }

   public void getBedBlocksAsync(Team var1, Consumer<Block[]> var2) {
      World var3 = this.arena.getGameWorld();
      XYZ[] var4 = this.getBedPositions(var1);
      if (var3 != null && var4.length != 0) {
         Block[] var5 = new Block[var4.length];
         AtomicInteger var6 = new AtomicInteger(var4.length);

         for (int var7 = 0; var7 < var4.length; var7++) {
            int var8 = var7;
            BukkitUtil.getBlockAsync(var3, var4[var7], var4x -> {
               var5[var8] = var4x;
               if (var6.decrementAndGet() == 0) {
                  var2.accept(var5);
               }
            });
         }
      } else {
         var2.accept(new Block[0]);
      }
   }

   private XYZ[] getBedPositions(Team var1) {
      XYZD var2 = this.getBedLocation(var1);
      if (var2 == null) {
         return new XYZ[0];
      } else if (MaterialUtil.isBed(ConfigValue.bed_block.getMaterial(), false)) {
         XYZ[] var3 = new XYZ[2];
         Direction var4 = var2.getDirection();
         var3[0] = var2;
         var3[1] = var2.clone().add(var4.getModX(), 0.0, var4.getModZ());
         return var3;
      } else {
         return new XYZ[]{var2};
      }
   }

   @Nullable
   public Team getTeamByBedBlock(Block var1) {
      return this.getTeamByBedCoords(new IntXYZ(var1));
   }

   @Nullable
   public Team getTeamByBedCoords(IntXYZ var1) {
      return this.bedBlockLookup.get(var1);
   }

   private void rebuildBedBlockLookup() {
      this.bedBlockLookup.clear();

      for (Team var2 : this.getEnabledTeams()) {
         for (XYZ var6 : this.getBedPositions(var2)) {
            this.bedBlockLookup.put(new IntXYZ(var6), var2);
         }
      }
   }

   @Nullable
   public ActiveTeamEnchantments getActiveEnchantments(Team var1) {
      return this.activeEnchantments.get(var1);
   }

   public void addEnchantment(Team var1, TeamEnchantment var2) {
      this.activeEnchantments.computeIfAbsent(var1, var2x -> new ActiveTeamEnchantments(var1, this)).addEnchantment(var2);
   }

   public boolean removeEnchantment(Team var1, TeamEnchantment var2) {
      ActiveTeamEnchantments var3 = this.activeEnchantments.get(var1);
      return var3 == null ? false : var3.removeEnchantment(var2);
   }

   @Nullable
   public Collection<TeamEnchantment> getEnchantmentsForItem(Team var1, ItemStack var2) {
      ActiveTeamEnchantments var3 = this.activeEnchantments.get(var1);
      return var3 == null ? null : var3.getApplicableEnchantments(var2);
   }

   public void applyEnchantmentsToInventory(Team var1, Inventory var2) {
      ActiveTeamEnchantments var3 = this.activeEnchantments.get(var1);
      if (var3 != null) {
         var3.applyToInventory(var2);
      }
   }

   public List<PotionEffect> getGlobalPotionEffects(Team var1) {
      Map<PotionEffect, Boolean> var2 = this.potionEffects.get(var1);
      return var2 == null
         ? Collections.emptyList()
         : var2.entrySet().stream().filter(var0 -> !(Boolean)var0.getValue()).map(Entry::getKey).collect(Collectors.toList());
   }

   public List<PotionEffect> getBasePotionEffects(Team var1) {
      Map<PotionEffect, Boolean> var2 = this.potionEffects.get(var1);
      return var2 == null
         ? Collections.emptyList()
         : var2.entrySet().stream().filter(var0 -> (Boolean)var0.getValue()).map(Entry::getKey).collect(Collectors.toList());
   }

   public void addPotionEffect(Team var1, boolean var2, PotionEffectType var3, int var4) {
      Map<PotionEffect, Boolean> var5 = this.potionEffects.computeIfAbsent(var1, var0 -> new HashMap<>());
      this.removePotionEffect(var1, var3);
      var5.put(new PotionEffect(var3, BukkitUtil.INFINITE_POTION_DURATION, var4 - 1), var2);
      if (!var2) {
         for (Player var7 : this.arena.getPlayersHandler().getPlayersInTeam(var1)) {
            for (PotionEffect var9 : this.getGlobalPotionEffects(var1)) {
               var7.addPotionEffect(var9);
            }
         }
      }
   }

   public boolean removePotionEffect(Team var1, PotionEffectType var2) {
      Map<PotionEffect, Boolean> var3 = this.potionEffects.get(var1);
      if (var3 == null) {
         return false;
      }

      if (!var3.keySet().removeIf(var1x -> var1x.getType() == var2)) {
         return false;
      }

      for (Player var5 : this.arena.getPlayersHandler().getPlayersInTeam(var1)) {
         var5.removePotionEffect(var2);
      }

      return true;
   }

   public void updatePlayersInBases(Consumer<Pair<Player, Team>> var1) {
      Collection<Player> var2 = this.arena.getPlayersHandler().getAll();

      for (Team var4 : this.enabledTeams) {
         Set<Player> var5 = this.playersInBases.get(var4);
         if (var5 != null) {
            var5.removeIf(var1x -> !var2.contains(var1x) || Service.spectatorsContainer.isSpectating(var1x));
         }

         for (Player var7 : var2) {
            if (!this.arena.isInsideTeamBase(new XYZ(var7.getLocation()), var4)) {
               if (var5 != null && var5.remove(var7)) {
                  var1.accept(new Pair(var7, var4));
               }
            } else if (!Service.spectatorsContainer.isSpectating(var7)) {
               if (var5 == null) {
                  this.playersInBases.put(var4, var5 = Sets.newConcurrentHashSet());
               }

               var5.add(var7);
            }
         }
      }
   }

   public Collection<Player> getPlayersInBase(Team var1) {
      return this.playersInBases.getOrDefault(var1, Collections.emptySet());
   }

   @Generated
   public Arena getArena() {
      return this.arena;
   }

   @Generated
   public Map<Team, XYZYP> getSpawnLocations() {
      return this.spawnLocations;
   }
}
