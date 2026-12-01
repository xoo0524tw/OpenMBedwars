package de.marcely.bedwars.command.admin.stats;

import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import de.marcely.bedwars.MBedwars;
import de.marcely.bedwars.command.BaseCommandHandler;
import de.marcely.bedwars.message.Message;
import de.marcely.bedwars.message.Messages;
import de.marcely.bedwars.storage.StoragePurgeHelper;
import de.marcely.bedwars.util.StringUtil;

public final class ResetAllPlayerStatsCommand extends BaseCommandHandler {
   private final byte confirmTimeoutSeconds = 10;
   private final List<CommandSender> pendingConfirmations = new ArrayList<>();

   public void onFire(CommandSender var1, String var2, String[] var3) {
      if (!this.pendingConfirmations.remove(var1)) {
         Message.of(Messages.PlayerData_Stats_ResetAllPlayer_Warning).withPlaceholder("sec", (byte)10).send(var1);
         this.pendingConfirmations.add(var1);
         Bukkit.getScheduler().runTaskLater(MBedwars.instance, () -> this.pendingConfirmations.remove(var1), 200L);
      } else {
         long var4 = System.currentTimeMillis();
         StoragePurgeHelper.purgeAll(
            var1,
            true,
            false,
            false,
            false,
            null,
            var3x -> Message.of(Messages.PlayerData_Stats_ResetAllPlayer_Complete).withPlaceholder("time", StringUtil.formatNumber((System.currentTimeMillis() - var4) / 1000.0) + "s").send(var1)
         );
      }
   }

   @Nullable
   public List<String> onAutocomplete(CommandSender var1, String[] var2) {
      return Collections.emptyList();
   }
}
