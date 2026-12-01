package de.marcely.bedwars.libraries.org.slf4j.helpers;

import de.marcely.bedwars.libraries.org.slf4j.IMarkerFactory;
import de.marcely.bedwars.libraries.org.slf4j.Marker;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

public class BasicMarkerFactory implements IMarkerFactory {
   private final ConcurrentMap<String, Marker> markerMap = new ConcurrentHashMap<>();

   public Marker getMarker(String var1) {
      if (var1 == null) {
         throw new IllegalArgumentException("Marker name cannot be null");
      }

      Object var2 = this.markerMap.get(var1);
      if (var2 == null) {
         var2 = new BasicMarker(var1);
         Marker var3 = this.markerMap.putIfAbsent(var1, (Marker)var2);
         if (var3 != null) {
            var2 = var3;
         }
      }

      return (Marker)var2;
   }

   public boolean exists(String var1) {
      return var1 == null ? false : this.markerMap.containsKey(var1);
   }

   public boolean detachMarker(String var1) {
      return var1 == null ? false : this.markerMap.remove(var1) != null;
   }

   public Marker getDetachedMarker(String var1) {
      return new BasicMarker(var1);
   }
}
