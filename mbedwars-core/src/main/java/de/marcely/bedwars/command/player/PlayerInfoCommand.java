package de.marcely.bedwars.command.player;

import de.marcely.bedwars.libraries.com.cryptomorin.xseries.XMaterial;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.ItemBuilder;
import de.marcely.bedwars.tools.Pair;
import de.marcely.bedwars.tools.gui.type.ChestGUI;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import java.util.Map.Entry;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.BiConsumer;
import org.bukkit.ChatColor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import de.marcely.bedwars.arena.stats.PlayerAchievements;
import de.marcely.bedwars.arena.stats.PlayerProperties;
import de.marcely.bedwars.arena.stats.PlayerStats;
import de.marcely.bedwars.command.BaseCommandHandler;
import de.marcely.bedwars.core.Service;
import de.marcely.bedwars.message.Message;
import de.marcely.bedwars.message.Messages;
import de.marcely.bedwars.util.StringUtil;

public final class PlayerInfoCommand extends BaseCommandHandler {
   public void onFire(CommandSender var1, String var2, String[] var3) {
      if (var3.length < 1) {
         Message.of(Messages.Usage).withPlaceholder("usage", var2).send(var1);
      } else if (StringUtil.isUuid(var3[0])) {
         this.fetchAndDisplayPlayerInfo(var1, UUID.fromString(var3[0]));
      } else {
         Service.playerStatsStorage.fetchByNameAsync(var3[0], var3x -> {
            if (!var3x.isPresent()) {
               Message.of(Messages.PlayerData_NotFound).withPlaceholder("target", var3[0]).send(var1);
            } else {
               this.fetchAndDisplayPlayerInfo(var1, ((PlayerStats)var3x.get()).getPlayerUUID());
            }
         });
      }
   }

   @Nullable
   public List<String> onAutocomplete(CommandSender var1, String[] var2) {
      if (var2.length == 0) {
         return this.completePlayers();
      } else {
         return var2.length == 1 ? this.completePlayers(var2[0]) : Collections.emptyList();
      }
   }

   private void fetchAndDisplayPlayerInfo(CommandSender var1, UUID var2) {
      long var3 = System.currentTimeMillis();
      AtomicInteger var5 = new AtomicInteger(3);
      AtomicReference var6 = new AtomicReference();
      AtomicReference var7 = new AtomicReference();
      AtomicReference var8 = new AtomicReference();
      Runnable var9 = () -> {
         if (var5.decrementAndGet() == 0) {
            if (var1 instanceof Player) {
               Service.synchronizer
                  .runOnMainThread(
                     () -> this.openPlayerInfoGUI(
                        (Player)var1, (PlayerStats)var6.get(), (PlayerProperties)var7.get(), (PlayerAchievements)var8.get(), System.currentTimeMillis() - var3
                     )
                  );
            } else {
               this.sendTextPlayerInfo(var1, (PlayerStats)var6.get(), (PlayerProperties)var7.get(), (PlayerAchievements)var8.get(), System.currentTimeMillis() - var3);
            }
         }
      };
      Service.playerStatsStorage.getOrLoad(var2, var2x -> {
         var6.set(var2x);
         var9.run();
      });
      Service.playerPropertiesStorage.getOrLoad(var2, var2x -> {
         var7.set(var2x);
         var9.run();
      });
      Service.playerAchievementsStorage.getOrLoad(var2, var2x -> {
         var8.set(var2x);
         var9.run();
      });
   }

