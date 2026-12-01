package de.marcely.bedwars.api.impl.shop.upgrade;

import de.marcely.bedwars.util.collection.WeakMetadataStore.Key;
import de.marcely.bedwars.api.arena.Team;
import de.marcely.bedwars.api.event.player.PlayerRemoveTrapEvent;
import de.marcely.bedwars.api.event.player.PlayerTriggerUpgradeEvent;
import de.marcely.bedwars.api.game.upgrade.QueuedTrap;
import de.marcely.bedwars.api.game.upgrade.Upgrade;
import de.marcely.bedwars.api.game.upgrade.UpgradeLevel;
import de.marcely.bedwars.api.game.upgrade.UpgradeState;
import de.marcely.bedwars.api.game.upgrade.UpgradeTriggerHandler;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.Validate;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayDeque;
import java.util.Collection;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.logging.Level;
import lombok.Generated;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import de.marcely.bedwars.MBedwars;
import de.marcely.bedwars.arena.Arena;
import de.marcely.bedwars.compat.BukkitUtil;
import de.marcely.bedwars.config.Sounds;
import de.marcely.bedwars.config.shop.UpgradeShopConfig;
import de.marcely.bedwars.core.Service;
import de.marcely.bedwars.message.Message;
import de.marcely.bedwars.message.Messages;

public final class ImplUpgradeState implements UpgradeState {
   private final Arena Ha;
   private final Team Hb;
   private final Map<Upgrade, UpgradeLevel> Hc = new IdentityHashMap<>();
   private final Queue<QueuedTrap> Hd = new ConcurrentLinkedQueue<>();

   public ImplUpgradeState(Arena var1, Team var2) {
      this.Ha = var1;
      this.Hb = var2;
   }

   public de.marcely.bedwars.api.arena.Arena getArena() {
      return this.Ha.getApiArena();
   }

   public int getCurrentLevel(Upgrade var1) {
      Validate.notNull(var1, "upgrade");
      UpgradeLevel var2 = this.Hc.get(var1);
      return var2 != null ? var2.getLevel() : 0;
   }

   @Nullable
   public UpgradeLevel getCurrentUpgradeLevel(Upgrade var1) {
      Validate.notNull(var1, "upgrade");
      return this.Hc.get(var1);
   }

   @Nullable
   public UpgradeLevel setCurrentUpgradeLevel(UpgradeLevel var1) {
      Validate.notNull(var1, "level");
      UpgradeLevel var2 = this.Hc.put(var1.getUpgrade(), var1);
      if (var2 == var1) {
         return var2;
      }

      this.Ha.refreshOpenUpgradeShops(this.Hb);
      return var2;
   }

   @Nullable
   public UpgradeLevel clearUpgrade(Upgrade var1) {
      Validate.notNull(var1, "upgrade");
      return this.Hc.remove(var1);
   }

   public UpgradeLevel getNextUpgradeLevel(Upgrade var1) {
      Validate.notNull(var1, "upgrade");
      return var1.isRepeatable() ? var1.getMinLevel() : var1.getLevel(this.getCurrentLevel(var1) + 1);
   }

   public boolean isMaxLevel(Upgrade var1) {
      Validate.notNull(var1, "upgrade");
      return this.getNextUpgradeLevel(var1) != null;
   }

   public Collection<UpgradeLevel> getActiveUpgrades() {
      return Collections.unmodifiableCollection(this.Hc.values());
   }

   public Queue<QueuedTrap> getQueuedTraps() {
      return new ArrayDeque<>(this.Hd);
   }

   public boolean queueTrap(QueuedTrap var1, boolean var2) {
      Validate.notNull(var1, "level");
      Validate.isTrue(!this.Hd.contains(var1), "trap already queued");
      if (this.Hd.size() >= UpgradeShopConfig.maxTrapsQueueable && !var2) {
         return false;
      }

      boolean var3 = this.Hd.add(var1);
      if (var3) {
         this.Ha.refreshOpenUpgradeShops(this.Hb);
      }

      return var3;
   }

   public boolean removeTrap(QueuedTrap var1, Player var2) {
      Validate.notNull(var1, "trap");
      Validate.notNull(var2, "player");
      if (!this.Hd.contains(var1)) {
         return false;
      }

      PlayerRemoveTrapEvent var3 = new PlayerRemoveTrapEvent(var2, this.Ha.getApiArena(), this, var1);
      Bukkit.getPluginManager().callEvent(var3);
      if (var3.isCancelled()) {
         return false;
      }

      this.Hd.remove(var1);
      this.Ha.refreshOpenUpgradeShops(this.Hb);
      if (var1.getLevel().getTriggerHandler() != null) {
         Message.of(Messages.UpgradeShop_TrapRemove).withPlaceholder("player", BukkitUtil.getPlayerDisplayName(var2)).withPlaceholder("trap", var1.getLevel().getTriggerHandler().getName(var2)).send(var2);
      }

      return true;
   }

