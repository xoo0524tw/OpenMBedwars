package de.marcely.bedwars.arena.regen.processor;

import de.marcely.bedwars.tools.ExecutionChain;
import java.io.File;
import org.bukkit.Bukkit;
import org.bukkit.World;
import de.marcely.bedwars.arena.Arena;
import de.marcely.bedwars.core.Service;
import de.marcely.bedwars.arena.regen.world.WorldFormatHook;

public final class CustomWorldFormatRegenerationProcessor extends WorldRegenerationProcessor {
   @Override
   public ExecutionChain buildChain(Arena var1, File var2, ExecutionChain var3) {
      WorldFormatHook var4 = Service.hookManager.getWorldFormatHook(var1.getCustomWorldFormat());
      return var3.then(
            () -> {
               if (!var1.usesCustomWorldFormat()) {
                  throw new IllegalStateException("Arena is no longer a custom format");
               } else if (var4 == null || var4.getFormat() != var1.getCustomWorldFormat()) {
                  throw new IllegalStateException(
                     "World has been stored in " + var1.getCustomWorldFormat().getPluginName() + "'s format, but that system is not active (plugin missing or wrong server fork)."
                  );
               }
            }
         )
         .thenLoose((var3x, var4x) -> this.prepareWorldUnload(var1, var2, var3x, var4x, true))
         .syncLater(2L)
         .thenLoose((var4x, var5) -> var4.loadWorld(var1.getGameWorldName(), var2, var1.getCustomWorldProperties(), var4xx -> {
            if (var4xx.isPresent()) {
               var5.accept((Exception)var4xx.get());
            } else {
               World var5x = Bukkit.getWorld(var1.getGameWorldName());
               if (var5x != null) {
                  var1.setWorld(var5x, false);
                  this.configureLoadedWorld(var5x);
                  var4x.run();
               } else {
                  var5.accept(new IllegalStateException("It seems like we succeded, but the world is missing?"));
               }
            }
         }));
   }
}
