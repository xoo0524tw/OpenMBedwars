package de.marcely.bedwars.api.impl.arena;

import de.marcely.bedwars.event.ArenaUpdateListener.UpdateType;
import de.marcely.bedwars.arena.regen.SaveBlocksOperation.SaveResult;
import de.marcely.bedwars.api.BedwarsAPI;
import de.marcely.bedwars.api.arena.AddPlayerCause;
import de.marcely.bedwars.api.arena.AddPlayerIssue;
import de.marcely.bedwars.api.arena.Arena;
import de.marcely.bedwars.api.arena.ArenaPersistentStorage;
import de.marcely.bedwars.api.arena.ArenaStatus;
import de.marcely.bedwars.api.arena.ArenaTimeType;
import de.marcely.bedwars.api.arena.ArenaVotingHandler;
import de.marcely.bedwars.api.arena.ArenaWeatherType;
import de.marcely.bedwars.api.arena.BedDestructionInfo;
import de.marcely.bedwars.api.arena.CustomMode;
import de.marcely.bedwars.api.arena.KickReason;
import de.marcely.bedwars.api.arena.PlayerKillPlayerRecord;
import de.marcely.bedwars.api.arena.QuitPlayerMemory;
import de.marcely.bedwars.api.arena.RegenerationType;
import de.marcely.bedwars.api.arena.RejoinPlayerCause;
import de.marcely.bedwars.api.arena.RejoinPlayerIssue;
import de.marcely.bedwars.api.arena.Team;
import de.marcely.bedwars.api.event.arena.ArenaBedBreakEvent;
import de.marcely.bedwars.api.event.arena.ArenaIssuesCheckEvent.Issue;
import de.marcely.bedwars.api.event.player.PlayerOpenArenaChestEvent.ChestType;
import de.marcely.bedwars.api.event.remote.RemoteArenaPropertiesChangeEvent.Property;
import de.marcely.bedwars.api.game.scoreboard.ScoreboardUpdateCause;
import de.marcely.bedwars.api.game.shop.BuyGroup;
import de.marcely.bedwars.api.game.shop.ShopItem;
import de.marcely.bedwars.api.game.shop.product.ShopProduct;
import de.marcely.bedwars.api.game.spawner.DropType;
import de.marcely.bedwars.api.game.spawner.Spawner;
import de.marcely.bedwars.api.game.specialitem.SpecialItemUseSession;
import de.marcely.bedwars.api.game.spectator.SpectateReason;
import de.marcely.bedwars.api.game.upgrade.TeamEnchantment;
import de.marcely.bedwars.api.game.upgrade.UpgradeState;
import de.marcely.bedwars.api.message.Message;
import de.marcely.bedwars.api.remote.AddRemotePlayerInfo;
import de.marcely.bedwars.api.remote.RejoinRemotePlayerInfo;
import de.marcely.bedwars.api.remote.RemoteAPI;
import de.marcely.bedwars.api.remote.RemoteArena;
import de.marcely.bedwars.api.remote.RemotePlayer;
import de.marcely.bedwars.api.remote.RemotePlayerAddResult;
import de.marcely.bedwars.api.remote.RemoteServer;
import de.marcely.bedwars.api.remote.RemoteSpectatorAddResult;
import de.marcely.bedwars.api.remote.SpectateRemotePlayerInfo;
import de.marcely.bedwars.api.unsafe.RemoteAPIUnsafe;
import de.marcely.bedwars.api.world.hologram.HologramEntity;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.CommandSenderWrapper;
import de.marcely.bedwars.tools.Either;
import de.marcely.bedwars.tools.Pair;
import de.marcely.bedwars.tools.Validate;
import de.marcely.bedwars.tools.VarSound;
import de.marcely.bedwars.tools.location.IntXYZ;
import de.marcely.bedwars.tools.location.XYZ;
import de.marcely.bedwars.tools.location.XYZD;
import de.marcely.bedwars.tools.location.XYZYP;
import java.io.File;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import lombok.Generated;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.metadata.MetadataStoreBase;
import org.bukkit.metadata.MetadataValue;
import org.bukkit.plugin.Plugin;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import de.marcely.bedwars.api.impl.player.ImplRemotePlayer;
import de.marcely.bedwars.api.impl.shop.ImplBuyGroup;
import de.marcely.bedwars.api.impl.shop.ImplShopItem;
import de.marcely.bedwars.arena.spectator.Spectator;
import de.marcely.bedwars.arena.regen.Regenerator;
import de.marcely.bedwars.arena.regen.SaveBlocksOperation;
import de.marcely.bedwars.arena.stats.PlayerRecord;
import de.marcely.bedwars.compat.BukkitUtil;
import de.marcely.bedwars.compat.material.MaterialUtil;
import de.marcely.bedwars.core.Service;
import de.marcely.bedwars.shop.upgrade.ActiveTeamEnchantments;

public final class ImplArena implements Arena, RemoteArena {
   private final de.marcely.bedwars.arena.Arena nativeArena;
   private final MetadataStoreBase<ImplArena> metadataStore;
   private ArenaPersistentStorage persistentStorage;

   public ImplArena(de.marcely.bedwars.arena.Arena var1) {
      this.nativeArena = var1;
      this.metadataStore = new MetadataStoreBase<ImplArena>() {
         @Override
         protected String disambiguate(ImplArena var1, String var2) {
            return var2;
         }
      };
      this.persistentStorage = new ImplArenaPersistentStorage(this);
   }

