package de.marcely.bedwars.api.arena;

import de.marcely.bedwars.api.event.arena.ArenaBedBreakEvent;
import de.marcely.bedwars.api.event.arena.ArenaIssuesCheckEvent.Issue;
import de.marcely.bedwars.api.event.player.PlayerOpenArenaChestEvent.ChestType;
import de.marcely.bedwars.api.game.shop.BuyGroup;
import de.marcely.bedwars.api.game.spawner.DropType;
import de.marcely.bedwars.api.game.spawner.Spawner;
import de.marcely.bedwars.api.game.specialitem.SpecialItemUseSession;
import de.marcely.bedwars.api.game.spectator.KickSpectatorReason;
import de.marcely.bedwars.api.game.spectator.SpectateReason;
import de.marcely.bedwars.api.game.spectator.Spectator;
import de.marcely.bedwars.api.game.upgrade.TeamEnchantment;
import de.marcely.bedwars.api.game.upgrade.UpgradeState;
import de.marcely.bedwars.api.message.Message;
import de.marcely.bedwars.api.remote.RemoteArena;
import de.marcely.bedwars.api.world.hologram.HologramEntity;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.VarSound;
import de.marcely.bedwars.tools.PersistentStorage.Holder;
import de.marcely.bedwars.tools.location.IntXYZ;
import de.marcely.bedwars.tools.location.XYZ;
import de.marcely.bedwars.tools.location.XYZD;
import de.marcely.bedwars.tools.location.XYZYP;
import java.io.File;
import java.time.Duration;
import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.function.Consumer;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.metadata.Metadatable;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

public interface Arena extends Holder, Metadatable {
   String getName();

   boolean setName(String var1);

   String getDisplayName();

   boolean isCustomNameEnabled();

   void setCustomNameEnabled(boolean var1);

   String getCustomName();

   void setCustomName(String var1);

   ArenaStatus getStatus();

   void setStatus(ArenaStatus var1);

   RegenerationType getRegenerationType();

   void setRegenerationType(RegenerationType var1);

   double getApproxRegenerationTime();

   Set<Team> getEnabledTeams();

   boolean setTeamEnabled(Team var1, boolean var2);

   boolean isTeamEnabled(Team var1);

   @Nullable
   XYZD getBedLocation(Team var1);

   @Nullable
   Team getTeamByBedBlock(Block var1);

   @Nullable
   Team getTeamByBedBlock(IntXYZ var1);

   Block[] getBedParts(Team var1);

   void getBedPartsAsync(Team var1, Consumer<Block[]> var2);

   boolean setBedLocation(Team var1, @Nullable XYZD var2);

   boolean isBedDestroyed(Team var1);

   @Nullable
   Instant getBedDestructionTime(Team var1);

   @Nullable
   HologramEntity getBedHologram(Team var1);

   @Nullable
   XYZYP getTeamSpawn(Team var1);

   boolean setTeamSpawn(Team var1, @Nullable XYZYP var2);

   @Nullable
   UpgradeState getUpgradeState(Team var1);

   List<PotionEffect> getTeamBaseOnlyEffects(Team var1);

   List<PotionEffect> getTeamPermanentEffects(Team var1);

   void addTeamEffect(Team var1, boolean var2, PotionEffectType var3, int var4);

   boolean removeTeamEffect(Team var1, PotionEffectType var2);

   List<TeamEnchantment> getTeamEnchantments(Team var1);

   void addTeamEnchantment(Team var1, TeamEnchantment var2);

   boolean removeTeamEnchantment(Team var1, TeamEnchantment var2);

   void placeBed(Team var1);

   void destroyBed(Team var1);

   void placeBedBlocks(Team var1);

   void destroyBedBlocks(Team var1);

   @Nullable
   default ArenaBedBreakEvent destroyBedNaturally(Team var1, @Nullable Player var2) {
      BedDestructionInfo var3 = BedDestructionInfo.construct(var1);
      var3.setDestroyer(var2);
      return this.destroyBedNaturally(var3);
   }

   @Nullable
   ArenaBedBreakEvent destroyBedNaturally(BedDestructionInfo var1);

   String[] getAuthors();

   String getDisplayedAuthors(@Nullable CommandSender var1);

   String getDisplayedAuthors();

   void addAuthor(String var1);

   void addAuthors(Collection<String> var1);

   boolean removeAuthor(String var1);

   int removeAllAuthors();

   int getMaxPlayers();

   int getMinPlayers();

   void setMinPlayers(int var1);

