package de.marcely.bedwars.gui.editor.page;

import de.marcely.bedwars.api.PluginState;
import de.marcely.bedwars.api.arena.AddPlayerCause;
import de.marcely.bedwars.api.arena.ArenaStatus;
import de.marcely.bedwars.api.arena.RegenerationType;
import de.marcely.bedwars.api.arena.Team;
import de.marcely.bedwars.api.event.arena.ArenaIssuesCheckEvent.Issue;
import de.marcely.bedwars.api.event.player.PlayerCloseArenaEditorInSetupGUI;
import de.marcely.bedwars.api.event.player.PlayerOpenArenaEditorInSetupGUI;
import de.marcely.bedwars.api.event.remote.RemoteArenaPropertiesChangeEvent.Property;
import de.marcely.bedwars.api.game.spectator.SpectateReason;
import de.marcely.bedwars.api.remote.RemoteAPI;
import de.marcely.bedwars.api.remote.RemoteArena;
import de.marcely.bedwars.libraries.com.cryptomorin.xseries.XMaterial;
import de.marcely.bedwars.tools.CommandSenderWrapper;
import de.marcely.bedwars.tools.ItemBuilder;
import de.marcely.bedwars.tools.gui.GUIItem;
import de.marcely.bedwars.tools.gui.ScrollableItems;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Collectors;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.DyeColor;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitTask;
import de.marcely.bedwars.MBedwars;
import de.marcely.bedwars.arena.Arena;
import de.marcely.bedwars.arena.spawner.DropType;
import de.marcely.bedwars.arena.regen.region.RegionEdit;
import de.marcely.bedwars.arena.regen.region.RegionEditPlayer;
import de.marcely.bedwars.compat.material.ItemStackUtil;
import de.marcely.bedwars.compat.material.MItemStack;
import de.marcely.bedwars.compat.material.MMaterial;
import de.marcely.bedwars.compat.material.MaterialDyeGroup;
import de.marcely.bedwars.compat.material.MaterialUtil;
import de.marcely.bedwars.config.ConfigValue;
import de.marcely.bedwars.config.SkullTexture;
import de.marcely.bedwars.config.Sounds;
import de.marcely.bedwars.core.Registry;
import de.marcely.bedwars.core.Service;
import de.marcely.bedwars.message.Message;
import de.marcely.bedwars.message.Messages;
import de.marcely.bedwars.gui.editor.MainPage;
import de.marcely.bedwars.gui.editor.SetupPage;

public final class ArenaEditorPage extends SetupPage {
   private final RemoteArena Xl;
   private final Arena Xm;
   private final ArenaEditorPage.CategoryRow[] Xn;
   private PlayerOpenArenaEditorInSetupGUI.Button Xo;
   private PlayerOpenArenaEditorInSetupGUI.Button Xp;
   private PlayerOpenArenaEditorInSetupGUI.Button Xq;
   private PlayerOpenArenaEditorInSetupGUI.Button Xr;
   private PlayerOpenArenaEditorInSetupGUI.Button Xs;
   private PlayerOpenArenaEditorInSetupGUI.Button Xt;
   private PlayerOpenArenaEditorInSetupGUI.Button Xu;
   private PlayerOpenArenaEditorInSetupGUI.Button Xv;
   private PlayerOpenArenaEditorInSetupGUI.Button Xw;
   private PlayerOpenArenaEditorInSetupGUI.Button Xx;
   private PlayerOpenArenaEditorInSetupGUI.Button Xy;
   private PlayerOpenArenaEditorInSetupGUI.Button Xz;

   public ArenaEditorPage(Player var1, RemoteArena var2) {
      super(var1);
      this.Xl = var2;
      this.Xm = var2.isLocal() ? (Arena)var2.getLocal().getNative() : null;
      this.Xn = new ArenaEditorPage.CategoryRow[PlayerOpenArenaEditorInSetupGUI.ButtonCategory.values().length - (var2.getRegenerationType().isNormal() ? 0 : 2)];
   }

