package de.marcely.bedwars.libraries.org.slf4j.helpers;

import de.marcely.bedwars.libraries.org.slf4j.ILoggerFactory;
import de.marcely.bedwars.libraries.org.slf4j.Logger;

public class NOPLoggerFactory implements ILoggerFactory {
   public Logger getLogger(String var1) {
      return NOPLogger.NOP_LOGGER;
   }
}
