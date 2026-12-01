package de.marcely.bedwars.window;

import java.awt.Color;
import java.awt.Graphics;
import javax.swing.JButton;
import lombok.Generated;

public final class WindowButton extends JButton {
   private static final long serialVersionUID = 1L;
   private Color rolloverColor;
   private Color pressColor;

   public WindowButton(String var1) {
      super(var1);
      this.setRolloverEnabled(false);
      this.setFocusable(false);
      this.setBorderPainted(false);
      this.setContentAreaFilled(false);
   }

   @Override
   protected void paintComponent(Graphics var1) {
      if (this.getModel().isPressed()) {
         var1.setColor(this.pressColor);
      } else if (this.getModel().isRollover()) {
         var1.setColor(this.rolloverColor);
      } else {
         var1.setColor(this.getBackground());
      }

      var1.fillRect(0, 0, this.getWidth(), this.getHeight());
      super.paintComponent(var1);
   }

   @Generated
   public Color getRolloverColor() {
      return this.rolloverColor;
   }

   @Generated
   public Color getPressColor() {
      return this.pressColor;
   }

   @Generated
   public void setRolloverColor(Color var1) {
      this.rolloverColor = var1;
   }

   @Generated
   public void setPressColor(Color var1) {
      this.pressColor = var1;
   }
}