   @Override
   public void open(Player var1) {
      for (int var2 = 0; var2 < this.Xn.length; var2++) {
         this.Xn[var2] = new ArenaEditorPage.CategoryRow(PlayerOpenArenaEditorInSetupGUI.ButtonCategory.values()[var2]);
      }

      this.setTitle(this.Xl.getName());
      this.setHeight(2 + this.Xn.length);
      this.renderHeader();
      ItemStack var8 = ItemBuilder.of(XMaterial.BLACK_STAINED_GLASS_PANE).emptyName().build();

      for (int var3 = 0; var3 < 9; var3++) {
         this.setItem(var8, var3, 1);
      }

      for (int var9 = 2; var9 < this.getHeight(); var9++) {
         this.setItem(var8, 1, var9);
      }

      this.setItem(
         ItemBuilder.of(XMaterial.OAK_PRESSURE_PLATE).name("" + ChatColor.DARK_AQUA + ChatColor.BOLD + Message.of(Messages.SetupGUI_Category_Actions).done(this.player)).build(), 0, 2
      );
      this.setItem(
         ItemBuilder.of(XMaterial.WOODEN_AXE).name("" + ChatColor.GOLD + ChatColor.BOLD + Message.of(Messages.SetupGUI_Category_Modify).done(this.player)).hideAttributes().build(), 0, 3
      );
      if (this.Xl.getRegenerationType().isNormal()) {
         this.setItem(
            ItemBuilder.of(XMaterial.SPAWNER).name("" + ChatColor.DARK_GREEN + ChatColor.BOLD + Message.of(Messages.SetupGUI_Category_Spawners).done(this.player)).hideAttributes().build(),
            0,
            4
         );
         this.setItem(
            ItemBuilder.of(XMaterial.WHITE_WOOL).name("" + ChatColor.DARK_PURPLE + ChatColor.BOLD + Message.of(Messages.SetupGUI_Category_Teams).done(this.player)).build(), 0, 5
         );
      }

      PlayerOpenArenaEditorInSetupGUI var10 = new PlayerOpenArenaEditorInSetupGUI(this.player, this.Xl) {
         @Override
         public void setButtonIcon(PlayerOpenArenaEditorInSetupGUI.Button var1) {
            ArenaEditorPage.this.Xn[var1.getCategory().ordinal()].updateButton(var1);
         }

         @Override
         public void setButtonVisibility(PlayerOpenArenaEditorInSetupGUI.Button var1, boolean var2) {
            ArenaEditorPage.this.Xn[var1.getCategory().ordinal()].setButtonVisible(var1, var2);
         }

         @Override
         public boolean buttonExists(PlayerOpenArenaEditorInSetupGUI.Button var1) {
            return ArenaEditorPage.this.Xn[var1.getCategory().ordinal()].buttons.contains(var1);
         }
      };
      var10.addButton(
         this.Xo = var10.construct(
            MBedwars.instance,
            PlayerOpenArenaEditorInSetupGUI.ButtonCategory.ACTIONS,
            PlayerOpenArenaEditorInSetupGUI.ButtonType.ENABLE,
            ItemStackUtil.withFriendlyDescription(XMaterial.LIME_TERRACOTTA.parseItem(), Message.of(Messages.SetupGUI_Button_Enable).done(this.player), ChatColor.GRAY),
            (var1x, var2x, var3x) -> this.executeArenaCommand("setenabled", "%s", "true")
         )
      );
      var10.addButton(
         this.Xp = var10.construct(
            MBedwars.instance,
            PlayerOpenArenaEditorInSetupGUI.ButtonCategory.ACTIONS,
            PlayerOpenArenaEditorInSetupGUI.ButtonType.DISABLE,
            ItemStackUtil.withFriendlyDescription(XMaterial.RED_TERRACOTTA.parseItem(), Message.of(Messages.SetupGUI_Button_Disable).done(this.player), ChatColor.GRAY),
            (var1x, var2x, var3x) -> this.executeArenaCommand("setenabled", "%s", "false")
         )
      );
      var10.addButton(
         this.Xq = var10.construct(
            MBedwars.instance,
            PlayerOpenArenaEditorInSetupGUI.ButtonCategory.ACTIONS,
            PlayerOpenArenaEditorInSetupGUI.ButtonType.REGENERATE,
            ItemStackUtil.withFriendlyDescription(XMaterial.FURNACE.parseItem(), Message.of(Messages.SetupGUI_Button_Regenerate).done(this.player), ChatColor.GRAY),
            (var1x, var2x, var3x) -> this.executeArenaCommand("regenerate", "%s")
         )
      );
      var10.addButton(
         var10.construct(
            MBedwars.instance,
            PlayerOpenArenaEditorInSetupGUI.ButtonCategory.ACTIONS,
            PlayerOpenArenaEditorInSetupGUI.ButtonType.TELEPORT,
            ItemStackUtil.withFriendlyDescription(XMaterial.ENDER_PEARL.parseItem(), Message.of(Messages.SetupGUI_Button_Teleport).done(this.player), ChatColor.GRAY),
            (var1x, var2x, var3x) -> this.executeArenaCommand("teleport", "%s")
         )
      );
      var10.addButton(
         var10.construct(
            MBedwars.instance,
            PlayerOpenArenaEditorInSetupGUI.ButtonCategory.ACTIONS,
            PlayerOpenArenaEditorInSetupGUI.ButtonType.ENTER,
            ItemStackUtil.withFriendlyDescription(XMaterial.GUNPOWDER.parseItem(), Message.of(Messages.SetupGUI_Button_Enter).done(this.player), ChatColor.GRAY),
            (var1x, var2x, var3x) -> Service.joinManager.joinArena(CommandSenderWrapper.wrap(this.player), this.Xl, AddPlayerCause.SETUP_GUI)
         )
      );
      var10.addButton(
         this.Xr = var10.construct(
            MBedwars.instance,
            PlayerOpenArenaEditorInSetupGUI.ButtonCategory.ACTIONS,
            PlayerOpenArenaEditorInSetupGUI.ButtonType.ENTER_AS_SPECTATOR,
            ItemStackUtil.withFriendlyDescription(XMaterial.GLOWSTONE_DUST.parseItem(), Message.of(Messages.SetupGUI_Button_EnterSpectator).done(this.player), ChatColor.GRAY),
            (var1x, var2x, var3x) -> {
               if (this.Xm != null) {
                  Service.spectatorsContainer.addSpectator(this.player, this.Xm, SpectateReason.ENTER);
               } else {
                  this.Xl.addSpectator(RemoteAPI.get().getOnlinePlayer(this.player), true, var1xx -> {
                     switch (var1xx.getResult()) {
                        case SUCCESS:
                           Message.of(Messages.Connecting_Server).send(this.player);
                           break;
                        case SERVER_FULL:
                           Message.of(Messages.Server_Full).send(this.player);
                           break;
                        case ALREADY_MOVING:
                           Message.of(Messages.Try_Again_Shortly).send(this.player);
                           break;
                        default:
                           Message.of(Messages.Spectate_Fail).withPlaceholder("reason", var1xx.getResult().name()).send(this.player);
                     }
                  });
               }
            }
         )
      );
      var10.addButton(var10.constructSpliterator(MBedwars.instance, PlayerOpenArenaEditorInSetupGUI.ButtonCategory.ACTIONS));
      var10.addButton(
         var10.construct(
            MBedwars.instance,
            PlayerOpenArenaEditorInSetupGUI.ButtonCategory.ACTIONS,
            PlayerOpenArenaEditorInSetupGUI.ButtonType.DELETE,
            ItemStackUtil.withFriendlyDescription(XMaterial.BARRIER.parseItem(), Message.of(Messages.SetupGUI_Button_Delete).done(this.player), ChatColor.GRAY),
            (var1x, var2x, var3x) -> Service.setupGUIManager.openPage(new RemoveArenaPage(this.player, this.Xl, this))
         )
      );
      if (this.Xm != null) {
         var10.addButton(
            var10.construct(
               MBedwars.instance,
               PlayerOpenArenaEditorInSetupGUI.ButtonCategory.MODIFY,
               PlayerOpenArenaEditorInSetupGUI.ButtonType.CONFIGURE,
               ItemStackUtil.withFriendlyDescription(XMaterial.CRAFTING_TABLE.parseItem(), Message.of(Messages.SetupGUI_Button_Configure).done(this.player), ChatColor.GRAY),
               (var1x, var2x, var3x) -> {
                  if (this.Xl.getStatus() != ArenaStatus.STOPPED) {
                     Message.of(Messages.Arena_HasToBeStopped).withPlaceholder("arena", this.Xl.getName()).withPlaceholder("command", "/bw arena setenabled " + this.Xl.getName() + " false").send(this.player);
                  } else {
                     Service.setupGUIManager.openConfigurePage(this.player, this.Xm, this, false);
                  }
               }
            )
         );
         var10.addButton(
            this.Xx = var10.construct(
               MBedwars.instance,
               PlayerOpenArenaEditorInSetupGUI.ButtonCategory.MODIFY,
               PlayerOpenArenaEditorInSetupGUI.ButtonType.PROPERTIES,
               ItemStackUtil.withFriendlyDescription(XMaterial.BOOK.parseItem(), Message.of(Messages.SetupGUI_Button_Properties).done(this.player), ChatColor.GRAY),
               (var1x, var2x, var3x) -> Service.setupGUIManager.openPage(ArenaEditorPropertiesSubPage.create(this.player, this.Xm, this))
            )
         );
         var10.addButton(
            var10.construct(
               MBedwars.instance,
               PlayerOpenArenaEditorInSetupGUI.ButtonCategory.MODIFY,
               PlayerOpenArenaEditorInSetupGUI.ButtonType.SET_LOBBY,
               ItemStackUtil.withFriendlyDescription(MItemStack.create(MMaterial.BIRCH_DOOR_ITEM), Message.of(Messages.SetupGUI_Button_SetLobby).done(this.player), ChatColor.GRAY),
               (var1x, var2x, var3x) -> this.executeArenaCommand("setlobby", "%s")
            )
         );
         var10.addButton(
            this.Xt = var10.construct(
               MBedwars.instance,
               PlayerOpenArenaEditorInSetupGUI.ButtonCategory.MODIFY,
               PlayerOpenArenaEditorInSetupGUI.ButtonType.SET_SPECTATOR_SPAWN,
               ItemStackUtil.withFriendlyDescription(MItemStack.create(MMaterial.DARK_OAK_DOOR_ITEM), Message.of(Messages.SetupGUI_Button_SetSpectatorSpawn).done(this.player), ChatColor.GRAY),
               (var1x, var2x, var3x) -> this.executeArenaCommand("setspectatorspawn", "%s")
            )
         );
      }

      var10.addButton(
         this.Xs = var10.construct(
            MBedwars.instance,
            PlayerOpenArenaEditorInSetupGUI.ButtonCategory.MODIFY,
            PlayerOpenArenaEditorInSetupGUI.ButtonType.SAVE_BLOCKS,
            ItemStackUtil.withFriendlyDescription(XMaterial.HOPPER.parseItem(), Message.of(Messages.SetupGUI_Button_SaveBlocks).done(this.player), ChatColor.GRAY),
            (var1x, var2x, var3x) -> this.executeArenaCommand("saveblocks", "%s")
         )
      );
      if (this.Xm != null) {
         var10.addButton(
            this.Xu = var10.construct(
               MBedwars.instance,
               PlayerOpenArenaEditorInSetupGUI.ButtonCategory.MODIFY,
               PlayerOpenArenaEditorInSetupGUI.ButtonType.SET_GAME_WORLD,
               ItemStackUtil.withFriendlyDescription(XMaterial.GRASS_BLOCK.parseItem(), Message.of(Messages.SetupGUI_Button_SetGameWorld).done(this.player), ChatColor.GRAY),
               (var1x, var2x, var3x) -> this.executeArenaCommand("setgameworld", "%s")
            )
         );
         var10.addButton(
            this.Xv = var10.construct(
               MBedwars.instance,
               PlayerOpenArenaEditorInSetupGUI.ButtonCategory.MODIFY,
               PlayerOpenArenaEditorInSetupGUI.ButtonType.SET_REGION_CORNERS,
               ItemStackUtil.withFriendlyDescription(XMaterial.WOODEN_AXE.parseItem(), Message.of(Messages.SetupGUI_Button_ModifyRegionCorners).done(this.player), ChatColor.GRAY),
               (var2x, var3x, var4x) -> {
                  Location var5 = this.player.getLocation();
                  RegionEditPlayer var6x = ((RegionEdit)Service.hookManager.getHook(RegionEdit.class)).getPlayerSelection(var1);
                  if (var3x) {
                     var6x.setPos1(var5);
                  } else {
                     var6x.setPos2(var5);
                  }

                  Message.of(Messages.WorldEdit_Changed)
                     .withPlaceholder("id", var3x ? "1" : "2")
                     .withPlaceholder("x", "" + var5.getBlockX())
                     .withPlaceholder("y", "" + var5.getBlockY())
                     .withPlaceholder("z", "" + var5.getBlockZ())
                     .send(this.player);
                  Message.of(Messages.SetupGUI_Button_ModifyRegionCorners_Reminder_Save).send(this.player);
               }
            )
         );
         var10.addButton(
            this.Xw = var10.construct(
               MBedwars.instance,
               PlayerOpenArenaEditorInSetupGUI.ButtonCategory.MODIFY,
               PlayerOpenArenaEditorInSetupGUI.ButtonType.SET_REGION_CORNERS,
               ItemStackUtil.withFriendlyDescription(
                  XMaterial.LEVER.parseItem(),
                  Message.of(Messages.SetupGUI_Button_SaveRegionCorners).withPlaceholder("tool", ((RegionEdit)Service.hookManager.getHook(RegionEdit.class)).hasWorldEdit() ? "WorldEdit" : "/bw tools getposaxe").done(this.player),
                  ChatColor.GRAY
               ),
               (var1x, var2x, var3x) -> this.executeArenaCommand("setcorners", "%s")
            )
         );
      }

      if (this.Xl.getRegenerationType().isNormal()) {
         AtomicReference var4 = new AtomicReference();
         if (this.Xm != null) {
            var4.set(
               var10.construct(
                  MBedwars.instance,
                  PlayerOpenArenaEditorInSetupGUI.ButtonCategory.SPAWNERS,
                  PlayerOpenArenaEditorInSetupGUI.ButtonType.REMOVE_ALL_SPAWNERS,
                  ItemBuilder.of(XMaterial.BARRIER).name(Message.of(Messages.SetupGUI_Button_RemoveAllSpawners).done(this.player)).build(),
                  (var2x, var3x, var4x) -> this.requestConfirmation((PlayerOpenArenaEditorInSetupGUI.Button)var4.get(), () -> this.executeArenaCommand("spawner removeall", "%s"))
               )
            );
            var10.addButton((PlayerOpenArenaEditorInSetupGUI.Button)var4.get());
            var10.addButton(
               this.Xy = var10.construct(
                  MBedwars.instance,
                  PlayerOpenArenaEditorInSetupGUI.ButtonCategory.SPAWNERS,
                  PlayerOpenArenaEditorInSetupGUI.ButtonType.SHOW_SPAWNERS,
                  ItemStackUtil.withFriendlyDescription(XMaterial.ENDER_EYE.parseItem(), Message.of(Messages.SetupGUI_Button_DisplaySpawners).done(this.player), ChatColor.GRAY),
                  (var1x, var2x, var3x) -> this.executeArenaCommand("spawner display", "%s")
               )
            );
            var10.addButton(
               this.Xz = var10.construct(
                  MBedwars.instance,
                  PlayerOpenArenaEditorInSetupGUI.ButtonCategory.SPAWNERS,
                  PlayerOpenArenaEditorInSetupGUI.ButtonType.HIDE_SPAWNERS,
                  ItemStackUtil.withFriendlyDescription(XMaterial.MAGMA_CREAM.parseItem(), Message.of(Messages.SetupGUI_Button_UndisplaySpawners).done(this.player), ChatColor.GRAY),
                  (var1x, var2x, var3x) -> this.executeArenaCommand("spawner display", "%s")
               )
            );
            var10.addButton(var10.constructSpliterator(MBedwars.instance, PlayerOpenArenaEditorInSetupGUI.ButtonCategory.SPAWNERS));
         }

         for (DropType var6 : Registry.DROP_TYPE.getValues()) {
            var10.addButton(
               var10.construct(
                  MBedwars.instance,
                  PlayerOpenArenaEditorInSetupGUI.ButtonCategory.SPAWNERS,
                  PlayerOpenArenaEditorInSetupGUI.ButtonType.SPAWNER,
                  ItemBuilder.of(var6.getIcon()).name(ChatColor.stripColor(var6.getName(this.player))).build(),
                  (var2x, var3x, var4x) -> {
                     if (this.Xm == null) {
                        Message.of(Messages.RemoteArena_UnsupportedOperation).send(this.player);
                     } else {
                        Service.setupGUIManager.openPage(new ArenaEditorSpawnerSubPage(this.player, this.Xm, this, var6));
                     }
                  }
               )
            );
         }

         if (this.Xm != null) {
            var10.addButton(
               var10.construct(
                  MBedwars.instance,
                  PlayerOpenArenaEditorInSetupGUI.ButtonCategory.TEAMS,
                  PlayerOpenArenaEditorInSetupGUI.ButtonType.GET_ALL_TEAM_BEDS,
                  ItemBuilder.of(MaterialUtil.toItemMaterial(ConfigValue.bed_block.getMaterial())).dye(DyeColor.WHITE).name(Message.of(Messages.SetupGUI_Button_GetAllBeds).done(this.player)).build(),
                  (var1x, var2x, var3x) -> this.executeArenaCommand("team getallbeds", "%s")
               )
            );
            var10.addButton(var10.constructSpliterator(MBedwars.instance, PlayerOpenArenaEditorInSetupGUI.ButtonCategory.TEAMS));
         }

         for (Team var14 : this.Xl.getEnabledTeams()) {
            var10.addButton(
               var10.construct(
                  MBedwars.instance,
                  PlayerOpenArenaEditorInSetupGUI.ButtonCategory.TEAMS,
                  PlayerOpenArenaEditorInSetupGUI.ButtonType.TEAM,
                  MaterialDyeGroup.WOOL.createBuilder(var14.getDyeColor()).name(var14.getDisplayName(this.player)).build(),
                  (var2x, var3x, var4x) -> {
                     if (this.Xm == null) {
                        Message.of(Messages.RemoteArena_UnsupportedOperation).send(this.player);
                     } else {
                        Service.setupGUIManager.openPage(new ArenaEditorTeamSubPage(this.player, this.Xm, this, var14));
                     }
                  }
               )
            );
         }
      }

      this.updateButtonVisibility();
      Bukkit.getPluginManager().callEvent(var10);

      for (ArenaEditorPage.CategoryRow var7 : this.Xn) {
         var7.setButtons(var10.getButtons(var7.category));
         var7.draw();
      }

      if (!this.Xl.isLocal()) {
         this.Xl.syncProperties(new Property[]{Property.ISSUES});
      }

      super.open(var1);
   }

