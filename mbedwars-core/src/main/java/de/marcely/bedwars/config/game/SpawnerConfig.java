package de.marcely.bedwars.config.game;

import de.marcely.bedwars.api.arena.PerArenaExpression;
import de.marcely.bedwars.tools.VarParticle;
import de.marcely.bedwars.tools.VarSound;
import de.marcely.bedwars.tools.YamlConfigurationDescriptor;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.Consumer;
import java.util.stream.Collectors;
import org.bukkit.Sound;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.inventory.ItemStack;
import de.marcely.bedwars.arena.spawner.DropType;
import de.marcely.bedwars.compat.BukkitUtil;
import de.marcely.bedwars.compat.material.ItemStackUtil;
import de.marcely.bedwars.compat.Version;
import de.marcely.bedwars.config.legacy.OldItemspawnerConfig;
import de.marcely.bedwars.core.Console;
import de.marcely.bedwars.core.Files;
import de.marcely.bedwars.core.Registry;
import de.marcely.bedwars.util.io.IOUtil;

public final class SpawnerConfig {
   public static void load() {
      if (!Files.spawnersFile.exists()) {
         if (Files.legacyItemSpawnersFile.exists()) {
            OldItemspawnerConfig.migrate();
            save();
            return;
         }

         String var0 = Version.getInfo().getMajorVersion() >= 13 ? "13" : "8";
         IOUtil.saveResource("defaults/configs/v" + var0 + "/spawners.yml", Files.spawnersFile);
      }

      YamlConfiguration var22 = new YamlConfiguration();

      try {
         BufferedReader var1 = java.nio.file.Files.newBufferedReader(Files.spawnersFile.toPath(), StandardCharsets.UTF_8);

         try {
            var22.load(var1);
         } catch (Throwable var18) {
            if (var1 != null) {
               try {
                  var1.close();
               } catch (Throwable var17) {
                  var18.addSuppressed(var17);
               }
            }

            throw var18;
         }

         if (var1 != null) {
            var1.close();
         }
      } catch (Exception var21) {
         var21.printStackTrace();
         return;
      }

      Registry.DROP_TYPE.clear();

      for (String var2 : var22.getKeys(false)) {
         if (Registry.DROP_TYPE.containsKey(var2)) {
            Console.warnConfig("Failed to add duplicate with id \"" + var2 + "\"", "Spawner");
         } else if (!var22.isConfigurationSection(var2)) {
            Console.warnConfig("Skipped id \"" + var2 + "\": failed to load as it's not a valid section", "Spawner");
         } else {
            Consumer var3 = var1x -> Console.warnConfig("Spawner with id \"" + var2 + "\": " + var1x, "Spawner");
            ConfigurationSection var4 = var22.getConfigurationSection(var2);
            String var5 = var4.getString("name", "Nameless Spawner");
            String var6 = var4.getString("plural-name");
            String var7 = var4.getString("icon", null);
            List<String> var8 = var4.getStringList("dropping-materials");
            String var9 = var4.getString("hologram", null);
            String var10 = var4.getString("spawn-sound", null);
            String var11 = var4.getString("spawn-effect", null);
            DropType var12 = new DropType(var2, var5, var6);
            var12.setSpawnRadius(var4.getInt("spawn-radius", 0));
            var12.setTranquil(var4.getBoolean("tranquil", false));
            var12.setMerging(var4.getBoolean("merging", false));
            var12.setMaxNearbyItems(PerArenaExpression.parseConfig(var4, "max-nearby-items", -1, var3));
            var12.setSpawnAtStart(PerArenaExpression.parseConfig(var4, "spawn-at-start", 0, var3));
            var12.setDropDuration(PerArenaExpression.parseConfig(var4, "spawn-delay", 10.0, var3));
            var12.setDropAmount(PerArenaExpression.parseConfig(var4, "spawn-amount", 1, var3));
            var12.setCustomHandlerId(var4.getString("custom-handler", null));
            var12.setCustomHandlerConfig(var4.getConfigurationSection("custom-handler-config"));
            if (var7 != null) {
               ItemStack var13 = ItemStackUtil.parseItemStack(var7);
               if (var13 != null && var13.getItemMeta() != null) {
                  var12.setIcon(var13);
               } else {
                  var3.accept("Failed to parse icon \"" + var7 + "\"");
               }
            }

            if (var8 != null) {
               ArrayList<ItemStack> var24 = new ArrayList<>(var8.size());

               for (String var15 : var8) {
                  ItemStack var16 = ItemStackUtil.parseItemStack(var15);
                  if (var16 != null && var16.getItemMeta() != null) {
                     var24.add(var16);
                  } else {
                     var3.accept("Failed to parse dropped-material \"" + var15 + "\"");
                  }
               }

               var12.setConfigDroppingMaterials(var24.toArray(new ItemStack[0]));
            }

            if (var9 != null) {
               ItemStack var25 = ItemStackUtil.parseItemStack(var9);
               if (var25 != null) {
                  var12.setHologramMaterial(var25);
               } else {
                  var3.accept("Failed to parse hologram \"" + var9 + "\"");
               }
            }

            if (var4.contains("spawn-sound")) {
               if (var4.isString("spawn-sound")) {
                  Sound var26 = BukkitUtil.parseSound(var10);
                  if (var26 != null) {
                     var12.setSpawnSound(VarSound.from(var26));
                  } else {
                     var3.accept("Failed to parse spawn-sound (possibly vanilla doesn't support it in this version?)");
                  }
               } else if (var4.isConfigurationSection("spawn-sound")) {
                  try {
                     var12.setSpawnSound(VarSound.parse(var4.getConfigurationSection("spawn-sound")));
                  } catch (IllegalArgumentException var20) {
                     if (var20.getMessage() == null) {
                        var20.printStackTrace();
                        return;
                     }

                     var3.accept("Has a sound problem: " + var20.getMessage());
                  }
               } else {
                  var3.accept("Expecting either string or section");
               }
            }

            if (var11 != null) {
               try {
                  VarParticle var27 = VarParticle.newInstanceByName(var11);
                  if (var27 == null) {
                     throw new IllegalStateException();
                  }

                  var12.setSpawnEffect(var27);
               } catch (Exception var19) {
                  String var28 = var19.getMessage() != null ? var19.getMessage() : "Failed to parse it (Unknown type?)";
                  var3.accept("At \"spawn-effect\": " + var28);
               }
            }

            Registry.DROP_TYPE.put(var2, var12);
         }
      }
   }