   public String getName() {
      return this.nativeArena.getName();
   }

   public String getRealName() {
      return this.getName();
   }

   public boolean setName(String var1) {
      Validate.notNull(var1, "name");
      return this.nativeArena.rename(var1);
   }

   public String getDisplayName() {
      return this.nativeArena.getDisplayName();
   }

   public boolean isLocal() {
      return true;
   }

   public @Nullable Arena getLocal() {
      return this;
   }

   public RemoteServer getRemoteServer() {
      return BedwarsAPI.getRemoteAPI().getLocalServer();
   }

   public boolean isCustomNameEnabled() {
      return this.nativeArena.hasCustomName();
   }

   public void setCustomNameEnabled(boolean var1) {
      this.nativeArena.setHasCustomName(var1);
   }

   public String getCustomName() {
      return this.nativeArena.getCustomName();
   }

   public void setCustomName(String var1) {
      Validate.notNull(var1, "customName");
      this.nativeArena.setCustomName(var1);
   }

   public ArenaStatus getStatus() {
      return this.nativeArena.getStatus();
   }

   public void setStatus(ArenaStatus var1) {
      Validate.notNull(var1, "status");
      this.nativeArena.setStatus(var1);
   }

   public RegenerationType getRegenerationType() {
      return this.nativeArena.getRegenerationType();
   }

   public Collection<RemotePlayer> getRemotePlayers() {
      return this.nativeArena.getPlayersHandler().getAll().stream().map(var0 -> new ImplRemotePlayer(var0)).collect(Collectors.toList());
   }

   public int getPlayersCount() {
      return this.nativeArena.getPlayersCount();
   }

   public void setRegenerationType(RegenerationType var1) {
      Validate.notNull(var1, "regenerationType");
      this.nativeArena.setRegenerationType(var1);
   }

   public double getApproxRegenerationTime() {
      return this.nativeArena.getEstimatedRegenDuration();
   }

   public Set<Team> getEnabledTeams() {
      return this.nativeArena.getTeamsHandler().getEnabledTeams();
   }

   public boolean setTeamEnabled(Team var1, boolean var2) {
      Validate.notNull(var1, "team");
      return this.nativeArena.getStatus() != ArenaStatus.STOPPED ? false : this.nativeArena.getTeamsHandler().setTeamEnabled(var1, var2);
   }

   public boolean isTeamEnabled(Team var1) {
      Validate.notNull(var1, "team");
      return this.nativeArena.getTeamsHandler().isTeamEnabled(var1);
   }

   @Nullable
   public XYZD getBedLocation(Team var1) {
      Validate.notNull(var1, "team");
      return this.nativeArena.getTeamsHandler().getBedLocation(var1);
   }

   @Nullable
   public Team getTeamByBedBlock(Block var1) {
      Validate.notNull(var1, "block");
      return this.nativeArena.getTeamsHandler().getTeamByBedBlock(var1);
   }

   @Nullable
   public Team getTeamByBedBlock(IntXYZ var1) {
      Validate.notNull(var1, "loc");
      return this.nativeArena.getTeamsHandler().getTeamByBedCoords(var1);
   }

   public Block[] getBedParts(Team var1) {
      Validate.notNull(var1, "team");
      return this.nativeArena.getTeamsHandler().getBedBlocks(var1);
   }

   public void getBedPartsAsync(Team var1, Consumer<Block[]> var2) {
      Validate.notNull(var1, "team");
      Validate.notNull(var2, "callback");
      this.nativeArena.getTeamsHandler().getBedBlocksAsync(var1, var2);
   }

   public boolean setBedLocation(Team var1, @Nullable XYZD var2) {
      Validate.notNull(var1, "team");
      return this.nativeArena.getTeamsHandler().setBedLocation(var2 != null ? new XYZD(var2) : null, var1);
   }

   public boolean isBedDestroyed(Team var1) {
      Validate.notNull(var1, "team");
      return this.nativeArena.getTeamsHandler().isBedDestroyed(var1);
   }

   @Nullable
   public Instant getBedDestructionTime(Team var1) {
      Validate.notNull(var1, "team");
      return this.nativeArena.getTeamsHandler().getBedDestructionTime(var1);
   }

   @Nullable
   public HologramEntity getBedHologram(Team var1) {
      Validate.notNull(var1, "team");
      return this.nativeArena.getTeamsHandler().getBedHologram(var1);
   }

   @Nullable
   public XYZYP getTeamSpawn(Team var1) {
      Validate.notNull(var1, "team");
      return this.nativeArena.getTeamsHandler().getSpawnLocation(var1);
   }

   public boolean setTeamSpawn(Team var1, @Nullable XYZYP var2) {
      Validate.notNull(var1, "team");
      return this.nativeArena.getTeamsHandler().setSpawnLocation(var2 != null ? new XYZYP(var2) : null, var1);
   }

   @Nullable
   public UpgradeState getUpgradeState(Team var1) {
      Validate.notNull(var1, "team");
      return this.getStatus() != ArenaStatus.RUNNING && this.getStatus() != ArenaStatus.END_LOBBY ? null : this.nativeArena.getTeamsHandler().getOrCreateUpgradeState(var1);
   }

