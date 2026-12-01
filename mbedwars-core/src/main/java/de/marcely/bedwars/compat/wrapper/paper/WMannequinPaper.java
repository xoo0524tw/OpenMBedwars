package de.marcely.bedwars.compat.wrapper.paper;

import com.destroystokyo.paper.SkinParts;
import com.destroystokyo.paper.profile.ProfileProperty;
import de.marcely.bedwars.tools.Skin;
import io.papermc.paper.datacomponent.item.ResolvableProfile;
import java.util.UUID;
import lombok.Generated;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Mannequin;
import org.bukkit.entity.Pose;
import de.marcely.bedwars.compat.wrapper.WMannequin;

public final class WMannequinPaper implements WMannequin {
   private final Mannequin mannequin;
   private volatile Pose pose = Pose.STANDING;

   public void hideDescription() {
      this.mannequin.setDescription(null);
   }

   public void showAllSkinParts() {
      this.mannequin.setSkinParts(SkinParts.allParts());
   }

   public void resetProfile() {
      this.mannequin.setProfile(Mannequin.defaultProfile());
   }

   public void setProfile(UUID var1, String var2, Skin var3) {
      ResolvableProfile var4 = (ResolvableProfile)ResolvableProfile.resolvableProfile()
         .uuid(var1)
         .name(var2)
         .addProperty(new ProfileProperty("textures", var3.getTexture(), var3.getSignature()))
         .build();
      this.mannequin.setProfile(var4);
   }

   public void setPose(Pose var1) {
      this.mannequin.setPose(var1, true);
      this.pose = var1;
   }

   public static WMannequin wrap(Entity var0) {
      return new WMannequinPaper((Mannequin)var0);
   }

   @Generated
   private WMannequinPaper(Mannequin var1) {
      this.mannequin = var1;
   }

   @Generated
   public Pose getPose() {
      return this.pose;
   }
}
