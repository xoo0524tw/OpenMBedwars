package de.marcely.bedwars.hook.slime.classic;

import com.grinderwolf.swm.plugin.loaders.file.FileLoader;
import de.marcely.bedwars.annotation.DontObfuscate.b;
import java.io.File;
import java.io.IOException;
import lombok.Generated;
import de.marcely.bedwars.util.StringUtil;

@b
public final class ClassicSingleFileSlimeLoader extends FileLoader {
   private final File file;
   private final String worldName;

   public ClassicSingleFileSlimeLoader(File var1) {
      super(var1.getParentFile());
      if (!var1.getName().endsWith(".slime")) {
         throw new IllegalArgumentException("File's name (" + var1.getName() + ") does not end with .slime");
      }

      this.file = var1;
      this.worldName = StringUtil.replaceLast(var1.getName(), ".slime", "");
   }

   public byte[] loadWorld(String var1, boolean var2) { try {
      try { if (false) throw (IOException)null;
         return super.loadWorld(this.worldName, var2);
      } catch (IOException var4) {
         throw var4;
      } catch (Exception var5) {
         throw new IOException(var5);
      }
    } catch (Throwable _st) { throw ClassicSingleFileSlimeLoader._sneakyThrow(_st); } }

   public boolean worldExists(String var1) {
      return super.worldExists(this.worldName);
   }

   public void saveWorld(String var1, byte[] var2, boolean var3) {
      super.saveWorld(this.worldName, var2, var3);
   }

   public void unlockWorld(String var1) {
      try {
         super.unlockWorld(this.worldName);
      } catch (Exception var3) {
      }
   }

   public boolean isWorldLocked(String var1) {
      return super.isWorldLocked(this.worldName);
   }

   public void deleteWorld(String var1) {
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