   public List<PotionEffect> getTeamPermanentEffects(Team var1) {
      Validate.notNull(var1, "team");
      return this.nativeArena.getTeamsHandler().getGlobalPotionEffects(var1);
   }

   public List<PotionEffect> getTeamBaseOnlyEffects(Team var1) {
      Validate.notNull(var1, "team");
      return this.nativeArena.getTeamsHandler().getBasePotionEffects(var1);
   }

   public void addTeamEffect(Team var1, boolean var2, PotionEffectType var3, int var4) {
      Validate.notNull(var1, "team");
      this.nativeArena.getTeamsHandler().addPotionEffect(var1, var2, var3, var4);
   }

   public boolean removeTeamEffect(Team var1, PotionEffectType var2) {
      Validate.notNull(var1, "team");
      Validate.notNull(var2, "potionEffectType");
      return this.nativeArena.getTeamsHandler().removePotionEffect(var1, var2);
   }

   public List<TeamEnchantment> getTeamEnchantments(Team var1) {
      Validate.notNull(var1, "team");
      ActiveTeamEnchantments var2 = this.nativeArena.getTeamsHandler().getActiveEnchantments(var1);
      return var2 != null ? Collections.unmodifiableList(var2.getEnchantments()) : Collections.emptyList();
   }

   public void addTeamEnchantment(Team var1, TeamEnchantment var2) {
      Validate.notNull(var1, "team");
      Validate.notNull(var2, "teamEnchantment");
      this.nativeArena.getTeamsHandler().addEnchantment(var1, var2);
   }

   public boolean removeTeamEnchantment(Team var1, TeamEnchantment var2) {
      Validate.notNull(var1, "team");
      Validate.notNull(var2, "teamEnchantment");
      return this.nativeArena.getTeamsHandler().removeEnchantment(var1, var2);
   }

   public void placeBed(Team var1) {
      Validate.notNull(var1, "team");
      if (this.nativeArena.getTeamsHandler().getEnabledTeams().contains(var1)) {
         this.nativeArena.getTeamsHandler().placeBedBlocks(var1);
         this.nativeArena.getTeamsHandler().setBedDestroyed(var1, false);
      }
   }

   public void destroyBed(Team var1) {
      Validate.notNull(var1, "team");
      if (this.nativeArena.getTeamsHandler().getEnabledTeams().contains(var1)) {
         this.nativeArena.getTeamsHandler().destroyBedBlocks(var1);
         this.nativeArena.getTeamsHandler().setBedDestroyed(var1, true);
      }
   }

   public void placeBedBlocks(Team var1) {
      Validate.notNull(var1, "team");
      this.nativeArena.getTeamsHandler().placeBedBlocks(var1);
   }

   public void destroyBedBlocks(Team var1) {
      Validate.notNull(var1, "team");
      this.nativeArena.getTeamsHandler().destroyBedBlocks(var1);
   }

   public String[] getAuthors() {
      return this.nativeArena.getAuthors().stream().toArray(String[]::new);
   }

   public String getDisplayedAuthors(CommandSender var1) {
      return this.nativeArena.getDisplayedAuthors(var1);
   }

   public String getDisplayedAuthors() {
      return this.getDisplayedAuthors(null);
   }

   public void addAuthor(String var1) {
      Validate.notNull(var1, "author");
      this.nativeArena.addAuthors(Collections.singleton(var1));
   }

   public void addAuthors(Collection<String> var1) {
      Validate.notNull(var1, "authors");
      this.nativeArena.addAuthors(var1);
   }

   public boolean removeAuthor(String var1) {
      Validate.notNull(var1, "author");
      return this.nativeArena.removeAuthor(var1);
   }

   public int removeAllAuthors() {
      int var1 = this.nativeArena.getAuthors().size();
      this.nativeArena.clearAuthors();
      return var1;
   }

   public int getMaxPlayers() {
      return this.nativeArena.getMaxPlayers();
   }

   public int getMinPlayers() {
      return this.nativeArena.getMinPlayers();
   }

   public void setMinPlayers(int var1) {
      this.nativeArena.setMinPlayers(var1);
   }

   public int getPlayersPerTeam() {
      return this.nativeArena.getPlayersPerTeam();
   }

   public void setPlayersPerTeam(int var1) {
      this.nativeArena.setPlayersPerTeam(var1);
   }

   public World getGameWorld() {
      return Bukkit.getWorld(this.nativeArena.getGameWorldName()) == null ? null : this.nativeArena.getGameWorld();
   }

   public String getGameWorldName() {
      return this.nativeArena.getGameWorldName();
   }

   public void setGameWorldName(@Nullable String var1) {
      this.nativeArena.setGameWorldName(var1);
   }

   @Nullable
   public XYZ getMinRegionCorner() {
      XYZ var1 = new XYZ();
      return this.nativeArena.getMinCorner().equals(var1) && this.nativeArena.getMaxCorner().equals(var1) ? null : this.nativeArena.getMinCorner();
   }

   @Nullable
   public XYZ getMaxRegionCorner() {
      XYZ var1 = new XYZ();
      return this.nativeArena.getMinCorner().equals(var1) && this.nativeArena.getMaxCorner().equals(var1) ? null : this.nativeArena.getMaxCorner();
   }

