package de.marcely.bedwars.api.game.spawner;

import de.marcely.bedwars.api.arena.PerArenaExpression;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.VarParticle;
import de.marcely.bedwars.tools.VarSound;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

public interface DropType {
   String getId();

   default String getName() {
      return this.getName(null);
   }

   String getName(@Nullable CommandSender var1);

   String getName(@Nullable CommandSender var1, int var2);

   default String getPluralName() {
      return this.getPluralName(null);
   }

   String getPluralName(@Nullable CommandSender var1);

   String getConfigName();

   String getConfigPluralName();

   void setConfigName(String var1);

   void setConfigPluralName(String var1);

   ItemStack[] getDroppingMaterials();

   ItemStack[] getConfigDroppingMaterials();

   void setConfigDroppingMaterials(ItemStack[] var1);

   void setIcon(ItemStack var1);

   ItemStack getIcon();

   PerArenaExpression<Double> getDropDuration();

   void setDropDuration(PerArenaExpression<Double> var1);

   PerArenaExpression<Integer> getDropAmount();

   void setDropAmount(PerArenaExpression<Integer> var1);

   @Nullable
   VarSound getSpawnSound();

   void setSpawnSound(@Nullable VarSound var1);

   @Nullable
   VarParticle getSpawnEffect();

   void setSpawnEffect(@Nullable VarParticle var1);

   int getSpawnRadius();

   void setSpawnRadius(int var1);

   boolean isTranquil();

   void setTranquil(boolean var1);

   boolean isMerging();

   void setMerging(boolean var1);

   @Nullable
   ItemStack getHologramMaterial();

   void setHologramMaterial(@Nullable ItemStack var1);

   PerArenaExpression<Integer> getMaxNearbyItems();

   void setMaxNearbyItems(PerArenaExpression<Integer> var1);

   PerArenaExpression<Integer> getSpawnAtStart();

   void setSpawnAtStart(PerArenaExpression<Integer> var1);

   @Nullable
   String getCustomHandlerId();

   void setCustomHandlerId(String var1);

   @Nullable
   CustomDropTypeHandler getCustomHandler();

   void setCustomHandler(@Nullable CustomDropTypeHandler var1);

   @Nullable
   ConfigurationSection getCustomHandlerConfig();

   int getHoldingAmount(Player var1);

   boolean isRegistered();
}
