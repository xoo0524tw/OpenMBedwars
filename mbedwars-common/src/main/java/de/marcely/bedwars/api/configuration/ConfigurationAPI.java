package de.marcely.bedwars.api.configuration;

import de.marcely.bedwars.api.unsafe.BedwarsAPILayer;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import java.util.Collection;
import java.util.List;

public interface ConfigurationAPI {
   Collection<String> getAllNames();

   @Nullable
   List<String> getDescription(String var1) throws IllegalArgumentException;

   Object getValue(String var1) throws IllegalArgumentException;

   void setValue(String var1, Object var2) throws IllegalArgumentException;

   @Nullable
   Class<?> getValueType(String var1) throws IllegalArgumentException;

   void saveNow(ConfigFile var1) throws IllegalStateException;

   static ConfigurationAPI get() {
      return BedwarsAPILayer.INSTANCE.getConfigurationAPI();
   }
}
