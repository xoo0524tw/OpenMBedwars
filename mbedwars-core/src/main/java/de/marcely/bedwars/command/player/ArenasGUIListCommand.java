package de.marcely.bedwars.command.player;

import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import java.util.Collections;
import java.util.List;
import org.bukkit.ChatColor;
import org.bukkit.command.CommandSender;
import de.marcely.bedwars.command.BaseCommandHandler;
import de.marcely.bedwars.core.Registry;
import de.marcely.bedwars.gui.arenas.ArenasGUILayout;
import de.marcely.bedwars.message.Message;
import de.marcely.bedwars.message.Messages;

public final class ArenasGUIListCommand extends BaseCommandHandler {
   public void onFire(CommandSender var1, String var2, String[] var3) {
      if (Registry.ARENAS_GUI_LAYOUT.size() == 0) {
         var1.sendMessage(ChatColor.GOLD + Message.of(Messages.ArenasGUI_List).done(var1) + ChatColor.RED + Message.of(Messages.None).done(var1));
      } else {
         var1.sendMessage(ChatColor.GOLD + Message.of(Messages.ArenasGUI_List).done(var1) + ":");

         for (ArenasGUILayout var5 : Registry.ARENAS_GUI_LAYOUT.getValues()) {
            var1.sendMessage(
               " "
                  + ChatColor.YELLOW
                  + ChatColor.BOLD
                  + var5.getName()
                  + ChatColor.DARK_GRAY
                  + " | "
                  + ChatColor.GRAY
                  + "v"
                  + var5.getVersion()
                  + ChatColor.DARK_GRAY
                  + " | "
                  + ChatColor.GRAY
                  + Message.of(Messages.ArenasGUI_By).done(var1)
                  + " "
                  + var5.getAuthor()
            );
         }
      }
   }

   @Nullable
   public List<String> onAutocomplete(CommandSender var1, String[] var2) {
      return Collections.emptyList();
   }

   public Integer getContentAmount(CommandSender var1) {
      return Registry.ARENAS_GUI_LAYOUT.size();
   }
}
