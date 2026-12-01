package de.marcely.bedwars.window;

import java.awt.Color;
import java.awt.Graphics;
import javax.swing.JButton;
import lombok.Generated;

public final class WindowProgressButton extends JButton {
   private static final long serialVersionUID = 1L;
   private Color pressColor;
   private Color progressColor;
   private Color progressPressColor;
   private float progress;

   public WindowProgressButton(String var1) {
      super(var1);
      this.setRolloverEnabled(false);
      this.setFocusable(false);
      this.setBorderPainted(false);
      this.setContentAreaFilled(false);
   }

   @Override
   protected void paintComponent(Graphics var1) {
      float var2 = this.getWidth() / 100.0F * this.progress;
      float var3 = this.getWidth() - var2;
      if (this.getModel().isPressed()) {
         var1.setColor(this.progressPressColor);
      } else {
         var1.setColor(this.progressColor);
      }

      var1.fillRect(0, 0, (int)var2, this.getHeight());
      if (this.getModel().isPressed()) {
         var1.setColor(this.pressColor);
      } else {
         var1.setColor(this.getBackground());
      }

      var1.fillRect((int)var2, 0, (int)var3, this.getHeight());
      super.paintComponent(var1);
   }

   @Generated
   public Color getPressColor() {
      return this.pressColor;
   }

   @Generated
   public Color getProgressColor() {
      return this.progressColor;
   }

   @Generated
   public Color getProgressPressColor() {
      return this.progressPressColor;
   }

   @Generated
   public void setPressColor(Color var1) {
      this.pressColor = var1;
   }

   @Generated
   public void setProgressColor(Color var1) {
      this.progressColor = var1;
   }

   @Generated
   public void setProgressPressColor(Color var1) {
      this.progressPressColor = var1;
   }

   @Generated
   public float getProgress() {
      return this.progress;
   }

   @Generated
   public void setProgress(float var1) {
      this.progress = var1;
   }
}
