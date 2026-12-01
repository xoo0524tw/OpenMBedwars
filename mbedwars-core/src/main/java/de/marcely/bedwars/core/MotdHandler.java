package de.marcely.bedwars.core;

import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.server.ServerListPingEvent;
import de.marcely.bedwars.arena.Arena;
import de.marcely.bedwars.arena.ArenaData;
import de.marcely.bedwars.compat.Version;
import de.marcely.bedwars.config.ConfigValue;
import de.marcely.bedwars.hook.placeholder.PlaceholderReplacer;
import de.marcely.bedwars.message.Message;
import de.marcely.bedwars.message.Messages;
import de.marcely.bedwars.util.StringUtil;

public final class MotdHandler implements Listener {
   public static void registerListener() {
      Service.arenasContainer.addListener((var0, var1) -> {
         if (ConfigValue.motd_enabled) {
            Arena var2 = Service.arenasContainer.resolveLocalArena(ConfigValue.motd_arena);
            if (var2 == null || var2 == var0) {
               Version.getHandler().setMotd(formatMotd(var2));
            }
         }
      });
   }

   @EventHandler
   public void onServerListPing(ServerListPingEvent var1) {
      if (ConfigValue.motd_enabled) {
         var1.setMotd(formatMotd(Service.arenasContainer.resolveLocalArena(ConfigValue.motd_arena)));
      }
   }

   private static String formatMotd(@Nullable Arena var0) {
      String var1 = "??";
      String var2 = "??";
      String var3 = "??";
      String var4 = "??";
      String var5 = "??";
      if (var0 != null) {
         var1 = var0.getDisplayName();
         var2 = var0.getStatus().getSignName();
         var3 = var0.getStatus().name();
         var4 = StringUtil.formatNumber(var0.getPlayersCount());
         var5 = StringUtil.formatNumber(var0.getMaxPlayers());
      } else if (ArenaData.isAnyLoading()) {
         var1 = Message.of(Messages.Motd_Loading).done();
      }

      StringBuilder var6 = new StringBuilder();
      var6.append(ConfigValue.motd_line1);
      if (!ConfigValue.motd_line2.isEmpty()) {
         var6.append("\n" + ConfigValue.motd_line2);
      }

      return PlaceholderReplacer.of(var6.toString()).set("arena", var1).set("status", var2).set("statusname", var3).set("players", var4).set("maxplayers", var5).done();
   }
}
