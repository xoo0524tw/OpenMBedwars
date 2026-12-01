package de.marcely.bedwars.compat.wrapper;

import java.util.function.Consumer;
import org.bukkit.entity.Entity;
import org.bukkit.event.EventPriority;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.Plugin;
import de.marcely.bedwars.compat.Version;
import de.marcely.bedwars.config.ConfigValue;
import de.marcely.bedwars.core.Console;
import de.marcely.bedwars.compat.wrapper.paper.WAsyncChatEventPaper;
import de.marcely.bedwars.compat.wrapper.paper.WItemLorePaper;
import de.marcely.bedwars.compat.wrapper.paper.WMannequinPaper;
import de.marcely.bedwars.compat.wrapper.paper.WScoreboardPaper;
import de.marcely.bedwars.compat.wrapper.paper.WWorldPaper;
import de.marcely.bedwars.compat.wrapper.spigot.WAsyncChatEventSpigot;
import de.marcely.bedwars.compat.wrapper.spigot.WItemLoreSpigot;
import de.marcely.bedwars.compat.wrapper.spigot.WMannequinSpigot;
import de.marcely.bedwars.compat.wrapper.spigot.WScoreboardSpigot;
import de.marcely.bedwars.compat.wrapper.spigot.WWorldSpigot;

public final class Wrappers {
   private static final WScoreboard SCOREBOARD = createScoreboard();
   private static final WWorld WORLD = createWorld();

   public static WMannequin wrapMannequin(Entity var0) {
      return Version.getInfo().isPaper() ? WMannequinPaper.wrap(var0) : WMannequinSpigot.wrap(var0, Version.getEntityHandler());
   }

   public static WScoreboard scoreboard() {
      return SCOREBOARD;
   }

   public static WWorld world() {
      return WORLD;
   }

   public static WItemLore wrapLore(ItemMeta var0) {
      return Version.getInfo().isPaper() && Version.getInfo().isAtLeast(Version.R3_16) ? WItemLorePaper.fromMeta(var0) : WItemLoreSpigot.fromMeta(var0);
   }

   public static WItemLore createEmptyLore(ItemMeta var0) {
      return Version.getInfo().isPaper() && Version.getInfo().isAtLeast(Version.R3_16) ? WItemLorePaper.createEmpty(var0) : WItemLoreSpigot.createEmpty(var0);
   }

   public static WAbstractEventListener<WAsyncChatEvent> createChatListener(Consumer<WAsyncChatEvent> var0, Plugin var1, EventPriority var2) {
      switch (ConfigValue.chat_event) {
         case PAPER_ASYNC_CHAT:
            if (Version.getInfo().isPaper() && Version.getInfo().isAtLeast(Version.R3_16)) {
               return new WAsyncChatEventPaper(var0, var1, var2);
            } else {
               Console.infoConfig("Main", "\"chat-event\" set to PAPER_ASYNC_CHAT, although not supported on this server. Falling back to SPIGOT_ASYNC_PLAYER_CHAT");
            }
         case SPIGOT_ASYNC_PLAYER_CHAT:
            return new WAsyncChatEventSpigot(var0, var1, var2);
         default:
            throw new IllegalStateException();
      }
   }

   private static WScoreboard createScoreboard() {
      return Version.getInfo().isPaper() && Version.getInfo().isNewerThan(Version.R1_20) ? WScoreboardPaper.create() : WScoreboardSpigot.create();
   }

   private static WWorld createWorld() {
      return Version.getInfo().isPaper() && Version.getInfo().isNewerThan(Version.R6_21) ? WWorldPaper.create() : WWorldSpigot.create();
   }
}
