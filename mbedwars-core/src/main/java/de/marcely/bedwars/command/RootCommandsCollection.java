package de.marcely.bedwars.command;

import de.marcely.bedwars.api.Permissions;
import de.marcely.bedwars.api.MigrationProcess.Origin;
import de.marcely.bedwars.api.world.hologram.HologramControllerType;
import de.marcely.bedwars.api.impl.command.ImplCommandsCollection;
import de.marcely.bedwars.arena.clone.ArenaSetRegenTypeMigrate;
import de.marcely.bedwars.command.admin.addon.AddonLoadCommand;
import de.marcely.bedwars.command.admin.addon.AddonUnloadCommand;
import de.marcely.bedwars.command.admin.backup.BackupCreateCommand;
import de.marcely.bedwars.command.admin.backup.BackupDeleteCommand;
import de.marcely.bedwars.command.admin.backup.BackupListCommand;
import de.marcely.bedwars.command.admin.backup.BackupRestoreCommand;
import de.marcely.bedwars.command.admin.CheckUpdateCommand;
import de.marcely.bedwars.command.admin.DebugCommand;
import de.marcely.bedwars.command.admin.ForceStartCommand;
import de.marcely.bedwars.command.admin.InvalidateCacheCommand;
import de.marcely.bedwars.command.admin.KickCommand;
import de.marcely.bedwars.command.admin.stats.ModifyStatsCommand;
import de.marcely.bedwars.command.admin.PluginInfoCommand;
import de.marcely.bedwars.command.admin.ReloadCommand;
import de.marcely.bedwars.command.admin.stats.ResetAllPlayerStatsCommand;
import de.marcely.bedwars.command.admin.stats.ResetPlayerStatsCommand;
import de.marcely.bedwars.command.admin.SetHubPosCommand;
import de.marcely.bedwars.command.admin.tools.ToolsGetPosAxeCommand;
import de.marcely.bedwars.command.admin.tools.ToolsMigrateCommand;
import de.marcely.bedwars.command.admin.tools.ToolsOpenShopCommand;
import de.marcely.bedwars.command.admin.tools.ToolsOpenUpgradeShopCommand;
import de.marcely.bedwars.command.admin.tools.ToolsRecalcStatsCommand;
import de.marcely.bedwars.command.arena.setup.ArenaAuthorCommand;
import de.marcely.bedwars.command.arena.ArenaConfigureCommand;
import de.marcely.bedwars.command.arena.ArenaCreateCommand;
import de.marcely.bedwars.command.arena.setup.ArenaCustomNameCommand;
import de.marcely.bedwars.command.arena.ArenaInfoCommand;
import de.marcely.bedwars.command.arena.ArenaListCommand;
import de.marcely.bedwars.command.arena.ArenaRegenerateCommand;
import de.marcely.bedwars.command.arena.ArenaRemoveCommand;
import de.marcely.bedwars.command.arena.ArenaRenameCommand;
import de.marcely.bedwars.command.arena.ArenaSaveBlocksCommand;
import de.marcely.bedwars.command.arena.setup.ArenaSetCornersCommand;
import de.marcely.bedwars.command.arena.ArenaSetEnabledCommand;
import de.marcely.bedwars.command.arena.setup.ArenaSetIconCommand;
import de.marcely.bedwars.command.arena.setup.ArenaSetLobbyCommand;
import de.marcely.bedwars.command.arena.setup.ArenaSetMinPlayersCommand;
import de.marcely.bedwars.command.arena.setup.ArenaSetSpectatorSpawnCommand;
import de.marcely.bedwars.command.arena.setup.ArenaSetTimeTypeCommand;
import de.marcely.bedwars.command.arena.setup.ArenaSetWeatherTypeCommand;
import de.marcely.bedwars.command.arena.setup.ArenaSetWorldCommand;
import de.marcely.bedwars.command.arena.setup.ArenaSetupGUICommand;
import de.marcely.bedwars.command.arena.setup.ArenaSetupToolCommand;
import de.marcely.bedwars.command.arena.spawner.ArenaSpawnerAddCommand;
import de.marcely.bedwars.command.arena.spawner.ArenaSpawnerDisplayCommand;
import de.marcely.bedwars.command.arena.spawner.ArenaSpawnerGiveCommand;
import de.marcely.bedwars.command.arena.spawner.ArenaSpawnerListCommand;
import de.marcely.bedwars.command.arena.spawner.ArenaSpawnerRemoveAllCommand;
import de.marcely.bedwars.command.arena.spawner.ArenaSpawnerRemoveCommand;
import de.marcely.bedwars.command.arena.team.ArenaTeamGetAllBedsCommand;
import de.marcely.bedwars.command.arena.team.ArenaTeamGetBedCommand;
import de.marcely.bedwars.command.arena.team.ArenaTeamSetSpawnCommand;
import de.marcely.bedwars.command.arena.team.ArenaTeamTPSpawnCommand;
import de.marcely.bedwars.command.arena.ArenaTeleportCommand;
import de.marcely.bedwars.command.player.AchievementsCommand;
import de.marcely.bedwars.command.player.ArenasGUIListCommand;
import de.marcely.bedwars.command.player.ArenasGUIOpenCommand;
import de.marcely.bedwars.command.player.JoinCommand;
import de.marcely.bedwars.command.player.LeaveCommand;
import de.marcely.bedwars.command.player.LocatePlayerCommand;
import de.marcely.bedwars.command.player.PlayerInfoCommand;
import de.marcely.bedwars.command.player.RejoinCommand;
import de.marcely.bedwars.command.player.StatsCommand;
import de.marcely.bedwars.command.spawn.SpawnArenasGUIStatueCommand;
import de.marcely.bedwars.command.spawn.SpawnDealerCommand;
import de.marcely.bedwars.command.spawn.SpawnJoinArenaSignCommand;
import de.marcely.bedwars.command.spawn.SpawnRankingSignCommand;
import de.marcely.bedwars.command.spawn.SpawnRankingSkullCommand;
import de.marcely.bedwars.command.spawn.SpawnRankingStatueCommand;
import de.marcely.bedwars.command.spawn.SpawnStatsHoloAddCommand;
import de.marcely.bedwars.command.spawn.SpawnStatsHoloListCommand;
import de.marcely.bedwars.command.spawn.SpawnStatsHoloRemoveAllCommand;
import de.marcely.bedwars.command.spawn.SpawnStatsHoloRemoveCommand;
import de.marcely.bedwars.command.spawn.SpawnTeamSelectorStatueCommand;
import de.marcely.bedwars.command.spawn.SpawnUpgradeDealerCommand;
import de.marcely.bedwars.util.StringUtil;

