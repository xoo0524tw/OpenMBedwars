package de.marcely.bedwars.arena;

import de.marcely.bedwars.api.arena.ArenaStatus;
import de.marcely.bedwars.api.remote.RemoteArena;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.apache.commons.lang.mutable.MutableBoolean;

public final class ArenasGroupList implements Cloneable {
   private final boolean groupByDisplayName;
   public final Map<String, ArenasGroup> groupsByKey = new HashMap<>();
   public final List<ArenasGroup> groups = new ArrayList<>();

   public ArenasGroupList(boolean var1) {
      this.groupByDisplayName = var1;
   }

   public int size() {
      return this.groups.size();
   }

   public void addArena(RemoteArena var1) {
      this.insertArena(var1);
      this.sortGroups();
   }

   public void addAll(Collection<RemoteArena> var1) {
      var1.forEach(this::insertArena);
      this.sortGroups();
   }

   private void insertArena(RemoteArena var1) {
      String var2 = ArenasGroup.getGroupKey(var1, this.groupByDisplayName);
      this.groupsByKey.compute(var2, (var2x, var3) -> {
         if (var3 == null) {
            if (this.groupByDisplayName) {
               var3 = new ArenasGroup(new ArrayList<>(Arrays.asList(var1)));
            } else {
               var3 = new ArenasGroup(var1);
            }

            this.groups.add(var3);
            return var3;
         } else {
            var3.arenas.add(var1);
            return (ArenasGroup)var3;
         }
      });
   }

   public boolean removeArena(RemoteArena var1) {
      return this.removeArenaByKey(var1, ArenasGroup.getGroupKey(var1, this.groupByDisplayName));
   }

   private boolean removeArenaByKey(RemoteArena var1, String var2) {
      MutableBoolean var3 = new MutableBoolean(false);
      this.groupsByKey.computeIfPresent(var2, (var3x, var4) -> {
         if (!var4.arenas.remove(var1)) {
            return (ArenasGroup)var4;
         } else {
            var3.setValue(true);
            if (var4.arenas.isEmpty()) {
               this.groups.remove(var4);
               return null;
            } else {
               return (ArenasGroup)var4;
            }
         }
      });
      if (var3.booleanValue()) {
         this.sortGroups();
      }

      return var3.booleanValue();
   }

   public boolean updateArena(RemoteArena var1) {
      for (ArenasGroup var3 : this.groups) {
         if (var3.arenas.contains(var1)) {
            this.removeArenaByKey(var1, var3.key);
            this.addArena(var1);
            return true;
         }
      }

      return false;
   }

   public void sortGroups() {
      if (!this.groups.isEmpty()) {
         Collections.sort(this.groups, (var0, var1) -> {
            RemoteArena var2 = var0.pickBestArena();
            RemoteArena var3 = var1.pickBestArena();
            ArenaStatus var4 = var2.getStatus();
            ArenaStatus var5 = var3.getStatus();
            if (var4 == var5) {
               return var2.getName().toLowerCase().compareTo(var3.getName().toLowerCase());
            } else if (var4 == ArenaStatus.LOBBY) {
               return -1;
            } else if (var5 == ArenaStatus.LOBBY) {
               return 1;
            } else if (var4 == ArenaStatus.RUNNING) {
               return -1;
            } else {
               return var5 == ArenaStatus.RUNNING ? 1 : var2.getName().toLowerCase().compareTo(var3.getName().toLowerCase());
            }
         });
      }
   }

   public ArenasGroupList copy() {
      ArenasGroupList var1 = new ArenasGroupList(this.groupByDisplayName);

      for (ArenasGroup var3 : this.groups) {
         var3 = var3.copy();
         var1.groupsByKey.put(var3.key, var3);
         var1.groups.add(var3);
      }

      return var1;
   }
}
