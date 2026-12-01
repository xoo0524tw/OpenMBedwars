package de.marcely.bedwars.gui.hud;

import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import de.marcely.bedwars.MBedwars;
import de.marcely.bedwars.compat.Version;
import de.marcely.bedwars.config.ConfigValue;
import de.marcely.bedwars.nms.handler.VersionHandler21;

public abstract class LocatorBarHandler {
   public abstract void hideForPlayer(Player var1);

   public abstract void showForPlayer(Player var1);

   public static LocatorBarHandler create() {
      return Version.getInfo().isAtLeast(Version.R5_21) ? new LocatorBarHandler.Modern() : new LocatorBarHandler.NoOp();
   }

   public static final class Modern extends LocatorBarHandler {
      private static final NamespacedKey DISABLE_KEY = new NamespacedKey(MBedwars.instance, "disable");

      private Modern() {
      }

      @Override
      public void hideForPlayer(Player var1) {
         if (ConfigValue.disable_locator_bar) {
            ((VersionHandler21)Version.getHandler()).hidePlayerWaypoint(var1, DISABLE_KEY);
         }
      }

      @Override
      public void showForPlayer(Player var1) {
         if (ConfigValue.disable_locator_bar) {
            ((VersionHandler21)Version.getHandler()).showPlayerWaypoint(var1, DISABLE_KEY);
         }
      }
   }

   public static final class NoOp extends LocatorBarHandler {
      private NoOp() {
      }

      @Override
      public void hideForPlayer(Player var1) {
      }

      @Override
      public void showForPlayer(Player var1) {
      }
   }
}
