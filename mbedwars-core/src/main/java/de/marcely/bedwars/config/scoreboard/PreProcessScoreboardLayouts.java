package de.marcely.bedwars.config.scoreboard;

import java.util.HashMap;
import java.util.Map;
import lombok.Generated;
import de.marcely.bedwars.gui.arenas.RenderVariant;
import de.marcely.bedwars.gui.hud.scoreboard.RowLazy;
import de.marcely.bedwars.gui.hud.scoreboard.TitleLazy;

public final class PreProcessScoreboardLayouts {
   private final ScoreboardLayout layout;
   private final Map<RenderVariant, PreProcessScoreboardLayouts.ProcessedVariant> variants = new HashMap<>();

   public static PreProcessScoreboardLayouts of(ScoreboardLayout var0) {
      return new PreProcessScoreboardLayouts(var0);
   }

   public PreProcessScoreboardLayouts.ProcessedVariant getVariant(RenderVariant var1) {
      return this.variants.computeIfAbsent(var1, var2 -> PreProcessScoreboardLayouts.ProcessedVariant.create(this.layout, var1));
   }

   @Generated
   private PreProcessScoreboardLayouts(ScoreboardLayout var1) {
      this.layout = var1;
   }

   public static final class ProcessedVariant {
      private final RenderVariant renderVariant;
      private final TitleLazy titleLazy;
      private final RowLazy[] topRows;
      private final RowLazy[] bottomRows;
      private final int totalRows;

      public int getRowCount() {
         return this.totalRows;
      }

      private static PreProcessScoreboardLayouts.ProcessedVariant create(ScoreboardLayout var0, RenderVariant var1) {
         TitleLazy var2 = TitleLazy.create(var0.getTitle(), var1);
         RowLazy[] var3 = new RowLazy[var0.getTopLines().size()];
         RowLazy[] var4 = new RowLazy[var0.getBottomLines().size()];
         int var5 = 0;

         for (int var6 = 0; var6 < var3.length; var6++) {
            var3[var6] = RowLazy.create((String)var0.getTopLines().get(var6), var5++, var1, null);
         }

         for (int var7 = 0; var7 < var4.length; var7++) {
            var4[var7] = RowLazy.create((String)var0.getBottomLines().get(var7), var5++, var1, null);
         }

         return new PreProcessScoreboardLayouts.ProcessedVariant(var1, var2, var3, var4, var5);
      }

      @Generated
      private ProcessedVariant(RenderVariant var1, TitleLazy var2, RowLazy[] var3, RowLazy[] var4, int var5) {
         this.renderVariant = var1;
         this.titleLazy = var2;
         this.topRows = var3;
         this.bottomRows = var4;
         this.totalRows = var5;
      }

      @Generated
      public RenderVariant getRenderVariant() {
         return this.renderVariant;
      }

      @Generated
      public TitleLazy getTitleLazy() {
         return this.titleLazy;
      }

      @Generated
      public RowLazy[] getTopRows() {
         return this.topRows;
      }

      @Generated
      public RowLazy[] getBottomRows() {
         return this.bottomRows;
      }

      @Generated
      public int getTotalRows() {
         return this.totalRows;
      }
   }
}
