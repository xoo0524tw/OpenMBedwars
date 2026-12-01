package de.marcely.bedwars.api.impl;

import de.marcely.bedwars.util.collection.WeakMetadataStore.Key;
import de.marcely.bedwars.api.AddonAPI;
import de.marcely.bedwars.api.BedwarsAPI;
import de.marcely.bedwars.api.BedwarsAddon;
import de.marcely.bedwars.api.GameAPI;
import de.marcely.bedwars.api.MigrationProcess;
import de.marcely.bedwars.api.PluginState;
import de.marcely.bedwars.api.MigrationProcess.Origin;
import de.marcely.bedwars.api.arena.ArenaPersistentStorage;
import de.marcely.bedwars.api.arena.CustomMode;
import de.marcely.bedwars.api.arena.PerArenaExpression;
import de.marcely.bedwars.api.arena.QuitPlayerMemory;
import de.marcely.bedwars.api.arena.RejoinPlayerCause;
import de.marcely.bedwars.api.arena.RejoinPlayerIssue;
import de.marcely.bedwars.api.arena.Team;
import de.marcely.bedwars.api.arena.picker.ArenaPickerAPI;
import de.marcely.bedwars.api.command.CommandsCollection;
import de.marcely.bedwars.api.command.SubCommand;
import de.marcely.bedwars.api.configuration.ConfigurationAPI;
import de.marcely.bedwars.api.event.AddonRegisterEvent;
import de.marcely.bedwars.api.event.AddonUnregisterEvent;
import de.marcely.bedwars.api.event.arena.ArenaExplosionEvent.BlockFilter;
import de.marcely.bedwars.api.event.remote.RemoteAPIChangeEvent;
import de.marcely.bedwars.api.game.specialitem.SpecialItem;
import de.marcely.bedwars.api.game.specialitem.SpecialItemUseSession;
import de.marcely.bedwars.api.game.upgrade.TeamEnchantment.Target;
import de.marcely.bedwars.api.hook.Hook;
import de.marcely.bedwars.api.hook.HookAPI;
import de.marcely.bedwars.api.message.Message;
import de.marcely.bedwars.api.message.MessageAPI;
import de.marcely.bedwars.api.player.DefaultPlayerAchievement;
import de.marcely.bedwars.api.player.DefaultPlayerStatSet;
import de.marcely.bedwars.api.player.PlayerDataAPI;
import de.marcely.bedwars.api.remote.RemoteAPI;
import de.marcely.bedwars.api.unsafe.BedwarsAPILayer;
import de.marcely.bedwars.api.world.WorldStorage;
import de.marcely.bedwars.api.world.hologram.skin.NPCHologramSkin.InternalType;
import de.marcely.bedwars.libraries.com.google.gson.Gson;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.DynamicItemStack;
import de.marcely.bedwars.tools.Helper;
import de.marcely.bedwars.tools.ItemBuilder;
import de.marcely.bedwars.tools.NMSHelper;
import de.marcely.bedwars.tools.PersistentBlockData;
import de.marcely.bedwars.tools.PlayerSpawnLocationEventWrapper;
import de.marcely.bedwars.tools.Validate;
import de.marcely.bedwars.tools.gui.type.AnvilGUI;
import de.marcely.bedwars.tools.gui.type.ChestGUI;
import de.marcely.bedwars.tools.gui.type.VillagerGUI;
import java.io.File;
import java.lang.reflect.Field;
import java.time.Duration;
import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Consumer;
import lombok.Generated;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.command.CommandSender;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.event.EventPriority;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.RegisteredListener;
import org.bukkit.plugin.java.JavaPlugin;
import de.marcely.bedwars.MBedwars;
import de.marcely.bedwars.api.impl.arena.ImplArena;
import de.marcely.bedwars.api.impl.arena.ImplPerArenaExpression;
import de.marcely.bedwars.api.impl.world.ImplWorldStorage;
import de.marcely.bedwars.arena.Arena;
import de.marcely.bedwars.arena.handler.ArenaTeamsHandler;
import de.marcely.bedwars.arena.stats.PlayerRecord;
import de.marcely.bedwars.compat.BukkitUtil;
import de.marcely.bedwars.compat.LegacyBlockData;
import de.marcely.bedwars.compat.material.MaterialUtil;
import de.marcely.bedwars.compat.V13BlockData;
import de.marcely.bedwars.compat.Version;
import de.marcely.bedwars.compat.wrapper.paper.WPlayerSpawnLocationEventPaper;
import de.marcely.bedwars.compat.wrapper.spigot.WPlayerSpawnLocationEventSpigot;
import de.marcely.bedwars.config.ConfigValue;
import de.marcely.bedwars.config.Sounds;
import de.marcely.bedwars.core.Console;
import de.marcely.bedwars.core.Files;
import de.marcely.bedwars.core.Registry;
import de.marcely.bedwars.core.Service;
import de.marcely.bedwars.event.block.Explode;
import de.marcely.bedwars.hologram.Hologram;
import de.marcely.bedwars.hologram.entity.NPC;
import de.marcely.bedwars.hook.PluginHook;
import de.marcely.bedwars.shop.upgrade.ActiveTeamEnchantments;
import de.marcely.bedwars.storage.migration.AbstractMigrationProcess;
import de.marcely.bedwars.util.StringUtil;
import de.marcely.bedwars.util.Util;
import de.marcely.bedwars.api.impl.item.ImplDynamicItemStack;
import de.marcely.bedwars.api.impl.item.ImplItemBuilder;
import de.marcely.bedwars.api.impl.item.ImplItemBuilderMetaless;

