package de.marcely.bedwars.api;

import java.time.Duration;
import java.util.Collection;

public interface MigrationProcess {
   MigrationProcess.Origin getOrigin();

   boolean isModifyingPlayerData();

   boolean run();

   boolean cancel();

   boolean isRunning();

   void addCallback(MigrationProcess.Callback var1);

   boolean removeCallback(MigrationProcess.Callback var1);

   Collection<MigrationProcess.Callback> getCallbacks();

   interface Callback {
      void onSuccess(Duration var1);

      void onFail(Duration var1, String var2);
   }

   enum Origin {
      BEDWARS1058,
      BEDWARS_RELOADED,
      LOCAL,
      SQL,
      MONGO_DB;

      public boolean isStorage() {
         switch (this) {
            case LOCAL:
            case SQL:
            case MONGO_DB:
               return true;
            default:
               return false;
         }
      }
   }
}