public final class RootCommandsCollection extends ImplCommandsCollection {
   public RootCommandsCollection() {
      super("mbedwars", null);
      this.registerSubCommand("join", Permissions.COMMAND_JOIN, false, "<arena>", new JoinCommand(), "enter");
      this.registerSubCommand("leave", Permissions.COMMAND_LEAVE, true, "", new LeaveCommand(), "quit");
      this.registerSubCommand("rejoin", Permissions.COMMAND_REJOIN, true, "", new RejoinCommand(), "reenter", "rj");
      this.registerSubCommand("stats", Permissions.COMMAND_STATS, false, "[player]", new StatsCommand());
      this.registerSubCommand("achievements", Permissions.COMMAND_STATS, true, "", new AchievementsCommand(), "achievement", "viewachievement", "achieve");
      this.registerSubCommand("locateplayer", Permissions.COMMAND_LOCATE_PLAYER, false, "<player>", new LocatePlayerCommand(), "locate", "findplayer", "searchplayer");
      this.registerSubCommand("kick", Permissions.COMMAND_KICK, false, "<player>", new KickCommand(), "kickplayer");
      this.registerSubCommand("forcestart", Permissions.COMMAND_FORCESTART, true, "", new ForceStartCommand(), "fs", "forcestartround", "forcestartgame", "forcestartarena");
      this.registerArenasGuiCommands(this.registerCommandsCollection("arenasgui", Permissions.ADMIN, false, "arenasgui", "arenagui", "arenasguis", "arenaguis"));
      this.registerArenaCommands(this.registerCommandsCollection("arena", Permissions.ADMIN, false, "arenas", "a"));
      this.registerSpawnCommands(
         this.registerCommandsCollection(
            "spawn",
            Permissions.ADMIN,
            false,
            "summon",
            "summonentity",
            "spawnentity",
            "addstatssign",
            "signstatsadd",
            "statssign",
            "signsaddstats",
            "addsignsstats",
            "addsign",
            "signadd",
            "sign",
            "signsadd",
            "addsigns"
         )
      );
      this.registerSubCommand(
         "sethubpos",
         Permissions.ADMIN,
         true,
         "",
         new SetHubPosCommand(),
         "sethub",
         "sethubloc",
         "sethublocation",
         "setgamedonelocation",
         "sgdl",
         "gamedonelocation",
         "gamedonelocationset"
      );
      this.registerToolsCommands(this.registerCommandsCollection("tools", Permissions.ADMIN, false, "t", "tool"));
      this.registerBackupCommands(this.registerCommandsCollection("backup", Permissions.ADMIN, false, "backups"));
      this.registerAddonCommands(this.registerCommandsCollection("addon", Permissions.ADMIN, false, "addons"));
      this.registerSubCommand("reload", Permissions.ADMIN, false, "", new ReloadCommand(), "rl");
      this.registerSubCommand("checkupdate", Permissions.ADMIN, false, "", new CheckUpdateCommand(), "findupdate", "update", "updates");
      this.registerSubCommand("info", false, "", new PluginInfoCommand(), "infos", "information", "informations", "about");
      this.registerSubCommand("debug", Permissions.ADMIN, false, "[...]", new DebugCommand()).setVisible(false);
   }