   @Override
   public void onArenaRemove(RemoteArena var1) {
      if (var1 == this.Xl) {
         Service.setupGUIManager.openPage(new MainPage(this.player));
      }
   }

   @Override
   public void onArenaUpdate(RemoteArena var1, de.marcely.bedwars.event.ArenaUpdateListener.UpdateType var2) {
      if (var1 == this.Xl) {
         if (var2 == de.marcely.bedwars.event.ArenaUpdateListener.UpdateType.REMOVE
            || var2 == de.marcely.bedwars.event.ArenaUpdateListener.UpdateType.STATUS && MBedwars.getState() == PluginState.DISABLING) {
            this.closeAll();
            return;
         }

         if (var2 == de.marcely.bedwars.event.ArenaUpdateListener.UpdateType.TEAMS_CHANGE) {
            Service.setupGUIManager.openPage(new ArenaEditorPage(this.player, this.Xl));
            return;
         }

         this.updateButtonVisibility();
         this.renderHeader();
      }
   }

   @Override
   public boolean isValid() {
      return this.Xl.exists();
   }

   @Override
   public void onClose(Player var1) {
      super.onClose(var1);
      Bukkit.getPluginManager().callEvent(new PlayerCloseArenaEditorInSetupGUI(this.player, this.Xl));
   }