   private void sendTextPlayerInfo(CommandSender var1, PlayerStats var2, PlayerProperties var3, PlayerAchievements var4, long var5) {
      boolean var7 = var2.entrySet().isEmpty() && var3.getStoredKeys().isEmpty() && var4.getEarnedIds().isEmpty();
      if (var7) {
         Message.of(Messages.PlayerData_NotFound).withPlaceholder("target", var2.getPlayerUUID()).send(var1);
      } else {
         AtomicBoolean var8 = new AtomicBoolean();
         String var9 = String.join(
            " ",
            var4.getEarnedIds()
               .stream()
               .sorted(Comparator.comparing(String::toLowerCase))
               .map(var1x -> (var8.getAndSet(!var8.get()) ? ChatColor.GRAY : ChatColor.WHITE) + var1x)
               .toArray(String[]::new)
         );
         String var10 = String.join(
            "\n",
            var2.entrySet().stream().map(var0 -> ChatColor.GRAY + (String)var0.getKey() + ": " + ChatColor.WHITE + var0.getValue()).toArray(String[]::new)
         );
         String var11 = String.join(
            "\n",
            var2.getInternalGameStats().entrySet().stream().map(var0 -> ChatColor.GRAY + (String)var0.getKey() + ": " + ChatColor.WHITE + var0.getValue()).toArray(String[]::new)
         );
         String var12 = String.join("\n", var3.getStoredKeys().stream().map(var1x -> {
            byte var2x = 30;
            String var3x = var3.get(var1x).orElse("null");
            if (var3x.length() > 42) {
               var3x = var3x.substring(0, 30) + " (+ " + (var3x.length() - 30) + " chars)";
            }

            return ChatColor.GRAY + var1x + ": " + ChatColor.WHITE + var3x;
         }).toArray(String[]::new));
         if (var9.isEmpty()) {
            var9 = ChatColor.RED + Message.of(Messages.None).done(var1);
         }

         if (var10.isEmpty()) {
            var10 = ChatColor.RED + Message.of(Messages.None).done(var1);
         }

         if (var12.isEmpty()) {
            var12 = ChatColor.RED + Message.of(Messages.None).done(var1);
         }

         var1.sendMessage("" + ChatColor.GOLD + ChatColor.BOLD + "UUID: " + var2.getPlayerUUID());
         var1.sendMessage(ChatColor.YELLOW + Message.of(Messages.PlayerData_Info_FetchTime).done(var1) + ChatColor.WHITE + var5 / 1000.0 + "s");
         var1.sendMessage(ChatColor.YELLOW + Message.of(Messages.PlayerData_Info_EarnedAchievements).done(var1) + ":");
         var1.sendMessage(var9);
         var1.sendMessage(ChatColor.YELLOW + Message.of(Messages.PlayerData_Info_Stats).done(var1) + ":");
         var1.sendMessage(var10);
         var1.sendMessage(ChatColor.YELLOW + Message.of(Messages.PlayerData_Info_Game_Stats).done(var1) + ":");
         var1.sendMessage(var11);
         var1.sendMessage(ChatColor.YELLOW + Message.of(Messages.PlayerData_Info_Properties).done(var1) + ":");
         var1.sendMessage(var12);
      }
   }

