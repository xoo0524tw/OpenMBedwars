package de.marcely.bedwars.gui.setup;

import de.marcely.bedwars.api.arena.Team;
import de.marcely.bedwars.api.event.arena.ArenaUnloadEvent;
import de.marcely.bedwars.api.event.player.PlayerInteractHologramEntityEvent;
import de.marcely.bedwars.api.event.player.PlayerJoinArenaEvent;
import de.marcely.bedwars.api.event.player.SpectatorJoinArenaEvent;
import de.marcely.bedwars.api.world.hologram.HologramControllerType;
import de.marcely.bedwars.api.world.hologram.HologramEntity;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.location.XYZ;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;
import net.md_5.bungee.api.chat.BaseComponent;
import net.md_5.bungee.api.chat.ClickEvent;
import net.md_5.bungee.api.chat.HoverEvent;
import net.md_5.bungee.api.chat.TextComponent;
import net.md_5.bungee.api.chat.ClickEvent.Action;
import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.FoodLevelChangeEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerPickupItemEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerTeleportEvent;
import org.bukkit.scheduler.BukkitTask;
import de.marcely.bedwars.MBedwars;
import de.marcely.bedwars.api.impl.world.ImplWorldStorage;
import de.marcely.bedwars.arena.Arena;
import de.marcely.bedwars.arena.spawner.Spawner;
import de.marcely.bedwars.config.Sounds;
import de.marcely.bedwars.core.Service;
import de.marcely.bedwars.message.Message;
import de.marcely.bedwars.message.Messages;

public final class SetupToolManager {
   private final MBedwars Yp;
   private final SetupToolManager.EventListener Yq = new SetupToolManager.EventListener();
   private final SetupToolManager.BoundsCheckTask Yr = new SetupToolManager.BoundsCheckTask();

   public SetupToolManager() {
      this.Yp = MBedwars.instance;
   }

   @Nullable
   private SetupToolSession getSession(Player var1) {
      return (SetupToolSession)Service.weakMetadataStore.get(var1, de.marcely.bedwars.util.collection.WeakMetadataStore.Key.SETUP_TOOL_SESSION);
   }

   private Collection<SetupToolSession> getActiveSessions() {
      return Service.weakMetadataStore.getValuesWithEntry(de.marcely.bedwars.util.collection.WeakMetadataStore.Key.SETUP_TOOL_SESSION);
   }

   private boolean isActive(Player var1) {
      return Service.weakMetadataStore.contains(var1, de.marcely.bedwars.util.collection.WeakMetadataStore.Key.SETUP_TOOL_SESSION);
   }

   public void activate(Player var1) {
      Arena var2 = Service.arenasContainer.getArenaAt(var1.getLocation());
      if (var2 == null) {
         var1.spigot().sendMessage(this.formatClickableMessage(Messages.SetupTool_NotInsideArena, var1, "/bw arena setupgui"));
         Sounds.SETUPGUI_FAILURE.play(var1);
      } else {
         SetupToolSession var3 = this.getSession(var1);
         if (var3 != null) {
            if (var3.getArena() == var2) {
               return;
            }

            this.deactivate(var1);
         }

         var3 = new SetupToolSession(this, var1, var2);
         boolean var4 = this.getActiveSessions().isEmpty();
         var3.start();
         Service.weakMetadataStore.set(var1, de.marcely.bedwars.util.collection.WeakMetadataStore.Key.SETUP_TOOL_SESSION, var3);
         if (var4) {
            this.Yr.start();
            this.Yq.register();
         }

         Message.of(Messages.SetupTool_Activated).withPlaceholder("arena", var2.getName()).send(var1);
         Sounds.SETUPTOOL_ACTIVATE.play(var1);
      }
   }

   public void deactivate(Player var1) {
      this.deactivate(var1, Messages.SetupTool_Deactivated);
   }

