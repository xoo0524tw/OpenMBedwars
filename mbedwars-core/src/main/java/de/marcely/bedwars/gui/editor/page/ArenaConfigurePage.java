package de.marcely.bedwars.gui.editor.page;

import de.marcely.bedwars.api.BedwarsAPI;
import de.marcely.bedwars.api.remote.RemoteArena;
import de.marcely.bedwars.libraries.com.cryptomorin.xseries.XMaterial;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.ItemBuilder;
import de.marcely.bedwars.tools.gui.type.AnvilGUI;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import de.marcely.bedwars.MBedwars;
import de.marcely.bedwars.arena.Arena;
import de.marcely.bedwars.config.SkullTexture;
import de.marcely.bedwars.config.Sounds;
import de.marcely.bedwars.core.Service;
import de.marcely.bedwars.message.Message;
import de.marcely.bedwars.message.Messages;
import de.marcely.bedwars.gui.editor.MainPage;
import de.marcely.bedwars.gui.editor.SetupPage;

public abstract class ArenaConfigurePage extends SetupPage {
   protected final Arena Xb;
   private final SetupPage Xc;
   protected final boolean Xd;
   private boolean Xe = true;
   private int Xf = 0;

   public ArenaConfigurePage(Player var1, Arena var2, @Nullable SetupPage var3, boolean var4) {
      super(var1);
      this.Xb = var2;
      this.Xc = var3;
      this.Xd = var4;
   }

   protected abstract int getPageHeight();

   protected abstract void draw();

   protected abstract void applyChanges();

   @Override
   public void open(Player var1) {
      this.setTitle(Message.of(!this.Xd ? Messages.SetupGUI_Configure_Title : Messages.SetupGUI_Create_Title).done(this.player));
      this.setHeight(this.getPageHeight());
      this.updateRenameItem();
      ItemStack var2 = SkullTexture.RED_BALL.createItemBuilder().name(ChatColor.RED + Message.of(Messages.Cancel).done(this.player)).build();
      ItemStack var3 = SkullTexture.GREEN_BALL.createItemBuilder().name(ChatColor.GREEN + Message.of(Messages.Apply).done(this.player)).build();
      this.setItem(var2, 7, 0, (var1x, var2x, var3x) -> this.goBack());
      this.setItem(var3, 8, 0, (var1x, var2x, var3x) -> {
         this.applyChanges();
         this.goBack();
      });
      ItemStack var4 = ItemBuilder.of(XMaterial.BLACK_STAINED_GLASS_PANE).emptyName().build();
      ItemStack var5 = ItemBuilder.of(XMaterial.GRAY_STAINED_GLASS_PANE).emptyName().build();

      for (int var6 = 0; var6 < 9; var6++) {
         if (this.getItem(var6, 0) == null) {
            this.setItem(var5, var6, 0);
         }

         this.setItem(var4, var6, 1);
      }

      this.draw();
      super.open(var1);
   }

   @Override
   public void onClose(Player var1) {
      super.onClose(var1);
      if (this.Xe && ++this.Xf <= 4) {
         Bukkit.getScheduler().runTaskLater(MBedwars.instance, () -> {
            if (var1.isOnline()) {
               Service.setupGUIManager.openPage(this);
            }
         }, 1L);
      }
   }

   @Override
   public void onArenaRemove(RemoteArena var1) {
      if (var1 == this.Xb.getApiArena()) {
         this.goBack();
      }
   }

   @Override
   public void onArenaUpdate(RemoteArena var1, de.marcely.bedwars.event.ArenaUpdateListener.UpdateType var2) {
      if (var1 == this.Xb.getApiArena() && var2 == de.marcely.bedwars.event.ArenaUpdateListener.UpdateType.RENAME) {
         this.updateRenameItem();
      }
   }

   @Override
   public boolean shouldSaveInHistory() {
      return false;
   }

   @Override
   public boolean isValid() {
      return this.Xd || this.Xb.exists();
   }

   private void updateRenameItem() {
      ItemStack var1 = ItemBuilder.of(XMaterial.NAME_TAG)
         .name(this.Xb.getName())
         .lore(new String[]{ChatColor.GRAY + "<" + Message.of(Messages.SetupGUI_ClickToRename).done(this.player) + ">"})
         .build();
      this.setItem(var1, 4, 0, (var1x, var2, var3) -> {
         this.Xe = false;
         this.Xf = 0;
         AnvilGUI var4 = new AnvilGUI(Message.ofString(this.Xb.getName()).done(this.player));
         var4.setTitle(Message.of(Messages.SetupGUI_Rename_Title).done(this.player));
         var4.addCloseListener(var1xx -> {
            this.Xe = true;
            this.onClose(var1xx);
         });
         var4.addListener((var2x, var3x) -> {
            if (!Arena.isValidName(var3x)) {
               Sounds.SETUPGUI_FAILURE.play(this.player);
               Message.of(Messages.ArenaName_Contains_IllegalChars).send(var2x);
            } else if (BedwarsAPI.getGameAPI().getArenaByExactName(var3x) != null) {
               Sounds.SETUPGUI_FAILURE.play(this.player);
               Message.of(Messages.Exists_Arena).withPlaceholder("arena", var3x).send(var2x);
               var4.open(this.player);
            } else {
               if (this.Xd) {
                  this.Xb.setName(var3x);
               } else {
                  this.Xb.rename(var3x);
                  Message.of(Messages.Saved_Arena).withPlaceholder("arena", this.Xb.getName()).send(this.player);
               }

               Service.setupGUIManager.openPage(this);
               this.Xe = true;
            }
         });
         Sounds.SETUPGUI_SUCCESS.play(this.player);
         var4.open(this.player);
      });
   }

   private void goBack() {
      this.Xe = false;
      Sounds.SETUPGUI_CLICK_PREVIOUS.play(this.player);
      if (this.Xc != null) {
         if (this.Xc instanceof ArenaEditorPage && !this.Xb.exists()) {
            Service.setupGUIManager.openPage(new MainPage(this.player));
         } else {
            Service.setupGUIManager.openPage(this.Xc);
         }
      } else {
         this.player.closeInventory();
      }
   }
}
