package de.marcely.bedwars.api.event.player;

import de.marcely.bedwars.api.arena.Arena;
import de.marcely.bedwars.api.event.arena.ArenaEvent;
import de.marcely.bedwars.api.remote.RemoteArena;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.Validate;
import de.marcely.bedwars.tools.gui.ClickListener;
import de.marcely.bedwars.tools.gui.ClickListener.Silent;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import lombok.Generated;
import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.HandlerList;
import org.bukkit.event.player.PlayerEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;

public abstract class PlayerOpenArenaEditorInSetupGUI extends PlayerEvent implements ArenaEvent, Cancellable {
   private static final HandlerList HANDLERS = new HandlerList();
   private final RemoteArena arena;
   private List<PlayerOpenArenaEditorInSetupGUI.Button>[] buttons;
   private boolean cancelled = false;

   public PlayerOpenArenaEditorInSetupGUI(Player var1, RemoteArena var2) {
      super(var1);
      this.arena = var2;
      this.buttons = new List[PlayerOpenArenaEditorInSetupGUI.ButtonCategory.values().length];

      for (int var3 = 0; var3 < this.buttons.length; var3++) {
         this.buttons[var3] = new PlayerOpenArenaEditorInSetupGUI.ButtonsList(PlayerOpenArenaEditorInSetupGUI.ButtonCategory.values()[var3]);
      }
   }

   protected abstract void setButtonIcon(PlayerOpenArenaEditorInSetupGUI.Button var1);

   protected abstract void setButtonVisibility(PlayerOpenArenaEditorInSetupGUI.Button var1, boolean var2);

   protected abstract boolean buttonExists(PlayerOpenArenaEditorInSetupGUI.Button var1);

   @Nullable
   public Arena getArena() {
      return this.arena.getLocal();
   }

   public RemoteArena getRemoteArena() {
      return this.arena;
   }

   public List<PlayerOpenArenaEditorInSetupGUI.Button> getButtons(PlayerOpenArenaEditorInSetupGUI.ButtonCategory var1) {
      Validate.notNull(var1, "category");
      return this.buttons[var1.ordinal()];
   }

   public void addButton(PlayerOpenArenaEditorInSetupGUI.Button var1) {
      if (var1.getCategory().ordinal() < PlayerOpenArenaEditorInSetupGUI.ButtonCategory.SPAWNERS.ordinal() || this.arena.getRegenerationType().isNormal()) {
         this.buttons[var1.getCategory().ordinal()].add(var1);
      }
   }

   public PlayerOpenArenaEditorInSetupGUI.Button construct(
      Plugin var1, PlayerOpenArenaEditorInSetupGUI.ButtonCategory var2, PlayerOpenArenaEditorInSetupGUI.ButtonType var3, ItemStack var4, ClickListener var5
   ) {
      Validate.notNull(var1, "plugin");
      Validate.notNull(var2, "category");
      Validate.notNull(var3, "type");
      Validate.notNull(var4, "icon");
      Validate.notNull(var5, "listener");
      return new PlayerOpenArenaEditorInSetupGUI.Button(var1, var2, var3, var4, var5);
   }

   public PlayerOpenArenaEditorInSetupGUI.Button constructSpliterator(Plugin var1, PlayerOpenArenaEditorInSetupGUI.ButtonCategory var2) {
      Validate.notNull(var1, "plugin");
      Validate.notNull(var2, "category");
      return new PlayerOpenArenaEditorInSetupGUI.Button(var1, var2, PlayerOpenArenaEditorInSetupGUI.ButtonType.SPLITERATOR, null, Silent.INSTANCE);
   }

   private boolean exists(PlayerOpenArenaEditorInSetupGUI.Button var1) {
      for (List var5 : this.buttons) {
         if (var5.contains(var1)) {
            return true;
         }
      }

      return false;
   }

   public HandlerList getHandlers() {
      return HANDLERS;
   }

   public static HandlerList getHandlerList() {
      return HANDLERS;
   }

   @Generated
   public boolean isCancelled() {
      return this.cancelled;
   }

   @Generated
   public void setCancelled(boolean var1) {
      this.cancelled = var1;
   }

   public class Button {
      private final Plugin plugin;
      private final PlayerOpenArenaEditorInSetupGUI.ButtonCategory category;
      private final PlayerOpenArenaEditorInSetupGUI.ButtonType type;
      private final ClickListener listener;
      private ItemStack icon;
      private boolean visible = true;

