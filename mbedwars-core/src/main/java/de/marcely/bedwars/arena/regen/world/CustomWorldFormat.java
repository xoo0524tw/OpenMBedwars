package de.marcely.bedwars.arena.regen.world;

import lombok.Generated;

public enum CustomWorldFormat {
   SWM("SlimeWorldManager", "slime"),
   POLAR("PolarPaper", "polar");

   private final String Dw;
   private final String Dx;

   @Generated
   CustomWorldFormat(String var3, String var4) {
      this.Dw = var3;
      this.Dx = var4;
   }

   @Generated
   public String getPluginName() {
      return this.Dw;
   }

   @Generated
   public String getFileExtension() {
      return this.Dx;
   }
}