   private void registerArenaCommands(ImplCommandsCollection var1) {
      var1.registerSubCommand("setupgui", true, "[arena]", new ArenaSetupGUICommand());
      var1.registerSubCommand("setuptool", true, "", new ArenaSetupToolCommand(), "setupitem");
      var1.registerSubCommand("info", false, "<arena>", new ArenaInfoCommand(), "information", "infos", "informations");
      var1.registerSubCommand("list", false, "", new ArenaListCommand(), "arenas", "all", "ls").setHasContentAmount(true);
      var1.registerSubCommand("teleport", true, "<arena>", new ArenaTeleportCommand(), "tp", "tele");
      var1.registerSubCommand("create", true, "<name> <region / world / voting>", new ArenaCreateCommand(), "createarena", "createnewarena", "newarena", "new");
      var1.registerSubCommand("remove", false, "<arena>", new ArenaRemoveCommand(), "rm", "delete", "del", "removearena", "delarena", "deletearena");
      var1.registerSubCommand("configure", true, "<arena>", new ArenaConfigureCommand(), "conf", "configurate", "modify");
      var1.registerSubCommand("setenabled", false, "<arena> <true / false>", new ArenaSetEnabledCommand(), "enabled", "setenable", "enable");
      this.registerArenaSpawnerCommands(var1.registerCommandsCollection("spawner", false, "spawners", "s", "itemspawner", "itemspawners", "is"));
      this.registerArenaTeamCommands(var1.registerCommandsCollection("team", false, "teams", "t"));
      var1.registerSubCommand("setlobby", true, "<arena>", new ArenaSetLobbyCommand());
      var1.registerSubCommand("setspectatorspawn", true, "", new ArenaSetSpectatorSpawnCommand(), "setspectator", "setspectatorpoint", "setspecspawn", "setspecpoint");
      var1.registerSubCommand("setworld", true, "<arena>", new ArenaSetWorldCommand(), "changeworld", "setgameworld");
      var1.registerSubCommand(
         "setcorners",
         true,
         "<arena>",
         new ArenaSetCornersCommand(),
         "setposition",
         "updatelocation",
         "changeposition",
         "changelocation",
         "setcorner",
         "updatecorner",
         "changecorner",
         "updatecorners",
         "changecorners",
         "setcornors",
         "setcornor"
      );
      var1.registerSubCommand("author", false, "<arena> [...]", new ArenaAuthorCommand(), "authors", "madeby");
      var1.registerSubCommand("rename", false, "<arena> <new name>", new ArenaRenameCommand(), "setname");
      var1.registerSubCommand("customname", false, "<arena> [...]", new ArenaCustomNameCommand());
      var1.registerSubCommand("seticon", false, "<arena> <item>", new ArenaSetIconCommand());
      var1.registerSubCommand("setweather", false, "<arena> <weather type>", new ArenaSetWeatherTypeCommand(), "setweathertype", "changeweather", "changeweathertype");
      var1.registerSubCommand("settime", false, "<arena> <time type>", new ArenaSetTimeTypeCommand(), "settimetype", "changetime", "changeweathertime");
      var1.registerSubCommand("setminplayers", false, "<arena> <amount>", new ArenaSetMinPlayersCommand(), "setminimumplayers", "setminplayer", "setminimumplayers");
      var1.registerSubCommand("setregentype", false, "<arena> <world / region>", new ArenaSetRegenTypeMigrate(), "settype", "setregenerationtype");
      var1.registerSubCommand("regenerate", false, "<arena>", new ArenaRegenerateCommand(), "regen");
      var1.registerSubCommand("saveblocks", false, "<arena>", new ArenaSaveBlocksCommand());
   }

