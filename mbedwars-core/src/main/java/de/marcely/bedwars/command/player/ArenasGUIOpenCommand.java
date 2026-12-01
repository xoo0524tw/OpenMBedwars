package de.marcely.bedwars.command.player;

import de.marcely.bedwars.api.arena.picker.condition.ArenaConditionGroup;
import de.marcely.bedwars.api.command.SubCommand;
import de.marcely.bedwars.api.exception.ArenaConditionParseException;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import de.marcely.bedwars.arena.picker.ArenaConditionParser;
import de.marcely.bedwars.command.BaseCommandHandler;
import de.marcely.bedwars.compat.BukkitUtil;
import de.marcely.bedwars.core.Registry;
import de.marcely.bedwars.core.Service;
import de.marcely.bedwars.gui.arenas.ArenasGUILayout;
import de.marcely.bedwars.message.Message;
import de.marcely.bedwars.message.Messages;

public final class ArenasGUIOpenCommand extends BaseCommandHandler {
   private SubCommand subCommand;

   @Override
   public void onRegister(SubCommand var1) {
      this.subCommand = var1;
   }

   public void onFire(CommandSender var1, String var2, String[] var3) {
      if (var3.length <= 1 && !(var1 instanceof Player)) {
         Message.of(Messages.Usage).withPlaceholder("usage", this.subCommand.getFullName(this.getBukkitLabel(var2)) + " <layout> <player> [picker condition]").send(var1);
      } else if (var3.length == 0) {
         Message.of(Messages.Usage).withPlaceholder("usage", var2).send(var1);
      } else {
         ArenasGUILayout var4 = (ArenasGUILayout)Registry.ARENAS_GUI_LAYOUT.get(var3[0]).orElse(null);
         if (var4 == null) {
            Message.of(Messages.Unknown_Layout).withPlaceholder("layout", var3[0]).send(var1);
         } else {
            Player var5;
            if (var3.length >= 2) {
               var5 = BukkitUtil.getPlayerByRealName(var3[1]);
               if (var5 == null) {
                  Message.of(Messages.NotFound_Player).withPlaceholder("player", var3[1]).send(var1);
                  return;
               }
            } else {
               var5 = (Player)var1;
            }

            ArenaConditionGroup var6 = null;
            if (var3.length >= 3) {
               try { if (false) throw (ArenaConditionParseException)null;
                  var6 = new ArenaConditionParser().parse(String.join(" ", Arrays.copyOfRange(var3, 2, var3.length)));
               } catch (ArenaConditionParseException var8) {
                  Message.of(Messages.Error_Occurred_Syntax).withPlaceholder("message", var8.getMessage()).send(var1);
                  return;
               }
            }

            Service.arenasGUIRenderer.openGUI(var5, var4, var6);
            if (var5 != var1) {
               Message.of(Messages.ArenasGUI_OpenFor).withPlaceholder("player", var5.getName()).withPlaceholder("layout", var4.getName()).send(var1);
            }
         }
      }
   }

   @Nullable
   public List<String> onAutocomplete(CommandSender var1, String[] var2) {
      if (var2.length == 0) {
         return this.completeArenaPickerVariables();
      } else if (var2.length == 1) {
         return this.completeArenaPickerVariables(var2[0]);
      } else {
         return var2.length == 2 ? this.completePlayers(var2[1]) : Collections.emptyList();
      }
   }
}
