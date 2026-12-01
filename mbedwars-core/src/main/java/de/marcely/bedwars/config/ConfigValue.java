package de.marcely.bedwars.config;

import de.marcely.bedwars.config.ConfigTypes.FilterMode;
import de.marcely.bedwars.config.ConfigTypes.VoidKillMode;
import de.marcely.bedwars.config.ConfigTypes.ChatListenerType;
import de.marcely.bedwars.config.ConfigTypes.SignModeFormat;
import de.marcely.bedwars.config.ConfigTypes.f;
import de.marcely.bedwars.config.ConfigTypes.DateTimeFormatterPatterned;
import de.marcely.bedwars.config.ConfigTypes.h;
import de.marcely.bedwars.config.ConfigTypes.PerformanceLevel;
import de.marcely.bedwars.config.ConfigTypes.PlayerDisplayNameMode;
import de.marcely.bedwars.config.ConfigTypes.UnusualBlockDropsHandling;
import de.marcely.bedwars.annotation.DontObfuscate.a;
import de.marcely.bedwars.api.arena.Team;
import de.marcely.bedwars.api.player.PlayerStatSet;
import de.marcely.bedwars.libraries.com.cryptomorin.xseries.XMaterial;
import de.marcely.bedwars.tools.Pair;
import de.marcely.bedwars.tools.PersistentBlockData;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.bukkit.ChatColor;
import org.bukkit.DyeColor;
import org.bukkit.Material;
import org.bukkit.entity.EntityType;
import org.bukkit.event.EventPriority;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import de.marcely.bedwars.compat.material.MItemStack;
import de.marcely.bedwars.core.Registry;
import de.marcely.bedwars.hologram.entity.LivingEntityParameters;
import de.marcely.bedwars.hologram.packet.PacketHologramParameters;
import de.marcely.bedwars.hologram.packet.PacketHologramType;
import de.marcely.bedwars.message.Messages;
import de.marcely.bedwars.storage.StorageType;
import de.marcely.bedwars.util.FastUtil;

