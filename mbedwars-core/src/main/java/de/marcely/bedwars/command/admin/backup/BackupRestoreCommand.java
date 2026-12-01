package de.marcely.bedwars.command.admin.backup;

import de.marcely.bedwars.api.BedwarsAPI;
import de.marcely.bedwars.api.BedwarsAddon;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.plugin.Plugin;
import de.marcely.bedwars.MBedwars;
import de.marcely.bedwars.command.BaseCommandHandler;
import de.marcely.bedwars.config.BackupFile;
import de.marcely.bedwars.message.Message;
import de.marcely.bedwars.message.Messages;

public final class BackupRestoreCommand extends BaseCommandHandler {
   private final List<CommandSender> pendingConfirmations = new ArrayList<>();

   public void onFire(CommandSender var1, String var2, String[] var3) {
      if (var3.length < 1) {
         Message.of(Messages.Usage).withPlaceholder("usage", var2).send(var1);
      } else {
         BackupFile var4 = new BackupFile(var3[0]);
         if (!var4.getFile().exists()) {
            Message.of(Messages.Backup_Unknown).withPlaceholder("name", var4.getName()).send(var1);
         } else if (!this.pendingConfirmations.remove(var1)) {
            Message.of(Messages.Backup_Restore_Ask).withPlaceholder("name", var4.getName()).send(var1);
            this.pendingConfirmations.add(var1);
            Bukkit.getScheduler().runTaskLater(MBedwars.instance, () -> this.pendingConfirmations.remove(var1), 200L);
         } else {
            long var5 = System.currentTimeMillis();
            ArrayList<BedwarsAddon> var7 = new ArrayList<>(BedwarsAPI.getAddonAPI().getAll());

            for (BedwarsAddon var9 : var7) {
               Bukkit.getPluginManager().disablePlugin(var9.getPlugin());
            }

            Bukkit.getPluginManager().disablePlugin(MBedwars.instance);
            var4.restore();
            Bukkit.getPluginManager().enablePlugin(MBedwars.instance);
            IdentityHashMap<Plugin, BedwarsAddon[]> var11 = new IdentityHashMap<>();

            for (BedwarsAddon var10 : var7) {
               if (!var11.containsKey(var10.getPlugin())) {
                  var11.put(var10.getPlugin(), var7.stream().filter(var1x -> var1x.getPlugin().equals(var10.getPlugin())).toArray(BedwarsAddon[]::new));
               }
            }

            for (Plugin var15 : var11.keySet()) {
               Bukkit.getPluginManager().enablePlugin(var15);
            }

            double var14 = (System.currentTimeMillis() - var5) / 1000.0;
            Message.of(Messages.Backup_Restore_Success).withPlaceholder("name", var4.getName()).withPlaceholder("time", "" + var14).send(var1);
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
