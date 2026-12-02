package de.marcely.bedwars.tools;

import java.util.Set;

public interface PersistentStorage extends StringMapSerializationHelper {
   Set<String> getKeys();

   void set(String var1, String var2);

   boolean remove(String var1);

   void saveAsync();

   interface Holder {
      PersistentStorage getPersistentStorage();
   }
}
