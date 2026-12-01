package de.marcely.bedwars.event.block;

import de.marcely.bedwars.config.ConfigTypes.UnusualBlockDropsHandling;
import de.marcely.bedwars.api.Permissions;
import de.marcely.bedwars.api.arena.ArenaStatus;
import de.marcely.bedwars.api.arena.BedDestructionInfo;
import de.marcely.bedwars.api.arena.Team;
import de.marcely.bedwars.api.arena.BedDestructionInfo.Cause;
import de.marcely.bedwars.api.event.arena.ArenaBedBreakEvent;
import de.marcely.bedwars.api.event.arena.ArenaBedBreakEvent.Result;
import de.marcely.bedwars.api.player.DefaultPlayerAchievement;
import de.marcely.bedwars.api.world.block.SpecialBlock;
import de.marcely.bedwars.libraries.com.cryptomorin.xseries.XMaterial;
import de.marcely.bedwars.tools.ItemBuilder;
import de.marcely.bedwars.tools.location.IntXYZ;
import java.lang.reflect.Method;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.IntConsumer;
import java.util.function.Supplier;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.inventory.ItemStack;
import de.marcely.bedwars.MBedwars;
import de.marcely.bedwars.api.impl.world.ImplWorldStorage;
import de.marcely.bedwars.arena.Arena;
import de.marcely.bedwars.arena.handler.ArenaTeamsHandler;
import de.marcely.bedwars.compat.material.MaterialUtil;
import de.marcely.bedwars.compat.Version;
import de.marcely.bedwars.config.ConfigValue;
import de.marcely.bedwars.core.Service;
import de.marcely.bedwars.event.entity.EntitySpawn;
import de.marcely.bedwars.message.Message;
import de.marcely.bedwars.message.Messages;
import de.marcely.bedwars.util.ReflectionUtil;
import de.marcely.bedwars.util.StringUtil;

public final class BlockBreak implements Listener {
   private static final Method SET_DROP_ITEMS_METHOD;
   private static final ItemStack SILK_TOUCH_PICKAXE = ItemBuilder.of(XMaterial.DIAMOND_PICKAXE).addEnchant(Enchantment.SILK_TOUCH, 1, true).build();

