package de.marcely.bedwars.tools;

import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Locale;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.Consumer;
import java.util.function.Function;
import lombok.Generated;
import org.bukkit.Bukkit;
import org.bukkit.Color;
import org.bukkit.Effect;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.World;
import org.bukkit.block.BlockFace;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.MemoryConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.material.MaterialData;

public abstract class VarParticle implements Cloneable {
   private static final String[][] LEGACY_NAMES = new String[][]{
      {"COLOURED_DUST", "REDSTONE"},
      {"EXPLOSION", "EXPLOSION_NORMAL"},
      {"FLYING_GLYPH", "ENCHANTMENT_TABLE"},
      {"HAPPY_VILLAGER", "VILLAGER_HAPPY"},
      {"INSTANT_SPELL", "SPELL_INSTANT"},
      {"ITEM_BREAK", "ITEM_CRACK"},
      {"LARGE_SMOKE", "SMOKE_LARGE"},
      {"SMALL_SMOKE", "TOWN_AURA"},
      {"LAVA_POP", "LAVA"},
      {"LAVADRIP", "DRIP_LAVA"},
      {"MAGIC_CRIT", "CRIT_MAGIC"},
      {"PARTICLE_SMOKE", "SMOKE_NORMAL"},
      {"POTION_SWIRL", "SPELL_MOB"},
      {"POTION_SWIRL_TRANSPARENT", "SPELL_MOB_AMBIENT"},
      {"SNOWBALL_BREAK", "SNOWBALL"},
      {"SPLASH", "WATER_SPLASH"},
      {"TILE_BREAK", "BLOCK_CRACK"},
      {"TILE_DUST", "BLOCK_DUST"},
      {"VILLAGER_THUNDERCLOUD", "VILLAGER_ANGRY"},
      {"VOID_FOG", "SUSPENDED_DEPTH"},
      {"WATERDRIP", "DRIP_WATER", "WATER_DROP", "WATER_BUBBLE"},
      {"WITCH_MAGIC", "SPELL_WITCH"},
      {"BLOCK_DUST", "BLOCK_CRACK", "BLOCK"},
      {"CRIT_MAGIC", "ENCHANTED_HIT"},
      {"DRIP_LAVA", "DRIPPING_LAVA"},
      {"DRIP_WATER", "DRIPPING_WATER"},
      {"ENCHANTMENT_TABLE", "ENCHANT"},
      {"EXPLOSION_HUGE", "EXPLOSION_EMITTER"},
      {"EXPLOSION_LARGE", "EXPLOSION"},
      {"EXPLOSION_NORMAL", "POOF"},
      {"FIREWORKS_SPARK", "FIREWORK"},
      {"ITEM_CRACK", "ITEM"},
      {"MOB_APPEARANCE", "ELDER_GUARDIAN"},
      {"REDSTONE", "DUST"},
      {"SLIME", "ITEM_SLIME"},
      {"SMOKE_LARGE", "LARGE_SMOKE"},
      {"SMOKE_NORMAL", "SMOKE"},
      {"SNOWBALL", "SNOW_SHOVEL", "ITEM_SNOWBALL"},
      {"SPELL", "EFFECT"},
      {"SPELL_INSTANT", "INSTANT_EFFECT"},
      {"SPELL_MOB", "ENTITY_EFFECT"},
      {"SPELL_WITCH", "WITCH"},
      {"SUSPENDED", "SUSPENDED_DEPTH", "UNDERWATER"},
      {"TOTEM", "TOTEM_OF_UNDYING"},
      {"TOWN_AURA", "MYCELIUM"},
      {"VILLAGER_ANGRY", "ANGRY_VILLAGER"},
      {"VILLAGER_HAPPY", "HAPPY_VILLAGER"},
      {"WATER_BUBBLE", "BUBBLE"},
      {"WATER_DROP", "RAIN"},
      {"WATER_SPLASH", "SPLASH"},
      {"WATER_WAKE", "FISHING"}
   };
   public static final VarParticle NONE = new VarParticle.NoneParticle();
   public static final VarParticle PARTICLE_SMOKE = newInstanceByName("SMOKE");
   public static final VarParticle PARTICLE_EXPLOSION_HUGE = newInstanceByName("EXPLOSION_HUGE");
   public static final VarParticle PARTICLE_CLOUD = newInstanceByName("CLOUD");
   public static final VarParticle PARTICLE_POTION_INVISIBILITY = newDyedMobSpell(
      NMSHelper.get().getVersion() >= 21 ? Color.fromRGB(246, 246, 246) : Color.fromRGB(129, 133, 149)
   );

   private VarParticle() {
   }

   public abstract void play(Location var1);

   public abstract void play(Location var1, Player var2);

   public abstract String getName();

   public abstract boolean isInternallyEffect();

   public abstract boolean isInternallyParticle();

   public abstract float getOffsetX();

   public abstract float getOffsetY();

   public abstract float getOffsetZ();

   public abstract void setOffset(float var1, float var2, float var3);

   public abstract int getCount();

   public abstract void setCount(int var1);

