package de.marcely.bedwars.event.entity;

import de.marcely.bedwars.api.arena.Team;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.ProjectileHitEvent;
import org.bukkit.util.Vector;
import de.marcely.bedwars.arena.Arena;
import de.marcely.bedwars.compat.BukkitUtil;
import de.marcely.bedwars.compat.Version;
import de.marcely.bedwars.core.Service;
import de.marcely.bedwars.hook.misc.OldCombatMechanics;

public final class ProjectileHit implements Listener {
   @EventHandler
   public void onProjectileHit(ProjectileHitEvent var1) {
      if (Version.getInfo().getMajorVersion() > 11 && var1.getEntityType() == BukkitUtil.FISHING_BOBBER_ENTITY_TYPE) {
         Projectile var2 = var1.getEntity();
         if (var2.getShooter() != null && var2.getShooter() instanceof Player) {
            Player var3 = (Player)var2.getShooter();
            Arena var4 = Service.arenasContainer.getArenaByPlayer(var3);
            if (var4 != null) {
               OldCombatMechanics var5 = (OldCombatMechanics)Service.hookManager.getHook(OldCombatMechanics.class);
               if (var5 == null || !var5.isFishingKnockbackEnabled()) {
                  try {
                     Entity var12 = (Entity)ProjectileHitEvent.class.getMethod("getHitEntity").invoke(var1);
                     if (var12 == null || var12.getType() != EntityType.PLAYER) {
                        return;
                     }

                     Player var6 = (Player)var12;
                     Arena var7 = Service.arenasContainer.getArenaByPlayer(var6);
                     if (var7 == null || var7 != var4) {
                        return;
                     }

                     Team var8 = var4.getPlayersHandler().getRecord(var3).getTeam();
                     Team var9 = var7.getPlayersHandler().getRecord(var6).getTeam();
                     if (var8 == var9) {
                        return;
                     }

                     var6.damage(0.1, var2);
                     Vector var10 = var6.getLocation().toVector();
                     var10.subtract(var2.getLocation().toVector()).normalize().setY(0.3);
                     BukkitUtil.setClampedVelocity(var6, var6.getVelocity().add(var10));
                  } catch (Exception var11) {
                     var11.printStackTrace();
                  }
               }
            }
         }
      }
   }
}
