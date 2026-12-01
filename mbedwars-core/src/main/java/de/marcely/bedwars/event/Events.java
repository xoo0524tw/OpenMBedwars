package de.marcely.bedwars.event;

import java.util.Collection;
import java.util.EnumMap;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Supplier;
import org.bukkit.Bukkit;
import org.bukkit.event.Event;
import org.bukkit.event.Listener;
import de.marcely.bedwars.MBedwars;
import de.marcely.bedwars.compat.Version;
import de.marcely.bedwars.compat.wrapper.WAbstractEventListener;
import de.marcely.bedwars.compat.wrapper.Wrappers;
import de.marcely.bedwars.config.ConfigValue;
import de.marcely.bedwars.core.MotdHandler;
import de.marcely.bedwars.event.block.BlockBreak;
import de.marcely.bedwars.event.block.BlockBurn;
import de.marcely.bedwars.event.block.BlockExplode;
import de.marcely.bedwars.event.block.BlockForm;
import de.marcely.bedwars.event.block.BlockFromTo;
import de.marcely.bedwars.event.block.BlockPlace;
import de.marcely.bedwars.event.block.BlockSpread;
import de.marcely.bedwars.event.block.ExplosionPrime;
import de.marcely.bedwars.event.block.HangingBreak;
import de.marcely.bedwars.event.block.LeavesDecay;
import de.marcely.bedwars.event.entity.EntityChangeBlock;
import de.marcely.bedwars.event.entity.EntityDamage;
import de.marcely.bedwars.event.entity.EntityDamageByEntity;
import de.marcely.bedwars.event.entity.EntityDeath;
import de.marcely.bedwars.event.entity.EntityExplode;
import de.marcely.bedwars.event.entity.EntityPotionEffect;
import de.marcely.bedwars.event.entity.EntitySpawn;
import de.marcely.bedwars.event.entity.EntityTeleport;
import de.marcely.bedwars.event.entity.FoodLevelChange;
import de.marcely.bedwars.event.entity.ProjectileHit;
import de.marcely.bedwars.event.inventory.CraftItem;
import de.marcely.bedwars.event.inventory.InventoryClick;
import de.marcely.bedwars.event.inventory.InventoryClose;
import de.marcely.bedwars.event.inventory.InventoryDrag;
import de.marcely.bedwars.event.player.PlayerBedEnter;
import de.marcely.bedwars.event.player.PlayerBucketEmpty;
import de.marcely.bedwars.event.player.PlayerChat;
import de.marcely.bedwars.event.player.PlayerCommandPreprocess;
import de.marcely.bedwars.event.player.PlayerDeath;
import de.marcely.bedwars.event.player.PlayerDropItem;
import de.marcely.bedwars.event.player.PlayerExpChange;
import de.marcely.bedwars.event.player.PlayerGameModeChange;
import de.marcely.bedwars.event.player.PlayerInteract;
import de.marcely.bedwars.event.player.PlayerInteractEntity;
import de.marcely.bedwars.event.player.PlayerItemConsume;
import de.marcely.bedwars.event.player.PlayerJoin;
import de.marcely.bedwars.event.player.PlayerMove;
import de.marcely.bedwars.event.player.PlayerPickupItem;
import de.marcely.bedwars.event.player.PlayerPortal;
import de.marcely.bedwars.event.player.PlayerQuit;
import de.marcely.bedwars.event.player.PlayerRespawn;
import de.marcely.bedwars.event.player.PlayerSpawnLocation;
import de.marcely.bedwars.event.player.PlayerStartSpectatingEntity;
import de.marcely.bedwars.event.player.PlayerSwapHandItems;
import de.marcely.bedwars.event.player.PlayerTeleport;
import de.marcely.bedwars.event.player.PlayerToggleFlight;
import de.marcely.bedwars.event.world.ChunkUnload;
import de.marcely.bedwars.event.world.WorldInit;
import de.marcely.bedwars.event.world.WorldLoad;
import de.marcely.bedwars.event.world.WorldUnload;

