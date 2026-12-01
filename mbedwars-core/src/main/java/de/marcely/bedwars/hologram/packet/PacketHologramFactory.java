package de.marcely.bedwars.hologram.packet;

import de.marcely.bedwars.api.world.hologram.HologramControllerType;
import de.marcely.bedwars.api.world.hologram.HologramSkinType;
import java.util.Collections;
import java.util.List;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import de.marcely.bedwars.api.impl.world.ImplWorldStorage;
import de.marcely.bedwars.arena.spectator.DeadController;
import de.marcely.bedwars.config.ConfigValue;
import de.marcely.bedwars.core.Service;
import de.marcely.bedwars.gui.arenas.ArenasGUIOpenerController;
import de.marcely.bedwars.gui.item.TeamSelectorController;
import de.marcely.bedwars.shop.DealerController;
import de.marcely.bedwars.shop.upgrade.UpgradeDealerController;
import de.marcely.bedwars.hologram.HologramParameters;
import de.marcely.bedwars.hologram.RankingStatueController;
import de.marcely.bedwars.hologram.StatsHoloController;
import de.marcely.bedwars.hologram.entity.ArmorStandParameters;
import de.marcely.bedwars.hologram.entity.LivingEntityParameters;

public final class PacketHologramFactory {
   public static PacketHologramController createController(HologramControllerType var0) {
      switch (var0) {
         case DEALER:
            return new DealerController();
         case UPGRADE_DEALER:
            return new UpgradeDealerController();
         case TEAM_SELECTOR:
            return new TeamSelectorController();
         case STATS_HOLO:
            return new StatsHoloController();
         case ARENASGUI_OPENER:
            return new ArenasGUIOpenerController();
         case RANKING_STATUE:
            return new RankingStatueController();
         case DEAD:
            return new DeadController();
         default:
            throw new SecurityException("Add support for " + var0);
      }
   }

   public static PacketHologram spawn(PacketHologramType var0, Location var1) {
      return spawn(var0, var0.createDefaultParameters(), var1, HologramControllerType.DEAD);
   }

   public static PacketHologram spawn(PacketHologramType var0, Location var1, HologramControllerType var2) {
      return spawn(var0, var0.createDefaultParameters(), var1, createController(var2));
   }

   public static PacketHologram spawn(PacketHologramType var0, PacketHologramParameters var1, Location var2) {
      return spawn(var0, var1, var2, HologramControllerType.DEAD);
   }

   public static PacketHologram spawn(PacketHologramType var0, PacketHologramParameters var1, Location var2, HologramControllerType var3) {
      return spawn(var0, var1, var2, createController(var3));
   }

   public static PacketHologram spawn(PacketHologramType var0, PacketHologramParameters var1, Location var2, PacketHologramController var3) {
      ImplWorldStorage var4 = ImplWorldStorage.getOrLoad(var2.getWorld());
      if (var4 == null) {
         throw new IllegalStateException("World not loaded");
      } else {
         return spawn(var0, var1, var2, var4, var3, true);
      }
   }

   public static PacketHologram spawn(
      PacketHologramType var0, PacketHologramParameters var1, Location var2, ImplWorldStorage var3, PacketHologramController var4, boolean var5
   ) {
      if (var3.asBukkit() != var2.getWorld()) {
         throw new IllegalStateException("Storage and world from location don't match");
      }

      if (var0.toSkinType() == HologramSkinType.NPC && !Bukkit.isPrimaryThread()) {
         throw new IllegalStateException("NPC holograms must be spawned in the main thread");
      }

      try {
         PacketHologramFactory.HologramListenerAdapter var6 = new PacketHologramFactory.HologramListenerAdapter();
         PacketHologramSkin var7 = var0.createSkin(var6, var2);
         PacketHologram var8 = new PacketHologram(var7, var4, var3);
         var6.hologram = var8;
         var7.setHologram(var8);
         var4.setHologram(var8);
         applyParametersUnchecked(var7, var1);
         Service.packetHologramsContainer.addHologram(var7);
         var3.registerHologram(var8, false, var5);
         return var8;
      } catch (Exception var9) {
         var9.printStackTrace();
         throw new RuntimeException("Failed to spawn a holo");
      }
   }

   public static PacketHologram spawn(PacketHologramController var0, Location var1) {
      ImplWorldStorage var2 = ImplWorldStorage.getOrLoad(var1.getWorld());
      if (var2 == null) {
         throw new IllegalStateException("World not loaded");
      } else {
         return spawn(var0, var1, var2, true);
      }
   }

   public static PacketHologram spawn(PacketHologramController var0, Location var1, ImplWorldStorage var2, boolean var3) {
      Object var4;
      PacketHologramType var5;
      switch (var0.getType()) {
         case DEALER:
            var4 = (PacketHologramParameters)ConfigValue.entitytype_dealer.getValue();
            var5 = (PacketHologramType)ConfigValue.entitytype_dealer.getKey();
            break;
         case UPGRADE_DEALER:
            var4 = (PacketHologramParameters)ConfigValue.entitytype_upgradedealer.getValue();
            var5 = (PacketHologramType)ConfigValue.entitytype_upgradedealer.getKey();
            break;
         case TEAM_SELECTOR:
            var4 = (PacketHologramParameters)ConfigValue.entitytype_teamselect.getValue();
            var5 = (PacketHologramType)ConfigValue.entitytype_teamselect.getKey();
            break;
         case STATS_HOLO:
            var4 = new HologramParameters();
            var5 = PacketHologramType.HOLOGRAM_STATS;
            break;
         case ARENASGUI_OPENER:
            var4 = (PacketHologramParameters)ConfigValue.entitytype_arenasguistatue.getValue();
            var5 = (PacketHologramType)ConfigValue.entitytype_arenasguistatue.getKey();
            break;
         case RANKING_STATUE:
            var4 = new ArmorStandParameters().name(null);
            var5 = PacketHologramType.ARMOR_STAND;
            break;
         case DEAD:
            var4 = LivingEntityParameters.villagerDefault();
            var5 = PacketHologramType.VILLAGER;
            break;
         default:
            throw new SecurityException("Add support for " + var0.getType());
      }

      return spawn(var5, (PacketHologramParameters)var4, var1, var2, var0, var3);
   }

   private static <T extends PacketHologramParameters> void applyParametersUnchecked(Object var0, Object var1) {
      ((PacketHologramSkin)var0).applyParameters((PacketHologramParameters)var1);
   }

   public static final class HologramListenerAdapter implements PacketHologramListener {
      public PacketHologram hologram;

      public HologramListenerAdapter() {
      }

      public List<Player> getSeeingPlayers() {
         return this.hologram.getChunkEntry() != null ? this.hologram.getChunkEntry().seeingPlayers : Collections.emptyList();
      }

      public void runOnThread(Runnable var1) {
         Service.packetHologramsContainer.runOrEnqueue(var1);
      }

      public void onWorldUnload() {
         if (this.hologram.getListener() != null) {
            this.hologram.getListener().onWorldUnload();
         }
      }
   }
}
