package de.marcely.bedwars.api.command;

import de.marcely.bedwars.api.BedwarsAPI;
import de.marcely.bedwars.api.message.Message;
import de.marcely.bedwars.tools.CommandSenderWrapper;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.bukkit.ChatColor;

public abstract class HelpCommandHandler implements CommandHandlerWrappedSender {
   private static final int ENTRIES_PER_PAGE = 7;
   private CommandsCollection collection;

   public void onRegister(SubCommand var1) {
      this.collection = (CommandsCollection)var1;
   }

   public void onFire(CommandSenderWrapper var1, String var2, String[] var3) {
      Integer var4 = 1;
      if (var3.length >= 1) {
         var4 = BedwarsAPI.getHelper().parseInt(var3[0]);
         if (var4 == null) {
            var4 = 1;
         }
      }

      SubCommand[] var5 = this.getPermittedCommands(var1).toArray(SubCommand[]::new);
      SubCommand[] var6 = new SubCommand[0];
      int var7 = Math.max(Math.min((var4 - 1) * 7, var5.length), 0);
      int var8 = Math.min(var4 * 7, var5.length);
      int var9 = (int)Math.ceil(var5.length / 7.0);
      String var10 = this.getBukkitLabel(var2);
      if (var8 - var7 > 0) {
         var6 = Arrays.copyOfRange(var5, var7, var8);
      }

      var1.sendMessage(
         ChatColor.YELLOW
            + " ---- "
            + ChatColor.GOLD
            + Message.buildByKey("Help").done(var1)
            + ChatColor.YELLOW
            + " -- "
            + ChatColor.GOLD
            + Message.buildByKey("Page").done(var1)
            + " "
            + var4
            + ChatColor.RED
            + "/"
            + ChatColor.GOLD
            + var9
            + ChatColor.YELLOW
            + " ----"
      );
      var1.sendMessage(
         ChatColor.GRAY
            + this.collection.getFullName(this.getBukkitLabel(var2))
            + " "
            + ChatColor.DARK_GRAY
            + "["
            + Message.buildByKey("Page").done(var1)
            + "]"
      );
      if (var4 < 0 && this.collection.getName().equals("backup")) {
         byte var20 = 5;
         byte var21 = 5;
         byte var22 = 25;
         String var23 = "☺☻";
         int var24 = var4 < -25 ? Math.max(0, var4 + 50) : -var4;

         for (int var25 = 0; var25 <= 7.0 - Math.ceil(var24 / 5); var25++) {
            var1.sendMessage("");
         }

         if (var24 == 25) {
            var1.sendMessage(ChatColor.ITALIC + "Greetings, Marcel.");
         }

         String var26 = "";

         for (int var27 = 0; var27 < var24; var27++) {
            var26 = var26 + "☺☻".charAt(var27 % "☺☻".length());
            if (var26.length() == 5) {
               var1.sendMessage(var26);
               var26 = "";
            }
         }

         if (!var26.isEmpty()) {
            var1.sendMessage(var26);
         }
      } else {
         for (int var11 = 0; var11 <= 7 - var6.length; var11++) {
            var1.sendMessage("");
         }

         for (SubCommand var14 : var6) {
            String var15 = var14.getUsage(var1);
            if (var14 instanceof CommandsCollection) {
               var15 = "[...]";
            }

            String var16 = ChatColor.DARK_AQUA + var14.getFullName(var10);
            if (!var15.isEmpty()) {
               var16 = var16 + " " + ChatColor.AQUA + var15;
            }

            if (var14.hasContentAmount()) {
               CommandHandler var17 = var14.getHandler();
               Integer var18 = null;
               if (var17 instanceof CommandHandlerWrappedSender) {
                  var18 = ((CommandHandlerWrappedSender)var17).getContentAmount(var1);
               } else if (var1.getCommandSender() != null) {
                  var18 = var17.getContentAmount(var1.getCommandSender());
               }

               if (var18 != null) {
                  var16 = var16 + ChatColor.GRAY + " (" + BedwarsAPI.getHelper().formatNumber(var18.intValue()) + ")";
               }
            }

            var1.sendMessage((String)var16);
         }
      }
   }

   public List<String> onAutocomplete(CommandSenderWrapper var1, String[] var2) {
      ArrayList var3 = new ArrayList();
      List var4 = this.getPermittedCommands(var1).map(var0 -> var0.getName()).collect(Collectors.toList());
      var3.addAll(var4);

      for (int var5 = 1; var5 <= Math.ceil(var4.size() / 7.0); var5++) {
         var3.add("" + var5);
      }

      return var3;
   }

   private Stream<SubCommand> getPermittedCommands(CommandSenderWrapper var1) {
      return this.collection
         .getCommands()
         .stream()
         .filter(var1x -> var1x.isVisible() && (var1x.getPermission() == null || var1.hasPermission(var1x.getPermission())));
   }
}
