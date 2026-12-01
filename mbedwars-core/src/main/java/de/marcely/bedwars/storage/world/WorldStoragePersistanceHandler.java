package de.marcely.bedwars.storage.world;

public interface WorldStoragePersistanceHandler {
   boolean isAsync();

   void load();

   void saveAsync();
}
