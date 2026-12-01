package de.marcely.bedwars.api.message;

import de.marcely.bedwars.libraries.org.jetbrains.annotations.NotNull;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.Validate;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.Plugin;

public final class DefaultMessageMappings implements Map<String, String> {
   private final Plugin plugin;
   private final Map<String, String> entries = new HashMap<>();

   public DefaultMessageMappings(Plugin var1) {
      Validate.notNull(var1, "plugin");
      this.plugin = var1;
   }

   public Plugin getPlugin() {
      return this.plugin;
   }

   @Override
   public int size() {
      return this.entries.size();
   }

   @Override
   public boolean isEmpty() {
      return this.entries.isEmpty();
   }

   @Override
   public boolean containsKey(Object var1) {
      return this.entries.containsKey(((String)var1).toLowerCase());
   }

   @Override
   public boolean containsValue(Object var1) {
      return this.entries.containsValue(var1);
   }

   public String get(Object var1) {
      Validate.notNull(var1, "key");
      return this.entries.get(((String)var1).toLowerCase());
   }

   @Nullable
   public String put(String var1, String var2) {
      Validate.notNull(var1, "key");
      Validate.notNull(var2, "value");
      return this.entries.put(var1.toLowerCase(), var2);
   }

   public String remove(Object var1) {
      Validate.notNull(var1, "key");
      return this.entries.remove(var1);
   }

   @Override
   public void putAll(@NotNull Map<? extends String, ? extends String> var1) {
      Validate.notNull(var1, "map");
      var1.forEach((var1x, var2) -> this.put(var1x.toLowerCase(), var2));
   }

   @Override
   public void clear() {
      this.entries.clear();
   }

   @NotNull
   @Override
   public Set<String> keySet() {
      return this.entries.keySet();
   }

   @NotNull
   @Override
   public Collection<String> values() {
      return this.entries.values();
   }

   @NotNull
   @Override
   public Set<Entry<String, String>> entrySet() {
      return this.entries.entrySet();
   }

   public static DefaultMessageMappings loadInternalYAML(Plugin var0, InputStream var1) {
      Validate.notNull(var1, "stream");

      try {
         try {
            Validate.notNull(var0, "plugin");
            Validate.isTrue(var0.isEnabled(), "plugin is not enabled");
            YamlConfiguration var2 = YamlConfiguration.loadConfiguration(new InputStreamReader(var1, StandardCharsets.UTF_8));
            DefaultMessageMappings var3 = new DefaultMessageMappings(var0);

            for (String var5 : var2.getKeys(false)) {
               if (var2.isString(var5)) {
                  var3.put(var5, var2.getString(var5));
               } else {
                  if (!var2.isList(var5)) {
                     throw new IOException("Entry \"" + var5 + "\" has a invalid type (neither a String nor a List)");
                  }

                  var3.put(var5, String.join("\\n", var2.getStringList(var5)));
               }
            }

            return var3;
         } catch (IOException var10) {
            throw var10;
         } catch (Exception var11) {
            throw new IOException(var11);
         } finally {
            var1.close();
         }
      } catch (Throwable var12) {
         throw sneakyThrow(var12);
      }
   }

   @SuppressWarnings("unchecked")
   private static <E extends Throwable> RuntimeException sneakyThrow(Throwable e) throws E {
      throw (E)e;
   }
}