   private void updateButtonVisibility() {
      this.Xo.setVisible(this.Xl.getStatus() == ArenaStatus.STOPPED);
      this.Xp.setVisible(this.Xl.getStatus() != ArenaStatus.STOPPED);
      this.Xq.setVisible(this.Xl.getRegenerationType().isNormal());
      this.Xs.setVisible(this.Xl.getRegenerationType().isNormal());
      if (this.Xm != null) {
         this.Xr.setVisible(this.Xl.getRegenerationType().isNormal());
         this.Xt.setVisible(this.Xl.getRegenerationType().isNormal());
         this.Xx.setVisible(this.Xl.getRegenerationType().isNormal());
         this.Xu.setVisible(this.Xl.getRegenerationType() == RegenerationType.WORLD);
         this.Xv.setVisible(this.Xl.getRegenerationType() == RegenerationType.REGION);
         this.Xw.setVisible(this.Xl.getRegenerationType() == RegenerationType.REGION);
         if (this.Xl.getRegenerationType().isNormal()) {
            this.Xy.setVisible(!this.Xm.isSpawnersVisible());
            this.Xz.setVisible(this.Xm.isSpawnersVisible());
         }
      }
   }

   private void renderHeader() {
      ItemStack var1 = ItemBuilder.of(XMaterial.GRAY_STAINED_GLASS_PANE).emptyName().build();

      for (int var2 = 0; var2 < 9; var2++) {
         this.setItem(var1, var2, 0);
      }

      this.setItem(ItemBuilder.of(XMaterial.ARROW).name(ChatColor.WHITE + Message.of(Messages.SetupGUI_GoBack).done(this.player)).build(), 0, 0, (var1x, var2x, var3x) -> {
         Sounds.SETUPGUI_CLICK_PREVIOUS.play(this.player);
         Service.setupGUIManager.openPage(new MainPage(this.player));
      });
      this.setItem(this.buildArenaIcon(this.Xl), 4, 0);
      byte var10 = 2;
      ArrayList<ItemStack> var3 = new ArrayList<>(2);
      int var4 = 8;
      boolean var5 = false;
      Set<Issue> var6 = this.Xl.getIssues(this.player);
      if (!var6.isEmpty()) {
         ItemBuilder var7 = ItemBuilder.of(XMaterial.RED_WOOL).name(Message.of(Messages.FixProblemsBeforeEnabled).done(this.player));

         for (Issue var9 : var6) {
            if (var9.getDetail() == null) {
               var7.addLore(ChatColor.GRAY + "- " + ChatColor.RED + var9.getMessage());
            } else {
               var7.addLore(ChatColor.GRAY + "- " + ChatColor.RED + var9.getMessage() + ChatColor.DARK_RED + " (" + var9.getDetail() + ")");
            }
         }

         var3.add(var7.build());
      }

      if (this.Xm == null) {
         ItemStack var11 = SkullTexture.GLOBE
            .createItemBuilder()
            .friendlyDescription(Message.of(Messages.SetupGUI_RemoteArena_Info).withPlaceholder("server", this.Xl.getRemoteServer().getBungeeChannelName()).done(this.player), ChatColor.GRAY)
            .build();
         var3.add(var11);
      }

      for (ItemStack var14 : var3) {
         this.setItem(var14, var4--, 0);
      }

      for (int var13 = var3.size(); var13 < 2; var13++) {
         this.setItem(this.getItem(1, 0), var4--, 0);
      }
   }

