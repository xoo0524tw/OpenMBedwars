package de.marcely.bedwars.config;

import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.VarSound;
import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.Collection;
import java.util.function.Consumer;
import java.util.stream.Collectors;
import lombok.Generated;
import org.bukkit.Sound;
import de.marcely.bedwars.compat.BukkitUtil;
import de.marcely.bedwars.core.Console;

@de.marcely.bedwars.annotation.DontObfuscate.a
public final class Sounds {
   public static VarSound COUNTDOWN_COUNTING = createSound("ITEM_FLINTANDSTEEL_USE");
   public static VarSound COUNTDOWN_DONECOUNTING = createSound("ENTITY_PLAYER_LEVELUP");
   public static VarSound BED_DESTROY = createSound("ENTITY_WITHER_DEATH", 2.0F);
   public static VarSound BED_DESTROY_ENEMY = createSound("ENTITY_WITHER_DEATH");
   public static VarSound TEAM_ELIMINATED = createSound("ENTITY_ENDERDRAGON_HURT");
   public static VarSound SETUPGUI_CLICK_SWITCH = createSound("UI_BUTTON_CLICK", 1.7F, 1.2F);
   public static VarSound SETUPGUI_CLICK_PRIMARY = createSound("ENTITY_CHICKEN_EGG", 2.0F, 0.5F);
   public static VarSound SETUPGUI_CLICK_PREVIOUS = createSound("BLOCK_WOOL_BREAK", 2.0F);
   public static VarSound SETUPGUI_CLICK_CREATE = createSound("ENTITY_PLAYER_LEVELUP", 1.4F, 0.3F);
   public static VarSound SETUPGUI_CLICK_DESTROY = createSound("ENTITY_ITEM_BREAK", 0.7F);
   public static VarSound SETUPGUI_SUCCESS = createSound("BLOCK_NOTE_BLOCK_SNARE", 2.0F, 0.8F);
   public static VarSound SETUPGUI_FAILURE = createSound("BLOCK_NOTE_BLOCK_BASS", 0.7F);
   public static VarSound SETUPTOOL_ACTIVATE = createSound("BLOCK_WOODEN_DOOR_OPEN", 1.4F, 0.7F);
   public static VarSound SETUPTOOL_DEACTIVATE = createSound("BLOCK_WOODEN_DOOR_CLOSE", 1.3F, 0.7F);
   public static VarSound VILLAGERSHOP_OPEN = createSound("UI_BUTTON_CLICK");
   public static VarSound VILLAGERSHOP_CLICK_PAGE = createSound("UI_BUTTON_CLICK", 1.05F);
   public static VarSound VILLAGERSHOP_BUYFAIL_ONETIMEPURCHASE = createSound("BLOCK_NOTE_BLOCK_BASEDRUM");
   public static VarSound VILLAGERSHOP_BUYFAIL_TOOFEWMATERIALS = createSound("BLOCK_NOTE_BASS");
   public static VarSound VILLAGERSHOP_BUYFAIL_NO_INVENTORY_SPACE = createSound("BLOCK_NOTE_BASS");
   public static VarSound VILLAGERSHOP_BUYFAIL_INSUFFICIENT_PERMISSIONS = createSound("BLOCK_NOTE_HARP");
   public static VarSound VILLAGERSHOP_BUYFAIL_BUYGROUP = createSound("BLOCK_NOTE_BLOCK_BASEDRUM");
   public static VarSound VILLAGERSHOP_BUYFAIL_NOT_IN_RUNNING_ARENA = createSound("BLOCK_NOTE_BLOCK_BASEDRUM");
   public static VarSound VILLAGERSHOP_BUYSUCCESS = createSound("ENTITY_ITEM_PICKUP");
   public static VarSound UPGRADESHOP_OPEN = createSound("UI_BUTTON_CLICK", 2.0F);
   public static VarSound UPGRADESHOP_BUYFAIL_TOOFEWMATERIALS = createSound("BLOCK_NOTE_BASS");
   public static VarSound UPGRADESHOP_BUYFAIL_MAXLEVEL = createSound("BLOCK_NOTE_BLOCK_BASEDRUM");
   public static VarSound UPGRADESHOP_BUYSUCCESS = createSound("ENTITY_ITEM_PICKUP", 2.0F);
   public static VarSound SPECTATOR_LEAVE = createSound("ENTITY_CHICKEN_EGG", 2.0F);
   public static VarSound SPECTATOR_BORDER = createSound("BLOCK_NOTE_BASEDRUM");
   public static VarSound SPECTATOR_TELEPORT_OPEN = createSound("ENTITY_HORSE_BREATHE", 2.0F);
   public static VarSound SPECTATOR_TELEPORT_USE = createSound("ITEM_FIRECHARGE_USE", 2.0F);
   public static VarSound SPECTATOR_CHANGE_SPEED = createSound("ENTITY_HORSE_SADDLE");
   public static VarSound SPECTATOR_CHANGE_ARENA = createSound("BLOCK_PORTAL_TRIGGER", 2.0F);
   public static VarSound SPECTATOR_CHANGE_ARENA_FAIL = createSound("ENTITY_HORSE_JUMP");
   public static VarSound EXTRAITEM_TELEPORTER_USE = createSound("ENTITY_CHICKEN_EGG");
   public static VarSound EXTRAITEM_TNTSHEEP_FUSE = createSound("ENTITY_TNT_PRIMED");
   public static VarSound EXTRAITEM_MINISHOP_USE = createSound("ENTITY_EXPERIENCE_ORB_PICKUP");
   public static VarSound EXTRAITEM_RESCUEPLATFORM_USE = createSound("BLOCK_LAVA_EXTINGUISH");
   public static VarSound EXTRAITEM_RESCUEPLATFORM_AUTOBREAK = createSound("BLOCK_SLIME_BREAK");
   public static VarSound EXTRAITEM_FIREBALL_USE = createSound("ITEM_FIRECHARGE_USE");
   public static VarSound LOBBY_LEAVE = createSound("ENTITY_CHICKEN_EGG", 2.0F);
   public static VarSound LOBBY_ACHIEVEMENTS_OPEN = createSound("ENTITY_CHICKEN_EGG");
   public static VarSound LOBBY_ACHIEVEMENTS_CLICK = createSound("BLOCK_NOTE_BASS", 2.0F);
   public static VarSound LOBBY_FORCESTART = createSound("ENTITY_CAT_HISS");
   public static VarSound LOBBY_SELECTTEAM_OPEN = createSound("ENTITY_FIREWORK_BLAST", 2.0F);
   public static VarSound LOBBY_SELECTTEAM_SELECT = createSound("ENTITY_SHEEP_AMBIENT", 2.0F);
   public static VarSound LOBBY_SELECTTEAM_UNDO = createSound("ENTITY_HORSE_JUMP", 0.7F);
   public static VarSound LOBBY_SELECTTEAM_ALREADYSELECTED = createSound("BLOCK_NOTE_BASS");
   public static VarSound LOBBY_SELECTTEAM_FULL = createSound("BLOCK_NOTE_BASS");
   public static VarSound LOBBY_VOTEARENA_OPEN = createSound("ENTITY_FIREWORK_BLAST");
   public static VarSound LOBBY_VOTEARENA_VOTE = createSound("ENTITY_PLAYER_LEVELUP", 2.0F);
   public static VarSound LOBBY_VOTEARENA_ALREADYVOTED = createSound("BLOCK_NOTE_BASS");
   public static VarSound LOBBY_VOTEARENA_NOTVOTEABLE = createSound("BLOCK_NOTE_BASS");
   public static VarSound LOBBY_OUTOFMAP = createSound("ENTITY_CAT_HISS", 2.0F);
   public static VarSound ACHIEVEMENT_GET = createSound("ENTITY_PLAYER_LEVELUP");
   public static VarSound PLAYERDEATH_EFFECT = createSound("BLOCK_LAVA_EXTINGUISH", 1.0F, 0.6F);
   public static VarSound TRAP_CAUSE = createSound("ENTITY_ITEM_BREAK");
   public static VarSound TRAP_OWNER = createSound("ENTITY_GHAST_WARN", 2.0F);
   public static VarSound BRIDGE_BUILD = createSound("BLOCK_STONE_BREAK");
   public static VarSound TELEPORTER_COUNTING = createSound("BLOCK_NOTE_BELL", 2.0F);
   public static VarSound ENTITY_VILLAGER_DEATH = createSound("ENTITY_VILLAGER_DEATH");
   public static VarSound ENTITY_PLAYER_HURT = createSound("ENTITY_PLAYER_HURT");
   public static VarSound ENTITY_PLAYER_DEATH = createSound("ENTITY_PLAYER_DEATH");
   public static VarSound ENTITY_ARMOR_STAND_HIT = createSound("ENTITY_ARMOR_STAND_HIT");
   public static VarSound ENTITY_ARMOR_STAND_BREAK = createSound("ENTITY_ARMOR_STAND_BREAK");
   public static VarSound TIMER_ENDING = createSound("BLOCK_NOTE_BASS");
   public static VarSound FIREBALL_OUT_OF_BOUNDS = createSound("ENTITY_GENERIC_EXPLODE", 0.7F);
   private static final VarSound INACTIVE = VarSound.fromCustom("");