   public void setRegionCorners(XYZ var1, XYZ var2) {
      Validate.notNull(var1, "pos1");
      Validate.notNull(var2, "pos2");
      if (var1.isZero() && var2.isZero()) {
         throw new IllegalArgumentException("At least one coordinate of all points may not be 0 due to technical limitations");
      }

      this.nativeArena.setRegionCorners(var1, var2);
   }

   public void unsetRegionCorners() {
      XYZ var1 = new XYZ();
      this.nativeArena.setRegionCorners(var1, var1);
   }

   public void setGameWorld(@Nullable World var1) {
      this.nativeArena.setWorld(var1);
   }

   public Location getLobbyLocation() {
      return this.nativeArena.getLobbyLocation().getIfLoaded();
   }

   public void setLobbyLocation(@Nullable Location var1) {
      this.nativeArena.setLobbyLocation(var1);
   }

   public ItemStack getIcon() {
      return this.nativeArena.getIcon();
   }

   public int getSpectatorsCount() {
      return this.nativeArena.getSpectators().size();
   }

   public void addPlayer(AddRemotePlayerInfo var1, @Nullable Consumer<RemotePlayerAddResult> var2) {
      ((RemoteAPIUnsafe)RemoteAPI.get()).addPlayerToArena(var1, this, var2);
   }

   public void addSpectator(SpectateRemotePlayerInfo var1, @Nullable Consumer<RemoteSpectatorAddResult> var2) {
      ((RemoteAPIUnsafe)RemoteAPI.get()).addSpectatorToArena(var1, this, var2);
   }

   public void addSpectator(RemotePlayer var1, SpectateReason var2, boolean var3, @Nullable Consumer<RemoteSpectatorAddResult> var4) {
      Validate.notNull(var1, "player");
      Validate.notNull(var2, "reason");
      SpectateRemotePlayerInfo var5 = new SpectateRemotePlayerInfo().setPlayer(var1).setReason(var2).setIgnoreArenaStatus(var3);
      this.addSpectator(var5, var4);
   }

   public void teleportHere(RemotePlayer var1, boolean var2, @Nullable Consumer<Boolean> var3) {
      ((RemoteAPIUnsafe)RemoteAPI.get()).teleportPlayerToArena(var1, this, var2, var3);
   }

   public void rejoinPlayer(RejoinRemotePlayerInfo var1, @Nullable Consumer<Optional<RejoinPlayerIssue>> var2) {
      ((RemoteAPIUnsafe)RemoteAPI.get()).rejoinPlayer(var1, this, var2);
   }

   public void rejoinPlayer(RemotePlayer var1, @Nullable Consumer<Optional<RejoinPlayerIssue>> var2) {
      Validate.notNull(var1, "player");
      this.rejoinPlayer(new RejoinRemotePlayerInfo().setPlayer(var1), var2);
   }

   public void rejoinPlayer(RemotePlayer var1) {
      this.rejoinPlayer(var1, null);
   }

   public void syncProperties(Property... var1) {
   }

   public void setIcon(ItemStack var1) {
      Validate.notNull(var1, "icon");
      this.nativeArena.setIcon(var1);
   }

   public ArenaWeatherType getWeatherType() {
      return this.nativeArena.getWeatherType();
   }

   public void setWeatherType(ArenaWeatherType var1) {
      this.nativeArena.setWeatherType(var1);
   }

   public ArenaTimeType getTimeType() {
      return this.nativeArena.getTimeType();
   }

   public void setTimeType(ArenaTimeType var1) {
      this.nativeArena.setTimeType(var1);
   }

   public Collection<Spawner> getSpawners() {
      return Collections.unmodifiableCollection(this.nativeArena.getSpawners());
   }

   public Spawner addSpawner(XYZ var1, DropType var2) {
      Validate.notNull(var1, "location");
      Validate.notNull(var2, "dropType");
      de.marcely.bedwars.arena.spawner.Spawner var3 = de.marcely.bedwars.arena.spawner.Spawner.create((de.marcely.bedwars.arena.spawner.DropType)var2, this.nativeArena, var1);
      this.nativeArena.addSpawner(var3);
      return var3;
   }

   public Spawner[] getSpawnersAtLocation(IntXYZ var1) {
      Validate.notNull(var1, "location");
      return this.getSpawnersAtLocation(new XYZ(var1));
   }

   public Spawner[] getSpawnersAtLocation(XYZ var1) {
      Validate.notNull(var1, "location");
      return this.nativeArena.getSpawnersAt(var1);
   }

   public Spawner[] getSpawnersAtLocation(Location var1) {
      Validate.notNull(var1, "location");
      return this.nativeArena.getSpawnersAt(var1);
   }

   public AddPlayerIssue addPlayer(Player var1, Team var2, AddPlayerCause var3) {
      Validate.notNull(var1, "player");
      Validate.notNull(var3, "cause");
      return this.nativeArena.getPlayersHandler().addPlayer(var1, var2, var3);
   }

   @Nullable
   public RejoinPlayerIssue rejoinPlayer(Player var1) {
      Validate.notNull(var1, "player");
      return this.nativeArena.getPlayersHandler().rejoinPlayer(var1, RejoinPlayerCause.PLUGIN, null);
   }

   @Nullable
   public RejoinPlayerIssue rejoinPlayer(Player var1, @Nullable QuitPlayerMemory var2) {
      Validate.notNull(var1, "player");
      return this.nativeArena.getPlayersHandler().rejoinPlayer(var1, RejoinPlayerCause.PLUGIN, var2);
   }

