package de.marcely.bedwars.tools;

import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import lombok.Generated;
import org.bukkit.Location;
import org.bukkit.Sound;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.MemoryConfiguration;
import org.bukkit.entity.Player;

public abstract class VarSound implements Cloneable {
   private float volume;
   private float pitch;
   private boolean isActive;

   public abstract boolean isVanilla();

   public abstract String getName();

   public abstract Sound getBukkitEnum();

   public float getVolume() {
      return this.volume;
   }

   public VarSound setVolume(float var1) {
      this.volume = var1;
      return this;
   }

   public float getPitch() {
      return this.pitch;
   }

   public VarSound setPitch(float var1) {
      this.pitch = var1;
      return this;
   }

   public boolean isActive() {
      return this.isActive;
   }

   public VarSound setActive(boolean var1) {
      this.isActive = var1;
      return this;
   }

   public abstract void play(Player var1, Location var2, @Nullable Float var3, @Nullable Float var4);

   public abstract void play(Location var1, @Nullable Float var2, @Nullable Float var3);

   public void play(Player var1, Location var2) {
      this.play(var1, var2, null, null);
   }

   public void play(Player var1) {
      this.play(var1, var1.getLocation(), null, null);
   }

   public void play(Location var1) {
      this.play(var1, null, null);
   }

   public VarParticle clone() {
      try {
         return (VarParticle)super.clone();
      } catch (CloneNotSupportedException var2) {
         throw new RuntimeException(var2);
      }
   }

   public ConfigurationSection serializeAsConfig() {
      MemoryConfiguration var1 = new MemoryConfiguration();
      var1.set("name", this.getName());
      var1.set("is-active", this.isActive());
      var1.set("is-custom-resourcepack", !this.isVanilla());
      var1.set("volume", this.getVolume());
      var1.set("pitch", this.getPitch());
      return var1;
   }

   public static VarSound parse(ConfigurationSection var0) {
      Validate.notNull(var0, "config");
      if (!var0.contains("name")) {
         throw new IllegalArgumentException("Missing \"name\" config");
      } else {
         String var1 = var0.getString("name");
         boolean var2 = var0.getBoolean("is-custom-resourcepack", false);
         boolean var3 = var0.getBoolean("is-active", true);
         float var4 = (float)var0.getDouble("volume", 1.0);
         float var5 = (float)var0.getDouble("pitch", 1.0);
         if (var2) {
            return new VarSound.Custom(var1, var4, var5, var3);
         } else {
            Sound var6 = Helper.get().getSoundByName(var1);
            if (var6 == null) {
               throw new IllegalArgumentException("Invalid sound name: " + var1);
            } else {
               return new VarSound.Vanilla(var6, var4, var5, var3);
            }
         }
      }
   }

   public static VarSound from(Sound var0) {
      Validate.notNull(var0, "sound");
      return new VarSound.Vanilla(var0, 1.0F, 1.0F, true);
   }

   public static VarSound fromCustom(String var0) {
      Validate.notNull(var0, "name");
      return new VarSound.Custom(var0, 1.0F, 1.0F, true);
   }

   @Generated
   private VarSound(float var1, float var2, boolean var3) {
      this.volume = var1;
      this.pitch = var2;
      this.isActive = var3;
   }

   static final class Custom extends VarSound {
      private String name;

      private Custom(String var1, float var2, float var3, boolean var4) {
         super(var2, var3, var4);
         this.name = var1;
      }

      @Override
      public boolean isVanilla() {
         return false;
      }

      @Override
      public String getName() {
         return this.name;
      }

      @Override
      public Sound getBukkitEnum() {
         return null;
      }

      @Override
      public void play(Player var1, Location var2, @Nullable Float var3, @Nullable Float var4) {
         Validate.notNull(var1, "player");
         Validate.notNull(var2, "loc");
         if (this.isActive()) {
            Helper.get().playCustomSound(var1, var2, this.name, var3 != null ? var3 : this.getVolume(), var4 != null ? var4 : this.getPitch());
         }
      }

      @Override
      public void play(Location var1, @Nullable Float var2, @Nullable Float var3) {
         Validate.notNull(var1, "loc");
         if (this.isActive()) {
            Helper.get().playCustomSound(var1, this.name, var2 != null ? var2 : this.getVolume(), var3 != null ? var3 : this.getPitch());
         }
      }
   }

   static final class Vanilla extends VarSound {
      private final Sound sound;

      private Vanilla(Sound var1, float var2, float var3, boolean var4) {
         super(var2, var3, var4);
         this.sound = var1;
      }

      @Override
      public boolean isVanilla() {
         return true;
      }

      @Override
      public String getName() {
         return this.sound.name();
      }

      @Override
      public Sound getBukkitEnum() {
         return this.sound;
      }

      @Override
      public void play(Player var1, Location var2, @Nullable Float var3, @Nullable Float var4) {
         Validate.notNull(var1, "player");
         Validate.notNull(var2, "loc");
         if (this.isActive()) {
            Helper.get().playSound(var1, var2, this.sound, var3 != null ? var3 : this.getVolume(), var4 != null ? var4 : this.getPitch());
         }
      }

      @Override
      public void play(Location var1, @Nullable Float var2, @Nullable Float var3) {
         Validate.notNull(var1, "loc");
         if (this.isActive()) {
            Helper.get().playSound(var1, this.sound, var2 != null ? var2 : this.getVolume(), var3 != null ? var3 : this.getPitch());
         }
      }
   }
}
