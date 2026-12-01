package de.marcely.bedwars.api.hook;

import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import org.bukkit.entity.Player;

public interface NicknamingHook extends Hook {
   default HookCategory getCategory() {
      return HookCategory.NICKNAMING;
   }

   default boolean hasNickname(Player var1) {
      return this.getNickname(var1) != null;
   }

   @Nullable
   String getNickname(Player var1);

   @Nullable
   String getRealName(Player var1);
}
