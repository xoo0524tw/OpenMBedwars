package de.marcely.bedwars.arena.regen.world;

import java.io.File;
import java.util.Optional;
import java.util.function.Consumer;
import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.entity.Player;
import de.marcely.bedwars.compat.BukkitUtil;
import de.marcely.bedwars.compat.wrapper.Wrappers;
import de.marcely.bedwars.hook.slime.PropertiesSerializer;

public abstract class WorldFormatHandler {
   public abstract CustomWorldFormat getFormat();

   public abstract PropertiesSerializer createPropertiesSerializer(Object var1);

   public abstract boolean isFormatWorld(World var1);

   public abstract boolean isLoaded(World var1);

   public abstract void saveWorld(World var1, File var2, PropertiesSerializer var3);

   public abstract void loadWorld(String var1, File var2, PropertiesSerializer var3, Consumer<Optional<Throwable>> var4);

   protected void disableWorldAutoSave(String var1) {
      World var2 = Bukkit.getWorld(var1);
      if (var2 != null) {
         Wrappers.world().setMobGriefing(var2, true);
      }
   }

   public static boolean unloadWorldSafely(String var0) {
      World var1 = Bukkit.getWorld(var0);
      if (var1 == null) {
         return false;
      }

      for (Player var3 : var1.getPlayers()) {
         var3.teleport(BukkitUtil.getMainWorld().getSpawnLocation());
      }

      Bukkit.unloadWorld(var1, false);
      if (BukkitUtil.isWorldLoaded(var1)) {
         throw new IllegalStateException("Failed to unload the world (Possibly it failed to tp the players out of it?)");
      } else {
         return true;
      }
   }
}
