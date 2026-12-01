package de.marcely.bedwars.command.admin;

import de.marcely.bedwars.network.web.WebServiceCommunication.ConnectReason;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import java.util.Collections;
import java.util.List;
import org.bukkit.command.CommandSender;
import de.marcely.bedwars.command.BaseCommandHandler;
import de.marcely.bedwars.core.Service;
import de.marcely.bedwars.message.Message;
import de.marcely.bedwars.message.Messages;

public final class CheckUpdateCommand extends BaseCommandHandler {
   public void onFire(CommandSender var1, String var2, String[] var3) {
      if (Service.webServiceCommunication.isRunning()) {
         Message.of(Messages.InWork_Job).send(var1);
      } else {
         Service.webServiceCommunication.start(ConnectReason.CHECK_UPDATE, var1);
         Message.of(Messages.Search_Update).send(var1);
      }
   }

   @Nullable
   public List<String> onAutocomplete(CommandSender var1, String[] var2) {
      return Collections.emptyList();
   }
}
