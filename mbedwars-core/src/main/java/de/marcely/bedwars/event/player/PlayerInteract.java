package de.marcely.bedwars.event.player;

import de.marcely.bedwars.util.collection.WeakMetadataStore.Key;
import de.marcely.bedwars.api.GameAPI;
import de.marcely.bedwars.api.arena.ArenaStatus;
import de.marcely.bedwars.api.arena.Team;
import de.marcely.bedwars.api.event.player.PlayerInteractSpecialBlockEvent;
import de.marcely.bedwars.api.event.player.PlayerOpenArenaChestEvent;
import de.marcely.bedwars.api.event.player.PlayerUseLobbyItemEvent;
import de.marcely.bedwars.api.event.player.SpectatorItemUseEvent;
import de.marcely.bedwars.api.event.player.PlayerOpenArenaChestEvent.ChestType;
import de.marcely.bedwars.api.event.player.PlayerOpenArenaChestEvent.OpenPurpose;
import de.marcely.bedwars.api.game.lobby.LobbyItem;
import de.marcely.bedwars.api.player.DefaultPlayerAchievement;
import de.marcely.bedwars.api.world.block.SpecialBlock;
import de.marcely.bedwars.libraries.com.cryptomorin.xseries.XMaterial;
import java.time.Duration;
import java.time.Instant;
import java.util.Optional;
import java.util.function.Supplier;
import java.util.logging.Level;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import de.marcely.bedwars.MBedwars;
import de.marcely.bedwars.api.impl.world.ImplWorldStorage;
import de.marcely.bedwars.arena.Arena;
import de.marcely.bedwars.arena.spectator.Spectator;
import de.marcely.bedwars.arena.regen.region.RegionEdit;
import de.marcely.bedwars.compat.material.CustomItemStack;
import de.marcely.bedwars.compat.material.ItemStackUtil;
import de.marcely.bedwars.compat.material.MaterialTag;
import de.marcely.bedwars.compat.Version;
import de.marcely.bedwars.config.ConfigValue;
import de.marcely.bedwars.core.Registry;
import de.marcely.bedwars.core.Service;
import de.marcely.bedwars.event.SpecialItemUse;
import de.marcely.bedwars.gui.item.SpectatorItem;
import de.marcely.bedwars.hook.placeholder.PlaceholderReplacer;
import de.marcely.bedwars.message.Message;
import de.marcely.bedwars.message.Messages;
import de.marcely.bedwars.util.Util;