   private void registerArenaSpawnerCommands(ImplCommandsCollection var1) {
      var1.registerSubCommand("list", false, "<arena>", new ArenaSpawnerListCommand(), "spawners", "all", "ls").setHasContentAmount(true);
      var1.registerSubCommand("give", false, "<type> [amount] [target]", new ArenaSpawnerGiveCommand(), "get");
      var1.registerSubCommand("display", true, "<arena>", new ArenaSpawnerDisplayCommand(), "show");
      var1.registerSubCommand("add", true, "<type>", new ArenaSpawnerAddCommand());
      var1.registerSubCommand("remove", true, "", new ArenaSpawnerRemoveCommand());
      var1.registerSubCommand("removeall", false, "<arena> [type]", new ArenaSpawnerRemoveAllCommand(), "clear");
   }

   private void registerArenaTeamCommands(ImplCommandsCollection var1) {
      var1.registerSubCommand("getbed", true, "<team>", new ArenaTeamGetBedCommand(), "bed", "givebed");
      var1.registerSubCommand("getallbeds", true, "<arena>", new ArenaTeamGetAllBedsCommand(), "beds", "givebeds");
      var1.registerSubCommand("setspawn", true, "<team>", new ArenaTeamSetSpawnCommand(), "spawnset");
      var1.registerSubCommand("tpspawn", true, "<arena> <team>", new ArenaTeamTPSpawnCommand(), "teleportspawn", "tptospawn", "tp", "teleport");
   }

   private void registerSpawnCommands(ImplCommandsCollection var1) {
      var1.registerSubCommand("dealer", true, "", new SpawnDealerCommand(), "dealers", "villager", "shop", "store", "villagers", "shops", "stores", "merchant", "merchant");
      var1.registerSubCommand(
         "upgradedealer",
         true,
         "",
         new SpawnUpgradeDealerCommand(),
         "upgradedealers",
         "upgradevillager",
         "upgrades",
         "upgrade",
         "upgradeshop",
         "upgradeshop",
         "upgradestore",
         "upgradeshops",
         "upgradesshops",
         "upgradesstore",
         "upgradesstores",
         "upgradesmerchant"
      );
      this.registerStatsHoloCommands(var1.registerCommandsCollection("statsholo", false), HologramControllerType.STATS_HOLO);
      var1.registerSubCommand("rankingstatue", true, "<place>", new SpawnRankingStatueCommand());
      var1.registerSubCommand("teamselectorstatue", true, "<team>", new SpawnTeamSelectorStatueCommand());
      var1.registerSubCommand("arenasguistatue", true, "<arenasgui name> <name above head> [arena condition]", new SpawnArenasGUIStatueCommand());
      var1.registerSubCommand("joinarenasign", true, "<arena>", new SpawnJoinArenaSignCommand());
      var1.registerSubCommand("rankingsign", true, "<place>", new SpawnRankingSignCommand());
      var1.registerSubCommand("rankingskull", true, "<place>", new SpawnRankingSkullCommand());
   }

