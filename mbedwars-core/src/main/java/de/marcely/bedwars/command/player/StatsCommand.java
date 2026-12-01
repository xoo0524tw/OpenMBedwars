package de.marcely.bedwars.command.player;

import de.marcely.bedwars.api.command.SubCommand;
import de.marcely.bedwars.api.player.PlayerStatSet;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.Either;
import de.marcely.bedwars.tools.Validate;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;
import org.bukkit.ChatColor;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import de.marcely.bedwars.arena.stats.PlayerStats;
import de.marcely.bedwars.command.BaseCommandHandler;
import de.marcely.bedwars.core.Registry;
import de.marcely.bedwars.core.Service;
import de.marcely.bedwars.message.Message;
import de.marcely.bedwars.message.Messages;

public final class StatsCommand extends BaseCommandHandler {
   private SubCommand subCommand;

   @Override
   public void onRegister(SubCommand var1) {
      super.onRegister(var1);
      this.subCommand = var1;
   }

   public void onFire(CommandSender var1, String var2, String[] var3) {
      if (var3.length == 0) {
         if (!(var1 instanceof Player)) {
            Message.of(Messages.Usage).withPlaceholder("usage", this.subCommand.getFullName(this.getBukkitLabel(var2)) + " <player>").send(var1);
            return;
         }

         fetchAndSendStats(var1, Either.left((Player)var1));
      } else {
         fetchAndSendStats(var1, Either.right(var3[0]));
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

   private static void fetchAndSendStats(CommandSender var0, Either<Player, String> var1) {
      String var2 = var1.hasRight() ? (String)var1.right() : ((Player)var1.left()).getName();
      Consumer<Optional<PlayerStats>> var3 = var2x -> {
         if (!var2x.isPresent()) {
            Message.of(Messages.NotFound_Player).withPlaceholder("player", var2).send(var0);
         } else {
            Service.playerPropertiesStorage.getOrLoadSync(((PlayerStats)var2x.get()).getPlayerUUID(), var3x -> sendStats(var0, (PlayerStats)var2x.get(), var3x.get("bedwars:username").orElse(var2)));
         }
      };
      if (var1.hasLeft()) {
         Service.playerStatsStorage.getOrLoadSync((OfflinePlayer)var1.left(), var1x -> var3.accept(Optional.of(var1x)));
      } else {
         Service.playerStatsStorage.fetchByNameSync((String)var1.right(), var3);
      }
   }

   private static void sendStats(CommandSender var0, PlayerStats var1, String var2) {
      Validate.notNull(var1, "stats");
      var0.sendMessage(ChatColor.DARK_AQUA + Message.of(Messages.Stats_By).withPrefix().withPlaceholder("player", var2).done(var0) + ": ");

      for (PlayerStatSet var4 : Registry.PLAYER_STAT_SET.getValues()) {
         Message.of(Messages.Stats_Info_Entry).withPrefix().withPlaceholder("name", var4.getName(var0)).withPlaceholder("value", var4.getDisplayedValue(var1)).send(var0);
      }
   }
}
