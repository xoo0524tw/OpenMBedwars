package de.marcely.bedwars.arena;

import com.google.common.collect.Iterators;
import de.marcely.bedwars.arena.regen.world.ChunksPermaLoader.ChunkTracker;
import de.marcely.bedwars.util.io.SerializeableObject.RawBytesObject;
import de.marcely.bedwars.api.BedwarsAPI;
import de.marcely.bedwars.api.GameAPI;
import de.marcely.bedwars.api.arena.AddPlayerCause;
import de.marcely.bedwars.api.arena.AddPlayerIssue;
import de.marcely.bedwars.api.arena.ArenaStatus;
import de.marcely.bedwars.api.arena.ArenaTimeType;
import de.marcely.bedwars.api.arena.ArenaWeatherType;
import de.marcely.bedwars.api.arena.BedDestructionInfo;
import de.marcely.bedwars.api.arena.CustomMode;
import de.marcely.bedwars.api.arena.KickReason;
import de.marcely.bedwars.api.arena.QuitPlayerMemory;
import de.marcely.bedwars.api.arena.RegenerationType;
import de.marcely.bedwars.api.arena.RejoinPlayerCause;
import de.marcely.bedwars.api.arena.RejoinPlayerIssue;
import de.marcely.bedwars.api.arena.Team;
import de.marcely.bedwars.api.arena.BedDestructionInfo.Cause;
import de.marcely.bedwars.api.event.arena.ArenaBedBreakEvent;
import de.marcely.bedwars.api.event.arena.ArenaDeleteEvent;
import de.marcely.bedwars.api.event.arena.ArenaEnableEvent;
import de.marcely.bedwars.api.event.arena.ArenaIssuesCheckEvent;
import de.marcely.bedwars.api.event.arena.ArenaPropertyChangeEvent;
import de.marcely.bedwars.api.event.arena.ArenaRegenerationStartEvent;
import de.marcely.bedwars.api.event.arena.ArenaRegenerationStopEvent;
import de.marcely.bedwars.api.event.arena.ArenaStatusChangeEvent;
import de.marcely.bedwars.api.event.arena.ArenaUnloadEvent;
import de.marcely.bedwars.api.event.arena.TeamEliminateEvent;
import de.marcely.bedwars.api.event.arena.ArenaIssuesCheckEvent.Issue;
import de.marcely.bedwars.api.event.arena.ArenaIssuesCheckEvent.IssueType;
import de.marcely.bedwars.api.event.arena.ArenaPropertyChangeEvent.Property;
import de.marcely.bedwars.api.event.arena.ArenaRegenerationStartEvent.Result;
import de.marcely.bedwars.api.event.player.PlayerModifyBlockPermissionEvent;
import de.marcely.bedwars.api.event.player.PlayerOpenArenaChestEvent.ChestType;
import de.marcely.bedwars.api.game.scoreboard.ScoreboardType;
import de.marcely.bedwars.api.game.scoreboard.ScoreboardUpdateCause;
import de.marcely.bedwars.api.game.specialitem.SpecialItemUseSession;
import de.marcely.bedwars.api.game.spectator.KickSpectatorReason;
import de.marcely.bedwars.api.game.spectator.SpectateReason;
import de.marcely.bedwars.api.game.upgrade.UpgradeShopOpenCause;
import de.marcely.bedwars.api.player.DefaultPlayerStatSet;
import de.marcely.bedwars.api.world.hologram.HologramControllerType;
import de.marcely.bedwars.api.world.hologram.HologramSkinType;
import de.marcely.bedwars.libraries.com.cryptomorin.xseries.XMaterial;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.NotNull;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.CommandSenderWrapper;
import de.marcely.bedwars.tools.Helper;
import de.marcely.bedwars.tools.ItemBuilder;
import de.marcely.bedwars.tools.LazyReference;
import de.marcely.bedwars.tools.Pair;
import de.marcely.bedwars.tools.Validate;
import de.marcely.bedwars.tools.VarSound;
import de.marcely.bedwars.tools.location.IntXYZ;
import de.marcely.bedwars.tools.location.XYZ;
import de.marcely.bedwars.tools.location.XYZD;
import de.marcely.bedwars.tools.location.XYZYP;
import de.marcely.bedwars.tools.location.XYZD.Direction;
import java.io.File;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.ConcurrentModificationException;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import lombok.Generated;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.World.Environment;
import org.bukkit.block.Block;
import org.bukkit.block.data.Directional;
import org.bukkit.block.data.type.Bed;
import org.bukkit.block.data.type.Bed.Part;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.HumanEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.block.BlockEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitRunnable;
import de.marcely.bedwars.MBedwars;
import de.marcely.bedwars.api.impl.arena.ImplArena;
import de.marcely.bedwars.arena.regen.world.CustomWorldFormat;
import de.marcely.bedwars.arena.regen.RegenerationResult;
import de.marcely.bedwars.arena.regen.Regenerator;
import de.marcely.bedwars.arena.stats.PlayerRecord;
import de.marcely.bedwars.compat.BukkitUtil;
import de.marcely.bedwars.compat.material.MaterialUtil;
import de.marcely.bedwars.compat.Version;
import de.marcely.bedwars.config.ConfigValue;
import de.marcely.bedwars.config.Sounds;
import de.marcely.bedwars.core.Console;
import de.marcely.bedwars.core.Files;
import de.marcely.bedwars.core.Registry;
import de.marcely.bedwars.core.Service;
import de.marcely.bedwars.event.ArenaUpdateListener;
import de.marcely.bedwars.gui.hud.ActionBarAnimation;
import de.marcely.bedwars.gui.hud.BeautifulExpBar;
import de.marcely.bedwars.gui.item.LobbyHotbarHandler;
import de.marcely.bedwars.hologram.entity.ArmorStandParameters;
import de.marcely.bedwars.hologram.packet.PacketHologram;
import de.marcely.bedwars.hologram.packet.PacketHologramFactory;
import de.marcely.bedwars.hologram.packet.PacketHologramSkin;
import de.marcely.bedwars.hologram.packet.PacketHologramType;
import de.marcely.bedwars.hook.economy.CoinsEvent;
import de.marcely.bedwars.hook.economy.CoinsHook;
import de.marcely.bedwars.hook.scoreboard.ScoreboardHook;
import de.marcely.bedwars.hook.placeholder.PlaceholderReplacer;
import de.marcely.bedwars.message.Message;
import de.marcely.bedwars.message.Messages;
import de.marcely.bedwars.shop.upgrade.UpgradeShop;
import de.marcely.bedwars.util.CryptoUtil;
import de.marcely.bedwars.util.FastUtil;
import de.marcely.bedwars.util.io.IOUtil;
import de.marcely.bedwars.util.MathUtil;
import de.marcely.bedwars.util.OptionalLocation;
import de.marcely.bedwars.util.ReflectionUtil;
import de.marcely.bedwars.util.io.SerializeableObject;
import de.marcely.bedwars.util.StringUtil;
import de.marcely.bedwars.util.TeamInfo;
import de.marcely.bedwars.arena.clone.ArenaCloneInfo;
import de.marcely.bedwars.arena.handler.ArenaEndHandler;
import de.marcely.bedwars.arena.handler.ArenaPlayersHandler;
import de.marcely.bedwars.arena.handler.ArenaRespawnHandler;
import de.marcely.bedwars.arena.handler.ArenaStartHandler;
import de.marcely.bedwars.arena.handler.ArenaTeamsHandler;
import de.marcely.bedwars.arena.handler.ArenaVotingHandler;
import de.marcely.bedwars.arena.loop.ArenaGameLoop;
import de.marcely.bedwars.arena.spawner.DropType;
import de.marcely.bedwars.arena.spawner.Spawner;

public final class Arena {
   public static final String UNDEFINED_VALUE = "%notdefined";
   private final ImplArena apiArena = new ImplArena(this);
   private String name;
   private int playersPerTeam = 2;
   private int minPlayers = 2;
   private RegenerationType regenerationType = RegenerationType.REGION;
   private ItemStack icon = new ItemStack(Material.CLAY_BALL, 1);
   private List<String> authors = new ArrayList<>(0);
   private boolean hasCustomName = false;
   private String customName = "Nameless Arena";
   private XYZ minCorner = new XYZ();
   private XYZ maxCorner = new XYZ();
   private XYZYP spectatorLocation = null;
   private final List<Spawner> spawners = new ArrayList<>();
   private World gameWorld;
   private String gameWorldName = "%notdefined";
   private Environment gameWorldEnvironment = Environment.NORMAL;
   private CustomWorldFormat customWorldFormat = null;
   private SerializeableObject customWorldProperties = new RawBytesObject(null);
   private final OptionalLocation lobbyLocation = new OptionalLocation();
   private ArenaWeatherType weatherType = ArenaWeatherType.UNTOUCHED;
   private ArenaTimeType timeType = ArenaTimeType.UNTOUCHED;
   private Environment lobbyWorldEnvironment = Environment.NORMAL;
   private boolean idle = true;
   private boolean savingBlocks = false;
   private boolean regenerating = false;
   private volatile ArenaStatus status = ArenaStatus.STOPPED;
   public boolean existsFlag;
   public boolean deleting;
   private BeautifulExpBar expBar;
   private final LobbyHotbarHandler lobbyHotbarHandler = new LobbyHotbarHandler(this);
   private int remainingTime = Integer.MAX_VALUE;
   private Instant roundStartTime;
   private Instant roundStopTime;
   private Set<String> statsBlockers;
   private final Map<IntXYZ, UUID> placedBeds = new HashMap<>(0);
   private final Set<IntXYZ> playerPlacedBlocks = FastUtil.newObjectSet();
   private final List<SpecialItemUseSession> activeSpecialItemSessions = new ArrayList<>();
   private boolean spawnersVisible = false;
   private final Collection<Pair<PacketHologram, List<Spawner>>> spawnerVisibilityHolograms = new ArrayList<>(1);
   private final Map<UUID, QuitPlayerMemory> quitPlayerMemories = new HashMap<>();
   private final Collection<Player> spectators = new CopyOnWriteArrayList<>();
   private final ArenaTeamsHandler teamsHandler = new ArenaTeamsHandler(this);
   private final ArenaPlayersHandler playersHandler = new ArenaPlayersHandler(this);
   private final ArenaGameLoop gameLoop = new ArenaGameLoop(this);
   private final ArenaRespawnHandler respawnHandler = new ArenaRespawnHandler(this);
   private final ArenaStartHandler startHandler = new ArenaStartHandler(this);
   private final ArenaEndHandler endHandler = new ArenaEndHandler(this);
   private final ArenaVotingHandler votingHandler = new ArenaVotingHandler(this);
   private final BlockingQueue<Double> regenDurationsHistory = new ArrayBlockingQueue<>(5);
   private boolean resetPlayerTimeOnQuit = false;
   private boolean resetPlayerWeatherOnQuit = false;
   private volatile ArenaCloneInfo cloneInfo = ArenaCloneInfo.emptyRoot();
   private final ChunkTracker permaLoadedChunksTracker = Service.chunksPermaLoader.createTracker();
   private CustomMode customMode;

