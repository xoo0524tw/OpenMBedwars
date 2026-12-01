package de.marcely.bedwars.libraries.org.slf4j.spi;

import de.marcely.bedwars.libraries.org.slf4j.ILoggerFactory;
import de.marcely.bedwars.libraries.org.slf4j.IMarkerFactory;

public interface SLF4JServiceProvider {
   ILoggerFactory getLoggerFactory();

   IMarkerFactory getMarkerFactory();

   MDCAdapter getMDCAdapter();

   String getRequesteApiVersion();

   void initialize();
}
