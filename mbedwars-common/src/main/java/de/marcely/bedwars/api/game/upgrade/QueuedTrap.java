package de.marcely.bedwars.api.game.upgrade;

import de.marcely.bedwars.tools.Validate;
import java.util.UUID;
import org.bukkit.OfflinePlayer;

public final class QueuedTrap {
   private final UpgradeLevel level;
   private final UUID buyerUUID;

   public QueuedTrap(UpgradeLevel var1, OfflinePlayer var2) {
      this(var1, var2.getUniqueId());
   }

   public QueuedTrap(UpgradeLevel var1, UUID var2) {
      Validate.notNull(var1, "level");
      Validate.notNull(var2, "buyerUUID");
      Validate.isTrue(var1.isTrap(), "upgrade must be a trap");
      this.level = var1;
      this.buyerUUID = var2;
   }

   public UpgradeLevel getLevel() {
      return this.level;
   }

   public UUID getBuyerUUID() {
      return this.buyerUUID;
   }
}
