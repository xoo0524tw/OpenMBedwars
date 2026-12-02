package de.marcely.bedwars.command.admin.tools;

import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import java.util.Collections;
import java.util.List;
import org.bukkit.command.CommandSender;
import de.marcely.bedwars.command.BaseCommandHandler;
import de.marcely.bedwars.message.Message;
import de.marcely.bedwars.message.Messages;
import de.marcely.bedwars.util.Util;

public final class ToolsRecalcStatsCommand extends BaseCommandHandler {
   public void onFire(CommandSender var1, String var2, String[] var3) {
      long var4 = System.currentTimeMillis();
      Util.updateAllRankings(() -> Message.of(Messages.RecalculateStats_Done).withPlaceholder("time", "" + (System.currentTimeMillis() - var4) / 1000.0).send(var1));
   }

   @Nullable
   public List<String> onAutocomplete(CommandSender var1, String[] var2) {
      return Collections.emptyList();
   }
}
