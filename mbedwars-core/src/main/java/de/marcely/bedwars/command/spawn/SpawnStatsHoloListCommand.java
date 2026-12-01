package de.marcely.bedwars.command.spawn;

import de.marcely.bedwars.api.command.SubCommand;
import de.marcely.bedwars.api.world.hologram.HologramControllerType;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import java.util.Collections;
import java.util.List;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import de.marcely.bedwars.api.impl.world.ImplWorldStorage;
import de.marcely.bedwars.command.BaseCommandHandler;
import de.marcely.bedwars.core.Registry;
import de.marcely.bedwars.message.Message;
import de.marcely.bedwars.message.Messages;

public final class SpawnStatsHoloListCommand extends BaseCommandHandler {
   private final HologramControllerType controllerType;
   private SubCommand subCommand;

   public SpawnStatsHoloListCommand(HologramControllerType var1) {
      this.controllerType = var1;
   }

   @Override
   public void onRegister(SubCommand var1) {
      this.subCommand = var1;
   }

   public void onFire(CommandSender var1, String var2, String[] var3) {
      if (!(var1 instanceof Player) && var3.length == 0) {
         Message.of(Messages.Usage).withPlaceholder("usage", this.subCommand.getFullName(this.getBukkitLabel(var2)) + " <world>").send(var1);
      } else {
         World var4 = var3.length >= 1 ? Bukkit.getWorld(var3[0]) : ((Player)var1).getWorld();
         if (var4 == null) {
            Message.of(Messages.Unknown_World).withPlaceholder("world", var3[0]).send(var1);
         } else {
            String[] var5 = ((ImplWorldStorage)Registry.WORLD_STORAGE.get(var4.getName()).get())
               .getHolograms()
               .stream()
               .filter(var1x -> var1x.getControllerType() == this.controllerType)
               .map(
                  var0 -> {
                     Location var1x = var0.getLocation();
                     return ChatColor.BOLD
                        + "["
                        + ChatColor.YELLOW
                        + "W:"
                        + var1x.getBlockX()
                        + " Y:"
                        + var1x.getBlockY()
                        + " Z:"
                        + var1x.getBlockZ()
                        + ChatColor.BOLD
                        + "]";
                  }
               )
               .toArray(String[]::new);
            if (var5.length == 0) {
               Message.of(Messages.Holo_List).withPlaceholder("world", var4.getName()).withPlaceholder("holos", ChatColor.RED + Message.of(Messages.None).done(var1)).send(var1);
            } else {
               Message.of(Messages.Holo_List).withPlaceholder("world", var4.getName()).withPlaceholder("holos", String.join(", ", var5)).send(var1);
            }
         }
      }
   }

   @Nullable
   public List<String> onAutocomplete(CommandSender var1, String[] var2) {
      if (var2.length == 0) {
         return this.completeWorlds();
      } else {
         return var2.length == 1 ? this.completeWorlds(var2[0]) : Collections.emptyList();
      }
   }

   public Integer getContentAmount(CommandSender var1) {
      return !(var1 instanceof Player)
         ? null
         : (int)((ImplWorldStorage)Registry.WORLD_STORAGE.get(((Player)var1).getWorld().getName()).get())
            .getHolograms()
            .stream()
            .filter(var1x -> var1x.getControllerType() == this.controllerType)
            .count();
   }
}
