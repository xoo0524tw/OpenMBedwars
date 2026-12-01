package de.marcely.bedwars.libraries.org.slf4j.helpers;

import de.marcely.bedwars.libraries.org.slf4j.ILoggerFactory;
import de.marcely.bedwars.libraries.org.slf4j.IMarkerFactory;
import de.marcely.bedwars.libraries.org.slf4j.spi.MDCAdapter;
import de.marcely.bedwars.libraries.org.slf4j.spi.SLF4JServiceProvider;

public class NOPServiceProvider implements SLF4JServiceProvider {
   public static String REQUESTED_API_VERSION = "1.8.99";
   private ILoggerFactory loggerFactory = new NOPLoggerFactory();
   private IMarkerFactory markerFactory = new BasicMarkerFactory();
   private MDCAdapter mdcAdapter = new NOPMDCAdapter();

   public ILoggerFactory getLoggerFactory() {
      return this.loggerFactory;
   }

   public IMarkerFactory getMarkerFactory() {
      return this.markerFactory;
   }

   public MDCAdapter getMDCAdapter() {
      return this.mdcAdapter;
   }

   public String getRequesteApiVersion() {
      return REQUESTED_API_VERSION;
   }

   public void initialize() {
   }
}