   private void executeArenaCommand(String var1, String... var2) {
      this.runArenaCommand(this.Xl.getName(), var1, var2);
   }

   public final class CategoryRow {
      private final PlayerOpenArenaEditorInSetupGUI.ButtonCategory category;
      private final ScrollableItems scrollableItems;
      private List<PlayerOpenArenaEditorInSetupGUI.Button> buttons;
      private List<PlayerOpenArenaEditorInSetupGUI.Button> visibleButtons;
      private BukkitTask redrawTask;

      public CategoryRow(PlayerOpenArenaEditorInSetupGUI.ButtonCategory var2) {
         this.category = var2;
         this.buttons = Collections.emptyList();
         this.visibleButtons = Collections.emptyList();
         this.scrollableItems = new ScrollableItems(ArenaEditorPage.this, 2, 8, this.getY(), this.getY());
         this.scrollableItems.setDefaultPageChangeItems(ArenaEditorPage.this.player);
      }

      public void setButtons(List<PlayerOpenArenaEditorInSetupGUI.Button> var1) {
         this.buttons = new ArrayList<>(var1);
         this.visibleButtons = var1.stream().filter(PlayerOpenArenaEditorInSetupGUI.Button::isVisible).collect(Collectors.toList());
         this.scrollableItems.setItems(this.visibleButtons.stream().map(this::buildButtonItem).collect(Collectors.toList()));
      }

