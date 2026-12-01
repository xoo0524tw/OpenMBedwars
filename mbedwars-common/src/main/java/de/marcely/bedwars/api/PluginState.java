package de.marcely.bedwars.api;

public enum PluginState {
   LOADING,
   ENABLING,
   RUNNING,
   START_FAILED,
   DISABLING,
   DISABLED;

   public boolean isTaskable() {
      switch (this) {
         case ENABLING:
         case RUNNING:
            return true;
         default:
            return false;
      }
   }
}