   public String getDisplayName() {
      return this.hasCustomName ? this.customName : this.name;
   }

   public void setCustomName(String var1) {
      if (!this.customName.equals(var1)) {
         this.customName = var1;
         this.firePropertyChangeEvent(Property.CUSTOM_NAME);
         this.fireUpdateEvent(de.marcely.bedwars.event.ArenaUpdateListener.UpdateType.RENAME);
      }
   }

   public void setHasCustomName(boolean var1) {
      if (this.hasCustomName != var1) {
         this.hasCustomName = var1;
         this.firePropertyChangeEvent(Property.CUSTOM_NAME_ACTIVATION_STATE);
         this.fireUpdateEvent(de.marcely.bedwars.event.ArenaUpdateListener.UpdateType.RENAME);
      }
   }

   public Iterable<Player> getAllParticipants() {
      return new Iterable<Player>() {
         @NotNull
         @Override
         public Iterator<Player> iterator() {
            return Iterators.concat(Arena.this.playersHandler.getAll().iterator(), Arena.this.spectators.stream().filter(var1 -> !Arena.this.playersHandler.contains(var1)).iterator());
         }
      };
   }

   public ItemStack getIcon() {
      return ItemBuilder.of(this.icon).cloned().name(ChatColor.WHITE + this.getDisplayName()).build();
   }

   public int getPlayersCount() {
      return this.playersHandler.size();
   }

   public String getDisplayedAuthors() {
      return this.getDisplayedAuthors((CommandSender)null);
   }

   public String getDisplayedAuthors(@Nullable CommandSender var1) {
      return this.authors.isEmpty() ? Message.of(Messages.Nobody).done(var1) : String.join(", ", this.authors);
   }

   public String getDisplayedAuthors(@Nullable CommandSenderWrapper var1) {
      return this.authors.isEmpty() ? Message.of(Messages.Nobody).done(var1) : String.join(", ", this.authors);
   }

   public void setMinPlayers(int var1) {
      var1 = Math.max(var1, 1);
      if (this.minPlayers != var1) {
         this.minPlayers = var1;
         this.firePropertyChangeEvent(Property.MIN_PLAYERS);
      }
   }

   public void setAuthors(List<String> var1) {
      this.authors = new ArrayList<>(var1);
      this.firePropertyChangeEvent(Property.AUTHORS);
   }

   public void addAuthors(Collection<String> var1) {
      this.authors.addAll(var1);
      this.firePropertyChangeEvent(Property.AUTHORS);
   }

   public boolean removeAuthor(String var1) {
      if (!this.authors.remove(var1)) {
         return false;
      }

      this.firePropertyChangeEvent(Property.AUTHORS);
      return true;
   }

   public void clearAuthors() {
      if (!this.authors.isEmpty()) {
         this.authors.clear();
         this.firePropertyChangeEvent(Property.AUTHORS);
      }
   }

   public int getMaxPlayers() {
      return this.getRegenerationType() != RegenerationType.VOTING ? this.getPlayersPerTeam() * this.getTeamsHandler().getEnabledTeams().size() : this.getPlayersPerTeam();
   }

   public double getEstimatedRegenDuration() {
      double var1 = 0.0;
      int var3 = 0;

      for (double var5 : this.regenDurationsHistory) {
         var1 += var5;
         var3++;
      }

      if (var3 >= 1) {
         return var1 / var3;
      } else if (this.regenerationType == RegenerationType.REGION) {
         double var10 = Math.abs(this.getMaxCorner().getX() - this.getMinCorner().getX());
         double var6 = Math.abs(this.getMaxCorner().getY() - this.getMinCorner().getY());
         double var8 = Math.abs(this.getMaxCorner().getZ() - this.getMinCorner().getZ());
         return var10 * var6 * var8 / ConfigValue.regeneration_speed_percentage / 1000000.0;
      } else if (this.regenerationType == RegenerationType.WORLD) {
         return this.gameWorld == null ? Double.NaN : this.gameWorld.getLoadedChunks().length / 250.0;
      } else {
         return Double.NaN;
      }
   }

   public void setName(String var1) {
      this.name = var1;
      this.fireUpdateEvent(de.marcely.bedwars.event.ArenaUpdateListener.UpdateType.RENAME);
   }

   public void setRegenerationType(RegenerationType var1) {
      if (this.regenerationType != var1) {
         int var2 = this.getMaxPlayers();
         Service.arenasContainer.removeFromSpatialIndex(this);
         this.regenerationType = var1;
         Service.arenasContainer.addToSpatialIndex(this);
         this.firePropertyChangeEvent(Property.REGENERATION_TYPE);
         if (var2 != this.getMaxPlayers()) {
            this.firePropertyChangeEvent(Property.MAX_PLAYERS);
         }
      }
   }

   public void setPlayersPerTeam(int var1) {
      if (this.playersPerTeam != var1) {
         int var2 = this.getMaxPlayers();
         this.playersPerTeam = var1;
         this.firePropertyChangeEvent(Property.PLAYERS_PER_TEAM);
         if (var2 != this.getMaxPlayers()) {
            this.firePropertyChangeEvent(Property.MAX_PLAYERS);
         }
      }
   }

   public void setWorld(World var1) {
      this.setWorld(var1, true);
   }

   public void setWorld(World var1, boolean var2) {
      if (this.gameWorld != var1) {
         if (!var2) {
            this.gameWorld = var1;
         } else {
            Service.arenasContainer.removeFromSpatialIndex(this);
            this.gameWorld = var1;
            if (var1 != null) {
               this.gameWorldName = var1.getName();
               this.gameWorldEnvironment = var1.getEnvironment();
            } else {
               this.gameWorldName = "%notdefined";
            }

            Service.arenasContainer.addToSpatialIndex(this);
            this.firePropertyChangeEvent(Property.GAME_WORLD_NAME);
         }
      }
   }

   public void setGameWorldName(@Nullable String var1) {
      if (!Objects.equals(this.gameWorldName, var1)) {
         if (var1 == null) {
            var1 = "%notdefined";
         }

         Service.arenasContainer.removeFromSpatialIndex(this);
         this.gameWorldName = var1;
         this.gameWorld = Bukkit.getWorld(var1);
         if (this.gameWorld != null) {
            this.gameWorldEnvironment = this.gameWorld.getEnvironment();
         }

         Service.arenasContainer.addToSpatialIndex(this);
         this.firePropertyChangeEvent(Property.GAME_WORLD_NAME);
         this.fireUpdateEvent(de.marcely.bedwars.event.ArenaUpdateListener.UpdateType.GAME_AREA);
      }
   }

   public boolean usesCustomWorldFormat() {
      return this.customWorldFormat != null;
   }

   public void setRegionCorners(XYZ var1, XYZ var2) {
      if (!var1.isZero() || !var2.isZero()) {
         if (Version.getInfo().getMajorVersion() < 17) {
            if (var1.getY() < 0.0) {
               var1 = var1.clone();
               var1.setY(0.0);
            }

            if (var2.getY() < 0.0) {
               var2 = var2.clone();
               var2.setY(0.0);
            }
         }

         Service.arenasContainer.removeFromSpatialIndex(this);
         this.minCorner = new XYZ(
            Math.min(var1.getBlockX(), var2.getBlockX()), Math.min(var1.getBlockY(), var2.getBlockY()), Math.min(var1.getBlockZ(), var2.getBlockZ())
         );
         this.maxCorner = new XYZ(
            Math.max(var1.getBlockX(), var2.getBlockX()), Math.max(var1.getBlockY(), var2.getBlockY()), Math.max(var1.getBlockZ(), var2.getBlockZ())
         );
         Service.arenasContainer.addToSpatialIndex(this);
         this.fireUpdateEvent(de.marcely.bedwars.event.ArenaUpdateListener.UpdateType.GAME_AREA);
      }
   }

   public void setLobbyLocation(@Nullable Location var1) {
      this.lobbyLocation.set(var1);
      if (var1 != null && var1.getWorld() != null && BukkitUtil.isWorldLoaded(var1.getWorld())) {
         this.lobbyWorldEnvironment = var1.getWorld().getEnvironment();
      }

      this.fireUpdateEvent(de.marcely.bedwars.event.ArenaUpdateListener.UpdateType.LOBBY);
   }

   public void setIcon(ItemStack var1) {
      this.icon = ItemBuilder.of(var1).cloned().hideAttributes().build();
      this.fireUpdateEvent(de.marcely.bedwars.event.ArenaUpdateListener.UpdateType.ICON);
      this.firePropertyChangeEvent(Property.ICON);
   }

   public void setWeatherType(ArenaWeatherType var1) {
      this.weatherType = var1;
      this.resetPlayerWeatherOnQuit = this.weatherType != ArenaWeatherType.UNTOUCHED;
      this.firePropertyChangeEvent(Property.WEATHER_TYPE);
   }

   public void setTimeType(ArenaTimeType var1) {
      this.timeType = var1;
      this.resetPlayerTimeOnQuit = this.timeType != ArenaTimeType.UNTOUCHED;
      this.firePropertyChangeEvent(Property.TIME_TYPE);
   }

   public void setCustomMode(@Nullable CustomMode var1) {
      if (this.customMode != var1) {
         this.customMode = var1;
         this.firePropertyChangeEvent(Property.CUSTOM_MODE);
      }
   }

   public void addStatsBlocker(String var1) {
      if (this.statsBlockers == null) {
         this.statsBlockers = FastUtil.newObjectSet();
      }

      this.statsBlockers.add(var1);
   }

   public boolean removeStatsBlocker(String var1) {
      if (this.statsBlockers == null) {
         return false;
      }

      boolean var2 = this.statsBlockers.remove(var1);
      if (this.statsBlockers.isEmpty()) {
         this.statsBlockers = null;
      }

      return var2;
   }

   public boolean isStatsEnabled() {
      return this.statsBlockers == null;
   }

   public void setStatus(ArenaStatus var1) {
      this.setStatus(var1, true, true, true);
   }

