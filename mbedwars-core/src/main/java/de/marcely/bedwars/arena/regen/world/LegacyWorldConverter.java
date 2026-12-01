package de.marcely.bedwars.arena.regen.world;

import de.marcely.bedwars.api.world.block.BlockType;
import de.marcely.bedwars.api.world.block.JoinArenaSignBlock;
import de.marcely.bedwars.api.world.block.RankingSignBlock;
import de.marcely.bedwars.api.world.hologram.HologramControllerType;
import de.marcely.bedwars.game.IEntity;
import de.marcely.bedwars.game.Team;
import de.marcely.bedwars.game.IEntity.IEntityType;
import de.marcely.bedwars.game.location.XYZW;
import de.marcely.bedwars.tools.location.XYZYP;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.block.Block;
import de.marcely.bedwars.api.impl.world.ImplWorldStorage;
import de.marcely.bedwars.config.ConfigValue;
import de.marcely.bedwars.core.Console;
import de.marcely.bedwars.core.Registry;
import de.marcely.bedwars.gui.arenas.ArenasGUIOpenerController;
import de.marcely.bedwars.gui.item.TeamSelectorController;
import de.marcely.bedwars.hologram.LegacyHologramsLoader;
import de.marcely.bedwars.storage.LegacySignsLoader;
import de.marcely.bedwars.util.BlockUtil;

public final class LegacyWorldConverter {
   public static void run() {
      List<IEntity> var0 = LegacyHologramsLoader.loadLegacyHolographics();
      List<XYZW> var1 = LegacyHologramsLoader.loadLegacyHolograms();
      Map<XYZW, String> var2 = LegacySignsLoader.loadLegacySigns();
      Map<XYZW, Integer> var3 = LegacySignsLoader.loadLegacyStatsSigns();
      int var4 = 0;
      if (var0 != null) {
         Console.warn("Converting legacy holograms...");
         int var5 = 0;

         for (IEntity var7 : var0) {
            World var8 = Bukkit.getWorld(var7.loc.world);
            XYZYP var9 = new XYZYP(var7.loc.x, var7.loc.y, var7.loc.z, var7.loc.yaw, var7.loc.pitch);
            if (var8 != null) {
               ImplWorldStorage var10 = ImplWorldStorage.getOrLoad(var8);
               if (var7.type == IEntityType.Dealer) {
                  var10.spawnHologram(HologramControllerType.DEALER, var9.toLocation(var8));
               } else if (var7.type == IEntityType.UpgradeDealer) {
                  var10.spawnHologram(HologramControllerType.UPGRADE_DEALER, var9.toLocation(var8));
               } else if (var7.type == IEntityType.TeamSelect) {
                  TeamSelectorController var11 = (TeamSelectorController)var10.spawnHologram(HologramControllerType.TEAM_SELECTOR, var9.toLocation(var8))
                     .getController();
                  var11.setTeam(((Team)var7.param[0]).convert());
                  var11.applyProperties();
               } else if (var7.type == IEntityType.Hub) {
                  ArenasGUIOpenerController var30 = (ArenasGUIOpenerController)var10.spawnHologram(
                        HologramControllerType.ARENASGUI_OPENER, var9.toLocation(var8)
                     )
                     .getController();
                  int var12 = (Integer)var7.param[0];
                  var30.setLayoutId("default_basic");
                  var30.setName(ConfigValue.lobbyvillager_prefix);
                  if (var12 == 0) {
                     var30.setName(var30.getName() + var7.param[1] + "x" + var7.param[2]);
                     var30.setArenasConditionRaw("[teams=" + var7.param[1] + "&players_per_team=" + var7.param[2] + "]");
                  } else if (var12 == 1) {
                     var30.setName(var30.getName() + var7.param[1]);
                     var30.setArenasConditionRaw("[name=" + ((String)var7.param[1]).replace("\"", "\\\"") + "]");
                  }

                  var30.applyProperties();
               } else {
                  var5--;
               }

               var5++;
            }
         }

         var4 += var5;
         Console.info("Converted " + var5 + " legacy holograms, skipped " + (var0.size() - var5));
      }

      if (var1 != null) {
         Console.warn("Converting legacy stats holograms...");
         int var13 = 0;

         for (XYZW var19 : var1) {
            World var22 = Bukkit.getWorld(var19.world);
            XYZYP var25 = new XYZYP(var19.x, var19.y, var19.z);
            if (var22 != null) {
               ((ImplWorldStorage)Registry.WORLD_STORAGE.get(var22.getName()).get()).spawnHologram(HologramControllerType.STATS_HOLO, var25.toLocation(var22));
               var13++;
            }
         }

         var4 += var13;
         Console.info("Converted " + var13 + " legacy stats holograms, skipped " + (var1.size() - var13));
      }

      if (var2 != null) {
         Console.warn("Converting legacy join arena signs...");
         int var14 = 0;

         for (Entry<XYZW, String> var20 : var2.entrySet()) {
            World var23 = Bukkit.getWorld(((XYZW)var20.getKey()).world);
            if (var23 != null) {
               Block var26 = var23.getBlockAt((int)((XYZW)var20.getKey()).x, (int)((XYZW)var20.getKey()).y, (int)((XYZW)var20.getKey()).z);
               if (BlockUtil.isSign(var26)) {
                  JoinArenaSignBlock var28 = (JoinArenaSignBlock)ImplWorldStorage.getOrLoad(var23).addBlock(BlockType.JOIN_ARENA_SIGN, var26);
                  if (var28 != null) {
                     var28.setArenaName((String)var20.getValue());
                     var28.update();
                     var14++;
                  }
               }
            }
         }

         var4 += var14;
         Console.info("Converted " + var14 + " legacy join arena signs, skipped " + (var2.size() - var14));
      }

      if (var3 != null) {
         Console.warn("Converting legacy ranking signs...");
         int var15 = 0;

         for (Entry<XYZW, Integer> var21 : var3.entrySet()) {
            World var24 = Bukkit.getWorld(((XYZW)var21.getKey()).world);
            if (var24 != null) {
               Block var27 = var24.getBlockAt((int)((XYZW)var21.getKey()).x, (int)((XYZW)var21.getKey()).y, (int)((XYZW)var21.getKey()).z);
               if (BlockUtil.isSign(var27)) {
                  RankingSignBlock var29 = (RankingSignBlock)ImplWorldStorage.getOrLoad(var24).addBlock(BlockType.RANKING_SIGN, var27);
                  if (var29 != null) {
                     var29.setPlace((Integer)var21.getValue());
                     var29.update();
                     var15++;
                  }
               }
            }
         }

         var4 += var15;
         Console.info("Converted " + var15 + " legacy ranking signs, skipped " + (var3.size() - var15));
      }

      if (var4 >= 1) {
         Registry.WORLD_STORAGE.getValues().forEach(var0x -> var0x.getPersistenceHandler().saveAsync());
      }
   }
}
