package de.marcely.bedwars.gui.arenas;

import lombok.Generated;
import de.marcely.bedwars.arena.picker.CachedArenaCondition;
import de.marcely.bedwars.compat.Version;
import de.marcely.bedwars.gui.arenas.element.Element;

public final class ArenasGUILayout {
   private final String dy;
   private final String dz;
   private final String author;
   private final String title;
   private final String heightExpression;
   private final Version minVersion;
   private final Version maxVersion;
   private final CachedArenaCondition arenaCondition;
   private final Element[] elements;
   private final int dynamicElementsCount;

   @Generated
   public String getName() {
      return this.dy;
   }

   @Generated
   public String getVersion() {
      return this.dz;
   }

   @Generated
   public String getAuthor() {
      return this.author;
   }

   @Generated
   public String getTitle() {
      return this.title;
   }

   @Generated
   public String getHeightExpression() {
      return this.heightExpression;
   }

   @Generated
   public Version getMinVersion() {
      return this.minVersion;
   }

   @Generated
   public Version getMaxVersion() {
      return this.maxVersion;
   }

   @Generated
   public CachedArenaCondition getArenaCondition() {
      return this.arenaCondition;
   }

   @Generated
   public Element[] getElements() {
      return this.elements;
   }

   @Generated
   public int getDynamicElementsCount() {
      return this.dynamicElementsCount;
   }

   @Generated
   public ArenasGUILayout(
      String var1, String var2, String var3, String var4, String var5, Version var6, Version var7, CachedArenaCondition var8, Element[] var9, int var10
   ) {
      this.dy = var1;
      this.dz = var2;
      this.author = var3;
      this.title = var4;
      this.heightExpression = var5;
      this.minVersion = var6;
      this.maxVersion = var7;
      this.arenaCondition = var8;
      this.elements = var9;
      this.dynamicElementsCount = var10;
   }
}
