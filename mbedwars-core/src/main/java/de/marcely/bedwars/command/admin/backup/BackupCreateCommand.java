package de.marcely.bedwars.command.admin.backup;

import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import java.util.Collections;
import java.util.List;
import org.bukkit.command.CommandSender;
import de.marcely.bedwars.command.BaseCommandHandler;
import de.marcely.bedwars.config.BackupFile;
import de.marcely.bedwars.message.Message;
import de.marcely.bedwars.message.Messages;

public final class BackupCreateCommand extends BaseCommandHandler {
   public void onFire(CommandSender var1, String var2, String[] var3) {
      if (var3.length < 1) {
         Message.of(Messages.Usage).withPlaceholder("usage", var2).send(var1);
      } else {
         BackupFile var4 = new BackupFile(var3[0]);
         if (var4.getFile().exists()) {
            Message.of(Messages.Backup_Create_Exists).withPlaceholder("name", var4.getName()).send(var1);
         } else {
            double var5 = var4.create().longValue() / 1000.0;
            Message.of(Messages.Backup_Create_Success).withPlaceholder("name", var4.getName()).withPlaceholder("time", "" + var5).send(var1);
         }
      }
   }

   @Nullable
   public List<String> onAutocomplete(CommandSender var1, String[] var2) {
      return Collections.emptyList();
   }
}
