package de.marcely.bedwars.shop.upgrade;

import de.marcely.bedwars.util.collection.WeakMetadataStore.Key;
import de.marcely.bedwars.api.arena.Team;
import de.marcely.bedwars.api.event.player.PlayerOpenArenaChestEvent.ChestType;
import de.marcely.bedwars.api.game.upgrade.TeamEnchantment;
import de.marcely.bedwars.api.game.upgrade.TeamEnchantment.Target;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.ItemBuilder;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.stream.Collectors;
import lombok.Generated;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import de.marcely.bedwars.arena.Arena;
import de.marcely.bedwars.arena.handler.ArenaPlayersHandler;
import de.marcely.bedwars.arena.handler.ArenaTeamsHandler;
import de.marcely.bedwars.arena.stats.PlayerRecord;
import de.marcely.bedwars.compat.BukkitUtil;
import de.marcely.bedwars.compat.material.MaterialTag;
import de.marcely.bedwars.core.Service;
import de.marcely.bedwars.shop.AbstractItemShopProduct;

public final class ActiveTeamEnchantments {
   private final Team team;
   private final ArenaTeamsHandler teamsHandler;
   private final ArenaPlayersHandler playersHandler;
   private final List<TeamEnchantment> enchantments = new ArrayList<>();
   private final ActiveTeamEnchantments.EnchantmentIndex enchantmentIndex = new ActiveTeamEnchantments.EnchantmentIndex();

   public ActiveTeamEnchantments(Team var1, ArenaTeamsHandler var2) {
      this.team = var1;
      this.teamsHandler = var2;
      this.playersHandler = var2.getArena().getPlayersHandler();
   }

   @Nullable
   public Collection<TeamEnchantment> getApplicableEnchantments(ItemStack var1) {
      return this.enchantments.isEmpty() ? null : this.enchantmentIndex.getApplicable(var1);
   }

   public void addEnchantment(TeamEnchantment var1) {
      if (!this.enchantments.contains(var1)) {
         Collection var2 = this.enchantments
            .stream()
            .filter(var1x -> var1x.getEnchantment() == var1.getEnchantment())
            .filter(var1x -> var1x.getTargetId().equals(var1.getTargetId()))
            .collect(Collectors.toList());
         if (!var2.isEmpty()) {
            this.enchantments.removeAll(var2);
         }

         this.enchantments.add(var1);
         this.enchantmentIndex.updateIndex(var1, var2);

         for (Player var4 : this.getTeamPlayers()) {
            for (ItemStack var8 : BukkitUtil.getAllPlayerItems(var4)) {
               applyEnchantmentToItem(var8, var1);
            }
         }

         this.markContainersDirty();
      }
   }

   public boolean removeEnchantment(TeamEnchantment var1) {
      if (!this.enchantments.remove(var1)) {
         return false;
      }

      this.enchantmentIndex.rebuildIndex();

      for (Player var3 : this.getTeamPlayers()) {
         for (ItemStack var7 : BukkitUtil.getAllPlayerItems(var3)) {
            if (var7 != null && var7.getType() != Material.AIR && var1.isApplicable(var7)) {
               ItemMeta var8 = var7.getItemMeta();
               if (var8 != null) {
                  Map var9 = AbstractItemShopProduct.readUpgradeEnchantsNbt(var8);
                  if (var9 != null && var9.containsKey(var1.getEnchantment())) {
                     var8.removeEnchant(var1.getEnchantment());
                     var7.setItemMeta(var8);
                  }
               }
            }
         }
      }

      this.markContainersDirty();
      return true;
   }

   public void applyToInventory(Inventory var1) {
      if (Service.weakMetadataStore.addMarker(var1, de.marcely.bedwars.util.collection.WeakMetadataStore.Marker.TEAM_ENCHANTS_APPLIED)) {
         for (ItemStack var5 : var1.getContents()) {
            this.applyToItem(var5);
         }
      }
   }

   private void markContainersDirty() {
      Arena var1 = this.teamsHandler.getArena();
      Inventory var2 = this.teamsHandler.getTeamChestOrNull(this.team);
      if (var2 != null) {
         Service.weakMetadataStore.removeMarker(var2, de.marcely.bedwars.util.collection.WeakMetadataStore.Marker.TEAM_ENCHANTS_APPLIED);
      }

      for (Player var3 : this.getTeamPlayers()) {
         PlayerRecord var4 = this.playersHandler.getRecord(var3);
         Inventory var5 = var4.getPrivateInventoryOrNull();
         if (var5 != null) {
            Service.weakMetadataStore.removeMarker(var5, de.marcely.bedwars.util.collection.WeakMetadataStore.Marker.TEAM_ENCHANTS_APPLIED);
         }

         Location var8 = (Location)Service.weakMetadataStore.get(var3, Key.OPEN_CUSTOM_CHEST);
         if (var8 != null) {
            ChestType var6 = var1.getChestType(var8.getBlock());
            if (var6 != null && var6 != ChestType.VANILLA) {
               this.applyToInventory((Inventory)var1.resolveChestInventory(var8.getBlock(), var6, var3).get());
            }
         }
      }
   }