   public boolean kickPlayer(Player var1, KickReason var2) {
      Validate.notNull(var1, "player");
      Validate.notNull(var2, "reason");
      return this.nativeArena.getPlayersHandler().kickPlayer(var1, var2);
   }

   public Collection<Player> getPlayers() {
      return Collections.unmodifiableCollection(this.nativeArena.getPlayersHandler().getAll());
   }

   public boolean isPlaying(Player var1) {
      Validate.notNull(var1, "player");
      return this.nativeArena.getPlayersHandler().contains(var1);
   }

   public boolean isSpectating(Player var1) {
      Validate.notNull(var1, "player");
      Spectator var2 = Service.spectatorsContainer.getSpectator(var1);
      return var2 != null && var2.getArena() == this;
   }

   public Collection<QuitPlayerMemory> getQuitPlayerMemories() {
      return Collections.unmodifiableCollection(this.nativeArena.getQuitPlayerMemories().values());
   }

   @Nullable
   public QuitPlayerMemory getQuitPlayerMemory(UUID var1) {
      Validate.notNull(var1, "playerUUID");
      return (QuitPlayerMemory)this.nativeArena.getQuitPlayerMemories().get(var1);
   }

   public void setQuitPlayerMemory(QuitPlayerMemory var1) {
      Validate.notNull(var1, "memory");
      this.nativeArena.getQuitPlayerMemories().put(var1.getUniqueId(), var1);
   }

   public de.marcely.bedwars.api.game.spectator.Spectator addSpectator(Player var1, SpectateReason var2) {
      Validate.notNull(var1, "player");
      Validate.notNull(var2, "reason");
      return Service.spectatorsContainer.addSpectator(var1, this.nativeArena, var2);
   }

   public de.marcely.bedwars.api.game.spectator.Spectator getSpectateData(Player var1) {
      Validate.notNull(var1, "player");
      Spectator var2 = Service.spectatorsContainer.getSpectator(var1);
      return var2 != null && var2.getArena() == this ? var2 : null;
   }

   public Collection<Player> getSpectators() {
      return Collections.unmodifiableCollection(this.nativeArena.getSpectators());
   }

   public Collection<de.marcely.bedwars.api.game.spectator.Spectator> getEverySpectatorData() {
      return this.nativeArena.getSpectators().stream().map(var0 -> Service.spectatorsContainer.getSpectator(var0)).collect(Collectors.toList());
   }

   public void broadcast(String var1) {
      Validate.notNull(var1, "message");
      this.nativeArena.broadcast(var1);
   }

   public void broadcast(Message var1) {
      Validate.notNull(var1, "message");
      this.nativeArena.broadcastMessage((de.marcely.bedwars.message.Message)var1);
   }

   public void broadcast(VarSound var1) {
      Validate.notNull(var1, "sound");
      this.nativeArena.broadcast(var1);
   }

   public boolean isInside(Location var1) {
      return this.nativeArena.isInside(var1);
   }

   public boolean isInside(XYZ var1) {
      return this.nativeArena.isInside(var1);
   }

   public boolean isInside(IntXYZ var1) {
      return false;
   }

   @Nullable
   public Instant getRoundStartTime() {
      return this.nativeArena.getRoundStartTime();
   }

   @Nullable
   public Instant getRoundStopTime() {
      return this.nativeArena.getRoundStopTime();
   }

   @Nullable
   public Duration getRunningTime() {
      Instant var1 = this.getRoundStartTime();
      if (var1 == null) {
         return null;
      } else {
         return this.getStatus() == ArenaStatus.RUNNING ? Duration.between(var1, Instant.now()) : Duration.between(var1, this.getRoundStopTime());
      }
   }

   public boolean remove() {
      return this.nativeArena.delete((de.marcely.bedwars.tools.CommandSenderWrapper)null, true);
   }

   public <T> T getNative() {
      return (T)this.nativeArena;
   }

   public void broadcastCustomPropertyChange() {
      this.nativeArena.firePropertyChangeEvent(de.marcely.bedwars.api.event.arena.ArenaPropertyChangeEvent.Property.API_CUSTOM);
      this.nativeArena.fireUpdateEvent(UpdateType.API_CUSTOM);
   }

   @Nullable
   public ArenaVotingHandler getVoting() {
      return this.getRegenerationType() != RegenerationType.VOTING ? null : this.nativeArena.getVotingHandler();
   }

   public @Nullable Arena getParticipatingVotingPool() {
      return this.nativeArena.getVotingHandler().getParticipatingVotingArena();
   }

   public boolean isPrizeForMatchEnabled() {
      return this.nativeArena.isStatsEnabled();
   }

   public void addPrizeForMatchDisabledTicket(String var1) {
      Validate.notNull(var1, "ticketId");
      this.nativeArena.addStatsBlocker(var1);
   }

   public boolean removePrizeForMatchDisabledTicket(String var1) {
      Validate.notNull(var1, "ticketId");
      return this.nativeArena.removeStatsBlocker(var1);
   }

   public Set<String> getPrizeForMatchDisabledTickets() {
      return this.nativeArena.getStatsBlockers() != null ? Collections.unmodifiableSet(this.nativeArena.getStatsBlockers()) : Collections.emptySet();
   }

   @Nullable
   public ChestType getChestType(Block var1) {
      Validate.notNull(var1, "block");
      return this.nativeArena.getChestType(var1);
   }