public final class ImplBedwarsAPILayer extends BedwarsAPILayer {
   private final GameAPI gameAPI = new ImplGameAPI();
   private final ArenaPickerAPI Ea = new ImplArenaPickerAPI();
   private final PlayerDataAPI Eb = new ImplPlayerDataAPI();
   private final MessageAPI Ec = new ImplMessageAPI();
   private final ConfigurationAPI Ed = new ImplConfigurationAPI();
   private final NMSHelper Ee = new ImplNMSHelper();
   private final Helper Ef = new ImplHelper();
   private final AddonAPI Eg = new ImplAddonAPI();
   private final ImplRemoteAPI Eh;
   private volatile RemoteAPI Ei;
   private Runnable Ej;
   private HookAPI Ek;

   public ImplBedwarsAPILayer() {
      this.setRemoteAPI(this.Eh = new ImplRemoteAPI());
      this.Ek = new ImplHookAPI();
   }

   @Override
   public JavaPlugin getPlugin() {
      return MBedwars.instance;
   }

   @Override
   public boolean reload(@Nullable CommandSender var1) {
      return MBedwars.instance.reload(var1);
   }

   @Override
   public PluginState getState() {
      return MBedwars.pluginState;
   }

   @Override
   public void setRemoteAPI(RemoteAPI var1) {
      Validate.notNull(var1, "remoteAPI");
      boolean var2 = this.Ei == null;
      if (this.Ej != null) {
         Registry.PLUGIN_DISABLE_HOOKS.get(this.Ei.getImplementingPlugin()).ifPresent(var1x -> var1x.remove(this.Ej));
      }

      if (var1 != this.Eh) {
         this.Ej = () -> this.setRemoteAPI(this.Eh);
         Util.registerDisableHook(var1.getImplementingPlugin(), this.Ej);
      }

      this.Ei = var1;
      if (!var2 && BukkitUtil.hasRegisteredListeners(RemoteAPIChangeEvent.getHandlerList())) {
         Service.synchronizer.runOnMainThread(() -> {
            if (this.Ei == var1) {
               Bukkit.getPluginManager().callEvent(new RemoteAPIChangeEvent(var1));
            }
         });
      }
   }

   @Override
   public CommandsCollection getRootCommandsCollection() {
      return Service.baseCommandExecutor.getCommandsCollection();
   }

   @Override
   public NMSHelper getNMSHelper() {
      return this.Ee;
   }

