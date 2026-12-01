package de.marcely.bedwars.hook.slime.aswm;

import com.infernalsuite.aswm.api.exceptions.UnknownWorldException;
import com.infernalsuite.aswm.api.loaders.SlimeLoader;
import de.marcely.bedwars.annotation.DontObfuscate.b;
import java.io.File;
import java.nio.file.Files;
import java.util.Collections;
import java.util.List;
import lombok.Generated;
import de.marcely.bedwars.util.StringUtil;

@b
public final class AswmAdvancedSingleFileSlimeLoader implements SlimeLoader {
   private final File file;
   private final String worldName;

   public AswmAdvancedSingleFileSlimeLoader(File var1) {
      if (!var1.getName().endsWith(".slime")) {
         throw new IllegalArgumentException("File's name (" + var1.getName() + ") does not end with .slime");
      }

      this.file = var1;
      this.worldName = StringUtil.replaceLast(var1.getName(), ".slime", "");
      this.file.getParentFile().mkdirs();
   }

   public byte[] loadWorld(String var1) { try {
      if (!this.file.exists()) {
         throw new UnknownWorldException(this.file.getPath());
      } else {
         return Files.readAllBytes(this.file.toPath());
      }
    } catch (Throwable _st) { throw AswmAdvancedSingleFileSlimeLoader._sneakyThrow(_st); } }

   public byte[] readWorld(String var1) {
      return this.loadWorld(var1);
   }

   public boolean worldExists(String var1) {
      return this.file.exists();
   }

   public List<String> listWorlds() {
      return Collections.singletonList(this.worldName);
   }

   public void saveWorld(String var1, byte[] var2) { try {
      Files.write(this.file.toPath(), var2);
    } catch (Throwable _st) { throw AswmAdvancedSingleFileSlimeLoader._sneakyThrow(_st); } }

   public void deleteWorld(String var1) {
   }

   public void acquireLock(String var1) {
   }

   public boolean isWorldLocked(String var1) {
      return false;
   }

   public void unlockWorld(String var1) {
   }

   @Generated
   public File getFile() {
      return this.file;
   }

   @SuppressWarnings("unchecked")
   private static <E extends Throwable> RuntimeException _sneakyThrow(Throwable _e) throws E {
      throw (E)_e;
   }
}