   @Nullable
   public Inventory getChestInventory(Block var1, Player var2) {
      Validate.notNull(var1, "block");
      Validate.notNull(var2, "player");
      Supplier var3 = this.nativeArena.resolveChestInventory(var1, null, var2);
      return var3 != null ? (Inventory)var3.get() : null;
   }

   @Nullable
   public File getDataFolder() {
      return this.isCloned() ? null : this.nativeArena.getFolder();
   }

   @Nullable
   public File getDataRegenFile() {
      return !this.isCloned() && this.getRegenerationType().isNormal() ? Regenerator.getSaveFile(this.nativeArena) : null;
   }

   public Collection<SpecialItemUseSession> getSpecialItemSessions() {
      return Collections.unmodifiableCollection(this.nativeArena.getActiveSpecialItemSessions());
   }

   public List<PlayerKillPlayerRecord> getPlayerKillHistory(Player var1) {
      Validate.notNull(var1, "player");
      PlayerRecord var2 = this.nativeArena.getPlayersHandler().getRecord(var1);
      return var2 != null ? Collections.unmodifiableList(var2.getKillHistory()) : Collections.emptyList();
   }

   public boolean hasCustomMode() {
      return this.nativeArena.getCustomMode() != null;
   }

   @Nullable
   public String getCustomModeName() {
      CustomMode var1 = this.nativeArena.getCustomMode();
      return var1 != null ? var1.getName() : null;
   }

   @Nullable
   public CustomMode getCustomMode() {
      return this.nativeArena.getCustomMode();
   }

   public RemoteArena asRemote() {
      return this;
   }

   public List<MetadataValue> getMetadata(String var1) {
      return this.metadataStore.getMetadata(this, var1);
   }

   public boolean hasMetadata(String var1) {
      return this.metadataStore.hasMetadata(this, var1);
   }

   public void removeMetadata(String var1, Plugin var2) {
      this.metadataStore.removeMetadata(this, var1, var2);
   }

   public void setMetadata(String var1, MetadataValue var2) {
      this.metadataStore.setMetadata(this, var1, var2);
   }

   public void updateScoreboard() {
      if (Service.scoreboardHandler == Service.defaultScoreboardHandler) {
         this.nativeArena.updateScoreboard(ScoreboardUpdateCause.PAPI_PLACEHOLDERS, null);
      } else {
         this.nativeArena.updateScoreboard(ScoreboardUpdateCause.COMPLETE_REFRESH, null);
      }
   }

   public double getLobbyTimeRemaining() {
      return this.nativeArena.getStatus().isLobby() && this.nativeArena.getExpBar() != null ? this.nativeArena.getExpBar().getValue() : -1.0;
   }

   public boolean setLobbyTimeRemaining(double var1, boolean var3) {
      if (this.nativeArena.getStatus().isLobby() && this.nativeArena.getExpBar() != null) {
         this.nativeArena.getGameLoop().getLobbyLoop().setCountdownSeconds(var1, var3);
         return true;
      } else {
         return false;
      }
   }

   public int getIngameTimeRemaining() {
      return !this.isIngameTimerTicking() ? -1 : Math.max(0, this.nativeArena.getRemainingTime());
   }

   public void setIngameTimeRemaining(int var1) {
      if (this.nativeArena.getStatus() == ArenaStatus.RUNNING) {
         if (var1 == Integer.MAX_VALUE) {
            var1--;
         }

         this.nativeArena.setRemainingTime(var1);
      }
   }

   public void setIngameTimeDisabled() {
      if (this.nativeArena.getStatus() == ArenaStatus.RUNNING) {
         this.nativeArena.setRemainingTime(Integer.MAX_VALUE);
      }
   }

   public boolean isIngameTimerTicking() {
      return this.nativeArena.getStatus() == ArenaStatus.RUNNING && this.nativeArena.hasTimer();
   }

   @Nullable
   public Team getPlayerTeam(Player var1) {
      Validate.notNull(var1, "player");
      PlayerRecord var2 = this.nativeArena.getPlayersHandler().getRecord(var1);
      return var2 != null ? var2.getTeam() : null;
   }

   public void setPlayerTeam(Player var1, @Nullable Team var2) {
      Validate.notNull(var1, "player");
      PlayerRecord var3 = this.nativeArena.getPlayersHandler().getRecord(var1);
      if (var3 != null) {
         var3.setTeam(var2);
      }
   }

   public boolean moveToTeamDuringLobby(Player var1, Team var2) {
      Validate.notNull(var1, "player");
      Validate.notNull(var2, "team");
      return this.nativeArena.getPlayersHandler().selectTeam(var1, var2);
   }

   public boolean leaveTeamDuringLobby(Player var1) {
      Validate.notNull(var1, "player");
      return this.nativeArena.getPlayersHandler().leaveTeam(var1);
   }

   public void teleportHere(Player var1, boolean var2) {
      Validate.notNull(var1, "player");
      this.nativeArena.teleportHere(var1, var2);
   }

   public void teleport(Player var1, Location var2) {
      Validate.notNull(var1, "player");
      Validate.notNull(var2, "target");
      this.nativeArena.teleport(var1, var2);
   }

   public List<Player> getPlayersInTeam(@Nullable Team var1) {
      return Collections.unmodifiableList(this.nativeArena.getPlayersHandler().getPlayersInTeam(var1));
   }