   public void clearTrapQueue() {
      if (!this.Hd.isEmpty()) {
         this.Hd.clear();
         this.Ha.refreshOpenUpgradeShops(this.Hb);
      }
   }

   public boolean doUpgrade(UpgradeLevel var1, @Nullable Player var2) {
      Validate.notNull(var1, "level");
      if (!var1.isTrap() && this.Hc.get(var1.getUpgrade()) != var1) {
         UpgradeTriggerHandler var3 = var1.getTriggerHandler();
         PlayerTriggerUpgradeEvent var4 = new PlayerTriggerUpgradeEvent(var2, this.Ha.getApiArena(), this.Hb, var1);
         Bukkit.getPluginManager().callEvent(var4);
         if (!var4.isCancelled()) {
            try {
               if (var3 != null) {
                  var3.onTrigger(var4);
               }
            } catch (Throwable var6) {
               MBedwars.instance
                  .getLogger()
                  .log(Level.SEVERE, "Could not pass UpgradeTriggerHandler " + var3.getId() + " to " + var3.getPlugin().getDescription().getFullName(), var6);
               return false;
            }
         }

         this.Hc.put(var1.getUpgrade(), var1);
         this.Ha.refreshOpenUpgradeShops(this.Hb);
         return true;
      } else {
         return false;
      }
   }

   public void triggerTrap(Player var1, Team var2, boolean var3) {
      Validate.notNull(var1, "player");
      Validate.notNull(var2, "baseTeam");
      QueuedTrap var4 = this.Hd.peek();
      if (var3 || this.canTriggerTrap(var1)) {
         PlayerTriggerUpgradeEvent var5 = new PlayerTriggerUpgradeEvent(var1, this.Ha.getApiArena(), var2, var4.getLevel(), true, true, true, true);
         Bukkit.getPluginManager().callEvent(var5);
         if (!var5.isCancelled()) {
            if (var5.isTakingFromQueue()) {
               var4 = this.Hd.poll();
            }

            if (var4 != null) {
               UpgradeTriggerHandler var6 = var4.getLevel().getTriggerHandler();

               try {
                  if (var6 != null) {
                     var6.onTrigger(var5);
                  }
               } catch (Throwable var9) {
                  MBedwars.instance
                     .getLogger()
                     .log(Level.SEVERE, "Could not pass UpgradeTriggerHandler " + var6.getId() + " to " + var6.getPlugin().getDescription().getFullName(), var9);
               }

               if (var5.isBroadcastingSound()) {
                  Sounds.TRAP_CAUSE.play(var1);
               }

               for (Player var8 : this.Ha.getPlayersHandler().getPlayersInTeam(var2)) {
                  if (var5.isBroadcastingTitle()) {
                     BukkitUtil.sendTitle(var8, Message.of(Messages.Player_Trigger_UpgradeTrap_BigTitle), Message.of(Messages.Player_Trigger_UpgradeTrap_SmallTitle));
                  }

                  if (var5.isBroadcastingMessage()) {
                     Message.of(Messages.Player_Trigger_UpgradeTrap_Chat).send(var8);
                  }

                  if (var5.isBroadcastingSound()) {
                     Sounds.TRAP_OWNER.play(var8);
                  }
               }

               this.Ha.refreshOpenUpgradeShops(var2);
               this.applyTrapTriggerCooldown(var1, var4.getLevel());
            }
         }
      }
   }

   public boolean canTriggerTrap(Player var1) {
      Instant var2 = (Instant)Service.weakMetadataStore.get(var1, Key.TRAP_TRIGGER_COOLDOWN);
      return var2 == null || Instant.now().isAfter(var2);
   }

   public void applyTrapTriggerCooldown(Player var1, UpgradeLevel var2) {
      int var3 = var2.getDuration() != 0 ? var2.getDuration() : UpgradeShopConfig.ip;
      Service.weakMetadataStore.set(var1, Key.TRAP_TRIGGER_COOLDOWN, Instant.now().plus(var3, ChronoUnit.SECONDS));
   }

   @Generated
   public Team getTeam() {
      return this.Hb;
   }
}
