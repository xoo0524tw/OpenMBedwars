package de.marcely.bedwars.gui.hud;

import org.bukkit.entity.Player;
import de.marcely.bedwars.config.ConfigValue;
import de.marcely.bedwars.util.MathUtil;

public final class BeautifulExpBar {
   private final long startTimeMillis;
   private long targetTimeMillis;
   private long lerpStartTimeMillis = -1L;
   private long lerpFromTargetMillis;
   private long lerpDurationMillis;

   public BeautifulExpBar(double var1) {
      this.startTimeMillis = System.currentTimeMillis();
      this.setValue(var1);
   }

   public void update(Iterable<Player> var1) {
      if (ConfigValue.lobby_exbar_animation) {
         long var2 = this.targetTimeMillis;
         double var4 = this.getValue();
         if (this.lerpStartTimeMillis != -1L) {
            long var6 = this.lerpStartTimeMillis + this.lerpDurationMillis - System.currentTimeMillis();
            if (var6 > 0L) {
               long var8 = this.targetTimeMillis - this.lerpFromTargetMillis;
               var2 = this.lerpFromTargetMillis + (long)(var8 * (1.0 - (double)var6 / this.lerpDurationMillis));
            } else {
               this.lerpStartTimeMillis = -1L;
            }
         }

         var2 -= 1000L;
         double var11 = (double)(var2 - System.currentTimeMillis()) / (var2 - this.startTimeMillis);

         for (Player var9 : var1) {
            var9.setLevel(Math.max((int)var4, 0));
            var9.setExp(MathUtil.clamp((float)var11, 0.0F, 1.0F));
         }
      }
   }

   public double getValue() {
      return (this.targetTimeMillis - System.currentTimeMillis()) / 1000.0;
   }

   public void setValue(double var1) {
      this.setValue(var1, true);
   }

   public void setValue(double var1, boolean var3) {
      if (!var3) {
         this.lerpStartTimeMillis = System.currentTimeMillis();
         this.lerpFromTargetMillis = this.targetTimeMillis;
         this.lerpDurationMillis = 1000L;
      }

      this.targetTimeMillis = System.currentTimeMillis() + (long)(var1 * 1000.0);
   }
}