public final class Events {
   private static final Map<Events.CustomEventListener.a_, Events.CustomEventListener<?>> EVENT_HANDLERS = new EnumMap<>(Events.CustomEventListener.a_.class);
   private static final Collection<Runnable> UNREGISTER_CALLBACKS = new CopyOnWriteArrayList<>();

   public static void registerAll() {
      registerListeners(
         MBedwars.instance,
         PlayerJoin::new,
         PlayerItemConsume::new,
         InventoryClick::new,
         InventoryDrag::new,
         InventoryClose::new,
         PlayerInteractEntity::new,
         BlockBreak::new,
         BlockPlace::new,
         EntitySpawn::new,
         PlayerTeleport::new,
         FoodLevelChange::new,
         HangingBreak::new,
         PlayerPickupItem::new,
         PlayerInteract::new,
         EntityDamageByEntity::new,
         EntityDamage::new,
         PlayerMove::new,
         PlayerToggleFlight::new,
         PlayerGameModeChange::new,
         PlayerDropItem::new,
         EntityExplode::new,
         BlockExplode::new,
         MotdHandler::new,
         PlayerExpChange::new,
         EntityTeleport::new,
         PlayerCommandPreprocess::new,
         WorldLoad::new,
         PlayerPortal::new,
         PlayerBedEnter::new,
         PlayerBucketEmpty::new,
         CraftItem::new,
         ChunkUnload::new,
         PluginDisable::new,
         PluginEnable::new,
         ProjectileHit::new,
         EntityDeath::new,
         WorldUnload::new,
         BlockSpread::new,
         LeavesDecay::new,
         BlockBurn::new,
         BlockForm::new,
         BlockFromTo::new,
         PlayerRespawn::new,
         ExplosionPrime::new,
         WorldInit::new,
         EntityChangeBlock::new,
         PlayerQuit::new,
         PlayerDeath::new
      );
      PlayerSpawnLocation.register(MBedwars.instance);
      if (Version.getInfo().getMajorVersion() >= 9) {
         registerListeners(MBedwars.instance, PlayerSwapHandItems::new);
      }

      if (Version.getInfo().getMajorVersion() >= 13) {
         registerListeners(MBedwars.instance, EntityPotionEffect::new);
         if (Version.getInfo().isPaper()) {
            registerListeners(MBedwars.instance, PlayerStartSpectatingEntity::new);
         }
      }

      registerChatListener();
   }

   private static void registerListeners(MBedwars var0, Supplier<?>... var1) {
      for (Supplier var5 : var1) {
         Listener var6 = (Listener)var5.get();
         Bukkit.getPluginManager().registerEvents(var6, var0);
         if (var6 instanceof Events.CustomEventListener) {
            Events.CustomEventListener var7 = (Events.CustomEventListener)var6;
            EVENT_HANDLERS.put(var7.getEventType(), var7);
         }
      }
   }

   public static void registerChatListener() {
      UNREGISTER_CALLBACKS.forEach(Runnable::run);
      UNREGISTER_CALLBACKS.clear();
      WAbstractEventListener var0 = Wrappers.createChatListener(new PlayerChat(), MBedwars.instance, ConfigValue.chat_event_listener_priority);
      var0.register();
      UNREGISTER_CALLBACKS.add(var0::unregister);
   }

   public static void dispatchEvent(Events.CustomEventListener.a_ var0, Event var1) {
      try {
         EVENT_HANDLERS.get(var0).handleEventUnchecked(var1);
      } catch (Exception var3) {
         var3.printStackTrace();
      }
   }

   public interface CustomEventListener<T extends Event> {
      Events.CustomEventListener.a_ getEventType();

      void handleEvent(T var1);

      default void handleEventUnchecked(Event var1) {
         this.handleEvent((T)var1);
      }

      enum a_ {
         PLAYER_DEATH,
         WORLD_LOAD;
      }
   }
}
