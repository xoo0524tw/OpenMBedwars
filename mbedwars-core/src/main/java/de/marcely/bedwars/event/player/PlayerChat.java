package de.marcely.bedwars.event.player;

import de.marcely.bedwars.compat.wrapper.WAsyncChatEvent.FormatBuilder;
import de.marcely.bedwars.api.arena.ArenaStatus;
import de.marcely.bedwars.api.arena.Team;
import de.marcely.bedwars.api.player.DefaultPlayerAchievement;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.Helper;
import java.util.Iterator;
import java.util.Optional;
import java.util.function.Consumer;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import de.marcely.bedwars.arena.Arena;
import de.marcely.bedwars.arena.spectator.Spectator;
import de.marcely.bedwars.arena.stats.PlayerRecord;
import de.marcely.bedwars.compat.BukkitUtil;
import de.marcely.bedwars.compat.wrapper.WAsyncChatEvent;
import de.marcely.bedwars.config.ConfigValue;
import de.marcely.bedwars.core.Console;
import de.marcely.bedwars.core.Service;
import de.marcely.bedwars.hook.misc.EssentialsGroupManager;
import de.marcely.bedwars.hook.HookTarget;
import de.marcely.bedwars.hook.placeholder.PlaceholderReplacer;
import de.marcely.bedwars.message.Message;
import de.marcely.bedwars.message.Messages;
import de.marcely.bedwars.util.StringUtil;

public final class PlayerChat implements Consumer<WAsyncChatEvent> {
   @Override
   public void accept(WAsyncChatEvent var1) {
      this.onAsyncChat(var1);
   }

   public void onAsyncChat(WAsyncChatEvent var1) {
      Player var2 = var1.getPlayer();
      PlayerRecord var3 = Service.arenasContainer.getPlayerRecord(var2);
      if (var3 == null) {
         Spectator var10 = Service.spectatorsContainer.getSpectator(var2);
         if (var10 != null) {
            Arena var11 = var10.getInternalArena();
            if (!ConfigValue.customchatmessage_spectator_public) {
               Iterator var14 = var1.getRecipients();

               while (var14.hasNext()) {
                  Spectator var17 = Service.spectatorsContainer.getSpectator((Player)var14.next());
                  if (var17 == null || var17.getInternalArena() != var11 || var11.getPlayersHandler().contains(var17.getPlayer())) {
                     var14.remove();
                  }
               }
            }

            if (ConfigValue.customchatmessage_spectator_enabled) {
               applyFormat(buildSpectatorChatFormatter(var1, var2));
            }
         } else {
            if (ConfigValue.chat_others_unvisible) {
               Iterator var12 = var1.getRecipients();

               while (var12.hasNext()) {
                  Player var15 = (Player)var12.next();
                  if (Service.arenasContainer.isPlaying(var15) || Service.spectatorsContainer.isSpectating(var15)) {
                     var12.remove();
                  }
               }
            }

            if (ConfigValue.customchatmessage_enabled && !ConfigValue.customchatmessage_onlyfor_players) {
               applyFormat(buildPlayerChatFormatter(var1, null, var2, null, false));
            }
         }
      } else {
         Arena var4 = var3.getArena();
         Team var5 = var3.getTeam();
         if (ConfigValue.chat_playing_private) {
            Iterator var6 = var1.getRecipients();

            while (var6.hasNext()) {
               Player var7 = (Player)var6.next();
               Arena var8 = Service.arenasContainer.getArenaByPlayer(var7);
               if (var8 == null) {
                  Spectator var9 = Service.spectatorsContainer.getSpectator(var7);
                  if (var9 != null) {
                     var8 = (Arena)var9.getArena().getNative();
                  }
               }

               if (var8 == null || var8 != var4) {
                  var6.remove();
               }
            }
         }

         if (var4.getStatus() == ArenaStatus.RUNNING) {
            boolean var13 = false;
            if (ConfigValue.teamchat_enabled) {
               if (var4.getPlayersPerTeam() <= 1) {
                  sendHintIfCooldownElapsed(var2, "bedwars:teamchat_solo_hint_time", () -> Message.of(Messages.TeamChat_Disabled_Solo_Hint).send(var2));
               } else {
                  var13 = var1.stripPrefix(ConfigValue.teamchat_public_prefix);
                  if (var13) {
                     if (!ConfigValue.customchatmessage_enabled) {
                        var1.prependMessage(ConfigValue.teamchat_public_prefix_msg + ChatColor.WHITE);
                     }
                  } else {
                     Iterator var16 = var1.getRecipients();

                     while (var16.hasNext()) {
                        Player var18 = (Player)var16.next();
                        PlayerRecord var19 = var4.getPlayersHandler().getRecord(var18);
                        if (var19 == null || var19.getTeam() != var5) {
                           var16.remove();
                        }
                     }

                     sendHintIfCooldownElapsed(var2, "bedwars:teamchat_use_hint_time", () -> Message.of(Messages.TeamChat_Enabled_Hint).withPlaceholder("tag", ConfigValue.teamchat_public_prefix).send(var2));
                  }
               }
            }

            if (ConfigValue.customchatmessage_enabled) {
               applyFormat(buildPlayerChatFormatter(var1, var4, var2, var5, var13));
            }
         } else if (var4.getStatus().isLobby()) {
            if (ConfigValue.customchatmessage_enabled) {
               applyFormat(buildPlayerChatFormatter(var1, var4, var2, var5, false));
            }

            if (var4.getStatus() == ArenaStatus.END_LOBBY && var1.getPlainMessage().equalsIgnoreCase("gg")) {
               Service.playerAchievementsStorage.getOrLoadSync(var2, var0 -> var0.earn(DefaultPlayerAchievement.WRITE_GG_IN_ENDLOBBY));
            }
         }
      }
   }

