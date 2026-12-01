package de.marcely.bedwars.libraries.org.slf4j.helpers;

import de.marcely.bedwars.libraries.org.slf4j.Logger;
import de.marcely.bedwars.libraries.org.slf4j.Marker;

/** @deprecated */
public abstract class MarkerIgnoringBase extends NamedLoggerBase implements Logger {
   private static final long serialVersionUID = 9044267456635152283L;

   public boolean isTraceEnabled(Marker var1) {
      return this.isTraceEnabled();
   }

   public void trace(Marker var1, String var2) {
      this.trace(var2);
   }

   public void trace(Marker var1, String var2, Object var3) {
      this.trace(var2, var3);
   }

   public void trace(Marker var1, String var2, Object var3, Object var4) {
      this.trace(var2, var3, var4);
   }

   public void trace(Marker var1, String var2, Object... var3) {
      this.trace(var2, var3);
   }

   public void trace(Marker var1, String var2, Throwable var3) {
      this.trace(var2, var3);
   }

   public boolean isDebugEnabled(Marker var1) {
      return this.isDebugEnabled();
   }

   public void debug(Marker var1, String var2) {
      this.debug(var2);
   }

   public void debug(Marker var1, String var2, Object var3) {
      this.debug(var2, var3);
   }

   public void debug(Marker var1, String var2, Object var3, Object var4) {
      this.debug(var2, var3, var4);
   }

   public void debug(Marker var1, String var2, Object... var3) {
      this.debug(var2, var3);
   }

   public void debug(Marker var1, String var2, Throwable var3) {
      this.debug(var2, var3);
   }

   public boolean isInfoEnabled(Marker var1) {
      return this.isInfoEnabled();
   }

   public void info(Marker var1, String var2) {
      this.info(var2);
   }

   public void info(Marker var1, String var2, Object var3) {
      this.info(var2, var3);
   }

   public void info(Marker var1, String var2, Object var3, Object var4) {
      this.info(var2, var3, var4);
   }

   public void info(Marker var1, String var2, Object... var3) {
      this.info(var2, var3);
   }

   public void info(Marker var1, String var2, Throwable var3) {
      this.info(var2, var3);
   }

   public boolean isWarnEnabled(Marker var1) {
      return this.isWarnEnabled();
   }

   public void warn(Marker var1, String var2) {
      this.warn(var2);
   }

   public void warn(Marker var1, String var2, Object var3) {
      this.warn(var2, var3);
   }

   public void warn(Marker var1, String var2, Object var3, Object var4) {
      this.warn(var2, var3, var4);
   }

   public void warn(Marker var1, String var2, Object... var3) {
      this.warn(var2, var3);
   }

   public void warn(Marker var1, String var2, Throwable var3) {
      this.warn(var2, var3);
   }

   public boolean isErrorEnabled(Marker var1) {
      return this.isErrorEnabled();
   }

   public void error(Marker var1, String var2) {
      this.error(var2);
   }

   public void error(Marker var1, String var2, Object var3) {
      this.error(var2, var3);
   }

   public void error(Marker var1, String var2, Object var3, Object var4) {
      this.error(var2, var3, var4);
   }

   public void error(Marker var1, String var2, Object... var3) {
      this.error(var2, var3);
   }

   public void error(Marker var1, String var2, Throwable var3) {
      this.error(var2, var3);
   }

   @Override
   public String toString() {
      return this.getClass().getName() + "(" + this.getName() + ")";
   }
}