   public void setStatus(ArenaStatus var1, boolean var2, boolean var3, boolean var4) {
      Validate.notNull(var1, "status");
      if (this.status != var1) {
         if (Bukkit.isPrimaryThread() || !var2 && !var3) {
            if (var3 && this.exists()) {
               ArenaStatusChangeEvent var5 = new ArenaStatusChangeEvent(this.getApiArena(), this.status, var1);
               Bukkit.getPluginManager().callEvent(var5);
               if (var5.getNewStatus() != var1) {
                  this.setStatus(var5.getNewStatus(), var2, var3, var4);
                  return;
               }
            }

            ArenaStatus var7 = this.status;
            boolean var6 = false;
            if (var2) {
               if (!var1.canHavePlayers()) {
                  this.getPlayersHandler().kickAll(KickReason.ARENA_STOP);
                  this.getSpectators().forEach(var0 -> Service.spectatorsContainer.kickSpectator(var0, KickSpectatorReason.ARENA_STOP));
               }

               if (var7 == ArenaStatus.RUNNING) {
                  this.playersHandler.getAll().forEach(HumanEntity::closeInventory);
                  this.playerPlacedBlocks.clear();
                  this.placedBeds.clear();
                  this.statsBlockers = null;
               }

               if (var7 == ArenaStatus.LOBBY && var1 == ArenaStatus.RUNNING) {
                  this.startHandler.prepareStart();
               }

               if (var1 == ArenaStatus.STOPPED && this.cloneInfo.isClone()) {
                  var6 = true;
               }
            }

            this.status = var1;
            if (var2) {
               if (var1 == ArenaStatus.RUNNING || var7 == ArenaStatus.RUNNING) {
                  this.spawners.forEach(var0 -> var0.update());
                  this.updatePermaLoadedChunks();
               }

               if (var7 == ArenaStatus.LOBBY && var1 == ArenaStatus.RUNNING) {
                  this.startHandler.teleportAndBreakLobby();
               }

               if (var1 == ArenaStatus.LOBBY) {
                  this.resetPlayerTimeOnQuit = this.timeType != ArenaTimeType.UNTOUCHED;
                  this.resetPlayerWeatherOnQuit = this.weatherType != ArenaWeatherType.UNTOUCHED;
               }

               if (var1 == ArenaStatus.RESETTING && MBedwars.getState().isTaskable()) {
                  this.quitPlayerMemories.clear();
                  if (!ConfigValue.restart_oncearenaend || var7 != ArenaStatus.RUNNING && var7 != ArenaStatus.END_LOBBY) {
                     if (var7.canHavePlayers() && this.cloneInfo.isClone()) {
                        var6 = true;
                     } else {
                        this.regenerate();
                     }
                  } else {
                     Bukkit.getScheduler().runTaskLater(MBedwars.instance, () -> Bukkit.shutdown(), 20L);
                  }
               } else if (var7 == ArenaStatus.RESETTING) {
                  Service.regenerationQueue.cancel(this);
               }
            }

            this.expBar = null;
            this.fireUpdateEvent(de.marcely.bedwars.event.ArenaUpdateListener.UpdateType.STATUS);
            if (!this.playersHandler.isEmpty()) {
               this.displayScoreboard(this.getPlayersHandler().getAll());
            }

            if (var6) {
               this.delete((CommandSenderWrapper)null, true);
            } else if (var4) {
               this.save();
            }
         } else {
            throw new ConcurrentModificationException("Arena status can only be changed on the main thread");
         }
      }
   }

   public void eliminateTeam(Team var1, @Nullable Player var2, @Nullable Player var3, List<Team> var4) {
      this.broadcast(Sounds.TEAM_ELIMINATED);
      Bukkit.getPluginManager().callEvent(new TeamEliminateEvent(this.getApiArena(), var1, var2, var3, var4.size() <= 1));
      if (var4.size() == 1) {
         this.endHandler.endRound((Team)var4.get(0));
      } else if (var4.isEmpty()) {
         this.endHandler.endRound(null);
      }
   }

   public void broadcast(String var1) {
      this.getAllParticipants().forEach(var1x -> var1x.sendMessage(var1));
   }

   public void broadcast(VarSound var1) {
      this.getAllParticipants().forEach(var1::play);
   }

   public void broadcastMessage(Message var1) {
      this.getAllParticipants().forEach(var1x -> var1.send(var1x, false));
      var1.free();
   }

   public void broadcastTitle(@Nullable Message var1, @Nullable Message var2, int var3, int var4, int var5) {
      this.getAllParticipants().forEach(var5x -> {
         String var6 = var1 != null ? var1.done(var5x, false) : "";
         String var7 = var2 != null ? var2.done(var5x, false) : "";
         BukkitUtil.sendTitle(var5x, var6, var7, var3, var4, var5);
      });
      if (var1 != null) {
         var1.free();
      }

      if (var2 != null) {
         var2.free();
      }
   }

   public void regenerate() {
      this.regenerate((Consumer<RegenerationResult>)null, (CommandSenderWrapper)null);
   }

   public void regenerate(@Nullable Consumer<RegenerationResult> var1, @Nullable CommandSenderWrapper var2) {
      if (!this.regenerating) {
         if (!this.exists()) {
            throw new IllegalStateException("Arena does not exist");
         }

         if (var1 == null) {
            var1 = var0 -> {};
         }

         if (this.getGameWorld() == null) {
            var1.accept(new RegenerationResult("World \"" + this.gameWorldName + "\" doesn't exist"));
         } else if (this.savingBlocks) {
            var1.accept(new RegenerationResult("Saving blocks"));
         } else {
            ArenaRegenerationStartEvent var3 = new ArenaRegenerationStartEvent(this.getApiArena(), var2, Result.REGENERATE);
            Bukkit.getPluginManager().callEvent(var3);
            if (var3.getResult() == Result.CANCEL) {
               var1.accept(new RegenerationResult("Got cancelled by API"));
            } else {
               try {
                  this.regenerating = true;
                  this.setStatus(ArenaStatus.RESETTING);
                  this.teamsHandler.resetTeams(false);
               } finally {
                  this.regenerating = false;
               }

               if (var3.getResult() == Result.DO_NOT_REGENERATE) {
                  var1.accept(new RegenerationResult(true, null, Duration.ZERO));
               } else {
                  Consumer var8 = var1;
                  var1 = var3x -> {
                     Bukkit.getPluginManager().callEvent(new ArenaRegenerationStopEvent(this.getApiArena(), var2));
                     if (!var3x.isSuccess()) {
                        if (!this.deleting) {
                           this.setStatus(ArenaStatus.STOPPED);
                        }
                     } else {
                        while (!this.regenDurationsHistory.offer(var3x.getDuration().getSeconds() / 1000.0)) {
                           this.regenDurationsHistory.poll();
                        }

                        Set var4 = this.checkIssues(true);
                        this.setStatus(var4.isEmpty() ? ArenaStatus.LOBBY : ArenaStatus.STOPPED);
                     }

                     Service.regenerationQueue.remove(this);
                     var8.accept(var3x);
                     if (!var3x.isSuccess() && !var3x.isCancelled()) {
                        Console.warnArena("Regeneration fai led: " + var3x.getFailReason(), this);
                     }
                  };
                  Service.regenerationQueue.enqueue(this, Regenerator.create(this.regenerationType, this, var1));
               }
            }
         }
      }
   }

   public boolean isInRegenerationQueue() {
      return Service.regenerationQueue.isQueuedOrRunning(this);
   }

   public boolean hasTimer() {
      return this.remainingTime != Integer.MAX_VALUE;
   }

   public Spawner[] getSpawnersAt(Location var1) {
      return !this.gameWorldName.equals(var1.getWorld().getName())
         ? new Spawner[0]
         : this.spawners.stream().filter(var1x -> var1x.getLocation().equalsBlockCoords(var1)).toArray(Spawner[]::new);
   }

   public Spawner[] getSpawnersAt(XYZ var1) {
      return this.spawners.stream().filter(var1x -> var1x.getLocation().equalsBlockCoords(var1)).toArray(Spawner[]::new);
   }

   public void saveRejoinProperties(Player var1) {
      Service.playerPropertiesStorage.getOrLoad(var1, var1x -> {
         var1x.set("bedwars:rejoin_arena_name", this.getName());
         if (Service.bungeecordManager.getServerName() != null) {
            var1x.set("bedwars:rejoin_server_name", Service.bungeecordManager.getServerName());
         } else {
            var1x.remove("bedwars:rejoin_server_name");
         }
      });
   }

   public boolean canPlayerBypassTrap(Player var1) {
      PlayerRecord var2 = this.playersHandler.getRecord(var1);
      return var2 != null && var2.isTrapBypass();
   }

   public boolean isPlayerTrapBypassKeepOnDeath(Player var1) {
      PlayerRecord var2 = this.playersHandler.getRecord(var1);
      return var2 != null && var2.isTrapBypassKeepOnDeath();
   }

   public void removePlayerTrapBypass(Player var1) {
      PlayerRecord var2 = this.playersHandler.getRecord(var1);
      if (var2 != null) {
         var2.setTrapBypass(false);
      }
   }

   public void addPlayerTrapBypass(Player var1, boolean var2) {
      PlayerRecord var3 = this.playersHandler.getRecord(var1);
      if (var3 != null) {
         var3.setTrapBypass(true);
         var3.setTrapBypassKeepOnDeath(var2);
      }
   }

   @Nullable
   public ArenaBedBreakEvent breakBed(@Nullable Player var1, @Nullable String var2, Location var3, Team var4, Cause var5) {
      BedDestructionInfo var6 = BedDestructionInfo.construct(var4);
      var6.setDestroyer(var1);
      var6.setDestroyerName(var2);
      var6.setCause(var5);
      return this.breakBed(var6, var3, true);
   }