@a
public final class ConfigValue {
   @f(
      bG = {
            "The messages, which the plugin is sending to the player, will be taken of that file (located in the 'languages' folder)",
            "If 'language-per-player' is also enabled then this language is also automatically the default language for players whose language hasn't been created"
      },
      bI = false
   )
   public static String language_file = "english.yml";
   @f(
      bG = {
            "Enabling this will cause the plugin to load every messages file of the 'folder'",
            "The plugin will then automatically send the message in the language of the player",
            "The RAM usage will increase as every message from every language has to be kept in memory",
            "A few messages, such as those in the scoreboard, may remain in the same language as 'language-file'"
      }
   )
   public static boolean language_per_user = false;
   @f(
      bG = {
            "An addition to \"language-per-user\": Players require the permission mbedwars.langperuser for it to work",
            "\"language-per-user\" must be set to true as well when using this feature"
      }
   )
   public static boolean language_per_user_requires_permission = false;
   @f(bG = "If this config is enabled then only people with the permission 'mbedwars.beta' will be able to join")
   public static boolean beta = false;
   @f(
      bG = {
            "If this config is enabled then the world's time will be fixed to (day light)",
            "This effect is only noticeable for playing players and spectators",
            "NOTE: Time can be individually set per arena. This will define the default behavior for new arenas."
      }
   )
   public static boolean always_day = true;
   @f(
      bG = {
            "If this config is enabled then the world won't rain for playing players and spectators anymore",
            "NOTE: Weather can be individually set per arena. This will define the default behavior for new arenas."
      }
   )
   public static boolean no_rain = true;
   @f(
      bG = {
            "Enabling this config causes the plugin to save the players inventory before they enter an arena",
            "Once they leave the arena their inventory will be replaced by the saved one",
            "If disabled then their inventory won't change causing them to keep the items they got from bedwars",
            "Because of that it's not recommended to disable it, unless you decide to e.g. use \"inventory-clear\" or don't want the plugin to replace the items from your hub"
      }
   )
   public static boolean inventory_backup = true;
   @f(bG = {"Enable/disable if it shall clear the players inventory after he left an arena", "This config has no effect when \"inventory-backup\" is enabled"})
   public static boolean inventory_clear = true;
   @f(bG = "If this config is enabled, people can't change their gamemode to creative or enable flying")
   public static boolean anticheat_enabled = false;
   @f(
      bG = "Setting this to false causes the \"player x left the arena\" message to not getting displayed on final death (forcefully left because he got destroyed)"
   )
   public static boolean leavemessage_at_end = true;
   @f(bG = "Players will leave the round if they're using one of these commands", bI = false, bJ = true)
   public static Set<String> hubcommands = FastUtil.newObjectSet(new String[]{"/hub", "/leave", "/l", "/spawn"});
   @f(
      bG = {
            "Allow players to rejoin, even if they manually left the arena using either the hubcommands or /bw leave",
            "This config does not alter rejoin if the player has left for other reasons (e.g. disconnect)"
      }
   )
   public static boolean hubcommands_permit_rejoin = false;
   @f(
      bG = {
            "Decide whether you agree with sharing certain details that may be used for statistics of global interest",
            "We use them to identify the aspects on which we should put more focus on (such as bugs etc) and to possibly share them with the community",
            "Note that disabling this config won't disable the update checker and the depdendency downloader, as they are required for the general functionality of the plugin",
            "We collect the following info:"
      },
      bL = true
   )
   public static boolean metrics = true;
   @f(bG = "Whether or not a player alone on a team (with a bed) is able to rejoin a game if they get disconnected/leave")
   public static boolean solo_rejoin_enabled = false;
   @f(bG = "How many seconds a solo player has to rejoin before their bed will automatically be destroyed, and their team eliminated.")
   public static int solo_rejoin_time = 30;
   @f(bG = "If this config is enabled, the player's name will be colored (works via packets (you won't see the color of players if they're in an other team))")
   public static boolean player_color = true;
   @f(bG = "The server will automatically restart itself if this config is enabled and when an arena ends")
   public static boolean restart_oncearenaend = false;
   @f(
      bG = {
            "Players will get kicked if they're teleporting themselves more than 12 blocks away from their location while they're in a playing round",
            "Admins will still be permitted to teleport"
      }
   )
   public static boolean kick_outofarena = true;
   @f(bG = "Players will get kicked if they're teleporting themself within a lobby")
   public static boolean kick_outofarena_lobby = true;
   @f(
      bG = {
            "Disabling this will remove the message which is coming when a player is entering or leaving the server",
            "If true, this plugin won't make any changes to these messages"
      }
   )
   public static boolean server_joinquitmessage_enabled = true;
   @f(bG = "Setting this to false will (almost) completely disable the use of actionbar messages")
   public static boolean actionbar_enabled = true;
   @f(
      bG = {
            "The message which will be displayed in the actionbar",
            "\"actionbar-enabled\" must be set to true for this",
            "Placeholders: {team-color}, {team-display-name}, {team-players}, {players-per-team}"
      }
   )
   public static String actionbar_ingame_text = "{team-color}{team-display-name} &8[&7{team-players}/{players-per-team}&8]";
   @f(
      bG = {
            "Will hide players that aren't in the round from playing players",
            "Spectators are also getting hidden",
            "Spectators will only see themself and players inside the round",
            "Special case if \"endlobby-tptolobby\" is enabled: Spectators will become visible after the round has ended"
      }
   )
   public static boolean tab_removenonplayers = false;
   @f(bG = {"Will hide playing players and spectators for non-playing players", "Nobody will see spectators when this is enabled"})
   public static boolean tab_removeplayers = false;
   @f(
      bG = {"With this config set to false, no mobs (animals and monsters) are going to spawn within the arenas", "Most plugins shouldn't be affected by this"}
   )
   public static boolean natural_mob_spawning_enabled = false;
   @f(
      bG = {
            "Define the cases in which it's okay that a mob spawns",
            "Complete list: https://hub.spigotmc.org/javadocs/spigot/org/bukkit/event/entity/CreatureSpawnEvent.SpawnReason.html",
            "Note that not all spawn reasons exist in older versions"
      },
      bI = false
   )
   public static Set<String> natural_mob_spawning_reasons_whitelist = FastUtil.newObjectSet(
      new String[]{"COMMAND", "CUSTOM", "DEFAULT", "SPAWNER_EGG", "SLIME_SPLIT", "SHOULDER_ENTITY", "SHEARED", "EXPLOSION"}
   );
   @f(
      bG = {
            "This config is required if you are using upgrades, as it sets the radius of a base's size",
            "Center points are both the bed's position and the team spawn point, everything in either of their radius will be considered as part of the base",
            "This is the radius, not diameter! And it has a circular shape, not cubic"
      }
   )
   public static int upgrade_spawnsize = 15;
   @f(bG = "If this config is disabled then the hunger level of the players won't change (Only ingame)")
   public static boolean hunger = true;
   @f(bG = "Increasing this value will increase the amount of the damage players will take from falling")
   public static double fall_damage_multiplier = 1.0;
   @f(
      bG = {
            "Disabling this causes the player to not being able to interact with specific materials that open a GUI (and flower pots)",
            "These include: crafting table, anvil, dropper, dispenser, furnace, beacon, hopper, enchanting table, smoker,",
            "  fletching table,  blast furnace, stonecutter, smithing table, cartography table, brewing stands, signs, flower pots"
      },
      bH = "interacting"
   )
   public static boolean interacting_gui = false;
   @f(
      bG = {
            "Disabling this causes the player to not being able to interact with specific materials physically",
            "These include: buttons, levers, doors, trapdoors"
      }
   )
   public static boolean interacting_physical = true;
   @f(bG = "(1.13+ only) setting this to false will prevent players from stripping logs with an axe")
   public static boolean logs_strippable = false;
   @f(bG = {"The message that'll be sent when a player is receiving an achievement", "Placeholders: {name}, {description}"})
   public static List<String> earnachievement_message = Arrays.asList(
      "&7&m=========================", "&6           &l%Achievement_get_title%", "&f{name}: ", "&d {description}", "&7&m========================="
   );
   @f(
      bG = {
            "Disable/enable the auto teambalance in the lobby",
            "It tries to make the teams as fair as possible",
            "Warning: Disabling this will make it possible for all players to join the same, single team (thereby having no enemies)",
            "It is only recommended to disable this if you have your own implementation or play with people you trust"
      }
   )
   public static boolean teambalance = true;
   @f(bG = "If this config is enabled then the configs which start with 'giveitems-on-' will work")
   public static boolean giveitems_on_enabled = false;
   @f(bG = {"Specify here which items should be given on round start", "'giveitems-on-enabled' has to be enabled for that!"})
   public static List<ItemStack> giveitems_on_roundstart = new ArrayList<>(Arrays.asList(XMaterial.WOODEN_SWORD.parseItem(), MItemStack.create(XMaterial.APPLE, 5)));
   @f(bG = {"Specify here which armor items should be set to the inventory slots on round start", "'giveitems-on-enabled' has to be enabled for that!"})
   public static List<ItemStack> giveitems_on_roundstart_armor = new ArrayList<>(
      Arrays.asList(XMaterial.LEATHER_BOOTS.parseItem(), XMaterial.LEATHER_LEGGINGS.parseItem(), XMaterial.LEATHER_HELMET.parseItem())
   );
   @f(bG = {"Specify here which items should be given on respawn", "'giveitems-on-enabled' has to be enabled for that!"})
   public static List<ItemStack> giveitems_on_respawn = new ArrayList<>(Arrays.asList(XMaterial.WOODEN_AXE.parseItem(), MItemStack.create(XMaterial.APPLE, 4)));
   @f(bG = {"Specify here which armor items should be set to the inventory slots on respawn", "'giveitems-on-enabled' has to be enabled for that!"})
   public static List<ItemStack> giveitems_on_respawn_armor = new ArrayList<>(Collections.singletonList(XMaterial.LEATHER_HELMET.parseItem()));
   @f(
      bG = {
            "Specify here which potion effects the player shall gain after he respawns",
            "\"giveitems-on-enabled\" has no effect to this",
            "Usage: <potion effect name>:<duration in ticks (20 ticks = 1 sec):<level>"
      }
   )
   public static List<PotionEffect> giveeffects_on_respawn = Arrays.asList(
      new PotionEffect(PotionEffectType.DAMAGE_RESISTANCE, 140, 1), new PotionEffect(PotionEffectType.FAST_DIGGING, 200, 2)
   );
   @f(bG = "If false, players won't be able to move or drop the armor in their inventory")
   public static boolean armor_interactable = true;
   @f(bG = "This command gets executed when a round starts", bI = false)
   public static String executeon_roundstart = "";
   @f(
      bG = {
            "Configure the way commands added to \"blocked-commands\" will be treated",
            "You may choose between:",
            " - DISABLED: The config has no effect",
            " - BLACKLIST: The specific commands will be permitted",
            " - WHITELIST: All commands, apart from these, will be blocked",
            "",
            "Admins may bypass restrictions by having the permission \"mbedwars.bypassblockedcommands\""
      }
   )
   public static FilterMode blocked_commands_mode = FilterMode.BLACKLIST;
   @f(
      bG = {
            "These commands will be blocked / permitted for players and spectators",
            "Configure the exact behaviour using the \"blocked-commands-mode\" config",
            "Syntax: /<command>",
            "Example: /tpa",
            " -> This will block all variants of \"/tpa\", including \"/TpA\" or \"/tpa player123\""
      },
      bI = false,
      bJ = true
   )
   public static Set<String> blocked_commands = FastUtil.newObjectSet(new String[]{"/tpa", "/tpahere", "/tpaccept", "/enderchest", "/sethome", "/lock"});
   @f(bG = {"The armor is naturally visible when having the invisibility potion effect", "This config allows you to hide the players armor when set to true"})
   public static boolean invisibility_hides_armor = true;
   @f(
      bG = {
            "If this config is enabled, the particles of the invisibility potion effect will be removed",
            "The config \"invisibility-hides-armor\" has to be enabled for this to work"
      }
   )
   public static boolean invisibility_hides_armor_remove_particles = false;
   @f(
      bG = {
            "You may spawn further potion particles while a player is invisible",
            "The greater the value, the more particles are being spawned",
            "The config \"invisibility-hides_armor_remove-particles\" has to be enabled and \"invisibility-hides-armor\" has to be disabled for this to work"
      }
   )
   public static int invisibility_hides_armor_extra_particles_count = 4;
   @f(
      bG = {
            "Team chests can be opened by all players of the team, from any chest of the configured type inside the arena",
            "Some people may prefer to use regular chests as team chests"
      }
   )
   public static boolean teamchest_enabled = true;
   @f(bG = {"Specify which chest variant shall be used as the team chest", "You may decide between ENDER_CHEST and CHEST"})
   public static Material teamchest_block = XMaterial.CHEST.get();
   @f(
      bG = {
            "If true, players will not be able to purchase items from the shop outside of the arena",
            "This could be useful for allowing players to edit their QuickBuy in lobbies"
      }
   )
   public static boolean block_purchases_outside_running_arenas = false;
   @f(
      bG = {
            "By default, if an item will not fit into a players inventory, it will drop on the ground next to them",
            "This will prevent players from purchasing items that would not fit in their inventory"
      }
   )
   public static boolean block_purchases_when_inventory_full = false;
   @f(
      bG = {
            "[FOR DEVS] Define whether MBedwars should respect other plugin's event cancellations",
            "The events that are being affected by this config are: BlockPlace, BlockBreak, EntityDamage, EntityDamageByEntity",
            "If this is set to true, then the plugin will not execute any actions if one of the events has been cancelled by another plugin",
            "It is recommended to keep this at false, as it may otherwise cause unexpected behaviour",
            "One purpose of this config is to fix potential conflicts with anti cheats"
      }
   )
   public static boolean respect_event_cancellations = false;
   @f(
      bG = {
            "1.21.6+ only: Disables the locator bar for players within rounds",
            "Setting this to false does not enforce the locator bar. Other factors (e.g. the gamerule) may still disable it"
      }
   )
   public static boolean disable_locator_bar = true;
   @h(bP = "LOBBY")
   @f(bG = "The countdown time that should be set when using forcestart")
   public static int forcestart_time = 10;
   @f(
      bG = {
            "false: The force-start lobby item and the command \"/bw forcestart\" requires the minimum players count to be fulfilled",
            "true: The force-start lobby item and the command \"/bw forcestart\" may be used, even if they are the only ones in the arena"
      }
   )
   public static boolean forcestart_ignoreminplayers = false;
   @f(
      bG = {
            "This calculation is being used when the countdown in the lobby is starting.",
            "Changing this value to low is dangerous.",
            "Placeholder: {teams}, {teamplayers}"
      },
      bI = false
   )
   public static String lobby_countdownstart_calculation = "({teamplayers} + {teams}) * 10 + 1";
   @f(
      bG = {
            "How many seconds a player has to wait before before being sent back to the lobby after",
            "clicking the leave item. They can cancel the leave by clicking again in this time.",
            "Set to 0 to make it instant"
      }
   )
   public static int lobby_leaveitem_time = 0;
   @f(
      bG = {
            "Automatically shorten the countdown when the percentage of players in the arena is reached",
            "This feature is useful to reduce the wait time when there are enough players in the arena",
            "Set it to 101 to disable this feature"
      }
   )
   public static int auto_shorten_countdown_percent = 70;
   @f(
      bG = {
            "Related to \"auto-shorten-countdown-percent\"",
            "This is the time in seconds that the countdown will be shortened to when the percentage of players is reached"
      }
   )
   public static int auto_shorten_countdown_time = 15;
   @f(bG = "If true, particle animations will be played when a player joins or leaves an arenas lobby")
   public static boolean lobby_join_leave_particles = true;
   @f(
      bG = {
            "The expbar is being animated in case this config is enabled",
            "Animations include the remaining time slowly decreasing on the exp bar",
            "and the level displaying the amount of seconds left to start"
      }
   )
   public static boolean lobby_exbar_animation = true;
   @f(
      bG = {
            "Enables the 'lobby-printmapinfo-lines' functionality, through which players receive a chat message before the game starts",
            "Use 'lobby-printmapinfo-time' to specify at which countdown time it shall be sent"
      }
   )
   public static boolean lobby_printmapinfo_enabled = true;
   @f(
      bG = {
            "The lines which will be printed before the game begins",
            "'lobby-printmapinfo-enabled' must be set to true",
            "Placeholder: {arena}, {madeby}, {players}, {maxplayers}, {teams}, {teamsize}"
      }
   )
   public static List<String> lobby_printmapinfo_lines = new ArrayList<>();
   @f(bG = {"Specify the lobby countdown time at which the map info shall be printed", "'lobby-printmapinfo-enabled' must be set to true"})
   public static int lobby_printmapinfo_time = 0;
   @f(
      bG = {
            "These titles which will be displayed at the given second until the game ends",
            "Use \\n to utilize subtitles, example: \"my title!\\nmy subtitle!\"",
            "",
            "Placeholders: {arena}, {madeby}, {players}, {maxplayers}, {teams}, {teamsize}",
            "Special times:",
            " 0:   Round start",
            " -10: Countdown start",
            " -20: Countdown stop",
            " -30: Permanently shown if no countdown is running"
      }
   )
   public static Map<Integer, String> lobby_countdowntitles = FastUtil.newLinkedIntMap(var0 -> {
      var0.put(10, ChatColor.AQUA + "{arena}");
      var0.put(5, ChatColor.YELLOW + "⑤");
      var0.put(4, ChatColor.YELLOW + "④");
      var0.put(3, ChatColor.GOLD + "➂");
      var0.put(2, ChatColor.RED + "➁");
      var0.put(1, ChatColor.DARK_RED + "➀");
      var0.put(0, ChatColor.DARK_RED + "⓿");
   });
   @f(bG = "Define how fast titles appear and disappear, and how long they shall stay in ticks")
   public static int lobby_countdowntitles_fadein = 0;
   public static int lobby_countdowntitles_stay = 20;
   public static int lobby_countdowntitles_fadeout = 5;
   @f(bG = "If this config is enabled and if a player is changing than he will wear the dyed item 'lobby-team-onchange-wearcloth-material'")
   public static boolean lobby_team_onchange_wearcloth_enabled = true;
   @f(bG = {"The armor that the player will wear", "'lobby-team-onchange-wearcloth-enabled' has to be enabled for this"})
   public static List<ItemStack> lobby_team_onchange_wearcloth_materials = Collections.singletonList(XMaterial.LEATHER_CHESTPLATE.parseItem());
   @f(bG = "If the stats should be shown in the endlobby")
   public static boolean lobby_endstats_enabled = true;
   @f(bG = "If the time until the player is getting kicked should be shown in the endlobby")
   public static boolean endlobby_show_kick_time = true;
   @f(
      bG = {
            "How long the players should remain in the endlobby state until they get kicked out",
            "Making the value of this config is dangerous and can cause unexpected and unwanted problems"
      }
   )
   public static int endlobby_countdown_time = 90;
   @f(bG = "Whether or not players are able to fly in endlobby")
   public static boolean endlobby_flying = false;
   @f(
      bG = {
            "Setting this to true causes all remaining players and spectators to get teleported back to the lobby during the endlobby phase",
            "By this their inventory gets cleared up, spectators become visible again, etc.",
            "If set to false then the players and spectators are staying where they already are and don't get moved back",
            "This set to false can be useful when using the lobbybreak feature"
      }
   )
   public static boolean endlobby_tptolobby = true;
   @f(bG = {"If the lobby should get destroyed after the arena starts", "NOTE: If your lobby is outside of your arena, this config will have no effect"})
   public static boolean lobbybreak_enabled = false;
   @f(bG = {"The radius at which the blocks will get destroyed with the lobby point being at the middle", "'lobbybreak-enabled' has to be enabled for this"})
   public static int lobbybreak_radius = 15;
   @h(bP = "ARENA VOTING")
   @f(bG = "Set the maximum amount of arenas which should get voted")
   public static int arenavoting_maxarenas = 3;
   @h(bP = "AUTOMATED ARENA CLONING")
   @f(
      bG = {
            "This feature *automatically* creates duplicates of arenas, whereby there are always arenas available for one to join.",
            "After a cloned arena has gone through a match, it will be deleted and a new one is being generated. It is safe to disable this config later on, trashed worlds will be cleaned up automatically.",
            "",
            "It works with both REGION and WORLD arenas:",
            "- In case your arena is a WORLD, a new world is being temporarily created while the arena exists. This occurs with every cloned arena, meaning that you might experience a large increase in worlds count and RAM usage",
            "- If your arena is instead a REGION, all cloned match areas are being collected in a single world. There's an offset with each one, meaning that they won't collide with each other",
            "",
            "One thing regarding arena's lobby: It is recommended for them to be inside the match area, otherwise they won't be moved for cloned arenas.",
            "If the lobby is outside of the match area, players joining the same kind of arenas might see each other.",
            "In this case, it *might* make sense to enable \"tab-removenonplayers\" as the players from the other arenas won't be seen with that."
      }
   )
   public static boolean auto_cloning_enabled = false;
   @f(bG = "Define the names of the arenas that shall be excluded from auto cloning", bJ = true)
   public static Set<String> auto_cloning_excluded_arenas = FastUtil.newObjectSet(new String[]{"first-excluded-arena", "second-excluded-arena"});
   @f(bG = "Amount of cloned arenas that are waiting for players (arenas in LOBBY state) shall be provided for each arena")
   public static int auto_cloning_lobby_arenas_count = 1;
   @f(
      bG = {
            "Related to config \"auto-cloning_lobby-arenas-count\"",
            "Setting this to true results to new cloned arenas being provided once arenas in LOBBY state are full"
      }
   )
   public static boolean auto_cloning_lobby_arenas_exclude_full = false;
   @f(
      bG = {
            "Which modes (players per team) shall be provided for an arena type",
            "Basically, you may auto assign certain players per team for cloned arenas",
            "If a mode is not specified for an arena, that arena will only be cloned to the same player count",
            "It only makes sense to have the same amount or less modes as specified within the \"auto-cloning-lobby-arenas-count\" config",
            "",
            "Left side: Arena picker (see https://s.marcely.de/mbww15). Define the arenas for which the modes apply to",
            "Right side: The modes that shall be provided for the given arenas"
      },
      bI = false
   )
   public static Map<String, List<Integer>> auto_clone_mode_types = new HashMap<String, List<Integer>>() {
      {
         this.put("[teams=8]", Arrays.asList(1, 2));
         this.put("[teams=4]", Arrays.asList(3, 4));
      }
   };
   @f(bG = {"Amount of clones of an arena that may exist during the same time", "Use -1 to not have any limit"})
   public static int auto_cloning_max_per_arena = -1;
   @f(
      bG = {
            "The prefix which the newly created worlds shall have",
            "It is not recommended to change this after auto-cloning has been enabled. Or better yet, keep this config as it is",
            "It is very important that you understand that these worlds are being deleted automatically and that you may lose something when acting careless"
      },
      bI = false
   )
   public static String auto_cloning_world_prefix = "MBedwars-autoclone-";
   @h(bP = "BED")
   @f(bG = "If this config is enabled, players can destroy the bed of their team")
   public static boolean ownbed_destroyable = false;
   @f(bG = "Set the block that should be destroyed in a round")
   public static PersistentBlockData bed_block = PersistentBlockData.fromMaterial(XMaterial.WHITE_BED.get());
   @f(bG = "The plugin will automatically dye the beds to the corresponding team's color when enabled")
   public static boolean bed_block_dye = true;
   @f(bG = "The itemspawner that'll be dropped when a player is destroying a bed", bI = false)
   public static String bed_drops_type = "gold";
   @f(
      bG = "The amount of the materials that will be dropped once a player destroyed a bed (it'll take the material of the spawner by the config 'bed-drops-type')"
   )
   public static int bed_drops_amount = 4;
   @f(bG = "If it's possible to break the bed with TNT or other kinds of explosions (like a fireball, TNT Sheep etc.)")
   public static boolean bed_destroyableby_tnt = true;
   @f(
      bG = {
            "Enabling this config will it make so that players will not be able to break beds by hand",
            "They then MUST use TNT or something that causes an explosion (like a fireball) to break it",
            "Make sure \"bed-destroyableby-tnt\" is set to true, otherwise this config won't have any effect"
      }
   )
   public static boolean bed_onlydestroyablewith_tnt = false;
   @f(bG = "Enabling this config will spawn a hologram above every living bed with a message of the configs below")
   public static boolean bed_hologram_enabled = true;
   @f(
      bG = {
            "The message which is being displayed as a hologram above the bed",
            "\"bed-hologram-enabled\" has to be enabled for this!",
            "Placeholders: {teamcolor}, {team}, {heart}"
      }
   )
   public static String bed_hologram_message_alive = "{teamcolor}{team}";
   @f
   public static String bed_hologram_message_enemy = "{teamcolor}{team}";
   @f(
      bG = {
            "Disabling this will cause that the player won't be able to interact with the bed block which you've placed during set-up",
            "This will cause the 'You can only sleep at night' message to not appear"
      }
   )
   public static boolean bed_interactable = false;
   @h(bP = "SPAWNERS")
   @f(bG = "If this config is enabled, iron and gold will make particles once they spawn")
   public static boolean itemspawner_effect = true;
   @f(bG = "If this config is enabled, iron and gold will make a sound when they spawn")
   public static boolean itemspawner_sound = true;
   @f(
      bG = {
            "If this config is enabled, all itemspawners will automatically center in the block you place them in.",
            "Set this to false if you want to be able to set an exact position."
      }
   )
   public static boolean itemspawner_auto_center = true;
   @f(bG = "The height of the item spawner holograms")
   public static float spawnerhologram_height = 0.5F;
   @f(bG = "The animation speed of the item spawner holograms")
   public static int spawnerhologram_speed = 5;
   @f(
      bG = {
            "Enabling this will cause the holograms of the spawners that are located within the players base to get hidden",
            "Use the config \"upgrade-spawnsize\" to specify the radius of the team spawn"
      }
   )
   public static boolean spawnerhologram_hide_playerbase = false;
   @f(
      bG = {
            "\"Smart Item Sharing\" is a system that causes dropped items to be shared between players equally",
            "The vanilla minecraft system works by preferring one player while others don't obtain anything",
            "This only works with items that itemspawners drop"
      }
   )
   public static boolean smart_item_sharing_enabled = true;
   @h(bP = "STATISTICS")
   @f(bG = "Display their statistics when they're writing /stats while they're inside an arena")
   public static boolean allowcommand_stats = true;
   @f(bG = "Addition to \"allowcommand-stats\": Allow them to do that even when they're not in an arena")
   public static boolean allowcommand_stats_global = false;
   @f(bG = "The statistic which the ranking order will be calculated by")
   public static PlayerStatSet ranking_sortation = (PlayerStatSet)Registry.PLAYER_STAT_SET.get("bedwars:wl").get();
   @f(
      bG = {
            "How frequently (in minutes) the rank of the player shall be calculated",
            "Setting this to -1 will also completely disable the automatic calculation. You must use /bw tools recalcstats instead to update them"
      }
   )
   public static int recalculate_ranking_auto_period = 15;
   @f(bG = {"How should the playing time be displayed", "Placeholders: {days}, {hours}, {minutes}, {seconds}. Will take them from the configs below"})
   public static String display_counting_time = "{days} {hours} {minutes} {seconds}";
   @f(bG = "What it should insert for placeholders in \"display-counting-time\"")
   public static String display_counting_time_entry_days = "{value}d";
   @f
   public static String display_counting_time_entry_hours = "{value}h";
   @f
   public static String display_counting_time_entry_minutes = "{value}m";
   @f
   public static String display_counting_time_entry_seconds = "{value}s";
   @f(bG = "If true, we will only insert the \"display-counting-time-entry-*\" placeholders when they're not equal to 0")
   public static boolean display_counting_time_entry_only_nonnull = true;
   @f(
      bG = {
            "Used to enable a system that prevents player from repeatedly obtaining stats by abusing the system",
            "This includes playing a 1v1 with an alt and to make him leave immediately (whereby your main gets a win counted)",
            "Additionally, it stops counting kills for players likely to using multiple accounts to artificially boost their kills count"
      }
   )
   public static boolean stats_antiabuse_enabled = true;
   @f(
      bG = {
            "See \"stats-antiabuse-enabled\" to enable this feature and what it is about",
            "With the ones in the following in particular, stats don't get counted if the past x rounds were won within y minutes"
      }
   )
   public static double stats_antiabuse_count_round_min_duration = 5.0;
   @f
   public static int stats_antiabuse_count_wins_count = 2;
   @f(
      bG = {
            "See \"stats-antiabuse-enabled\" to enable this feature and what it is about",
            "With the ones in the following in particular, stats don't get counted if a player's past x kills occurred against the same team within y minutes"
      }
   )
   public static double stats_antiabuse_count_kills_min_duration = 1.0;
   @f
   public static int stats_antiabuse_count_kills_count = 3;
   @h(bP = "BLOCK BREAK/PLACE")
   @f(
      bG = {
            "What should happen with weird/unusual block drops",
            "(like web that drops string or ender chests that drop obsidian)",
            "Possible options:",
            " - KEEP = Don't change the drops",
            " - REPLACE_WITH_BLOCK_MATERIAL = Replace the drops with the broken block",
            " - REMOVE = Remove the drops completely, so that they drop nothing at all"
      }
   )
   public static UnusualBlockDropsHandling unusual_blockdrops_handling = UnusualBlockDropsHandling.REPLACE_WITH_BLOCK_MATERIAL;
   @f(
      bG = {
            "Setting this to false cancels block spreading, this includes e.g.:",
            "- Fire spreading / Fire breaking blocks. It does not prevent fire from existing in the first place",
            "- Mushrooms spreading"
      }
   )
   public static boolean block_spreading_enabled = false;
   @f(
      bG = {
            "Setting this to false cancels block forming, this includes e.g.:",
            "- Snow forming due to a snow storm (this may even happen even if no-rain is enabled)",
            "- Ice forming in a snowy Biome like Taiga or Tundra",
            "- Obsidian / Cobblestone forming due to contact with water",
            "- Concrete forming due to mixing of concrete powder and water"
      }
   )
   public static boolean block_forming_enabled = false;
   @f(bG = "If this config is enabled, leaves will not decay inside arenas")
   public static boolean prevent_leaves_decay = true;
   @f(bG = "If this config is disabled, the configs which start with 'notbuildableradius-' won't work")
   public static boolean notbuildableradius_enabled = false;
   @f(bG = "The radius in which players aren't to place/break blocks around shops and upgrade shops (0 = disable)")
   public static int notbuildableradius_dealers = 3;
   @f(bG = "The radius in which players aren't to place/break blocks at team spawnpoints (0 = disable)")
   public static int notbuildableradius_teamspawn = 3;
   @f(bG = "The radius in which players aren't to place/break blocks at itemspawners (0 = disable)")
   public static int notbuildableradius_itemspawner = 3;
   @f(bG = "Prevents water from flowing into the notbuildableradius")
   public static boolean notbuildableradius_permit_block_liquidflow = true;
   @f(bG = "If this config is enabled, and a player is buying for example wool, the wool will be dyed to his team-color")
   public static boolean dye_block = true;
   @f(bG = {"If enabled, blocks will be redyed to a teams color when they are picked up.", "Note: This has no effect if \"dye-block\" is disabled."})
   public static boolean redye_blocks_onpickup = true;
   @f(
      bG = {
            "By default (this config set to true), only specific block materials are placeable. This includes the ones available in the shop.",
            "You may add your own ones to the whitelist using the \"placeableblock-whitelist\" config.",
            "However, you can completely disable the whitelist by setting this config to false. By this all materials become breakable & placeable.",
            "Keep in mind that non-material related configs, such as \"destroyblock-builtbyplayers\", can still have an effect on limiting the blocks that are breakable."
      }
   )
   public static boolean placeableblock_whitelist_enabled = true;
   @f(
      bG = {
            "In this config you're able to add blocks that players can place",
            "Purchasable blocks are automatically in this list",
            "Example: placeableblock-whitelist: wood, dark_oak_door, cake"
      },
      bM = true
   )
   public static Set<Material> placeableblock_whitelist = EnumSet.noneOf(Material.class);
   @f(bG = "If this config is disabled, players can't trample on wheat anymore")
   public static boolean destroyable_farmland = true;
   @f(bG = "Players will be able to extinguish fire by left clicking on it")
   public static boolean destroyable_fire = true;
   @f(
      bG = {
            "This config will cause players to only be able to destroy blocks which have been placed by other players in the arena.",
            "By which it's not possible to break the arena."
      }
   )
   public static boolean destroyblock_builtbyplayers = true;
   @f(
      bG = {
            "Whether hanging entities (like paintings, item frames, leashes, etc.) are interactable and breakable",
            "See https://hub.spigotmc.org/javadocs/spigot/org/bukkit/entity/Hanging.html \"All Known Subinterfaces\" for what counts as hanging"
      }
   )
   public static boolean hanging_interactable = false;
   @f(
      bG = {
            "If this config is enabled, floor foliage (flowers, grass, saplings, ...) won't get in the way of players (during pvp)",
            "This means that restrictions for destruction of foliage will be lifted and they won't drop anything"
      }
   )
   public static boolean floor_foliage_simplified_destruction = true;
   @h(bP = "EXPLOSIVES")
   @f(bG = "TNT will get ignited automatically on place")
   public static boolean tnt_autoignite = true;
   @f(
      bG = {
            "The time in seconds until the auto-ignited TNT explodes",
            "It's not recommended to modify the value too much as it might break the animation",
            "Requires tnt-autoignite to be enabled"
      }
   )
   public static float tnt_fuse_time = 3.0F;
   @f(bG = {"The yield/size of the explosion that the auto-ignited TNT will cause", "Requires tnt-autoignite to be enabled"})
   public static float tnt_yield = 4.0F;
   @f(bG = "Explosions won't break any blocks if this config is disabled")
   public static boolean explosion_canbreakblocks = true;
   @f(
      bG = {
            "If this config is enabled then explosions will only break blocks placed by players",
            "\"explosion-canbreakblocks\" should be true, otherwise this config won't have any effect (since no blocks would be broken at all)"
      }
   )
   public static boolean explosion_canbreakblocks_breakby_player = true;
   @f(
      bG = {
            "Explosions (from TNT, fireballs etc) won't ever destroy blocks listed here",
            "\"explosion-canbreakblocks\" should be true, otherwise this config won't have any effect (since no blocks would be broken at all)"
      },
      bM = true
   )
   public static Set<Material> explosion_blocks_blacklist = Collections.emptySet();
   @f(bG = "Entities that will not take damage from explosions")
   public static Set<EntityType> explosion_entities_blacklist = Collections.singleton(EntityType.ITEM_FRAME);
   @f(
      bG = {
            "Increasing this value will increase how far the player will get pushed away from explosives such as TNT, but excluding fireballs",
            "It works by multiplying the velocity at the given axis with the value configured below",
            "You may configure the knockback for the xz-axis and the y-axis",
            "0 = No knockback | 1 = Default | 2 = Knockback 2x greater | 3.5 = Knockback 3.5x greater | ..."
      }
   )
   public static float explosive_multiplier_knockback_y = 0.9F;
   @f
   public static float explosive_multiplier_knockback_xz = 1.2F;
   @f(bG = {"This amount is being added to the velocity at the y axis before it is being multiplied with the values above", "0 is the default vanilla value"})
   public static float explosive_add_knockback_y = 0.8F;
   @f(bG = "The velocity at the given axis are being limited to the value configured below")
   public static float explosive_max_knockback_y = 2.0F;
   public static float explosive_max_knockback_xz = 10.0F;
   @f(bG = "Increasing this value will increase the amount of the damage players will get from explosives such as tnt")
   public static float explosive_multiplier_damage = 0.1F;
   @f(
      bG = {
            "Increasing this value will increase how far the player will get pushed away from a fireball",
            "It works by multiplying the velocity at the given axis with the value configured below",
            "You may configure the knockback for the xz-axis and the y-axis",
            "0 = No knockback | 1 = Vanilla | 2 = Knockback 2x greater | 3.5 = Knockback 3.5x greater | ..."
      }
   )
   public static float fireball_multiplier_knockback_y = 0.9F;
   @f
   public static float fireball_multiplier_knockback_xz = 1.2F;
   @f(bG = {"This amount is being added to the velocity at the y axis before it is being multiplied with the values above", "0 is the default vanilla value"})
   public static float fireball_add_knockback_y = 0.8F;
   @f(bG = "The velocity at the given axis are being limited to the value configured below", bH = "fireball_max_knokback_y")
   public static float fireball_max_knockback_y = 2.0F;
   @f
   public static float fireball_max_knokback_xz = 10.0F;
   @f(
      bG = {
            "Specify a custom knockback multiplier dealt to enemies at all xyz-axis",
            "The fireball_*_knockback_* configs from above are only applied if the shooter hits himself (fireball jumping)",
            "If you want to have enemies and shooters to have the same knockback, set this to 0.0"
      }
   )
   public static float fireball_multiplier_knockback_enemy = 1.3F;
   @f(bG = {"The multiplied amount of damage the shooter will take when he hits himself with the fireball he shot", "1 = vanilla, 0 = none, 2 = 2x damage"})
   public static float fireball_multiplier_damage = 0.1F;
   @f(bG = {"The multiplied amount of damage enemies will receive when hit by a fireball", "1 = vanilla, 0 = none, 2 = 2x damage"})
   public static float fireball_multiplier_damage_enemies = 0.3F;
   @f(bG = "Configure whether or not the fireball shall fly straight")
   public static boolean fireball_fly_straight = true;
   @f(bG = {"This config defines the fly speed of a fireball", "Setting this config too low can cause an error. Default is 1.0"})
   public static double fireball_fly_speed = 2.0;
   @f(
      bG = {
            "If this config is enabled, the fireball is gonna fly at a constant speed",
            "With this disabled, the fireball will accelerate over time as how it is in vanilla"
      }
   )
   public static boolean fireball_fly_speed_constant = true;
   @f(bG = "The yield/size of the explosion that the fireball will cause")
   public static float fireball_yield = 3.5F;
   @f(
      bG = {
            "If set to true, players using the fireball while in air and looking down will cause the fireball to ignite immediately",
            "With that, they may basically perform double jumps"
      }
   )
   public static boolean fireball_air_jump = false;
   @f(bG = {"The amount of ticks after usage until the fireball ignites", "This config is only relevant when \"fireball-air-jump\" is enabled"})
   public static int fireball_air_jump_ticks = 3;
   @f(
      bG = {
            "Affects configs: explosion-blocks-blacklist, tnt-canbreakblocks-breakby-player",
            "Setting this to true will allow only affected blocks to be destroyed by explosions (fireball, tnt), and not blocks covered by blast-proof blocks",
            "Illustration: [D][O]  X",
            "X is the explosion, [D] is a regular block and [O] is blast-proof. There is a chance [D] will be destroyed when this config set to false",
            "This config requires additional complex math and may cause lag"
      }
   )
   public static boolean explosion_raycheck = true;
   @f(bG = "If this config is enabled, the explosives (TNT, Fireball etc.) will destroy nearby items")
   public static boolean explosion_destroys_items = false;
   @h(bP = "DEATH")
   @f(bG = "If this config is enabled, particles will be created at the location a player dies")
   public static boolean particles_ondeath = true;
   @f(
      bG = {
            "Tries to not to display the \"You died!\" screen when enabled",
            "Enhanced support for 1.15+: Screen will be skipped altogether",
            "There is a super short flicker on 1.14 and older due to technical limitations"
      }
   )
   public static boolean death_skipscreen = true;
   @f(bG = "Players will enter the spectator mode for a short time when they die")
   public static boolean death_spectate_enabled = true;
   @f(bG = "Whether or not players should stay where they are when they die to spectate, or go to the spectator spawn point")
   public static boolean death_spectate_at_death_location = true;
   @f(bG = {"Addition to the \"death-spectate-enabled\" config:", "Configure how long the player shall stay as a spectator"})
   public static int death_spectate_time = 5;
   @f(bG = "Will display the \"respawn in\" message as a title and not above the hotbar")
   public static boolean death_spectate_respawnmsg_astitle = true;
   @f(
      bG = {
            "Define the amount of seconds respawn players won't be able to take damage from enemies after respawning",
            "In case the respawned player attempts to attack, the respawn protection will be removed immediately",
            "0 or less disables the respawn protection"
      }
   )
   public static int respawn_protection = 0;
   @f(bG = "When enabled: Players will instantly die when they touch water")
   public static boolean diein_water = false;
   @f(
      bG = {
            "Define what method should be used to determine when a player shall be auto-killed when he is falling out of the arena",
            "Possible options are:",
            "- DISABLED: He will slowly earn damage as known from vanilla",
            "- BOTTOM_ARENA_BORDER: The player will die when he reaches the bottom of the arena",
            "- VOID: The player will die when he obtains void damage (-70 blocks below world end)",
            "- Y_LEVEL: The player will die when he reaches a certain y level (see config \"diein-boundary-y-level\")"
      }
   )
   public static VoidKillMode diein_boundary_method = VoidKillMode.BOTTOM_ARENA_BORDER;
   @f(bG = {"The y level at which a player will die", "This config is only relevant when \"diein-boundary-method\" is set to Y_LEVEL"})
   public static int diein_boundary_y_level = 0;
   @f(
      bG = {
            "No items and exp will be dropped in case a player dies during a match",
            "Note: This config has no effect in case \"drop-only-itemspawner\" is active"
      }
   )
   public static boolean no_drops = true;
   @f(
      bG = {
            "Players will only drop the spawner items that they were previously carrying",
            "Experience will be dropped as well, in case he has any",
            "This config has a greater priority than the \"no-drops\" config"
      }
   )
   public static boolean drop_only_itemspawner = true;
   @f(bG = {"Killers will automatically pick up the drops of their victims when enabled", "If there is no killer, no items and exp will drop at all"})
   public static boolean drops_killer_auto_pickup = false;
   @f(
      bG = {
            "If a player dies in the void shortly after their bed is destroyed, their death is rewarded as a kill to the bed destroyer",
            "The time is defined by the config \"rage-quit-auto-detect\""
      },
      bH = "reward_void_deaths_to_bed_destroyer"
   )
   public static boolean reward_recent_deaths_to_bed_destroyer = true;
   @f(
      bG = {
            "If a player leaves to try and prevent a damager from getting a kill, the damager will get the kill anyway",
            "This config will also detect if a player leaves after a bed is destroyed, and rewards the kill to the bed destroyer"
      }
   )
   public static boolean rage_quit_auto_detect = true;
   @f(
      bG = {
            "The time in seconds after getting damaged / his bed destroyed in which a player is considered to have rage quit, in case he leaves",
            "This config is only relevant when \"rage-quit-auto-detect\" is enabled"
      }
   )
   public static long rage_quit_auto_detect_max_time = 15L;
   @h(bP = "DEATH MESSAGE")
   @f(bG = "It'll completely remove the deathmessage. Any other 'deathmessage-*' won't have any affect if enabled!")
   public static boolean deathmessage_remove = false;
   @f(bG = "If this config is enabled, death-messages by playing players won't be visible for players who aren't playing")
   public static boolean deathmessage_private = true;
   @f(bG = "If this config is enabled, death-messages will be changed")
   public static boolean deathmessage_custom_enabled = true;
   @f(
      bG = {
            "How the custom deathmessages has to look like",
            "Placeholder: {player}, {killer}, {team}, {teamcolor}, {killerteam}, {killerteamcolor}, {heartpercent} (0-100), {heartvisibleamount} (0-10), {heartamount} (0-20)"
      }
   )
   public static List<String> deathmessage_custom_killed = new ArrayList<>(
      Arrays.asList(ChatColor.AQUA + "%DeathMessage_Killed_1%", ChatColor.AQUA + "%DeathMessage_Killed_2%", ChatColor.AQUA + "%DeathMessage_Killed_3%")
   );
   @f(bG = "Placeholder for any of these: {player}, {team}, {teamcolor}")
   public static List<String> deathmessage_custom_void = new ArrayList<>(
      Arrays.asList(ChatColor.AQUA + "%DeathMessage_Void_1%", ChatColor.AQUA + "%DeathMessage_Void_2%")
   );
   @f
   public static List<String> deathmessage_custom_explosion = new ArrayList<>(
      Arrays.asList(ChatColor.AQUA + "%DeathMessage_Explosion_1%", ChatColor.AQUA + "%DeathMessage_Explosion_2%")
   );
   @f
   public static List<String> deathmessage_custom_fall = new ArrayList<>(
      Arrays.asList(ChatColor.AQUA + "%DeathMessage_Fall_1%", ChatColor.AQUA + "%DeathMessage_Fall_2%")
   );
   @f
   public static List<String> deathmessage_custom_fire = new ArrayList<>(
      Arrays.asList(ChatColor.AQUA + "%DeathMessage_Fire_1%", ChatColor.AQUA + "%DeathMessage_Fire_2%")
   );
   @f
   public static List<String> deathmessage_custom_default = new ArrayList<>(Collections.singletonList(ChatColor.AQUA + "%DeathMessage_Default_1%"));
   @h(bP = "PRIZE")
   @f(bG = "If this config is enabled prizes will be given to the winners & losers")
   public static boolean prize_enabled = false;
   @f(
      bG = {
            "The command that'll be executed for every player who wins a round",
            "Uses also vault to identify if he earned money and will send him a message with the amount",
            "Arguments: {name}, {uuid}"
      },
      bI = false
   )
   public static List<String> prize_commands = Collections.singletonList("eco give {name} 15");
   @f(bG = {"The command that'll be executed for every player who loses a round", "Arguments: {name}, {uuid}"}, bI = false)
   public static List<String> prize_loser_commands = Collections.singletonList("eco give {name} 5");
   @h(bP = "PERFORMANCE")
   @f(
      bG = {
            "This config essentially allows you to regulate how often you want stuff to get updated",
            "It has slight effect on gameplay, thus at least \"Normal\" is recommended for the best experience",
            "",
            "Options:",
            " - Very_Low: Animations will look worse but performance will be better",
            " - Low",
            " - Normal: Looking good and not having to sacrifice too much performance",
            " - High",
            " - Ultra: Animations will look great but might decrease performance",
            "",
            "Things it's affecting:",
            " - Animation fluency of itemspawner holograms",
            " - Animation fluency of expbar in lobby",
            " - Frequency of border getting updated/displayed",
            " - Frequency of upgrade's base effects getting updated",
            " - Frequency of enemies getting checked for entering traps"
      }
   )
   public static PerformanceLevel performance = PerformanceLevel.DEFAULT;
   @f(
      bG = {
            "Change the regeneration speed of an arena",
            "Only works for arenas who have region as the regeneration type",
            "The value basically defines the percentage of a tick that'll be used to process it",
            "100% will consume the whole tick and by that cause lags. 1% won't cause any lag, but it'll take way longer for it to finish"
      }
   )
   public static double regeneration_speed_percentage = 15.0;
   @f(
      bG = {
            "How many arenas can get regenerated at the same time",
            "The arena is getting added to a queue when the configured amount gets reached",
            "World arenas always get regenerated at once to avoid the server from freezing -> this config only has effect on region arenas"
      }
   )
   public static int regeneration_amount_at_the_same_time = 2;
   @f(
      bG = {
            "Use a more optimized regenerator for region arenas",
            "With this, we have noticed an ~40x improvement in the regeneration speed for larger arenas",
            "Note that it will still use the legacy way for older stored region files. You will be warned in the console in that case"
      }
   )
   public static boolean regeneration_region_efficient = true;
   @f(
      bG = {
            "Also store and regenerate biomes for region arenas (1.15+ only)",
            "!! Regeneration time increases by 30 times with this enabled!",
            "Note that you must save the blocks again after you enabled this (/mbedwars arena saveblocks <arena>)",
            "You may use \"/mbedwars arena saveblocks *\" (keep the star) to execute this automatically for all of your arenas",
            "Also note that you must save the blocks again after you disabled this, otherwise you won't notice a difference for the arenas with biomes included"
      }
   )
   public static boolean regeneration_region_store_biomes = false;
   @f(
      bG = {
            "[Experimental] Cloned worlds usually their auto-save disabled for improved performance",
            "On modern paper this may cause memory leaks due to their chunk system rewrite (called Sunrise)",
            "With 1.19 - 1.21.3, auto-save is always enabled to avoid such memory leaks",
            "With 1.21.4+, this config attempts to disable auto-save again by applying hacks to fix the memory leaks",
            "Keep this config set to true if you are OK with helping us out in case memory leaks occur",
            "If you just want to have a stable server, set this to false"
      }
   )
   public static boolean regeneration_disable_autosave_modern_paper = false;
   @f(
      bG = {
            "Will store & regenerate worlds using SlimeWorldManager or PolarSpigot when enabled.",
            "SlimeWorldManager does not have to be faster than our format. You might want to test between region, world and swm and check what fits you the best.",
            "Only works for arenas whose type is \"world\". You can check whether or not an arena is using the format using \"/bw arena info <arena name>\".",
            "Make sure that the world is already loaded by SWM, otherwise the plugin will keep it in our format.",
            "Furthermore, disabling SlimeWorldManager causes arenas that currently are in use of the format to break.",
            "To migrate to or from the format use \"/bw arena saveblocks <arena name>\". Make sure that your arena is clean, you might want to run \"/bw arena regenerate <arena name>\" beforehand."
      }
   )
   public static boolean slimeworldmanager_enabled = true;
   @f(bG = "A border at the corner of region arenas will be displayed if this config is enabled")
   public static boolean border = true;
   @f(
      bG = {
            "Define whether you want to use an alternative border renderer that uses a lot less traffic",
            "The disadvantage is that it won't look as pretty",
            "\"border\" must be set to true for this to function in the first place"
      }
   )
   public static boolean border_efficent_alternative = false;
   @h(bP = "INGAME/ROUND TIMER")
   @f(bG = "If this config is enabled then an arena will automatically stop after a countdown has stopped")
   public static boolean timer_enabled = true;
   @f(bG = "The amount of time until an arena will end by itself (in seconds)")
   public static int timer = 1800;
   @h(bP = "SPECTATING")
   @f(bG = "If this config is enabled, people who aren't playing can spectate a running game")
   public static boolean spectating = true;
   @f(bG = "Dead players will automatically enter the spectator mode if this config is enabled")
   public static boolean spectator_autojoin = true;
   @f(
      bG = {
            "The types of speed that the player can choose with the ChangeSpeed item",
            "Each type should be build like this: <name>:<speed>",
            "The default speed is 1, the max value is 10"
      }
   )
   public static List<de.marcely.bedwars.gui.item.handler.ChangeSpeedItemHandler.SpeedLevel> spectator_changespeed_types = new ArrayList<>(
      Arrays.asList(
         new de.marcely.bedwars.gui.item.handler.ChangeSpeedItemHandler.SpeedLevel(ChatColor.DARK_GREEN + "1", 1.0F),
         new de.marcely.bedwars.gui.item.handler.ChangeSpeedItemHandler.SpeedLevel(ChatColor.GREEN + "2", 1.5F),
         new de.marcely.bedwars.gui.item.handler.ChangeSpeedItemHandler.SpeedLevel(ChatColor.GOLD + "3", 2.0F),
         new de.marcely.bedwars.gui.item.handler.ChangeSpeedItemHandler.SpeedLevel(ChatColor.RED + "4", 2.5F),
         new de.marcely.bedwars.gui.item.handler.ChangeSpeedItemHandler.SpeedLevel(ChatColor.DARK_RED + "5", 3.0F)
      )
   );
   @f(bG = "If this config is disabled, players will not see the teleporter GUI when they are in death spectate")
   public static boolean spectator_tp_gui_visible_on_death_spectate = true;
   @f(bG = "If spectators should have the night vision effect")
   public static boolean spectator_nightvision = false;
   @f(bG = "With this config enabled, spectators may right click ingame players/entities to spectate within their POV")
   public static boolean spectator_permit_other_player_view = true;
   @f(
      bG = {
            "If this config is enabled, spectators may not surpass the arena's border",
            "This only has an effect for region arenas. Even with this disabled, they will be restricted by the world's min and max height to avoid complications",
            "Generally, you don't want to disable this, unless you are certain there is only a single arena in the world and otherwise its all void"
      }
   )
   public static boolean spectator_restricted_by_border = true;
   @h(bP = "SPECIAL ITEMS")
   @f(
      bG = {
            "If this config is enabled, players won't be able to buy special items, unless they're allowed to buy them.",
            "The permission for each special item is: mbedwars.specialitem.<special item id>",
            "List of IDs: https://s.marcely.de/mbww3"
      }
   )
   public static boolean specialitem_requiredpermission = false;
   @f(bG = "The material of the item for each special item")
   public static ItemStack teleporter_item = XMaterial.GUNPOWDER.parseItem();
   @f
   public static ItemStack minishop_item = XMaterial.VILLAGER_SPAWN_EGG.parseItem();
   @f
   public static ItemStack rescueplatform_item = new ItemStack(Material.SLIME_BLOCK);
   @f
   public static ItemStack tntsheep_item = XMaterial.SHEEP_SPAWN_EGG.parseItem();
   @f
   public static ItemStack magneticshoes_item = XMaterial.CHAINMAIL_BOOTS.parseItem();
   @f
   public static ItemStack trap_item = XMaterial.STONE_PRESSURE_PLATE.parseItem();
   @f
   public static ItemStack bridge_item = XMaterial.LAPIS_LAZULI.parseItem();
   @f
   public static ItemStack guarddog_item = XMaterial.WOLF_SPAWN_EGG.parseItem();
   @f
   public static ItemStack fireball_item = XMaterial.FIRE_CHARGE.parseItem();
   @f
   public static ItemStack magic_milk_item = XMaterial.MILK_BUCKET.parseItem();
   @f(bG = "If this config is enabled, players will have to wait a few seconds until they will be teleported")
   public static boolean teleporter_countdown_enabled = true;
   @f(bG = "The time the player will have to wait until he will be teleported (in seconds)")
   public static int teleporter_countdown = 5;
   @f(bG = "The speed of the MiniShop")
   public static double minishop_speed = 0.2;
   @f(bG = "The time in seconds until the MiniShop will disappear")
   public static int minishop_existence_time = 20;
   @f(bG = "The width of the rescue platform")
   public static int rescueplatform_width = 2;
   @f(bG = "The material that will be placed when using the rescue platform")
   public static PersistentBlockData rescueplatform_material = PersistentBlockData.fromMaterial(Material.SLIME_BLOCK);
   @f(bG = "If players should take damage when landing on the rescue platform")
   public static boolean rescueplatform_nodamage = true;
   @f(bG = "If the rescue platform should get destroyed automatically after a specified time")
   public static boolean rescueplatform_autobreak_enabled = false;
   @f(bG = "The time in seconds when the rescue platform should get destroyed")
   public static int rescueplatform_autobreak_time = 10;
   @f(
      bG = {
            "The difference in the y-coordinate between the player and the spawning rescue platform",
            "It's recommended to have it at least at -2, otherwise it's likely that the player won't reach it"
      }
   )
   public static int rescueplatform_y_difference = -2;
   @f(bG = "The speed of the TNT Sheep")
   public static double tntsheep_speed = 0.33;
   @f(bG = "Adjusts the damage dealt by a TNT Sheep")
   public static float tntsheep_damage_multiplier = 1.0F;
   @f(
      bG = {"The time in seconds until the TNT on the TNT sheep explodes", "It's not recommended to modify the value too much as it might break the animation"}
   )
   public static float tntsheep_fuse_time = 5.0F;
   @f(bG = "The maximum length of the bridge")
   public static int bridge_maxlength = 16;
   @f(
      bG = {
            "Whether or not the player actually needs \"bridge-material\" in his inventory to build a bridge",
            "Setting this to false will also cause them to not be taken from the inventory"
      }
   )
   public static boolean bridge_needsmaterials = true;
   @f(bG = {"The material that will be placed", "It'll also take this block from the players' inventory when \"bridge-needsmaterials\" is enabled"})
   public static PersistentBlockData bridge_material = PersistentBlockData.fromMaterial(XMaterial.WHITE_TERRACOTTA.get());
   @f(bG = "The time (in seconds) a player has to wait until he can use the tracker again (0 = instantly)")
   public static double tracker_delay = 10.0;
   @f(
      bG = {
            "Specify here which potion effects the player shall gain after stepping on an enemy trap",
            "Usage: <potion effect name>:<duration in ticks (20 ticks = 1 sec):<level>"
      }
   )
   public static List<PotionEffect> effects_given_on_trap_trigger = Arrays.asList(
      new PotionEffect(PotionEffectType.SLOW, 160, 2), new PotionEffect(PotionEffectType.BLINDNESS, 80, 1)
   );
   @f(bG = "Wether traps are resistant to explosions or not")
   public static boolean traps_resistant_to_explosions = false;
   @f(bG = {"The entitytype of the guarddog", "Full list of types: https://hub.spigotmc.org/javadocs/spigot/org/bukkit/entity/EntityType.html"})
   public static EntityType guarddog_type = EntityType.WOLF;
   @f(bG = "The amount of health with which the guarddog will spawn")
   public static int guarddog_health = 20;
   @f(bG = "If this is true, guard dogs will remain around it's team's bed to fight off enemies")
   public static boolean guarddog_stay_at_base = true;
   @f(bG = "If this is true, guard dogs won't take damage from teammates")
   public static boolean guarddog_prevent_team_damage = true;
   @f(bG = "Can be used to increase, or decrease the damage dealt by guard dogs")
   public static double guarddog_damage_multiplier = 1.0;
   @f(bG = "How many seconds a guard dog will live for. Set to -1 to make them live forever (until killed by a player).")
   public static int guarddog_alive_duration = -1;
   @f(bG = {"The text displayed over a guard dog's head when a player looks at them", "Placeholders: {team-color} {team} {seconds-lived} {seconds-left}"})
   public static String guarddog_display_name = "";
   @f(bG = "Set how long magic milk lasts")
   public static long magic_milk_duration = 25L;
   @h(bP = "GUIS")
   @f(bG = "The material of each team in the select team gui")
   public static ItemStack gui_selectteam_teammaterial = XMaterial.WHITE_WOOL.parseItem();
   @f(bG = "The order in which teams will display on the team select GUI")
   public static List<Team> gui_selectteam_sortation = new ArrayList<>();
   @f(
      bG = {
            "The lore lines of each team material in the select team gui",
            "Placeholders: {eachplayer}, {players}, {allplayers}, {maxplayers}, {teams}, {maxplayersperteam}"
      }
   )
   public static List<String> gui_selectteam_teammaterial_lore = Arrays.asList(ChatColor.GRAY + "%Members%:", "{eachplayer}");
   @f(bG = "Same as the \"gui-selectteam-teammaterial-lore\" config, only that this one is being disabled when there are no members in the team")
   public static List<String> gui_selectteam_teammaterial_lore_empty = Arrays.asList(ChatColor.GRAY + "%No_Members%");
   @f(
      bG = {
            "The {eachplayer} placeholder for the config gui-selectteam-teammaterial-lore",
            "Adds new lines between the original line that included the {eachplayer} placeholder for each member of the team",
            "Placeholders: {name}"
      }
   )
   public static String gui_selectteam_teammaterial_lore_eachplayer = ChatColor.GRAY + "- " + ChatColor.WHITE + "{name}";
   @f(bG = "The background material in the select team gui")
   public static ItemStack gui_selectteam_backgroundmaterial = XMaterial.AIR.parseItem();
   @f(bG = "If the select team gui should be centered")
   public static boolean gui_selectteam_centered = true;
   @f(
      bG = {
            "The text that will be used for the items within the achievements GUI, varying between if the achievements has been earned or not",
            "Available placeholders: {name}, {description}, {earn-date}"
      }
   )
   public static List<String> gui_achievements_text_unearned = Arrays.asList("&c{name}", " &7&l????");
   @f
   public static List<String> gui_achievements_text_earned = Arrays.asList("&a{name}", " &f{description}", "", "&7&o{earn-date}");
   @f(bG = "The materials that will be used in the achievements GUI, varying between if the achievements has been earned or not")
   public static ItemStack gui_achievements_material_unearned = XMaterial.GRAY_DYE.parseItem();
   @f
   public static ItemStack gui_achievements_material_earned = XMaterial.LIME_DYE.parseItem();
   @f(bG = "The background material in the achievements gui")
   public static ItemStack gui_achievements_backgroundmaterial = XMaterial.AIR.parseItem();
   @f(bG = "If the achievements gui should be centered")
   public static boolean gui_achievements_centered = false;
   @f(bG = "The background material in the spectator teleport gui")
   public static ItemStack gui_spectatortp_backgroundmaterial = XMaterial.AIR.parseItem();
   @f(bG = "If the spectator teleport gui should be centered")
   public static boolean gui_spectatortp_centered = false;
   @h(bP = "CUSTOM MOTD")
   @f(bG = "If this config is enabled, this plugin will change the motd")
   public static boolean motd_enabled = false;
   @f(bG = "Type in here the name of your arena to make more multiple placeholders possible", bI = false)
   public static String motd_arena = "";
   @f(bG = {"How the motd has to look like (motd-enabled has to be true)", "Placeholders: {arena}, {players}, {maxplayers}, {status}, {statusname}"})
   public static String motd_line1 = ChatColor.AQUA + "Bedwars " + ChatColor.DARK_AQUA + "{arena} {status}";
   @f
   public static String motd_line2 = "{players}/{maxplayers}";
   @h(bP = "SIGN")
   @f(bG = {"Configurations for the antispam at a sign you can create with \"/bw spawn joinarenasign <arena>\"", "Time unit is seconds"})
   public static boolean sign_antispam_enabled = true;
   @f
   public static double sign_antispam_delay = 1.0;
   @f(
      bG = {
            "The text of the lines by the sign you can create with \"/bw spawn joinarenasign <arena>\"",
            "Placeholders: {arena}, {status}, {players}, {maxplayers}, {teams}, {teamsize}"
      }
   )
   public static String sign_line1 = ChatColor.BLUE + "{arena}";
   @f
   public static String sign_line2 = ChatColor.GRAY + "------------------";
   @f
   public static String sign_line3 = "{status}";
   @f
   public static String sign_line4 = ChatColor.YELLOW + "{players}" + ChatColor.GRAY + " / " + ChatColor.YELLOW + "{maxplayers}";
   @f(bG = "A block will be placed under each sign with the material of 'signblock-material' and the color of 'signblock-color-*' if this config is enabled")
   public static boolean signblock_enabled = false;
   @f(bG = "The material of the block")
   public static PersistentBlockData signblock_material = PersistentBlockData.fromMaterial(XMaterial.WHITE_TERRACOTTA.get());
   @f(bG = "The color of the block at the specific states")
   public static DyeColor signblock_color_stopped = DyeColor.RED;
   @f
   public static DyeColor signblock_color_lobby = DyeColor.YELLOW;
   @f
   public static DyeColor signblock_color_running = DyeColor.ORANGE;
   @f
   public static DyeColor signblock_color_reseting = DyeColor.RED;
   @f(
      bG = {
            "The text of the lines of the stats sign which you can create with \"/bw spawn rankingsign <place>\"",
            "Placeholders: {player}, {rank}, {kd}, {wl}, {winstreak}, {wins}, {loses}, {kills}, {deaths}, {bedsdestroyed}, {roundsplayed}, {playtime}, {finalkills}"
      }
   )
   public static String statssign_line1 = ChatColor.translateAlternateColorCodes('&', "&8&m--&r &8#{rank} &8&m--");
   @f
   public static String statssign_line2 = ChatColor.translateAlternateColorCodes('&', "&l{player}");
   @f
   public static String statssign_line3 = ChatColor.translateAlternateColorCodes('&', "&c&l{wl}");
   @f
   public static String statssign_line4 = ChatColor.translateAlternateColorCodes('&', "W/L");
   @h(bP = "SCOREBOARD")
   @f(bG = "If this config is disabled, players aren't getting a scoreboard (black box at the right from their screen)")
   public static boolean scoreboard_enabled = true;
   @f(
      bG = {
            "Define the refresh rate of the scoreboard in ticks (20 ticks = 1 second)",
            "The higher the value, the better the performance, but the less smooth the animations and the less up to date the information will be"
      }
   )
   public static int scoreboard_refreshrate = 20;
   @f(
      bG = {
            "The look of the heart on the scoreboard during different team states",
            "The placeholder is available as {heart} in the eachteam line of the scoreboard",
            "Placeholders: {playersremaining}"
      }
   )
   public static String scoreboard_heart_alive = ChatColor.RED + "❤";
   @f
   public static String scoreboard_heart_bed_gone = ChatColor.RED + "{playersremaining}";
   @f
   public static String scoreboard_heart_dead = ChatColor.GRAY + "❤";
   @f(bG = {"This placeholder is available as {team-indicator} in the eachtime line of the scoreboard. ", "Can be used to indicate the players team"})
   public static String scoreboard_team_indicator_placeholder = "&7You";
   @f(bG = "Whether the ingame scoreboard should display empty teams or not")
   public static boolean scoreboard_ingame_display_emptyteams = false;
   @f(bG = "The order in which teams will display on the scoreboard")
   public static List<Team> eachteam_sortation = Arrays.asList(Team.RED, Team.BLUE, Team.LIGHT_GREEN, Team.YELLOW, Team.CYAN, Team.WHITE, Team.PINK, Team.GRAY);
   @h(bP = "CHAT")
   @f(
      bG = {
            "If this config is enabled, every title-message will be sent to the player in the chat",
            "Read more about titles right here: http://minecraft.gamepedia.com/Commands#title"
      }
   )
   public static boolean title_inchat = false;
   @f(
      bG = {
            "Bukkit plugins listen to so called \"events\". The order of each plugin is determined by priorities.",
            "This config changes the priority in which the plugin listens to the chat event.",
            "You may choose between the priorities: LOWEST, LOW, NORMAL, HIGH, HIGHEST, MONITOR (not recommended)",
            "LOWEST gets called first, MONITOR the last.",
            "If you aren't having any conflicts with other plugin (because your e.g. not using a chat plugin), then you should leave this config as it is."
      }
   )
   public static EventPriority chat_event_listener_priority = EventPriority.HIGH;
   @f(
      bG = {
            "Define the chat event that shall be listened to. Options:",
            "- SPIGOT_ASYNC_PLAYER_CHAT (Recommended, supported by most chat plugins)",
            "- PAPER_ASYNC_CHAT (Paper 1.16.5+ only. Switch if it is strictly required by your chat plugins)"
      }
   )
   public static ChatListenerType chat_event = ChatListenerType.SPIGOT_ASYNC_PLAYER_CHAT;
   @f(
      bG = {
            "If this config is enabled, player will have to write <teamchat-public-prefix> to write with other teams",
            "The chat prefix will get disabled if there is only one person on the team"
      }
   )
   public static boolean teamchat_enabled = true;
   @f(
      bG = {
            "What prefix players have to write before their message to chat with other teams",
            "Examples:",
            "Hello mates - only visible for team mates",
            "@hello others! - visible for everyone"
      }
   )
   public static String teamchat_public_prefix = "@";
   @f(
      bG = {
            "The prefix that will be added to the message to make the people know that he's writing globally",
            "With \"customchatmessage-enabled\" set to true: Replaces {public-prefix} placeholder with this one (allowing you to add it anywhere in the message)",
            "It being set to false: Adds this behind the message written"
      }
   )
   public static String teamchat_public_prefix_msg = ChatColor.GRAY + "[ALL] ";
   @f(
      bG = {
            "Whenever a player sends a message, the plugin is going to hint them once every few days on how write globally",
            "The messages that will get send are \"TeamChat_Enabled_Hint\" and \"TeamChat_Disabled_Solo_Hint\" (found in the messages file)"
      }
   )
   public static boolean teamchat_hint_enabled = true;
   @f(bG = "If this config is enabled, chat-messages are getting changed as specified at customchatmessage-message")
   public static boolean customchatmessage_enabled = false;
   @f(
      bG = {
            "Change the chat-messages (customchatmessage-enabled has to be enabled for this)",
            "You may use PlaceholderAPI placeholders as well. Note that not all may work due to the chat being an async operation.",
            "We'd recommend to just use the following placeholders:",
            " - {teamcolor} - The color code of the player's team",
            " - {public-prefix} - The value of \"teamchat-public-prefix-msg\" if he wrote globally or empty",
            " - {team} - The name of the player's team",
            " - {team-initials} - The initials of the player's team",
            " - {chat} - Whatever would have been shown before MBedwars would change it (Contains everything, such as the player's name, the message, etc.)",
            " - {essentialsgroupmanager} - Players group (Requires EssentialsGroupManager)",
            " - {name} - The display name of the player",
            " - {message} - The message that has been written"
      }
   )
   public static String customchatmessage_message = "{public-prefix}&7[{teamcolor}{team}&7] &f{chat}";
   @f(bG = {"Same as \"customchatmessage-message\", but while the arena is in the lobby state", "Use \"EQUALLY\" to use the same message as ingame"})
   public static String customchatmessage_message_lobby = "EQUALLY";
   @f(bG = "What should be used for the {team} placeholder if the player isn't in a team")
   public static String customchatmessage_message_placeholder_team_none = "/";
   @f(bG = "What should be used for the {teamcolor} placeholder if the player isn't in a team")
   public static String customchatmessage_message_placeholder_teamcolor_none = "" + ChatColor.RED;
   @f(bG = "If this config is enabled, custom-chat-messages are only getting changed for playing players")
   public static boolean customchatmessage_onlyfor_players = true;
   @f(
      bG = {
            "If this config is enabled, chat-messages by an spectator are getting changed as specified at customchatmessage-message",
            "Affects even without \"customchatmessage-enabled\" being enabled"
      }
   )
   public static boolean customchatmessage_spectator_enabled = true;
   @f(bG = "If this config is disabled, chat-messages by an spectator will only be visible for other spectators")
   public static boolean customchatmessage_spectator_public = false;
   @f(
      bG = {
            "Change the chat-messages by a spectator (customchatmessage-spectator-enabled has to be enabled for this)",
            "You may use PlaceholderAPI placeholders as well. Note that not all may work due to the chat being an async operation.",
            "We'd recommend to just use the following placeholders:",
            " - {chat} - Whatever would have been shown before MBedwars would change it (Contains everything, such as the player's name, the message, etc.)",
            " - {essentialsgroupmanager} - Players group (Requires EssentialsGroupManager)",
            " - {name} - The display name of the player",
            " - {message} - The message that has been written"
      }
   )
   public static String customchatmessage_spectator_message = "&7<Spectator> &f{chat}";
   @f(bG = "If this config is enabled, messages by players who aren't playing won't be visible for players who are playing")
   public static boolean chat_others_unvisible = false;
   @f(bG = "If enabled then messages by playing players will be hidden for players who aren't playing (except spectators) in the same arena")
   public static boolean chat_playing_private = false;
   @h(bP = "HOLOGRAMS & ENTITY TYPES")
   @f(
      bG = {
            "The name of the dealer you can spawn with \"/bw spawn dealer\" or within \"/bw arena setupgui\"",
            "It's possible to have multiple lines by simply splitting the lines through a \\n",
            "Note that \"/bw reload\" won't have any effect. You must restart your server after a change"
      }
   )
   public static String dealer_title = ChatColor.YELLOW + "DEALER";
   @f
   public static String upgradedealer_title = ChatColor.GOLD + "UPGRADES";
   @f(
      bG = {
            "Allow players to left click on the dealer to open the shop, by default only right click is permitted.",
            "This is always enabled for bedrock players for compatibility reasons."
      }
   )
   public static boolean dealer_left_click_openshop = false;
   @f(bG = "Whether or not it should open the shop when you click on a villager that you didn't spawn with \"/bw spawn dealer\"")
   public static boolean villager_interact_openshop = true;
   @f(
      bG = {
            "Run a command when you interact a villager that you did not spawn with \"/bw spawn dealer\". Leave it empty to disable",
            "Placeholders: {player}, {playeruuid}, {entityid}"
      }
   )
   public static String villager_interact_runcommand = "";
   @f(bG = {"True: The console will execute 'villager-interact-runcommand'", "False: It'll act like if the player wrote the command"})
   public static boolean villager_interact_runcommand_asop = false;
   @f(
      bG = {
            "You can change the hologram types for the dealer, hub and teamselect here.",
            "Wiki entry: https://s.marcely.de/mbww4",
            "You can choose between:",
            " - Villager",
            " - NPC[<UUID from owner of skin>]",
            " - NPC[self]",
            " - ArmorStand{<Parameters>}"
      }
   )
   public static Pair<PacketHologramType, PacketHologramParameters> entitytype_dealer = new Pair(PacketHologramType.VILLAGER, LivingEntityParameters.villagerDefault());
   @f
   public static Pair<PacketHologramType, PacketHologramParameters> entitytype_arenasguistatue = new Pair(PacketHologramType.VILLAGER, LivingEntityParameters.villagerDefault());
   @f
   public static Pair<PacketHologramType, PacketHologramParameters> entitytype_teamselect = new Pair(PacketHologramType.VILLAGER, LivingEntityParameters.villagerDefault());
   @f
   public static Pair<PacketHologramType, PacketHologramParameters> entitytype_upgradedealer = new Pair(PacketHologramType.VILLAGER, LivingEntityParameters.villagerDefault());
   @f(
      bG = {
            "The vertical spacing factor between the hologram title lines.",
            "This applies to stats holos, dealers, and more",
            "Spawners have their own value, see the config below",
            "Only available for 1.19.3 and older, since newer versions use display entities instead of armor stands"
      }
   )
   public static double hologram_title_vertical_spacings = 1.0;
   @f(bG = {"See \"hologram_title_vertical_spacings\"", "This applies a seperate value for spawners"})
   public static double hologram_title_vertical_spacings_spawner = 1.0;
   @f(
      bG = {
            "1.19.4+ only: Whether to use armor stands (set to true) or block/text display entities (set to false)",
            "1.19.3 and older always use armor stands for holograms, regardless of this config"
      }
   )
   public static boolean hologram_enforce_armorstand = false;
   @h(bP = "PLACEHOLDERS")
   @f(bG = "This string will be used for the provided PAPI placeholders whenever the player is not inside an arena")
   public static String placeholderapi_not_inside_arena = "";
   @f(
      bG = {
            "Create custom mode placeholders to how many players are in certain arenas",
            "Example: Config -> 'bigArena: [teams=12]' PAPI Placeholder -> '%mbedwars_players-in-mode-bigArena%'",
            "Read more about arena pickers: https://s.marcely.de/mbww15"
      },
      bI = false
   )
   public static Map<String, String> player_picker_placeholder = new HashMap<String, String>() {
      {
         this.put("all", "[]");
         this.put("solos", "[players_per_team=1]");
         this.put("doubles", "[players_per_team=2]");
         this.put("trios", "[players_per_team=3]");
         this.put("quads", "[players_per_team=4]");
      }
   };
   @f(
      bG = {
            "Create custom mode placeholders to how many players are in certain arenas",
            "Example: Config -> 'bigArena: [teams=12]' PAPI Placeholder -> '%mbedwars_players-in-mode-bigArena%'",
            "Read more about arena pickers: https://s.marcely.de/mbww15",
            "The format of the dates which are being used"
      },
      bI = false
   )
   public static DateTimeFormatterPatterned dateformat = DateTimeFormatterPatterned.of("MM.dd.yyyy");
   @f(bG = "The value that %mbedwars_playerarena-current-team-color% returns if a player does not have a team")
   public static String placeholderapi_no_team_color = "";
   @f(
      bG = {
            "How player names should be formatted throughout the plugin",
            "AUTO - Returns the player nick if one exists, otherwise returns the player's name",
            "DISPLAY_NAME - Returns the player's display name",
            "REAL_NAME - Returns the player's unformatted name"
      }
   )
   public static PlayerDisplayNameMode players_public_displayed_name = PlayerDisplayNameMode.AUTO;
   @f(bG = "The ip for the placeholder {ip} in the scoreboard", bI = false)
   public static String ip_display = "myserver.com";
   @f(
      bG = {
            "Allows you to display all of the teams, in the current arena, in a horizontal line.",
            "To use this feature, simply add this placeholder into the ingame scoreboard config file: {teamsleft}",
            "Placeholders: {team}, {teamcolor} {playersremaining}"
      }
   )
   public static String scoreboard_ingame_teamsleft = "{teamcolor}▣";
   @f
   public static String scoreboard_ingame_teamsleft_bed_gone = "{teamcolor}{playersremaining}";
   @f
   public static String scoreboard_ingame_teamsleft_dead = "{teamcolor}X";
   @h(bP = "PLUGIN: PvPLevels")
   @f(
      bG = {
            "Enabling this will give players a specified amount of exp if they do something special like breaking a bed",
            "Requires of course the plugin PvPLevels"
      }
   )
   public static boolean pvplevels_enabled = true;
   @f(bG = "The amount of exp that'll be given for doing an event")
   public static int pvplevels_exp_win = 100;
   @f
   public static int pvplevels_exp_lose = 60;
   @f
   public static int pvplevels_exp_beddestroy = 20;
   @f
   public static int pvplevels_exp_killplayer = 5;
   @f
   public static int pvplevels_exp_killplayer_final = 7;
   @f
   public static int pvplevels_exp_killplayer_lastinteam = 8;
   @h(bP = "PLUGIN: DKCoins/NickAPI (Coins)")
   @f(
      bG = {
            "Enabling this will give players a specified amount of coins if they do something special as breaking a bed",
            "Obviously requires DKCoins or NickAPI installed"
      }
   )
   public static boolean coins_enabled = true;
   @f(bG = "The amount of coins that'll be given for doing an event")
   public static int coins_give_win = 100;
   @f
   public static int coins_give_lose = 60;
   @f
   public static int coins_give_beddestroy = 20;
   @f
   public static int coins_give_killplayer = 5;
   @f
   public static int coins_give_killplayer_final = 7;
   @f
   public static int coins_give_killplayer_lastinteam = 8;
   @h(bP = "PLUGIN: Parties/PaF etc.")
   @f(
      bG = {
            "Make members of a party follow their leader if he joins an arena",
            "This is for any plugin that has a party system that is hooked into this plugin",
            "See the wiki for more info: https://s.marcely.de/mbww18"
      }
   )
   public static boolean parties_member_follow_enabled = true;
   @h(bP = "AUTOMATIC JOIN")
   @f(
      bG = {
            "If this config is enabled, people will automatically join an arena if they're joining the server.",
            "IMPORTANT: It's NOT recommended to use this with BungeeCord. We recommend you to use the BungeeCord Addon!"
      }
   )
   public static boolean autojoin_enabled = false;
   @f(
      bG = {
            "Specify the arena they will enter (autojoin-enabled has to be enabled for this)",
            "Did you enable \"voting\" and would like to make people automatically spectate the active match?",
            "Or did you enable \"voting\" and would like to auto-start a new arena with your active Cloud System?",
            "Then you might want to insert the following: %best_prefer_non_voting[status=3 | type=\"voting\"]%",
            "Read more about arena pickers: https://s.marcely.de/mbww15"
      },
      bI = false
   )
   public static String autojoin_arena = "";
   @f(
      bG = {
            "Enable this if you don't actually want to make the player automatically join an arena,",
            "but instead would like to only send him back using the below configs",
            "If this config is set to true, then the config \"autojoin-arena\" has no use"
      }
   )
   public static boolean autojoin_only_send_back = false;
   @f(bG = {"Specify the way how the player should be send back.", "You can choose between 'Kick', 'BungeeCord' and 'Nothing'."})
   public static de.marcely.bedwars.config.ConfigTypes.KickBehaviour autojoin_way = de.marcely.bedwars.config.ConfigTypes.KickBehaviour.Kick;
   @f(bG = {"Make sure to fill this if you chose BungeeCord above.", "Remember: This won't work with the BungeeCord Add-On"}, bI = false)
   public static String autojoin_way_bungeecord_lobby = "name_of_lobby";
   @h(bP = "CLOUDSYSTEM")
   @f(
      bG = {
            "If config is enabled, this plugin will send the arena data which has been specified in the config 'cloudsystem-arena' to the CloudSystem",
            "Currently supported CloudSystems: CloudSystemIO, CaveCloud, CloudNetV2, CloudNetV3, TimoCloud, ReformCloud",
            "Wiki page: https://s.marcely.de/mbww6"
      }
   )
   public static boolean cloudsystem_enabled = false;
   @f(bG = "Specify here which arena should be send to the CloudSystem", bI = false)
   public static String cloudsystem_arena = "";
   @f(
      bG = {
            "What the extra field should be.",
            "If the config does not have an extra field, the motd will be set with the extra.",
            "You can choose between:",
            " - NONE",
            " - ARENA",
            " - TEAMS_X_TEAMPLAYERS"
      }
   )
   public static SignModeFormat cloudsystem_extra = SignModeFormat.ARENA;
   @h(bP = "STORAGE")
   @f(
      bG = {
            "Define where exactly player-data (and some general data) shall be stored at",
            "Viable options are:",
            "- LOCAL",
            "- MYSQL",
            "- MARIADB",
            "- MICROSOFT_SQL",
            "- MONGODB",
            "Note that you may always migrate using the \"/bw tools migrate service\" command"
      }
   )
   public static StorageType storage_type = StorageType.LOCAL;
   @f(bG = "The settings of your SQL database", bI = false)
   public static String sql_host = "localhost";
   @f(bI = false)
   public static int sql_port = 3306;
   @f(bI = false)
   public static String sql_database = "mbedwars";
   @f(bI = false)
   public static String sql_user = "root";
   @f(bI = false)
   public static String sql_password = "123456";
   @f(
      bG = {
            "Do not change it unless you actually know what you are doing. Things might break if you are not cautious",
            "This config has no effect for MICROSOFT_SQL"
      },
      bI = false
   )
   public static String sql_parameters = "?useUnicode=yes&characterEncoding=UTF-8&allowMultiQueries=true&serverTimezone=UTC";
   @f(bG = "These configs are explicit to MICROSOFT_SQL")
   public static boolean sql_mssql_encrypt = true;
   @f
   public static boolean sql_mssql_integrated_security = false;
   @f(bG = "The settings of your MongoDB database", bI = false)
   public static String mongodb_host = "localhost";
   @f
   public static int mongodb_port = 27017;
   @f
   public static boolean mongodb_use_ssl = false;
   @f(bI = false)
   public static String mongodb_database = "mbedwars";
   @f
   public static boolean mongodb_authenticate = false;
   @f(bI = false)
   public static String mongodb_authdb = "admin";
   @f(bI = false)
   public static String mongodb_user = "root";
   @f(bI = false)
   public static String mongodb_password = "123456";
   @Deprecated
   public static String lobbyvillager_prefix = ChatColor.GOLD + "Bedwars " + ChatColor.YELLOW;
   public static Set<Messages> messages_with_prefix = EnumSet.of(
      Messages.Search_Update,
      Messages.InWork_Job,
      Messages.Countdown_Changed,
      Messages.newUpdate,
      Messages.JoinMessage,
      Messages.Countdown_Start,
      Messages.Countdown_Stop,
      Messages.Win_Money,
      Messages.LeaveMessage,
      Messages.Start_Round,
      Messages.ChangeTeam_Changed,
      Messages.Countdown_Counting,
      Messages.Countdown_Voting_Counting,
      Messages.Lobby_Enough,
      Messages.ArenaVoting_End,
      Messages.ArenaVoting_Recount_TooFewPlayers,
      Messages.ArenaVoting_Recount_NoArenaToVote,
      Messages.TooLess_Players,
      Messages.Lobby_Waiting,
      Messages.EndLobby_Counting,
      Messages.Spectator_Leave,
      Messages.Spectator_Join,
      Messages.ArenaVoting_ArenasUpdated,
      Messages.Spectator_ChangeArena_NoneAvailable,
      Messages.noNewUpdate,
      Messages.Timer_Ending,
      Messages.Timer_Ending_Soon,
      Messages.UpgradeShop_Buy_Upgrade_Broadcast,
      Messages.UpgradeShop_Buy_Trap_Broadcast
   );
   public static final int autosave_interval = 10;
}