   private List<Player> getTeamPlayers() {
      return this.playersHandler.getPlayersInTeam(this.team);
   }

   public void applyToBuilder(ItemStack var1, ItemBuilder var2) {
      if (!var2.isMetaless()) {
         Collection<TeamEnchantment> var3 = this.enchantmentIndex.getApplicable(var1);
         if (var3 != null) {
            for (TeamEnchantment var5 : var3) {
               var2.addEnchant(var5.getEnchantment(), var5.getLevel(), true);
            }
         }
      }
   }

   private void applyToItem(@Nullable ItemStack var1) {
      if (var1 != null && var1.getType() != Material.AIR) {
         Collection<TeamEnchantment> var2 = this.enchantmentIndex.getApplicable(var1);
         if (var2 != null) {
            for (TeamEnchantment var4 : var2) {
               applyEnchantmentToItem(var1, var4);
            }
         }
      }
   }

   private static void applyEnchantmentToItem(@Nullable ItemStack var0, TeamEnchantment var1) {
      if (var0 != null && var0.getType() != Material.AIR) {
         if (var1.isApplicable(var0)) {
            ItemMeta var2 = var0.getItemMeta();
            if (var2 != null) {
               var2.addEnchant(var1.getEnchantment(), var1.getLevel(), true);
               var0.setItemMeta(var2);
            }
         }
      }
   }

   private static MaterialTag getMaterialTag(Target var0) {
      switch (var0) {
         case PICKAXE:
            return MaterialTag.PICKAXES;
         case AXE:
            return MaterialTag.AXES;
         case SWORD:
            return MaterialTag.SWORDS;
         case ARMOR:
            return MaterialTag.ARMOR;
         case MACE:
            return MaterialTag.MACES;
         default:
            throw new IllegalArgumentException("Missing implementation for " + var0);
      }
   }

   public static boolean isApplicable(Target var0, ItemStack var1, @Nullable Enchantment var2) {
      MaterialTag var3 = getMaterialTag(var0);
      if (var3 == null || !var3.contains(var1.getType())) {
         return false;
      } else if (var0 != Target.ARMOR) {
         return true;
      } else {
         return var2 == null ? true : var2.canEnchantItem(var1);
      }
   }

   @Generated
   public List<TeamEnchantment> getEnchantments() {
      return this.enchantments;
   }

   public final class EnchantmentIndex {
      private final Map<Material, Collection<TeamEnchantment>> byMaterial = new HashMap<>(0);
      private final List<TeamEnchantment> customTargetEnchantments = new ArrayList<>(0);

      private EnchantmentIndex() {
      }

      @Nullable
      public Collection<TeamEnchantment> getApplicable(ItemStack var1) {
         Collection<TeamEnchantment> var2 = this.byMaterial.get(var1.getType());
         if (var2 != null) {
            var2 = new ArrayList<>(var2);
         }

         if (!this.customTargetEnchantments.isEmpty()) {
            if (var2 == null) {
               var2 = new ArrayList<>(this.customTargetEnchantments.size());
            }

            for (TeamEnchantment var4 : this.customTargetEnchantments) {
               if (var4.isApplicable(var1)) {
                  var2.add(var4);
               }
            }
         }

         if (var2 == null) {
            return null;
         }

         var2.removeIf(var1x -> var1x.getTarget() != Target.CUSTOM && !ActiveTeamEnchantments.isApplicable(var1x.getTarget(), var1, var1x.getEnchantment()));
         return var2.isEmpty() ? null : var2;
      }

      private void updateIndex(TeamEnchantment var1, Collection<TeamEnchantment> var2) {
         if (var1.getTarget() == Target.CUSTOM) {
            this.customTargetEnchantments.add(var1);
         } else {
            for (Material var4 : ActiveTeamEnchantments.getMaterialTag(var1.getTarget()).getAll()) {
               this.byMaterial.computeIfAbsent(var4, var0 -> new CopyOnWriteArrayList<>()).add(var1);
            }
         }

         for (TeamEnchantment var8 : var2) {
            if (var8.getTarget() == Target.CUSTOM) {
               this.customTargetEnchantments.remove(var8);
            } else {
               for (Material var6 : ActiveTeamEnchantments.getMaterialTag(var1.getTarget()).getAll()) {
                  this.byMaterial.computeIfPresent(var6, (var1x, var2x) -> {
                     var2x.remove(var8);
                     return var2x.isEmpty() ? null : var2x;
                  });
               }
            }
         }
      }

      private void rebuildIndex() {
         this.byMaterial.clear();
         this.customTargetEnchantments.clear();

         for (TeamEnchantment var2 : ActiveTeamEnchantments.this.enchantments) {
            this.updateIndex(var2, Collections.emptyList());
         }
      }
   }
}