   public static void save() {
      YamlConfigurationDescriptor var0 = new YamlConfigurationDescriptor();
      var0.addComment("########################");
      var0.addComment("# Visit the wiki page for further info: https://s.marcely.de/mbww2");
      var0.addComment("########################");
      var0.addEmptyLine();

      for (DropType var2 : Registry.DROP_TYPE.getValues()) {
         ConfigurationSection var3 = var0.createSection(var2.getId());
         List var4 = Arrays.stream(var2.getConfigDroppingMaterials()).map(ItemStackUtil::serializeItemStack).collect(Collectors.toList());
         var3.set("name", var2.getConfigName());
         var3.set("icon", ItemStackUtil.serializeItemStack(var2.getIcon()));
         var3.set("dropping-materials", var4);
         if (var2.getHologramMaterial() != null) {
            var3.set("hologram", ItemStackUtil.serializeItemStack(var2.getHologramMaterial()));
         }

         var3.set("spawn-delay", var2.getDropDuration().serializeConfig());
         var3.set("spawn-amount", var2.getDropAmount().serializeConfig());
         if (var2.getSpawnSound() != null) {
            var3.set("spawn-sound", var2.getSpawnSound().serializeAsConfig());
         }

         if (var2.getSpawnEffect() != null) {
            var3.set("spawn-effect", var2.getSpawnEffect().getName());
         }

         var3.set("spawn-radius", var2.getSpawnRadius());
         var3.set("tranquil", var2.isTranquil());
         var3.set("merging", var2.isMerging());
         var3.set("max-nearby-items", var2.getMaxNearbyItems().serializeConfig());
         var3.set("spawn-at-start", var2.getSpawnAtStart().serializeConfig());
         if (var2.getCustomHandlerId() != null) {
            var3.set("custom-handler", var2.getCustomHandlerId());
         }

         if (var2.getCustomHandlerConfig() != null) {
            var3.set("custom-handler-config", var2.getCustomHandlerConfig());
         }

         var0.addEmptyLine();
      }

      var0.addEmptyLine();
      var0.addComment("You're able to add custom spawners by simply copy & pasting the existing ones");
      var0.addComment("Only make sure that there aren't multiple spawners with the same id");

      try {
         BufferedWriter var8 = java.nio.file.Files.newBufferedWriter(Files.spawnersFile.toPath(), StandardCharsets.UTF_8);

         try {
            var8.write(var0.saveToString());
         } catch (Throwable var6) {
            if (var8 != null) {
               try {
                  var8.close();
               } catch (Throwable var5) {
                  var6.addSuppressed(var5);
               }
            }

            throw var6;
         }

         if (var8 != null) {
            var8.close();
         }
      } catch (IOException var7) {
         var7.printStackTrace();
      }
   }
}