   @EventHandler
   public void onBlockBreak(BlockBreakEvent var1) {
      if (!var1.isCancelled() || !ConfigValue.respect_event_cancellations) {
         Player var2 = var1.getPlayer();
         Block var3 = var1.getBlock();
         Location var4 = var3.getLocation();
         ImplWorldStorage var5 = ImplWorldStorage.getOrLoad(var2.getWorld());
         SpecialBlock var6 = var5.getBlock(var3);
         if (var6 != null && Permissions.ADMIN.has(var2) && var6.remove()) {
            Message.of(Messages.SpecialBlock_Removed).withPlaceholder("type", StringUtil.formatEnumName(var6.getType())).send(var2);
         }

         if (Service.spectatorsContainer.isSpectating(var2)) {
            var1.setCancelled(true);
         } else {
            Arena var7 = Service.arenasContainer.getArenaByPlayer(var2);
            if (var7 != null) {
               if (var7.getStatus() != ArenaStatus.RUNNING) {
                  var1.setCancelled(true);
                  return;
               }

               Material var8 = var3.getType();
               IntXYZ var9 = new IntXYZ(var4);
               if (MaterialUtil.isBed(var8, true)) {
                  ArenaTeamsHandler var10 = var7.getTeamsHandler();
                  Team var11 = var10.getTeamByBedBlock(var3);
                  if (var11 != null && !var10.isBedDestroyed(var11)) {
                     var1.setCancelled(true);
                     if (ConfigValue.bed_onlydestroyablewith_tnt) {
                        Message.of(Messages.Bed_OnlyDestroyAbleWith_TNT).send(var2);
                        return;
                     }

                     Team var18 = var7.getPlayersHandler().getRecord(var2).getTeam();
                     if (var11 == var18) {
                        Service.playerAchievementsStorage.getOrLoad(var2, var0 -> var0.earn(DefaultPlayerAchievement.OWN_BED_DESTROYED));
                     }

                     if (!ConfigValue.ownbed_destroyable && var11 == var18) {
                        Message.of(Messages.NotAllowed_BedDestroy).send(var2);
                        return;
                     }

                     BedDestructionInfo var19 = BedDestructionInfo.construct(var11);
                     var19.setDestroyer(var2);
                     var19.setCause(Cause.PUNCH_BLOCK);
                     ArenaBedBreakEvent var20 = var7.breakBed(var19, var4, false);
                     if (var20 != null && var20.getResult() != Result.CANCEL) {
                        var1.setCancelled(false);
                        suppressDrops(var1, () -> var7.getTeamsHandler().getBedBlocks(var11));
                     }

                     return;
                  }
               }

               boolean var16 = ConfigValue.floor_foliage_simplified_destruction && MaterialUtil.isBreakableFoliage(var8);
               boolean var17 = !var16;
               if (!var7.canModifyBlock(var2, var3, var1, var17, var17, var17)) {
                  var1.setCancelled(true);
                  return;
               }

               var1.setCancelled(false);
               var7.unmarkPlayerPlacedBlock(var9);
               var7.getPlacedBeds().remove(var9);
               if (var16) {
                  suppressDrops(var1);
                  return;
               }

               if (ConfigValue.rescueplatform_material.matches(var3)) {
                  suppressDrops(var1);
                  return;
               }

               if (ConfigValue.unusual_blockdrops_handling != UnusualBlockDropsHandling.KEEP) {
                  Material var12 = var3.getType();
                  boolean var13 = false;
                  if (MaterialUtil.toItemMaterial(var12) == var12) {
                     for (ItemStack var15 : var3.getDrops()) {
                        if (var15.getType() != var12) {
                           var13 = true;
                           break;
                        }
                     }
                  }

                  if (var13 || ConfigValue.unusual_blockdrops_handling == UnusualBlockDropsHandling.REMOVE) {
                     suppressDrops(var1, var1x -> {
                        if (var1x != 0) {
                           if (ConfigValue.unusual_blockdrops_handling == UnusualBlockDropsHandling.REPLACE_WITH_BLOCK_MATERIAL) {
                              for (ItemStack var3x : var3.getDrops(SILK_TOUCH_PICKAXE)) {
                                 var3.getWorld().dropItemNaturally(var3.getLocation().add(0.5, 0.0, 0.5), var3x);
                              }
                           }
                        }
                     });
                  }
               }
            } else if (Service.arenasContainer.getArenaAt(var4) != null) {
               var1.setCancelled(!Permissions.BUILD_INSIDE_ARENA.has(var2));
            }
         }
      }
   }

   private static void suppressDrops(BlockBreakEvent var0) {
      suppressDrops(var0, var0x -> {});
   }

   private static void suppressDrops(BlockBreakEvent var0, IntConsumer var1) {
      suppressDrops(var0, () -> new Block[]{var0.getBlock()}, var1);
   }

   private static void suppressDrops(BlockBreakEvent var0, Supplier<Block[]> var1) {
      suppressDrops(var0, var1, var0x -> {});
   }

   private static void suppressDrops(BlockBreakEvent var0, Supplier<Block[]> var1, IntConsumer var2) {
      if (SET_DROP_ITEMS_METHOD != null) {
         try {
            SET_DROP_ITEMS_METHOD.invoke(var0, false);
         } catch (Exception var4) {
            throw new RuntimeException(var4);
         }

         var2.accept(var0.getPlayer().getGameMode() != GameMode.CREATIVE ? 1 : 0);
      } else {
         suppressItemSpawns((Block[])var1.get(), var2);
      }
   }

   public static void suppressItemSpawns(Block[] var0, IntConsumer var1) {
      for (Block var5 : var0) {
         EntitySpawn.SUPPRESSED_ITEM_SPAWNS.put(var5, new AtomicInteger());
      }

      Bukkit.getScheduler().runTaskLater(MBedwars.instance, () -> {
         int var2 = 0;

         for (Block var6 : var0) {
            AtomicInteger var7 = (AtomicInteger)EntitySpawn.SUPPRESSED_ITEM_SPAWNS.remove(var6);
            if (var7 != null) {
               var2 += var7.get();
            }
         }

         var1.accept(var2);
      }, 1L);
   }

   static {
      if (Version.getInfo().getMajorVersion() >= 12) {
         SET_DROP_ITEMS_METHOD = ReflectionUtil.getDeclaredMethodOrNull(BlockBreakEvent.class, "setDropItems", new Class[]{boolean.class});
      } else {
         SET_DROP_ITEMS_METHOD = null;
      }
   }
}
