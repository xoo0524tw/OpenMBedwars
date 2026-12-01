package de.marcely.bedwars.command.admin.addon;

import de.marcely.bedwars.api.BedwarsAPI;
import de.marcely.bedwars.api.BedwarsAddon;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import java.io.File;
import java.lang.reflect.Method;
import java.util.Collections;
import java.util.List;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.java.JavaPlugin;
import de.marcely.bedwars.command.BaseCommandHandler;
import de.marcely.bedwars.core.Files;
import de.marcely.bedwars.message.Message;
import de.marcely.bedwars.message.Messages;

public final class AddonUnloadCommand extends BaseCommandHandler {
   public void onFire(CommandSender var1, String var2, String[] var3) {
      if (var3.length == 0) {
         Message.of(Messages.Usage).withPlaceholder("usage", var2).send(var1);
      } else {
         BedwarsAddon var4 = BedwarsAPI.getAddonAPI().getByName(var3[0]);
         Plugin var5 = null;
         if (var4 == null) {
            var5 = Bukkit.getPluginManager().getPlugin(var3[0]);
            if (var5 == null) {
               Message.of(Messages.Addon_Unload_NotFound).withPlaceholder("addon", var3[0]).send(var1);
               return;
            }

            BedwarsAddon[] var6 = BedwarsAPI.getAddonAPI().getByPlugin(var5);
            if (var6.length == 0) {
               boolean var7 = true;
               if (!(var5 instanceof JavaPlugin)) {
                  var7 = false;
               } else {
                  try {
                     Method var8 = JavaPlugin.class.getDeclaredMethod("getFile");
                     var8.setAccessible(true);
                     File var9 = (File)var8.invoke(var5);
                     if (!var9.getParentFile().equals(Files.addonsDir)) {
                        var7 = false;
                     }
                  } catch (Exception var10) {
                     var10.printStackTrace();
                     var7 = false;
                  }
               }

               if (!var7) {
                  Message.of(Messages.Addon_Unload_NotAddon).withPlaceholder("plugin", var5.getName()).send(var1);
                  return;
               }
            } else {
               var4 = var6[0];
            }
         } else {
            var5 = var4.getPlugin();
         }

         Bukkit.getPluginManager().disablePlugin(var5);
         Message.of(Messages.Addon_Unload).withPlaceholder("addon", var4 != null ? var4.getName() : var5.getName()).send(var1);
      }
   }

   @Nullable
   public List<String> onAutocomplete(CommandSender var1, String[] var2) {
      if (var2.length == 0) {
         return this.completeArenasGuiLayouts();
      } else {
         return var2.length == 1 ? this.completeArenasGuiLayouts(var2[0]) : Collections.emptyList();
      }
   }
}
