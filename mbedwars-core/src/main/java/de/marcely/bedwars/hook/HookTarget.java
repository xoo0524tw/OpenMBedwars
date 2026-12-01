package de.marcely.bedwars.hook;

import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import java.util.Arrays;
import lombok.Generated;
import de.marcely.bedwars.arena.regen.region.RegionEdit;
import de.marcely.bedwars.arena.regen.world.WorldFormatHook;
import de.marcely.bedwars.hook.cloud.CaveCloud;
import de.marcely.bedwars.hook.cloud.CloudNetV2;
import de.marcely.bedwars.hook.cloud.CloudNetV3;
import de.marcely.bedwars.hook.cloud.CloudNetV4;
import de.marcely.bedwars.hook.cloud.CloudSystem;
import de.marcely.bedwars.hook.cloud.ReformCloud;
import de.marcely.bedwars.hook.cloud.TimoCloud;
import de.marcely.bedwars.hook.nick.AutoNicker;
import de.marcely.bedwars.hook.nick.BetterNick;
import de.marcely.bedwars.hook.nick.EazyNick;
import de.marcely.bedwars.hook.nick.HaoNick;
import de.marcely.bedwars.hook.nick.NickAPI_Nick;
import de.marcely.bedwars.hook.nick.NickNamer;
import de.marcely.bedwars.hook.nick.VIPHide;
import de.marcely.bedwars.hook.placeholder.PlaceholderAPI;
import de.marcely.bedwars.hook.bedrock.Floodgate;
import de.marcely.bedwars.hook.bedrock.Geyser;
import de.marcely.bedwars.hook.economy.DKCoins;
import de.marcely.bedwars.hook.economy.NickAPI_Coins;
import de.marcely.bedwars.hook.economy.Vault;
import de.marcely.bedwars.hook.misc.CMI;
import de.marcely.bedwars.hook.misc.EssentialsGroupManager;
import de.marcely.bedwars.hook.misc.EssentialsX;
import de.marcely.bedwars.hook.misc.ItemJoin;
import de.marcely.bedwars.hook.misc.OldCombatMechanics;
import de.marcely.bedwars.hook.misc.Plan;
import de.marcely.bedwars.hook.misc.PvPLevels;
import de.marcely.bedwars.hook.party.Parties;
import de.marcely.bedwars.hook.party.PartyAndFriendsApi;
import de.marcely.bedwars.hook.party.PartyAndFriendsBungeeExtended;
import de.marcely.bedwars.hook.party.PartyAndFriendsSpigotExtended;
import de.marcely.bedwars.hook.protocol.ProtocolLib;
import de.marcely.bedwars.hook.protocol.ProtocolSupport;
import de.marcely.bedwars.hook.protocol.ViaVersion;
import de.marcely.bedwars.hook.replay.AdvancedReplay;
import de.marcely.bedwars.hook.replay.XReplay;
import de.marcely.bedwars.hook.scoreboard.FeatherBoard;
import de.marcely.bedwars.hook.scoreboard.NametagEdit;
import de.marcely.bedwars.hook.scoreboard.TAB;