   private static void applyFormat(FormatBuilder var0) {
      try {
         var0.apply();
      } catch (RuntimeException var2) {
         Console.warn("Failed to apply the illegal chat format. Make sure to remove or escape to % characters");
      }
   }

   private static FormatBuilder buildChatFormatter(WAsyncChatEvent var0, Player var1, String var2, @Nullable Consumer<PlaceholderReplacer> var3) {
      var2 = Helper.get().replacePAPIPlaceholders(var2, var1);
      FormatBuilder var4 = var0.createFormatBuilder(var2);
      var4.replacePlaceholders(
         var2x -> var2x.set("name", () -> BukkitUtil.getPlayerDisplayName(var1))
            .set(
               "essentialsgroupmanager",
               () -> Service.hookManager.isHooked(HookTarget.EssentialsGroupManager) ? ((EssentialsGroupManager)Service.hookManager.getHook(EssentialsGroupManager.class)).getPlayerGroup(var1) : "Missing EGM"
            )
            .set("message", var4::getMessage)
      );
      var4.escapeFormat();
      var4.replacePlaceholders(var2x -> {
         var2x.set("chat", var4::getFormat);
         if (var3 != null) {
            var3.accept(var2x);
         }
      });
      return var4;
   }

   private static FormatBuilder buildPlayerChatFormatter(WAsyncChatEvent var0, @Nullable Arena var1, Player var2, @Nullable Team var3, boolean var4) {
      Consumer<PlaceholderReplacer> var5 = var2x -> var2x.set("team", () -> var3 != null ? var3.getDisplayName() : ConfigValue.customchatmessage_message_placeholder_team_none)
         .set("teamcolor", () -> var3 != null ? var3.getBungeeChatColor().toString() : ConfigValue.customchatmessage_message_placeholder_teamcolor_none)
         .set("team-initials", () -> var3 != null ? var3.getInitials() : ConfigValue.customchatmessage_message_placeholder_team_none)
         .set("public-prefix", var4 ? ConfigValue.teamchat_public_prefix_msg : "");
      return var1 != null && var1.getStatus() == ArenaStatus.LOBBY && !ConfigValue.customchatmessage_message_lobby.equalsIgnoreCase("EQUALLY")
         ? buildChatFormatter(var0, var2, ConfigValue.customchatmessage_message_lobby, var5)
         : buildChatFormatter(var0, var2, ConfigValue.customchatmessage_message, var5);
   }

   private static FormatBuilder buildSpectatorChatFormatter(WAsyncChatEvent var0, Player var1) {
      return buildChatFormatter(var0, var1, ConfigValue.customchatmessage_spectator_message, null);
   }

   private static void sendHintIfCooldownElapsed(Player var0, String var1, Runnable var2) {
      if (ConfigValue.teamchat_hint_enabled) {
         Service.playerPropertiesStorage.getOrLoad(var0, var2x -> {
            Runnable var3 = () -> {
               var2x.set(var1, "" + System.currentTimeMillis());
               var2.run();
            };
            Optional var4 = var2x.get(var1);
            if (!var4.isPresent()) {
               var3.run();
            } else {
               Long var5 = StringUtil.parseLong((String)var4.get());
               if (var5 == null || System.currentTimeMillis() - var5 >= 108000000L) {
                  var3.run();
               }
            }
         });
      }
   }
}