      private Button(
         Plugin var2, PlayerOpenArenaEditorInSetupGUI.ButtonCategory var3, PlayerOpenArenaEditorInSetupGUI.ButtonType var4, ItemStack var5, ClickListener var6
      ) {
         this.plugin = var2;
         this.category = var3;
         this.type = var4;
         this.icon = var5;
         this.listener = var6;
      }

      public Plugin getPlugin() {
         return this.plugin;
      }

      public PlayerOpenArenaEditorInSetupGUI.ButtonCategory getCategory() {
         return this.category;
      }

      public PlayerOpenArenaEditorInSetupGUI.ButtonType getType() {
         return this.type;
      }

      @Nullable
      public ClickListener getListener() {
         return this.listener;
      }

      @Nullable
      public ItemStack getIcon() {
         return this.icon != null ? this.icon.clone() : null;
      }

      public void setIcon(@Nullable ItemStack var1) {
         this.icon = var1 != null ? var1.clone() : null;
         PlayerOpenArenaEditorInSetupGUI.this.setButtonIcon(this);
      }

      public boolean isVisible() {
         return this.visible;
      }

      public void setVisible(boolean var1) {
         if (this.visible != var1) {
            this.visible = var1;
            PlayerOpenArenaEditorInSetupGUI.this.setButtonVisibility(this, var1);
         }
      }

      public boolean exists() {
         return PlayerOpenArenaEditorInSetupGUI.this.buttonExists(this);
      }

      public PlayerOpenArenaEditorInSetupGUI getEvent() {
         return PlayerOpenArenaEditorInSetupGUI.this;
      }
   }

   public enum ButtonCategory {
      ACTIONS,
      MODIFY,
      SPAWNERS,
      TEAMS;
   }

   public enum ButtonType {
      ENABLE,
      DISABLE,
      REGENERATE,
      TELEPORT,
      ENTER,
      ENTER_AS_SPECTATOR,
      DISPLAY_INFO,
      DELETE,
      CONFIGURE,
      SET_LOBBY,
      SET_SPECTATOR_SPAWN,
      SET_GAME_WORLD,
      SET_REGION_CORNERS,
      SAVE_REGION_CORNERS,
      SAVE_BLOCKS,
      PROPERTIES,
      RENAME,
      REMOVE_ALL_SPAWNERS,
      SHOW_SPAWNERS,
      HIDE_SPAWNERS,
      SPAWNER,
      GET_ALL_TEAM_BEDS,
      TEAM,
      SPLITERATOR,
      CUSTOM;
   }

   final class ButtonsList extends ArrayList<PlayerOpenArenaEditorInSetupGUI.Button> {
      private static final long serialVersionUID = 1L;
      private final PlayerOpenArenaEditorInSetupGUI.ButtonCategory category;

      private ButtonsList(PlayerOpenArenaEditorInSetupGUI.ButtonCategory var2) {
         this.category = var2;
      }

      public boolean add(PlayerOpenArenaEditorInSetupGUI.Button var1) {
         this.check(var1);
         return super.add(var1);
      }

      public void add(int var1, PlayerOpenArenaEditorInSetupGUI.Button var2) {
         this.check(var2);
         super.add(var1, var2);
      }

      @Override
      public boolean addAll(Collection<? extends PlayerOpenArenaEditorInSetupGUI.Button> var1) {
         for (PlayerOpenArenaEditorInSetupGUI.Button var3 : var1) {
            this.add(var3);
         }

         return true;
      }

      @Override
      public boolean addAll(int var1, Collection<? extends PlayerOpenArenaEditorInSetupGUI.Button> var2) {
         throw new UnsupportedOperationException();
      }

      public PlayerOpenArenaEditorInSetupGUI.Button set(int var1, PlayerOpenArenaEditorInSetupGUI.Button var2) {
         this.check(var2);
         return super.set(var1, var2);
      }

      private void check(PlayerOpenArenaEditorInSetupGUI.Button var1) {
         Validate.notNull(var1, "button");
         Validate.isTrue(var1.getEvent() == PlayerOpenArenaEditorInSetupGUI.this, "Button was initiated in an other event");
         Validate.isTrue(!PlayerOpenArenaEditorInSetupGUI.this.exists(var1), "Button was already been added");
         Validate.isTrue(this.category == var1.getCategory(), "Button was added to an category to which it does not correspond");
      }
   }
}
