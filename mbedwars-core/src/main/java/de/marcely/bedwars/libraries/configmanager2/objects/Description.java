package de.marcely.bedwars.libraries.configmanager2.objects;

import lombok.Generated;

@Deprecated
public class Description extends Config {
   private final boolean base;

   public Description(Tree var1, String var2, String var3) {
      this(var1, var2, var3, false);
   }

   public Description(Tree var1, String var2, String var3, boolean var4) {
      super(var2, var1, var3);
      this.base = var4;
   }

   @Override
   public byte getType() {
      return 4;
   }

   @Generated
   public boolean isBase() {
      return this.base;
   }
}