   @Override
   public Team getTeamByName(String var1) {
      String var2 = var1.replaceAll("[_ ]", "").toUpperCase();

      for (Team var6 : Team.VALUES) {
         if (StringUtil.remove(var6.name(), '_').equals(var2)) {
            return var6;
         }
      }

      for (Team var17 : Team.VALUES) {
         Message var7 = var17.getNameAsMessage();

         try {
            for (String var9 : this.Ec.getStoredLocales()) {
               if (var7.done(var9, false).equalsIgnoreCase(var1)) {
                  return var17;
               }
            }
         } finally {
            var7.free();
         }
      }

      return null;
   }

   @Override
   public Message newMessageInstance(String var1) {
      return de.marcely.bedwars.message.Message.ofString(var1);
   }

   @Override
   public Message newMessageInstance(List<String> var1) {
      Validate.notNull(var1, "lines");
      return de.marcely.bedwars.message.Message.ofLines(var1);
   }

   @Override
   public Message newMessageInstance(String var1, String var2) {
      return de.marcely.bedwars.message.Message.ofCustom(var1, var2);
   }

   @Override
   public boolean registerAddon(BedwarsAddon var1) {
      if (!var1.getPlugin().isEnabled()) {
         throw new IllegalStateException("Plugin is not enabled");
      }

      if (var1.getName().equals(var1.getName()) && var1.getVersion().equals(var1.getVersion()) && var1.getCommandsRoot() == null) {
         String var2 = var1.getName();
         if (!var2.matches("^([a-zA-Z0-9\\_\\-])*$")) {
            throw new IllegalStateException("Name may only contain a-Z, 0-9, _, -");
         }

         if (!var2.equalsIgnoreCase("load")
            && !var2.equalsIgnoreCase("unload")
            && !var2.equalsIgnoreCase("enable")
            && !var2.equalsIgnoreCase("disable")
            && !var2.equalsIgnoreCase("info")
            && !var2.equals("reload")
            && !var2.equalsIgnoreCase("research")) {
            Optional var3 = Registry.BEDWARS_ADDON.get(var1.getName());
            if (var3.isPresent()) {
               if (!((BedwarsAddon)var3.get()).equals(var1)) {
                  Console.warn("Failed to register \"" + var2 + "\" as there's already an addon with the same name registered");
               }

               return false;
            } else {
               AddonRegisterEvent var4 = new AddonRegisterEvent(var1);
               Bukkit.getPluginManager().callEvent(var4);
               if (var4.isCancelled()) {
                  return false;
               }

               Registry.BEDWARS_ADDON.put(var1.getName(), var1);
               Optional var5 = Registry.PLUGIN_DISABLE_HOOKS.get(var1.getPlugin());
               if (!var5.isPresent() || ((Collection)var5.get()).stream().noneMatch(var0 -> var0 instanceof ImplBedwarsAPILayer.AddonCleanupTask)) {
                  Util.registerDisableHook(var1.getPlugin(), new ImplBedwarsAPILayer.AddonCleanupTask(var1.getPlugin()));
               }

               return true;
            }
         } else {
            throw new IllegalStateException("Name is already taken by system");
         }
      } else {
         throw new IllegalStateException("Instance is not reliable, please use the default implementation instead");
      }
   }

   @Override
   public boolean unregisterAddon(BedwarsAddon var1) {
      if (!Registry.BEDWARS_ADDON.remove(var1.getName(), var1)) {
         return false;
      }

      if (BedwarsAPI.getAddonAPI().getByPlugin(var1.getPlugin()).length == 0) {
         Optional var2 = Registry.PLUGIN_DISABLE_HOOKS.get(var1.getPlugin());
         if (var2.isPresent()) {
            Optional var3 = ((Collection)var2.get()).stream().filter(var0 -> var0 instanceof ImplBedwarsAPILayer.AddonCleanupTask).findAny();
            if (var3.isPresent()) {
               Util.unregisterDisableHook(var1.getPlugin(), (Runnable)var3.get());
            }
         }
      }

      CommandsCollection var5 = BedwarsAPI.getRootCommandsCollection();
      SubCommand var6 = BedwarsAPI.getRootCommandsCollection().getCommand("addon", false);
      if (var6 != null && var6 instanceof CommandsCollection) {
         SubCommand var4 = ((CommandsCollection)var6).getCommand(var1.getName());
         if (var4 != null) {
            ((CommandsCollection)var6).removeCommand(var4);
         }
      }

      Bukkit.getPluginManager().callEvent(new AddonUnregisterEvent(var1));
      return true;
   }

