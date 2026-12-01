package de.marcely.bedwars.config.legacy;

import de.marcely.bedwars.config.ConfigTypes.KickBehaviour;
import de.marcely.bedwars.config.ConfigTypes.FilterMode;
import de.marcely.bedwars.config.ConfigTypes.VoidKillMode;
import de.marcely.bedwars.config.ConfigTypes.SignModeFormat;
import de.marcely.bedwars.config.ConfigTypes.DateTimeFormatterPatterned;
import de.marcely.bedwars.config.ConfigTypes.PerformanceLevel;
import de.marcely.bedwars.config.ConfigTypes.PlayerDisplayNameMode;
import de.marcely.bedwars.config.ConfigTypes.UnusualBlockDropsHandling;
import de.marcely.bedwars.api.arena.Team;
import de.marcely.bedwars.api.player.PlayerStatSet;
import de.marcely.bedwars.libraries.configmanager2.ConfigManager;
import de.marcely.bedwars.libraries.configmanager2.objects.Tree;
import de.marcely.bedwars.tools.Pair;
import de.marcely.bedwars.tools.PersistentBlockData;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import org.bukkit.DyeColor;
import org.bukkit.Material;
import org.bukkit.entity.EntityType;
import org.bukkit.event.EventPriority;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import de.marcely.bedwars.compat.BukkitUtil;
import de.marcely.bedwars.compat.material.ItemStackUtil;
import de.marcely.bedwars.compat.material.MaterialUtil;
import de.marcely.bedwars.config.Config;
import de.marcely.bedwars.config.ConfigValue;
import de.marcely.bedwars.config.shop.ShopLayoutsPropertiesConfig;
import de.marcely.bedwars.core.Console;
import de.marcely.bedwars.core.Files;
import de.marcely.bedwars.core.Registry;
import de.marcely.bedwars.message.Message;
import de.marcely.bedwars.storage.StorageType;
import de.marcely.bedwars.util.ColorUtil;
import de.marcely.bedwars.util.FastUtil;
import de.marcely.bedwars.util.StringUtil;