   @Nullable
   public ArenaBedBreakEvent breakBed(BedDestructionInfo var1, Location var2, boolean var3) {
      Team var4 = var1.getTargetTeam();
      Player var5 = var1.getDestroyer();
      String var6 = var1.getDestroyerName();
      boolean var7 = false;
      if (this.teamsHandler.isBedDestroyed(var4)) {
         return null;
      }

      if (var6 == null) {
         if (var5 == null) {
            var6 = "Unknown";
            var7 = true;
         } else {
            var6 = BukkitUtil.getPlayerDisplayName(var5);
         }
      }

      Team var8 = var5 != null ? this.getPlayersHandler().getTeam(var5) : null;
      de.marcely.bedwars.api.event.arena.ArenaBedBreakEvent.Result var9 = de.marcely.bedwars.api.event.arena.ArenaBedBreakEvent.Result.DONT_CANCEL;
      if (var8 == null) {
         var8 = Team.WHITE;
      }

      ArenaBedBreakEvent var10 = new ArenaBedBreakEvent(
         this.getApiArena(), var5, var6, var4, var2, var1.getCause(), var9, var1.isPlayingSound(), var1.isSendingTitle(), var1.isSendingChatMessage(), null
      );
      var10.setChatMessage(this.formatBedBreakMessage((Message)var1.getCause().getChatMessage(), var6, var4, var8));
      Bukkit.getPluginManager().callEvent(var10);
      var9 = var10.getResult();
      var6 = var10.getAltDisplayName();
      if (var9 == de.marcely.bedwars.api.event.arena.ArenaBedBreakEvent.Result.DONT_CANCEL) {
         this.getTeamsHandler().setBedDestroyed(var5, var4, true);
      }

      if (var9 == de.marcely.bedwars.api.event.arena.ArenaBedBreakEvent.Result.DONT_CANCEL
         || var9 == de.marcely.bedwars.api.event.arena.ArenaBedBreakEvent.Result.IGNORE_STATE_UPDATE) {
         Iterable<Player> var11 = this.getAllParticipants();
         List<Player> var12 = this.playersHandler.getPlayersInTeam(var4);
         if (var3) {
            this.teamsHandler.destroyBedBlocks(var4);
         }

         if (var5 != null) {
            if (ConfigValue.bed_drops_amount >= 1) {
               DropType var13 = (DropType)Registry.DROP_TYPE.get(ConfigValue.bed_drops_type).orElse(null);
               if (var13 != null) {
                  for (ItemStack var17 : var13.getDroppingMaterials()) {
                     var17.setAmount(var17.getAmount() * ConfigValue.bed_drops_amount);
                     BukkitUtil.giveItem(var5, var17);
                  }
               }
            }

            Service.playerStatsStorage.getOrLoad(var5, var0 -> DefaultPlayerStatSet.BEDS_DESTROYED.addValue(var0, 1));

            for (CoinsHook var25 : Service.hookManager.getHooks(CoinsHook.class)) {
               var25.giveCoins(var5, CoinsEvent.BED_DESTROY);
            }
         }

         for (Player var26 : var12) {
            Service.playerStatsStorage.getOrLoad(var26, var0 -> DefaultPlayerStatSet.BEDS_LOST.addValue(var0, 1));
         }

         if (var10.isPlayingSound()) {
            for (Player var27 : var11) {
               if (this.getPlayersHandler().getTeam(var27) != null && this.getPlayersHandler().getTeam(var27) == var4) {
                  Sounds.BED_DESTROY.play(var27);
               } else {
                  Sounds.BED_DESTROY_ENEMY.play(var27);
               }
            }
         }

         if (var10.isSendingTitle()) {
            for (Player var28 : var11) {
               Team var30 = this.getPlayersHandler().getTeam(var28);
               Messages var31;
               Messages var32;
               if (var30 == var4) {
                  var31 = Messages.Destroyed_Bed_Own_Title;
                  var32 = Messages.Destroyed_Bed_Own_SubTitle;
               } else {
                  var31 = Messages.Destroyed_Bed_Title;
                  var32 = var7 ? Messages.Destroyed_Bed_SubTitle_Playerless : Messages.Destroyed_Bed_SubTitle;
               }

               BukkitUtil.sendTitle(var28, this.formatBedBreakMessage(Message.of(var31), var6, var4, var8), this.formatBedBreakMessage(Message.of(var32), var6, var4, var8));
            }
         }

         if (var10.isSendingChatMessage()) {
            for (Player var29 : var11) {
               ((de.marcely.bedwars.api.message.Message)var10.getChatMessageFunction().apply(var29)).send(var29);
            }
         }

         if (var12.isEmpty()) {
            this.eliminateTeam(var4, var5, null, this.getAliveTeams(true));
         }
      }

      return var10;
   }

   private Message formatBedBreakMessage(Message var1, String var2, Team var3, Team var4) {
      return var1.withPlaceholder("team", var3.getDisplayName())
         .withPlaceholder("teamcolor", "" + var3.getBungeeChatColor())
         .withPlaceholder("player", var2)
         .withPlaceholder("playerteam", var4.getDisplayName())
         .withPlaceholder("playerteamcolor", "" + var4.getBungeeChatColor());
   }

   public List<Team> getAliveTeams(boolean var1, Player... var2) {
      ArrayList var3 = new ArrayList(this.teamsHandler.getEnabledTeams().size());

      for (Team var5 : this.teamsHandler.getEnabledTeams()) {
         if (this.isTeamAlive(var5, var1, var2)) {
            var3.add(var5);
         }
      }

      return var3;
   }

   public boolean isTeamAlive(Team var1, boolean var2, Player... var3) {
      List var4 = this.playersHandler.getPlayersInTeam(var1);
      int var5 = var4.size();

      for (Player var9 : var3) {
         if (var4.contains(var9)) {
            var5--;
         }
      }

      return var5 != 0 || var2 && !this.teamsHandler.isBedDestroyed(var1);
   }

   public Set<Issue> collectIssues(@Nullable CommandSenderWrapper var1) {
      Set var2 = FastUtil.newObjectSet();
      boolean var3 = BaseData.HUB_LOCATION.isPresent();
      if (BukkitUtil.isLocalLobbyEnabled()) {
         if (!var3) {
            var2.add(IssueType.MISSING_GAME_DONE_LOCATION.construct(var1));
         } else if (var3 && this.isInside(BaseData.HUB_LOCATION.getIfLoaded())) {
            var2.add(IssueType.MATCH_AREA_INTERFERES_GAME_DONE_LOCATION.construct(var1));
         }
      }

      if (!this.hasLobbyLocation()) {
         var2.add(IssueType.MISSING_LOBBY.construct(var1));
      }

      if (this.regenerationType != RegenerationType.VOTING) {
         for (Team var5 : this.getTeamsHandler().getEnabledTeams()) {
            if (!this.getTeamsHandler().getSpawnLocations().containsKey(var5)) {
               var2.add(IssueType.MISSING_TEAM_SPAWN.construct(var1, var5.getDisplayName(var1 != null ? var1.getCommandSender() : null)));
            }

            if (this.getTeamsHandler().getBedLocation(var5) == null) {
               var2.add(IssueType.MISSING_TEAM_BED.construct(var1, var5.getDisplayName(var1 != null ? var1.getCommandSender() : null)));
            }
         }

         boolean var6 = true;
         if (this.regenerationType == RegenerationType.REGION && this.minCorner.isZero() && this.maxCorner.isZero()) {
            var6 = false;
            var2.add(IssueType.MISSING_CORNERS.construct(var1));
         }

         if (var6) {
            if (this.gameWorld == null || Bukkit.getWorld(this.gameWorldName) == null) {
               this.gameWorld = null;
               if (this.gameWorldName.equals("%notdefined")) {
                  var2.add(IssueType.MISSING_GAME_WORLD.construct(var1));
               } else {
                  var2.add(IssueType.GAME_WORLD_NOT_LOADED.construct(var1));
               }
            } else if (this.regenerationType == RegenerationType.REGION) {
               if (this.maxCorner.getBlockY() > this.gameWorld.getMaxHeight()) {
                  var2.add(IssueType.REGION_GREATER_THAN_WORLD_MAX_HEIGHT.construct(var1));
               }

               if (this.minCorner.getBlockY() < BukkitUtil.getMinHeight(this.gameWorld)) {
                  var2.add(IssueType.REGION_LESS_THAN_WORLD_MIN_HEIGHT.construct(var1));
               }
            } else if (this.regenerationType == RegenerationType.WORLD && BukkitUtil.isDefaultWorld(this.gameWorld)) {
               var2.add(IssueType.GAME_WORLD_IS_MAIN_WORLD.construct(var1));
            }

            String[] var7 = Service.arenasContainer.getAll().stream().filter(var1x -> var1x != this && this.collidesWith(var1x)).map(Arena::getName).toArray(String[]::new);
            if (var7.length >= 1) {
               var2.add(IssueType.MATCH_AREA_COLLIDES.construct(var1, String.join(", ", var7)));
            }
         }
      }

      return var2;
   }

   public Set<Issue> checkIssues(boolean var1) {
      return this.checkIssues((CommandSender)null, var1);
   }

   public Set<Issue> checkIssues(@Nullable CommandSender var1, boolean var2) {
      return this.checkIssues(var1 != null ? CommandSenderWrapper.wrap(var1) : null, var2);
   }

   public Set<Issue> checkIssues(@Nullable CommandSenderWrapper var1, boolean var2) {
      ArenaIssuesCheckEvent var3;
      if (var2) {
         var3 = new ArenaEnableEvent(this.getApiArena(), this.collectIssues(var1), var1);
      } else {
         var3 = new ArenaIssuesCheckEvent(this.getApiArena(), this.collectIssues(var1), var1);
      }

      Bukkit.getPluginManager().callEvent(var3);
      return var3.getIssues();
   }

   public boolean isInsideSpectatorBounds(Location var1) {
      return ConfigValue.spectator_restricted_by_border
         ? this.isInside(var1)
         : var1.getWorld() == this.getGameWorld() && var1.getY() >= BukkitUtil.getMinHeight(var1.getWorld()) && var1.getY() <= var1.getWorld().getMaxHeight();
   }

   public boolean isInside(Location var1) {
      World var2 = this.getGameWorld();
      if (var2 == null) {
         return false;
      } else if (this.regenerationType == RegenerationType.REGION) {
         XYZ var3 = this.getMinCorner();
         XYZ var4 = this.getMaxCorner();
         return var3.isZero() && var4.isZero()
            ? false
            : var1.getWorld().equals(var2)
               && var3.getX() <= var1.getX()
               && var4.getX() >= var1.getX()
               && var3.getY() <= var1.getY()
               && var4.getY() >= var1.getY()
               && var3.getZ() <= var1.getZ()
               && var4.getZ() >= var1.getZ();
      } else {
         return this.regenerationType != RegenerationType.WORLD
            ? false
            : var1.getWorld().equals(var2) && var1.getY() < var1.getWorld().getMaxHeight() && var1.getY() >= BukkitUtil.getMinHeight(var1.getWorld());
      }
   }

   public boolean isInside(double var1, double var3, double var5) {
      switch (this.regenerationType) {
         case REGION:
            return this.getMinCorner().getX() < var1
               && this.getMaxCorner().getX() > var1
               && this.getMinCorner().getY() < var3
               && this.getMaxCorner().getY() > var3
               && this.getMinCorner().getZ() < var5
               && this.getMaxCorner().getZ() > var5;
         case WORLD:
            return true;
         default:
            return false;
      }
   }

   public boolean isInside(XYZ var1) {
      return this.isInside(var1.getX(), var1.getY(), var1.getZ());
   }

   public boolean isInside(IntXYZ var1) {
      return this.isInside(var1.getX(), var1.getY(), var1.getZ());
   }

   public void teleportHere(Player var1) {
      this.teleportHere(var1, false, null);
   }

   public void teleportHere(Player var1, boolean var2) {
      this.teleportHere(var1, var2, null);
   }