   @Override
   public boolean isRegisteredAddon(BedwarsAddon var1) {
      return Registry.BEDWARS_ADDON.containsEntry(var1.getName(), var1);
   }

   @Override
   public File getAddonDataFolder(BedwarsAddon var1) {
      return new File(Files.addonsDir, var1.getName());
   }

   @Override
   public CommandsCollection getAddonCommandsCollection(BedwarsAddon var1) {
      if (!Registry.BEDWARS_ADDON.containsEntry(var1.getName(), var1)) {
         return null;
      }

      CommandsCollection var2 = BedwarsAPI.getRootCommandsCollection();
      SubCommand var3 = BedwarsAPI.getRootCommandsCollection().getCommand("addon", false);
      CommandsCollection var4 = null;
      if (var3 != null && !(var3 instanceof CommandsCollection)) {
         var2.removeCommand(var3);
         var3 = null;
      }

      if (var3 == null) {
         var4 = var2.addCommandsCollection("addon");
      } else {
         var4 = (CommandsCollection)var3;
      }

      var3 = var4.getCommand(var1.getName());
      if (var3 != null) {
         var3.getParent().removeCommand(var3);
      }

      return var4.addCommandsCollection(var1.getName());
   }

   @Override
   public void playSetupGuiClickSwitchSound(Player var1) {
      Sounds.SETUPGUI_CLICK_SWITCH.play(var1);
   }

   @Override
   public Inventory open(AnvilGUI var1, Player var2) {
      Inventory var3 = Version.getHandler().openAnvilGUI(var1, var2);
      Service.weakMetadataStore.set(var2, Key.OPEN_GUI, var1);
      return var3;
   }

   @Override
   public void open(VillagerGUI var1, Player var2) {
      Version.getHandler().openVillagerGUI(var1, var2);
      Service.weakMetadataStore.set(var2, Key.OPEN_GUI, var1);
   }

   @Override
   public void open(ChestGUI var1, Player var2) {
      Service.weakMetadataStore.set(var2, Key.OPEN_GUI, var1);
   }

   @Override
   public void removeSpecialItemUseSession(SpecialItemUseSession var1) {
      Arena var2 = (Arena)var1.getEvent().getArena().getNative();
      var2.getActiveSpecialItemSessions().remove(var1);
   }

   @Override
   public boolean takeItemSpecialItemUseSession(SpecialItemUseSession var1) {
      if (!var1.getEvent().isTakingItem()) {
         return true;
      } else {
         Player var2 = var1.getEvent().getPlayer();
         SpecialItem var3 = var1.getEvent().getSpecialItem();
         PlayerInventory var4 = var2.getInventory();
         int var5 = var4.getHeldItemSlot();
         ItemStack var6 = var4.getItem(var5);
         if (var6 != null && var3.isSpecialItem(var6)) {
            var6.setAmount(var6.getAmount() - 1);
            var4.setItem(var5, var6.getAmount() >= 1 ? var6 : null);
            return true;
         } else {
            return BukkitUtil.takeItems(var2, var1x -> var3.isSpecialItem(var1x), 1) == 0;
         }
      }
   }

   public void registerInstance() {
      BedwarsAPILayer.INSTANCE = this;

      try {
         for (Field var4 : DefaultPlayerAchievement.class.getFields()) {
            if (var4.get(null) == null) {
               throw new SecurityException("Missed achievement " + var4.getName());
            }
         }

         for (Field var13 : DefaultPlayerStatSet.class.getFields()) {
            if (var13.get(null) == null) {
               throw new SecurityException("Missed stat set " + var13.getName());
            }
         }

         for (Team var14 : Team.VALUES) {
            Field var5 = Team.class.getDeclaredField("wrapper");
            var5.setAccessible(true);
            if (var5.get(var14) == null) {
               throw new SecurityException("Missed team " + var14);
            }
         }
      } catch (Exception var6) {
         var6.printStackTrace();
      }
   }

