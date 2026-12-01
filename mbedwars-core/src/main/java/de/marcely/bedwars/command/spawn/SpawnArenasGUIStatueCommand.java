package de.marcely.bedwars.command.spawn;

import de.marcely.bedwars.api.exception.ArenaConditionParseException;
import de.marcely.bedwars.api.world.hologram.HologramControllerType;
import de.marcely.bedwars.api.world.hologram.HologramEntity;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import java.util.Collections;
import java.util.List;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import de.marcely.bedwars.api.impl.world.ImplWorldStorage;
import de.marcely.bedwars.arena.picker.ArenaConditionParser;
import de.marcely.bedwars.command.BaseCommandHandler;
import de.marcely.bedwars.core.Registry;
import de.marcely.bedwars.gui.arenas.ArenasGUILayout;
import de.marcely.bedwars.gui.arenas.ArenasGUIOpenerController;
import de.marcely.bedwars.message.Message;
import de.marcely.bedwars.message.Messages;
import de.marcely.bedwars.util.ColorUtil;

public final class SpawnArenasGUIStatueCommand extends BaseCommandHandler {
   public void onFire(CommandSender var1, String var2, String[] var3) {
      if (var3.length < 2) {
         Message.of(Messages.Usage).withPlaceholder("usage", var2).send(var1);
      } else {
         Player var4 = (Player)var1;
         ArenasGUILayout var5 = (ArenasGUILayout)Registry.ARENAS_GUI_LAYOUT.get(var3[0]).orElse(null);
         if (var5 == null) {
            Message.of(Messages.Unknown_Layout).withPlaceholder("layout", var3[0]).send(var4);
         } else {
            String var6 = String.join(" ", var3);
            int var7 = var6.indexOf(91);
            String var8 = null;
            label25:
            if (var7 == -1) {
               HologramEntity var9 = ((ImplWorldStorage)Registry.WORLD_STORAGE.get(var4.getWorld().getName()).get())
                  .spawnHologram(HologramControllerType.ARENASGUI_OPENER, var4.getLocation());
               ArenasGUIOpenerController var10 = (ArenasGUIOpenerController)var9.getController();
               var9.setPersistent(true);
               var10.setLayoutId(var3[0]);
               var10.setName(ColorUtil.translateColorCodes(var6.substring(var3[0].length() + 1, var7 == -1 ? var6.length() : var7 - 1)));
               var10.setArenasConditionRaw(var8);
               var10.applyProperties();
               Message.of(Messages.Spawned_Dealer).send(var1);
            } else if (var7 < var3[0].length() + var3[1].length() + 2) {
               Message.of(Messages.Usage).withPlaceholder("usage", var2).send(var1);
            } else {
               try { if (false) throw (ArenaConditionParseException)null;
                  new ArenaConditionParser().parse(var8 = var6.substring(var7));
                  break label25;
               } catch (ArenaConditionParseException var11) {
                  Message.of(Messages.Error_Occurred_Syntax).withPlaceholder("message", var11.getMessage()).send(var4);
               }
            }
         }
      }
   }

   @Nullable
   public List<String> onAutocomplete(CommandSender var1, String[] var2) {
      if (var2.length == 0) {
         return this.completeArenaPickerVariables();
      } else {
         return var2.length == 1 ? this.completeArenaPickerVariables(var2[0]) : Collections.emptyList();
      }
   }
}
