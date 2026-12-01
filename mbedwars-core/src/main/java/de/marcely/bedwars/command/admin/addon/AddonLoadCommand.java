package de.marcely.bedwars.command.admin.addon;

import de.marcely.bedwars.api.BedwarsAPI;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import java.io.File;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.plugin.Plugin;
import de.marcely.bedwars.command.BaseCommandHandler;
import de.marcely.bedwars.compat.BukkitUtil;
import de.marcely.bedwars.core.Files;
import de.marcely.bedwars.message.Message;
import de.marcely.bedwars.message.Messages;
import de.marcely.bedwars.util.StringUtil;

public final class AddonLoadCommand extends BaseCommandHandler {
   public void onFire(CommandSender var1, String var2, String[] var3) {
      if (var3.length == 0) {
         Message.of(Messages.Usage).withPlaceholder("usage", var2).send(var1);
      } else {
         String var4 = String.join(" ", var3);
         if (!var4.toLowerCase().endsWith(".jar")) {
            var4 = var4 + ".jar";
         }

         File var5 = new File(Files.addonsDir, var4);
         if (!var5.exists()) {
            Message.of(Messages.Addon_Load_Unknown).withPlaceholder("folder", Files.addonsDir.getAbsolutePath()).send(var1);
         } else if (!var5.isFile()) {
            Message.of(Messages.Addon_Load_Not).send(var1);
         } else {
            try {
               Plugin var6 = BukkitUtil.loadPlugin(var5);
               if (var6 == null) {
                  Message.of(Messages.Error_Occurred).send(var1);
                  return;
               }

               if (var6.isEnabled()) {
                  Message.of(Messages.Addon_Load_Already).send(var1);
                  return;
               }

               var6.onLoad();
               Bukkit.getPluginManager().enablePlugin(var6);
               String var7 = BedwarsAPI.getAddonAPI()
                  .getAll()
                  .stream()
                  .filter(var1x -> var1x.getPlugin().equals(var6))
                  .map(var0 -> var0.getName())
                  .findFirst()
                  .orElse(var6.getName());
               Message.of(Messages.Addon_Load).withPlaceholder("addon", var7).send(var1);
            } catch (Exception var8) {
               if (var8.getMessage() != null && var8.getMessage().contains("already initialized")) {
                  Message.of(Messages.Addon_Load_Already).send(var1);
                  return;
               }

               Message.of(Messages.Error_Occurred).send(var1);
               var8.printStackTrace();
            }
         }
      }
   }

   @Nullable
   public List<String> onAutocomplete(CommandSender var1, String[] var2) {
      return var2.length == 0 ? listAddonJarNames() : completeAddonJarNames(String.join(" ", var2), var2.length - 1);
   }

   private static List<String> listAddonJarNames() {
      return Arrays.stream(Files.addonsDir.listFiles())
         .filter(var0 -> var0.isFile() && var0.getName().toLowerCase().endsWith(".jar"))
         .map(var0 -> var0.getName())
         .collect(Collectors.toList());
   }

   private static List<String> completeAddonJarNames(String var0, int var1) {
      String var2 = var0.toLowerCase();
      return Arrays.stream(Files.addonsDir.listFiles())
         .filter(var1x -> var1x.isFile() && var1x.getName().toLowerCase().endsWith(".jar") && var1x.getName().startsWith(var2))
         .map(var1x -> StringUtil.split(var1x.getName(), ' ')[var1])
         .collect(Collectors.toList());
   }
}
