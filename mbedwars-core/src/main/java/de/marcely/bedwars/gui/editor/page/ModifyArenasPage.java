package de.marcely.bedwars.gui.editor.page;

import de.marcely.bedwars.api.remote.RemoteArena;
import org.bukkit.entity.Player;
import de.marcely.bedwars.config.Sounds;
import de.marcely.bedwars.core.Service;
import de.marcely.bedwars.gui.editor.MainPage;

public final class ModifyArenasPage extends ArenaSelectorPage {
   public ModifyArenasPage(MainPage var1, Player var2) {
      super(var1, var2);
   }

   @Override
   protected void onSelectArena(RemoteArena var1) {
      Sounds.SETUPGUI_CLICK_PRIMARY.play(this.Yc);
      Service.setupGUIManager.openPage(new ArenaEditorPage(this.Yc, var1));
   }
}
