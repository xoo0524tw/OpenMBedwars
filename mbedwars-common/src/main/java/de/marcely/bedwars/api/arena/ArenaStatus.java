package de.marcely.bedwars.api.arena;

import de.marcely.bedwars.api.unsafe.ArenaStatusWrapper;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import java.util.Locale;
import org.bukkit.command.CommandSender;

public enum ArenaStatus {
   STOPPED,
   LOBBY,
   RUNNING,
   RESETTING,
   END_LOBBY;

   public final ArenaStatusWrapper wrapper = null;
   private final String id = this.name().toLowerCase(Locale.ENGLISH);

   public String getId() {
      return this.id;
   }

   public String getSignName() {
      return this.wrapper.getSignName(null);
   }

   public String getSignName(@Nullable CommandSender var1) {
      return this.wrapper.getSignName(var1);
   }

   public boolean isLobby() {
      switch (this) {
         case LOBBY:
         case END_LOBBY:
            return true;
         default:
            return false;
      }
   }

   public boolean canHavePlayers() {
      switch (this) {
         case LOBBY:
         case RUNNING:
         case END_LOBBY:
            return true;
         case RESETTING:
         default:
            return false;
      }
   }

   @Nullable
   public static ArenaStatus fromId(String var0) {
      var0 = var0.toLowerCase();

      for (ArenaStatus var4 : values()) {
         if (var4.getId().equals(var0)) {
            return var4;
         }
      }

      return null;
   }
}
