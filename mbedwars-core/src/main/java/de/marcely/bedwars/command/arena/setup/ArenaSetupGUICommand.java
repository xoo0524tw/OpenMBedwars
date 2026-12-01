package de.marcely.bedwars.command.arena.setup;

import de.marcely.bedwars.api.remote.RemoteArena;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import java.util.Collections;
import java.util.List;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import de.marcely.bedwars.command.BaseCommandHandler;
import de.marcely.bedwars.core.Service;
import de.marcely.bedwars.gui.editor.page.ArenaEditorPage;
import de.marcely.bedwars.message.Messages;

public final class ArenaSetupGUICommand extends BaseCommandHandler {
   public void onFire(CommandSender var1, String var2, String[] var3) {
      Player var4 = (Player)var1;
      if (var3.length >= 1) {
         String var5 = String.join(" ", var3);
         RemoteArena var6 = Service.arenasContainer.resolveRemoteArena(var5);
         if (var6 == null) {
            Messages.sendArenaNotFound(var4, var5);
         } else {
            Service.setupGUIManager.openPage(new ArenaEditorPage(var4, var6));
         }
      } else {
         Service.setupGUIManager.open(var4);
      }
   }

   @Nullable
   public List<String> onAutocomplete(CommandSender var1, String[] var2) {
      if (var2.length == 0) {
         return this.completeArenas(true);
      } else {
         return var2.length == 1 ? this.completeArenas(true, var2[0]) : Collections.emptyList();
      }
   }
}