   public int getNonEliminatedCountInTeam(Team var1) {
      Validate.notNull(var1, "team");
      return this.nativeArena.getPlayersHandler().getActivePlayersInTeamCount(var1);
   }

   @Nullable
   public Instant getLastRejoinTime(Player var1) {
      Validate.notNull(var1, "player");
      PlayerRecord var2 = this.nativeArena.getPlayersHandler().getRecord(var1);
      return var2 != null ? var2.getLastRejoinTime() : null;
   }

   public boolean isEliminated(Player var1) {
      Validate.notNull(var1, "player");
      PlayerRecord var2 = this.nativeArena.getPlayersHandler().getRecord(var1);
      return var2 == null || var2.isInvalidated();
   }

   public ArenaBedBreakEvent destroyBedNaturally(BedDestructionInfo var1) {
      Validate.notNull(var1, "info");
      XYZD var2 = this.nativeArena.getTeamsHandler().getBedLocation(var1.getTargetTeam());
      if (var2 == null) {
         return null;
      }

      World var3 = this.nativeArena.getGameWorld();
      return var3 == null ? null : this.nativeArena.breakBed(var1, var2.toLocation(var3), true);
   }

   public void setBlockPlayerPlaced(Block var1, boolean var2) {
      Validate.notNull(var1, "block");
      if (var2) {
         this.nativeArena.markPlayerPlacedBlock(new IntXYZ(var1));
      } else {
         this.nativeArena.unmarkPlayerPlacedBlock(new IntXYZ(var1));
      }
   }

   public boolean isBlockPlayerPlaced(Block var1) {
      Validate.notNull(var1, "block");
      return this.nativeArena.isPlayerPlacedBlock(new IntXYZ(var1));
   }

   public boolean canPlaceBlockAt(Location var1, @Nullable Material var2) {
      Validate.notNull(var1, "loc");
      if (var2 != null) {
         Material var3 = MaterialUtil.toItemMaterial(var2);
         if (!BukkitUtil.canBreakBlock(var2, var3)) {
            return false;
         }
      }

      de.marcely.bedwars.arena.Arena var4 = Service.arenasContainer.getArenaAt(var1);
      return var4 != null && var4 == this.nativeArena ? !var4.isInNonBuildableRadius(var1, true) : false;
   }

   public Collection<ItemStack> getItemsGivenOnSpawn(Player var1, Team var2, boolean var3, boolean var4) {
      Validate.notNull(var1, "player");
      Validate.notNull(var2, "team");
      List<Either<Pair<ItemStack, Boolean>, ShopProduct>> var5 = this.nativeArena.getRespawnHandler().collectStartOrRespawnItems(var1, var2, var3, var4);
      ArrayList var6 = new ArrayList(var5.size());

      for (Either<Pair<ItemStack, Boolean>, ShopProduct> var8 : var5) {
         if (var8.hasLeft()) {
            var6.add((ItemStack)((Pair)var8.left()).getKey());
         } else {
            var6.addAll(Arrays.asList(((ShopProduct)var8.right()).getGivingItems(var1, var2, this, 1)));
         }
      }

      return var6;
   }

   public ItemStack formatItemStack(ItemStack var1, @Nullable Player var2, Team var3) {
      Validate.notNull(var1, "itemStack");
      Validate.notNull(var3, "team");
      return this.nativeArena.getRespawnHandler().formatItemStack(var1, var2, var3);
   }

   public boolean canPlayerBypassTrap(Player var1) {
      Validate.notNull(var1, "player");
      return this.nativeArena.canPlayerBypassTrap(var1);
   }

   public boolean isPlayerTrapBypassKeepOnDeath(Player var1) {
      Validate.notNull(var1, "player");
      return this.nativeArena.isPlayerTrapBypassKeepOnDeath(var1);
   }

   public void removePlayerTrapBypass(Player var1) {
      Validate.notNull(var1, "player");
      this.nativeArena.removePlayerTrapBypass(var1);
   }

   public void addPlayerTrapBypass(Player var1, boolean var2) {
      Validate.notNull(var1, "player");
      this.nativeArena.addPlayerTrapBypass(var1, var2);
   }

   public boolean isRegenerationBlocksSavingProcessRunning() {
      return this.nativeArena.isSavingBlocks();
   }

   public void runRegenerationBlocksSavingProcess(@Nullable Consumer<Boolean> var1) {
      SaveBlocksOperation.builder().arena(this.nativeArena).callback(var1x -> {
         if (var1 != null) {
            var1.accept(var1x.getResult() == SaveResult.SUCCESS);
         }
      }).build().run();
   }

   public Set<Issue> getDefaultIssues(@Nullable CommandSender var1) {
      return this.nativeArena.collectIssues(var1 != null ? CommandSenderWrapper.wrap(var1) : null);
   }

   public Set<Issue> getIssues(@Nullable CommandSender var1) {
      return this.nativeArena.checkIssues(var1, false);
   }

   public Set<Issue> getIssues() {
      return this.getIssues(null);
   }

   public int getBuyGroupLevel(Player var1, BuyGroup var2) {
      Validate.notNull(var1, "player");
      Validate.notNull(var2, "group");
      PlayerRecord var3 = this.nativeArena.getPlayersHandler().getRecord(var1);
      return var3 == null ? var2.getLowestLevel() : var3.getBuyGroupLevelOrDefault((ImplBuyGroup)var2, var2.getLowestLevel());
   }

