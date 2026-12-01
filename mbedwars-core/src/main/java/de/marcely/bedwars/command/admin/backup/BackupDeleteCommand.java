package de.marcely.bedwars.command.admin.backup;

import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import java.util.Collections;
import java.util.List;
import org.bukkit.command.CommandSender;
import de.marcely.bedwars.command.BaseCommandHandler;
import de.marcely.bedwars.config.BackupFile;
import de.marcely.bedwars.message.Message;
import de.marcely.bedwars.message.Messages;

public final class BackupDeleteCommand extends BaseCommandHandler {
   public void onFire(CommandSender var1, String var2, String[] var3) {
      if (var3.length < 1) {
         Message.of(Messages.Usage).withPlaceholder("usage", var2).send(var1);
      } else {
         BackupFile var4 = new BackupFile(var3[0]);
         if (!var4.getFile().exists()) {
            Message.of(Messages.Backup_Unknown).withPlaceholder("name", var4.getName()).send(var1);
         } else {
            var4.getFile().delete();
            Message.of(Messages.Backup_Delete_Success).withPlaceholder("name", var4.getName()).send(var1);
         }
      }
   }

   @Nullable
   public List<String> onAutocomplete(CommandSender var1, String[] var2) {
      if (var2.length == 0) {
         return this.completeBackups();
      } else {
         return var2.length == 1 ? this.completeBackups(var2[0]) : Collections.emptyList();
      }
   }
}