   protected boolean testPlayAsync(Location var1) {
      if (Bukkit.isPrimaryThread()) {
         return false;
      }

      World var2 = var1.getWorld();

      for (Player var4 : Bukkit.getOnlinePlayers()) {
         if (var4.getWorld() == var2) {
            Location var5 = var4.getLocation();
            if (var5.getWorld() == var2 && !(var5.distanceSquared(var1) > 1024.0)) {
               this.play(var1, var4);
            }
         }
      }

      return true;
   }

   protected boolean testLocation(Location var1) {
      return !Helper.get().isWorldLoaded(var1);
   }

   public VarParticle clone() {
      try {
         return (VarParticle)super.clone();
      } catch (CloneNotSupportedException var2) {
         throw new RuntimeException(var2);
      }
   }

   public static VarParticle parse(ConfigurationSection var0) {
      Validate.notNull(var0, "config");

      try {
         if (!var0.contains("type")) {
            throw new IllegalArgumentException("Missing \"type\" config");
         }

         int var1 = NMSHelper.get().getVersion();
         String var2 = var0.getString("type").toUpperCase(Locale.ENGLISH);
         if (!var2.equals("NONE") && !var2.equals("TYPE")) {
            int var3 = getInt(var0, "count", 0);
            float var4 = Math.max((float)getDouble(var0, "offset-x", 0.0).doubleValue(), 0.0F);
            float var5 = Math.max((float)getDouble(var0, "offset-y", 0.0).doubleValue(), 0.0F);
            float var6 = Math.max((float)getDouble(var0, "offset-z", 0.0).doubleValue(), 0.0F);
            boolean var7 = var0.contains("extra");
            double var8 = getDouble(var0, "extra", 0.0);
            Object var10 = var0.get("data");
            float var11 = (float)getDouble(var0, "speed", 0.0).doubleValue();
            int var12 = getInt(var0, "radius", 64);
            if (var1 >= 9) {
               int var13 = NMSHelper.get().getVersion();
               int var14 = NMSHelper.get().getPatchVersion();
               switch (var2) {
                  case "SPELL_MOB_AMBIENT":
                     if (var13 >= 21 || var13 == 20 && var14 >= 5) {
                        var2 = "SPELL_MOB";
                        if (var10 != null) {
                           var10 = var10 + ",120";
                        }
                     }
               }

               Particle var21 = findParticle(var2, var0x -> VarParticle.TypeV9Particle.getByName(var0x));
               if (var21 != null) {
                  if (var10 == null && var21.getDataType() != null && var0.contains("extra")) {
                     if (var8 % 1.0 == 0.0) {
                        var10 = (int)var8;
                     } else {
                        var10 = var8;
                     }
                  }

                  return new VarParticle.TypeV9Particle(
                     var21, var3, var4, var5, var6, var7 ? var8 : var11, VarParticle.TypeV9Particle.parse(var21, var10 != null ? var10.toString() : null)
                  );
               }
            }

            Effect var19 = findParticle(var2, var0x -> Helper.get().getEffectByName(var0x));
            if (var19 == null) {
               throw new IllegalArgumentException("Unknown particle/effect type \"" + var2 + "\"");
            }

            if (var1 <= 12) {
               VarParticle.TypeV8Effect var20 = new VarParticle.TypeV8Effect(
                  var19, var8, VarParticle.TypeV8Effect.parse(var19, var10, true), var4, var5, var6, var11, var3, var12
               );
               if (NMSHelper.get().getVersion() == 8 && var19 == Effect.ITEM_BREAK) {
                  var20.effect = Effect.TILE_BREAK;
                  if (var20.data instanceof Material) {
                     Material var22 = (Material)var20.data;
                     if (!var22.isBlock()) {
                        var22 = Helper.get().getBlockVariant(var22);
                     }

                     if (!var22.isBlock()) {
                        var22 = Material.SOUL_SAND;
                     }

                     var20.data = new MaterialData(var22);
                  } else if (var20.data instanceof Number) {
                     var20.data = new MaterialData(((Number)var20.data).intValue());
                  } else {
                     var20.data = new MaterialData(1);
                  }
               }

               if (var20.data instanceof MaterialData) {
                  MaterialData var23 = (MaterialData)var20.data;
                  var20.extra = var23.getItemTypeId();
                  var20.data = Integer.valueOf(var23.getData());
               }

               return var20;
            } else {
               return new VarParticle.TypeV13Effect(var19, VarParticle.TypeV8Effect.parse(var19, var10, false), var12, var4, var5, var6, var3);
            }
         } else {
            return NONE;
         }
      } catch (IllegalArgumentException var17) {
         throw var17;
      } catch (Exception var18) {
         throw new IllegalArgumentException(var18);
      }
   }

   @Nullable
   private static <T> T findParticle(String var0, Function<String, T> var1) {
      return findParticle(var0, var1, null);
   }

   @Nullable
   private static <T> T findParticle(String var0, Function<String, T> var1, @Nullable Collection<String> var2) {
      Object var3 = var1.apply(var0);
      if (var3 != null) {
         return (T)var3;
      }

      for (String[] var6 : LEGACY_NAMES) {
         String var7 = null;

         for (String var11 : var6) {
            if (var11.equals(var0)) {
               var7 = var11;
            }
         }

         if (var7 != null) {
            for (String var20 : var6) {
               if (var7 != var20) {
                  Object var12 = var1.apply(var20);
                  if (var12 != null) {
                     return (T)var12;
                  }
               }
            }

            if (var2 == null || !var2.contains(var0)) {
               if (var2 == null) {
                  var2 = new ArrayList(2);
               }

               var2.add(var0);

               for (String var21 : var6) {
                  if (var7 != var21) {
                     Object var22 = findParticle(var21, var1, var2);
                     if (var22 != null) {
                        return (T)var22;
                     }
                  }
               }
            }
         }
      }

      return null;
   }

