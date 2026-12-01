package de.marcely.bedwars.arena.regen.world;

import de.marcely.bedwars.event.ArenaUpdateListener.UpdateType;
import de.marcely.bedwars.api.remote.RemoteArena;
import de.marcely.bedwars.api.world.block.BlockType;
import de.marcely.bedwars.api.world.block.SpecialBlock;
import org.bukkit.Bukkit;
import org.bukkit.World;
import de.marcely.bedwars.api.impl.world.ImplJoinArenaSignBlock;
import de.marcely.bedwars.api.impl.world.ImplWorldStorage;
import de.marcely.bedwars.arena.Arena;
import de.marcely.bedwars.core.Service;
import de.marcely.bedwars.event.ArenaUpdateListener;

public final class WorldComponentAutoUpdater implements ArenaUpdateListener {
   public void register() {
      Service.arenasContainer.addListener(this);
   }

   public void onUpdate(Arena var1, UpdateType var2) {
      this.onRemoteUpdate(var1.getApiArena(), var2);
   }

   public void onRemoteUpdate(RemoteArena var1, UpdateType var2) {
      if (ImplJoinArenaSignBlock.SUBSCRIBED_UPDATES.contains(var2)) {
         boolean var3 = var2 == UpdateType.ADD || var2 == UpdateType.REMOVE;

         for (World var5 : Bukkit.getWorlds()) {
            ImplWorldStorage var6 = ImplWorldStorage.getOrLoad(var5);

            for (SpecialBlock var8 : var6.getBlocks(BlockType.JOIN_ARENA_SIGN)) {
               ImplJoinArenaSignBlock var9 = (ImplJoinArenaSignBlock)var8;
               if (var3) {
                  var9.invalidateArenaCache();
               }

               if (var1 == var9.getArena()) {
                  var8.update();
               }
            }
         }
      }
   }
}
