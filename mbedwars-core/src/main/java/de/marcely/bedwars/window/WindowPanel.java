package de.marcely.bedwars.window;

import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.JPanel;
import javax.swing.Timer;

public final class WindowPanel extends JPanel {
   private static final long serialVersionUID = 1L;
   private static final float HUE_MIN = 0.55F;
   private static final float HUE_MAX = 0.8055556F;
   private static final float SATURATION_MIN = 0.6944444F;
   private static final float SATURATION_MAX = 0.9722222F;
   private final Timer timer;
   private double delta = 0.0;
   private Color color1 = Color.white;
   private Color color2 = Color.black;

   public WindowPanel() {
      this.timer = new Timer(5, new ActionListener() {
         long lastUpdate = System.currentTimeMillis();

         @Override
         public void actionPerformed(ActionEvent var1) {
            long var2 = System.currentTimeMillis();
            WindowPanel.this.delta += 2.0E-4 * (var2 - this.lastUpdate);
            this.lastUpdate = var2;
            float var4 = (float)Math.cos(WindowPanel.this.delta) / 1.0F * 0.25555557F + 0.55F;
            float var5 = (float)Math.cos(WindowPanel.this.delta * 0.25) * 0.2777778F + 0.6944444F;
            WindowPanel.this.color1 = Color.getHSBColor(var4, var5, 0.8F);
            WindowPanel.this.color2 = Color.getHSBColor(var4 + 0.2F, var5, 0.8F);
            WindowPanel.this.repaint();
         }
      });
      this.timer.start();
   }

   @Override
   public void paintComponent(Graphics var1) {
      super.paintComponent(var1);
      Graphics2D var2 = (Graphics2D)var1;
      float var3 = (float)Math.sin(this.delta * 0.1) * 200.0F;
      GradientPaint var4 = new GradientPaint(0.0F, 0.0F, this.color1, this.getWidth(), -var3, this.color2, true);
      var2.setPaint(var4);
      var2.fillRect(0, 0, this.getWidth(), this.getHeight());
   }
}
