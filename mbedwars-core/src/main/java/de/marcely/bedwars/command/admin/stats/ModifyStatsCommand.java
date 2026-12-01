package de.marcely.bedwars.command.admin.stats;

import de.marcely.bedwars.api.player.PlayerStatSet;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.function.BinaryOperator;
import org.bukkit.command.CommandSender;
import de.marcely.bedwars.arena.stats.PlayerStats;
import de.marcely.bedwars.command.BaseCommandHandler;
import de.marcely.bedwars.core.Registry;
import de.marcely.bedwars.core.Service;
import de.marcely.bedwars.message.Message;
import de.marcely.bedwars.message.Messages;
import de.marcely.bedwars.util.StringUtil;

public final class ModifyStatsCommand extends BaseCommandHandler {
   private final BinaryOperator<BigDecimal> operator;

   public ModifyStatsCommand(BinaryOperator<BigDecimal> var1) {
      this.operator = var1;
   }

   public void onFire(CommandSender var1, String var2, String[] var3) {
      if (var3.length < 3) {
         Message.of(Messages.Usage).withPlaceholder("usage", var2).send(var1);
      } else {
         String var4 = var3[0];
         String var5 = var3[1];
         String var6 = var3[2];
         Optional var7 = Registry.PLAYER_STAT_SET.get(var4);
         if (!var7.isPresent()) {
            Message.of(Messages.PlayerData_Stats_NotFound).withPlaceholder("stat", var4).send(var1);
         } else {
            BigDecimal var8 = StringUtil.parseBigDecimal(var5);
            if (var8 == null) {
               Message.of(Messages.Number_NotOne).withPlaceholder("number", var5).send(var1);
            } else {
               Service.playerStatsStorage.fetchByNameAsync(var6, var6x -> {
                  if (!var6x.isPresent()) {
                     Message.of(Messages.NotFound_Player).withPlaceholder("player", var6).send(var1);
                  } else {
                     PlayerStats var7x = (PlayerStats)var6x.get();
                     BigDecimal var8x = BigDecimal.valueOf(var7x.get(((PlayerStatSet)var7.get()).getId()).doubleValue());
                     BigDecimal var9 = this.operator.apply(var8x, var8);

                     try {
                        var7x.set(((PlayerStatSet)var7.get()).getId(), var9);
                        Message.of(Messages.PlayerData_Stats_Modify_Complete).withPlaceholder("player", var6).withPlaceholder("stat", var4).withPlaceholder("new-val", var9.toString()).send(var1);
                     } catch (IllegalStateException var11) {
                        Message.of(Messages.PlayerData_Stats_Modify_Fail).withPlaceholder("player", var6).withPlaceholder("stat", var4).send(var1);
                     }
                  }
               });
            }
         }
      }
   }

   @Nullable
   public List<String> onAutocomplete(CommandSender var1, String[] var2) {
      if (var2.length == 1) {
         return new ArrayList<>(Registry.PLAYER_STAT_SET.getKeys());
      } else if (var2.length == 2) {
         return Collections.emptyList();
      } else {
         return var2.length == 3 ? this.completePlayers() : Collections.emptyList();
      }
   }
}