   public static VarParticle newDyedParticle(Color var0) {
      return newDyedParticle(var0, "COLOURED_DUST", "REDSTONE");
   }

   public static VarParticle newDyedMobSpell(Color var0) {
      return newDyedParticle(var0, "POTION_SWIRL", "SPELL_MOB");
   }

   private static VarParticle newDyedParticle(Color var0, String var1, String var2) {
      int var3 = NMSHelper.get().getVersion();
      if (var3 <= 12) {
         float var7 = var0.getRed() / 255.0F;
         if (var7 == 0.0F) {
            var7 = Float.MIN_NORMAL;
         }

         return new VarParticle.TypeV8Effect(Effect.valueOf(var1), 0.0, 1, var7, var0.getGreen() / 255.0F, var0.getBlue() / 255.0F, 1.0F, 0, 32);
      } else {
         try {
            Particle var4 = findParticle(var2, var0x -> VarParticle.TypeV9Particle.getByName(var0x));
            if (var4.getDataType() == Color.class) {
               return new VarParticle.TypeV9Particle(var4, 1, 0.0F, 0.0F, 0.0F, 0.0, var0);
            } else if (var4.getDataType() == getDustOptionsClass()) {
               Object var5 = constructDustOptions(var0, 1.0F);
               return new VarParticle.TypeV9Particle(var4, 1, 0.0F, 0.0F, 0.0F, 0.0, var5);
            } else {
               return new VarParticle.TypeV9Particle(var4, 0, var0.getRed() / 255.0F, var0.getGreen() / 255.0F, var0.getBlue() / 255.0F, 1.0, null);
            }
         } catch (Exception var6) {
            var6.printStackTrace();
            return null;
         }
      }
   }

   public static VarParticle newRandomizedDyedSwirl(int var0, double var1) {
      MemoryConfiguration var3 = new MemoryConfiguration();
      var3.set("offset-x", var1);
      var3.set("offset-y", var1);
      var3.set("offset-z", var1);
      var3.set("count", var0);
      if (NMSHelper.get().getVersion() >= 13) {
         var3.set("type", "REDSTONE");
         var3.set(
            "data", ThreadLocalRandom.current().nextInt(256) + "," + ThreadLocalRandom.current().nextInt(256) + "," + ThreadLocalRandom.current().nextInt(256)
         );
      } else {
         var3.set("type", "POTION_SWIRL");
         var3.set("data", 1);
      }

      return parse(var3);
   }

   public static VarParticle newInstanceByName(String var0) {
      MemoryConfiguration var1 = new MemoryConfiguration();
      var1.set("type", var0);
      return parse(var1);
   }

   @Nullable
   private static Color getColor(String var0) {
      String[] var1 = Helper.get().split(var0, ',');
      boolean var2 = var1.length >= 4;
      if (var2) {
         int var3 = NMSHelper.get().getVersion();
         int var4 = NMSHelper.get().getPatchVersion();
         if (var3 < 21 && (var3 != 20 || var4 < 5)) {
            var2 = false;
         }
      }

      if (!var2 && var1.length >= 3) {
         return Color.fromRGB(Integer.parseInt(var1[0]), Integer.parseInt(var1[1]), Integer.parseInt(var1[2]));
      }

      if (var2) {
         try {
            return (Color)Color.class
               .getMethod("fromARGB", int.class, int.class, int.class, int.class)
               .invoke(null, Integer.parseInt(var1[3]), Integer.parseInt(var1[0]), Integer.parseInt(var1[1]), Integer.parseInt(var1[2]));
         } catch (Exception var5) {
            throw new RuntimeException(var5);
         }
      } else {
         return null;
      }
   }

   @Nullable
   private static MaterialData getMaterialData(String var0) {
      String[] var1 = Helper.get().split(var0, ':');
      Material var2 = Helper.get().getMaterialByName(var0);
      if (var2 == null) {
         throw new IllegalArgumentException("Unknown material \"" + var1[0] + "\"");
      } else if (var2 == Material.AIR) {
         throw new IllegalArgumentException("Invalid material \"" + var1[0] + "\"");
      } else {
         return new MaterialData(var2, var1.length >= 2 ? (byte)Integer.parseInt(var1[1]) : 0);
      }
   }

   private static Integer getInt(ConfigurationSection var0, String var1, Integer var2) {
      if (var0.contains(var1)) {
         if (!(var0.get(var1) instanceof Number)) {
            throw new UnsupportedOperationException("\"" + var1 + "\" is not a number");
         } else {
            return ((Number)var0.get(var1)).intValue();
         }
      } else {
         return var2;
      }
   }

