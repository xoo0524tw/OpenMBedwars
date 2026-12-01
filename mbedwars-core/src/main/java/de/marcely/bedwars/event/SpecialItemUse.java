package de.marcely.bedwars.event;

import de.marcely.bedwars.core.Registry.PluginEntry;
import de.marcely.bedwars.api.event.player.PlayerUseSpecialItemEvent;
import de.marcely.bedwars.api.game.specialitem.SpecialItem;
import de.marcely.bedwars.api.game.specialitem.SpecialItemUseSession;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import java.util.Optional;
import java.util.function.Consumer;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import de.marcely.bedwars.arena.Arena;
import de.marcely.bedwars.compat.Version;
import de.marcely.bedwars.core.Registry;

public final class SpecialItemUse {
   public static boolean tryUse(Player var0, Arena var1, @Nullable Block var2, @Nullable BlockFace var3, ItemMeta var4, ItemStack var5, boolean var6, boolean var7) {
      String var8 = Version.getHandler().getCustomTag(var4, "id").asString();
      Optional var9 = Registry.SPECIAL_ITEM.get(var8);
      if (!var9.isPresent()) {
         return var7;
      }

      SpecialItem var10 = (SpecialItem)((PluginEntry)var9.get()).get();
      return use(var10, var0, var1, var2, var3, var5, var6);
   }

   public static boolean use(SpecialItem var0, Player var1, Arena var2, @Nullable Block var3, @Nullable BlockFace var4, ItemStack var5, boolean var6) {
      PlayerUseSpecialItemEvent var7 = new PlayerUseSpecialItemEvent(var1, var0, var2.getApiArena(), var5, var6, var3, var4, var1.getGameMode() != GameMode.CREATIVE);
      Bukkit.getPluginManager().callEvent(var7);
      if (var7.isCancelled()) {
         return var7.isNaturalInteractionCancelled();
      }

      SpecialItemUseSession var8 = null;

      try {
         var8 = var0.getHandler().openSession(var7);
         if (var8 != null && var8.isActive()) {
            var2.getActiveSpecialItemSessions().add(var8);
         }
      } catch (Throwable var13) {
         var13.printStackTrace();
      }

      if (var8 != null) {
         for (Consumer var10 : var7.getSessionListeners()) {
            try {
               var10.accept(var8);
            } catch (Throwable var12) {
               var12.printStackTrace();
            }
         }
      }

      return var7.isNaturalInteractionCancelled();
   }
}