   private Sounds() {
   }

   public static Collection<Sounds.SoundEntry> getAll() {
      return Arrays.stream(Sounds.class.getFields()).filter(var0 -> var0.getType() == VarSound.class).map(Sounds::createEntry).collect(Collectors.toList());
   }

   @Nullable
   public static Sounds.SoundEntry getById(String var0) {
      try {
         Field var1 = Sounds.class.getField(var0.toUpperCase().replace('-', '_'));
         return var1.getType() != VarSound.class ? null : createEntry(var1);
      } catch (Exception var2) {
         return null;
      }
   }

   private static Sounds.SoundEntry createEntry(Field var0) {
      try {
         return new Sounds.SoundEntry(var0.getName().replace('_', '-').toLowerCase(), (VarSound)var0.get(null), var1 -> {
            try {
               var0.set(null, var1);
            } catch (IllegalAccessException var3) {
               throw new RuntimeException(var3);
            }
         });
      } catch (IllegalAccessException var2) {
         throw new RuntimeException(var2);
      }
   }

   private static VarSound createSound(String var0) {
      return createSound(var0, 1.0F, 1.0F);
   }

   private static VarSound createSound(String var0, float var1) {
      return createSound(var0, var1, 1.0F);
   }

   private static VarSound createSound(String var0, float var1, float var2) {
      Sound var3 = BukkitUtil.parseSound(var0);
      if (var3 == null) {
         Console.warn("Unable to parse default sound \"" + var0 + "\"");
         return INACTIVE;
      } else {
         VarSound var4 = VarSound.from(var3);
         var4.setPitch(var1);
         var4.setVolume(var2);
         return var4;
      }
   }

