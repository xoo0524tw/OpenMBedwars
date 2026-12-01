package de.marcely.bedwars.event.block;

import de.marcely.bedwars.api.arena.Team;
import de.marcely.bedwars.libraries.com.cryptomorin.xseries.XMaterial;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockFromToEvent;
import de.marcely.bedwars.arena.Arena;
import de.marcely.bedwars.config.ConfigValue;
import de.marcely.bedwars.core.Service;

public final class BlockFromTo implements Listener {
   @EventHandler
   public void onBlockFromTo(BlockFromToEvent var1) {
      if (!var1.isCancelled()) {
         Block var2 = var1.getBlock();
         Block var3 = var1.getToBlock();
         if (var2.isLiquid()) {
            Arena var4 = Service.arenasContainer.getArenaAt(var2.getLocation());
            Arena var5 = Service.arenasContainer.getArenaAt(var3.getLocation());
            if (var4 != null && var5 == null) {
               var1.setCancelled(true);
               return;
            }

            if (var5 == null) {
               return;
            }

            if (ConfigValue.notbuildableradius_enabled && ConfigValue.notbuildableradius_permit_block_liquidflow && var5.isInNonBuildableRadius(var3.getLocation(), true)) {
               var1.setCancelled(true);
               return;
            }

            if (var3.getType() != Material.AIR && !var3.getType().isSolid()) {
               BlockBreak.suppressItemSpawns(new Block[]{var3}, var0 -> {});
            }
         } else if (ConfigValue.bed_block.getMaterial() == XMaterial.DRAGON_EGG.get()) {
            Location var7 = var2.getLocation();
            Arena var8 = Service.arenasContainer.getArenaAt(var7);
            if (var8 == null) {
               return;
            }

            Team var6 = var8.getTeamsHandler().getTeamByBedBlock(var2);
            if (var6 == null) {
               return;
            }

            var1.setCancelled(true);
         }
      }
   }
}