   @Nullable
   @Override
   public WorldStorage getWorldStorage(World var1) {
      Validate.notNull(var1, "world");
      return ImplWorldStorage.getOrLoad(var1);
   }

   @Override
   public void onReady(Runnable var1) {
      Validate.notNull(var1, "runnable");
      boolean var2 = Service.pluginConfigsLoader.addCompletionCallback(var1);
      if (!var2) {
         var1.run();
      }
   }

   @Override
   public MigrationProcess initMigrationProcess(Origin var1) {
      Validate.notNull(var1, "origin");
      return AbstractMigrationProcess.create(var1);
   }

   @Override
   public MigrationProcess[] getRunningMigrationProcesses() {
      return Util.ACTIVE_MIGRATIONS.stream().toArray(MigrationProcess[]::new);
   }

   @Nullable
   @Override
   public PersistentBlockData blockDataParse(String var1) {
      Validate.notNull(var1, "str");
      return (PersistentBlockData)(Version.getInfo().getMajorVersion() <= 12 ? LegacyBlockData.parse(var1) : V13BlockData.parse(var1));
   }

   @Override
   public PersistentBlockData blockDataFromBlock(Block var1) {
      Validate.notNull(var1, "block");
      return (PersistentBlockData)(Version.getInfo().getMajorVersion() <= 12 ? LegacyBlockData.fromBlock(var1) : V13BlockData.fromBlock(var1));
   }

   @Override
   public PersistentBlockData blockDataFromMaterial(Material var1) {
      Validate.notNull(var1, "material");
      var1 = MaterialUtil.toBlockMaterial(var1);
      return (PersistentBlockData)(Version.getInfo().getMajorVersion() <= 12 ? new LegacyBlockData(var1) : V13BlockData.fromMaterial(var1));
   }

   @Override
   public boolean isApplicable(Target var1, ItemStack var2, @Nullable Enchantment var3) {
      return ActiveTeamEnchantments.isApplicable(var1, var2, var3);
   }

   @Override
   public ClassLoader getOriginalClassLoader() {
      return MBedwars.instance.getPluginClassLoader();
   }

   @Override
   public boolean isActive(Hook var1) {
      return var1 instanceof PluginHook ? Service.hookManager.isHooked(((PluginHook)var1).getTarget()) : HookAPI.get().getHooks().contains(var1);
   }

   @Override
   public Gson getGson() {
      return Util.GSON;
   }

   @Override
   public InternalType getNPCInternalType() {
      return NPC.getInternalType();
   }

   @Override
   public de.marcely.bedwars.api.world.hologram.skin.HolographicHologramSkin.InternalType getHolographInternalType() {
      return Hologram.getInternalType();
   }

   @Override
   public RegisteredListener registerPlayerSpawnLocationEventWrapper(Consumer<PlayerSpawnLocationEventWrapper> var1, Plugin var2, EventPriority var3) {
      if (Version.getInfo().isPaper() && Version.getInfo().isAtLeast(Version.R6_21)) {
         WPlayerSpawnLocationEventPaper var5 = new WPlayerSpawnLocationEventPaper(var1, var2, var3);
         var5.register();
         return var5.getRegisteredListener();
      } else {
         WPlayerSpawnLocationEventSpigot var4 = new WPlayerSpawnLocationEventSpigot(var1, var2, var3);
         var4.register();
         return var4.getRegisteredListener();
      }
   }

   @Override
   public QuitPlayerMemory constructMemoryMidgame(UUID var1, String var2, Team var3, @Nullable Player var4) {
      Instant var5 = Instant.now();
      return new QuitPlayerMemory(var1, var2, var3, true, var5, var5, Duration.ZERO, false, PlayerRecord.createPrivateInventory(var4, var3), null, 0);
   }

   @Override
   public boolean setMode(de.marcely.bedwars.api.arena.Arena var1, CustomMode var2) {
      if (var1.exists() && var2.isRegistered() && !var1.hasCustomMode()) {
         ((Arena)var1.getNative()).setCustomMode(var2);
         return true;
      } else {
         return false;
      }
   }