   @Generated
   public static VarSound getInactiveSound() {
      return INACTIVE;
   }

   static {
      INACTIVE.setActive(false);
   }

   public static final class SoundEntry {
      private final String id;
      private final VarSound sound;
      private final Consumer<VarSound> setter;

      @Generated
      public SoundEntry(String var1, VarSound var2, Consumer<VarSound> var3) {
         this.id = var1;
         this.sound = var2;
         this.setter = var3;
      }

      @Generated
      public String getId() {
         return this.id;
      }

      @Generated
      public VarSound getSound() {
         return this.sound;
      }

      @Generated
      public Consumer<VarSound> getSetter() {
         return this.setter;
      }

      @Generated
      @Override
      public boolean equals(Object var1) {
         if (var1 == this) {
            return true;
         }

         if (!(var1 instanceof Sounds.SoundEntry)) {
            return false;
         }

         Sounds.SoundEntry var2 = (Sounds.SoundEntry)var1;
         String var3 = this.getId();
         String var4 = var2.getId();
         if (var3 == null ? var4 == null : var3.equals(var4)) {
            VarSound var5 = this.getSound();
            VarSound var6 = var2.getSound();
            if (var5 == null ? var6 == null : var5.equals(var6)) {
               Consumer var7 = this.getSetter();
               Consumer var8 = var2.getSetter();
               return var7 == null ? var8 == null : var7.equals(var8);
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
         String var3 = this.getId();
         var2 = var2 * 59 + (var3 == null ? 43 : var3.hashCode());
         VarSound var4 = this.getSound();
         var2 = var2 * 59 + (var4 == null ? 43 : var4.hashCode());
         Consumer var5 = this.getSetter();
         return var2 * 59 + (var5 == null ? 43 : var5.hashCode());
      }

      @Generated
      @Override
      public String toString() {
         return "Sounds.SoundField(id=" + this.getId() + ", sound=" + this.getSound() + ", replacement=" + this.getSetter() + ")";
      }
   }
}
