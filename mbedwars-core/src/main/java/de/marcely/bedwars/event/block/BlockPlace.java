package de.marcely.bedwars.event.block;

import de.marcely.bedwars.api.Permissions;
import de.marcely.bedwars.api.arena.ArenaStatus;
import de.marcely.bedwars.api.arena.Team;
import de.marcely.bedwars.api.event.player.PlayerAddBedEvent;
import de.marcely.bedwars.api.game.specialitem.SpecialItemType;
import de.marcely.bedwars.api.player.DefaultPlayerAchievement;
import de.marcely.bedwars.tools.location.IntXYZ;
import java.util.List;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.entity.TNTPrimed;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.inventory.ItemStack;
import de.marcely.bedwars.MBedwars;
import de.marcely.bedwars.arena.Arena;
import de.marcely.bedwars.compat.BukkitUtil;
import de.marcely.bedwars.compat.material.CustomItemStack;
import de.marcely.bedwars.compat.material.MaterialUtil;
import de.marcely.bedwars.compat.Version;
import de.marcely.bedwars.config.ConfigValue;
import de.marcely.bedwars.core.Service;
import de.marcely.bedwars.message.Message;
import de.marcely.bedwars.message.Messages;
import de.marcely.bedwars.util.Util;

public final class BlockPlace implements Listener {
   @EventHandler(priority = EventPriority.HIGH)
   public void onBlockPlace(BlockPlaceEvent var1) {
      if (!var1.isCancelled() || !ConfigValue.respect_event_cancellations) {
         Player var2 = var1.getPlayer();
         Block var3 = var1.getBlock();
         Arena var4 = Service.arenasContainer.getArenaByPlayer(var2);
         ItemStack var5 = var1.getItemInHand();
         Location var6 = var3.getLocation();
         if (var4 != null) {
            if (var4.getStatus() != ArenaStatus.RUNNING) {
               var1.setCancelled(true);
               return;
            }

            Material var7 = var3.getType();
            if (!var4.canModifyBlock(var2, var3, var1, false, true, true)) {
               var1.setCancelled(true);
               return;
            }

            var1.setCancelled(false);
            if (var7 == MaterialUtil.toBlockMaterial(SpecialItemType.TRAP.getItem().getItemStack().getType())) {
               var4.getPlacedBeds().put(new IntXYZ(var6), var2.getUniqueId());
               Service.playerAchievementsStorage.getOrLoadSync(var2, var0 -> var0.earn(DefaultPlayerAchievement.PLACE_TRAP));
            }

            if (var3.getType() == Material.TNT && ConfigValue.tnt_autoignite) {
               Bukkit.getScheduler().runTaskLater(MBedwars.instance, () -> {
                  if (var3.getType() == Material.TNT) {
                     var3.setType(Material.AIR);
                     TNTPrimed var2x = (TNTPrimed)var3.getWorld().spawnEntity(var3.getLocation().add(0.5, 0.0, 0.5), BukkitUtil.TNT_ENTITY_TYPE);
                     var2x.setYield(ConfigValue.tnt_yield);
                     Util.setCompanionOwner(var2x, var2);
                     var2x.setFuseTicks((int)(ConfigValue.tnt_fuse_time * 20.0F));
                  }
               }, 1L);
            }

            var4.markPlayerPlacedBlock(new IntXYZ(var6));
         } else {
            Arena var12 = Service.arenasContainer.getArenaAt(var6);
            if (var12 != null) {
               boolean var8 = Permissions.BUILD_INSIDE_ARENA.has(var2);
               var1.setCancelled(!var8);
               if (var8) {
                  CustomItemStack var14 = CustomItemStack.fromItemStack(var5);
                  if (var14 != CustomItemStack.TEAM_BED) {
                     return;
                  }

                  Team var15 = Team.getByName(Version.getHandler().getCustomTag(var5.getItemMeta(), "team").asString());
                  if (var15 != null) {
                     if (var12.getTeamsHandler().getEnabledTeams().contains(var15)) {
                        if (!var12.getRegenerationType().isNormal()) {
                           return;
                        }

                        PlayerAddBedEvent var16 = new PlayerAddBedEvent(var2, var12.getApiArena(), var15, var6);
                        Bukkit.getPluginManager().callEvent(var16);
                        if (!var16.isCancelled()) {
                           var12.setBedBlock(var3, var15);
                           var12.save();
                           Message.of(Messages.Saved_Bed)
                              .withPlaceholder("arena", var12.getName())
                              .withPlaceholder("color", var15.getDisplayName(var2))
                              .withPlaceholder("colorcode", "" + var15.getBungeeChatColor())
                              .send(var2);
                        }
                     } else {
                        Message.of(Messages.Team_NotAddedYet)
                           .withPlaceholder("team", var15.getDisplayName(var2))
                           .withPlaceholder("teamcolor", "" + var15.getBungeeChatColor())
                           .withPlaceholder("arena", var12.getName())
                           .send(var2);
                     }
                  }

                  return;
               }

               if (var3.getType() == Material.SOUL_SAND && Permissions.ADMIN.has(var2)) {
                  List<Arena> var9 = Service.arenasContainer.getArenasAt(var6);
                  var2.sendMessage("");
                  var2.sendMessage(ChatColor.GOLD + "Arenas:");

                  for (Arena var11 : var9) {
                     var2.sendMessage(ChatColor.YELLOW + var11.getName());
                  }

                  var2.sendMessage("");
               }
            } else {
               CustomItemStack var13 = CustomItemStack.fromItemStack(var5);
               if (var13 != CustomItemStack.TEAM_BED) {
                  return;
               }

               var1.setCancelled(true);
               Message.of(Messages.Bed_NotInside_Arena).send(var2);
            }
         }
      }
   }
}
