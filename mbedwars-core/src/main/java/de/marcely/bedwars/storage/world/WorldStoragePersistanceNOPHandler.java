package de.marcely.bedwars.storage.world;

public final class WorldStoragePersistanceNOPHandler implements WorldStoragePersistanceHandler {
   public boolean isAsync() {
      return true;
   }

   public void load() {
   }

   public void saveAsync() {
   }
}
