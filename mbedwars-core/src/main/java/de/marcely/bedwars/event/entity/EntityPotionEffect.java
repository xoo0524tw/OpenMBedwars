package de.marcely.bedwars.event.entity;

import de.marcely.bedwars.api.player.DefaultPlayerAchievement;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityPotionEffectEvent;
import org.bukkit.event.entity.EntityPotionEffectEvent.Action;
import org.bukkit.event.entity.EntityPotionEffectEvent.Cause;
import org.bukkit.potion.PotionEffectType;
import de.marcely.bedwars.arena.Arena;
import de.marcely.bedwars.core.Service;

public final class EntityPotionEffect implements Listener {
   @EventHandler(priority = EventPriority.MONITOR)
   public void onEntityPotionEffect(EntityPotionEffectEvent var1) {
      if (!var1.isCancelled() && Service.playerArmorInvisibilityHandler.isActive() && var1.getEntityType() == EntityType.PLAYER) {
         Player var2 = (Player)var1.getEntity();
         Arena var3 = Service.arenasContainer.getArenaByPlayer(var2);
         if (var3 != null) {
            if (var1.getAction() == Action.ADDED) {
               if (var1.getNewEffect().getType().equals(PotionEffectType.INVISIBILITY)) {
                  Service.playerArmorInvisibilityHandler.hideArmor(var2, var3);
                  if (!Service.spectatorsContainer.isSpectating(var2) && var1.getCause() != Cause.PLUGIN) {
                     Service.playerAchievementsStorage.getOrLoad(var2, var0 -> var0.earn(DefaultPlayerAchievement.USE_INVIS_POTION));
                  }
               }
            } else if (var1.getAction() == Action.REMOVED) {
               if (var1.getOldEffect().getType().equals(PotionEffectType.INVISIBILITY)) {
                  Service.playerArmorInvisibilityHandler.showArmor(var2, var3);
               }
            } else if (var1.getAction() == Action.CLEARED) {
               Service.playerArmorInvisibilityHandler.showArmor(var2, var3);
            }
         }
      }
   }
}
