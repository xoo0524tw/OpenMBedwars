package de.marcely.bedwars.nms.handler;

import de.marcely.bedwars.nms.Attribute.AttributeModifier.KeyedModifier;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.gui.type.AnvilGUI;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import org.bukkit.Bukkit;
import org.bukkit.GameRule;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Registry;
import org.bukkit.World;
import org.bukkit.attribute.Attributable;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.attribute.AttributeModifier;
import org.bukkit.attribute.AttributeModifier.Operation;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.inventory.AnvilInventory;
import org.bukkit.inventory.EquipmentSlotGroup;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.MenuType;
import org.bukkit.inventory.view.AnvilView;
import de.marcely.bedwars.util.ReflectionUtil;
import de.marcely.bedwars.nms.Attribute;

public abstract class VersionHandler21 extends VersionHandler20 {
   public VersionHandler21(int var1) {
      super(var1);
   }

   protected abstract void addTransientModifier(AttributeInstance var1, AttributeModifier var2);

   protected abstract boolean hasAttributeModifier(AttributeInstance var1, NamespacedKey var2);

   protected abstract void removeAttributeModifier(AttributeInstance var1, NamespacedKey var2);

   public abstract void setFireballAcceleration(Entity var1, double var2);

   @Nullable
   @Override
   public Collection<Player> getPlayersTrackingChunk(World var1, int var2, int var3) {
      return new ArrayList<>(var1.getPlayersSeeingChunk(var2, var3));
   }

   @Override
   public void setAttributes(Player var1, List<Attribute> var2) {
      this.applyAttributes(var1, var2, KeyedModifier.class, (var0, var1x) -> {
         EquipmentSlotGroup var2x = EquipmentSlotGroup.getByName(var0.getSlotGroup());
         if (var2x == null) {
            var2x = EquipmentSlotGroup.ANY;
         }

         var1x.addModifier(new AttributeModifier(NamespacedKey.fromString(var0.getKey()), var0.getAmount(), Operation.valueOf(var0.getOperation().name()), var2x));
      });
   }

   @Override
   public List<Attribute> getAttributes(Player var1) {
      return this.collectAttributes(
         var1,
         (var1x, var2) -> var2.contains(this.getKey(var1x)),
         var1x -> new KeyedModifier(this.getKey(var1x).toString(), var1x.getAmount(), de.marcely.bedwars.nms.Attribute.AttributeModifier.Operation.valueOf(var1x.getOperation().name()), var1x.getSlotGroup().toString())
      );
   }

   @Override
   public void setFollowRange(Entity var1, double var2) {
      try {
         AttributeInstance var4 = ((Attributable)var1).getAttribute(org.bukkit.attribute.Attribute.FOLLOW_RANGE);
         if (var4 != null) {
            var4.setBaseValue(var2);
         }
      } catch (Throwable var5) {
         super.setFollowRange(var1, var2);
      }
   }

   @Override
   public void setMovementSpeed(Entity var1, double var2) {
      try {
         AttributeInstance var4 = ((Attributable)var1).getAttribute(org.bukkit.attribute.Attribute.MOVEMENT_SPEED);
         if (var4 != null) {
            var4.setBaseValue(var2);
         }
      } catch (Throwable var5) {
         super.setMovementSpeed(var1, var2);
      }
   }

   @Override
   public void copyGameRules(World var1, World var2) {
      try {
         for (GameRule var4 : Registry.GAME_RULE) {
            this.copyGameRule(var4, var1, var2);
         }
      } catch (Throwable var11) {
         try {
            super.copyGameRules(var1, var2);
         } catch (Throwable var10) {
            GameRule[] var5 = (GameRule[])ReflectionUtil.invokeStatic(GameRule.class, "values");

            for (GameRule var9 : var5) {
               this.copyGameRule(var9, var1, var2);
            }
         }
      }
   }

   @Override
   public ItemStack setSpawnEggType(ItemStack var1, EntityType var2) {
      Material var3 = Bukkit.getItemFactory().getSpawnEgg(var2);
      if (var3 != null) {
         var1.setType(Bukkit.getItemFactory().getSpawnEgg(var2));
      }

      return var1;
   }

   @Override
   public Inventory openAnvilGUI(AnvilGUI var1, Player var2) {
      AnvilView var3 = (AnvilView)MenuType.ANVIL.create(var2, var1.getTitle());
      AnvilInventory var4 = var3.getTopInventory();
      var3.setItem(0, createAnvilInputItem(var1));
      var1.addCloseListener(var1x -> var3.setItem(0, null));
      var2.openInventory(var3);
      return var4;
   }

   @Override
   public void resetSpectatorTarget(Player var1) {
      throw new UnsupportedOperationException();
   }

   public void hidePlayerWaypoint(Player var1, NamespacedKey var2) {
      AttributeInstance var3 = var1.getAttribute(org.bukkit.attribute.Attribute.WAYPOINT_RECEIVE_RANGE);
      if (!this.hasAttributeModifier(var3, var2)) {
         var3.addModifier(new AttributeModifier(var2, -1.0, Operation.MULTIPLY_SCALAR_1, EquipmentSlotGroup.ANY));
      }
   }

   public void showPlayerWaypoint(Player var1, NamespacedKey var2) {
      AttributeInstance var3 = var1.getAttribute(org.bukkit.attribute.Attribute.WAYPOINT_RECEIVE_RANGE);
      this.removeAttributeModifier(var3, var2);
   }
}