   private void openPlayerInfoGUI(Player var1, PlayerStats var2, PlayerProperties var3, PlayerAchievements var4, long var5) {
      String var7 = var3.get("bedwars:username").orElse("Username unknown");
      ChestGUI var8 = new ChestGUI(1, var7);
      BiConsumer<String, java.util.function.Consumer<java.util.function.Consumer<Pair<String, String>>>> var9 = (var2x, var3x) -> {
         ChestGUI var4x = new ChestGUI(1, var2x);
         ItemStack var5x = ItemBuilder.of(XMaterial.ARROW).name(ChatColor.YELLOW + Message.of(Messages.SetupGUI_GoBack).done(var1)).hideAttributes().build();
         var4x.addItem(var5x, (var2xx, var3xx, var4xx) -> var8.open(var1));
         ItemStack var6 = ItemBuilder.of(XMaterial.GRAY_STAINED_GLASS_PANE).name(" ").hideAttributes().build();
         var4x.addItem(var6);
         AtomicInteger var7x = new AtomicInteger();
         var3x.accept(
            var2xx -> {
               ItemStack var3xx = ItemBuilder.of(XMaterial.PAPER)
                  .name(ChatColor.GRAY + (String)var2xx.getKey())
                  .lore(StringUtil.wrapLines(new String[]{(String)var2xx.getValue()}, ChatColor.WHITE))
                  .hideAttributes()
                  .build();
               var4x.addItem(var3xx);
               var7x.incrementAndGet();
            }
         );
         if (var7x.get() == 0) {
            var6 = ItemBuilder.of(XMaterial.BARRIER).name(ChatColor.RED + Message.of(Messages.None).done(var1)).hideAttributes().build();
            var4x.addItem(var6);
         }

         var4x.open(var1);
      };
      ItemStack var10 = ItemBuilder.of(XMaterial.BOOK)
         .name(ChatColor.YELLOW + "Name: " + ChatColor.WHITE + var7)
         .addLore(ChatColor.YELLOW + "UUID: " + ChatColor.WHITE + var2.getPlayerUUID().toString())
         .addLore(ChatColor.YELLOW + "Fetch time: " + ChatColor.WHITE + var5 / 1000.0 + "s")
         .hideAttributes()
         .build();
      var8.addItem(var10);
      var10 = ItemBuilder.of(XMaterial.GOLD_INGOT)
         .name(ChatColor.YELLOW + Message.of(Messages.PlayerData_Info_EarnedAchievements).done(var1))
         .amount(Math.max(1, var4.getEarnedIds().size()))
         .hideAttributes()
         .build();
      var8.addItem(
         var10,
         (var3x, var4x, var5x) -> var9.accept(
            Message.of(Messages.PlayerData_Info_EarnedAchievements).done(var1),
            var1xx -> {
               for (Entry var3xx : var4.getEarnedMap().entrySet()) {
                  var1xx.accept(
                     new Pair(
                        (String)var3xx.getKey(),
                        DateTimeFormatter.ISO_OFFSET_DATE_TIME.format(((OffsetDateTime)var3xx.getValue()).atZoneSameInstant(ZoneId.systemDefault()))
                     )
                  );
               }
            }
         )
      );
      var10 = ItemBuilder.of(XMaterial.IRON_SWORD)
         .name(ChatColor.YELLOW + Message.of(Messages.PlayerData_Info_Stats).done(var1))
         .amount(Math.max(1, var2.entrySet().size()))
         .hideAttributes()
         .build();
      var8.addItem(var10, (var3x, var4x, var5x) -> var9.accept(Message.of(Messages.PlayerData_Info_Stats).done(var1), var1xx -> {
         for (Entry var3xx : var2.entrySet()) {
            var1xx.accept(new Pair((String)var3xx.getKey(), ((Number)var3xx.getValue()).toString()));
         }
      }));
      var10 = ItemBuilder.of(XMaterial.DIAMOND_SWORD)
         .name(ChatColor.YELLOW + Message.of(Messages.PlayerData_Info_Game_Stats).done(var1))
         .amount(Math.max(1, var2.getInternalGameStats().entrySet().size()))
         .hideAttributes()
         .build();
      var8.addItem(var10, (var3x, var4x, var5x) -> var9.accept(Message.of(Messages.PlayerData_Info_Game_Stats).done(var1), var1xx -> {
         for (Entry var3xx : var2.getInternalGameStats().entrySet()) {
            var1xx.accept(new Pair((String)var3xx.getKey(), ((Number)var3xx.getValue()).toString()));
         }
      }));
      var10 = ItemBuilder.of(XMaterial.REDSTONE)
         .name(ChatColor.YELLOW + Message.of(Messages.PlayerData_Info_Properties).done(var1))
         .amount(Math.max(1, var3.getStoredKeys().size()))
         .hideAttributes()
         .build();
      var8.addItem(var10, (var3x, var4x, var5x) -> var9.accept(Message.of(Messages.PlayerData_Info_Properties).done(var1), var1xx -> {
         for (String var3xx : var3.getStoredKeys()) {
            var1xx.accept(new Pair(var3xx, var3.get(var3xx).orElse("???")));
         }
      }));
      var8.open(var1);
   }
}
