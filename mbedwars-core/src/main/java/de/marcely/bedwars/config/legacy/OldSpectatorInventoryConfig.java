package de.marcely.bedwars.config.legacy;

import de.marcely.bedwars.api.game.spectator.SpectatorItemHandlerType;
import de.marcely.bedwars.libraries.configmanager2.ConfigManager;
import de.marcely.bedwars.libraries.configmanager2.objects.Config;
import de.marcely.bedwars.libraries.configmanager2.objects.Tree;
import org.bukkit.inventory.ItemStack;
import de.marcely.bedwars.compat.material.ItemStackUtil;
import de.marcely.bedwars.core.Console;
import de.marcely.bedwars.core.Files;
import de.marcely.bedwars.core.Registry;
import de.marcely.bedwars.gui.item.SpectatorItem;
import de.marcely.bedwars.util.StringUtil;

@Deprecated
public final class OldSpectatorInventoryConfig {
   public static void migrate() {
      ConfigManager var0 = new ConfigManager(Files.legacySpectatorInventoryFile, false);
      Registry.SPECTATOR_ITEM.clear();
      if (var0.exists()) {
         var0.load();

         for (Tree var2 : var0.getRootTree().getTreeChilds()) {
            String var3 = var2.getName();
            switch (var3.toLowerCase()) {
               case "tpto-player":
                  var3 = SpectatorItemHandlerType.VIEW_PLAYERS.getId();
                  break;
               case "change-speed":
                  var3 = SpectatorItemHandlerType.CHANGE_SPEED.getId();
                  break;
               case "leave":
                  var3 = SpectatorItemHandlerType.LEAVE.getId();
                  break;
               case "leave-nextround":
                  var3 = SpectatorItemHandlerType.NEXT_ROUND.getId();
            }

            Config var11 = var2.getConfigChild("slot");
            Config var12 = var2.getConfigChild("material");
            Config var6 = var2.getConfigChild("name");
            if (var11 == null || var11.getValue() == null) {
               Console.warnConfig("Missing slot for handler '" + var2.getName() + "'", "spectator-inventory");
            } else if (!StringUtil.isInt(var11.getValue())) {
               Console.warnConfig("Slot for handler '" + var2.getName() + "' isn't a number", "spectator-inventory");
            } else {
               int var7 = Integer.valueOf(var11.getValue());
               if (var7 < 0 || var7 > 8) {
                  Console.warnConfig("Slot for handler '" + var2.getName() + "' is out of bounds (must be between 0 and 8)", "spectator-inventory");
               } else if (var12 != null && var12.getValue() != null) {
                  ItemStack var8 = ItemStackUtil.parseItemStack(var12.getValue());
                  if (var8 == null) {
                     Console.warnConfig("Unknown material for handler '" + var2.getName() + "'", "spectator-inventory");
                  } else {
                     String var9 = var6 != null && var6.getValue() != null ? var6.getValue() : var2.getName();
                     SpectatorItem var10 = new SpectatorItem(var3.replace("bedwars:", "").replace("_", "-"), var7, var8, var9);
                     if (!var3.startsWith("@undefined-") || !StringUtil.isInt(StringUtil.replaceFirst(var3, "@undefined-", ""))) {
                        var10.setHandlerId(var3);
                     }

                     Registry.SPECTATOR_ITEM.put(var7, var10);
                  }
               } else {
                  Console.warnConfig("Missing material for handler '" + var2.getName() + "'", "spectator-inventory");
               }
            }
         }

         var0.getFile().delete();
      }
   }
}