   public void teleportHere(final Player var1, boolean var2, @Nullable Runnable var3) {
      if (this.getSpectatorLocation() != null) {
         this.teleport(var1, this.getSpectatorLocation().toLocation(this.getGameWorld()), var3);
      } else {
         double var4 = 0.0;
         double var6 = 0.0;
         double var8 = 0.0;
         if (!this.getTeamsHandler().getSpawnLocations().isEmpty()) {
            for (Team var11 : this.teamsHandler.getEnabledTeams()) {
               XYZYP var12 = (XYZYP)this.teamsHandler.getSpawnLocations().get(var11);
               if (var12 != null) {
                  this.teleport(var1, var12.toLocation(this.getGameWorld()), var3);
                  return;
               }
            }
         }

         Location var19 = this.getLobbyLocation().getIfLoaded();
         if (var19 != null) {
            this.teleport(var1, var19, var3);
         } else if (this.getRegenerationType() == RegenerationType.REGION) {
            double var20 = this.getMaxCorner().getX() - this.getMinCorner().getX();
            double var13 = this.getMaxCorner().getZ() - this.getMinCorner().getZ();
            var4 = this.getMinCorner().getX() + var20 / 2.0;
            var8 = this.getMinCorner().getZ() + var13 / 2.0;
            var6 = this.getGameWorld().getHighestBlockAt((int)var4, (int)var8).getY() + 2;
            final Location var15 = new Location(this.getGameWorld(), var4, var6, var8);
            this.teleport(var1, var15, var3);
            (new BukkitRunnable() {
               public void run() {
                  if (var15.getY() == 0.0) {
                     var1.setAllowFlight(true);
                     var1.setFlying(true);
                     Arena.this.teleport(var1, var15.add(0.0, Arena.this.getGameWorld().getMaxHeight() / 2.0, 0.0));
                  }
               }
            }).runTaskLater(MBedwars.instance, 20L);
         } else if (this.getRegenerationType() == RegenerationType.WORLD) {
            final Location var21 = this.getGameWorld().getSpawnLocation().clone();
            this.teleport(var1, var21, var3);
            (new BukkitRunnable() {
               public void run() {
                  if (var21.getY() == 0.0) {
                     var1.setAllowFlight(true);
                     var1.setFlying(true);
                  }
               }
            }).runTaskLater(MBedwars.instance, 10L);
         } else if (this.getRegenerationType() == RegenerationType.VOTING) {
            if (var2) {
               Message.of(Messages.CrashMessage_MissingLobbyLocation).send(var1);
            }

            if (var3 != null) {
               var3.run();
            }

            return;
         }

         if (var2) {
            Message.of(Messages.Teleport_Success).withPlaceholder("arena", this.getName()).send(var1);
         }
      }
   }

   public boolean delete(@Nullable CommandSenderWrapper var1, boolean var2) {
      if (this.exists() && !this.deleting) {
         if (var2) {
            ArenaDeleteEvent var3 = new ArenaDeleteEvent(this.getApiArena(), var1);
            Bukkit.getPluginManager().callEvent(var3);
            if (var3.isCancelled()) {
               return false;
            }
         }

         this.deleting = true;
         ArenaStatus var4 = this.getStatus();
         this.setStatus(ArenaStatus.STOPPED, true, true, false);
         this.setSpawnersVisible(false);
         if (!var2) {
            this.setStatus(var4, false, true, false);
         }

         Service.arenasContainer.unregisterArena(this);
         this.updatePermaLoadedChunks();
         if (var2 && this.cloneInfo.isRoot()) {
            IOUtil.deleteRecursively(this.getFolder());
         }

         if (this.cloneInfo.isClone()) {
            Service.arenaCloningManager.cleanupDeletedClone(this);
         }

         this.fireUpdateEvent(de.marcely.bedwars.event.ArenaUpdateListener.UpdateType.REMOVE);
         Bukkit.getPluginManager().callEvent(new ArenaUnloadEvent(this.getApiArena()));
         return true;
      } else {
         return false;
      }
   }

   public void forceStart(Player var1) {
      int var2 = Math.max(1, ConfigValue.forcestart_time);
      boolean var3 = this.getPlayersCount() >= this.getMinPlayers();
      boolean var4 = this.expBar != null && this.expBar.getValue() <= ConfigValue.forcestart_time;
      if (var4) {
         Message.of(Messages.ForceStart_Already).send(var1);
      } else if (!var3 && !ConfigValue.forcestart_ignoreminplayers) {
         Message.of(Messages.TooLess_Players).withPlaceholder("arena", this.getDisplayName()).send(var1);
      } else if (!var3) {
         this.setStatus(ArenaStatus.RUNNING);
         Sounds.LOBBY_FORCESTART.play(var1);
         this.broadcastMessage(Message.of(Messages.Countdown_Changed).withPlaceholder("number", "0"));
      } else {
         this.gameLoop.getLobbyLoop().setCountdownSeconds(var2, false);
         Sounds.LOBBY_FORCESTART.play(var1);
         this.broadcastMessage(Message.of(Messages.Countdown_Changed).withPlaceholder("number", Helper.get().formatNumber(ConfigValue.forcestart_time)));
      }
   }

   public int calculateLobbyCountdown() {
      String var1 = PlaceholderReplacer.of(ConfigValue.lobby_countdownstart_calculation)
         .set("teams", () -> "" + this.getTeamsHandler().getEnabledTeams().size())
         .set("teamplayers", () -> "" + this.getPlayersPerTeam())
         .done();
      Double var2 = StringUtil.evalDouble(var1);
      if (var2 != null) {
         return (int)var2.doubleValue();
      }

      Console.warn("Something in the config 'lobby-countdownstart-calculation' seems to be wrong! (Error)");
      return (this.getPlayersPerTeam() + this.getTeamsHandler().getEnabledTeams().size()) * 10 + 1;
   }

   public boolean isInNonBuildableRadius(Location var1, boolean var2) {
      Location var3 = var1.clone();
      var3.add(0.5, 0.5, 0.5);
      if (var2) {
         int var4 = var1.getBlockX() >> 4;
         int var5 = var1.getBlockZ() >> 4;
         int var6 = Math.max(1, (int)Math.ceil(ConfigValue.notbuildableradius_dealers / 16.0));

         for (int var7 = -var6; var7 <= var6; var7++) {
            for (int var8 = -var6; var8 <= var6; var8++) {
               for (PacketHologramSkin var11 : Service.packetHologramsContainer.getHologramsInChunk(this.gameWorld, var4 + var7, var5 + var8)) {
                  HologramControllerType var12 = var11.getHologramImpl().getControllerType();
                  if (ConfigValue.notbuildableradius_enabled
                     && (var12 == HologramControllerType.DEALER || var12 == HologramControllerType.UPGRADE_DEALER)
                     && var11.getLocation().distanceSquared(var3) <= ConfigValue.notbuildableradius_dealers * ConfigValue.notbuildableradius_dealers) {
                     return true;
                  }

                  if (var11.getType() != HologramSkinType.HOLOGRAM) {
                     float var13 = var3.getBlockX();
                     float var14 = var3.getBlockY();
                     float var15 = var3.getBlockZ();
                     Location var16 = var11.getLocation();
                     float var17 = var11.getWidth() / 2.0F;
                     float var18 = var11.getHeight();
                     if (!(var16.getX() + var17 < var13)
                        && !(var16.getX() - var17 > var13 + 1.0F)
                        && !(var16.getZ() + var17 < var15)
                        && !(var16.getZ() - var17 > var15 + 1.0F)
                        && !(var16.getY() + var18 < var14)
                        && !(var16.getY() > var14 + 1.0F)) {
                        return true;
                     }
                  }
               }
            }
         }
      }

      if (!ConfigValue.notbuildableradius_enabled) {
         return false;
      }

      if (ConfigValue.notbuildableradius_teamspawn > 0) {
         for (Team var21 : this.getTeamsHandler().getEnabledTeams()) {
            XYZYP var23 = this.getTeamsHandler().getSpawnLocation(var21);
            if (var23 != null
               && var23.toLocation(this.getGameWorld()).distanceSquared(var3) <= ConfigValue.notbuildableradius_teamspawn * ConfigValue.notbuildableradius_teamspawn) {
               return true;
            }
         }
      }

      if (ConfigValue.notbuildableradius_itemspawner > 0) {
         for (Spawner var22 : this.spawners) {
            if (var22.getLocation().toLocation(this.getGameWorld()).distanceSquared(var3)
               <= ConfigValue.notbuildableradius_itemspawner * ConfigValue.notbuildableradius_itemspawner) {
               return true;
            }
         }
      }

      return false;
   }

   public boolean rename(String var1) {
      if (BedwarsAPI.getGameAPI().getArenaByExactName(var1) == null && isValidName(var1)) {
         this.save(false);
         if (this.cloneInfo.isRoot()) {
            try {
               Service.parallelFileIO.move(this.getFolder(), getArenaFolder(var1));
            } catch (Exception var3) {
               var3.printStackTrace();
               return false;
            }
         }

         Service.arenasContainer.renameArena(this, var1);
         this.setName(var1);
         this.save();
         return true;
      } else {
         return false;
      }
   }

   public void setActionBarText(String var1) {
      if (ConfigValue.actionbar_enabled) {
         for (PlayerRecord var3 : this.playersHandler.getRecords()) {
            var3.getActionBar().setMessage(var1);
         }
      }
   }

   public void setActionBarMessage(Message var1, int var2) {
      if (ConfigValue.actionbar_enabled) {
         for (PlayerRecord var4 : this.playersHandler.getRecords()) {
            var4.getActionBar().setTemporaryMessage(var1.done(var4.getPlayer(), false), var2);
         }
      }
   }

   public void updateAllActionBars() {
      this.updateTeamActionBar(null);
   }

   public void updateTeamActionBar(@Nullable Team var1) {
      if (ConfigValue.actionbar_enabled) {
         for (PlayerRecord var3 : this.playersHandler.getRecords()) {
            Team var4 = var3.getTeam();
            ActionBarAnimation var5 = var3.getActionBar();
            if (var4 != null && (var1 == null || var1 == var4) && var5 != null) {
               String var6 = Message.ofString(ConfigValue.actionbar_ingame_text)
                  .withPlaceholder("team-color", var4.getBungeeChatColor())
                  .withPlaceholder("team-display-name", var4.getDisplayName())
                  .withPlaceholder("team-players", this.playersHandler.getPlayersInTeam(var4).size())
                  .withPlaceholder("players-per-team", this.getPlayersPerTeam())
                  .done(var3.getPlayer());
               var5.setMessage(var6);
            }
         }
      }
   }

   public void markPlayerPlacedBlock(IntXYZ var1) {
      if (GameAPI.get().isPlayerBlockMarkingSupported()) {
         this.playerPlacedBlocks.add(var1);
      }
   }