      public void setButtonVisible(PlayerOpenArenaEditorInSetupGUI.Button var1, boolean var2) {
         if (var2) {
            int var3 = this.buttons.indexOf(var1);
            if (var3 == -1) {
               return;
            }

            int var4 = var3;

            while (--var4 >= 0) {
               PlayerOpenArenaEditorInSetupGUI.Button var5 = this.buttons.get(var4);
               if (var5.isVisible()) {
                  var4 = this.buttons.indexOf(var5) + 1;
                  break;
               }
            }

            var4 = Math.max(0, var4);
            this.visibleButtons.add(var4, var1);
            this.scrollableItems.getItems().add(var4, this.buildButtonItem(var1));
            this.draw();
         } else {
            int var6 = this.visibleButtons.indexOf(var1);
            if (var6 == -1) {
               return;
            }

            this.visibleButtons.remove(var6);
            this.scrollableItems.getItems().remove(var6);
            this.draw();
         }
      }

      public void draw() {
         if (this.redrawTask == null) {
            this.redrawTask = Bukkit.getScheduler().runTaskLater(MBedwars.instance, () -> {
               this.redrawTask = null;
               this.redrawNow();
            }, 1L);
         }
      }

      private void redrawNow() {
         if (!ArenaEditorPage.this.getPlayers().isEmpty()) {
            this.scrollableItems.draw();
         }
      }

