package de.marcely.bedwars.config.legacy;

import de.marcely.bedwars.api.game.lobby.LobbyItemHandlerType;
import de.marcely.bedwars.libraries.configmanager2.ConfigManager;
import de.marcely.bedwars.libraries.configmanager2.objects.Config;
import de.marcely.bedwars.libraries.configmanager2.objects.Tree;
import java.util.ArrayList;
import org.bukkit.inventory.ItemStack;
import de.marcely.bedwars.arena.spectator.LobbyItem;
import de.marcely.bedwars.compat.material.ItemStackUtil;
import de.marcely.bedwars.core.Console;
import de.marcely.bedwars.core.Files;
import de.marcely.bedwars.core.Registry;
import de.marcely.bedwars.util.StringUtil;

@Deprecated
public final class OldLobbyConfig {
   public static void migrate() {
      ConfigManager var0 = new ConfigManager(Files.legacyLobbyFile, false);
      Registry.LOBBY_ITEMS_BY_SLOT.clear();
      if (var0.exists()) {
         var0.load();
         int var1 = 0;

         for (Tree var3 : var0.getRootTree().getTreeChilds()) {
            String var4 = var3.getName();
            int var5 = -1;
            ItemStack var6 = null;
            String var7 = null;
            ArrayList<String> var8 = new ArrayList<>(0);

            for (Config var10 : var3.getChilds()) {
               if (var10.getType() == 1) {
                  String var11 = var10.getName();
                  String var12 = var10.getValue();
                  if (var11.equalsIgnoreCase("material")) {
                     ItemStack var13 = ItemStackUtil.parseItemStack(var12);
                     if (var13 != null) {
                        var6 = var13;
                     } else {
                        Console.warnConfig("Unknown material in LobbyConfig: " + var12, "Lobby");
                     }
                  } else if (var11.equalsIgnoreCase("slot")) {
                     if (StringUtil.isInt(var12)) {
                        var5 = Integer.valueOf(var12);
                     } else {
                        Console.warnConfig("Number is not numeric in LobbyConfig: " + var12, "Lobby");
                     }
                  } else if (var11.equalsIgnoreCase("special")) {
                     var7 = var12;
                  } else if (var11.equalsIgnoreCase("addcommand")) {
                     var8.add(var12);
                  }
               }
            }

            String var14;
            if (var7 != null) {
               switch (var7.toLowerCase()) {
                  case "leave":
                     var7 = LobbyItemHandlerType.LEAVE.getId();
                     break;
                  case "selectteam":
                     var7 = LobbyItemHandlerType.SELECT_TEAM.getId();
                     break;
                  case "votearena":
                     var7 = LobbyItemHandlerType.VOTE_ARENA.getId();
                     break;
                  case "forcestart":
                     var7 = LobbyItemHandlerType.FORCE_START.getId();
                     break;
                  case "achievements":
                     var7 = LobbyItemHandlerType.VIEW_ACHIEVEMENTS.getId();
               }

               var14 = var7.replace("bedwars:", "").replace('_', '-');
            } else {
               var14 = "custom-item-" + var1;
               var1++;
            }

            if (var5 == -1) {
               Console.warnConfig(var4 + " does not have the \"slot\" config set", "Lobby");
            } else if (var5 < 0 || var5 > 8) {
               Console.warnConfig(var4 + " slot is out of bounds (must be between 0 and 8)", "Lobby");
            } else if (var6 == null) {
               Console.warnConfig(var4 + " does not have the \"material\" config set", "Lobby");
            } else {
               LobbyItem var16 = new LobbyItem(var14, var5, var6, var4);
               var16.setHandlerId(var7);
               var8.forEach(var1x -> var16.addCommand(var1x));
               registerItem(var16);
            }
         }

         var0.getFile().delete();
      }
   }

   private static void registerItem(LobbyItem var0) {
      Registry.LOBBY_ITEMS_BY_SLOT.compute(var0.getSlot(), var1 -> {
         if (var1 == null) {
            var1 = new ArrayList();
         }

         var1.add(var0);
         return var1;
      });
   }
}