   int getPlayersPerTeam();

   void setPlayersPerTeam(int var1);

   @Nullable
   World getGameWorld();

   String getGameWorldName();

   void setGameWorldName(@Nullable String var1);

   @Nullable
   XYZ getMinRegionCorner();

   @Nullable
   XYZ getMaxRegionCorner();

   void setRegionCorners(XYZ var1, XYZ var2);

   void unsetRegionCorners();

   void setGameWorld(@Nullable World var1);

   @Nullable
   Location getLobbyLocation();

   List<Player> getPlayersInTeam(@Nullable Team var1);

   int getNonEliminatedCountInTeam(Team var1);

   @Nullable
   Instant getLastRejoinTime(Player var1);

   boolean isEliminated(Player var1);

   List<Team> getAliveTeams();

   List<Team> getAliveTeams(Player... var1);

   List<Team> getTeamsWithPlayers();

   List<Team> getTeamsWithPlayers(Player... var1);

   void setLobbyLocation(@Nullable Location var1);

   default boolean hasLobbyLocation() {
      return this.getLobbyLocation() != null;
   }

   ItemStack getIcon();

   void setIcon(ItemStack var1);

   ArenaWeatherType getWeatherType();

   void setWeatherType(ArenaWeatherType var1);

   ArenaTimeType getTimeType();

   void setTimeType(ArenaTimeType var1);

   Collection<Spawner> getSpawners();

   Spawner addSpawner(XYZ var1, DropType var2);

   Spawner[] getSpawnersAtLocation(IntXYZ var1);

   Spawner[] getSpawnersAtLocation(XYZ var1);

   Spawner[] getSpawnersAtLocation(Location var1);

   @Nullable
   default AddPlayerIssue addPlayer(Player var1) {
      return this.addPlayer(var1, null, AddPlayerCause.PLUGIN);
   }

   @Nullable
   default AddPlayerIssue addPlayer(Player var1, @Nullable Team var2) {
      return this.addPlayer(var1, var2, AddPlayerCause.PLUGIN);
   }

   @Nullable
   AddPlayerIssue addPlayer(Player var1, @Nullable Team var2, AddPlayerCause var3);

   @Nullable
   RejoinPlayerIssue rejoinPlayer(Player var1);

   @Nullable
   RejoinPlayerIssue rejoinPlayer(Player var1, @Nullable QuitPlayerMemory var2);

   default boolean kickPlayer(Player var1) {
      return this.kickPlayer(var1, KickReason.PLUGIN);
   }

   boolean kickPlayer(Player var1, KickReason var2);

   default int kickAllPlayers() {
      return this.kickAllPlayers(KickReason.PLUGIN);
   }

   default int kickAllPlayers(KickReason var1) {
      int var2 = 0;

      for (Player var4 : this.getPlayers()) {
         if (this.kickPlayer(var4, var1)) {
            var2++;
         }
      }

      return var2;
   }

   @Nullable
   Team getPlayerTeam(Player var1);

   void setPlayerTeam(Player var1, @Nullable Team var2);

   boolean moveToTeamDuringLobby(Player var1, Team var2);

   boolean leaveTeamDuringLobby(Player var1);

   Collection<Player> getPlayers();

   boolean isPlaying(Player var1);

   boolean isSpectating(Player var1);

   Collection<QuitPlayerMemory> getQuitPlayerMemories();

   @Nullable
   QuitPlayerMemory getQuitPlayerMemory(UUID var1);

   void setQuitPlayerMemory(QuitPlayerMemory var1);

   @Nullable
   default Spectator addSpectator(Player var1) {
      return this.addSpectator(var1, SpectateReason.PLUGIN);
   }

   @Nullable
   Spectator addSpectator(Player var1, SpectateReason var2);

   @Nullable
   Spectator getSpectateData(Player var1);

   Collection<Player> getSpectators();

   Collection<Spectator> getEverySpectatorData();

   default int kickAllSpectators() {
      return this.kickAllSpectators(KickSpectatorReason.PLUGIN);
   }

   default int kickAllSpectators(KickSpectatorReason var1) {
      int var2 = 0;

      for (Spectator var4 : this.getEverySpectatorData()) {
         if (var4.kick(var1)) {
            var2++;
         }
      }

      return var2;
   }

   void broadcast(String var1);

   void broadcast(Message var1);

   void broadcast(VarSound var1);

   boolean isInside(Location var1);

   boolean isInside(XYZ var1);

   boolean isInside(IntXYZ var1);