      private GUIItem buildButtonItem(PlayerOpenArenaEditorInSetupGUI.Button var1) {
         ChatColor var2 = null;
         switch (this.category) {
            case ACTIONS:
               var2 = ChatColor.AQUA;
               break;
            case MODIFY:
               var2 = ChatColor.YELLOW;
               break;
            case SPAWNERS:
               var2 = ChatColor.GREEN;
               break;
            case TEAMS:
               var2 = ChatColor.LIGHT_PURPLE;
         }

         ItemBuilder var3;
         if (var1.getIcon() != null) {
            var3 = ItemBuilder.of(var1.getIcon()).hideAttributes();
            var3.name(var2 + var3.name());
         } else {
            var3 = ItemBuilder.of(XMaterial.LIGHT_GRAY_STAINED_GLASS_PANE).emptyName();
         }

         return new GUIItem(var3.build(), (var1x, var2x, var3x) -> {
            Sounds.SETUPGUI_CLICK_PRIMARY.play(var1x);
            var1.getListener().onClick(var1x, var2x, var3x);
         });
      }

      public void updateButton(PlayerOpenArenaEditorInSetupGUI.Button var1) {
         if (var1.isVisible()) {
            int var2 = this.visibleButtons.indexOf(var1);
            if (var2 != -1) {
               this.scrollableItems.getItems().set(var2, this.buildButtonItem(var1));
               this.draw();
            }
         }
      }

      private int getY() {
         return 2 + this.category.ordinal();
      }
   }
}
