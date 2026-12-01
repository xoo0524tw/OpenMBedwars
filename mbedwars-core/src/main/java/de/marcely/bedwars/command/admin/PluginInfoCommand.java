package de.marcely.bedwars.command.admin;

import de.marcely.bedwars.api.BedwarsAPI;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.bukkit.ChatColor;
import org.bukkit.command.CommandSender;
import de.marcely.bedwars.MBedwars;
import de.marcely.bedwars.command.BaseCommandHandler;
import de.marcely.bedwars.core.Service;
import de.marcely.bedwars.message.Message;
import de.marcely.bedwars.message.Messages;
import de.marcely.bedwars.util.Util;

public final class PluginInfoCommand extends BaseCommandHandler {
   public void onFire(CommandSender var1, String var2, String[] var3) {
      var1.sendMessage("");
      var1.sendMessage(ChatColor.DARK_AQUA + "▓ " + ChatColor.AQUA + Message.of(Messages.Info_MadeBy).done(var1) + ": Marcel Seibel");
      var1.sendMessage(ChatColor.DARK_AQUA + "▓ " + ChatColor.AQUA + Message.of(Messages.Info_SpecialThanks).done(var1) + ": Christian Azzam");
      var1.sendMessage(ChatColor.DARK_AQUA + "▓ " + ChatColor.AQUA + Message.of(Messages.Info_Website).done(var1) + ": https://mbedwars.com or https://seibel.dev");
      var1.sendMessage(
         ChatColor.DARK_AQUA
            + "▓ "
            + ChatColor.AQUA
            + Message.of(Messages.Info_Version).done(var1)
            + ": "
            + MBedwars.getVersion()
            + " (API v"
            + BedwarsAPI.getAPIVersion()
            + ")"
      );
      var1.sendMessage(ChatColor.DARK_AQUA + "▓ " + ChatColor.AQUA + Message.of(Messages.Info_NewestVersion).done(var1) + ": " + Service.webServiceCommunication.getLatestVersion());
      var1.sendMessage("");
      StringBuilder var4 = new StringBuilder("" + ChatColor.YELLOW + ChatColor.BOLD + "NOTE: " + ChatColor.GRAY);
      var4.append("First of all thanks for using this plugin.\n");
      var4.append("It took me multiple thousands of hours, more than 6 years and over 220 massive updates to create and modify this plugin to its best.\n");
      var4.append(
         "Are you a happy user and would love to see more updates in the future? Feel free to leave a tip ☕ " + ChatColor.YELLOW + "paypal.me/Marcel1199\n"
      );
      var4.append("\n");
      var4.append("" + ChatColor.DARK_GRAY + ChatColor.ITALIC + '"' + this.getRandomJoke() + '"' + ChatColor.DARK_GRAY + " - A random joke");
      var1.sendMessage(var4.toString());
   }

   public String getRandomJoke() {
      ArrayList var1 = new ArrayList();

      try {
         BufferedReader var2 = new BufferedReader(new InputStreamReader(MBedwars.instance.getResource("unfunny_jokes.txt")));

         try {
            String var3 = "";
            String var4 = null;

            while ((var4 = var2.readLine()) != null) {
               if (var4.isEmpty() && !var3.isEmpty()) {
                  var1.add(var3);
                  var3 = "";
               } else {
                  if (!var3.isEmpty()) {
                     var3 = var3 + " ";
                  }

                  var3 = var3 + var4;
               }
            }
         } catch (Throwable var6) {
            try {
               var2.close();
            } catch (Throwable var5) {
               var6.addSuppressed(var5);
            }

            throw var6;
         }

         var2.close();
      } catch (Exception var7) {
      }

      return var1.isEmpty() ? "A IllegalStateException occurred: Failed to find a funny joke in the pile of garbage" : (String)Util.randomElement(var1);
   }

   @Nullable
   public List<String> onAutocomplete(CommandSender var1, String[] var2) {
      return Collections.emptyList();
   }
}
