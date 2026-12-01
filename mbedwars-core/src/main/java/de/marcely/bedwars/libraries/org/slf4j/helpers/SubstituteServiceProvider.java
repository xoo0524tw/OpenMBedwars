package de.marcely.bedwars.libraries.org.slf4j.helpers;

import de.marcely.bedwars.libraries.org.slf4j.ILoggerFactory;
import de.marcely.bedwars.libraries.org.slf4j.IMarkerFactory;
import de.marcely.bedwars.libraries.org.slf4j.spi.MDCAdapter;
import de.marcely.bedwars.libraries.org.slf4j.spi.SLF4JServiceProvider;

public class SubstituteServiceProvider implements SLF4JServiceProvider {
   private SubstituteLoggerFactory loggerFactory = new SubstituteLoggerFactory();
   private IMarkerFactory markerFactory = new BasicMarkerFactory();
   private MDCAdapter mdcAdapter = new BasicMDCAdapter();

   public ILoggerFactory getLoggerFactory() {
      return this.loggerFactory;
   }

   public SubstituteLoggerFactory getSubstituteLoggerFactory() {
      return this.loggerFactory;
   }

   public IMarkerFactory getMarkerFactory() {
      return this.markerFactory;
   }

   public MDCAdapter getMDCAdapter() {
      return this.mdcAdapter;
   }

   public String getRequesteApiVersion() {
      throw new UnsupportedOperationException();
   }

   public void initialize() {
   }
}