   public boolean unmarkPlayerPlacedBlock(IntXYZ var1) {
      return !GameAPI.get().isPlayerBlockMarkingSupported() ? false : this.playerPlacedBlocks.remove(var1);
   }

   public boolean isPlayerPlacedBlock(IntXYZ var1) {
      return !GameAPI.get().isPlayerBlockMarkingSupported() ? false : this.playerPlacedBlocks.contains(var1);
   }

   public boolean collidesWith(Arena var1) {
      if (var1 != this && var1.getRegenerationType().isNormal() && this.regenerationType.isNormal() && this.gameWorldName != null && var1.gameWorldName != null && this.gameWorldName.equals(var1.gameWorldName)) {
         if (this.getRegenerationType() == RegenerationType.REGION && var1.getRegenerationType() == RegenerationType.REGION) {
            XYZ var2 = this.getMinCorner();
            XYZ var3 = this.getMaxCorner();
            XYZ var4 = var1.getMinCorner();
            XYZ var5 = var1.getMaxCorner();
            return MathUtil.boxesOverlap3D(
               var2.getX(),
               var2.getY(),
               var2.getZ(),
               var3.getX() - var2.getX(),
               var3.getY() - var2.getY(),
               var3.getZ() - var2.getZ(),
               var4.getX(),
               var4.getY(),
               var4.getZ(),
               var5.getX() - var4.getX(),
               var5.getY() - var4.getY(),
               var5.getZ() - var4.getZ()
            );
         } else {
            return true;
         }
      } else {
         return false;
      }
   }

   public void notifyCollidingArena(Player var1) {
      for (Arena var3 : Service.arenasContainer.getAll()) {
         if (this.collidesWith(var3)) {
            String var4 = null;
            switch (this.getRegenerationType()) {
               case REGION:
                  var4 = "/bw arena setposition " + this.getName();
                  break;
               case WORLD:
                  var4 = "/bw arena setworld " + this.getName();
                  break;
               default:
                  return;
            }

            var1.sendMessage(" ");
            Message.of(Messages.Arena_CollidingArena).withPlaceholder("arena", var3.getName()).withPlaceholder("command", var4).send(var1);
            return;
         }
      }
   }

   public void teleport(Player var1, Location var2) {
      this.teleport(var1, var2, null);
   }

   public void teleport(Player var1, Location var2, @Nullable Runnable var3) {
      if (var1.isOnline()) {
         var2 = var2.clone().add(0.0, 0.1, 0.0);
         Service.teleportationProcessor.teleport(var1, var2, var3, true);
      }
   }

   public void stopAllSpecialItems() {
      for (int var1 = this.activeSpecialItemSessions.size() - 1; var1 >= 0; var1--) {
         this.activeSpecialItemSessions.get(var1).stop();
      }
   }

   public void stopSpecialItemsOnQuit(Player var1) {
      for (int var2 = this.activeSpecialItemSessions.size() - 1; var2 >= 0; var2--) {
         SpecialItemUseSession var3 = this.activeSpecialItemSessions.get(var2);
         if (var3.isStoppedWithPlayerQuit() && var3.getEvent().getPlayer() == var1) {
            var3.stop();
         }
      }
   }

   public void applyTimeAndWeather(Player var1, boolean var2) {
      if (var2) {
         ArenaTimeType var3 = this.timeType;
         ArenaWeatherType var4 = this.weatherType;
         if (var3 == ArenaTimeType.UNTOUCHED && ConfigValue.always_day) {
            var3 = ArenaTimeType.NOON;
         }

         if (var4 == ArenaWeatherType.UNTOUCHED && ConfigValue.no_rain) {
            var4 = ArenaWeatherType.CLEAR;
         }

         if (var3 != ArenaTimeType.UNTOUCHED) {
            var1.setPlayerTime(var3.getTicks(), false);
         } else {
            var1.resetPlayerTime();
         }

         if (var4 != ArenaWeatherType.UNTOUCHED) {
            var1.setPlayerWeather(var4.asBukkit());
         } else {
            var1.resetPlayerWeather();
         }
      } else {
         if (this.resetPlayerTimeOnQuit) {
            var1.resetPlayerTime();
         }

         if (this.resetPlayerWeatherOnQuit) {
            var1.resetPlayerWeather();
         }
      }
   }

   public void updateActiveTickState() {
      if (this.idle) {
         if (this.getPlayersCount() >= 1) {
            this.idle = false;
            Service.arenasContainer.activateArena(this);
         }
      } else if (this.getPlayersCount() == 0) {
         this.idle = true;
         Service.arenasContainer.deactivateArena(this);
         this.gameLoop.tick();
      }
   }

   public void updateTeamColors(Team var1) {
      if (ConfigValue.player_color) {
         List var2 = this.playersHandler.getPlayersInTeam(var1);
         if (!var2.isEmpty()) {
            this.sendTeamColorPacket(this.getPlayersHandler().getAll(), var2, var1);
            this.sendTeamColorPacket(this.getSpectators(), var2, var1);
         } else {
            Version.getHandler().removeScoreboardTeam(this.getPlayersHandler().getAll(), this.getScoreboardTeamName(var1));
            Version.getHandler().removeScoreboardTeam(this.getSpectators(), this.getScoreboardTeamName(var1));
         }
      }
   }

   public void applyAllTeamColorsToPlayer(Player var1) {
      if (ConfigValue.player_color) {
         for (Team var3 : this.getTeamsHandler().getEnabledTeams()) {
            this.sendTeamColorPacket(Collections.singleton(var1), this.playersHandler.getPlayersInTeam(var3), var3);
         }
      }
   }

   public void clearAllTeamColorsForPlayer(Player var1) {
      if (ConfigValue.player_color) {
         for (Team var3 : this.getAliveTeams(false)) {
            Version.getHandler().removeScoreboardTeam(Collections.singleton(var1), this.getScoreboardTeamName(var3));
         }
      }
   }

   private void sendTeamColorPacket(Collection<Player> var1, Collection<Player> var2, Team var3) {
      TeamInfo var4 = new TeamInfo();
      var4.setName(this.getScoreboardTeamName(var3));
      var4.setColor(Helper.get().getBukkitChatColorFromBungee(var3.getBungeeChatColor()));
      var4.setPrefix(var3.getBungeeChatColor().toString());
      var4.setEntriesFromPlayers(var2);
      Version.getHandler().sendScoreboardTeam(var1, var4);
   }

   private String getScoreboardTeamName(Team var1) {
      return TeamInfo.formatTeamName("t_" + var1.ordinal());
   }

   public void updateSpawnerVisibilityHolograms() {
      World var1 = this.getGameWorld();
      if (this.spawnersVisible && var1 != null) {
         Iterator var2 = this.spawnerVisibilityHolograms.iterator();

         while (var2.hasNext()) {
            Pair<PacketHologram, List<Spawner>> var3 = (Pair<PacketHologram, List<Spawner>>)var2.next();

            for (Spawner var5 : var3.getValue()) {
               if (!var5.exists()) {
                  ((PacketHologram)var3.getKey()).remove();
                  var2.remove();
                  break;
               }
            }
         }

         for (Spawner var15 : this.spawners) {
            boolean var18 = this.spawnerVisibilityHolograms.stream().filter(var1x -> ((List)var1x.getValue()).contains(var15)).findAny().isPresent();
            if (!var18) {
               for (Pair var7 : this.spawnerVisibilityHolograms
                  .stream()
                  .filter(var1x -> !((List)var1x.getValue()).contains(var15))
                  .filter(var1x -> var15.getLocation().equalsBlockCoords(((Spawner)((List)var1x.getValue()).get(0)).getLocation()))
                  .collect(Collectors.toList())) {
                  ((PacketHologram)var7.getKey()).remove();
                  this.spawnerVisibilityHolograms.remove(var7);
               }
            }
         }

         LinkedHashMap<Object, List<Spawner>> var14 = new LinkedHashMap<>();

         for (Spawner var19 : this.spawners) {
            boolean var22 = this.spawnerVisibilityHolograms.stream().filter(var1x -> ((List)var1x.getValue()).contains(var19)).findAny().isPresent();
            if (!var22) {
               var14.compute(var19.getLocation(), (var1x, var2x) -> {
                  if (var2x == null) {
                     var2x = new ArrayList<>(1);
                  }

                  var2x.add(var19);
                  return var2x;
               });
            }
         }

         for (List<Spawner> var20 : var14.values()) {
            LinkedHashMap<DropType, List<Spawner>> var23 = new LinkedHashMap<>();

            for (Spawner var26 : var20) {
               var23.compute(var26.getInternalDropType(), (var1x, var2x) -> {
                  if (var2x == null) {
                     var2x = new ArrayList<>(1);
                  }

                  var2x.add(var26);
                  return var2x;
               });
            }

            int var25 = 0;

            for (List<Spawner> var8 : var23.values()) {
               ArmorStandParameters var9 = new ArmorStandParameters();
               DropType var10 = ((Spawner)var8.get(0)).getInternalDropType();
               Location var11 = ((Spawner)var8.get(0)).getLocation().toLocation(this.getGameWorld());
               if (var8.size() == 1) {
                  var9.name(var10.getName());
               } else {
                  var9.name(var8.size() + "x " + var10.getName());
               }

               var9.small(true);
               var9.invisible(true);
               var9.helmetItem = var10.getIcon();
               var9.marker = true;
               var11.add(0.0, -0.4 + var25 * 0.3, 0.0);
               PacketHologram var12 = PacketHologramFactory.spawn(PacketHologramType.ARMOR_STAND, var9, var11);
               this.spawnerVisibilityHolograms.add(new Pair(var12, var8));
               var25++;
            }
         }
      } else {
         this.spawnerVisibilityHolograms.forEach(var0 -> ((PacketHologram)var0.getKey()).remove());
         this.spawnerVisibilityHolograms.clear();
      }
   }

   public void setSpawnersVisible(boolean var1) {
      if (this.spawnersVisible != var1) {
         this.spawnersVisible = var1;
         this.updateSpawnerVisibilityHolograms();
         this.fireUpdateEvent(de.marcely.bedwars.event.ArenaUpdateListener.UpdateType.TOGGLE_SPAWNERS_VISIBILITY);
      }
   }

   public boolean hasLobbyLocation() {
      return this.lobbyLocation.isPresent();
   }

   public void addSpawner(Spawner var1) {
      if (!this.spawners.contains(var1)) {
         this.spawners.add(var1);
         if (this.gameWorld != null) {
            var1.update();
            this.updateSpawnerVisibilityHolograms();
            this.updatePermaLoadedChunks();
         }
      }
   }

   public Spawner[] getSpawnersByType(DropType var1) {
      return this.spawners.stream().filter(var1x -> var1x.getInternalDropType() == var1).toArray(Spawner[]::new);
   }

