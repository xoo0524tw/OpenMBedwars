package de.marcely.bedwars.api.impl.shop.upgrade;

import de.marcely.bedwars.api.arena.Arena;
import de.marcely.bedwars.api.arena.Team;
import de.marcely.bedwars.api.arena.picker.condition.ArenaConditionGroup;
import de.marcely.bedwars.api.game.upgrade.Upgrade;
import de.marcely.bedwars.api.game.upgrade.UpgradeLevel;
import de.marcely.bedwars.api.game.upgrade.UpgradeState;
import de.marcely.bedwars.api.game.upgrade.Upgrade.State;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.Validate;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import lombok.Generated;
import org.bukkit.entity.Player;
import de.marcely.bedwars.arena.picker.CachedArenaCondition;
import de.marcely.bedwars.config.shop.UpgradeShopConfig;

public final class ImplUpgrade implements Upgrade {
   private final String Gy;
   private final boolean Gz;
   private final boolean priceAutoScaling;
   private List<UpgradeLevel> levels;
   private CachedArenaCondition cachedRestriction = CachedArenaCondition.EMPTY;

   public ImplUpgrade(String var1, boolean var2, boolean var3) {
      this.Gy = var1;
      this.Gz = var2;
      this.priceAutoScaling = var3;
   }

   public boolean isPriceAutoScaling() {
      return this.Gz && this.priceAutoScaling;
   }

   @Nullable
   public ArenaConditionGroup getRestriction() {
      return this.cachedRestriction.getConditionGroup();
   }

   public void setRestriction(@Nullable ArenaConditionGroup var1) {
      if (var1 == null) {
         this.cachedRestriction = CachedArenaCondition.EMPTY;
      } else {
         this.cachedRestriction = new CachedArenaCondition(var1);
      }
   }

   public boolean isApplicable(Arena var1) {
      Validate.notNull(var1, "arena");
      return this.cachedRestriction.getConditionGroup() == null || this.cachedRestriction.getConditionGroup().check(var1);
   }

   public void setCachedRestriction(CachedArenaCondition var1) {
      this.cachedRestriction = var1;
   }

   public UpgradeLevel getLevel(int var1) {
      return var1 > 0 && var1 <= this.levels.size() ? this.levels.get(var1 - 1) : null;
   }

   public UpgradeLevel getMinLevel() {
      return this.levels.get(0);
   }

   public UpgradeLevel getMaxLevel() {
      return this.levels.get(this.levels.size() - 1);
   }

   public State getState(Player var1, Arena var2, Team var3) {
      Validate.notNull(var1, "player");
      Validate.notNull(var2, "arena");
      Validate.notNull(var3, "team");
      UpgradeState var4 = var2.getUpgradeState(var3);
      return var4 == null ? State.NOT_UPGRADEABLE : this.getState(var1, var4);
   }

   public State getState(Player var1, UpgradeState var2) {
      UpgradeLevel var3 = var2.getNextUpgradeLevel(this);
      if (var3 == null) {
         return State.MAXIMUM;
      } else if (var3.isTrap() && var2.getQueuedTraps().size() >= UpgradeShopConfig.maxTrapsQueueable) {
         return State.MAXIMUM;
      } else {
         return !var3.canAfford(var1) ? State.NOT_UPGRADEABLE : State.UPGRADEABLE;
      }
   }

   public void setLevels(Collection<UpgradeLevel> var1) {
      ArrayList var2 = new ArrayList(var1.size());
      int var3 = 1;

      while (true) {
         int var4 = var3;
         Optional var5 = var1.stream().filter(var1x -> var1x.getLevel() == var4).findFirst();
         if (!var5.isPresent()) {
            this.levels = Collections.unmodifiableList(var2);
            return;
         }

         var2.add((UpgradeLevel)var5.get());
         var3++;
      }
   }

   @Generated
   public String getId() {
      return this.Gy;
   }

   @Generated
   public boolean isRepeatable() {
      return this.Gz;
   }

   @Generated
   public List<UpgradeLevel> getLevels() {
      return this.levels;
   }
}