   @Nullable
   Instant getRoundStartTime();

   @Nullable
   Instant getRoundStopTime();

   @Nullable
   Duration getRunningTime();

   void updateScoreboard();

   boolean remove();

   double getLobbyTimeRemaining();

   boolean setLobbyTimeRemaining(double var1, boolean var3);

   int getIngameTimeRemaining();

   void setIngameTimeRemaining(int var1);

   void setIngameTimeDisabled();

   boolean isIngameTimerTicking();

   default boolean setLobbyTimeRemaining(double var1) {
      return this.setLobbyTimeRemaining(var1, true);
   }

   void teleportHere(Player var1, boolean var2);

   default void teleportHere(Player var1) {
      this.teleportHere(var1, false);
   }

   void teleport(Player var1, Location var2);

   void setBlockPlayerPlaced(Block var1, boolean var2);

   boolean isBlockPlayerPlaced(Block var1);

   @Deprecated
   boolean canPlaceBlockAt(Location var1, @Nullable Material var2);

   @Deprecated
   default boolean canPlaceBlockAt(Block var1, @Nullable Material var2) {
      return this.canPlaceBlockAt(var1.getLocation(), var2);
   }

   default boolean canPlaceBlockAt(Location var1) {
      return this.canPlaceBlockAt(var1, null);
   }

   default boolean canPlaceBlockAt(Block var1) {
      return this.canPlaceBlockAt(var1.getLocation(), null);
   }

   Collection<ItemStack> getItemsGivenOnSpawn(Player var1, Team var2, boolean var3, boolean var4);

   ItemStack formatItemStack(ItemStack var1, @Nullable Player var2, Team var3);

   boolean canPlayerBypassTrap(Player var1);

   boolean isPlayerTrapBypassKeepOnDeath(Player var1);

   void removePlayerTrapBypass(Player var1);

   void addPlayerTrapBypass(Player var1, boolean var2);

   boolean isRegenerationBlocksSavingProcessRunning();

   void runRegenerationBlocksSavingProcess(@Nullable Consumer<Boolean> var1);

   default void runRegenerationBlocksSavingProcess() {
      this.runRegenerationBlocksSavingProcess(null);
   }

   Set<Issue> getDefaultIssues(@Nullable CommandSender var1);

   default Set<Issue> getDefaultIssues() {
      return this.getDefaultIssues(null);
   }

   Set<Issue> getIssues(@Nullable CommandSender var1);

   Set<Issue> getIssues();

   int getBuyGroupLevel(Player var1, BuyGroup var2);

   void setBuyGroupLevel(Player var1, BuyGroup var2, int var3);

   @Nullable
   XYZYP getSpectatorSpawn();

   void setSpectatorSpawn(@Nullable XYZYP var1);

   @Nullable
   Inventory getTeamPrivateInventory(Team var1);

   @Nullable
   Inventory getPlayerPrivateInventory(Player var1);

   boolean endMatch(@Nullable Team var1);

   boolean exists();

   void applyPlayerClimate(Player var1);

   boolean isCloned();

   @Nullable
   Arena getCloneParent();

   Arena[] getClones();

   void saveAsync();

   void saveNow();

   void setResetPlayerTimeOnQuit(boolean var1);

   void setResetPlayerWeatherOnQuit(boolean var1);

   boolean isResetPlayerTimeOnQuit();

   boolean isResetPlayerWeatherOnQuit();

   @Nullable
   Team getTeamByBaseLocation(Location var1);

   @Nullable
   Team getTeamByBaseLocation(XYZ var1);

   ArenaPersistentStorage getPersistentStorage();

   <T> T getNative();

   void broadcastCustomPropertyChange();

   @Nullable
   ArenaVotingHandler getVoting();

   @Nullable
   Arena getParticipatingVotingPool();

   boolean isPrizeForMatchEnabled();

   void addPrizeForMatchDisabledTicket(String var1);

   boolean removePrizeForMatchDisabledTicket(String var1);

   Set<String> getPrizeForMatchDisabledTickets();

   @Nullable
   ChestType getChestType(Block var1);

   @Nullable
   Inventory getChestInventory(Block var1, Player var2);

   @Nullable
   File getDataFolder();

   @Nullable
   File getDataRegenFile();

   Collection<SpecialItemUseSession> getSpecialItemSessions();

   List<PlayerKillPlayerRecord> getPlayerKillHistory(Player var1);

   boolean hasCustomMode();

   @Nullable
   CustomMode getCustomMode();

   RemoteArena asRemote();
}