   public void displayScoreboard(Player var1) {
      this.displayScoreboard(Collections.singleton(var1));
   }

   public void displayScoreboard(Collection<Player> var1) {
      if (ConfigValue.scoreboard_enabled) {
         ScoreboardType var2 = null;
         switch (this.status) {
            case LOBBY:
               var2 = ScoreboardType.LOBBY;
               break;
            case RUNNING:
               var2 = ScoreboardType.INGAME;
               break;
            case END_LOBBY:
               var2 = ScoreboardType.END_LOBBY;
         }

         if (var2 != null) {
            for (ScoreboardHook var4 : Service.hookManager.getHooks(ScoreboardHook.class)) {
               var1.forEach(var4::hideScoreboard);
            }

            for (Player var6 : var1) {
               Service.scoreboardHandler.display(var6, this.apiArena, var2);
            }
         }
      }
   }

   public void updateScoreboard(ScoreboardUpdateCause var1, Object var2) {
      if (ConfigValue.scoreboard_enabled) {
         Service.scoreboardHandler.update(var1, this.apiArena, var2);
      }
   }

   public void hideScoreboard(Player var1) {
      if (ConfigValue.scoreboard_enabled) {
         for (ScoreboardHook var3 : Service.hookManager.getHooks(ScoreboardHook.class)) {
            var3.restoreScoreboard(var1);
         }

         Service.scoreboardHandler.hide(var1);
      }
   }

   @Nullable
   public Team getTeamAtBase(XYZ var1) {
      for (Team var3 : this.teamsHandler.getEnabledTeams()) {
         if (this.isInsideTeamBase(var1, var3)) {
            return var3;
         }
      }

      return null;
   }

   public boolean isInsideTeamBase(XYZ var1, Team var2) {
      XYZYP var3 = this.teamsHandler.getSpawnLocation(var2);
      XYZD var4 = this.teamsHandler.getBedLocation(var2);
      return var3 != null && var3.distanceSquared(var1) <= ConfigValue.upgrade_spawnsize * ConfigValue.upgrade_spawnsize
         ? true
         : var4 != null && var4.distanceSquared(var1) <= ConfigValue.upgrade_spawnsize * ConfigValue.upgrade_spawnsize;
   }

   public void setBedBlock(Block var1, Team var2) {
      try {
         XYZD var3 = new XYZD(var1.getLocation());
         Direction var4 = null;
         if (MaterialUtil.isBed(ConfigValue.bed_block.getMaterial(), false)) {
            boolean var5 = false;
            if (Version.getInfo().getMajorVersion() >= 13) {
               Object var6 = ReflectionUtil.getDeclaredMethod(Block.class, "getBlockData", new Class[0]).invoke(var1);
               if (var6 instanceof Bed) {
                  Bed var7 = (Bed)var6;
                  var4 = Direction.fromBlockFace(var7.getFacing());
                  var5 = var7.getPart() == Part.HEAD;
               }
            } else {
               var5 = var1.getData() >= 8;
               var4 = Direction.fromLegacy(var1.getData() % 4);
            }

            if (var5 && var4 != null) {
               var3.add(-var4.getModX(), 0.0, -var4.getModZ());
            }
         } else if (Version.getInfo().getMajorVersion() >= 13) {
            Object var9 = ReflectionUtil.getDeclaredMethod(Block.class, "getBlockData", new Class[0]).invoke(var1);
            if (var9 instanceof Directional) {
               var4 = Direction.fromBlockFace(((Directional)var9).getFacing());
            }
         } else {
            var4 = Direction.fromLegacy(var1.getData());
         }

         if (var4 != null) {
            var3.setDirection(var4);
         }

         this.teamsHandler.setBedLocation(var3, var2);
      } catch (Exception var8) {
         var8.printStackTrace();
      }
   }

   @Nullable
   public String tryJoinOrRejoin(Player var1, AddPlayerCause var2) {
      Message var3 = this.tryJoinOrRejoinMessage(var1, var2);
      return var3 != null ? var3.done(var1) : null;
   }

   private Message tryJoinOrRejoinMessage(Player var1, AddPlayerCause var2) {
      if (this.getRegenerationType() != RegenerationType.VOTING && this.getGameWorld() == null) {
         return Message.of(Messages.Arena_JoinIssue_WorldDoesntExists).withPlaceholder("arena", this.getName());
      }

      switch (this.getStatus()) {
         case LOBBY:
            AddPlayerIssue var5 = this.getPlayersHandler().addPlayer(var1, null, var2);
            return var5 != null ? (Message)var5.getHintMessage((de.marcely.bedwars.api.remote.RemoteArena)this.getApiArena()) : null;
         case RUNNING:
            if (this.getGameWorld() != null && this.hasLobbyLocation()) {
               QuitPlayerMemory var3 = this.quitPlayerMemories.get(var1.getUniqueId());
               if (var3 != null) {
                  RejoinPlayerIssue var4 = this.playersHandler.rejoinPlayer(var1, RejoinPlayerCause.JOIN_DIRECTLY, var3);
                  if (var4 == null) {
                     return null;
                  }
               }

               if (!ConfigValue.spectating) {
                  return Message.of(Messages.JoinMessage_running).withPlaceholder("arena", this.getDisplayName());
               }

               Service.spectatorsContainer.addSpectator(var1, this, SpectateReason.ENTER);
               return null;
            }

            return Message.of(Messages.Arena_JoinIssue_WorldDoesntExists).withPlaceholder("arena", this.getName());
         case END_LOBBY:
         case RESETTING:
            return Message.of(Messages.JoinMessage_reseting).withPlaceholder("arena", this.getDisplayName());
         case STOPPED:
            return Message.of(Messages.JoinMessage_stopped).withPlaceholder("arena", this.getDisplayName());
         default:
            return null;
      }
   }

   public void firePropertyChangeEvent(Property var1) {
      if (this.exists()) {
         Bukkit.getPluginManager().callEvent(new ArenaPropertyChangeEvent(this.getApiArena(), var1));
      }
   }

   public void fireUpdateEvent(de.marcely.bedwars.event.ArenaUpdateListener.UpdateType var1) {
      Service.synchronizer.runOnMainThread(() -> {
         if (var1 == de.marcely.bedwars.event.ArenaUpdateListener.UpdateType.ADD || var1 == de.marcely.bedwars.event.ArenaUpdateListener.UpdateType.REMOVE || this.exists()) {
            for (ArenaUpdateListener var3 : Service.arenasContainer.getListeners()) {
               try {
                  var3.onUpdate(this, var1);
               } catch (Throwable var5) {
                  var5.printStackTrace();
               }
            }
         }
      });
   }

   public void sendWorldProblemHint(CommandSenderWrapper var1) {
      Message.of(Messages.Problem_Arena_World).withPlaceholder("arena", this.name).send(var1);
      String var2 = "/mbedwars arena %s " + this.name;
      if (this.regenerationType == RegenerationType.REGION) {
         var2 = String.format(var2, "setcorners");
      } else {
         var2 = String.format(var2, "setworld");
      }

      var1.sendMessage(Message.of(Messages.FixProblemWith).done(var1) + var2);
   }

   public void sendWorldProblemHint(CommandSender var1) {
      this.sendWorldProblemHint(CommandSenderWrapper.wrap(var1));
   }

   public void refreshOpenUpgradeShops(Team var1) {
      for (Player var3 : this.playersHandler.getPlayersInTeam(var1)) {
         if (Service.weakMetadataStore.hasMarker(var3, de.marcely.bedwars.util.collection.WeakMetadataStore.Marker.OPEN_UPGRADE_SHOP)) {
            UpgradeShop.open(var3, this, var1, UpgradeShopOpenCause.REFRESH);
         }
      }
   }

   public void updatePermaLoadedChunks() {
      World var1 = this.getGameWorld();
      if (var1 != null && this.status == ArenaStatus.RUNNING && this.exists()) {
         Set var2 = FastUtil.newObjectSet();

         for (Spawner var4 : this.spawners) {
            XYZ var5 = var4.getLocation();
            var2.add(new de.marcely.bedwars.arena.regen.world.ChunksPermaLoader.ChunkCoord(var5.getBlockX() >> 4, var5.getBlockZ() >> 4));
         }

         for (Team var8 : this.teamsHandler.getEnabledTeams()) {
            XYZYP var9 = this.teamsHandler.getSpawnLocation(var8);
            XYZYP var6 = this.teamsHandler.getSpawnLocation(var8);
            if (var9 != null) {
               var2.add(new de.marcely.bedwars.arena.regen.world.ChunksPermaLoader.ChunkCoord(var9.getBlockX() >> 4, var9.getBlockZ() >> 4));
            }

            if (var6 != null) {
               var2.add(new de.marcely.bedwars.arena.regen.world.ChunksPermaLoader.ChunkCoord(var6.getBlockX() >> 4, var6.getBlockZ() >> 4));
            }
         }

         this.permaLoadedChunksTracker.updateChunks(var1, var2);
      } else {
         this.permaLoadedChunksTracker.updateChunks(null, Collections.emptySet());
      }
   }

   public boolean canModifyBlock(Player var1, Block var2, @Nullable BlockEvent var3, boolean var4, boolean var5, boolean var6) {
      Material var7 = var2.getType();
      Material var8 = MaterialUtil.toItemMaterial(var7);
      PlayerModifyBlockPermissionEvent var9 = new PlayerModifyBlockPermissionEvent(var1, this.apiArena, var2, var3);
      Location var10 = var2.getLocation();
      if (var4 && ConfigValue.destroyblock_builtbyplayers && !this.isPlayerPlacedBlock(new IntXYZ(var10)) && (!ConfigValue.destroyable_fire || var2.getType() != Material.FIRE)) {
         var9.setIssuePresent(de.marcely.bedwars.api.event.player.PlayerModifyBlockPermissionEvent.Issue.NON_PLAYER_PLACED, true);
      }

      if (var5 && !BukkitUtil.canBreakBlock(var2.getType(), var8)) {
         var9.setIssuePresent(de.marcely.bedwars.api.event.player.PlayerModifyBlockPermissionEvent.Issue.BLACKLISTED_MATERIAL, true);
      }

      if (var6 && this.isInNonBuildableRadius(var10, true)) {
         var9.setIssuePresent(de.marcely.bedwars.api.event.player.PlayerModifyBlockPermissionEvent.Issue.INSIDE_NON_BUILD_RADIUS, true);
      }

      if (!this.isInside(var10)) {
         var9.setIssuePresent(de.marcely.bedwars.api.event.player.PlayerModifyBlockPermissionEvent.Issue.OUTSIDE_ARENA, true);
      }

      Bukkit.getPluginManager().callEvent(var9);
      return !var9.hasIssues();
   }