   private void deactivate(Player var1, Messages var2) {
      SetupToolSession var3 = (SetupToolSession)Service.weakMetadataStore.remove(var1, de.marcely.bedwars.util.collection.WeakMetadataStore.Key.SETUP_TOOL_SESSION);
      if (var3 != null) {
         var3.stop();
         if (this.getActiveSessions().isEmpty()) {
            this.Yr.stop();
            this.Yq.unregister();
         }

         var1.spigot().sendMessage(this.formatClickableMessage(var2, var1, "/bw arena setupgui " + var3.getArena().getName()));
         Sounds.SETUPTOOL_DEACTIVATE.play(var1);
      }
   }

   private boolean isInsideArena(Player var1, Arena var2) {
      return var2.isInside(var1.getLocation());
   }

   public Map<Messages, Boolean> getTeamSetupStatus(final Arena var1, final Team var2) {
      return new LinkedHashMap<Messages, Boolean>() {
         {
            World var4 = var1.getGameWorld();
            this.put(Messages.SetupTool_TeamComponent_Bed, var1.getTeamsHandler().getBedLocation(var2) != null);
            this.put(Messages.SetupTool_TeamComponent_SpawnPoint, var1.getTeamsHandler().getSpawnLocation(var2) != null);
            boolean var5 = false;

            for (Spawner var7 : var1.getSpawners()) {
               if (var1.isInsideTeamBase(var7.getLocation(), var2)) {
                  var5 = true;
                  break;
               }
            }

            this.put(Messages.SetupGUI_Category_Spawners, var5);
            var5 = false;
            if (var4 != null) {
               for (HologramEntity var11 : ImplWorldStorage.getOrLoad(var4).getHolograms()) {
                  HologramControllerType var8 = var11.getControllerType();
                  if ((var8 == HologramControllerType.DEALER || var8 == HologramControllerType.UPGRADE_DEALER) && var1.isInsideTeamBase(new XYZ(var11.getLocation()), var2)) {
                     var5 = true;
                     break;
                  }
               }
            }

            this.put(Messages.SetupTool_Type_Dealer, var5);
         }
      };
   }

   public BaseComponent[] formatClickableMessage(Messages var1, Player var2, String var3) {
      String var4 = Message.of(var1).done(var2);
      int var5 = var4.indexOf("§6§l");
      if (var5 == -1) {
         return TextComponent.fromLegacyText(var4);
      }

      int var6 = var4.indexOf(167, var5 + 4);
      if (var6 == -1) {
         return TextComponent.fromLegacyText(var4);
      }

      ArrayList<BaseComponent> var7 = new ArrayList<>();
      String var8 = Message.of(Messages.Click).done(var2);
      TextComponent var9 = new TextComponent(TextComponent.fromLegacyText(var4.substring(var5, var6)));
      var9.setClickEvent(new ClickEvent(Action.SUGGEST_COMMAND, var3));
      var9.setHoverEvent(new HoverEvent(net.md_5.bungee.api.chat.HoverEvent.Action.SHOW_TEXT, TextComponent.fromLegacyText(var8)));
      var7.addAll(Arrays.asList(TextComponent.fromLegacyText(var4.substring(0, var5))));
      var7.add(var9);
      var7.addAll(Arrays.asList(TextComponent.fromLegacyText(var4.substring(var6))));
      return var7.toArray(new BaseComponent[0]);
   }

   public final class EventListener implements Listener {
      private EventListener() {
      }

      public void register() {
         Bukkit.getPluginManager().registerEvents(this, SetupToolManager.this.Yp);
      }

      public void unregister() {
         HandlerList.unregisterAll(this);
      }

      @EventHandler(priority = EventPriority.LOWEST)
      public void onPlayerQuit(PlayerQuitEvent var1) {
         SetupToolManager.this.deactivate(var1.getPlayer());
      }

