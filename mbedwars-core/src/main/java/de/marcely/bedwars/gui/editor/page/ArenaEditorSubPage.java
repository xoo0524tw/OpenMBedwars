package de.marcely.bedwars.gui.editor.page;

import de.marcely.bedwars.api.remote.RemoteArena;
import de.marcely.bedwars.libraries.com.cryptomorin.xseries.XMaterial;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.ItemBuilder;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import de.marcely.bedwars.config.Sounds;
import de.marcely.bedwars.core.Service;
import de.marcely.bedwars.message.Message;
import de.marcely.bedwars.message.Messages;
import de.marcely.bedwars.gui.editor.MainPage;
import de.marcely.bedwars.gui.editor.SetupPage;

public abstract class ArenaEditorSubPage extends SetupPage {
   protected final RemoteArena remoteArena;
   private final SetupPage parentPage;

   public ArenaEditorSubPage(Player var1, RemoteArena var2, @Nullable SetupPage var3, String var4) {
      super(var1);
      this.setTitle(ChatColor.stripColor(var2.getName() + " > " + var4));
      this.remoteArena = var2;
      this.parentPage = var3;
   }

   protected abstract int getPageHeight();

   protected abstract void draw();

   @Override
   public boolean isValid() {
      return this.remoteArena.exists();
   }

   @Override
   public void onArenaRemove(RemoteArena var1) {
      if (var1 == this.remoteArena) {
         this.goBack();
      }
   }

   @Override
   public void onArenaUpdate(RemoteArena var1, de.marcely.bedwars.event.ArenaUpdateListener.UpdateType var2) {
      if (var1 == this.remoteArena) {
         this.updateArenaIcon();
      }
   }

   @Override
   public void open(Player var1) {
      this.setHeight(this.getPageHeight());
      this.updateArenaIcon();
      this.draw();
      this.setItem(ItemBuilder.of(XMaterial.ARROW).name(ChatColor.WHITE + Message.of(Messages.SetupGUI_GoBack).done(this.player)).build(), 0, 0, (var1x, var2x, var3x) -> {
         Sounds.SETUPGUI_CLICK_PREVIOUS.play(this.player);
         this.goBack();
      });
      ItemStack var2 = ItemBuilder.of(XMaterial.BLACK_STAINED_GLASS_PANE).emptyName().build();
      ItemStack var3 = ItemBuilder.of(XMaterial.GRAY_STAINED_GLASS_PANE).emptyName().build();

      for (int var4 = 0; var4 < 9; var4++) {
         if (this.getItem(var4, 0) == null) {
            this.setItem(var3, var4, 0);
         }

         this.setItem(var2, var4, 1);
      }

      super.open(var1);
   }

   private void updateArenaIcon() {
      this.setItem(this.buildArenaIcon(this.remoteArena), 4, 0);
   }

   private void goBack() {
      if (this.parentPage != null) {
         if (this.parentPage instanceof ArenaEditorPage && !this.remoteArena.exists()) {
            Service.setupGUIManager.openPage(new MainPage(this.player));
         } else {
            Service.setupGUIManager.openPage(this.parentPage);
         }
      } else {
         this.player.closeInventory();
      }
   }
}
