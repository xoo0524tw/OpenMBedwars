package de.marcely.bedwars.gui.editor.page;

import de.marcely.bedwars.event.ArenaUpdateListener.UpdateType;
import de.marcely.bedwars.api.remote.RemoteAPI;
import de.marcely.bedwars.api.remote.RemoteArena;
import de.marcely.bedwars.libraries.com.cryptomorin.xseries.XMaterial;
import de.marcely.bedwars.tools.ItemBuilder;
import de.marcely.bedwars.tools.gui.GUIItem;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import de.marcely.bedwars.config.Sounds;
import de.marcely.bedwars.message.Message;
import de.marcely.bedwars.message.Messages;
import de.marcely.bedwars.gui.editor.MainPage;

public abstract class ArenaSelectorPage extends MainPage.TabPage {
   private static final int COLUMNS = 7;
   private static final int PAGE_SIZE = 28;
   private final List<RemoteArena> arenas = new ArrayList<>();
   private int page = 0;
   private int pageStartIndex;
   private int pageItemCount;

   public ArenaSelectorPage(MainPage var1, Player var2) {
      super(var1, var2);
   }

   protected abstract void onSelectArena(RemoteArena var1);

   @Override
   public void render() {
      this.arenas.clear();
      this.arenas.addAll(RemoteAPI.get().getArenas());
      this.sortArenas();
      this.renderPage();
   }

   @Override
   public void onArenaAdd(RemoteArena var1, boolean var2) {
      this.arenas.add(var1);
      this.sortArenas();
      if (var2) {
         this.renderPage();
      }
   }

   @Override
   public void onArenaRemove(RemoteArena var1, boolean var2) {
      this.arenas.remove(var1);
      this.sortArenas();
      if (var2) {
         this.renderPage();
      }
   }

   @Override
   public void onArenaUpdate(RemoteArena var1, UpdateType var2, boolean var3) {
      if (var3 && (var2 == UpdateType.PLAYER_ADD || var2 == UpdateType.PLAYER_REMOVE || var2 == UpdateType.ICON || var2 == UpdateType.RENAME || var2 == UpdateType.TEAMS_CHANGE || var2 == UpdateType.STATUS)) {
         if (var2 == UpdateType.RENAME) {
            this.sortArenas();
         }

         int var4 = this.arenas.indexOf(var1);
         int var5 = (int)Math.floor(var4 / 28.0F);
         if (var5 == this.page) {
            var4 -= var5 * 28;
            int var6 = var4 % 7;
            int var7 = var4 / 7;
            if (var7 < 4) {
               this.Yb.setItem(this.Yb.buildArenaIcon(var1), var6 + 1, var7 + 2, (var2x, var3x, var4x) -> this.onSelectArena(var1));
            }
         }
      }
   }

   private void renderPage() {
      if (this.arenas.isEmpty()) {
         this.Yb.setHeight(5);
         this.Yb.setItem(ItemBuilder.of(XMaterial.BARRIER).name(ChatColor.RED + Message.of(Messages.SetupGUI_NoArenasCreated).done(this.Yc)).build(), 4, 3);
      } else {
         this.pageStartIndex = this.page * 28;
         this.pageItemCount = Math.min(this.arenas.size() - this.pageStartIndex, 28);
         if (this.pageItemCount == 0 && this.page >= 1) {
            this.page--;
            this.renderPage();
         } else {
            int var1 = (int)Math.ceil(this.pageItemCount / 7.0);
            this.Yb.setHeight(Math.min(6, 2 + var1 + 1));
            int var2 = 0;

            for (int var3 = 0; var3 < var1; var3++) {
               for (int var4 = 0; var4 < 7; var4++) {
                  if (var2 < this.pageItemCount) {
                     RemoteArena var5 = this.arenas.get(var2 + this.pageStartIndex);
                     this.Yb.setItem(this.Yb.buildArenaIcon(var5), var4 + 1, var3 + 2, (var2x, var3x, var4x) -> this.onSelectArena(var5));
                  } else {
                     this.Yb.setItem((GUIItem)null, var4 + 1, var3 + 2);
                  }

                  var2++;
               }
            }

            if (this.Yb.getHeight() != 6) {
               for (int var6 = 0; var6 < 9; var6++) {
                  this.Yb.setItem((GUIItem)null, var6, this.Yb.getHeight() - 1);
               }
            }

            if (this.page >= 1) {
               this.Yb
                  .setItem(
                     ItemBuilder.of(XMaterial.ARROW).name(ChatColor.WHITE + Message.of(Messages.SetupGUI_PrevPage).done(this.Yc)).build(),
                     0,
                     this.Yb.getHeight() - 1,
                     (var1x, var2x, var3x) -> {
                        this.page--;
                        Sounds.SETUPGUI_CLICK_SWITCH.play(this.Yc);
                        this.renderPage();
                     }
                  );
            } else {
               for (int var7 = 2; var7 < this.Yb.getHeight(); var7++) {
                  this.Yb.setItem((GUIItem)null, 0, var7);
               }
            }

            if (this.arenas.size() > 28 * (this.page + 1)) {
               this.Yb
                  .setItem(
                     ItemBuilder.of(XMaterial.ARROW).name(ChatColor.WHITE + Message.of(Messages.SetupGUI_NextPage).done(this.Yc)).build(),
                     8,
                     this.Yb.getHeight() - 1,
                     (var1x, var2x, var3x) -> {
                        this.page++;
                        Sounds.SETUPGUI_CLICK_SWITCH.play(this.Yc);
                        this.renderPage();
                     }
                  );
            } else {
               for (int var8 = 2; var8 < this.Yb.getHeight(); var8++) {
                  this.Yb.setItem((GUIItem)null, 8, var8);
               }
            }
         }
      }
   }

   private void sortArenas() {
      Collections.sort(this.arenas, Comparator.comparing(var0 -> var0.getName().toLowerCase()));
   }
}