public enum HookTarget {
   Cloud_CaveCloud("CaveCloud", CaveCloud.class, "net.cavecloud.spigot.SpigotApi", true),
   Cloud_CloudNetV2("CloudNetAPI", CloudNetV2.class, "de.dytanic.cloudnet.bridge.CloudServer", true),
   Cloud_CloudNetV3("CloudNet-Bridge", CloudNetV3.class, "de.dytanic.cloudnet.ext.bridge.bukkit.BukkitCloudNetHelper", true),
   Cloud_CloudNetV4("CloudNet-Bridge", CloudNetV4.class, "eu.cloudnetservice.modules.bridge.BridgeServiceHelper"),
   Cloud_CloudSystem("CloudSystem", CloudSystem.class, "de.devcubehd.cloudsystem.api.CloudSystemAPI", true),
   Cloud_TimoCloud("TimoCloud", TimoCloud.class, "cloud.timo.TimoCloud.api.TimoCloudAPI", true),
   Cloud_ReformCloud("ReformCloudAPISpigot", ReformCloud.class, "systems.reformcloud.ReformCloudAPISpigot", true),
   Nick_AutoNicker("AutoNicker", AutoNicker.class, "me.blvckbytes.autonicker.api.NickAPI"),
   Nick_NickNamer("NickNamer", NickNamer.class, "org.inventivetalent.nicknamer.api.NickNamerAPI"),
   Nick_VipHide("VIPHide", VIPHide.class, "me.BukkitPVP.VIPHide.VIPHide"),
   Nick_BetterNick("BetterNick", BetterNick.class, "de.domedd.betternick.api.betternickapi.BetterNickAPI"),
   Nick_EazyNick("EazyNick", EazyNick.class, "net.dev.eazynick.api.NickManager"),
   Nick_NickAPI("NickAPI", NickAPI_Nick.class, "cloud.evaped.nickapi.api.APIManager"),
   HaoNick_NickAPI("NickAPI", HaoNick.class, "xyz.haoshoku.nick.api.NickAPI"),
   Nick_NametagEdit("NametagEdit", NametagEdit.class, "com.nametagedit.plugin.api.data.Nametag"),
   Nick_CMI("CMI", CMI.class, "com.Zrips.CMI.CMI"),
   Placeholder_PlaceholderAPI("PlaceholderAPI", PlaceholderAPI.class, "me.clip.placeholderapi.expansion.PlaceholderExpansion"),
   Coins_PvPLevels("PvPLevels", PvPLevels.class, "me.MathiasMC.PvPLevels.api.PvPLevelsAPI"),
   Coins_DKCoins("DKCoins", DKCoins.class, "ch.dkrieger.coinsystem.core.CoinSystem"),
   Coins_NickAPI("NickAPI", NickAPI_Coins.class, "cloud.evaped.nickapi.api.APIManager"),
   ProtocolHack_ViaVersion("ViaVersion", ViaVersion.class, "com.viaversion.viaversion.api.Via"),
   ProtocolHack_ProtocolSupport("ProtocolSupport", ProtocolSupport.class, "protocolsupport.api.ProtocolSupportAPI"),
   PartyAndFriends_BungeeExtended("PartyAndFriendsGUI", PartyAndFriendsBungeeExtended.class, "de.simonsator.partyandfriendsgui.api.datarequest.DataRequestPlayerInfo"),
   PartyAndFriends_SpigotExtended("PartyAndFriends", PartyAndFriendsSpigotExtended.class, "de.simonsator.partyandfriends.api.party.PartyManager"),
   PartyAndFriends_SpigotApi("Spigot-Party-API-PAF", PartyAndFriendsApi.class, "de.simonsator.partyandfriends.spigot.api.pafplayers.PAFPlayerManager"),
   Parties("Parties", Parties.class, "com.alessiodp.parties.api.interfaces.PartiesAPI"),
   FeatherBoard("FeatherBoard", FeatherBoard.class, "be.maximvdw.featherboard.api.FeatherBoardAPI"),
   TAB("TAB", TAB.class, "me.neznamy.tab.api.TabAPI"),
   SlimeWorldManager("SlimeWorldManager", WorldFormatHook.class, "com.grinderwolf.swm.plugin.SWMPlugin"),
   AdvancedSlimePaperV3("SlimeWorldPlugin", WorldFormatHook.class, "com.infernalsuite.aswm.plugin.SWPlugin"),
   AdvancedSlimePaperV4("ASPaperPlugin", WorldFormatHook.class, "com.infernalsuite.asp.plugin.SWPlugin"),
   PolarPaper("polarpaper", WorldFormatHook.class, "live.minehub.polarpaper.PolarPaper"),
   EssentialsGroupManager("GroupManager", EssentialsGroupManager.class, "org.anjocaido.groupmanager.GroupManager"),
   ProtocolLib("ProtocolLib", ProtocolLib.class, "com.comphenix.protocol.ProtocolLibrary"),
   Vault("Vault", Vault.class, "net.milkbowl.vault.economy.Economy"),
   AdvancedReplay("AdvancedReplay", AdvancedReplay.class, "me.jumper251.replay.api.ReplayAPI"),
   XReplay("ReplaySystem", XReplay.class, "de.musterbukkit.replaysystem.main.ReplayAPI", true),
   OldCombatMechanics("OldCombatMechanics", OldCombatMechanics.class, "kernitus.plugin.OldCombatMechanics.ModuleLoader"),
   Floodgate("floodgate", Floodgate.class, "org.geysermc.floodgate.SpigotPlugin"),
   Geyser("Geyser-Spigot", Geyser.class, "org.geysermc.api.Geyser"),
   Plan("Plan", Plan.class, "com.djrapitops.plan.Plan"),
   EssentialsX("Essentials", EssentialsX.class, "com.earth2me.essentials.Essentials"),
   ItemJoin("ItemJoin", ItemJoin.class, "me.RockinChaos.itemjoin.ItemJoin"),
   RegionEdit("RegionEdit", RegionEdit.class, null, false, true);

   public static final HookTarget[] VALUES = values();
   private final String pluginName;
   private final Class<? extends PluginHook> hookClass;
   private final boolean delayedLoad;
   private final boolean internal;
   private final String requiredClass;

   HookTarget(String var3, Class<? extends PluginHook> var4, @Nullable String var5) {
      this(var3, var4, var5, false, false);
   }

   HookTarget(String var3, Class<? extends PluginHook> var4, @Nullable String var5, boolean var6) {
      this(var3, var4, var5, var6, false);
   }

   HookTarget(String var3, Class<? extends PluginHook> var4, @Nullable String var5, boolean var6, boolean var7) {
      this.pluginName = var3;
      this.hookClass = var4;
      this.delayedLoad = var6;
      this.internal = var7;
      this.requiredClass = var5;
   }

   @Nullable
   public static HookTarget[] getByPluginName(String var0) {
      return Arrays.stream(VALUES).filter(var1 -> var1.pluginName.equals(var0)).toArray(HookTarget[]::new);
   }

   @Generated
   public String getPluginName() {
      return this.pluginName;
   }

   @Generated
   public Class<? extends PluginHook> getHookClass() {
      return this.hookClass;
   }

   @Generated
   public boolean isDelayedLoad() {
      return this.delayedLoad;
   }

   @Generated
   public boolean isInternal() {
      return this.internal;
   }

   @Generated
   public String getRequiredClass() {
      return this.requiredClass;
   }
}
