package de.marcely.bedwars.libraries.org.slf4j.helpers;

import de.marcely.bedwars.libraries.org.slf4j.spi.MDCAdapter;
import java.util.Map;

public class NOPMDCAdapter implements MDCAdapter {
   public void clear() {
   }

   public String get(String var1) {
      return null;
   }

   public void put(String var1, String var2) {
   }

   public void remove(String var1) {
   }

   public Map<String, String> getCopyOfContextMap() {
      return null;
   }

   public void setContextMap(Map<String, String> var1) {
   }
}
