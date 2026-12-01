package de.marcely.bedwars.event.inventory;

import de.marcely.bedwars.util.collection.WeakMetadataStore.Key;
import de.marcely.bedwars.api.arena.ArenaStatus;
import de.marcely.bedwars.api.event.player.PlayerTradeVillagerGUIEvent;
import de.marcely.bedwars.tools.gui.ClickableGUI;
import de.marcely.bedwars.tools.gui.GUI;
import de.marcely.bedwars.tools.gui.GUIItem;
import de.marcely.bedwars.tools.gui.VillagerOffer;
import de.marcely.bedwars.tools.gui.WriteListener;
import de.marcely.bedwars.tools.gui.type.AnvilGUI;
import de.marcely.bedwars.tools.gui.type.VillagerGUI;
import java.util.UUID;
import java.util.function.Consumer;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.event.inventory.InventoryType.SlotType;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import de.marcely.bedwars.MBedwars;
import de.marcely.bedwars.arena.Arena;
import de.marcely.bedwars.compat.material.ItemStackUtil;
import de.marcely.bedwars.compat.Version;
import de.marcely.bedwars.config.ConfigValue;
import de.marcely.bedwars.core.Service;
import de.marcely.bedwars.nbt.ValueBase;

public final class InventoryClick implements Listener {
   @EventHandler
   public void onInventoryClick(InventoryClickEvent var1) {
      Player var2 = (Player)var1.getWhoClicked();
      GUI var3 = (GUI)Service.weakMetadataStore.get(var2, Key.OPEN_GUI);
      if (var3 != null) {
         if (var1.getClickedInventory() != null
            && var1.getClickedInventory().getType() == InventoryType.PLAYER
            && var1.isShiftClick()
            && !var3.areItemsMoveable()) {
            var1.setCancelled(true);
            return;
         }

         if (var1.getClickedInventory() != null && var1.getClickedInventory().getType() != InventoryType.PLAYER) {
            if (var3.areItemsMoveable()) {
               if (var3 instanceof VillagerGUI && var1.getSlot() == 2) {
                  Inventory var20 = var1.getClickedInventory();
                  ItemStack var22 = var20.getItem(2);
                  if (var22 == null || var22.getType() == Material.AIR) {
                     return;
                  }

                  ItemStack var24 = var20.getItem(0);
                  ItemStack var7 = var20.getItem(1);
                  if (var24 == null) {
                     ItemStack var8 = var24;
                     var24 = var7;
                     var7 = var8;
                  }

                  ValueBase var25 = Version.getHandler().getCustomTag(var22.getItemMeta(), "offer-id");
                  if (var25 == null) {
                     var1.setCancelled(true);
                     return;
                  }

                  long[] var9 = var25.asLongArray();
                  UUID var10 = new UUID(var9[0], var9[1]);
                  VillagerGUI var11 = (VillagerGUI)var3;
                  VillagerOffer var12 = var11.getOffer(var10);
                  if (var12 == null) {
                     var1.setCancelled(true);
                     return;
                  }

                  PlayerTradeVillagerGUIEvent var13 = new PlayerTradeVillagerGUIEvent(
                     var2, var11, var20, var12, var22, var24, var7, var1.isShiftClick(), var1.isLeftClick()
                  );
                  Bukkit.getPluginManager().callEvent(var13);
                  if (var13.isCancelled()) {
                     var1.setCancelled(true);
                     return;
                  }

                  for (Consumer var15 : var11.getTradeListeners()) {
                     try {
                        var15.accept(var13);
                     } catch (Throwable var17) {
                        var17.printStackTrace();
                     }
                  }

                  if (var13.isCancelled()) {
                     var1.setCancelled(true);
                     return;
                  }
               }

               return;
            }

            var1.setCancelled(true);
            if (var3 instanceof ClickableGUI) {
               ClickableGUI var4 = (ClickableGUI)var3;
               int var5 = var1.getSlot();
               if (var5 >= 0 && var5 < var4.getWidth() * var4.getHeight()) {
                  GUIItem var6 = var4.getItem(var1.getSlot());
                  if (var6 != null) {
                     if (var1.getClick() == ClickType.NUMBER_KEY) {
                        var6.getListener().onNumClick(var2, var1.getHotbarButton() + 1);
                     } else {
                        var6.getListener().onClick(var2, var1.isLeftClick(), var1.isShiftClick());
                     }
                  }
               }
            } else if (var3 instanceof AnvilGUI && var1.getSlot() == 2) {
               AnvilGUI var18 = (AnvilGUI)var3;
               if (!var18.getListeners().isEmpty()) {
                  ItemStack var21 = var1.getInventory().getItem(2);
                  if (var21 != null) {
                     String var23 = ItemStackUtil.getDisplayName(var21);
                     if (!var23.isEmpty()) {
                        var1.getClickedInventory().setItem(2, null);
                        Bukkit.getScheduler().runTaskLater(MBedwars.instance, () -> {
                           if (var2.getOpenInventory().getTopInventory().equals(var1.getClickedInventory())) {
                              var2.closeInventory();

                              for (WriteListener var5x : var18.getListeners()) {
                                 try {
                                    var5x.onWrite(var2, var23);
                                 } catch (Throwable var7x) {
                                    var7x.printStackTrace();
                                 }
                              }
                           }
                        }, 1L);
                     }
                  }
               }
            }
         }
      }

      Arena var19 = Service.arenasContainer.getArenaByPlayer(var2);
      if (var19 != null) {
         if (var19.getStatus().isLobby()) {
            var1.setCancelled(true);
            return;
         }

         if (var19.getStatus() == ArenaStatus.RUNNING
            && !ConfigValue.armor_interactable
            && var1.getClickedInventory() != null
            && var1.getClickedInventory().getType() == InventoryType.PLAYER
            && var1.getSlotType() == SlotType.ARMOR) {
            var1.setCancelled(true);
            return;
         }
      }

      if (Service.spectatorsContainer.isSpectating(var2)) {
         var1.setCancelled(true);
      }
   }
}