@Deprecated
public final class OldConfig {
   public static String migrate() {
      ConfigManager var0 = new ConfigManager(Files.legacyConfigFile, false);
      if (!var0.exists()) {
         return null;
      }

      var0.load();
      String var1 = var0.getDescription("version");
      String var2 = var0.getConfigString("language-file");
      Boolean var3 = var0.getConfigBoolean("beta");
      Boolean var4 = var0.getConfigBoolean("always-day");
      Boolean var5 = var0.getConfigBoolean("ownbed-destroyable");
      Boolean var6 = var0.getConfigBoolean("spectating");
      Boolean var7 = var0.getConfigBoolean("no-drops");
      Boolean var8 = var0.getConfigBoolean("inventory-backup");
      Boolean var9 = var0.getConfigBoolean("scoreboard-enabled");
      Boolean var10 = var0.getConfigBoolean("particles-ondeath");
      Boolean var11 = var0.getConfigBoolean("prize-enabled");
      List var12 = var0.getListItems("prize-commands");
      String var13 = var0.getConfigString("lobbyvillager-prefix");
      String var14 = var0.getConfigString("dealer-title");
      Boolean var15 = var0.getConfigBoolean("itemspawner-effect");
      Boolean var16 = var0.getConfigBoolean("itemspawner-sound");
      Boolean var17 = var0.getConfigBoolean("anticheat-enabled");
      Integer var18 = var0.getConfigInt("bed-drops-amount");
      String var19 = var0.getConfigString("sign-line1");
      String var20 = var0.getConfigString("sign-line2");
      String var21 = var0.getConfigString("sign-line3");
      String var22 = var0.getConfigString("sign-line4");
      Boolean var23 = var0.getConfigBoolean("sign-antispam-enabled");
      Double var24 = var0.getConfigDouble("sign-antispam-delay");
      Boolean var25 = var0.getConfigBoolean("motd-enabled");
      String var26 = var0.getConfigString("motd-line1");
      String var27 = var0.getConfigString("motd-line2");
      Boolean var28 = var0.getConfigBoolean("autojoin-enabled");
      String var29 = var0.getConfigString("autojoin-arena");
      Boolean var30 = var0.getConfigBoolean("deathmessage-remove");
      Boolean var31 = var0.getConfigBoolean("customchatmessage-enabled");
      String var32 = var0.getConfigString("customchatmessage-message");
      Boolean var33 = var0.getConfigBoolean("customchatmessage-onlyfor-players");
      Boolean var34 = var0.getConfigBoolean("spectator-autojoin");
      Double var35 = var0.getConfigDouble("regeneration-speed-percentage");
      Boolean var36 = var0.getConfigBoolean("leavemessage-at-end");
      Boolean var37 = var0.getConfigBoolean("destroyable-farmland");
      Boolean var38 = var0.getConfigBoolean("deathmessage-private");
      Boolean var39 = var0.getConfigBoolean("deathmessage-custom-enabled");
      List<String> var40 = var0.getListItems("deathmessage-custom-killed");
      Boolean var41 = var0.getConfigBoolean("customchatmessage-spectator-enabled");
      String var42 = var0.getConfigString("customchatmessage-spectator-message");
      Boolean var43 = var0.getConfigBoolean("customchatmessage-spectator-public");
      Boolean var44 = var0.getConfigBoolean("no-rain");
      List<String> var45 = var0.getListItems("deathmessage-custom-void");
      Boolean var46 = var0.getConfigBoolean("teamchat-enabled");
      String var47 = var0.getConfigString("teamchat-public-prefix");
      Boolean var48 = var0.getConfigBoolean("dye-block");
      Boolean var49 = var0.getConfigBoolean("diein-water");
      Boolean var50 = var0.getConfigBoolean("diein-void");
      List var51 = Config.parseMaterialList(var0.getConfigString("placeableblock-whitelist"));
      String var52 = var0.getConfigString("scoreboard-heart-alive");
      String var53 = var0.getConfigString("scoreboard-heart-dead");
      Boolean var54 = var0.getConfigBoolean("chat-others-unvisible");
      Boolean var55 = var0.getConfigBoolean("player-color");
      List var56 = var0.getListItems("hubcommands");
      Boolean var57 = var0.getConfigBoolean("border");
      String var58 = var0.getConfigString("teleporter-item");
      String var59 = var0.getConfigString("minishop-item");
      String var60 = var0.getConfigString("rescueplatform-item");
      String var61 = var0.getConfigString("tntsheep-item");
      String var62 = var0.getConfigString("magneticshoes-item");
      String var63 = var0.getConfigString("trap-item");
      String var64 = var0.getConfigString("bridge-item");
      String var65 = var0.getConfigString("guarddog-item");
      Integer var66 = var0.getConfigInt("rescueplatform-width");
      String var67 = var0.getConfigString("rescueplatform-material");
      Double var68 = var0.getConfigDouble("tntsheep-speed");
      Integer var69 = var0.getConfigInt("bridge-maxlength");
      String var70 = var0.getConfigString("bridge-material");
      String var71 = var0.getConfigString("bed-block");
      Boolean var72 = var0.getConfigBoolean("specialitem-requiredpermission");
      Boolean var73 = var0.getConfigBoolean("lobby-join-leave-particles");
      Boolean var74 = var0.getConfigBoolean("lobby-printmapinfo-enabled");
      List var75 = var0.getListItems("lobby-printmapinfo-lines");
      Boolean var76 = var0.getConfigBoolean("title-inchat");
      Boolean var77 = var0.getConfigBoolean("teleporter-countdown-enabled");
      Integer var78 = var0.getConfigInt("teleporter-countdown");
      Boolean var79 = var0.getConfigBoolean("timer-enabled");
      Integer var80 = var0.getConfigInt("timer");
      Double var81 = var0.getConfigDouble("tracker-delay");
      List<String> var82 = var0.getListItems("effects-given-on-trap-trigger");
      Boolean var83 = var0.getConfigBoolean("traps-resistant-to-explosions");
      Boolean var84 = var0.getConfigBoolean("allowcommand-stats");
      String var85 = var0.getConfigString("teamchat-public-prefix-msg");
      String var86 = var0.getConfigString("autojoin-way");
      String var87 = var0.getConfigString("autojoin-way-bungeecord-lobby");
      Boolean var88 = var0.getConfigBoolean("bed-onlydestroyablewith-tnt");
      String var89 = var0.getConfigString("motd-arena");
      String var90 = var0.getConfigString("entitytype-dealer");
      String var91 = var0.getConfigString("entitytype-hub");
      String var92 = var0.getConfigString("entitytype-arenasguistatue");
      String var93 = var0.getConfigString("entitytype-teamselect");
      Boolean var94 = var0.getConfigBoolean("restart-oncearenaend");
      Boolean var95 = var0.getConfigBoolean("allowcommand-stats-global");
      String var96 = var0.getConfigString("lobby-countdowntitle-arena");
      String var97 = var0.getConfigString("lobby-countdowntitle-5");
      String var98 = var0.getConfigString("lobby-countdowntitle-4");
      String var99 = var0.getConfigString("lobby-countdowntitle-3");
      String var100 = var0.getConfigString("lobby-countdowntitle-2");
      String var101 = var0.getConfigString("lobby-countdowntitle-1");
      Boolean var102 = var0.getConfigBoolean("cloudsystem-enabled");
      String var103 = var0.getConfigString("cloudsystem-arena");
      String var104 = var0.getConfigString("performance");
      Boolean var105 = var0.getConfigBoolean("kick-outofarena");
      Integer var106 = var0.getConfigInt("arenavoting-maxarenas");
      Integer var107 = var0.getConfigInt("forcestart-time");
      String var108 = var0.getConfigString("lobby-countdownstart-calculation");
      Integer var109 = var0.getConfigInt("auto-shorten-countdown-percent");
      Integer var110 = var0.getConfigInt("auto-shorten-countdown-time");
      Integer var111 = var0.getConfigInt("lobby-leaveitem-time");
      Boolean var112 = var0.getConfigBoolean("bed-block-dye");
      Integer var113 = var0.getConfigInt("notbuildableradius-dealers");
      Integer var114 = var0.getConfigInt("notbuildableradius-itemspawner");
      Integer var115 = var0.getConfigInt("notbuildableradius-teamspawn");
      Boolean var116 = var0.getConfigBoolean("notbuildableradius-enabled");
      Boolean var117 = var0.getConfigBoolean("inventory-clear");
      Double var118 = var0.getConfigDouble("minishop-speed");
      String var119 = var0.getConfigString("ranking-sortation");
      Tree var120 = var0.getPicker().getTree("players-in-mode-placeholders", false);
      Boolean var121 = var0.getConfigBoolean("server-joinquitmessage-enabled");
      Boolean var122 = var0.getConfigBoolean("actionbar-enabled");
      String var123 = var0.getConfigString("lobby-countdowntitle-0");
      Boolean var124 = var0.getConfigBoolean("sql-enabled");
      String var125 = var0.getConfigString("sql-type");
      String var126 = var0.getConfigString("storage-type");
      String var127 = var0.getConfigString("sql-host");
      Integer var128 = var0.getConfigInt("sql-port");
      String var129 = var0.getConfigString("sql-database");
      String var130 = var0.getConfigString("sql-user");
      String var131 = var0.getConfigString("sql-password");
      Boolean var132 = var0.getConfigBoolean("bed-hologram-enabled");
      String var133 = var0.getConfigString("bed-hologram-message-alive");
      Boolean var134 = var0.getConfigBoolean("drop-only-itemspawner");
      Boolean var135 = var0.getConfigBoolean("tab-removenonplayers");
      Boolean var136 = var0.getConfigBoolean("destroyblock-builtbyplayers");
      String var137 = var0.getConfigString("dateformat");
      String var138 = var0.getConfigString("players-public-displayed-name");
      String var139 = var0.getConfigString("ip-display");
      String var140 = var0.getConfigString("guarddog-type");
      Boolean var141 = var0.getConfigBoolean("pvplevels-enabled");
      Integer var142 = var0.getConfigInt("pvplevels-exp-win");
      Integer var143 = var0.getConfigInt("pvplevels-exp-lose");
      Integer var144 = var0.getConfigInt("pvplevels-exp-beddestroy");
      Integer var145 = var0.getConfigInt("pvplevels-exp-killplayer");
      Integer var146 = var0.getConfigInt("pvplevels-exp-killplayer-final");
      Integer var147 = var0.getConfigInt("pvplevels-exp-killplayer-lastinteam");
      Boolean var148 = var0.getConfigBoolean("signblock-enabled");
      String var149 = var0.getConfigString("signblock-material");
      String var150 = var0.getConfigString("signblock-color-stopped");
      String var151 = var0.getConfigString("signblock-color-lobby");
      String var152 = var0.getConfigString("signblock-color-running");
      String var153 = var0.getConfigString("signblock-color-reseting");
      Boolean var154 = var0.getConfigBoolean("lobby-team-onchange-wearcloth-enabled");
      List<String> var155 = var0.getListItems("lobby-team-onchange-wearcloth-materials");
      Boolean var156 = var0.getConfigBoolean("tnt-autoignite");
      Float var157 = var0.getConfigFloat("tnt-fuse-time");
      String var158 = var0.getConfigString("bed-drops-type");
      Boolean var159 = var0.getConfigBoolean("forcestart-ignoreminplayers");
      Boolean var160 = var0.getConfigBoolean("natural-mob-spawning-enabled");
      List<String> var161 = var0.getListItems("natural-mob-spawning-reasons-whitelist");
      String var162 = var0.getConfigString("entitytype-upgradedealer");
      String var163 = var0.getConfigString("upgradedealer-title");
      Integer var164 = var0.getConfigInt("upgrade-spawnsize");
      String var165 = var0.getConfigString("gui-selectteam-teammaterial");
      String var166 = var0.getConfigString("gui-selectteam-backgroundmaterial");
      Boolean var167 = var0.getConfigBoolean("gui_selectteam_centered");
      String var168 = var0.getConfigString("gui-achievements-material-unearned");
      String var169 = var0.getConfigString("gui-achievements-material-earned");
      String var170 = var0.getConfigString("gui-achievements-backgroundmaterial");
      Boolean var171 = var0.getConfigBoolean("gui-achievements-centered");
      String var172 = var0.getConfigString("gui-spectatortp-backgroundmaterial");
      Boolean var173 = var0.getConfigBoolean("gui-spectatortp-centered");
      Boolean var174 = var0.getConfigBoolean("hunger");
      Double var175 = var0.getConfigDouble("fall-damage-multiplier");
      Boolean var176 = var0.getConfigBoolean("interacting");
      List var177 = var0.getListItems("earnachievement-message");
      List<String> var178 = var0.getListItems("explosion-blocks-blacklist");
      Boolean var179 = var0.getConfigBoolean("lobby-endstats-enabled");
      List var180 = var0.getListItems("gui-selectteam-teammaterial-lore");
      String var181 = var0.getConfigString("gui-selectteam-teammaterial-lore-eachplayer");
      Boolean var182 = var0.getConfigBoolean("death-skipscreen");
      Boolean var183 = var0.getConfigBoolean("rescueplatform-nodamage");
      String var184 = var0.getConfigString("scoreboard-ingame-teamsleft");
      String var185 = var0.getConfigString("scoreboard-ingame-teamsleft-dead");
      Boolean var186 = var0.getConfigBoolean("teambalance");
      Boolean var187 = var0.getConfigBoolean("death-spectate-enabled");
      Boolean var188 = var0.getConfigBoolean("death-spectate-at-death-location");
      Integer var189 = var0.getConfigInt("death-spectate-time");
      List<String> var190 = var0.getListItems("spectator-changespeed-types");
      Boolean var191 = var0.getConfigBoolean("spectator-nightvision");
      Boolean var192 = var0.getConfigBoolean("diein-border-bottom");
      Boolean var193 = var0.getConfigBoolean("rescueplatform-autobreak-enabled");
      Integer var194 = var0.getConfigInt("rescueplatform-autobreak-time");
      Boolean var195 = var0.getConfigBoolean("tnt-canbreakblocks");
      Boolean var196 = var0.getConfigBoolean("explosion-canbreakblocks");
      Double var197 = var0.getConfigDouble("spawnerhologram-height");
      Integer var198 = var0.getConfigInt("spawnerhologram-speed");
      Boolean var199 = var0.getConfigBoolean("tnt-canbreakblocks-breakby-player");
      Boolean var200 = var0.getConfigBoolean("explosion-canbreakblocks-breakby-player");
      Boolean var201 = var0.getConfigBoolean("placeableblock-whitelist-enabled");
      String var202 = var0.getConfigString("cloudsystem-extra");
      Boolean var203 = var0.getConfigBoolean("lobbybreak-enabled");
      Integer var204 = var0.getConfigInt("lobbybreak-radius");
      Boolean var205 = var0.getConfigBoolean("coins-enabled");
      Integer var206 = var0.getConfigInt("coins-give-win");
      Integer var207 = var0.getConfigInt("coins-give-lose");
      Integer var208 = var0.getConfigInt("coins-give-beddestroy");
      Integer var209 = var0.getConfigInt("coins-give-killplayer");
      Integer var210 = var0.getConfigInt("coins-give-killplayer-lastinteam");
      String var211 = var0.getConfigString("statssign-line1");
      String var212 = var0.getConfigString("statssign-line2");
      String var213 = var0.getConfigString("statssign-line3");
      String var214 = var0.getConfigString("statssign-line4");
      Boolean var215 = var0.getConfigBoolean("giveitems-on-enabled");
      List<String> var216 = var0.getListItems("giveitems-on-roundstart");
      List<String> var217 = var0.getListItems("giveitems-on-roundstart-armor");
      List<String> var218 = var0.getListItems("giveitems-on-respawn");
      List<String> var219 = var0.getListItems("giveitems-on-respawn-armor");
      Boolean var220 = var0.getConfigBoolean("language-per-user");
      Boolean var221 = var0.getConfigBoolean("endlobby-show-kick-time");
      Integer var222 = var0.getConfigInt("endlobby-countdown-time");
      List<String> var223 = var0.getListItems("deathmessage-custom-explosion");
      List<String> var224 = var0.getListItems("deathmessage-custom-fall");
      List<String> var225 = var0.getListItems("deathmessage-custom-fire");
      List<String> var226 = var0.getListItems("deathmessage-custom-default");
      String var227 = var0.getConfigString("sql-parameters");
      Boolean var228 = var0.getConfigBoolean("scoreboard-ingame-display-emptyteams");
      List<String> var229 = var0.getListItems("eachteam-sortation");
      String var230 = var0.getConfigString("dealer-title-gui");
      String var231 = var0.getConfigString("upgradedealer-title-gui");
      Boolean var232 = var0.getConfigBoolean("armor-interactable");
      Boolean var233 = var0.getConfigBoolean("bed-interactable");
      Boolean var234 = var0.getConfigBoolean("chat-playing-private");
      String var235 = var0.getConfigString("executeon-roundstart");
      Float var236 = var0.getConfigFloat("explosive-multiplier-knockback");
      Float var237 = var0.getConfigFloat("explosive-add-knockback-y");
      Float var238 = var0.getConfigFloat("explosive-multiplier-knockback-y");
      Float var239 = var0.getConfigFloat("explosive-multiplier-knockback-xz");
      Float var240 = var0.getConfigFloat("explosive-multiplier-damage");
      String var241 = var0.getConfigString("fireball-item");
      String var242 = var0.getConfigString("magic-milk-item");
      String var243 = var0.getConfigString("customchatmessage-message-placeholder-team-none");
      String var244 = var0.getConfigString("customchatmessage-message-placeholder-teamcolor-none");
      Boolean var245 = var0.getConfigBoolean("villager-interact-openshop");
      String var246 = var0.getConfigString("villager-interact-runcommand");
      Boolean var247 = var0.getConfigBoolean("villager-interact-runcommand-asop");
      Boolean var248 = var0.getConfigBoolean("death-spectate-respawnmsg-astitle");
      Boolean var249 = var0.getConfigBoolean("kick-outofarena-lobby");
      Integer var250 = var0.getConfigInt("recalculate-ranking-auto-period");
      Float var251 = var0.getConfigFloat("fireball-yield");
      Boolean var252 = var0.getConfigBoolean("bed-destroyableby-tnt");
      Boolean var253 = var0.getConfigBoolean("bridge-needsmaterials");
      String var254 = var0.getConfigString("display-counting-time");
      Boolean var255 = var0.getConfigBoolean("display-counting-time-entry-only-nonnull");
      String var256 = var0.getConfigString("display-counting-time-entry-days");
      String var257 = var0.getConfigString("display-counting-time-entry-hours");
      String var258 = var0.getConfigString("display-counting-time-entry-minutes");
      String var259 = var0.getConfigString("display-counting-time-entry-seconds");
      String var260 = var0.getConfigString("unusual-blockdrops-handling");
      Boolean var261 = var0.getConfigBoolean("tab-removeplayers");
      Integer var262 = var0.getConfigInt("regeneration-amount-at-the-same-time");
      List<String> var263 = var0.getListItems("giveeffects-on-respawn");
      Boolean var264 = var0.getConfigBoolean("endlobby-flying");
      Boolean var265 = var0.getConfigBoolean("smart-item-sharing-enabled");
      List var266 = var0.getListItems("prize-loser-commands");
      Float var267 = var0.getConfigFloat("fireball-multiplier-knockback");
      Float var268 = var0.getConfigFloat("fireball-add-knockback-y");
      Float var269 = var0.getConfigFloat("fireball-multiplier-knockback-y");
      Float var270 = var0.getConfigFloat("fireball-multiplier-knockback-xz");
      Float var271 = var0.getConfigFloat("fireball-multiplier-damage");
      Boolean var272 = var0.getConfigBoolean("language-per-user-requires-permission");
      Integer var273 = var0.getConfigInt("guarddog-health");
      Boolean var274 = var0.getConfigBoolean("guarddog-stay-at-base");
      Boolean var275 = var0.getConfigBoolean("guarddog-prevent-team-damage");
      Long var276 = var0.getConfigLong("magic-milk-duration");
      Boolean var277 = var0.getConfigBoolean("fireball-fly-straight");
      Double var278 = var0.getConfigDouble("fireball-fly-speed");
      Boolean var279 = var0.getConfigBoolean("explosion-raycheck");
      Boolean var280 = var0.getConfigBoolean("block-spreading-enabled");
      Integer var281 = var0.getConfigInt("rescueplatform-y-difference");
      Float var282 = var0.getConfigFloat("tntsheep-fuse-time");
      Boolean var283 = var0.getConfigBoolean("drops-killer-auto-pickup");
      String var284 = var0.getConfigString("placeholderapi-not-inside-arena");
      String var285 = var0.getConfigString("placeholderapi-no-team-color");
      List<String> var286 = var0.getListItems("blocked-commands");
      Boolean var287 = var0.getConfigBoolean("destroyable-fire");
      Boolean var288 = var0.getConfigBoolean("slimeworldmanager-enabled");
      Boolean var289 = var0.getConfigBoolean("endlobby-tptolobby");
      Boolean var290 = var0.getConfigBoolean("invisibility-hides-armor");
      Boolean var291 = var0.getConfigBoolean("spawnerhologram-hide-playerbase");
      Boolean var292 = var0.getConfigBoolean("teamchat-hint-enabled");
      Boolean var293 = var0.getConfigBoolean("autojoin-only-send-back");
      Boolean var294 = var0.getConfigBoolean("block-forming-enabled");
      String var295 = var0.getConfigString("chat-event-listener-priority");
      String var296 = var0.getConfigString("teamchest-block");
      Boolean var297 = var0.getConfigBoolean("auto-cloning-enabled");
      Integer var298 = var0.getConfigInt("auto-cloning-lobby-arenas-count");
      Integer var299 = var0.getConfigInt("auto-cloning-max-per-arena");
      String var300 = var0.getConfigString("auto-cloning-world-prefix");
      Integer var301 = var0.getConfigInt("invisibility-hides-armor-extra-particles-count");
      Boolean var302 = var0.getConfigBoolean("regeneration-region-efficient-beta");
      String var303 = var0.getConfigString("mongodb-host");
      Integer var304 = var0.getConfigInt("mongodb-port");
      Boolean var305 = var0.getConfigBoolean("mongodb-use-ssl");
      String var306 = var0.getConfigString("mongodb-database");
      Boolean var307 = var0.getConfigBoolean("mongodb-authenticate");
      String var308 = var0.getConfigString("mongodb-user");
      String var309 = var0.getConfigString("mongodb-password");
      String var310 = var0.getConfigString("blocked-commands-mode");
      if (var2 != null) {
         ConfigValue.language_file = var2;
      }

      if (var3 != null) {
         ConfigValue.beta = var3;
      }

      if (var4 != null) {
         ConfigValue.always_day = var4;
      }

      if (var5 != null) {
         ConfigValue.ownbed_destroyable = var5;
      }

      if (var6 != null) {
         ConfigValue.spectating = var6;
      }

      if (var7 != null) {
         ConfigValue.no_drops = var7;
      }

      if (var8 != null) {
         ConfigValue.inventory_backup = var8;
      }

      if (var9 != null) {
         ConfigValue.scoreboard_enabled = var9;
      }

      if (var10 != null) {
         ConfigValue.particles_ondeath = var10;
      }

      if (var11 != null) {
         ConfigValue.prize_enabled = var11;
      }

      if (var12 != null && var12.size() >= 1) {
         ConfigValue.prize_commands = var12;
      } else {
         ConfigValue.prize_commands = Collections.singletonList("eco give {name} 15");
      }

      if (var13 != null) {
         ConfigValue.lobbyvillager_prefix = ColorUtil.translateColorCodes(var13);
      }

      if (var14 != null) {
         ConfigValue.dealer_title = ColorUtil.translateColorCodes(var14);
      }

      if (var15 != null) {
         ConfigValue.itemspawner_effect = var15;
      }

      if (var16 != null) {
         ConfigValue.itemspawner_sound = var16;
      }

      if (var17 != null) {
         ConfigValue.anticheat_enabled = var17;
      }

      if (var18 != null) {
         ConfigValue.bed_drops_amount = var18;
      }

      if (var19 != null) {
         ConfigValue.sign_line1 = ColorUtil.translateColorCodes(var19);
      }

      if (var20 != null) {
         ConfigValue.sign_line2 = ColorUtil.translateColorCodes(var20);
      }

      if (var21 != null) {
         ConfigValue.sign_line3 = ColorUtil.translateColorCodes(var21);
      }

      if (var22 != null) {
         ConfigValue.sign_line4 = ColorUtil.translateColorCodes(var22);
      }

      if (var127 != null) {
         ConfigValue.sql_host = var127;
      }

      if (var128 != null) {
         ConfigValue.sql_port = var128;
      }

      if (var129 != null) {
         ConfigValue.sql_database = var129;
      }

      if (var130 != null) {
         ConfigValue.sql_user = var130;
      }

      if (var131 != null) {
         ConfigValue.sql_password = var131;
      }

      if (var23 != null) {
         ConfigValue.sign_antispam_enabled = var23;
      }

      if (var24 != null) {
         ConfigValue.sign_antispam_delay = var24;
      }

      if (var25 != null) {
         ConfigValue.motd_enabled = var25;
      }

      if (var26 != null) {
         ConfigValue.motd_line1 = ColorUtil.translateColorCodes(var26);
      }

      if (var27 != null) {
         ConfigValue.motd_line2 = ColorUtil.translateColorCodes(var27);
      }

      if (var28 != null) {
         ConfigValue.autojoin_enabled = var28;
      }

      if (var29 != null) {
         ConfigValue.autojoin_arena = var29;
      }

      if (var30 != null) {
         ConfigValue.deathmessage_remove = var30;
      }

      if (var31 != null) {
         ConfigValue.customchatmessage_enabled = var31;
      }

      if (var32 != null) {
         ConfigValue.customchatmessage_message = ColorUtil.translateColorCodes(var32);
      }

      if (var33 != null) {
         ConfigValue.customchatmessage_onlyfor_players = var33;
      }

      if (var34 != null) {
         ConfigValue.spectator_autojoin = var34;
      }

      if (var35 != null) {
         ConfigValue.regeneration_speed_percentage = var35;
      }

      if (var36 != null) {
         ConfigValue.leavemessage_at_end = var36;
      }

      if (var37 != null) {
         ConfigValue.destroyable_farmland = var37;
      }

      if (var38 != null) {
         ConfigValue.deathmessage_private = var38;
      }

      if (var39 != null) {
         ConfigValue.deathmessage_custom_enabled = var39;
      }

      if (var40 != null) {
         ConfigValue.deathmessage_custom_killed.clear();

         for (String var312 : var40) {
            ConfigValue.deathmessage_custom_killed.add(ColorUtil.translateColorCodes(var312));
         }
      }

      if (var41 != null) {
         ConfigValue.customchatmessage_enabled = var41;
      }

      if (var42 != null) {
         ConfigValue.customchatmessage_spectator_message = ColorUtil.translateColorCodes(var42);
      }

      if (var43 != null) {
         ConfigValue.customchatmessage_spectator_public = var43;
      }

      if (var44 != null) {
         ConfigValue.no_rain = var44;
      }

      if (var45 != null) {
         ConfigValue.deathmessage_custom_void.clear();

         for (String var362 : var45) {
            ConfigValue.deathmessage_custom_void.add(ColorUtil.translateColorCodes(var362));
         }
      }

      if (var46 != null) {
         ConfigValue.teamchat_enabled = var46;
      }

      if (var47 != null) {
         ConfigValue.teamchat_public_prefix = ColorUtil.translateColorCodes(var47);
      }

      if (var48 != null) {
         ConfigValue.dye_block = var48;
      }

      if (var49 != null) {
         ConfigValue.diein_water = var49;
      }

      if (var50 != null) {
         ConfigValue.diein_boundary_method = VoidKillMode.VOID;
      }

      if (var51 != null) {
         ConfigValue.placeableblock_whitelist = new HashSet(var51);
      }

      if (var52 != null) {
         ConfigValue.scoreboard_heart_alive = ColorUtil.translateColorCodes(var52);
      }

      if (var53 != null) {
         ConfigValue.scoreboard_heart_dead = ColorUtil.translateColorCodes(var53);
      }

      if (var54 != null) {
         ConfigValue.chat_others_unvisible = var54;
      }

      if (var55 != null) {
         ConfigValue.player_color = var55;
      }

      if (var56 != null && var56.size() >= 1) {
         ConfigValue.hubcommands = new HashSet(var56);
      } else {
         ConfigValue.hubcommands = FastUtil.newObjectSet(new String[]{"/hub", "/leave", "/l", "/spawn"});
      }

      if (var57 != null) {
         ConfigValue.border = var57;
      }

      if (var58 != null && ItemStackUtil.parseItemStack(var58) != null) {
         ConfigValue.teleporter_item = ItemStackUtil.parseItemStack(var58);
      }

      if (var59 != null && ItemStackUtil.parseItemStack(var59) != null) {
         ConfigValue.minishop_item = ItemStackUtil.parseItemStack(var59);
      }

      if (var60 != null && ItemStackUtil.parseItemStack(var60) != null) {
         ConfigValue.rescueplatform_item = ItemStackUtil.parseItemStack(var60);
      }

      if (var61 != null && ItemStackUtil.parseItemStack(var61) != null) {
         ConfigValue.tntsheep_item = ItemStackUtil.parseItemStack(var61);
      }

      if (var62 != null && ItemStackUtil.parseItemStack(var62) != null) {
         ConfigValue.magneticshoes_item = ItemStackUtil.parseItemStack(var62);
      }

      if (var63 != null && ItemStackUtil.parseItemStack(var63) != null) {
         ConfigValue.trap_item = ItemStackUtil.parseItemStack(var63);
      }

      if (var64 != null && ItemStackUtil.parseItemStack(var64) != null) {
         ConfigValue.bridge_item = ItemStackUtil.parseItemStack(var64);
      }

      if (var65 != null && ItemStackUtil.parseItemStack(var65) != null) {
         ConfigValue.guarddog_item = ItemStackUtil.parseItemStack(var65);
      }

      if (var66 != null) {
         ConfigValue.rescueplatform_width = var66;
      }

      if (var67 != null) {
         PersistentBlockData var317 = PersistentBlockData.parse(var67);
         if (var317 != null) {
            ConfigValue.rescueplatform_material = var317;
         } else {
            Console.warnConfig("Unknown block data '" + var67 + "'", "Main");
         }
      }

      if (var68 != null) {
         ConfigValue.tntsheep_speed = var68;
      }

      if (var69 != null) {
         ConfigValue.bridge_maxlength = var69;
      }

      if (var70 != null) {
         PersistentBlockData var318 = PersistentBlockData.parse(var70);
         if (var318 != null) {
            ConfigValue.bridge_material = var318;
         } else {
            Console.warnConfig("Unknown block data '" + var70 + "'", "Main");
         }
      }

      if (var71 != null) {
         PersistentBlockData var319 = PersistentBlockData.parse(var71);
         if (var319 != null) {
            ConfigValue.bed_block = var319;
         } else {
            Console.warnConfig("Unknown block data '" + var71 + "'", "Main");
         }
      }

      if (var72 != null) {
         ConfigValue.specialitem_requiredpermission = var72;
      }

      if (var73 != null) {
         ConfigValue.lobby_join_leave_particles = var73;
      }

      if (var74 != null) {
         ConfigValue.lobby_printmapinfo_enabled = var74;
      }

      if (var75 != null && var75.size() >= 1) {
         ConfigValue.lobby_printmapinfo_lines = var75;
      } else {
         ConfigValue.lobby_printmapinfo_lines = Arrays.asList(
            "&7&m=================", "&3%Lobby_PrintMapInfo_ArenaName%: &b{arena}", "&3%Lobby_PrintMapInfo_BuildBy%: &b{madeby}", "&7&m================="
         );
      }

      if (var76 != null) {
         ConfigValue.title_inchat = var76;
      }

      if (var77 != null) {
         ConfigValue.teleporter_countdown_enabled = var77;
      }

      if (var78 != null) {
         ConfigValue.teleporter_countdown = var78;
      }

      if (var79 != null) {
         ConfigValue.timer_enabled = var79;
      }

      if (var80 != null) {
         ConfigValue.timer = var80;
      }

      if (var81 != null) {
         ConfigValue.tracker_delay = var81;
      }

      if (var82 != null) {
         ConfigValue.effects_given_on_trap_trigger = new ArrayList();

         for (String var363 : var82) {
            String[] var313 = var363.split(":");
            if (var313.length == 3) {
               if (StringUtil.isInt(var313[1]) && StringUtil.isInt(var313[2])) {
                  PotionEffectType var314 = PotionEffectType.getByName(var313[0]);
                  if (var314 != null) {
                     ConfigValue.effects_given_on_trap_trigger.add(new PotionEffect(var314, Integer.parseInt(var313[1]), Integer.parseInt(var313[2]) - 1));
                  } else {
                     Console.warnConfig("\"effects-given-on-trap-trigger\": " + var313[0] + " isn't a valid effect type", "Main");
                  }
               } else {
                  Console.warnConfig("\"effects-given-on-trap-trigger\": " + var313[1] + " or " + var313[2] + " isn't a valid number", "Main");
               }
            } else {
               Console.warnConfig("\"effects-given-on-trap-trigger\": \"" + var363 + "\" has " + var313.length + " :, but 3 are needed", "Main");
            }
         }
      }

      if (var83 != null) {
         ConfigValue.traps_resistant_to_explosions = var83;
      }

      if (var84 != null) {
         ConfigValue.allowcommand_stats = var84;
      }

      if (var85 != null) {
         ConfigValue.teamchat_public_prefix_msg = ColorUtil.translateColorCodes(var85);
      }

      if (var86 != null) {
         KickBehaviour var321 = KickBehaviour.fromName(var86);
         if (var321 != null) {
            ConfigValue.autojoin_way = var321;
         }
      }

      if (var87 != null) {
         ConfigValue.autojoin_way_bungeecord_lobby = var87;
      }

      if (var88 != null) {
         ConfigValue.bed_onlydestroyablewith_tnt = var88;
      }

      if (var89 != null) {
         ConfigValue.motd_arena = var89;
      }

      if (var90 != null) {
         Pair var322 = Config.parseHologramEntry(var90);
         if (var322 != null) {
            ConfigValue.entitytype_dealer = var322;
         }
      }

      if (var91 != null || var92 != null) {
         Pair var323 = Config.parseHologramEntry(var92 != null ? var92 : var91);
         if (var323 != null) {
            ConfigValue.entitytype_arenasguistatue = var323;
         }
      }

      if (var93 != null) {
         Pair var324 = Config.parseHologramEntry(var93);
         if (var324 != null) {
            ConfigValue.entitytype_teamselect = var324;
         }
      }

      if (var94 != null) {
         ConfigValue.restart_oncearenaend = var94;
      }

      if (var95 != null) {
         ConfigValue.allowcommand_stats_global = var95;
      }

      ConfigValue.lobby_countdowntitles.clear();
      if (var96 != null) {
         ConfigValue.lobby_countdowntitles.put(9, ColorUtil.translateColorCodes(var96));
      }

      if (var97 != null) {
         ConfigValue.lobby_countdowntitles.put(5, ColorUtil.translateColorCodes(var97));
      }

      if (var98 != null) {
         ConfigValue.lobby_countdowntitles.put(4, ColorUtil.translateColorCodes(var98));
      }

      if (var99 != null) {
         ConfigValue.lobby_countdowntitles.put(3, ColorUtil.translateColorCodes(var99));
      }

      if (var100 != null) {
         ConfigValue.lobby_countdowntitles.put(2, ColorUtil.translateColorCodes(var100));
      }

      if (var101 != null) {
         ConfigValue.lobby_countdowntitles.put(1, ColorUtil.translateColorCodes(var101));
      }

      if (var102 != null) {
         ConfigValue.cloudsystem_enabled = var102;
      }

      if (var103 != null) {
         ConfigValue.cloudsystem_arena = var103;
      }

      if (var104 != null) {
         PerformanceLevel var325 = PerformanceLevel.fromName(var104);
         if (var325 != null) {
            ConfigValue.performance = var325;
         } else {
            Console.warnConfig("Unknown PerformanceLevel '" + var104 + "'", "Main");
         }
      }

      if (var105 != null) {
         ConfigValue.kick_outofarena = var105;
      }

      if (var106 != null) {
         ConfigValue.arenavoting_maxarenas = var106;
      }

      if (var107 != null) {
         ConfigValue.forcestart_time = var107;
      }

      if (var108 != null) {
         ConfigValue.lobby_countdownstart_calculation = var108;
      }

      if (var109 != null) {
         ConfigValue.auto_shorten_countdown_percent = var109;
      }

      if (var110 != null) {
         ConfigValue.auto_shorten_countdown_time = var110;
      }

      if (var111 != null) {
         ConfigValue.lobby_leaveitem_time = var111;
      }

      if (var112 != null) {
         ConfigValue.bed_block_dye = var112;
      }

      if (var113 != null) {
         ConfigValue.notbuildableradius_dealers = var113;
      }

      if (var114 != null) {
         ConfigValue.notbuildableradius_itemspawner = var114;
      }

      if (var115 != null) {
         ConfigValue.notbuildableradius_teamspawn = var115;
      }

      if (var116 != null) {
         ConfigValue.notbuildableradius_enabled = var116;
      }

      if (var117 != null) {
         ConfigValue.inventory_clear = var117;
      }

      if (var118 != null) {
         ConfigValue.minishop_speed = var118;
      }

      if (var119 != null) {
         Optional var326 = Registry.PLAYER_STAT_SET.get(var119);
         if (var326.isPresent()) {
            ConfigValue.ranking_sortation = (PlayerStatSet)var326.get();
         } else {
            Console.warnConfig("Unknown stat set \"" + var119 + "\"", "Main");
         }
      }

      if (var120 != null) {
         HashMap var327 = new HashMap();

         for (de.marcely.bedwars.libraries.configmanager2.objects.Config var380 : var120.getConfigChilds()) {
            var327.put(var380.getName(), var380.getValue());
         }

         ConfigValue.player_picker_placeholder = var327;
      }

      if (var121 != null) {
         ConfigValue.server_joinquitmessage_enabled = var121;
      }

      if (var122 != null) {
         ConfigValue.actionbar_enabled = var122;
      }

      if (var123 != null) {
         ConfigValue.lobby_countdowntitles.put(0, ColorUtil.translateColorCodes(var123));
      }

      String var328;
      if (var124 != null && var124) {
         var328 = var125;
      } else {
         var328 = var126;
      }

      if (var328 != null) {
         StorageType var365 = StorageType.parse(var328);
         if (var365 != null) {
            ConfigValue.storage_type = var365;
         } else {
            Console.warnConfig("Unknown Storage Type \"" + var328 + "\"", "Main");
         }
      }

      if (var132 != null) {
         ConfigValue.bed_hologram_enabled = var132;
      }

      if (var133 != null) {
         ConfigValue.bed_hologram_message_alive = ColorUtil.translateColorCodes(var133);
      }

      if (var134 != null) {
         ConfigValue.drop_only_itemspawner = var134;
      }

      if (var135 != null) {
         ConfigValue.tab_removenonplayers = var135;
      }

      if (var136 != null) {
         ConfigValue.destroyblock_builtbyplayers = var136;
      }

      if (var137 != null) {
         ConfigValue.dateformat = DateTimeFormatterPatterned.of(var137);
      }

      if (var138 != null) {
         PlayerDisplayNameMode var329 = PlayerDisplayNameMode.fromName(var138);
         if (var329 != null) {
            ConfigValue.players_public_displayed_name = var329;
         } else {
            Console.warnConfig("Unknown PlayersPublicDisplayName type '" + var138 + "'", "Main");
         }
      }

      if (var139 != null) {
         ConfigValue.ip_display = var139;
      }

      if (var140 != null) {
         EntityType var330 = BukkitUtil.parseEntityType(var140);
         if (var330 != null) {
            ConfigValue.guarddog_type = var330;
         } else {
            Console.warnConfig("Unknown entitytype '" + var140 + "'", "Main");
         }
      }

      if (var141 != null) {
         ConfigValue.pvplevels_enabled = var141;
      }

      if (var142 != null) {
         ConfigValue.pvplevels_exp_win = var142;
      }

      if (var143 != null) {
         ConfigValue.pvplevels_exp_lose = var143;
      }

      if (var144 != null) {
         ConfigValue.pvplevels_exp_beddestroy = var144;
      }

      if (var145 != null) {
         ConfigValue.pvplevels_exp_killplayer = var145;
      }

      if (var147 != null) {
         ConfigValue.pvplevels_exp_killplayer_lastinteam = var147;
      }

      if (var148 != null) {
         ConfigValue.signblock_enabled = var148;
      }

      if (var149 != null) {
         PersistentBlockData var331 = PersistentBlockData.parse(var149);
         if (var331 != null) {
            ConfigValue.signblock_material = var331;
         } else {
            Console.warnConfig("Unknown block data '" + var149 + "'", "Main");
         }
      }

      if (var150 != null) {
         DyeColor var332 = ColorUtil.parseDyeColor(var150);
         if (var332 != null) {
            ConfigValue.signblock_color_stopped = var332;
         } else {
            Console.warnConfig("Unknown color '" + var150 + "'", "Main");
         }
      }

      if (var151 != null) {
         DyeColor var333 = ColorUtil.parseDyeColor(var151);
         if (var333 != null) {
            ConfigValue.signblock_color_lobby = var333;
         } else {
            Console.warnConfig("Unknown color '" + var151 + "'", "Main");
         }
      }

      if (var152 != null) {
         DyeColor var334 = ColorUtil.parseDyeColor(var152);
         if (var334 != null) {
            ConfigValue.signblock_color_running = var334;
         } else {
            Console.warnConfig("Unknown color '" + var152 + "'", "Main");
         }
      }

      if (var153 != null) {
         DyeColor var335 = ColorUtil.parseDyeColor(var153);
         if (var335 != null) {
            ConfigValue.signblock_color_reseting = var335;
         } else {
            Console.warnConfig("Unknown color '" + var153 + "'", "Main");
         }
      }

      if (var154 != null) {
         ConfigValue.lobby_team_onchange_wearcloth_enabled = var154;
      }

      if (var155 != null) {
         ConfigValue.lobby_team_onchange_wearcloth_materials = new ArrayList();

         for (String var366 : var155) {
            ItemStack var381 = ItemStackUtil.parseItemStack(var366);
            if (var381 != null) {
               ConfigValue.lobby_team_onchange_wearcloth_materials.add(var381);
            } else {
               Console.warnConfig("Unknown material '" + var366 + "'", "Main");
            }
         }
      }

      if (var156 != null) {
         ConfigValue.tnt_autoignite = var156;
      }

      if (var157 != null) {
         ConfigValue.tnt_fuse_time = var157;
      }

      if (var158 != null) {
         ConfigValue.bed_drops_type = var158;
      }

      if (var159 != null) {
         ConfigValue.forcestart_ignoreminplayers = var159;
      }

      if (var160 != null) {
         ConfigValue.natural_mob_spawning_enabled = var160;
      }

      if (var162 != null) {
         Pair var337 = Config.parseHologramEntry(var162);
         if (var337 != null) {
            ConfigValue.entitytype_upgradedealer = var337;
         }
      }

      if (var163 != null) {
         ConfigValue.upgradedealer_title = ColorUtil.translateColorCodes(var163);
      }

      if (var164 != null) {
         ConfigValue.upgrade_spawnsize = var164;
      }

      if (var165 != null) {
         ItemStack var338 = ItemStackUtil.parseItemStack(var165);
         if (var338 != null) {
            ConfigValue.gui_selectteam_teammaterial = var338;
         } else {
            Console.warnConfig("Unknown material '" + var165 + "'", "Main");
         }
      }

      if (var166 != null) {
         ItemStack var339 = ItemStackUtil.parseItemStack(var166);
         if (var339 != null) {
            ConfigValue.gui_selectteam_backgroundmaterial = var339;
         } else {
            Console.warnConfig("Unknown material '" + var166 + "'", "Main");
         }
      }

      if (var167 != null) {
         ConfigValue.gui_selectteam_centered = var167;
      }

      if (var168 != null) {
         ItemStack var340 = ItemStackUtil.parseItemStack(var168);
         if (var340 != null) {
            ConfigValue.gui_achievements_material_unearned = var340;
         } else {
            Console.warnConfig("Unknown material '" + var168 + "'", "Main");
         }
      }

      if (var169 != null) {
         ItemStack var341 = ItemStackUtil.parseItemStack(var169);
         if (var341 != null) {
            ConfigValue.gui_achievements_material_earned = var341;
         } else {
            Console.warnConfig("Unknown material '" + var169 + "'", "Main");
         }
      }

      if (var170 != null) {
         ItemStack var342 = ItemStackUtil.parseItemStack(var170);
         if (var342 != null) {
            ConfigValue.gui_achievements_backgroundmaterial = var342;
         } else {
            Console.warnConfig("Unknown material '" + var170 + "'", "Main");
         }
      }

      if (var171 != null) {
         ConfigValue.gui_achievements_centered = var171;
      }

      if (var172 != null) {
         ItemStack var343 = ItemStackUtil.parseItemStack(var172);
         if (var343 != null) {
            ConfigValue.gui_spectatortp_backgroundmaterial = var343;
         } else {
            Console.warnConfig("Unknown material '" + var172 + "'", "Main");
         }
      }

      if (var173 != null) {
         ConfigValue.gui_spectatortp_centered = var173;
      }

      if (var174 != null) {
         ConfigValue.hunger = var174;
      }

      if (var175 != null) {
         ConfigValue.fall_damage_multiplier = var175;
      }

      if (var176 != null) {
         ConfigValue.interacting_gui = var176;
      }

      if (var177 != null && var177.size() >= 1) {
         ConfigValue.earnachievement_message = var177;
      }

      if (var178 != null && var178.size() >= 1) {
         ConfigValue.explosion_blocks_blacklist = new HashSet();

         for (String var367 : var178) {
            if (!var367.equals("")) {
               Material var382 = MaterialUtil.parseMaterial(var367);
               if (var382 != null) {
                  ConfigValue.explosion_blocks_blacklist.add(var382);
               } else {
                  Console.warnConfig("Unknown material '" + var367 + "'", "Main");
               }
            }
         }
      }

      if (var179 != null) {
         ConfigValue.lobby_endstats_enabled = var179;
      }

      if (var180 != null && var180.size() >= 1) {
         ConfigValue.gui_selectteam_teammaterial_lore = var180;
      }

      if (var181 != null) {
         ConfigValue.gui_selectteam_teammaterial_lore_eachplayer = ColorUtil.translateColorCodes(var181);
      }

      if (var182 != null) {
         ConfigValue.death_skipscreen = var182;
      }

      if (var183 != null) {
         ConfigValue.rescueplatform_nodamage = var183;
      }

      if (var184 != null) {
         ConfigValue.scoreboard_ingame_teamsleft = var184;
      }

      if (var185 != null) {
         ConfigValue.scoreboard_ingame_teamsleft_dead = var185;
      }

      if (var186 != null) {
         ConfigValue.teambalance = var186;
      }

      if (var187 != null) {
         ConfigValue.death_spectate_enabled = var187;
      }

      if (var188 != null) {
         ConfigValue.death_spectate_at_death_location = var188;
      }

      if (var189 != null) {
         ConfigValue.death_spectate_time = var189;
      }

      if (var190 != null) {
         ConfigValue.spectator_changespeed_types.clear();

         for (String var368 : var190) {
            String[] var383 = var368.split(":");
            if (var383.length >= 2) {
               if (StringUtil.isDouble(var383[1])) {
                  ConfigValue.spectator_changespeed_types
                     .add(new de.marcely.bedwars.gui.item.handler.ChangeSpeedItemHandler.SpeedLevel(ColorUtil.translateColorCodes(var383[0]), Float.parseFloat(var383[1])));
               } else {
                  Console.warnConfig("Speed value in a SpeedType isn't a number", "Main");
               }
            } else {
               Console.warnConfig("SpeedTypes requires at least 2 paramter", "Main");
            }
         }
      }

      if (var191 != null) {
         ConfigValue.spectator_nightvision = var191;
      }

      if (var192 != null) {
         ConfigValue.diein_boundary_method = VoidKillMode.BOTTOM_ARENA_BORDER;
      }

      if (var193 != null) {
         ConfigValue.rescueplatform_autobreak_enabled = var193;
      }

      if (var194 != null) {
         ConfigValue.rescueplatform_autobreak_time = var194;
      }

      if (var196 != null) {
         ConfigValue.explosion_canbreakblocks = var196;
      } else if (var195 != null) {
         ConfigValue.explosion_canbreakblocks = var195;
      }

      if (var197 != null) {
         ConfigValue.spawnerhologram_height = (float)var197.doubleValue();
      }

      if (var198 != null) {
         ConfigValue.spawnerhologram_speed = var198;
      }

      if (var200 != null) {
         ConfigValue.explosion_canbreakblocks_breakby_player = var200;
      } else if (var199 != null) {
         ConfigValue.explosion_canbreakblocks_breakby_player = var199;
      }

      if (var201 != null) {
         ConfigValue.placeableblock_whitelist_enabled = var201;
      }

      if (var202 != null) {
         SignModeFormat var346 = SignModeFormat.fromName(var202);
         if (var346 != null) {
            ConfigValue.cloudsystem_extra = var346;
         }
      }

      if (var203 != null) {
         ConfigValue.lobbybreak_enabled = var203;
      }

      if (var204 != null) {
         ConfigValue.lobbybreak_radius = var204;
      }

      if (var205 != null) {
         ConfigValue.coins_enabled = var205;
      }

      if (var206 != null) {
         ConfigValue.coins_give_win = var206;
      }

      if (var207 != null) {
         ConfigValue.coins_give_lose = var207;
      }

      if (var208 != null) {
         ConfigValue.coins_give_beddestroy = var208;
      }

      if (var209 != null) {
         ConfigValue.coins_give_killplayer = var209;
      }

      if (var210 != null) {
         ConfigValue.coins_give_killplayer_lastinteam = var210;
      }

      if (var211 != null) {
         ConfigValue.statssign_line1 = ColorUtil.translateColorCodes(var211);
      }

      if (var212 != null) {
         ConfigValue.statssign_line2 = ColorUtil.translateColorCodes(var212);
      }

      if (var213 != null) {
         ConfigValue.statssign_line3 = ColorUtil.translateColorCodes(var213);
      }

      if (var214 != null) {
         ConfigValue.statssign_line4 = ColorUtil.translateColorCodes(var214);
      }

      if (var215 != null) {
         ConfigValue.giveitems_on_enabled = var215;
      }

      if (var216 != null) {
         ConfigValue.giveitems_on_roundstart.clear();

         for (String var369 : var216) {
            ConfigValue.giveitems_on_roundstart.add(ItemStackUtil.parseItemStack(var369));
         }
      }

      if (var217 != null) {
         ConfigValue.giveitems_on_roundstart_armor.clear();

         for (String var370 : var217) {
            ConfigValue.giveitems_on_roundstart_armor.add(ItemStackUtil.parseItemStack(var370));
         }
      }

      if (var218 != null) {
         ConfigValue.giveitems_on_respawn.clear();

         for (String var371 : var218) {
            ConfigValue.giveitems_on_respawn.add(ItemStackUtil.parseItemStack(var371));
         }
      }

      if (var219 != null) {
         ConfigValue.giveitems_on_respawn_armor.clear();

         for (String var372 : var219) {
            ConfigValue.giveitems_on_respawn_armor.add(ItemStackUtil.parseItemStack(var372));
         }
      }

      if (var220 != null) {
         ConfigValue.language_per_user = var220;
      }

      if (var221 != null) {
         ConfigValue.endlobby_show_kick_time = var221;
      }

      if (var222 != null) {
         ConfigValue.endlobby_countdown_time = var222;
      }

      if (var223 != null) {
         ConfigValue.deathmessage_custom_explosion.clear();

         for (String var373 : var223) {
            ConfigValue.deathmessage_custom_explosion.add(ColorUtil.translateColorCodes(var373));
         }
      }

      if (var224 != null) {
         ConfigValue.deathmessage_custom_fall.clear();

         for (String var374 : var224) {
            ConfigValue.deathmessage_custom_fall.add(ColorUtil.translateColorCodes(var374));
         }
      }

      if (var225 != null) {
         ConfigValue.deathmessage_custom_fire.clear();

         for (String var375 : var225) {
            ConfigValue.deathmessage_custom_fire.add(ColorUtil.translateColorCodes(var375));
         }
      }

      if (var226 != null) {
         ConfigValue.deathmessage_custom_default.clear();

         for (String var376 : var226) {
            ConfigValue.deathmessage_custom_default.add(ColorUtil.translateColorCodes(var376));
         }
      }

      if (var227 != null) {
         ConfigValue.sql_parameters = var227;
      }

      if (var228 != null) {
         ConfigValue.scoreboard_ingame_display_emptyteams = var228;
      }

      ArrayList var355 = new ArrayList();
      if (var229 != null) {
         for (String var384 : var229) {
            Team var387 = Team.getByName(var384);
            if (var387 != null) {
               var355.add(var387);
            } else {
               Console.warnConfig("eachteam-sortation: " + var384 + " isn't a valid team!", "Main");
            }
         }
      }

      Team[] var378 = Team.VALUES;
      int var385 = var378.length;

      for (byte var388 = 0; var388 < var385; var388 += 1) {
         Team var315 = var378[var388];
         if (!var355.contains(var315)) {
            var355.add(var315);
         }
      }

      ConfigValue.eachteam_sortation = var355;
      if (var230 != null) {
         ShopLayoutsPropertiesConfig.shopGuiTitle = Message.ofString(var230);
      }

      if (var231 != null) {
         ShopLayoutsPropertiesConfig.upgradeShopGuiTitle = Message.ofString(var231);
      }

      if (var232 != null) {
         ConfigValue.armor_interactable = var232;
      }

      if (var233 != null) {
         ConfigValue.bed_interactable = var233;
      }

      if (var234 != null) {
         ConfigValue.chat_playing_private = var234;
      }

      if (var235 != null) {
         ConfigValue.executeon_roundstart = var235;
      }

      if (var236 != null) {
         ConfigValue.explosive_multiplier_knockback_y = ConfigValue.explosive_multiplier_knockback_xz = var236;
      }

      if (var238 != null) {
         ConfigValue.explosive_multiplier_knockback_y = var238;
      }

      if (var239 != null) {
         ConfigValue.explosive_multiplier_knockback_xz = var239;
      }

      if (var240 != null) {
         ConfigValue.explosive_multiplier_damage = var240;
      }

      if (var241 != null) {
         ItemStack var356 = ItemStackUtil.parseItemStack(var241);
         if (var356 != null) {
            ConfigValue.fireball_item = var356;
         } else {
            Console.warnConfig("Unknown material '" + var241 + "'", "Main");
         }
      }

      if (var242 != null) {
         ItemStack var357 = ItemStackUtil.parseItemStack(var242);
         if (var357 != null) {
            ConfigValue.magic_milk_item = var357;
         } else {
            Console.warnConfig("Unknown material '" + var242 + "'", "Main");
         }
      }

      if (var243 != null) {
         ConfigValue.customchatmessage_message_placeholder_team_none = ColorUtil.translateColorCodes(var243);
      }

      if (var244 != null) {
         ConfigValue.customchatmessage_message_placeholder_teamcolor_none = ColorUtil.translateColorCodes(var244);
      }

      if (var245 != null) {
         ConfigValue.villager_interact_openshop = var245;
      }

      if (var246 != null) {
         ConfigValue.villager_interact_runcommand = var246;
      }

      if (var247 != null) {
         ConfigValue.villager_interact_runcommand_asop = var247;
      }

      if (var248 != null) {
         ConfigValue.death_spectate_respawnmsg_astitle = var248;
      }

      if (var249 != null) {
         ConfigValue.kick_outofarena_lobby = var249;
      }

      if (var250 != null) {
         ConfigValue.recalculate_ranking_auto_period = var250;
      }

      if (var251 != null) {
         ConfigValue.fireball_yield = var251;
      }

      if (var252 != null) {
         ConfigValue.bed_destroyableby_tnt = var252;
      }

      if (var253 != null) {
         ConfigValue.bridge_needsmaterials = var253;
      }

      if (var254 != null) {
         ConfigValue.display_counting_time = var254;
      }

      if (var255 != null) {
         ConfigValue.display_counting_time_entry_only_nonnull = var255;
      }

      if (var256 != null) {
         ConfigValue.display_counting_time_entry_days = var256;
      }

      if (var257 != null) {
         ConfigValue.display_counting_time_entry_hours = var257;
      }

      if (var258 != null) {
         ConfigValue.display_counting_time_entry_minutes = var258;
      }

      if (var259 != null) {
         ConfigValue.display_counting_time_entry_seconds = var259;
      }

      if (var288 != null) {
         ConfigValue.slimeworldmanager_enabled = var288;
      }

      if (var260 != null) {
         UnusualBlockDropsHandling var358 = UnusualBlockDropsHandling.fromName(var260);
         if (var358 != null) {
            ConfigValue.unusual_blockdrops_handling = var358;
         } else {
            Console.warnConfig("'" + var260 + "' is not a valid option", "Main");
         }
      }

      if (var261 != null) {
         ConfigValue.tab_removeplayers = var261;
      }

      if (var262 != null) {
         if (var262 <= 0) {
            Console.warnConfig("\"regeneration-amount-at-the-same-time\" has to be more than 0, otherwise it'll break the regeneration system", "Main");
         } else {
            ConfigValue.regeneration_amount_at_the_same_time = var262;
         }
      }

      if (var263 != null) {
         ConfigValue.giveeffects_on_respawn = new ArrayList();

         for (String var379 : var263) {
            String[] var386 = var379.split(":");
            if (var386.length == 3) {
               if (StringUtil.isInt(var386[1]) && StringUtil.isInt(var386[2])) {
                  PotionEffectType var389 = PotionEffectType.getByName(var386[0]);
                  if (var389 != null) {
                     ConfigValue.giveeffects_on_respawn.add(new PotionEffect(var389, Integer.parseInt(var386[1]), Integer.parseInt(var386[2]) - 1));
                  } else {
                     Console.warnConfig("\"giveeffects-on-respawn\": " + var386[0] + " isn't a valid effect type", "Main");
                  }
               } else {
                  Console.warnConfig("\"giveeffects-on-respawn\": " + var386[1] + " or " + var386[2] + " isn't a valid number", "Main");
               }
            } else {
               Console.warnConfig("\"giveeffects-on-respawn\": \"" + var379 + "\" has " + var386.length + " :, but 3 are needed", "Main");
            }
         }
      }

      if (var264 != null) {
         ConfigValue.endlobby_flying = var264;
      }

      if (var265 != null) {
         ConfigValue.smart_item_sharing_enabled = var265;
      }

      if (var266 != null && var266.size() >= 1) {
         ConfigValue.prize_loser_commands = var266;
      } else {
         ConfigValue.prize_loser_commands = Collections.singletonList("eco give {name} 5");
      }

      if (var267 != null) {
         ConfigValue.fireball_multiplier_knockback_y = ConfigValue.fireball_multiplier_knockback_xz = var267;
      }

      if (var269 != null) {
         ConfigValue.fireball_multiplier_knockback_y = var269;
      }

      if (var270 != null) {
         ConfigValue.fireball_multiplier_knockback_xz = var270;
      }

      if (var271 != null) {
         ConfigValue.fireball_multiplier_damage = var271;
      }

      if (var272 != null) {
         ConfigValue.language_per_user_requires_permission = var272;
      }

      if (var273 != null) {
         ConfigValue.guarddog_health = var273;
      }

      if (var274 != null) {
         ConfigValue.guarddog_stay_at_base = var274;
      }

      if (var275 != null) {
         ConfigValue.guarddog_prevent_team_damage = var275;
      }

      if (var276 != null) {
         ConfigValue.magic_milk_duration = var276;
      }

      if (var277 != null) {
         ConfigValue.fireball_fly_straight = var277;
      }

      if (var278 != null) {
         ConfigValue.fireball_fly_speed = var278;
      }

      if (var279 != null) {
         ConfigValue.explosion_raycheck = var279;
      }

      if (var280 != null) {
         ConfigValue.block_spreading_enabled = var280;
      }

      if (var281 != null) {
         ConfigValue.rescueplatform_y_difference = var281;
      }

      if (var282 != null) {
         ConfigValue.tntsheep_fuse_time = var282;
      }

      if (var283 != null) {
         ConfigValue.drops_killer_auto_pickup = var283;
      }

      if (var284 != null) {
         ConfigValue.placeholderapi_not_inside_arena = var284;
      }

      if (var285 != null) {
         ConfigValue.placeholderapi_no_team_color = var285;
      }

      if (var286 != null) {
         ConfigValue.blocked_commands = var286.stream().map(String::toLowerCase).collect(FastUtil.toSetCollector());
      }

      if (var146 != null) {
         ConfigValue.pvplevels_exp_killplayer_final = var146;
      }

      if (var287 != null) {
         ConfigValue.destroyable_fire = var287;
      }

      if (var289 != null) {
         ConfigValue.endlobby_tptolobby = var289;
      }

      if (var290 != null) {
         ConfigValue.invisibility_hides_armor = var290;
      }

      if (var291 != null) {
         ConfigValue.spawnerhologram_hide_playerbase = var291;
      }

      if (var292 != null) {
         ConfigValue.teamchat_hint_enabled = var292;
      }

      if (var293 != null) {
         ConfigValue.autojoin_only_send_back = var293;
      }

      if (var294 != null) {
         ConfigValue.block_forming_enabled = var294;
      }

      if (var295 != null) {
         EventPriority var360 = BukkitUtil.parseEventPriority(var295);
         if (var360 != null) {
            ConfigValue.chat_event_listener_priority = var360;
         } else {
            Console.warnConfig("\"chat-event-listener-priority\": Invalid priority \"" + var295 + "\"", "Main");
         }
      }

      if (var296 != null) {
         Material var361 = MaterialUtil.parseMaterial(var296);
         if (var361 != null) {
            ConfigValue.teamchest_block = var361;
         } else {
            Console.warnConfig("\"teamchest-block\": Invalid material \"" + var296 + "\"", "Main");
         }
      }

      if (var297 != null) {
         ConfigValue.auto_cloning_enabled = var297;
      }

      if (var298 != null) {
         ConfigValue.auto_cloning_lobby_arenas_count = var298;
      }

      if (var299 != null) {
         ConfigValue.auto_cloning_max_per_arena = var299;
      }

      if (var300 != null) {
         ConfigValue.auto_cloning_world_prefix = var300;
      }

      if (var237 != null) {
         ConfigValue.explosive_add_knockback_y = var237;
      }

      if (var268 != null) {
         ConfigValue.fireball_add_knockback_y = var268;
      }

      if (var301 != null) {
         ConfigValue.invisibility_hides_armor_extra_particles_count = var301;
      }

      if (var161 != null) {
         ConfigValue.natural_mob_spawning_reasons_whitelist = var161.stream().map(String::toUpperCase).collect(FastUtil.toSetCollector());
      }

      if (var302 != null) {
         ConfigValue.regeneration_region_efficient = var302;
      }

      if (var303 != null) {
         ConfigValue.mongodb_host = var303;
      }

      if (var304 != null) {
         ConfigValue.mongodb_port = var304;
      }

      if (var305 != null) {
         ConfigValue.mongodb_use_ssl = var305;
      }

      if (var306 != null) {
         ConfigValue.mongodb_database = var306;
      }

      if (var307 != null) {
         ConfigValue.mongodb_authenticate = var307;
      }

      if (var308 != null) {
         ConfigValue.mongodb_user = var308;
      }

      if (var309 != null) {
         ConfigValue.mongodb_password = var309;
      }

      if (var310 != null && FilterMode.fromName(var310) != null) {
         ConfigValue.blocked_commands_mode = FilterMode.fromName(var310);
      }

      if (!ConfigValue.customchatmessage_message.contains("{public-prefix}") && !ConfigValue.teamchat_public_prefix_msg.endsWith(" ")) {
         ConfigValue.customchatmessage_message = "{public-prefix}" + ConfigValue.customchatmessage_message;
         ConfigValue.teamchat_public_prefix_msg = ConfigValue.teamchat_public_prefix_msg + " ";
      }

      var0.getFile().delete();
      return var1;
   }
}
