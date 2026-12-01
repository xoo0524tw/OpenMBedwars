package de.marcely.bedwars.gui.item;

import de.marcely.bedwars.api.arena.Team;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.ItemBuilder;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import de.marcely.bedwars.arena.Arena;
import de.marcely.bedwars.arena.spectator.LobbyItem;
import de.marcely.bedwars.compat.BukkitUtil;
import de.marcely.bedwars.config.ConfigValue;
import de.marcely.bedwars.core.Registry;

public final class LobbyHotbarHandler {
   private final Arena arena;
   private final List<LobbyItem> items = new ArrayList<>();
   private final List<LobbyHotbarHandler.PlayerSession> sessions = new ArrayList<>();

   public LobbyHotbarHandler(Arena var1) {
      this.arena = var1;
   }

   public void addPlayer(Player var1) {
      if (this.sessions.isEmpty()) {
         this.items.clear();

         for (Collection var3 : Registry.LOBBY_ITEMS_BY_SLOT.getValues()) {
            this.items.addAll(var3);
         }
      }

      LobbyHotbarHandler.PlayerSession var6 = new LobbyHotbarHandler.PlayerSession();
      var6.player = var1;
      var6.visibleItems = new boolean[this.items.size()];
      var6.up = null;
      this.sessions.add(var6);
      PlayerInventory var7 = var1.getInventory();

      for (int var4 = 0; var4 < this.items.size(); var4++) {
         LobbyItem var5 = this.items.get(var4);
         if (this.isItemVisible(var5, var6)) {
            var6.visibleItems[var4] = true;
            var7.setItem(var5.getSlot(), this.buildItem(var5, var6));
         }
      }
   }

   public void removePlayer(Player var1) {
      LobbyHotbarHandler.PlayerSession var2 = this.getSession(var1);
      if (var2 != null) {
         this.sessions.remove(var2);
      }
   }

   public void clear() {
      this.sessions.clear();
   }

   public Iterable<Player> getPlayers() {
      return this.sessions.stream().map(var0 -> var0.player)::iterator;
   }

   public void tick() {
      for (LobbyHotbarHandler.PlayerSession var2 : this.sessions) {
         Team var3 = this.arena.getPlayersHandler().getTeam(var2.player);
         PlayerInventory var4 = var2.player.getInventory();
         boolean var5 = var2.dirty || var2.up != var3;
         var2.up = var3;
         var2.dirty = false;
         if (var5 && ConfigValue.lobby_team_onchange_wearcloth_enabled) {
            if (var3 != null) {
               for (ItemStack var16 : ConfigValue.lobby_team_onchange_wearcloth_materials) {
                  var16 = ItemBuilder.of(var16).dye(var3).build();
                  BukkitUtil.equipArmor(var4, var16, true);
               }
            } else {
               for (ItemStack var7 : ConfigValue.lobby_team_onchange_wearcloth_materials) {
                  BukkitUtil.clearArmorSlot(var4, var7);
               }
            }
         }

         for (int var15 = 0; var15 < this.items.size(); var15++) {
            LobbyItem var18 = this.items.get(var15);
            boolean var8 = this.isItemVisible(var18, var2);
            LobbyItem var9 = var18;
            if (var5 || var8 != var2.visibleItems[var15]) {
               var2.visibleItems[var15] = var8;
               if (!var8) {
                  Collection<LobbyItem> var10 = (Collection<LobbyItem>)Registry.LOBBY_ITEMS_BY_SLOT.get(var18.getSlot()).orElse(null);
                  if (var10 != null) {
                     for (LobbyItem var12 : var10) {
                        int var13 = this.items.indexOf(var12);
                        if (var13 != -1 && var2.visibleItems[var13]) {
                           var18 = var12;
                           break;
                        }
                     }
                  }
               }

               if (!var8 && var9 == var18) {
                  var4.setItem(var18.getSlot(), null);
               } else {
                  var4.setItem(var18.getSlot(), this.buildItem(var18, var2));
               }
            }
         }
      }
   }

   public boolean markDirty(Player var1) {
      LobbyHotbarHandler.PlayerSession var2 = this.getSession(var1);
      if (var2 == null) {
         return false;
      }

      var2.dirty = true;
      return true;
   }

   @Nullable
   private LobbyHotbarHandler.PlayerSession getSession(Player var1) {
      for (LobbyHotbarHandler.PlayerSession var3 : this.sessions) {
         if (var3.player == var1) {
            return var3;
         }
      }

      return null;
   }

   private boolean isItemVisible(LobbyItem var1, LobbyHotbarHandler.PlayerSession var2) {
      if (var1 == null) {
         return false;
      }

      try {
         return var1.getHandler() == null || var1.getHandler().isVisible(var2.player, this.arena.getApiArena(), var1);
      } catch (Throwable var4) {
         var4.printStackTrace();
         return false;
      }
   }

   private ItemStack buildItem(LobbyItem var1, LobbyHotbarHandler.PlayerSession var2) {
      ItemBuilder var3 = ItemBuilder.of(var1.getItem()).cloned().name(ChatColor.WHITE + var1.getName(var2.player));
      if (var2.up != null) {
         var3.dye(var2.up);
      }

      return var3.build();
   }

   public static final class PlayerSession {
      public Player player;
      public boolean[] visibleItems;
      public Team up;
      public boolean dirty;

      private PlayerSession() {
      }
   }
}
