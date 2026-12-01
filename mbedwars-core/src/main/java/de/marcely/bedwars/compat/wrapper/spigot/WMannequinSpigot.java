package de.marcely.bedwars.compat.wrapper.spigot;

import com.google.common.collect.ArrayListMultimap;
import com.mojang.authlib.GameProfile;
import com.mojang.authlib.properties.Property;
import com.mojang.authlib.properties.PropertyMap;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.Skin;
import java.util.UUID;
import lombok.Generated;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Mannequin;
import org.bukkit.entity.Pose;
import org.bukkit.entity.model.PlayerModelPart;
import org.bukkit.profile.PlayerProfile;
import de.marcely.bedwars.nms.NMSEntityHandler;
import de.marcely.bedwars.nms.NMSEntityHandler21R6;
import de.marcely.bedwars.compat.wrapper.WMannequin;

public final class WMannequinSpigot implements WMannequin {
   private static final PlayerModelPart[] ALL_MODEL_PARTS = PlayerModelPart.values();
   private final Mannequin mannequin;
   private final NMSEntityHandler21R6 entityHandler;
   private volatile Pose pose = Pose.STANDING;

   public void hideDescription() {
      this.mannequin.setHideDescription(true);
   }

   public void showAllSkinParts() {
      for (PlayerModelPart var4 : ALL_MODEL_PARTS) {
         this.mannequin.setModelPartShown(var4, true);
      }
   }

   public void resetProfile() {
      this.mannequin.setPlayerProfile(null);
   }

   public void setProfile(UUID var1, String var2, Skin var3) {
      GameProfile var4 = buildGameProfile(var1, var2, var3);
      PlayerProfile var5 = this.entityHandler.toPlayerProfile(var4);
      this.mannequin.setPlayerProfile(var5);
   }

   public void setPose(Pose var1) {
      this.mannequin.setPose(var1);
      this.pose = var1;
   }

   public static WMannequin wrap(Entity var0, NMSEntityHandler var1) {
      return new WMannequinSpigot((Mannequin)var0, (NMSEntityHandler21R6)var1);
   }

   private static GameProfile buildGameProfile(UUID var0, String var1, @Nullable Skin var2) {
      if (var2 == null) {
         return new GameProfile(var0, var1);
      }

      ArrayListMultimap var3 = ArrayListMultimap.create(1, 1);
      var3.put("textures", new Property("textures", var2.getTexture(), var2.getSignature()));
      return new GameProfile(var0, var1, new PropertyMap(var3));
   }

   @Generated
   private WMannequinSpigot(Mannequin var1, NMSEntityHandler21R6 var2) {
      this.mannequin = var1;
      this.entityHandler = var2;
   }

   @Generated
   public Pose getPose() {
      return this.pose;
   }
}