   @Nullable
   public ChestType getChestType(Block var1) {
      if (!this.isInside(var1.getX(), var1.getY(), var1.getZ()) && var1.getWorld() != this.getGameWorld()) {
         return null;
      } else {
         Material var2 = var1.getType();
         if (ConfigValue.teamchest_enabled && var2 == ConfigValue.teamchest_block) {
            return ChestType.TEAM;
         } else if (var2 == XMaterial.ENDER_CHEST.get()) {
            return ChestType.PRIVATE;
         } else {
            return !var2.name().contains("CHEST") && !var2.name().endsWith("SHULKER_BOX") ? null : ChestType.VANILLA;
         }
      }
   }

   @Nullable
   public Supplier<Inventory> resolveChestInventory(Block var1, @Nullable ChestType var2, Player var3) {
      if (this.status != ArenaStatus.LOBBY && this.status.canHavePlayers()) {
         if (var2 == null) {
            var2 = this.getChestType(var1);
            if (var2 == null) {
               return null;
            }
         }

         if (var2 != ChestType.VANILLA) {
            PlayerRecord var4 = this.playersHandler.getRecord(var3);
            if (var4 == null) {
               return null;
            }

            Inventory var5;
            switch (var2) {
               case TEAM:
                  var5 = this.teamsHandler.getOrCreateTeamChest(var4.getTeam());
                  break;
               case PRIVATE:
                  var5 = var4.getPrivateInventory();
                  break;
               default:
                  throw new UnsupportedOperationException();
            }

            this.teamsHandler.applyEnchantmentsToInventory(var4.getTeam(), var5);
            return () -> var5;
         } else {
            return !this.playersHandler.contains(var3) ? null : LazyReference.of(() -> ((InventoryHolder)var1.getState()).getInventory());
         }
      } else {
         return null;
      }
   }

   public long[] getRegionChunkKeys() {
      int var1 = (int)this.minCorner.getX() >> 4;
      int var2 = (int)this.minCorner.getZ() >> 4;
      int var3 = (int)this.maxCorner.getX() >> 4;
      int var4 = (int)this.maxCorner.getZ() >> 4;
      long[] var5 = new long[(var3 - var1 + 1) * (var4 - var2 + 1)];
      int var6 = 0;

      for (int var7 = var1; var7 <= var3; var7++) {
         for (int var8 = var2; var8 <= var4; var8++) {
            var5[var6++] = CryptoUtil.packInts(var7, var8);
         }
      }

      return var5;
   }

   @Nullable
   public Player findNearestEnemy(Player var1) {
      return this.findNearestEnemy(var1.getLocation(), this.getPlayersHandler().getRecord(var1).getTeam());
   }

   @Nullable
   public Player findNearestEnemy(Location var1, Team var2) {
      return this.getPlayersHandler()
         .getRecords()
         .stream()
         .filter(var1x -> var1x.getTeam() != var2)
         .<Player>map(PlayerRecord::getPlayer)
         .filter(var1x -> var1x.getWorld() == var1.getWorld())
         .min(Comparator.comparingDouble(var1x -> var1x.getLocation().distanceSquared(var1)))
         .orElse(null);
   }

   public File getFolder() {
      return this.cloneInfo.isClone() ? getArenaFolder(this.cloneInfo.getParentArena().name) : getArenaFolder(this.name);
   }

   public static File getArenaFolder(String var0) {
      return new File(Files.arenasDir, var0);
   }

   public void save() {
      this.save(true);
   }

   public void save(boolean var1) {
      ArenaData.save(this, var1);
   }

   public boolean exists() {
      return this.existsFlag;
   }

   public static boolean isValidName(String var0) {
      return var0.matches("^([a-zA-Z0-9\\?\\!\\_\\-\\'\\#])*$");
   }

   @Generated
   public ImplArena getApiArena() {
      return this.apiArena;
   }

   @Generated
   public String getName() {
      return this.name;
   }

   @Generated
   public int getPlayersPerTeam() {
      return this.playersPerTeam;
   }

   @Generated
   public int getMinPlayers() {
      return this.minPlayers;
   }

   @Generated
   public RegenerationType getRegenerationType() {
      return this.regenerationType;
   }

   @Generated
   public List<String> getAuthors() {
      return this.authors;
   }

   @Generated
   public boolean hasCustomName() {
      return this.hasCustomName;
   }

   @Generated
   public String getCustomName() {
      return this.customName;
   }

   @Generated
   public XYZ getMinCorner() {
      return this.minCorner;
   }

   @Generated
   public XYZ getMaxCorner() {
      return this.maxCorner;
   }

   @Generated
   public XYZYP getSpectatorLocation() {
      return this.spectatorLocation;
   }

   @Generated
   public List<Spawner> getSpawners() {
      return this.spawners;
   }

   @Generated
   public World getGameWorld() {
      return this.gameWorld;
   }

   @Generated
   public String getGameWorldName() {
      return this.gameWorldName;
   }

   @Generated
   public Environment getGameWorldEnvironment() {
      return this.gameWorldEnvironment;
   }

   @Generated
   public CustomWorldFormat getCustomWorldFormat() {
      return this.customWorldFormat;
   }

   @Generated
   public SerializeableObject getCustomWorldProperties() {
      return this.customWorldProperties;
   }

   @Generated
   public OptionalLocation getLobbyLocation() {
      return this.lobbyLocation;
   }

   @Generated
   public ArenaWeatherType getWeatherType() {
      return this.weatherType;
   }

   @Generated
   public ArenaTimeType getTimeType() {
      return this.timeType;
   }

   @Generated
   public Environment getLobbyWorldEnvironment() {
      return this.lobbyWorldEnvironment;
   }

   @Generated
   public boolean isIdle() {
      return this.idle;
   }

   @Generated
   public boolean isSavingBlocks() {
      return this.savingBlocks;
   }

   @Generated
   public boolean isRegenerating() {
      return this.regenerating;
   }

   @Generated
   public ArenaStatus getStatus() {
      return this.status;
   }

   @Generated
   public boolean isExistsFlag() {
      return this.existsFlag;
   }

   @Generated
   public boolean isDeleting() {
      return this.deleting;
   }

   @Generated
   public BeautifulExpBar getExpBar() {
      return this.expBar;
   }

   @Generated
   public LobbyHotbarHandler getLobbyHotbarHandler() {
      return this.lobbyHotbarHandler;
   }

   @Generated
   public int getRemainingTime() {
      return this.remainingTime;
   }

   @Generated
   public Instant getRoundStartTime() {
      return this.roundStartTime;
   }

   @Generated
   public Instant getRoundStopTime() {
      return this.roundStopTime;
   }

   @Generated
   public Set<String> getStatsBlockers() {
      return this.statsBlockers;
   }

   @Generated
   public Map<IntXYZ, UUID> getPlacedBeds() {
      return this.placedBeds;
   }

   @Generated
   public Set<IntXYZ> getPlayerPlacedBlocks() {
      return this.playerPlacedBlocks;
   }

   @Generated
   public List<SpecialItemUseSession> getActiveSpecialItemSessions() {
      return this.activeSpecialItemSessions;
   }

   @Generated
   public boolean isSpawnersVisible() {
      return this.spawnersVisible;
   }

   @Generated
   public Collection<Pair<PacketHologram, List<Spawner>>> getSpawnerVisibilityHolograms() {
      return this.spawnerVisibilityHolograms;
   }

   @Generated
   public Map<UUID, QuitPlayerMemory> getQuitPlayerMemories() {
      return this.quitPlayerMemories;
   }

   @Generated
   public Collection<Player> getSpectators() {
      return this.spectators;
   }

   @Generated
   public ArenaTeamsHandler getTeamsHandler() {
      return this.teamsHandler;
   }

   @Generated
   public ArenaPlayersHandler getPlayersHandler() {
      return this.playersHandler;
   }

   @Generated
   public ArenaGameLoop getGameLoop() {
      return this.gameLoop;
   }

   @Generated
   public ArenaRespawnHandler getRespawnHandler() {
      return this.respawnHandler;
   }

   @Generated
   public ArenaStartHandler getStartHandler() {
      return this.startHandler;
   }

   @Generated
   public ArenaEndHandler getEndHandler() {
      return this.endHandler;
   }

   @Generated
   public ArenaVotingHandler getVotingHandler() {
      return this.votingHandler;
   }

   @Generated
   public BlockingQueue<Double> getRegenDurationsHistory() {
      return this.regenDurationsHistory;
   }

   @Generated
   public boolean isResetPlayerTimeOnQuit() {
      return this.resetPlayerTimeOnQuit;
   }

   @Generated
   public boolean isResetPlayerWeatherOnQuit() {
      return this.resetPlayerWeatherOnQuit;
   }

   @Generated
   public ArenaCloneInfo getCloneInfo() {
      return this.cloneInfo;
   }

   @Generated
   public ChunkTracker getPermaLoadedChunksTracker() {
      return this.permaLoadedChunksTracker;
   }

   @Generated
   public CustomMode getCustomMode() {
      return this.customMode;
   }

   @Generated
   public void setSpectatorLocation(XYZYP var1) {
      this.spectatorLocation = var1;
   }

   @Generated
   public void setGameWorldEnvironment(Environment var1) {
      this.gameWorldEnvironment = var1;
   }

   @Generated
   public void setCustomWorldFormat(CustomWorldFormat var1) {
      this.customWorldFormat = var1;
   }

   @Generated
   public void setCustomWorldProperties(SerializeableObject var1) {
      this.customWorldProperties = var1;
   }

   @Generated
   public void setLobbyWorldEnvironment(Environment var1) {
      this.lobbyWorldEnvironment = var1;
   }

   @Generated
   public void setSavingBlocks(boolean var1) {
      this.savingBlocks = var1;
   }

   @Generated
   public void setRegenerating(boolean var1) {
      this.regenerating = var1;
   }

   @Generated
   public void setExpBar(BeautifulExpBar var1) {
      this.expBar = var1;
   }

   @Generated
   public void setRemainingTime(int var1) {
      this.remainingTime = var1;
   }

   @Generated
   public void setRoundStartTime(Instant var1) {
      this.roundStartTime = var1;
   }

   @Generated
   public void setRoundStopTime(Instant var1) {
      this.roundStopTime = var1;
   }

   @Generated
   public void setResetPlayerTimeOnQuit(boolean var1) {
      this.resetPlayerTimeOnQuit = var1;
   }

   @Generated
   public void setResetPlayerWeatherOnQuit(boolean var1) {
      this.resetPlayerWeatherOnQuit = var1;
   }

   @Generated
   public void setCloneInfo(ArenaCloneInfo var1) {
      this.cloneInfo = var1;
   }
}