public final class PlayerInteract implements Listener {
   @EventHandler
   public void onPlayerInteract(PlayerInteractEvent var1) {
      ((RegionEdit)Service.hookManager.getHook(RegionEdit.class)).onPlayerInteract(var1);
      Player var2 = var1.getPlayer();
      Action var3 = var1.getAction();
      Block var4 = var1.getClickedBlock();
      Material var5 = var4 != null ? var4.getType() : null;
      ItemStack var6 = var1.getItem();
      Material var7 = var6 != null ? var6.getType() : null;
      if (var2 != null && var3 != null) {
         if (var4 != null && var3 != Action.LEFT_CLICK_BLOCK) {
            ImplWorldStorage var8 = ImplWorldStorage.getOrLoad(var2.getWorld());
            SpecialBlock var9 = var8.getBlock(var4);
            if (var9 != null) {
               var1.setCancelled(true);
               if (ConfigValue.sign_antispam_enabled) {
                  Instant var29 = Instant.now();
                  Instant var34 = (Instant)Service.weakMetadataStore.get(var2, Key.SHORT_ANTI_SPAM_TIME);
                  if (var34 != null && Duration.between(var34, var29).getSeconds() < Math.max(ConfigValue.sign_antispam_delay, 1.0)) {
                     return;
                  }

                  Service.weakMetadataStore.set(var2, Key.SHORT_ANTI_SPAM_TIME, var29);
               }

               PlayerInteractSpecialBlockEvent var30 = new PlayerInteractSpecialBlockEvent(var2, var9);
               Bukkit.getPluginManager().callEvent(var30);
               if (var30.isCancelled()) {
                  return;
               }

               try {
                  var9.onInteract(var2, var1);
               } catch (Throwable var15) {
                  var15.printStackTrace();
               }

               return;
            }
         }

         if (var3 == Action.RIGHT_CLICK_AIR || var3 == Action.RIGHT_CLICK_BLOCK) {
            Spectator var18 = Service.spectatorsContainer.getSpectator(var2);
            Arena var20 = var18 != null ? (Arena)var18.getArena().getNative() : null;
            if (var20 != null) {
               var1.setCancelled(true);
               if (!var18.isProcessingKick() && var6 != null && var7 != Material.AIR) {
                  Optional var28 = Registry.SPECTATOR_ITEM.get(var2.getInventory().getHeldItemSlot());
                  if (var28.isPresent()) {
                     SpectatorItem var33 = (SpectatorItem)var28.get();
                     SpectatorItemUseEvent var37 = new SpectatorItemUseEvent(var18, var33);
                     Bukkit.getPluginManager().callEvent(var37);
                     if (var37.isCancelled()) {
                        return;
                     }

                     if (var33.getHandler() == null && var33.getCommands().isEmpty()) {
                        Message.of(Messages.Item_Error_MissingHandlerOrCommand).withPlaceholder("item", ChatColor.stripColor(var33.getConfigName())).send(var2);
                        return;
                     }

                     for (String var14 : var33.getCommands()) {
                        var14 = PlaceholderReplacer.of(var14).set("player", var2.getName()).done();
                        if (var33.isCommandsAsConsole()) {
                           Bukkit.dispatchCommand(Bukkit.getConsoleSender(), var14);
                        } else {
                           Bukkit.dispatchCommand(var2, var14);
                        }
                     }

                     if (var33.getHandler() != null) {
                        try {
                           var33.getHandler().handleUse(var18, var33);
                        } catch (Throwable var16) {
                           MBedwars.instance
                              .getLogger()
                              .log(
                                 Level.SEVERE,
                                 "Could not pass spectator item handler "
                                    + var33.getHandlerId()
                                    + " to "
                                    + var33.getHandler().getPlugin().getDescription().getFullName(),
                                 var16
                              );
                        }
                     }
                  }

                  return;
               }

               return;
            }
         }

         Arena var19 = Service.arenasContainer.getArenaByPlayer(var2);
         if (var19 == null) {
            ItemStack var21 = var1.getItem();
            if (var21 != null) {
               String var10 = ItemStackUtil.getDisplayName(var21);
               if (var10 != null && var21.getType() == Material.CHEST && var10.equals(Util.SETUP_TOOL_TITLE)) {
                  var1.setCancelled(true);
                  Service.setupToolManager.activate(var2);
                  return;
               }
            }
         }

         if (var19 != null) {
            if (!ConfigValue.destroyable_farmland && var1.getAction() == Action.PHYSICAL && var4 != null && var5 == XMaterial.FARMLAND.get()) {
               var1.setCancelled(true);
            } else {
               if (var19.getStatus() == ArenaStatus.RUNNING) {
                  ChestType var23 = var4 != null ? var19.getChestType(var4) : null;
                  if (var3 == Action.RIGHT_CLICK_BLOCK && var23 != null) {
                     Supplier var27 = var19.resolveChestInventory(var4, var23, var2);
                     PlayerOpenArenaChestEvent var32 = new PlayerOpenArenaChestEvent(
                        var2, var19.getApiArena(), var19.getPlayersHandler().getRecord(var2).getTeam(), var27, var4, var23, OpenPurpose.REGULAR
                     );
                     Bukkit.getPluginManager().callEvent(var32);
                     if (var32.isCancelled()) {
                        var1.setCancelled(true);
                        return;
                     }

                     if (var23 == ChestType.VANILLA) {
                        var1.setCancelled(false);
                     } else {
                        var1.setCancelled(true);
                        var2.openInventory((Inventory)var27.get());
                        Version.getHandler().simulateChestOpening(var4.getWorld(), var4.getX(), var4.getY(), var4.getZ());
                        Service.weakMetadataStore.set(var2, Key.OPEN_CUSTOM_CHEST, var4.getLocation());
                     }

                     return;
                  }

                  if (!ConfigValue.logs_strippable
                     && var3 == Action.RIGHT_CLICK_BLOCK
                     && var7 != null
                     && Version.getInfo().isAtLeast(Version.R1_13)
                     && MaterialTag.AXES.contains(var7)
                     && MaterialTag.LOGS.contains(var5)) {
                     var1.setCancelled(true);
                  }

                  if ((!ConfigValue.interacting_gui || !ConfigValue.interacting_physical)
                     && var3 == Action.RIGHT_CLICK_BLOCK
                     && var5 != null
                     && (!var2.isSneaking() || var6 == null || var7 == Material.AIR)
                     && (!ConfigValue.interacting_gui && MaterialTag.INTERACTABLE_BLOCKS.contains(var5) || !ConfigValue.interacting_physical && MaterialTag.REDSTONE_INTERACTABLES.contains(var5))) {
                     var1.setCancelled(true);
                     return;
                  }

                  if (!ConfigValue.bed_interactable && var3 == Action.RIGHT_CLICK_BLOCK && (!var2.isSneaking() || var6 == null || var7 == Material.AIR)) {
                     Team var25 = var19.getTeamsHandler().getTeamByBedBlock(var4);
                     if (var25 != null && !var19.getTeamsHandler().isBedDestroyed(var25)) {
                        var1.setCancelled(true);
                        return;
                     }
                  }

                  if (var3 == Action.RIGHT_CLICK_AIR || var3 == Action.RIGHT_CLICK_BLOCK) {
                     if (var6 == null || var7 == null) {
                        return;
                     }

                     if (var7 == Material.ENDER_PEARL) {
                        Service.playerAchievementsStorage.getOrLoadSync(var2, var0 -> var0.earn(DefaultPlayerAchievement.USE_ENDERPEARL));
                     }

                     ItemMeta var26 = var6.getItemMeta();
                     CustomItemStack var31 = CustomItemStack.fromItemMeta(var26);
                     if (var31 == CustomItemStack.SPECIAL_ITEM && !MaterialTag.arg.contains(var7)) {
                        boolean var36 = !Version.getHandler().isMainHandInteract(var1);
                        boolean var13 = SpecialItemUse.tryUse(var2, var19, var4, var1.getBlockFace(), var26, var6, var36, var1.isCancelled());
                        var1.setCancelled(var13);
                     }
                  }
               } else if (var19.getStatus() == ArenaStatus.LOBBY) {
                  var1.setCancelled(true);
                  if (var3 != Action.RIGHT_CLICK_AIR && var3 != Action.RIGHT_CLICK_BLOCK || var1.getItem() == null || var1.getItem().getType() == null) {
                     return;
                  }

                  var2.updateInventory();
                  LobbyItem var22 = GameAPI.get().getVisibleLobbyItem(var1.getPlayer().getInventory().getHeldItemSlot(), var2, var19.getApiArena());
                  if (var22 == null) {
                     return;
                  }

                  PlayerUseLobbyItemEvent var24 = new PlayerUseLobbyItemEvent(var2, var22, var19.getApiArena(), var6);
                  Bukkit.getPluginManager().callEvent(var24);
                  if (var24.isCancelled()) {
                     return;
                  }

                  if (var22.getHandler() == null && var22.getCommands().isEmpty()) {
                     Message.of(Messages.Item_Error_MissingHandlerOrCommand).withPlaceholder("item", ChatColor.stripColor(var22.getConfigName())).send(var2);
                     return;
                  }

                  for (String var12 : var22.getCommands()) {
                     var12 = PlaceholderReplacer.of(var12).set("player", var2.getName()).done();
                     if (var22.isCommandsAsConsole()) {
                        Bukkit.dispatchCommand(Bukkit.getConsoleSender(), var12);
                     } else {
                        Bukkit.dispatchCommand(var2, var12);
                     }
                  }

                  if (var22.getHandler() != null) {
                     try {
                        var22.getHandler().handleUse(var2, var19.getApiArena(), var22);
                     } catch (Throwable var17) {
                        var17.printStackTrace();
                     }
                  }
               } else if (var19.getStatus() == ArenaStatus.END_LOBBY) {
                  var1.setCancelled(true);
               }
            }
         } else if (Service.teleportationProcessor.isTeleportingToHub(var2)) {
            var1.setCancelled(true);
         } else if (Service.spectatorsContainer.isSpectating(var2)) {
            var1.setCancelled(true);
         }
      }
   }
}
