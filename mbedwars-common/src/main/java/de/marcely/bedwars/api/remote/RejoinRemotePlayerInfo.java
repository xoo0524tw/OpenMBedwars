package de.marcely.bedwars.api.remote;

import de.marcely.bedwars.api.arena.QuitPlayerMemory;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.Validate;

public final class RejoinRemotePlayerInfo implements Cloneable {
   private RemotePlayer player;
   private QuitPlayerMemory memory;

   public RejoinRemotePlayerInfo setPlayer(RemotePlayer var1) {
      Validate.notNull(var1, "player");
      this.player = var1;
      return this;
   }

   @Nullable
   public RemotePlayer getPlayer() {
      return this.player;
   }

   public RejoinRemotePlayerInfo setMemory(@Nullable QuitPlayerMemory var1) {
      this.memory = var1;
      return this;
   }

   @Nullable
   public QuitPlayerMemory getMemory() {
      return this.memory;
   }
}
