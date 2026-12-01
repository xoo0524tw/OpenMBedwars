package de.marcely.bedwars.hologram.entity;

import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.Either;
import de.marcely.bedwars.tools.Skin;
import java.util.UUID;
import de.marcely.bedwars.core.Service;
import de.marcely.bedwars.hologram.packet.PacketHologramParameters;

public final class NPCParameters extends PacketHologramParameters {
   @Nullable
   public UUID skinUuid;

   public NPCParameters skinUuid(@Nullable UUID var1) {
      this.skinUuid = var1;
      return this;
   }

   public void applyTo(NPC var1) {
      if (this.skinUuid != null && !var1.hasPlayerSpecificSkinSupplier()) {
         Service.skinFetcher.fetchAsync(Either.left(this.skinUuid), var1x -> {
            if (var1x.isPresent() && !var1.hasSkin()) {
               var1.setSkin((Skin)var1x.get());
            }
         });
      }
   }
}
