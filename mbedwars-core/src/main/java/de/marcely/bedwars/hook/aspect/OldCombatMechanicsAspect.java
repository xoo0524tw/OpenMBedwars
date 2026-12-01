package de.marcely.bedwars.hook.aspect;

import java.util.List;
import de.marcely.bedwars.core.Service;
import de.marcely.bedwars.hook.CompatibilityAspect;
import de.marcely.bedwars.hook.misc.OldCombatMechanics;

public final class OldCombatMechanicsAspect implements CompatibilityAspect {
   public void checkCompatibility(List<String> var1) {
      OldCombatMechanics var2 = (OldCombatMechanics)Service.hookManager.getHook(OldCombatMechanics.class);
      if (var2 != null) {
         if (var2.isFishingKnockbackEnabled()) {
            if (!var2.isCheckCancelled()) {
               var1.add(
                  "Detected interference with OldCombatMechanics:\nOpen the config.yml file of OldCombatMechanics and change 'old-fishing-knockback.checkCancelled' to true to fix it."
               );
            }

            if (var2.isUseEntityDamageEvent()) {
               var1.add(
                  "Detected interference with OldCombatMechanics:\nOpen the config.yml file of OldCombatMechanics and change 'old-fishing-knockback.useEntityDamageEvent' to false to fix it."
               );
            }
         }
      }
   }
}