   private static Double getDouble(ConfigurationSection var0, String var1, Double var2) {
      if (var0.contains(var1)) {
         if (!(var0.get(var1) instanceof Number)) {
            throw new UnsupportedOperationException("\"" + var1 + "\" is not a number");
         } else {
            return ((Number)var0.get(var1)).doubleValue();
         }
      } else {
         return var2;
      }
   }

   private static Class<?> getDustOptionsClass() {
      try {
         return Class.forName("org.bukkit.Particle$DustOptions");
      } catch (Throwable var0) {
         throw sneakyThrow(var0);
      }
   }

   private static Object constructDustOptions(Color var0, float var1) {
      try {
         return getDustOptionsClass().getConstructor(Color.class, float.class).newInstance(var0, var1);
      } catch (Throwable var2) {
         throw sneakyThrow(var2);
      }
   }

   private static Class<?> getSpellOptionsClass() {
      try {
         return Class.forName("org.bukkit.Particle$Spell");
      } catch (Throwable var0) {
         throw sneakyThrow(var0);
      }
   }

   private static Object constructSpell(Color var0, float var1) {
      try {
         return getSpellOptionsClass().getConstructor(Color.class, float.class).newInstance(var0, var1);
      } catch (Throwable var2) {
         throw sneakyThrow(var2);
      }
   }

   @SuppressWarnings("unchecked")
   private static <E extends Throwable> RuntimeException sneakyThrow(Throwable e) throws E {
      throw (E)e;
   }

   static final class NoneParticle extends VarParticle {
      private NoneParticle() {
      }

      @Override
      public void play(Location var1) {
      }

      @Override
      public void play(Location var1, Player var2) {
      }

      @Override
      public String getName() {
         return "none";
      }

      @Override
      public boolean isInternallyEffect() {
         return false;
      }

      @Override
      public boolean isInternallyParticle() {
         return false;
      }

      @Override
      public float getOffsetX() {
         return 0.0F;
      }

      @Override
      public float getOffsetY() {
         return 0.0F;
      }

      @Override
      public float getOffsetZ() {
         return 0.0F;
      }

      @Override
      public void setOffset(float var1, float var2, float var3) {
      }

      @Override
      public int getCount() {
         return 0;
      }

      @Override
      public void setCount(int var1) {
      }
   }

   static final class TypeV13Effect extends VarParticle {
      private Effect effect;
      private Object data;
      private int radius;
      private float offsetX;
      private float offsetY;
      private float offsetZ;
      private int count;

      @Override
      public void play(Location var1) {
         if (!this.testLocation(var1)) {
            if (!this.testPlayAsync(var1)) {
               this.obtainLocations(var1, var1x -> {
                  if (this.data != null && !(this.data instanceof Integer)) {
                     var1x.getWorld().playEffect(var1x, this.effect, this.data);
                  } else {
                     var1x.getWorld().playEffect(var1x, this.effect, this.data != null ? (Integer)this.data : 0, this.radius);
                  }
               });
            }
         }
      }

      @Override
      public void play(Location var1, Player var2) {
         if (!this.testLocation(var1)) {
            this.obtainLocations(var1, var2x -> {
               if (this.data != null && !(this.data instanceof Integer)) {
                  var2.playEffect(var2x, this.effect, this.data);
               } else {
                  var2.playEffect(var2x, this.effect, this.data != null ? (Integer)this.data : 0);
               }
            });
         }
      }

      @Override
      public String getName() {
         return this.effect.name();
      }

      @Override
      public boolean isInternallyEffect() {
         return true;
      }

      @Override
      public boolean isInternallyParticle() {
         return false;
      }

      @Override
      public void setOffset(float var1, float var2, float var3) {
         this.offsetX = Math.max(0.0F, var1);
         this.offsetY = Math.max(0.0F, var2);
         this.offsetZ = Math.max(0.0F, var3);
      }

      private void obtainLocations(Location var1, Consumer<Location> var2) {
         if (this.offsetX == 0.0 && this.offsetY == 0.0 && this.offsetZ == 0.0 && this.count == 1) {
            var2.accept(var1);
         } else {
            ThreadLocalRandom var3 = ThreadLocalRandom.current();

            for (int var4 = 0; var4 < this.count; var4++) {
               double var5 = var1.getX() + var3.nextDouble() * this.offsetX * 2.0 - this.offsetX;
               double var7 = var1.getY() + var3.nextDouble() * this.offsetY * 2.0 - this.offsetY;
               double var9 = var1.getZ() + var3.nextDouble() * this.offsetZ * 2.0 - this.offsetZ;
               var2.accept(new Location(var1.getWorld(), var5, var7, var9));
            }
         }
      }

      @Generated
      public Effect getEffect() {
         return this.effect;
      }

      @Generated
      public Object getData() {
         return this.data;
      }

      @Generated
      public int getRadius() {
         return this.radius;
      }

      @Generated
      @Override
      public float getOffsetX() {
         return this.offsetX;
      }

      @Generated
      @Override
      public float getOffsetY() {
         return this.offsetY;
      }

      @Generated
      @Override
      public float getOffsetZ() {
         return this.offsetZ;
      }

      @Generated
      @Override
      public int getCount() {
         return this.count;
      }

      @Generated
      public void setEffect(Effect var1) {
         this.effect = var1;
      }

