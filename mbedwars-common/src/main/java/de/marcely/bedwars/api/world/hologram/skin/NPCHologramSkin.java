package de.marcely.bedwars.api.world.hologram.skin;

import de.marcely.bedwars.api.unsafe.BedwarsAPILayer;
import de.marcely.bedwars.api.world.hologram.HologramSkin;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.Skin;
import java.util.Optional;
import java.util.function.Consumer;
import org.bukkit.entity.Player;

public interface NPCHologramSkin extends HologramSkin, BukkitEntitySkin, DamageableSkin, EquippableSkin {
   @Deprecated
   void setSkin(String var1, String var2);

   void setSkin(Skin var1);

   void resetSkin();

   boolean hasSkin();

   @Deprecated
   @Nullable
   String getSkinTexture();

   @Deprecated
   @Nullable
   String getSkinSignature();

   @Nullable
   Skin getSkin();

   void setPlayerSpecificSkinSupplier(@Nullable NPCHologramSkin.PlayerSpecificSkinSupplier var1);

   boolean hasPlayerSpecificSkinSupplier();

   void updatePlayerSpecificSkins();

   boolean updatePlayerSpecificSkin(Player var1);

   @Nullable
   NPCHologramSkin.PlayerSpecificSkinSupplier getPlayerSpecificSkinSupplier();

   void setSelfSkinSupplier();

   void setSneaking(boolean var1);

   boolean isSneaking();

   static NPCHologramSkin.InternalType getInternalType() {
      return BedwarsAPILayer.INSTANCE.getNPCInternalType();
   }

   enum InternalType {
      PLAYER,
      MANNEQUIN;
   }

   interface PlayerSpecificSkinSupplier {
      void getSkin(Player var1, Consumer<Optional<Skin>> var2);
   }
}
