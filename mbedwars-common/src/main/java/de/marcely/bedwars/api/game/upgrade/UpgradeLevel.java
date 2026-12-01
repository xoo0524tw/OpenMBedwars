package de.marcely.bedwars.api.game.upgrade;

import de.marcely.bedwars.api.arena.Arena;
import de.marcely.bedwars.api.arena.Team;
import de.marcely.bedwars.api.game.spawner.DropType;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

public interface UpgradeLevel {
   Upgrade getUpgrade();

   int getLevel();

   ItemStack getIcon();

   void setIcon(ItemStack var1);

   @Nullable
   Integer getForceSlot();

   void setForceSlot(@Nullable Integer var1);

   void setPriceDropType(DropType var1);

   DropType getPriceDropType();

   void setDuration(int var1);

   int getDuration();

   void setRegularPriceAmount(int var1);

   int getPriceAmount(Player var1);

   int getPriceAmount(Arena var1, Team var2);

   int getRegularPriceAmount();

   double getAmplifier();

   void setAmplifier(double var1);

   boolean isTrap();

   @Nullable
   UpgradeTriggerHandler getTriggerHandler();

   String getTriggerHandlerId();

   void setTriggerHandler(UpgradeTriggerHandler var1);

   void setTriggerHandlerId(String var1);

   boolean canAfford(Player var1);
}