      @Generated
      public void setData(Object var1) {
         this.data = var1;
      }

      @Generated
      public void setRadius(int var1) {
         this.radius = var1;
      }

      @Generated
      public void setOffsetX(float var1) {
         this.offsetX = var1;
      }

      @Generated
      public void setOffsetY(float var1) {
         this.offsetY = var1;
      }

      @Generated
      public void setOffsetZ(float var1) {
         this.offsetZ = var1;
      }

      @Generated
      @Override
      public void setCount(int var1) {
         this.count = var1;
      }

      @Generated
      public TypeV13Effect(Effect var1, Object var2, int var3, float var4, float var5, float var6, int var7) {
         this.effect = var1;
         this.data = var2;
         this.radius = var3;
         this.offsetX = var4;
         this.offsetY = var5;
         this.offsetZ = var6;
         this.count = var7;
      }
   }

   static final class TypeV8Effect extends VarParticle {
      private static final Color RAINBOW_COLOR = Color.fromRGB(69, 42, 0);
      private Effect effect;
      private double extra;
      private Object data;
      private float offsetX;
      private float offsetY;
      private float offsetZ;
      private float speed;
      private int count;
      private int radius;

      @Override
      public void play(Location var1) {
         if (NMSHelper.get().getVersion() == 8 && this.effect == Effect.ITEM_BREAK) {
            throw new SecurityException("ITEM_BREAK causes the client to crash on 1.8 (Spigot bug)");
         }

         if (!this.testPlayAsync(var1)) {
            if (this.data != null && this.data instanceof Color) {
               Color var2 = (Color)this.data;
               float var3 = var2.getRed() <= 0.0 ? Float.MIN_VALUE : var2.getRed() / 255.0F;
               float var4 = var2.getGreen() / 255.0F;
               float var5 = var2.getBlue() / 255.0F;
               int var6 = Math.max(1, this.count);
               if (this.offsetX == 0.0 && this.offsetY == 0.0 && this.offsetZ == 0.0) {
                  for (int var8 = 0; var8 < var6; var8++) {
                     var1.getWorld()
                        .spigot()
                        .playEffect(
                           var1,
                           this.effect,
                           0,
                           1,
                           var2 == RAINBOW_COLOR ? ThreadLocalRandom.current().nextFloat() : var3,
                           var2 == RAINBOW_COLOR ? ThreadLocalRandom.current().nextFloat() : var4,
                           var2 == RAINBOW_COLOR ? ThreadLocalRandom.current().nextFloat() : var5,
                           1.0F,
                           0,
                           32
                        );
                  }
               } else {
                  for (int var7 = 0; var7 < var6; var7++) {
                     var1.getWorld()
                        .spigot()
                        .playEffect(
                           new Location(
                              var1.getWorld(),
                              var1.getX() + (ThreadLocalRandom.current().nextFloat() * 2.0F - 1.0F) * this.offsetX,
                              var1.getY() + (ThreadLocalRandom.current().nextFloat() * 2.0F - 1.0F) * this.offsetY,
                              var1.getZ() + (ThreadLocalRandom.current().nextFloat() * 2.0F - 1.0F) * this.offsetZ
                           ),
                           this.effect,
                           0,
                           1,
                           var2 == RAINBOW_COLOR ? ThreadLocalRandom.current().nextFloat() : var3,
                           var2 == RAINBOW_COLOR ? ThreadLocalRandom.current().nextFloat() : var4,
                           var2 == RAINBOW_COLOR ? ThreadLocalRandom.current().nextFloat() : var5,
                           1.0F,
                           0,
                           32
                        );
                  }
               }
            } else if (this.data != null && !(this.data instanceof Integer)) {
               var1.getWorld().playEffect(var1, this.effect, this.data, this.radius);
            } else {
               var1.getWorld()
                  .spigot()
                  .playEffect(
                     var1,
                     this.effect,
                     (int)this.extra,
                     (Integer)(this.data == null ? 0 : this.data),
                     this.offsetX,
                     this.offsetY,
                     this.offsetZ,
                     this.speed,
                     this.count,
                     this.radius
                  );
            }
         }
      }

