package de.marcely.bedwars.gui.arenas;

import de.marcely.bedwars.util.collection.WeakMetadataStore.Marker;
import de.marcely.bedwars.api.arena.picker.condition.ArenaCondition;
import de.marcely.bedwars.api.remote.RemoteArena;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.gui.type.ChestGUI;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.atomic.AtomicBoolean;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import de.marcely.bedwars.MBedwars;
import de.marcely.bedwars.arena.Arena;
import de.marcely.bedwars.arena.loop.ArenaRedrawEvent;
import de.marcely.bedwars.core.Service;
import de.marcely.bedwars.event.ArenaUpdateListener;
import de.marcely.bedwars.message.Message;
import de.marcely.bedwars.util.collection.Batch;
import de.marcely.bedwars.gui.arenas.element.DynamicElement;
import de.marcely.bedwars.gui.arenas.element.Element;

public final class ArenasGUIRenderer implements ArenaUpdateListener {
   private static final long REDRAW_DELAY_TICKS = 5L;
   private final List<DynamicElement> activeDynamicElements = new ArrayList<>();
   private final Map<RemoteArena, Collection<ArenaRedrawEvent>> pendingUpdates = Collections.synchronizedMap(new HashMap<>());
   private final AtomicBoolean redrawScheduled = new AtomicBoolean(false);

   public void register() {
      Service.arenasContainer.addListener(this);
   }

   public void openGUI(Player var1, ArenasGUILayout var2, @Nullable ArenaCondition var3) {
      Service.asyncSpontaneousProcessor.execute(() -> {
         Batch var4 = this.createBatch(var2, var1, var3);
         Service.synchronizer.runOnMainThread(() -> {
            Service.weakMetadataStore.addMarker(var1, de.marcely.bedwars.util.collection.WeakMetadataStore.Marker.OPEN_ARENAS_GUI);
            var4.getGui().open(var1);
         });
      });
   }

   private Batch createBatch(ArenasGUILayout var1, Player var2, @Nullable ArenaCondition var3) {
      final SessionLayout var4 = SessionLayout.fromLayout(var1);
      int var5 = var4.getHeight();
      String var6 = Message.ofString(var1.getTitle()).done(var2);
      ChestGUI var7 = new ChestGUI(var5, var6) {
         public void onClose(Player var1) {
            super.onClose(var1);
            Service.weakMetadataStore.removeMarker(var1, de.marcely.bedwars.util.collection.WeakMetadataStore.Marker.OPEN_ARENAS_GUI);
            if (this.getPlayers().size() <= 1) {
               ArenasGUIRenderer.this.activeDynamicElements.removeAll(Arrays.asList(var4.getDynamicElements()));
            }
         }
      };
      Batch var8 = new Batch(var4, var7, var2);

      for (DynamicElement var12 : var4.getDynamicElements()) {
         var12.setCondition(var3);
      }

      for (Element var16 : var4.getElements()) {
         var16.render(var8);
      }

      Service.synchronizer.runOnMainThread(() -> {
         for (DynamicElement var5x : var4.getDynamicElements()) {
            if (var5x.needsRedrawUpdates()) {
               this.activeDynamicElements.add(var5x);
            }
         }
      });
      return var8;
   }

   public void onUpdate(Arena var1, de.marcely.bedwars.event.ArenaUpdateListener.UpdateType var2) {
      this.onRemoteUpdate(var1.getApiArena(), var2);
   }

   public void onRemoteUpdate(RemoteArena var1, de.marcely.bedwars.event.ArenaUpdateListener.UpdateType var2) {
      ArenaRedrawEvent var3 = ArenaRedrawEvent.fromUpdateType(var2);
      if (var3 != null) {
         if (var3 != ArenaRedrawEvent.UPDATE) {
            this.pendingUpdates.compute(var1, (var1x, var2x) -> {
               if (var2x == null) {
                  var2x = new ArrayList<>(1);
               }

               var2x.add(var3);
               return var2x;
            });
         }

         this.scheduleRedraw();
      }
   }

   private void scheduleRedraw() {
      if (!this.redrawScheduled.getAndSet(true)) {
         if (MBedwars.pluginState.isTaskable()) {
            Bukkit.getScheduler().runTaskLater(MBedwars.instance, () -> {
               this.redrawScheduled.set(false);
               this.redraw();
            }, 5L);
         }
      }
   }

   private void redraw() {
      synchronized (this.pendingUpdates) {
         if (!this.pendingUpdates.isEmpty()) {
            for (Entry var3 : this.pendingUpdates.entrySet()) {
               RemoteArena var4 = (RemoteArena)var3.getKey();
               Collection<ArenaRedrawEvent> var5 = (Collection<ArenaRedrawEvent>)var3.getValue();

               for (DynamicElement var7 : this.activeDynamicElements) {
                  for (ArenaRedrawEvent var9 : var5) {
                     var7.onArenaRedraw(var4, var9);
                  }
               }
            }

            this.pendingUpdates.clear();
         }
      }

      for (DynamicElement var13 : this.activeDynamicElements) {
         var13.onRedrawComplete();
      }
   }
}
