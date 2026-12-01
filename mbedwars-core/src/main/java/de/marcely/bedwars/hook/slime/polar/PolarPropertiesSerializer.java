package de.marcely.bedwars.hook.slime.polar;

import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import java.io.IOException;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.util.Collection;
import live.minehub.polarpaper.core.config.Config;
import org.bukkit.configuration.InvalidConfigurationException;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import de.marcely.bedwars.util.ReflectionUtil;
import de.marcely.bedwars.hook.slime.PropertiesSerializer;

public final class PolarPropertiesSerializer extends PropertiesSerializer {
   public PolarPropertiesSerializer(@Nullable Object var1) {
      super(var1);
   }

   @Override
   public boolean isSupported(Object var1) {
      return var1 instanceof Config;
   }

   @Override
   public byte[] serialize() {
      if (!this.isPresent()) {
         return new byte[0];
      }

      YamlConfiguration var1 = new YamlConfiguration();
      Config var2 = Config.getDefaultConfig(new YamlConfiguration());
      Config var3 = (Config)this.get();

      for (Object var5 : getConfigProperties()) {
         writeProperty(var5, var1, "", var3, var2);
      }

      return var1.saveToString().getBytes(StandardCharsets.UTF_8);
   }

   @Override
   public void deserialize(byte[] var1) { try {
      if (var1.length == 0) {
         this.set(null);
      } else {
         String var2 = new String(var1, StandardCharsets.UTF_8);
         YamlConfiguration var3 = new YamlConfiguration();

         try {
            var3.loadFromString(var2);
         } catch (InvalidConfigurationException var5) {
            throw new IOException(var5);
         }

         YamlConfiguration var4 = new YamlConfiguration();
         var4.set("worlds.meow", var3);
         this.set(Config.readFromConfig(var4, "meow"));
      }
    } catch (Throwable _st) { throw PolarPropertiesSerializer._sneakyThrow(_st); } }

   private static Collection<Object> getConfigProperties() {
      return (Collection<Object>)ReflectionUtil.getDeclaredFieldValue(Config.class, null, "PROPERTIES");
   }

   private static void writeProperty(Object var0, FileConfiguration var1, String var2, Config var3, Config var4) {
      try {
         Method var5 = ReflectionUtil.getDeclaredMethodOrNull(var0.getClass(), "write", new Class[]{FileConfiguration.class, String.class, Config.class, Config.class});
         var5.invoke(var0, var1, var2, var3, var4);
      } catch (Exception var6) {
         var6.printStackTrace();
      }
   }

   @SuppressWarnings("unchecked")
   private static <E extends Throwable> RuntimeException _sneakyThrow(Throwable _e) throws E {
      throw (E)_e;
   }
}
