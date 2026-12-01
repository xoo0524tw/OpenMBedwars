package de.marcely.bedwars.api.impl.arena;

import de.marcely.bedwars.api.game.spawner.SpawnerDurationModifier;
import de.marcely.bedwars.api.game.spawner.SpawnerDurationModifier.Operation;
import lombok.Generated;
import org.bukkit.plugin.Plugin;
import de.marcely.bedwars.arena.spawner.Spawner;

public final class ImplSpawnerDurationModifier implements SpawnerDurationModifier {
   private final String Fr;
   private final Plugin Fs;
   private final Spawner Ft;
   private final Operation Fu;
   private double value;

   public void setValue(double var1) {
      if (this.value != var1) {
         this.value = var1;
         this.Ft.recalculateDropDuration();
      }
   }

   public boolean isPresent() {
      return this.Ft.getDropDurationModifiers().contains(this);
   }

   @Generated
   public ImplSpawnerDurationModifier(String var1, Plugin var2, Spawner var3, Operation var4, double var5) {
      this.Fr = var1;
      this.Fs = var2;
      this.Ft = var3;
      this.Fu = var4;
      this.value = var5;
   }

   @Generated
   @Override
   public String toString() {
      return "ImplSpawnerDurationModifier(id="
         + this.getId()
         + ", plugin="
         + this.getPlugin()
         + ", spawner="
         + this.getInternalSpawner()
         + ", operation="
         + this.getOperation()
         + ", value="
         + this.getValue()
         + ")";
   }

   @Generated
   @Override
   public boolean equals(Object var1) {
      if (var1 == this) {
         return true;
      }

      if (!(var1 instanceof ImplSpawnerDurationModifier)) {
         return false;
      }

      ImplSpawnerDurationModifier var2 = (ImplSpawnerDurationModifier)var1;
      if (Double.compare(this.getValue(), var2.getValue()) != 0) {
         return false;
      }

      String var3 = this.getId();
      String var4 = var2.getId();
      if (var3 == null ? var4 == null : var3.equals(var4)) {
         Plugin var5 = this.getPlugin();
         Plugin var6 = var2.getPlugin();
         if (var5 == null ? var6 == null : var5.equals(var6)) {
            Spawner var7 = this.getInternalSpawner();
            Spawner var8 = var2.getInternalSpawner();
            if (var7 == null ? var8 == null : var7.equals(var8)) {
               Operation var9 = this.getOperation();
               Operation var10 = var2.getOperation();
               return var9 == null ? var10 == null : var9.equals(var10);
            } else {
               return false;
            }
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   @Generated
   @Override
   public int hashCode() {
      byte var1 = 59;
      int var2 = 1;
      long var3 = Double.doubleToLongBits(this.getValue());
      var2 = var2 * 59 + (int)(var3 >>> 32 ^ var3);
      String var5 = this.getId();
      var2 = var2 * 59 + (var5 == null ? 43 : var5.hashCode());
      Plugin var6 = this.getPlugin();
      var2 = var2 * 59 + (var6 == null ? 43 : var6.hashCode());
      Spawner var7 = this.getInternalSpawner();
      var2 = var2 * 59 + (var7 == null ? 43 : var7.hashCode());
      Operation var8 = this.getOperation();
      return var2 * 59 + (var8 == null ? 43 : var8.hashCode());
   }

   @Generated
   public String getId() {
      return this.Fr;
   }

   @Generated
   public Plugin getPlugin() {
      return this.Fs;
   }

   @Generated
   public Spawner getInternalSpawner() {
      return this.Ft;
   }

   @Override
   public de.marcely.bedwars.api.game.spawner.Spawner getSpawner() {
      return this.getInternalSpawner();
   }

   @Generated
   public Operation getOperation() {
      return this.Fu;
   }

   @Generated
   public double getValue() {
      return this.value;
   }
}
