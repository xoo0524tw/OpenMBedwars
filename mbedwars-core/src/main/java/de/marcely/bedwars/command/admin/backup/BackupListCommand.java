package de.marcely.bedwars.command.admin.backup;

import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.attribute.BasicFileAttributes;
import java.time.ZoneOffset;
import java.util.Collections;
import java.util.List;
import org.bukkit.ChatColor;
import org.bukkit.command.CommandSender;
import de.marcely.bedwars.command.BaseCommandHandler;
import de.marcely.bedwars.config.BackupFile;
import de.marcely.bedwars.message.Message;
import de.marcely.bedwars.message.Messages;
import de.marcely.bedwars.util.StringUtil;

public final class BackupListCommand extends BaseCommandHandler {
   public void onFire(CommandSender var1, String var2, String[] var3) {
      BackupFile[] var4 = BackupFile.getAll();
      var1.sendMessage("");
      Message.of(Messages.Backup_List).send(var1);

      for (BackupFile var8 : var4) {
         try {
            BasicFileAttributes var9 = Files.readAttributes(var8.getFile().toPath(), BasicFileAttributes.class);
            var1.sendMessage(
               " "
                  + ChatColor.AQUA
                  + var8.getName()
                  + " "
                  + ChatColor.DARK_AQUA
                  + " "
                  + StringUtil.formatByteSize(var8.getFile().length())
                  + " "
                  + ChatColor.GRAY
                  + StringUtil.formatDate(var9.creationTime().toInstant().atZone(ZoneOffset.systemDefault()))
            );
         } catch (IOException var10) {
            var10.printStackTrace();
         }
      }

      var1.sendMessage("");
   }

   @Nullable
   public List<String> onAutocomplete(CommandSender var1, String[] var2) {
      return Collections.emptyList();
   }

   public Integer getContentAmount(CommandSender var1) {
      return BackupFile.getAll().length;
   }
}
