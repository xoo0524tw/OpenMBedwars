package de.marcely.bedwars.specialitem;

import de.marcely.bedwars.util.collection.WeakMetadataStore.Key;
import de.marcely.bedwars.api.event.player.PlayerUseSpecialItemEvent;
import de.marcely.bedwars.api.player.DefaultPlayerAchievement;
import java.time.Duration;
import java.time.Instant;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.CompassMeta;
import de.marcely.bedwars.arena.Arena;
import de.marcely.bedwars.compat.Version;
import de.marcely.bedwars.config.ConfigValue;
import de.marcely.bedwars.core.Service;
import de.marcely.bedwars.message.Message;
import de.marcely.bedwars.message.Messages;

public final class TrackerUseHandler extends DefaultSpecialItemUseSession {
   public TrackerUseHandler(PlayerUseSpecialItemEvent var1) {
      super(var1);
   }

   @Override
   public void handleUse(PlayerUseSpecialItemEvent var1) {
      Player var2 = var1.getPlayer();
      Arena var3 = (Arena)var1.getArena().getNative();
      Instant var4 = Instant.now();
      Instant var5 = (Instant)Service.weakMetadataStore.get(var2, Key.SPECIALITEM_TRACKER_LAST_USE);
      Instant var6 = (Instant)Service.weakMetadataStore.get(var2, Key.SHORT_ANTI_SPAM_TIME);
      if (var6 != null && Duration.between(var6, var4).getSeconds() < 1L) {
         this.stop();
      } else {
         Service.weakMetadataStore.set(var2, Key.SHORT_ANTI_SPAM_TIME, var4);
         long var7 = var5 != null ? Duration.between(var5, var4).getSeconds() : 2147483647L;
         if (var7 <= ConfigValue.tracker_delay) {
            Message.of(Messages.Tracker_ReuseDelay).withPlaceholder("time", "" + (ConfigValue.tracker_delay - var7)).send(var2);
            this.stop();
         } else {
            Service.weakMetadataStore.set(var2, Key.SPECIALITEM_TRACKER_LAST_USE, var4);
            Service.playerAchievementsStorage.getOrLoadSync(var2, var0 -> var0.earn(DefaultPlayerAchievement.USE_TRACKER));
            Player var10 = var3.findNearestEnemy(var2);
            this.stop();
            if (var10 != null) {
               if (Version.getInfo().isAtLeast(Version.R3_21)) {
                  ItemStack var8 = var1.getItem();
                  CompassMeta var9 = (CompassMeta)var8.getItemMeta();
                  var9.setLodestoneTracked(false);
                  var9.setLodestone(var10.getLocation());
                  var8.setItemMeta(var9);
                  var2.getInventory().setItem(var1.getInventorySlot(), var8);
               } else {
                  var2.setCompassTarget(var10.getLocation());
               }

               Message.of(Messages.Tracker_TrackedPlayer).send(var2);
            } else {
               Message.of(Messages.Tracker_Failed_OnlyOne).send(var2);
            }
         }
      }
   }

   @Override
   public void handleStop() {
   }
}
