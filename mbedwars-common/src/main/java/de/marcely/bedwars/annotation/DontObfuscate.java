package de.marcely.bedwars.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Target;

public final class DontObfuscate {
   @Target(ElementType.TYPE)
   public @interface a {
   }

   @Target(ElementType.TYPE)
   public @interface b {
   }
}
