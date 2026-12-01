package de.marcely.bedwars.config.legacy;

import de.marcely.bedwars.api.arena.PerArenaExpression;
import de.marcely.bedwars.libraries.configmanager2.ConfigManager;
import de.marcely.bedwars.libraries.configmanager2.objects.Config;
import de.marcely.bedwars.libraries.configmanager2.objects.Tree;
import de.marcely.bedwars.tools.VarParticle;
import de.marcely.bedwars.tools.VarSound;
import net.md_5.bungee.api.ChatColor;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.inventory.ItemStack;
import de.marcely.bedwars.arena.spawner.DropType;
import de.marcely.bedwars.compat.BukkitUtil;
import de.marcely.bedwars.compat.material.ItemStackUtil;
import de.marcely.bedwars.core.Console;
import de.marcely.bedwars.core.Files;
import de.marcely.bedwars.core.Registry;
import de.marcely.bedwars.message.Message;
import de.marcely.bedwars.util.ColorUtil;
import de.marcely.bedwars.util.StringUtil;

@Deprecated
public final class OldItemspawnerConfig {
   public static void migrate() {
      ConfigManager var0 = new ConfigManager(Files.legacyItemSpawnersFile, false);
      Registry.DROP_TYPE.clear();
      if (var0.exists()) {
         var0.load();

         for (Tree var2 : var0.getRootTree().getTreeChilds()) {
            String var3 = var2.getName();
            String var4 = null;
            ItemStack var5 = new ItemStack(Material.STONE);
            ItemStack var6 = null;
            ItemStack var7 = null;
            double var8 = 10.0;
            VarSound var10 = null;
            VarParticle var11 = null;
            int var12 = 0;
            boolean var13 = false;
            boolean var14 = false;
            int var15 = -1;
            String var16 = null;

            for (Config var18 : var2.getChilds()) {
               if (var18.getType() == 1) {
                  String var19 = var18.getName();
                  String var20 = var18.getValue();
                  if (var19.equalsIgnoreCase("material")) {
                     ItemStack var21 = ItemStackUtil.parseItemStack(var20);
                     if (var21 != null) {
                        var5 = var21;
                        var6 = var21;
                     } else {
                        Console.warnConfig("The material '" + var20 + "' doesn't exists!", "Itemspawner");
                     }
                  } else if (var19.equalsIgnoreCase("custom")) {
                     var16 = var20;
                  } else if (var19.equalsIgnoreCase("spawndelay")) {
                     if (StringUtil.isDouble(var20)) {
                        var8 = Double.valueOf(var20);
                     } else {
                        Console.warnConfig("'" + var20 + "' is not a number!!", "Itemspawner");
                     }
                  } else if (var19.equalsIgnoreCase("spawneffect")) {
                     VarParticle var23 = VarParticle.newInstanceByName(var20);
                     if (var23 != null) {
                        var11 = var23;
                     }
                  } else if (var19.equalsIgnoreCase("spawnsound")) {
                     Sound var24 = BukkitUtil.parseSound(var20);
                     if (var24 != null) {
                        var10 = VarSound.from(var24);
                     }
                  } else if (var19.equalsIgnoreCase("color")) {
                     ChatColor var25 = ColorUtil.parseBungeeChatColor(var20);
                     if (var25 != null) {
                        var3 = "&" + var25.toString().charAt(1) + var3;
                     } else {
                        Console.warnConfig("'" + var20 + "' is not a valid color!", "Itemspawner");
                     }
                  } else if (var19.equalsIgnoreCase("radius")) {
                     if (StringUtil.isInt(var20)) {
                        var12 = Integer.valueOf(var20);
                     } else {
                        Console.warnConfig("'" + var20 + "' is not a number!", "Itemspawner");
                     }
                  } else if (var19.equalsIgnoreCase("tranquil")) {
                     if (StringUtil.isBoolean(var20)) {
                        var13 = Boolean.valueOf(var20);
                     } else {
                        Console.warnConfig("'" + var20 + "' is not a boolean!", "Itemspawner");
                     }
                  } else if (var19.equalsIgnoreCase("merge")) {
                     if (StringUtil.isBoolean(var20)) {
                        var14 = Boolean.valueOf(var20);
                     } else {
                        Console.warnConfig("'" + var20 + "' is not a boolean!", "Itemspawner");
                     }
                  } else if (var19.equalsIgnoreCase("hologram")) {
                     ItemStack var26 = ItemStackUtil.parseItemStack(var20);
                     if (var26 != null) {
                        var7 = var26;
                     } else {
                        Console.warnConfig("'" + var20 + "' is not an iteml!", "Itemspawner");
                     }
                  } else if (var19.equalsIgnoreCase("id")) {
                     if (!Registry.DROP_TYPE.containsKey(var20)) {
                        var4 = var20;
                     } else {
                        Console.warnConfig("Failed to set id: Found duplicate '" + var20 + "'", "Itemspawner");
                     }
                  } else if (var19.equalsIgnoreCase("max-nearby-items")) {
                     if (StringUtil.isInt(var20)) {
                        var15 = Integer.valueOf(var20);
                     } else {
                        Console.warnConfig("'" + var20 + "' is not a number!!", "Itemspawner");
                     }
                  }
               }
            }

            if (var4 == null) {
               var4 = StringUtil.stripColors(Message.ofString(var3).done());
               if (Registry.DROP_TYPE.containsKey(var4)) {
                  Console.warnConfig(
                     "No id was given for \""
                        + var4
                        + "\" so we tried to create one via its name. Unfortunately it's already taken whereby it hasn't been added",
                     "Itemspawner"
                  );
                  continue;
               }
            }

            DropType var22 = new DropType(var4, var3, null);
            var22.setIcon(var5);
            if (var6 != null) {
               var22.setConfigDroppingMaterials(new ItemStack[]{var6});
            }

            var22.setHologramMaterial(var7);
            var22.setDropDuration(PerArenaExpression.constNumber(var8));
            var22.setSpawnSound(var10);
            var22.setSpawnEffect(var11);
            var22.setSpawnRadius(var12);
            var22.setTranquil(var13);
            var22.setMerging(var14);
            var22.setMaxNearbyItems(PerArenaExpression.constNumber(var15));
            var22.setCustomHandlerId(var16);
            Registry.DROP_TYPE.put(var4, var22);
         }

         var0.getFile().delete();
      }
   }
}