      @EventHandler
      public void onArenaUnload(ArenaUnloadEvent var1) {
         for (SetupToolSession var3 : new ArrayList<>(SetupToolManager.this.getActiveSessions())) {
            if (var3.getArena() == var1.getArena().getNative()) {
               SetupToolManager.this.deactivate(var3.getPlayer());
            }
         }
      }

      @EventHandler
      public void onPlayerTeleport(PlayerTeleportEvent var1) {
         Player var2 = var1.getPlayer();
         SetupToolSession var3 = SetupToolManager.this.getSession(var2);
         if (var3 != null) {
            if (!SetupToolManager.this.isInsideArena(var2, var3.getArena())) {
               SetupToolManager.this.deactivate(var2);
            }
         }
      }

      @EventHandler
      public void onPlayerJoinArena(PlayerJoinArenaEvent var1) {
         Player var2 = var1.getPlayer();
         SetupToolSession var3 = SetupToolManager.this.getSession(var2);
         if (var3 != null) {
            SetupToolManager.this.deactivate(var2);
         }
      }

      @EventHandler
      public void onSpectatorJoinArena(SpectatorJoinArenaEvent var1) {
         Player var2 = var1.getPlayer();
         SetupToolSession var3 = SetupToolManager.this.getSession(var2);
         if (var3 != null) {
            SetupToolManager.this.deactivate(var2);
         }
      }

      @EventHandler
      public void onPlayerInteract(PlayerInteractEvent var1) {
         SetupToolSession var2 = SetupToolManager.this.getSession(var1.getPlayer());
         if (var2 != null) {
            var1.setCancelled(true);
            var2.onPlayerInteract(var1);
         }
      }

      @EventHandler
      public void onInventoryClick(InventoryClickEvent var1) {
         SetupToolSession var2 = SetupToolManager.this.getSession((Player)var1.getWhoClicked());
         if (var2 != null) {
            var1.setCancelled(true);
            var2.onInventoryClick(var1);
         }
      }

      @EventHandler
      public void onPlayerDropItem(PlayerDropItemEvent var1) {
         if (SetupToolManager.this.isActive(var1.getPlayer())) {
            var1.setCancelled(true);
         }
      }

      @EventHandler
      public void onPlayerPickupItem(PlayerPickupItemEvent var1) {
         if (SetupToolManager.this.isActive(var1.getPlayer())) {
            var1.setCancelled(true);
         }
      }

      @EventHandler
      public void onEntityDamage(EntityDamageEvent var1) {
         if (var1.getEntityType() == EntityType.PLAYER && SetupToolManager.this.isActive((Player)var1.getEntity())) {
            var1.setCancelled(true);
         }
      }

      @EventHandler
      public void onFoodLevelChange(FoodLevelChangeEvent var1) {
         Player var2 = (Player)var1.getEntity();
         if (var1.getFoodLevel() <= var2.getFoodLevel() && SetupToolManager.this.isActive(var2)) {
            var1.setCancelled(true);
         }
      }

      @EventHandler
      public void onInteractHologram(PlayerInteractHologramEntityEvent var1) {
         SetupToolSession var2 = SetupToolManager.this.getSession(var1.getPlayer());
         if (var2 != null) {
            var2.onInteractHologram(var1);
         }
      }
   }

   public final class BoundsCheckTask implements Runnable {
      private BukkitTask Yw;

      private BoundsCheckTask() {
      }

      @Override
      public void run() {
         for (SetupToolSession var2 : SetupToolManager.this.getActiveSessions()) {
            if (!SetupToolManager.this.isInsideArena(var2.getPlayer(), var2.getArena())) {
               SetupToolManager.this.deactivate(var2.getPlayer());
               return;
            }
         }
      }

      public void start() {
         this.Yw = Bukkit.getScheduler().runTaskTimer(MBedwars.instance, this, 10L, 10L);
      }

      public void stop() {
         this.Yw.cancel();
         this.Yw = null;
      }
   }
}
