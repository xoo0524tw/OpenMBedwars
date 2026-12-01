package de.marcely.bedwars.game;

import de.marcely.bedwars.game.location.XYZYPW;
import java.io.Serializable;

@Deprecated
public class IEntity implements Serializable {
   private static final long serialVersionUID = 1L;
   public IEntity.IEntityType type;
   public XYZYPW loc;
   public Object[] param;

   public enum IEntityType {
      Dealer,
      Hub,
      TeamSelect,
      UpgradeDealer;
   }
}
