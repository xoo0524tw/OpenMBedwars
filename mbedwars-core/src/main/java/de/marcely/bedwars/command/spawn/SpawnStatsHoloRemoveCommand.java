package de.marcely.bedwars.command.spawn;

import de.marcely.bedwars.api.world.hologram.HologramControllerType;
import de.marcely.bedwars.api.world.hologram.HologramEntity;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import org.bukkit.Location;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import de.marcely.bedwars.api.impl.world.ImplWorldStorage;
import de.marcely.bedwars.command.BaseCommandHandler;
import de.marcely.bedwars.core.Registry;
import de.marcely.bedwars.message.Message;
import de.marcely.bedwars.message.Messages;
import de.marcely.bedwars.util.StringUtil;

public final class SpawnStatsHoloRemoveCommand extends BaseCommandHandler {
   private final HologramControllerType controllerType;

   public SpawnStatsHoloRemoveCommand(HologramControllerType var1) {
      this.controllerType = var1;
   }

   public void onFire(CommandSender var1, String var2, String[] var3) {
      if (var3 == null) {
         Location var8 = ((Player)var1).getLocation();
         this.removeHologramAt(var1, var8.getBlockX(), var8.getBlockY(), var8.getBlockZ());
      } else if (var3.length < 3) {
         Message.of(Messages.Usage).withPlaceholder("usage", var2).send(var1);
      } else {
         for (int var4 = 0; var4 < 3; var4++) {
            if (!StringUtil.isInt(var3[var4])) {
               Message.of(Messages.Number_NotOne).withPlaceholder("number", var3[var4]).send(var1);
               return;
            }
         }

         int var7 = Integer.parseInt(var3[0]);
         int var5 = Integer.parseInt(var3[1]);
         int var6 = Integer.parseInt(var3[2]);
         this.removeHologramAt(var1, var7, var5, var6);
      }
   }

   private void removeHologramAt(CommandSender var1, int var2, int var3, int var4) {
      ImplWorldStorage var5 = (ImplWorldStorage)Registry.WORLD_STORAGE.get(((Player)var1).getWorld().getName()).get();

      for (HologramEntity var7 : var5.getHolograms()) {
         Location var8 = var7.getLocation();
         if (var7.getControllerType() == this.controllerType && var8.getBlockX() == var2 && var8.getBlockY() == var3 && var8.getBlockZ() == var4) {
            var7.remove();
            Message.of(Messages.Holo_Remove).withPlaceholder("coord", "W:" + var5.asBukkit().getName() + " X" + var2 + " Y:" + var3 + " Z:" + var4).send(var1);
            return;
         }
      }

      Message.of(Messages.Holo_RemoveNotFound).withPlaceholder("world", var5.asBukkit().getName()).send(var1);
   }

   @Nullable
   public List<String> onAutocomplete(CommandSender var1, String[] var2) {
      if (var1 instanceof Player && var2.length <= 3) {
         Player var3 = (Player)var1;
         Collection<HologramEntity> var4 = ((ImplWorldStorage)Registry.WORLD_STORAGE.get(var3.getWorld().getName()).get()).getHolograms();
         String[] var5 = var4.stream()
            .filter(var0 -> var0.getControllerType() == HologramControllerType.STATS_HOLO)
            .filter(
               var1x -> {
                  if (var2.length <= 1) {
                     return true;
                  } else if (var2.length == 2) {
                     return var1x.getLocation().getBlockX() == Integer.parseInt(var2[0]);
                  } else {
                     return var2.length != 3
                        ? false
                        : var1x.getLocation().getBlockX() == Integer.parseInt(var2[0]) && var1x.getLocation().getBlockY() == Integer.parseInt(var2[1]);
                  }
               }
            )
            .map(var1x -> {
               if (var2.length <= 1) {
                  return "" + var1x.getLocation().getBlockX();
               } else if (var2.length == 2) {
                  return "" + var1x.getLocation().getBlockY();
               } else {
                  return var2.length == 3 ? "" + var1x.getLocation().getBlockZ() : null;
               }
            })
            .toArray(String[]::new);
         return var2.length >= 1 ? this.completeOptions(var2[var2.length - 1], var5) : Arrays.asList(var5);
      } else {
         return Collections.emptyList();
      }
   }
}
