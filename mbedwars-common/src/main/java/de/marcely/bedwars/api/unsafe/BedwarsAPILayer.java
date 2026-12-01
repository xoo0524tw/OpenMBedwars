package de.marcely.bedwars.api.unsafe;

import de.marcely.bedwars.api.AddonAPI;
import de.marcely.bedwars.api.BedwarsAddon;
import de.marcely.bedwars.api.GameAPI;
import de.marcely.bedwars.api.MigrationProcess;
import de.marcely.bedwars.api.PluginState;
import de.marcely.bedwars.api.MigrationProcess.Origin;
import de.marcely.bedwars.api.arena.Arena;
import de.marcely.bedwars.api.arena.ArenaPersistentStorage;
import de.marcely.bedwars.api.arena.CustomMode;
import de.marcely.bedwars.api.arena.PerArenaExpression;
import de.marcely.bedwars.api.arena.QuitPlayerMemory;
import de.marcely.bedwars.api.arena.RejoinPlayerCause;
import de.marcely.bedwars.api.arena.RejoinPlayerIssue;
import de.marcely.bedwars.api.arena.Team;
import de.marcely.bedwars.api.arena.picker.ArenaPickerAPI;
import de.marcely.bedwars.api.command.CommandsCollection;
import de.marcely.bedwars.api.configuration.ConfigurationAPI;
import de.marcely.bedwars.api.event.arena.ArenaExplosionEvent.BlockFilter;
import de.marcely.bedwars.api.game.specialitem.SpecialItemUseSession;
import de.marcely.bedwars.api.game.upgrade.TeamEnchantment.Target;
import de.marcely.bedwars.api.hook.Hook;
import de.marcely.bedwars.api.hook.HookAPI;
import de.marcely.bedwars.api.message.Message;
import de.marcely.bedwars.api.message.MessageAPI;
import de.marcely.bedwars.api.player.PlayerDataAPI;
import de.marcely.bedwars.api.remote.RemoteAPI;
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
import de.marcely.bedwars.tools.gui.type.AnvilGUI;
import de.marcely.bedwars.tools.gui.type.ChestGUI;
import de.marcely.bedwars.tools.gui.type.VillagerGUI;
import java.io.File;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Consumer;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.command.CommandSender;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.event.EventPriority;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.RegisteredListener;
import org.bukkit.plugin.java.JavaPlugin;

@Deprecated
public abstract class BedwarsAPILayer {
   public static BedwarsAPILayer INSTANCE = null;

   public abstract JavaPlugin getPlugin();

   public abstract boolean reload(@Nullable CommandSender var1);

   public abstract PluginState getState();

   public abstract GameAPI getGameAPI();

   public abstract ArenaPickerAPI getArenaPickerAPI();

   public abstract RemoteAPI getRemoteAPI();

   public abstract void setRemoteAPI(RemoteAPI var1);

   public abstract PlayerDataAPI getPlayerDataAPI();

   public abstract MessageAPI getMessageAPI();

   public abstract AddonAPI getAddonAPI();

   public abstract ConfigurationAPI getConfigurationAPI();

   public abstract HookAPI getHookAPI();

   public abstract NMSHelper getNMSHelper();

   public abstract Helper getHelper();

   public abstract CommandsCollection getRootCommandsCollection();

   @Nullable
   public abstract Team getTeamByName(String var1);

   public abstract Message newMessageInstance(String var1);

   public abstract Message newMessageInstance(List<String> var1);

   public abstract Message newMessageInstance(String var1, String var2);

   public abstract boolean registerAddon(BedwarsAddon var1);

   public abstract boolean unregisterAddon(BedwarsAddon var1);

   public abstract boolean isRegisteredAddon(BedwarsAddon var1);

   public abstract Inventory open(AnvilGUI var1, Player var2);

   public abstract void open(VillagerGUI var1, Player var2);

   public abstract void open(ChestGUI var1, Player var2);

   public abstract void removeSpecialItemUseSession(SpecialItemUseSession var1);

   public abstract boolean takeItemSpecialItemUseSession(SpecialItemUseSession var1);

   public abstract File getAddonDataFolder(BedwarsAddon var1);

   @Nullable
   public abstract WorldStorage getWorldStorage(World var1);

   public abstract void onReady(Runnable var1);

   public abstract CommandsCollection getAddonCommandsCollection(BedwarsAddon var1);

   public abstract void playSetupGuiClickSwitchSound(Player var1);

   public abstract MigrationProcess initMigrationProcess(Origin var1);

   public abstract MigrationProcess[] getRunningMigrationProcesses();

   @Nullable
   public abstract PersistentBlockData blockDataParse(String var1);

   public abstract PersistentBlockData blockDataFromBlock(Block var1);

   public abstract PersistentBlockData blockDataFromMaterial(Material var1);

   public abstract boolean isApplicable(Target var1, ItemStack var2, @Nullable Enchantment var3);

   public abstract ClassLoader getOriginalClassLoader();

   public abstract boolean isActive(Hook var1);

   public abstract Gson getGson();

   public abstract InternalType getNPCInternalType();

   public abstract de.marcely.bedwars.api.world.hologram.skin.HolographicHologramSkin.InternalType getHolographInternalType();

   public abstract RegisteredListener registerPlayerSpawnLocationEventWrapper(Consumer<PlayerSpawnLocationEventWrapper> var1, Plugin var2, EventPriority var3);

   public abstract QuitPlayerMemory constructMemoryMidgame(UUID var1, String var2, Team var3, @Nullable Player var4);

   public abstract boolean setMode(Arena var1, CustomMode var2);

   public abstract boolean unsetMode(Arena var1);

   public abstract boolean isRegistered(CustomMode var1);

   public abstract ItemBuilder newItemBuilder(ItemStack var1);

   public abstract void setPersistentStorage(Arena var1, ArenaPersistentStorage var2);

   public abstract void rejoinPlayer(Player var1, String var2, String var3, RejoinPlayerCause var4, @Nullable Consumer<Optional<RejoinPlayerIssue>> var5);

   public abstract DynamicItemStack dynamicItemStack(String var1);

   public abstract DynamicItemStack dynamicItemStack(ItemStack var1);

   public abstract boolean getConfigHubcommandsPermitRejoin();

   public abstract String[] getBedHologramMessage(Team var1, Player var2);

   public abstract BlockFilter constructBlockFilter(String var1);

   public abstract <N extends Number> PerArenaExpression<N> perArenaExpressionParse(Object var1, Class<N> var2);

   public abstract <N extends Number> PerArenaExpression<N> perArenaExpressionConstNumber(N var1);
}