   @Override
   public boolean unsetMode(de.marcely.bedwars.api.arena.Arena var1) {
      if (var1.exists() && var1.hasCustomMode()) {
         ((Arena)var1.getNative()).setCustomMode((CustomMode)null);
         return true;
      } else {
         return false;
      }
   }

   @Override
   public boolean isRegistered(CustomMode var1) {
      return Registry.CUSTOM_MODE.containsKey(var1);
   }

   @Override
   public ItemBuilder newItemBuilder(ItemStack var1) {
      return (ItemBuilder)(var1.getType() == Material.AIR ? new ImplItemBuilderMetaless(var1) : new ImplItemBuilder(var1));
   }

   @Override
   public void setPersistentStorage(de.marcely.bedwars.api.arena.Arena var1, ArenaPersistentStorage var2) {
      Validate.notNull(var1, "arena");
      Validate.notNull(var2, "storage");
      Validate.isTrue(var1 == var2.getArena().getLocal(), "arena of storage and passed arena do not match");
      ((ImplArena)var1).setPersistentStorage(var2);
   }

   @Override
   public void rejoinPlayer(Player var1, String var2, String var3, RejoinPlayerCause var4, @Nullable Consumer<Optional<RejoinPlayerIssue>> var5) {
      Service.rejoinManager.rejoinRemotePlayer(var1, var2, var3, var4, var5);
   }

   @Override
   public DynamicItemStack dynamicItemStack(String var1) {
      return ImplDynamicItemStack.from(var1);
   }

   @Override
   public DynamicItemStack dynamicItemStack(ItemStack var1) {
      return ImplDynamicItemStack.from(var1);
   }

   @Override
   public boolean getConfigHubcommandsPermitRejoin() {
      return ConfigValue.hubcommands_permit_rejoin;
   }

   @Override
   public String[] getBedHologramMessage(Team var1, Player var2) {
      PlayerRecord var3 = Service.arenasContainer.getPlayerRecord(var2);
      boolean var4 = false;
      if (var3 != null && var3.getTeam() == var1) {
         var4 = true;
      }

      return ArenaTeamsHandler.formatBedHologramLines(var1, var4);
   }

   @Override
   public BlockFilter constructBlockFilter(String var1) {
      return Explode.constructBlockFilter(var1);
   }

   @Override
   public <N extends Number> PerArenaExpression<N> perArenaExpressionParse(Object var1, Class<N> var2) {
      return ImplPerArenaExpression.parse(var1, var2);
   }

   @Override
   public <N extends Number> PerArenaExpression<N> perArenaExpressionConstNumber(N var1) {
      return ImplPerArenaExpression.constant(var1);
   }

   @Generated
   @Override
   public GameAPI getGameAPI() {
      return this.gameAPI;
   }

   @Generated
   @Override
   public ArenaPickerAPI getArenaPickerAPI() {
      return this.Ea;
   }

   @Generated
   @Override
   public PlayerDataAPI getPlayerDataAPI() {
      return this.Eb;
   }

   @Generated
   @Override
   public MessageAPI getMessageAPI() {
      return this.Ec;
   }

   @Generated
   @Override
   public ConfigurationAPI getConfigurationAPI() {
      return this.Ed;
   }

   @Generated
   @Override
   public Helper getHelper() {
      return this.Ef;
   }

   @Generated
   @Override
   public AddonAPI getAddonAPI() {
      return this.Eg;
   }

   @Generated
   @Override
   public RemoteAPI getRemoteAPI() {
      return this.Ei;
   }

   @Generated
   @Override
   public HookAPI getHookAPI() {
      return this.Ek;
   }

   public static final class AddonCleanupTask implements Runnable {
      private final Plugin El;

      @Override
      public void run() {
         for (BedwarsAddon var4 : BedwarsAPI.getAddonAPI().getByPlugin(this.El)) {
            var4.unregister();
         }
      }

      @Generated
      public AddonCleanupTask(Plugin var1) {
         this.El = var1;
      }
   }
}