   private void registerStatsHoloCommands(ImplCommandsCollection var1, HologramControllerType var2) {
      var1.registerSubCommand("list", false, "[world]", new SpawnStatsHoloListCommand(var2), "holograms", "holos", "all", "ls").setHasContentAmount(true);
      var1.registerSubCommand("add", true, "", new SpawnStatsHoloAddCommand(var2));
      var1.registerSubCommand("remove", true, "<x> <y> <z>", new SpawnStatsHoloRemoveCommand(var2));
      var1.registerSubCommand("removeall", true, "", new SpawnStatsHoloRemoveAllCommand(var2));
   }

   private void registerToolsCommands(ImplCommandsCollection var1) {
      var1.registerSubCommand("getposaxe", true, "", new ToolsGetPosAxeCommand(), "getpositionaxe", "getaxe");
      var1.registerSubCommand("recalcstats", false, "", new ToolsRecalcStatsCommand(), "recalculatestats", "rlstats", "reloadstats");
      var1.registerSubCommand("openshop", false, "[player] [layout name]", new ToolsOpenShopCommand(), "shop", "viewshop");
      var1.registerSubCommand("openupgradeshop", false, "[player] [layout name]", new ToolsOpenUpgradeShopCommand(), "upgradeshop", "viewupgradeshop");
      this.registerMigrateCommands(var1.registerCommandsCollection("migrate", false, "migration"));
      this.registerPlayerDataCommands(var1.registerCommandsCollection("playerdata", false, "players", "playersdata", "dataplayer", "player"));
   }

   private void registerMigrateCommands(ImplCommandsCollection var1) {
      for (Origin var5 : Origin.values()) {
         var1.registerSubCommand(StringUtil.remove(var5.name().toLowerCase(), '_'), false, "", new ToolsMigrateCommand(var5));
      }
   }

   private void registerPlayerDataCommands(ImplCommandsCollection var1) {
      var1.registerSubCommand("info", false, "<player name or uuid>", new PlayerInfoCommand(), "about", "props", "achievements", "i", "infos", "information", "informations");
      var1.registerSubCommand(
         "invalidatecache",
         false,
         "",
         new InvalidateCacheCommand(),
         "invalcache",
         "cacheinval",
         "clearcache",
         "cacheclear",
         "resetcache",
         "cachereset",
         "delcache",
         "cachedel"
      );
      this.registerPlayerStatsCommands(var1.registerCommandsCollection("stats", false, "playerstats", "gamestats", "bwstats", "mbwstats", "mbedwarsstats", "s"));
   }

   private void registerPlayerStatsCommands(ImplCommandsCollection var1) {
      var1.registerSubCommand("add", false, "<stat> <value> [player name or uuid]", new ModifyStatsCommand((var0, var1x) -> var0.add(var1x)), "give");
      var1.registerSubCommand("subtract", false, "<stat> <value> [player name or uuid]", new ModifyStatsCommand((var0, var1x) -> var0.subtract(var1x)), "take");
      var1.registerSubCommand("set", false, "<stat> <new value> [player name or uuid]", new ModifyStatsCommand((var0, var1x) -> var1x), "change");
      var1.registerSubCommand("reset", false, "<player name or uuid>", new ResetPlayerStatsCommand(), "clean", "clear");
      var1.registerSubCommand("resetallplayers", false, "", new ResetAllPlayerStatsCommand());
   }

   private void registerBackupCommands(ImplCommandsCollection var1) {
      var1.registerSubCommand("list", false, "", new BackupListCommand(), "backups", "all", "ls").setHasContentAmount(true);
      var1.registerSubCommand("create", false, "<name>", new BackupCreateCommand());
      var1.registerSubCommand("delete", false, "<name>", new BackupDeleteCommand(), "remove");
      var1.registerSubCommand("restore", false, "<name>", new BackupRestoreCommand());
   }

   private void registerAddonCommands(ImplCommandsCollection var1) {
      var1.registerSubCommand("load", false, "<addon>", new AddonLoadCommand());
      var1.registerSubCommand("unload", false, "<addon>", new AddonUnloadCommand());
   }

   private void registerArenasGuiCommands(ImplCommandsCollection var1) {
      var1.registerSubCommand("list", false, "", new ArenasGUIListCommand(), "arenasguis", "all", "ls").setHasContentAmount(true);
      var1.registerSubCommand("open", false, "<layout> [player] [picker condition]", new ArenasGUIOpenCommand(), "show", "display");
   }
}
