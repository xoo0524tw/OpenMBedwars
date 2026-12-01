package de.marcely.bedwars.command;

import de.marcely.bedwars.api.Permissions;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import net.md_5.bungee.api.chat.ClickEvent;
import net.md_5.bungee.api.chat.HoverEvent;
import net.md_5.bungee.api.chat.TextComponent;
import net.md_5.bungee.api.chat.ClickEvent.Action;
import org.bukkit.ChatColor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import de.marcely.bedwars.message.Message;
import de.marcely.bedwars.message.Messages;
import de.marcely.bedwars.network.web.InitSetupHandler;

public final class InitSetupCommandHandler extends BaseCommandHandler {
   private final InitSetupHandler initSetupHandler;

   public InitSetupCommandHandler(InitSetupHandler var1) {
      this.initSetupHandler = var1;
   }

   public void onFire(CommandSender var1, String var2, String[] var3) {
      if (!Permissions.ADMIN.has(var1)) {
         Message.of(Messages.No_Permissions_Specific).withPlaceholder("perm", Permissions.ADMIN.get()).send(var1);
      } else {
         switch (this.initSetupHandler.getState()) {
            case 2:
               if (var3.length == 1) {
                  switch (var3[0].toLowerCase()) {
                     case "web":
                        this.initSetupHandler.startSetup(var1);
                        return;
                     case "auto":
                        this.initSetupHandler.skipSetup(var1);
                        return;
                  }
               }

               String var8 = "" + ChatColor.GREEN + ChatColor.BOLD + "[" + Message.of(Messages.InitSetup_Web).withPlaceholder("cmd", "/mbedwars web").done(var1) + "]";
               String var9 = "" + ChatColor.RED + ChatColor.BOLD + "[" + Message.of(Messages.InitSetup_Simple).withPlaceholder("cmd", "/mbedwars auto").done(var1) + "]";
               Message.of(Messages.InitSetup_Welcome).send(var1);
               if (var1 instanceof Player) {
                  Player var6 = (Player)var1;
                  TextComponent var7 = new TextComponent(TextComponent.fromLegacyText(var8));
                  var7.setClickEvent(new ClickEvent(Action.RUN_COMMAND, "/mbedwars web"));
                  var7.setHoverEvent(
                     new HoverEvent(net.md_5.bungee.api.chat.HoverEvent.Action.SHOW_TEXT, TextComponent.fromLegacyText(Message.of(Messages.Click).done(var1)))
                  );
                  var6.spigot().sendMessage(var7);
                  var7 = new TextComponent(TextComponent.fromLegacyText(var9));
                  var7.setClickEvent(new ClickEvent(Action.RUN_COMMAND, "/mbedwars auto"));
                  var7.setHoverEvent(
                     new HoverEvent(net.md_5.bungee.api.chat.HoverEvent.Action.SHOW_TEXT, TextComponent.fromLegacyText(Message.of(Messages.Click).done(var1)))
                  );
                  var6.spigot().sendMessage(var7);
               } else {
                  var1.sendMessage(var8);
                  var1.sendMessage(var9);
               }
               break;
            case 3:
            default:
               Message.of(Messages.InitSetup_Connecting).send(var1);
               break;
            case 4:
               Message.of(Messages.InitSetup_Ready).withPlaceholder("url", this.initSetupHandler.getSetupUrl()).send(var1);
         }
      }
   }

   @Nullable
   public List<String> onAutocomplete(CommandSender var1, String[] var2) {
      if (this.initSetupHandler.getState() == 2) {
         if (var2.length == 0) {
            return Arrays.asList("web", "auto");
         }

         if (var2.length == 1) {
            return this.completeOptions(var2[0], "web", "auto");
         }
      }

      return Collections.emptyList();
   }
}
