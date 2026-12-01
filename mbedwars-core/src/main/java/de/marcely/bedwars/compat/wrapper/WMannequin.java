package de.marcely.bedwars.compat.wrapper;

import de.marcely.bedwars.tools.Skin;
import java.util.UUID;
import org.bukkit.entity.Pose;

public interface WMannequin {
   void hideDescription();

   void showAllSkinParts();

   void resetProfile();

   void setProfile(UUID var1, String var2, Skin var3);

   void setPose(Pose var1);

   Pose getPose();
}
