package de.marcely.bedwars.event.player;

import de.marcely.bedwars.util.collection.WeakMetadataStore.Key;
import de.marcely.bedwars.api.arena.ArenaStatus;
import de.marcely.bedwars.api.game.shop.ShopOpenCause;
import java.util.function.Consumer;
import org.bukkit.Bukkit;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Hanging;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import de.marcely.bedwars.arena.Arena;
import de.marcely.bedwars.compat.material.CustomItemStack;
import de.marcely.bedwars.compat.material.MaterialTag;
import de.marcely.bedwars.compat.Version;
import de.marcely.bedwars.config.ConfigValue;
import de.marcely.bedwars.core.Service;
import de.marcely.bedwars.event.SpecialItemUse;
import de.marcely.bedwars.hook.placeholder.PlaceholderReplacer;
import de.marcely.bedwars.shop.Shop;

public final class PlayerInteractEntity implements Listener {
   @EventHandler
   public void onPlayerInteractEntity(PlayerInteractEntityEvent var1) {
      Entity var2 = var1.getRightClicked();
      Player var3 = var1.getPlayer();
      if (var2 != null && var3 != null) {
         if (Service.spectatorsContainer.isSpectating(var3)) {
            var1.setCancelled(true);
         } else {
            Arena var4 = Service.arenasContainer.getArenaByPlayer(var3);
            if (var4 != null) {
               if (var4.getStatus().isLobby()) {
                  if (var4.getStatus() == ArenaStatus.LOBBY || ConfigValue.endlobby_tptolobby) {
                     var1.setCancelled(true);
                  }
               } else if (var4.getStatus() == ArenaStatus.RUNNING) {
                  if (!ConfigValue.hanging_interactable && var2 instanceof Hanging) {
                     var1.setCancelled(true);
                     return;
                  }

                  if (var2.getType() == EntityType.VILLAGER) {
                     var1.setCancelled(true);
                     if (ConfigValue.villager_interact_openshop) {
                        Consumer var5 = (Consumer)Service.weakMetadataStore.get(var2, Key.SPECIALITEM_MINISHOP);
                        if (var5 != null) {
                           var5.accept(var3);
                        } else {
                           Shop.open(var3, var4, ShopOpenCause.VILLAGER);
                        }
                     }

                     if (!ConfigValue.villager_interact_runcommand.isEmpty()) {
                        String var10 = PlaceholderReplacer.of(ConfigValue.villager_interact_runcommand)
                           .set("player", var3.getName())
                           .set("playeruuid", () -> var3.getUniqueId().toString())
                           .set("entityid", () -> "" + var2.getEntityId())
                           .done();
                        if (ConfigValue.villager_interact_runcommand_asop) {
                           Bukkit.dispatchCommand(Bukkit.getConsoleSender(), var10);
                        } else {
                           Bukkit.dispatchCommand(var3, var10);
                        }
                     }
                  }

                  if (var1.isCancelled()) {
                     return;
                  }

                  ItemStack var11 = var3.getItemInHand();
                  ItemMeta var6 = var11.getItemMeta();
                  CustomItemStack var7 = CustomItemStack.fromItemMeta(var6);
                  if (var7 == CustomItemStack.SPECIAL_ITEM && !MaterialTag.arg.contains(var11.getType())) {
                     boolean var8 = !Version.getHandler().isMainHandInteractEntity(var1);
                     boolean var9 = SpecialItemUse.tryUse(var3, var4, null, null, var6, var11, var8, var1.isCancelled());
                     var1.setCancelled(var9);
                  }
               }
            }
         }
      }
   }
}
