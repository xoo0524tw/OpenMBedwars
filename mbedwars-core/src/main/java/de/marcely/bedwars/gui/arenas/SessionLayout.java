package de.marcely.bedwars.gui.arenas;

import de.marcely.bedwars.api.arena.picker.condition.ArenaConditionGroup;
import java.util.Collection;
import java.util.stream.Collectors;
import lombok.Generated;
import de.marcely.bedwars.arena.Arena;
import de.marcely.bedwars.core.LoadException;
import de.marcely.bedwars.core.Service;
import de.marcely.bedwars.hook.placeholder.PlaceholderReplacer;
import de.marcely.bedwars.util.StringUtil;
import de.marcely.bedwars.gui.arenas.element.DynamicElement;
import de.marcely.bedwars.gui.arenas.element.Element;

public final class SessionLayout {
   private final ArenasGUILayout layout;
   private final Element[] elements;
   private final DynamicElement[] dynamicElements;

   public int getHeight() {
      Collection var1 = this.getArenas();
      String var2 = PlaceholderReplacer.of(this.layout.getHeightExpression()).set("arena", () -> "" + var1.size()).done();
      Double var3 = StringUtil.evalDouble(var2);
      if (var3 == null) {
         throw new LoadException("Script for \"height\" has an issue");
      } else {
         return var3.intValue();
      }
   }

   public Collection<Arena> getArenas() {
      ArenaConditionGroup var1 = this.layout.getArenaCondition().getConditionGroup();
      Collection<Arena> var2 = Service.arenasContainer.getAll();
      return var1 != null ? var2.stream().filter(var1x -> var1.check((de.marcely.bedwars.api.arena.Arena)var1x.getApiArena())).collect(Collectors.toList()) : var2;
   }

   public static SessionLayout fromLayout(ArenasGUILayout var0) {
      Element[] var1 = var0.getElements();
      Element[] var2 = new Element[var1.length];
      DynamicElement[] var3 = new DynamicElement[var0.getDynamicElementsCount()];
      int var4 = 0;

      for (int var5 = 0; var5 < var1.length; var5++) {
         Object var6 = var1[var5];
         if (var6 instanceof DynamicElement) {
            DynamicElement var7 = ((DynamicElement)var6).cloneElement();
            var3[var4++] = var7;
            var6 = var7;
         }

         var2[var5] = (Element)var6;
      }

      return new SessionLayout(var0, var2, var3);
   }

   @Generated
   private SessionLayout(ArenasGUILayout var1, Element[] var2, DynamicElement[] var3) {
      this.layout = var1;
      this.elements = var2;
      this.dynamicElements = var3;
   }

   @Generated
   public ArenasGUILayout getLayout() {
      return this.layout;
   }

   @Generated
   public Element[] getElements() {
      return this.elements;
   }

   @Generated
   public DynamicElement[] getDynamicElements() {
      return this.dynamicElements;
   }
}
