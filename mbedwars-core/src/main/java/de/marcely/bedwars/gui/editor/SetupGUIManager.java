package de.marcely.bedwars.gui.editor;

import de.marcely.bedwars.api.arena.RegenerationType;
import de.marcely.bedwars.api.remote.RemoteArena;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import java.util.Iterator;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;
import lombok.Generated;
import org.bukkit.entity.Player;
import de.marcely.bedwars.MBedwars;
import de.marcely.bedwars.arena.Arena;
import de.marcely.bedwars.core.Service;
import de.marcely.bedwars.event.ArenaUpdateListener;
import de.marcely.bedwars.message.Message;
import de.marcely.bedwars.message.Messages;
import de.marcely.bedwars.gui.editor.page.NormalArenaConfigurePage;
import de.marcely.bedwars.gui.editor.page.VotingArenaConfigurePage;

public final class SetupGUIManager implements ArenaUpdateListener {
   private final Map<Player, SetupGUIManager.PlayerSession> sessions = new ConcurrentHashMap<>();

   public void register() {
      Service.arenasContainer.addListener(this);
   }

   public void open(Player var1) {
      SetupGUIManager.PlayerSession var2 = this.sessions.get(var1);
      if (var2 == null) {
         this.openPage(new MainPage(var1));
      } else {
         this.openPage((SetupPage)(var2.historyPage != null ? var2.historyPage : new MainPage(var1)));
      }
   }

   public void openPage(SetupPage var1) {
      if (!var1.isValid()) {
         this.openPage(new MainPage(var1.getPlayer()));
      } else {
         this.sessions.compute(var1.getPlayer(), (var1x, var2) -> {
            if (var2 == null) {
               return new SetupGUIManager.PlayerSession(var1, var1.shouldSaveInHistory() ? var1 : null);
            }

            var2.currentPage = var1;
            var2.historyPage = var1.shouldSaveInHistory() ? var1 : null;
            return (SetupGUIManager.PlayerSession)var2;
         });
         var1.open(var1.getPlayer());
      }
   }

   public void clearSession(Player var1) {
      this.sessions.remove(var1);
   }

   public void openConfigurePage(Player var1, Arena var2, @Nullable SetupPage var3, boolean var4) {
      this.openConfigurePage(var1, var2, var3, var4, null);
   }

   public void openConfigurePage(Player var1, Arena var2, @Nullable SetupPage var3, boolean var4, @Nullable final Runnable var5) {
      if (var2.getCloneInfo().isClone()) {
         Message.of(Messages.ErrorAction_ArenaCloned).send(var1);
      } else {
         if (var2.getRegenerationType() == RegenerationType.VOTING) {
            this.openPage(new VotingArenaConfigurePage(var1, var2, var3, var4) {
               @Override
               public void applyChanges() {
                  super.applyChanges();
                  this.Xb.save();
                  if (var5 != null) {
                     var5.run();
                  }
               }
            });
         } else {
            this.openPage(new NormalArenaConfigurePage(var1, var2, var3, var4) {
               @Override
               public void applyChanges() {
                  super.applyChanges();
                  this.Xb.save();
                  if (var5 != null) {
                     var5.run();
                  }
               }
            });
         }
      }
   }

   private void forEachActivePage(Consumer<SetupPage> var1) {
      if (MBedwars.getState().isTaskable()) {
         Iterator var2 = this.sessions.values().iterator();

         while (var2.hasNext()) {
            SetupGUIManager.PlayerSession var3 = (SetupGUIManager.PlayerSession)var2.next();
            if (!var3.currentPage.isValid()) {
               var2.remove();
               if (!var3.currentPage.getPlayers().isEmpty()) {
                  this.openPage(new MainPage(var3.currentPage.getPlayer()));
               }
            } else if (!var3.currentPage.getPlayers().isEmpty()) {
               var1.accept(var3.currentPage);
            }
         }
      }
   }

   public void onUpdate(Arena var1, de.marcely.bedwars.event.ArenaUpdateListener.UpdateType var2) {
      this.onRemoteUpdate(var1.getApiArena(), var2);
   }

   public void onRemoteUpdate(RemoteArena var1, de.marcely.bedwars.event.ArenaUpdateListener.UpdateType var2) {
      switch (var2) {
         case ADD:
            this.forEachActivePage(var1x -> var1x.onArenaAdd(var1));
            break;
         case REMOVE:
            this.forEachActivePage(var1x -> var1x.onArenaRemove(var1));
            break;
         default:
            this.forEachActivePage(var2x -> var2x.onArenaUpdate(var1, var2));
      }
   }

   public static final class PlayerSession {
      public SetupPage currentPage;
      public SetupPage historyPage;

      @Generated
      public PlayerSession(SetupPage var1, SetupPage var2) {
         this.currentPage = var1;
         this.historyPage = var2;
      }
   }
}
