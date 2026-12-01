package de.marcely.bedwars.api.arena;

import de.marcely.bedwars.api.remote.RemoteArena;
import de.marcely.bedwars.tools.PersistentStorage;
import java.io.Reader;
import java.io.Writer;
import java.util.Optional;
import java.util.Set;

public interface ArenaPersistentStorage extends PersistentStorage {
   RemoteArena getArena();

   Set<String> getKeys();

   Optional<String> get(String var1);

   void set(String var1, String var2);

   boolean remove(String var1);

   void setSynchronizedFlag(String var1, boolean var2);

   boolean getSynchronizedFlag(String var1);

   void serialize(Writer var1);

   void deserialize(Reader var1) throws Exception;
}
