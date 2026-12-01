package de.marcely.bedwars.gui.editor.page;

import de.marcely.bedwars.api.remote.RemoteAPI;
import de.marcely.bedwars.api.remote.RemoteArena;
import de.marcely.bedwars.api.remote.RemotePlayer;
import de.marcely.bedwars.libraries.com.cryptomorin.xseries.XMaterial;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.CommandSenderWrapper;
import de.marcely.bedwars.tools.ItemBuilder;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import de.marcely.bedwars.arena.Arena;
import de.marcely.bedwars.config.Sounds;
import de.marcely.bedwars.core.Service;
import de.marcely.bedwars.message.Message;
import de.marcely.bedwars.message.Messages;
import de.marcely.bedwars.gui.editor.MainPage;
import de.marcely.bedwars.gui.editor.SetupPage;

public final class RemoveArenaPage extends SetupPage {
   private final RemoteArena arena;
   private final SetupPage parentPage;

   public RemoveArenaPage(Player var1, RemoteArena var2, @Nullable SetupPage var3) {
      super(var1);
      this.arena = var2;
      this.parentPage = var3;
   }

   @Override
   public void open(Player var1) {
      this.setHeight(5);
      this.setTitle(Message.of(Messages.SetupGUI_YouSure).done(this.player));
      ItemStack var2 = ItemBuilder.of(XMaterial.ORANGE_STAINED_GLASS_PANE).emptyName().build();

      for (int var3 = 0; var3 < 9; var3++) {
         this.setItem(var2, var3, 0);
         this.setItem(var2, var3, 4);
      }

      for (int var5 = 1; var5 < 4; var5++) {
         this.setItem(var2, 0, var5);
         this.setItem(var2, 8, var5);
      }

      ItemStack var6 = ItemBuilder.of(XMaterial.GREEN_TERRACOTTA).name(Message.of(Messages.SetupGUI_RemoveArena_Yes).withPlaceholder("arena", this.arena.getName()).done(this.player)).build();
      this.setItem(var6, 2, 2, (var1x, var2x, var3x) -> {
         Sounds.SETUPGUI_CLICK_DESTROY.play(this.player);
         if (!this.arena.isLocal()) {
            RemotePlayer var4x = RemoteAPI.get().getOnlinePlayer(this.player);
            if (var4x != null) {
               this.arena.getRemoteServer().executeBedwarsCommand(var4x, "mbedwars", new String[]{"arena", "remove", this.arena.getRealName()});
            }
         } else {
            ((Arena)this.arena.getLocal().getNative()).delete(CommandSenderWrapper.wrap(this.player), true);
            Message.of(Messages.Remove_Arena).withPlaceholder("arena", this.arena.getName()).send(this.player);
            this.goBack();
         }
      });
      ItemStack var4 = ItemBuilder.of(XMaterial.RED_TERRACOTTA).name(Message.of(Messages.SetupGUI_RemoveArena_No).withPlaceholder("arena", this.arena.getName()).done(this.player)).build();
      this.setItem(var4, 6, 2, (var1x, var2x, var3x) -> {
         Sounds.SETUPGUI_CLICK_PREVIOUS.play(this.player);
         this.goBack();
      });
      super.open(var1);
   }

   @Override
   public void onArenaRemove(RemoteArena var1) {
      if (var1 == this.arena) {
         this.goBack();
      }
   }

   @Override
   public boolean shouldSaveInHistory() {
      return false;
   }

   @Override
   public boolean isValid() {
      return this.arena.exists();
   }

   private void goBack() {
      if (this.parentPage != null) {
         if (this.parentPage instanceof ArenaEditorPage && !this.arena.exists()) {
            Service.setupGUIManager.openPage(new MainPage(this.player));
         } else {
            Service.setupGUIManager.openPage(this.parentPage);
         }
      } else {
         this.player.closeInventory();
      }
   }
}