      @Override
      public void play(Location var1, Player var2) {
         if (NMSHelper.get().getVersion() == 8 && this.effect == Effect.ITEM_BREAK) {
            throw new SecurityException("ITEM_BREAK causes the client to crash on 1.8 (Spigot bug)");
         }

         if (this.data != null && this.data instanceof Color) {
            Color var3 = (Color)this.data;
            float var4 = var3.getRed() <= 0.0 ? Float.MIN_VALUE : var3.getRed() / 255.0F;
            float var5 = var3.getGreen() / 255.0F;
            float var6 = var3.getBlue() / 255.0F;
            int var7 = Math.max(1, this.count);
            if (this.offsetX == 0.0 && this.offsetY == 0.0 && this.offsetZ == 0.0) {
               for (int var9 = 0; var9 < var7; var9++) {
                  var2.spigot()
                     .playEffect(
                        var1,
                        this.effect,
                        0,
                        1,
                        var3 == RAINBOW_COLOR ? ThreadLocalRandom.current().nextFloat() : var4,
                        var3 == RAINBOW_COLOR ? ThreadLocalRandom.current().nextFloat() : var5,
                        var3 == RAINBOW_COLOR ? ThreadLocalRandom.current().nextFloat() : var6,
                        1.0F,
                        0,
                        32
                     );
               }
            } else {
               for (int var8 = 0; var8 < var7; var8++) {
                  var2.spigot()
                     .playEffect(
                        new Location(
                           var1.getWorld(),
                           var1.getX() + (ThreadLocalRandom.current().nextFloat() * 2.0F - 1.0F) * this.offsetX,
                           var1.getY() + (ThreadLocalRandom.current().nextFloat() * 2.0F - 1.0F) * this.offsetY,
                           var1.getZ() + (ThreadLocalRandom.current().nextFloat() * 2.0F - 1.0F) * this.offsetZ
                        ),
                        this.effect,
                        0,
                        1,
                        var3 == RAINBOW_COLOR ? ThreadLocalRandom.current().nextFloat() : var4,
                        var3 == RAINBOW_COLOR ? ThreadLocalRandom.current().nextFloat() : var5,
                        var3 == RAINBOW_COLOR ? ThreadLocalRandom.current().nextFloat() : var6,
                        1.0F,
                        0,
                        32
                     );
               }
            }
         } else if (this.data != null && !(this.data instanceof Integer)) {
            var2.playEffect(var1, this.effect, this.data);
         } else {
            var2.spigot()
               .playEffect(
                  var1,
                  this.effect,
                  (int)this.extra,
                  (Integer)(this.data == null ? 0 : this.data),
                  this.offsetX,
                  this.offsetY,
                  this.offsetZ,
                  this.speed,
                  this.count,
                  this.radius
               );
         }
      }

      @Override
      public String getName() {
         return this.effect.name();
      }

      @Override
      public boolean isInternallyEffect() {
         return true;
      }

      @Override
      public boolean isInternallyParticle() {
         return false;
      }

      @Override
      public void setOffset(float var1, float var2, float var3) {
         this.offsetX = Math.max(0.0F, var1);
         this.offsetY = Math.max(0.0F, var2);
         this.offsetZ = Math.max(0.0F, var3);
      }

      static Object parse(Effect var0, Object var1, boolean var2) {
         if (var1 instanceof Number) {
            return ((Number)var1).intValue();
         }

         if (!(var1 instanceof String)) {
            return 0;
         }

         String var3 = (String)var1;
         if (var2) {
            switch (var0) {
               case COLOURED_DUST:
               case POTION_SWIRL:
               case POTION_SWIRL_TRANSPARENT:
                  Color var8 = VarParticle.getColor(var3);
                  return var8 != null ? var8 : RAINBOW_COLOR;
            }
         }

         if (var0.getData() != null) {
            switch (var0.getData().getSimpleName()) {
               case "Material":
                  Material var6 = Helper.get().getMaterialByName(var3);
                  if (var6 == null) {
                     throw new IllegalArgumentException("Unknown material \"" + var3 + "\"");
                  }

                  if (var6 == Material.AIR) {
                     throw new IllegalArgumentException("Invalid material \"" + var3 + "\"");
                  }

                  return var6;
               case "BlockFace":
                  try {
                     return BlockFace.valueOf(var3);
                  } catch (IllegalArgumentException var7) {
                     throw new IllegalArgumentException("Unknown BlockFace \"" + var3 + "\"");
                  }
               case "MaterialData":
                  return VarParticle.getMaterialData(var3);
            }
         }

         return 0;
      }

      @Generated
      public Effect getEffect() {
         return this.effect;
      }

      @Generated
      public double getExtra() {
         return this.extra;
      }

      @Generated
      public Object getData() {
         return this.data;
      }

      @Generated
      @Override
      public float getOffsetX() {
         return this.offsetX;
      }

      @Generated
      @Override
      public float getOffsetY() {
         return this.offsetY;
      }

      @Generated
      @Override
      public float getOffsetZ() {
         return this.offsetZ;
      }

      @Generated
      public float getSpeed() {
         return this.speed;
      }

      @Generated
      @Override
      public int getCount() {
         return this.count;
      }

      @Generated
      public int getRadius() {
         return this.radius;
      }

      @Generated
      public void setEffect(Effect var1) {
         this.effect = var1;
      }

      @Generated
      public void setExtra(double var1) {
         this.extra = var1;
      }

      @Generated
      public void setData(Object var1) {
         this.data = var1;
      }

      @Generated
      public void setOffsetX(float var1) {
         this.offsetX = var1;
      }

      @Generated
      public void setOffsetY(float var1) {
         this.offsetY = var1;
      }

      @Generated
      public void setOffsetZ(float var1) {
         this.offsetZ = var1;
      }

      @Generated
      public void setSpeed(float var1) {
         this.speed = var1;
      }

      @Generated
      @Override
      public void setCount(int var1) {
         this.count = var1;
      }

      @Generated
      public void setRadius(int var1) {
         this.radius = var1;
      }

      @Generated
      public TypeV8Effect(Effect var1, double var2, Object var4, float var5, float var6, float var7, float var8, int var9, int var10) {
         this.effect = var1;
         this.extra = var2;
         this.data = var4;
         this.offsetX = var5;
         this.offsetY = var6;
         this.offsetZ = var7;
         this.speed = var8;
         this.count = var9;
         this.radius = var10;
      }
   }

