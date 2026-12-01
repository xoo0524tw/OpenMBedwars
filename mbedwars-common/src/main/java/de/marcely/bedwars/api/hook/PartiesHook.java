package de.marcely.bedwars.api.hook;

import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.Validate;
import java.util.Collection;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Consumer;
import org.bukkit.entity.Player;

public interface PartiesHook extends Hook {
   default HookCategory getCategory() {
      return HookCategory.PARTIES;
   }

   void getMember(UUID var1, Consumer<Optional<PartiesHook.Member>> var2);

   default void getMember(Player var1, Consumer<Optional<PartiesHook.Member>> var2) {
      Validate.notNull(var1, "player");
      this.getMember(var1.getUniqueId(), var2);
   }

   interface Member {
      PartiesHook.Party getParty();

      UUID getUniqueId();

      String getUsername();

      boolean isLeader();
   }

   interface Party {
      Collection<PartiesHook.Member> getMembers(boolean var1);

      Collection<PartiesHook.Member> getLeaders();

      @Nullable
      default PartiesHook.Member getMember(UUID var1) {
         Validate.notNull(var1, "playerUUID");

         for (PartiesHook.Member var3 : this.getMembers(true)) {
            if (var3.getUniqueId().equals(var1)) {
               return var3;
            }
         }

         return null;
      }
   }
}
