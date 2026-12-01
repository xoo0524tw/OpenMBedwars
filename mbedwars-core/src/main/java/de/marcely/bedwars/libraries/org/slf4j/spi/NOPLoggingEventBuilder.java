package de.marcely.bedwars.libraries.org.slf4j.spi;

import de.marcely.bedwars.libraries.org.slf4j.Marker;
import java.util.function.Supplier;

public class NOPLoggingEventBuilder implements LoggingEventBuilder {
   static final NOPLoggingEventBuilder SINGLETON = new NOPLoggingEventBuilder();

   public static LoggingEventBuilder singleton() {
      return SINGLETON;
   }

   public LoggingEventBuilder addMarker(Marker var1) {
      return singleton();
   }

   public LoggingEventBuilder addArgument(Object var1) {
      return singleton();
   }

   public LoggingEventBuilder addArgument(Supplier<Object> var1) {
      return singleton();
   }

   public LoggingEventBuilder addKeyValue(String var1, Object var2) {
      return singleton();
   }

   public LoggingEventBuilder addKeyValue(String var1, Supplier<Object> var2) {
      return singleton();
   }

   public LoggingEventBuilder setCause(Throwable var1) {
      return singleton();
   }

   public void log(String var1) {
   }

   public void log(Supplier<String> var1) {
   }

   public void log(String var1, Object var2) {
   }

   public void log(String var1, Object var2, Object var3) {
   }

   public void log(String var1, Object... var2) {
   }
}
