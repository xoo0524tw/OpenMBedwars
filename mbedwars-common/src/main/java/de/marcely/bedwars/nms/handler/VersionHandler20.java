package de.marcely.bedwars.nms.handler;

import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import java.util.Collections;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Sound;
import org.bukkit.SoundCategory;
import org.bukkit.damage.DamageSource;
import org.bukkit.damage.DamageType;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.entity.EntityDamageEvent.DamageCause;
import org.bukkit.event.player.PlayerItemConsumeEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.scoreboard.Objective;
import de.marcely.bedwars.nbt.CompoundBase;

public abstract class VersionHandler20 extends VersionHandler19 {
   public VersionHandler20(int var1) {
      super(var1);
   }

   public void hideObjectiveNumbers(Objective var1) {
   }

   public Object upgradeEntityNbt(Object var1, int var2) {
      return var1;
   }

   public Object upgradeEntityNbt(EntityType var1, Object var2, int var3) {
      return var2;
   }

   @Override
   public EntityDamageEvent createEntityDamageEvent(Player var1, DamageCause var2, double var3) {
      try {
         DamageSource var5 = DamageSource.builder(DamageType.GENERIC).build();
         return new EntityDamageEvent(var1, var2, var5, var3);
      } catch (Throwable var6) {
         return super.createEntityDamageEvent(var1, var2, (double)var3);
      }
   }

   @Override
   public PlayerDeathEvent createPlayerDeathEvent(Player var1) {
      try {
         return new PlayerDeathEvent(var1, DamageSource.builder(DamageType.GENERIC).build(), Collections.emptyList(), 0, var1.getDisplayName() + " was killed!");
      } catch (Throwable var3) {
         return super.createPlayerDeathEvent(var1);
      }
   }

   @Override
   public void playSoundWithSeed(Player var1, Location var2, Sound var3, float var4, float var5, long var6) {
      var1.playSound(var2, var3, SoundCategory.MASTER, var4, var5, var6);
   }

   @Override
   public void playSoundWithSeed(Player var1, Location var2, String var3, float var4, float var5, long var6) {
      var1.playSound(var2, var3, SoundCategory.MASTER, var4, var5, var6);
   }

   @Nullable
   @Override
   public String getHurtSound(Entity var1) {
      LivingEntity var2 = (LivingEntity)var1;
      Sound var3 = var2.getHurtSound();
      return var3 == null ? null : this.getKeyAsLegacyName(var3);
   }

   @Nullable
   @Override
   public String getDeathSound(Entity var1) {
      LivingEntity var2 = (LivingEntity)var1;
      Sound var3 = var2.getDeathSound();
      return var3 == null ? null : this.getKeyAsLegacyName(var3);
   }

   @Override
   public void setMotd(String var1) {
      Bukkit.setMotd(var1);
   }

   @Override
   public boolean isMainHandConsume(PlayerItemConsumeEvent var1) {
      return var1.getHand() == EquipmentSlot.HAND;
   }

   @Override
   public CompoundBase getItemNbt(ItemStack var1) {
      throw new UnsupportedOperationException("Mojang removed NBT for items");
   }

   @Override
   public String getItemNbtString(ItemStack var1) {
      throw new UnsupportedOperationException("Mojang removed NBT for items");
   }

   @Nullable
   public CompoundBase getItemComponentsNbt(ItemStack var1) {
      throw new UnsupportedOperationException("Only with 1.20.5+");
   }

   public ItemStack itemFromComponentsNbt(CompoundBase var1) {
      throw new UnsupportedOperationException("Only with 1.20.5+");
   }

   public ItemStack applyItemComponents(ItemStack var1, String var2) {
      throw new UnsupportedOperationException("Only with 1.20.5+");
   }

   @Nullable
   public String getItemComponentsString(ItemStack var1) {
      throw new UnsupportedOperationException("Only with 1.20.5+");
   }

   public void setMaxStackSize(ItemMeta var1, @Nullable Integer var2) {
      try {
         var1.setMaxStackSize(var2);
      } catch (Throwable var4) {
      }
   }
}