   static final class TypeV9Particle extends VarParticle {
      private static final Color MAGIC_COLOR = Color.fromRGB(69, 42, 0);
      private static final Particle[] PARTICLES = Particle.values();
      private Particle particle;
      private int count;
      private float offsetX;
      private float offsetY;
      private float offsetZ;
      private double extra;
      private Object data;

      public TypeV9Particle(Particle var1, int var2, float var3, float var4, float var5, double var6, Object var8) {
         this.particle = var1;
         this.count = var2;
         this.offsetX = var3;
         this.offsetY = var4;
         this.offsetZ = var5;
         this.extra = var6;
         this.data = var8;
      }

      @Override
      public void play(Location var1) {
         if (!this.testLocation(var1)) {
            if (!this.testPlayAsync(var1)) {
               this.play(
                  var1,
                  (var1x, var2, var4, var6, var8, var9, var11, var13, var15, var17) -> var1.getWorld()
                     .spawnParticle(var1x, var2, var4, var6, var8, var9, var11, var13, var15, var17)
               );
            }
         }
      }

      @Override
      public void play(Location var1, Player var2) {
         this.play(
            var1,
            (var1x, var2x, var4, var6, var8, var9, var11, var13, var15, var17) -> var2.spawnParticle(
               var1x, var2x, var4, var6, var8, var9, var11, var13, var15, var17
            )
         );
      }

      private void play(Location var1, VarParticle.TypeV9Particle.Spawner var2) {
         int var3 = NMSHelper.get().getVersion();
         boolean var4 = var3 > 20 || var3 == 20 && NMSHelper.get().getPatchVersion() >= 5;
         if (!var4 && this.data instanceof Color && (NMSHelper.get().getVersion() <= 12 || this.particle != Particle.REDSTONE)) {
            Color var15 = (Color)this.data;
            double var16 = var15.getRed() <= 0.0 ? Float.MIN_VALUE : var15.getRed() / 255.0;
            double var8 = var15.getGreen() / 255.0;
            double var10 = var15.getBlue() / 255.0;
            int var12 = Math.max(1, this.count);
            if (this.offsetX == 0.0 && this.offsetY == 0.0 && this.offsetZ == 0.0) {
               for (int var17 = 0; var17 < var12; var17++) {
                  var2.spawn(
                     this.particle,
                     var1,
                     0,
                     var15 == MAGIC_COLOR ? ThreadLocalRandom.current().nextDouble() : var16,
                     var15 == MAGIC_COLOR ? ThreadLocalRandom.current().nextDouble() : var8,
                     var15 == MAGIC_COLOR ? ThreadLocalRandom.current().nextDouble() : var10,
                     1.0,
                     null
                  );
               }
            } else {
               for (int var13 = 0; var13 < var12; var13++) {
                  var2.spawn(
                     this.particle,
                     var1.getX() + (ThreadLocalRandom.current().nextDouble(2.0) - 1.0) * this.offsetX,
                     var1.getY() + (ThreadLocalRandom.current().nextDouble(2.0) - 1.0) * this.offsetY,
                     var1.getZ() + (ThreadLocalRandom.current().nextDouble(2.0) - 1.0) * this.offsetZ,
                     0,
                     var15 == MAGIC_COLOR ? ThreadLocalRandom.current().nextDouble() : var16,
                     var15 == MAGIC_COLOR ? ThreadLocalRandom.current().nextDouble() : var8,
                     var15 == MAGIC_COLOR ? ThreadLocalRandom.current().nextDouble() : var10,
                     1.0,
                     null
                  );
               }
            }
         } else if (this.data == MAGIC_COLOR) {
            try {
               for (int var5 = 0; var5 < Math.max(1, this.count); var5++) {
                  switch (this.particle.getDataType().getSimpleName()) {
                     case "Color":
                        var2.spawn(this.particle, var1, this.count, this.offsetX, this.offsetY, this.offsetZ, this.extra, randomColor());
                        break;
                     case "DustOptions":
                        var2.spawn(
                           this.particle,
                           var1,
                           this.count,
                           this.offsetX,
                           this.offsetY,
                           this.offsetZ,
                           this.extra,
                           VarParticle.constructDustOptions(randomColor(), 1.0F)
                        );
                        break;
                     case "Spell":
                        var2.spawn(
                           this.particle, var1, this.count, this.offsetX, this.offsetY, this.offsetZ, this.extra, VarParticle.constructSpell(Color.WHITE, 1.0F)
                        );
                        break;
                     default:
                        throw new UnsupportedOperationException();
                  }
               }
            } catch (Exception var14) {
               var14.printStackTrace();
            }
         } else {
            var2.spawn(this.particle, var1, this.count, this.offsetX, this.offsetY, this.offsetZ, this.extra, this.data);
         }
      }

      @Override
      public String getName() {
         return this.particle.name();
      }

      @Override
      public boolean isInternallyEffect() {
         return false;
      }

      @Override
      public boolean isInternallyParticle() {
         return true;
      }

      @Override
      public void setOffset(float var1, float var2, float var3) {
         this.offsetX = Math.max(0.0F, var1);
         this.offsetY = Math.max(0.0F, var2);
         this.offsetZ = Math.max(0.0F, var3);
      }

