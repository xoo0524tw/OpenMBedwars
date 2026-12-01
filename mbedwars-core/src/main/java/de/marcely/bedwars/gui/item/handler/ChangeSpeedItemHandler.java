package de.marcely.bedwars.gui.item.handler;

import de.marcely.bedwars.api.game.spectator.Spectator;
import de.marcely.bedwars.api.game.spectator.SpectatorItem;
import de.marcely.bedwars.api.game.spectator.SpectatorItemHandlerType;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import java.util.Comparator;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import de.marcely.bedwars.compat.Version;
import de.marcely.bedwars.config.ConfigValue;
import de.marcely.bedwars.config.Sounds;
import de.marcely.bedwars.util.StringUtil;

public final class ChangeSpeedItemHandler extends DefaultSpectatorItemHandler {
   public ChangeSpeedItemHandler() {
      super(SpectatorItemHandlerType.CHANGE_SPEED);
   }

   @Override
   public void handleUse(Spectator var1, SpectatorItem var2) {
      if (!ConfigValue.spectator_changespeed_types.isEmpty()) {
         Player var3 = var1.getPlayer();
         ChangeSpeedItemHandler.SpeedLevel var4 = findCurrentSpeed(var3.getFlySpeed());
         if (var4 != null) {
            var4 = getNextSpeed(var4);
         } else {
            var4 = (ChangeSpeedItemHandler.SpeedLevel)ConfigValue.spectator_changespeed_types.get(0);
         }

         String var5 = "";
         int var6 = 0;

         for (int var7 = 0; var7 < ConfigValue.spectator_changespeed_types.size(); var7++) {
            ChangeSpeedItemHandler.SpeedLevel var8 = (ChangeSpeedItemHandler.SpeedLevel)ConfigValue.spectator_changespeed_types.get(var7);
            if (var8.equals(var4)) {
               var5 = var5 + var8.displayName;
               var6 = var7;
            } else {
               var5 = var5 + ChatColor.GRAY + StringUtil.stripColors(var8.displayName);
            }

            if (var7 + 1 < ConfigValue.spectator_changespeed_types.size()) {
               var5 = var5 + ChatColor.BLACK + " | ";
            }
         }

         var3.setFlySpeed(var4.getNormalizedSpeed());
         Sounds.SPECTATOR_CHANGE_SPEED.play(var3, var3.getLocation(), (float)var6 / (ConfigValue.spectator_changespeed_types.size() - 1) + 1.0F, null);
         Version.getHandler().sendActionBar(var3, (String)var5);
      }
   }

   @Override
   public boolean isVisible(Spectator var1, SpectatorItem var2) {
      return true;
   }

   @Nullable
   private static ChangeSpeedItemHandler.SpeedLevel findCurrentSpeed(float var0) {
      return ConfigValue.spectator_changespeed_types
         .stream()
         .filter(var1 -> var1.getNormalizedSpeed() <= var0)
         .max(Comparator.comparingDouble(ChangeSpeedItemHandler.SpeedLevel::getNormalizedSpeed))
         .orElse(null);
   }

   private static ChangeSpeedItemHandler.SpeedLevel getNextSpeed(ChangeSpeedItemHandler.SpeedLevel var0) {
      int var1 = ConfigValue.spectator_changespeed_types.indexOf(var0) + 1;
      if (var1 >= ConfigValue.spectator_changespeed_types.size()) {
         var1 = 0;
      }

      return (ChangeSpeedItemHandler.SpeedLevel)ConfigValue.spectator_changespeed_types.get(var1);
   }

   public static final class SpeedLevel {
      public final String displayName;
      public final float speed;

      public SpeedLevel(String var1, float var2) {
         this.displayName = var1;
         this.speed = var2;
      }

      public float getNormalizedSpeed() {
         if (this.speed < 0.0F) {
            return 0.0F;
         } else {
            return this.speed > 10.0F ? 10.0F : this.speed / 10.0F;
         }
      }
   }
}
