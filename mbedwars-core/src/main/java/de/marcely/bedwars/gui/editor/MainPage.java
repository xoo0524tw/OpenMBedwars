package de.marcely.bedwars.gui.editor;

import de.marcely.bedwars.api.remote.RemoteArena;
import de.marcely.bedwars.libraries.com.cryptomorin.xseries.XMaterial;
import de.marcely.bedwars.tools.ItemBuilder;
import de.marcely.bedwars.tools.gui.GUIItem;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import de.marcely.bedwars.compat.material.MMaterial;
import de.marcely.bedwars.config.Sounds;
import de.marcely.bedwars.core.Service;
import de.marcely.bedwars.message.Message;
import de.marcely.bedwars.message.Messages;
import de.marcely.bedwars.util.Util;
import de.marcely.bedwars.gui.editor.page.CreateArenaPage;
import de.marcely.bedwars.gui.editor.page.ModifyArenasPage;

public final class MainPage extends SetupPage {
   public static final byte TAB_MODIFY = 0;
   public static final byte TAB_CREATE = 1;
   public static final byte TAB_MISC_TOOLS = 2;
   private final MainPage.TabPage[] tabs = new MainPage.TabPage[3];
   private MainPage.TabPage activeTab;
   private long Ya = 0L;

   public MainPage(Player var1) {
      super(var1);
   }

   @Override
   public void open(Player var1) {
      if (this.Ya == 0L) {
         this.setHeight(2);
         this.setItem(this.buildTabIcon(0, false), getTabSlotX(0), 0, (var1x, var2x, var3x) -> this.selectTab(0, false));
         this.setItem(this.buildTabIcon(1, false), getTabSlotX(1), 0, (var1x, var2x, var3x) -> this.selectTab(1, false));
         this.setItem(this.buildTabIcon(2, false), getTabSlotX(2), 0, (var1x, var2x, var3x) -> this.selectTab(2, false));
         ItemStack var2 = ItemBuilder.of(XMaterial.BLACK_STAINED_GLASS_PANE).emptyName().build();
         ItemStack var3 = ItemBuilder.of(XMaterial.GRAY_STAINED_GLASS_PANE).emptyName().build();

         for (int var4 = 0; var4 < 9; var4++) {
            if (this.getItem(var4, 0) == null) {
               this.setItem(var3, var4, 0);
            }

            this.setItem(var2, var4, 1);
         }

         this.tabs[0] = new ModifyArenasPage(this, this.player);
         this.tabs[1] = new CreateArenaPage(this, this.player);
         this.tabs[2] = new MiscToolsPage(this, this.player);
      }

      if (System.currentTimeMillis() - this.Ya >= 10000L) {
         this.selectTab(Service.arenasContainer.getAll().isEmpty() ? 1 : 0, true);
      } else {
         this.selectTab(Util.indexOf(this.tabs, this.activeTab), true);
      }

      this.Ya = System.currentTimeMillis();
      super.open(var1);
   }

   @Override
   public void onArenaAdd(RemoteArena var1) {
      for (MainPage.TabPage var5 : this.tabs) {
         var5.onArenaAdd(var1, this.activeTab == var5);
      }
   }

   @Override
   public void onArenaRemove(RemoteArena var1) {
      for (MainPage.TabPage var5 : this.tabs) {
         var5.onArenaRemove(var1, this.activeTab == var5);
      }
   }

   @Override
   public void onArenaUpdate(RemoteArena var1, de.marcely.bedwars.event.ArenaUpdateListener.UpdateType var2) {
      for (MainPage.TabPage var6 : this.tabs) {
         var6.onArenaUpdate(var1, var2, this.activeTab == var6);
      }
   }

   public void selectTab(int var1, boolean var2) {
      this.Ya = System.currentTimeMillis();
      int var3 = this.activeTab != null ? Util.indexOf(this.tabs, this.activeTab) : -1;
      if (var3 != var1 || var2) {
         if (!var2) {
            Sounds.SETUPGUI_CLICK_SWITCH.play(this.player);
         }

         if (this.activeTab != null) {
            int var4 = getTabSlotX(var3);
            GUIItem var5 = this.getItem(var4, 0);
            this.setItem(this.buildTabIcon(var3, false), var4, 0, var5.getListener());
         }

         int var6 = getTabSlotX(var1);
         GUIItem var8 = this.getItem(var6, 0);
         this.setItem(this.buildTabIcon(var1, true), var6, 0, var8.getListener());
         this.activeTab = this.tabs[var1];

         for (int var7 = 2; var7 < this.getHeight(); var7++) {
            for (int var9 = 0; var9 < 9; var9++) {
               this.setItem((GUIItem)null, var9, var7);
            }
         }

         this.activeTab.render();
      }
   }

   private ItemStack buildTabIcon(int var1, boolean var2) {
      ChatColor var3 = var2 ? ChatColor.AQUA : ChatColor.WHITE;
      ItemBuilder var4;
      switch (var1) {
         case 0:
            var4 = MMaterial.OAK_SIGN_ITEM.toBuilder().name(var3 + Message.of(Messages.SetupGUI_MainButton_Modify).done(this.player));
            break;
         case 1:
            var4 = ItemBuilder.of(XMaterial.CRAFTING_TABLE).name(var3 + Message.of(Messages.SetupGUI_MainButton_Create).done(this.player));
            break;
         case 2:
            var4 = ItemBuilder.of(XMaterial.TRIPWIRE_HOOK).name(var3 + Message.of(Messages.SetupGUI_MainButton_Misc_Tools).done(this.player));
            break;
         default:
            throw new IllegalArgumentException();
      }

      if (var2) {
         var4.glowing();
      }

      return var4.build();
   }

   private static int getTabSlotX(int var0) {
      switch (var0) {
         case 0:
            return 2;
         case 1:
            return 4;
         case 2:
            return 6;
         default:
            return -1;
      }
   }

   public abstract static class TabPage {
      protected final MainPage Yb;
      protected final Player Yc;

      public TabPage(MainPage var1, Player var2) {
         this.Yb = var1;
         this.Yc = var2;
      }

      public abstract void render();

      public void onArenaAdd(RemoteArena var1, boolean var2) {
      }

      public void onArenaRemove(RemoteArena var1, boolean var2) {
      }

      public void onArenaUpdate(RemoteArena var1, de.marcely.bedwars.event.ArenaUpdateListener.UpdateType var2, boolean var3) {
      }
   }
}
