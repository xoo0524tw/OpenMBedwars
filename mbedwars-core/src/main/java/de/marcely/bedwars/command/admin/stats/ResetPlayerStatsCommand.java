package de.marcely.bedwars.command.admin.stats;

import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import de.marcely.bedwars.MBedwars;
import de.marcely.bedwars.arena.stats.PlayerStats;
import de.marcely.bedwars.command.BaseCommandHandler;
import de.marcely.bedwars.core.Service;
import de.marcely.bedwars.message.Message;
import de.marcely.bedwars.message.Messages;
import de.marcely.bedwars.storage.StoragePurgeHelper;
import de.marcely.bedwars.util.StringUtil;

public final class ResetPlayerStatsCommand extends BaseCommandHandler {
   private final byte confirmTimeoutSeconds = 10;
   private final List<CommandSender> pendingConfirmations = new ArrayList<>();

   public void onFire(CommandSender var1, String var2, String[] var3) {
      if (var3.length < 1) {
         Message.of(Messages.Usage).withPlaceholder("usage", var2).send(var1);
      } else {
         String var4 = var3[0];
         long var5 = System.currentTimeMillis();
         if (StringUtil.isUuid(var4)) {
            this.resolveUsernameAndPrompt(var1, UUID.fromString(var4), "?", var5);
         } else {
            Service.playerStatsStorage.fetchByNameAsync(var4, var5x -> {
               if (!var5x.isPresent()) {
                  Message.of(Messages.NotFound_Player).withPlaceholder("player", var4).withPlaceholder("sec", (byte)10).send(var1);
               } else {
                  this.resolveUsernameAndPrompt(var1, ((PlayerStats)var5x.get()).getPlayerUUID(), var4, var5);
               }
            });
         }
      }
   }

   private void resolveUsernameAndPrompt(CommandSender var1, UUID var2, String var3, long var4) {
      Service.playerPropertiesStorage.getOrLoadSync(var2, var6 -> {
         String var7 = var6.get("bedwars:username").orElse(var3);
         if (var7 == null) {
            Player var8 = Bukkit.getPlayer(var2);
            if (var8 != null) {
               var7 = var8.getName();
            }
         }

         this.confirmAndResetStats(var1, var2, var7, var4);
      });
   }

   private void confirmAndResetStats(CommandSender var1, UUID var2, String var3, long var4) {
      if (!this.pendingConfirmations.remove(var1)) {
         Message.of(Messages.PlayerData_Stats_ResetPlayer_Warning).withPlaceholder("player", var3).withPlaceholder("sec", (byte)10).send(var1);
         this.pendingConfirmations.add(var1);
         Bukkit.getScheduler().runTaskLater(MBedwars.instance, () -> this.pendingConfirmations.remove(var1), 200L);
      } else {
         StoragePurgeHelper.purgePlayer(
            var1,
            var2,
            true,
            false,
            false,
            false,
            var4x -> Message.of(Messages.PlayerData_Stats_ResetPlayer_Complete).withPlaceholder("player", var3).withPlaceholder("time", StringUtil.formatNumber((System.currentTimeMillis() - var4) / 1000.0) + "s").send(var1)
         );
      }
   }

   @Nullable
   public List<String> onAutocomplete(CommandSender var1, String[] var2) {
      return var2.length == 1 ? this.completePlayers() : Collections.emptyList();
   }
}
