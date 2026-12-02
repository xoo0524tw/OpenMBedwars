package de.marcely.bedwars.tools.gui;

import de.marcely.bedwars.tools.Validate;
import org.bukkit.entity.Player;

public interface ClickListener {
   void onClick(Player var1, boolean var2, boolean var3);

   default void onNumClick(Player var1, int var2) {
   }

   class Proxy implements ClickListener {
      private final ClickListener listener;

      public Proxy(ClickListener var1) {
         Validate.notNull(var1, "listener");
         this.listener = var1;
      }

      @Override
      public void onClick(Player var1, boolean var2, boolean var3) {
         this.listener.onClick(var1, var2, var3);
      }

      @Override
      public void onNumClick(Player var1, int var2) {
         this.listener.onNumClick(var1, var2);
      }
   }

   class Silent implements ClickListener {
      public static ClickListener INSTANCE = new ClickListener.Silent();

      private Silent() {
      }

      @Override
      public final void onClick(Player var1, boolean var2, boolean var3) {
      }
   }
}