      static Object parse(Particle var0, String var1) {
         if (var1 == null) {
            if (var0.getDataType() == Void.class) {
               return null;
            }

            var1 = "";
         }

         int var2 = NMSHelper.get().getVersion();
         Object var3 = null;
         if (var2 <= 12 && var0 == Particle.REDSTONE) {
            Color var10 = VarParticle.getColor(var1);
            return var10 != null ? var10 : MAGIC_COLOR;
         }

         if (var0 != Particle.SPELL_MOB && !var0.name().equals("SPELL_MOB_AMBIENT")) {
            switch (var0.getDataType().getSimpleName()) {
               case "DustOptions":
                  String[] var14 = Helper.get().split(var1, ':');
                  Color var15 = VarParticle.getColor(var14[0]);
                  if (var15 == null) {
                     return MAGIC_COLOR;
                  }

                  var3 = VarParticle.constructDustOptions(var15, var14.length >= 2 ? Float.parseFloat(var14[1]) : 1.0F);
                  break;
               case "ItemStack":
                  ItemStack var13 = Helper.get().parseItemStack(var1);
                  if (var13 == null) {
                     throw new IllegalArgumentException("Unknown item \"" + var1 + "\"");
                  }

                  var3 = var13;
                  break;
               case "BlockData":
                  Material var11 = Helper.get().getMaterialByName(var1);
                  if (var11 == null) {
                     throw new IllegalArgumentException("Unknown material \"" + var1 + "\"");
                  }

                  if (var11 == Material.AIR) {
                     throw new IllegalArgumentException("Invalid material \"" + var1 + "\"");
                  }

                  var11 = Helper.get().getBlockVariant(var11);
                  try {
                     var3 = Material.class.getMethod("createBlockData").invoke(var11);
                  } catch (Throwable var12) {
                     throw sneakyThrow(var12);
                  }
                  break;
               case "MaterialData":
                  return VarParticle.getMaterialData(var1);
               case "Float":
                  return Float.parseFloat(var1);
               case "Integer":
                  return Integer.parseInt(var1);
               case "Spell":
                  String[] var6 = Helper.get().split(var1, ':');
                  Color var7 = VarParticle.getColor(var6[0]);
                  if (var7 == null) {
                     return MAGIC_COLOR;
                  }

                  var3 = VarParticle.constructSpell(var7, var6.length >= 2 ? Float.parseFloat(var6[1]) : 1.0F);
                  break;
               default:
                  var3 = null;
            }

            if (var3 != null && !var0.getDataType().isAssignableFrom(var3.getClass()) || var3 == null && var0.getDataType() != Void.class) {
               throw new IllegalArgumentException(
                  "Failed to spawn particle \""
                     + var0.name()
                     + "\": Expects data of type "
                     + var0.getDataType().getSimpleName()
                     + " (got "
                     + (var3 == null ? "nothing" : var3.getClass().getSimpleName())
                     + ")"
               );
            } else {
               return var3;
            }
         } else {
            Color var4 = VarParticle.getColor(var1);
            return var4 != null ? var4 : MAGIC_COLOR;
         }
      }

      @Nullable
      static Particle getByName(String var0) {
         for (Particle var4 : PARTICLES) {
            if (var4.name().equals(var0)) {
               return var4;
            }
         }

         return null;
      }

      private static Color randomColor() {
         return Color.fromRGB(ThreadLocalRandom.current().nextInt(256), ThreadLocalRandom.current().nextInt(256), ThreadLocalRandom.current().nextInt(256));
      }

      @Generated
      public Particle getParticle() {
         return this.particle;
      }

      @Generated
      @Override
      public int getCount() {
         return this.count;
      }

      @Generated
      @Override
      public float getOffsetX() {
         return this.offsetX;
      }

      @Generated
      @Override
      public float getOffsetY() {
         return this.offsetY;
      }

      @Generated
      @Override
      public float getOffsetZ() {
         return this.offsetZ;
      }

      @Generated
      public double getExtra() {
         return this.extra;
      }

      @Generated
      public Object getData() {
         return this.data;
      }

      @Generated
      public void setParticle(Particle var1) {
         this.particle = var1;
      }

      @Generated
      @Override
      public void setCount(int var1) {
         this.count = var1;
      }

      @Generated
      public void setOffsetX(float var1) {
         this.offsetX = var1;
      }

      @Generated
      public void setOffsetY(float var1) {
         this.offsetY = var1;
      }

      @Generated
      public void setOffsetZ(float var1) {
         this.offsetZ = var1;
      }

      @Generated
      public void setExtra(double var1) {
         this.extra = var1;
      }

      @Generated
      public void setData(Object var1) {
         this.data = var1;
      }

      interface Spawner {
         void spawn(Particle var1, double var2, double var4, double var6, int var8, double var9, double var11, double var13, double var15, Object var17);

         default void spawn(Particle var1, Location var2, int var3, double var4, double var6, double var8, double var10, Object var12) {
            this.spawn(var1, var2.getX(), var2.getY(), var2.getZ(), var3, var4, var6, var8, var10, var12);
         }
      }
   }
}