   public void setBuyGroupLevel(Player var1, BuyGroup var2, int var3) {
      Validate.notNull(var1, "player");
      Validate.notNull(var2, "group");
      if (this.nativeArena.getStatus() == ArenaStatus.RUNNING) {
         PlayerRecord var4 = this.nativeArena.getPlayersHandler().getRecord(var1);
         if (var4 != null) {
            Integer var5 = var4.setBuyGroupLevel((ImplBuyGroup)var2, var3);
            if (var5 != null && var3 != var5) {
               Set var6 = var4.getOneTimePurchaseBoughtItems();

               for (int var8 : var2.getLevels()) {
                  var6.removeAll(var2.getItems(var8));
               }

               for (ShopItem var10 : var2.getItems(var3)) {
                  var6.add((ImplShopItem)var10);
               }
            }
         }
      }
   }

   @Nullable
   public XYZYP getSpectatorSpawn() {
      return this.nativeArena.getSpectatorLocation() != null ? new XYZYP(this.nativeArena.getSpectatorLocation()) : null;
   }

   public void setSpectatorSpawn(@Nullable XYZYP var1) {
      this.nativeArena.setSpectatorLocation(var1 != null ? new XYZYP(var1) : null);
   }

   @Nullable
   public Inventory getTeamPrivateInventory(Team var1) {
      Validate.notNull(var1, "team");
      return this.nativeArena.getStatus() == ArenaStatus.RUNNING && this.nativeArena.getTeamsHandler().getEnabledTeams().contains(var1) ? this.nativeArena.getTeamsHandler().getOrCreateTeamChest(var1) : null;
   }

   @Nullable
   public Inventory getPlayerPrivateInventory(Player var1) {
      Validate.notNull(var1, "player");
      return this.nativeArena.getStatus() == ArenaStatus.RUNNING && this.nativeArena.getPlayersHandler().contains(var1) ? this.nativeArena.getPlayersHandler().getRecord(var1).getPrivateInventory() : null;
   }

   public boolean endMatch(@Nullable Team var1) {
      return this.nativeArena.getEndHandler().endRound(var1);
   }

   public boolean exists() {
      return this.nativeArena.exists();
   }

   public void applyPlayerClimate(Player var1) {
      Validate.notNull(var1, "player");
      this.nativeArena.applyTimeAndWeather(var1, true);
   }

   public boolean isCloned() {
      return this.nativeArena.getCloneInfo().isClone();
   }

   @Nullable
   @Override
   public ImplArena getCloneParent() {
      return this.getCloneParentImpl();
   }

   @Nullable
   public ImplArena getCloneParentImpl() {
      return this.isCloned() ? this.nativeArena.getCloneInfo().getParentArena().getApiArena() : null;
   }

   @Override
   public ImplArena[] getClones() {
      return this.getClonesImpl();
   }

   public ImplArena[] getClonesImpl() {
      return this.nativeArena.getCloneInfo().getClones().stream().map(de.marcely.bedwars.arena.Arena::getApiArena).toArray(ImplArena[]::new);
   }

   public void saveNow() {
      this.nativeArena.save(false);
   }

   public void saveAsync() {
      this.nativeArena.save(true);
   }

   public void setResetPlayerTimeOnQuit(boolean var1) {
      this.nativeArena.setResetPlayerTimeOnQuit(var1);
   }

   public void setResetPlayerWeatherOnQuit(boolean var1) {
      this.nativeArena.setResetPlayerWeatherOnQuit(var1);
   }

   public boolean isResetPlayerTimeOnQuit() {
      return this.nativeArena.isResetPlayerTimeOnQuit();
   }

   public boolean isResetPlayerWeatherOnQuit() {
      return this.nativeArena.isResetPlayerWeatherOnQuit();
   }

   @Nullable
   public Team getTeamByBaseLocation(Location var1) {
      Validate.notNull(var1, "loc");
      return this.nativeArena.getGameWorld() != null && this.nativeArena.getGameWorld().equals(var1.getWorld()) ? this.nativeArena.getTeamAtBase(new XYZ(var1)) : null;
   }

   @Nullable
   public Team getTeamByBaseLocation(XYZ var1) {
      Validate.notNull(var1, "xyz");
      return this.nativeArena.getGameWorld() == null ? null : this.nativeArena.getTeamAtBase(var1);
   }

   public List<Team> getAliveTeams() {
      return this.nativeArena.getAliveTeams(true, new Player[0]);
   }

   public List<Team> getAliveTeams(Player... var1) {
      Validate.notNullDeep(var1, "ignorePlayers");
      return this.nativeArena.getAliveTeams(true, var1);
   }

   public List<Team> getTeamsWithPlayers() {
      return this.nativeArena.getAliveTeams(false, new Player[0]);
   }

   public List<Team> getTeamsWithPlayers(Player... var1) {
      Validate.notNullDeep(var1, "ignorePlayers");
      return this.nativeArena.getAliveTeams(false, var1);
   }

   @Generated
   public ArenaPersistentStorage getPersistentStorage() {
      return this.persistentStorage;
   }

   @Generated
   public void setPersistentStorage(ArenaPersistentStorage var1) {
      this.persistentStorage = var1;
   }
}
