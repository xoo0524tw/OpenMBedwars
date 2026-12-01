package de.marcely.bedwars.libraries.org.slf4j.helpers;

import de.marcely.bedwars.libraries.org.slf4j.Logger;
import de.marcely.bedwars.libraries.org.slf4j.LoggerFactory;
import java.io.Serializable;

/** @deprecated */
abstract class NamedLoggerBase implements Logger, Serializable {
   private static final long serialVersionUID = 7535258609338176893L;
   protected String name;

   public String getName() {
      return this.name;
   }

   protected Object readResolve() {
      return LoggerFactory.getLogger(this.getName());
   }
}
