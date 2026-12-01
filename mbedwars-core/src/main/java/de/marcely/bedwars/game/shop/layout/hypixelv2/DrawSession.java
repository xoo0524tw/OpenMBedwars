package de.marcely.bedwars.game.shop.layout.hypixelv2;

import de.marcely.bedwars.arena.Arena;
import de.marcely.bedwars.api.impl.shop.ImplBuyGroup;
import de.marcely.bedwars.arena.stats.PlayerRecord;
import de.marcely.bedwars.api.game.shop.layout.ShopLayoutHandler.OpenEvent;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.gui.type.ChestGUI;
import java.util.Collections;
import java.util.Map;
import org.bukkit.entity.Player;

final class DrawSession {
   final ChestGUI gui;
   final OpenEvent event;
   final Player player;
   @Nullable
   final Arena arena;
   @Nullable
   final PlayerRecord playerRecord;
   final Map<ImplBuyGroup, Integer> buyGroupState;

   DrawSession(ChestGUI var1, OpenEvent var2) {
      this.gui = var1;
      this.event = var2;
      this.player = var2.getPlayer();
      if (var2.getArena() != null) {
         this.arena = (Arena)var2.getArena().getNative();
         this.playerRecord = this.arena.getPlayersHandler().getRecord(this.player);
      } else {
         this.arena = null;
         this.playerRecord = null;
      }

      if (this.playerRecord != null) {
         Map var3 = this.playerRecord.getBuyGroupLevels();
         if (var3 != null) {
            this.buyGroupState = var3;
         } else {
            this.buyGroupState = Collections.emptyMap();
         }
      } else {
         this.buyGroupState = Collections.emptyMap();
      }
   }
}
