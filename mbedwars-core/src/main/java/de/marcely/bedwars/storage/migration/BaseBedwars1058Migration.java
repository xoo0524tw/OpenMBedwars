package de.marcely.bedwars.storage.migration;

import de.marcely.bedwars.arena.regen.SaveBlocksOperation.SaveResult;
import de.marcely.bedwars.api.arena.ArenaStatus;
import de.marcely.bedwars.api.arena.PerArenaExpression;
import de.marcely.bedwars.api.arena.RegenerationType;
import de.marcely.bedwars.api.arena.Team;
import de.marcely.bedwars.api.player.DefaultPlayerStatSet;
import de.marcely.bedwars.api.player.PlayerStats;
import de.marcely.bedwars.api.world.hologram.HologramControllerType;
import de.marcely.bedwars.libraries.com.cryptomorin.xseries.XMaterial;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.Pair;
import de.marcely.bedwars.tools.location.XYZD;
import de.marcely.bedwars.tools.location.XYZYP;
import java.io.BufferedReader;
import java.io.File;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.BiConsumer;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;
import de.marcely.bedwars.MBedwars;
import de.marcely.bedwars.api.impl.world.ImplWorldStorage;
import de.marcely.bedwars.arena.Arena;
import de.marcely.bedwars.arena.spawner.DropType;
import de.marcely.bedwars.arena.spawner.Spawner;
import de.marcely.bedwars.arena.regen.SaveBlocksOperation;
import de.marcely.bedwars.arena.stats.PlayerProperties;
import de.marcely.bedwars.compat.material.MaterialUtil;
import de.marcely.bedwars.config.Config;
import de.marcely.bedwars.config.ConfigValue;
import de.marcely.bedwars.config.game.SpawnerConfig;
import de.marcely.bedwars.core.Files;
import de.marcely.bedwars.core.Registry;
import de.marcely.bedwars.core.Service;
import de.marcely.bedwars.util.StringUtil;

public abstract class BaseBedwars1058Migration extends AbstractMigrationProcess {
   public boolean isModifyingPlayerData() {
      return true;
   }

   public abstract String getPluginName();

   @Nullable
   protected Plugin getPlugin() {
      return Bukkit.getPluginManager().getPlugin(this.getPluginName());
   }

   protected File getPluginFolder() {
      return new File(Files.pluginsDir, this.getPluginName());
   }

   protected File getGeneratorsFile() {
      return new File(this.getPluginFolder(), "generators.yml");
   }

   protected File getArenasFolder() {
      return new File(this.getPluginFolder(), "Arenas");
   }

   @Nullable
   protected abstract Connection openDatabaseConnection();

   @Override
   public void migrate() {
      if (this.getPlugin() == null) {
         this.fail("\"" + this.getPluginName() + "\" is currently not actively running on the server");
      } else {
         File var1 = this.getPluginFolder();
         this.getLogger().info("Looking for the \"" + var1.getName() + "\" folder...");
         if (!var1.exists()) {
            File var2 = MBedwars.instance.getDataFolder().getParentFile().getParentFile();
            this.fail("Couldn't find plugin folder at \"" + var2.toURI().relativize(var1.toURI()).getPath() + "\"");
         } else {
            this.migrateGenerators();
            this.migrateArenas();
            this.migratePlayerStats();
            this.migrateConfigs();
         }
      }
   }

   private void migrateGenerators() {
      File var1 = this.getGeneratorsFile();
      if (!var1.exists()) {
         this.getLogger().warning("Skipped migration of the generators (aka spawners with this plugin) as the file does not exist");
      } else {
         YamlConfiguration var2 = new YamlConfiguration();

         try {
            BufferedReader var3 = java.nio.file.Files.newBufferedReader(var1.toPath(), StandardCharsets.UTF_8);

            try {
               var2.load(var3);
            } catch (Throwable var10) {
               if (var3 != null) {
                  try {
                     var3.close();
                  } catch (Throwable var9) {
                     var10.addSuppressed(var9);
                  }
               }

               throw var10;
            }

            if (var3 != null) {
               var3.close();
            }
         } catch (Exception var11) {
            this.getLogger().warning("An error occurred while loading the spawners file \"" + var1.getName() + "\"");
         }

         AtomicInteger var12 = new AtomicInteger();
         BiConsumer<String, DropType> var4 = (var3x, var4x) -> {
            if (DropType.findByNameOrId(var3x, null) == null) {
               ConfigurationSection var5x = var2.getConfigurationSection("Default." + var3x);
               if (var5x != null) {
                  ItemStack var6x = var4x.getIcon();
                  var6x.setAmount(var5x.getInt("amount", 1));
                  var4x.setConfigDroppingMaterials(new ItemStack[]{var6x});
                  var4x.setDropDuration(PerArenaExpression.constNumber((double)var5x.getInt("delay", 1)));
                  if (!Registry.DROP_TYPE.putIfAbsent(var4x.getId(), var4x).isPresent()) {
                     var12.incrementAndGet();
                     this.getLogger().info("Converted spawner \"" + var4x.getName() + "\"");
                  }
               }
            }
         };
         DropType var5 = new DropType("iron", "Iron", null);
         DropType var6 = new DropType("gold", "Gold", null);
         DropType var7 = new DropType("diamond", "Diamond", "Diamonds");
         DropType var8 = new DropType("emerald", "Emerald", "Emeralds");
         var5.setIcon(XMaterial.IRON_INGOT.parseItem());
         var5.setTranquil(true);
         var6.setIcon(XMaterial.GOLD_INGOT.parseItem());
         var6.setTranquil(true);
         var7.setIcon(XMaterial.DIAMOND.parseItem());
         var7.setHologramMaterial(XMaterial.DIAMOND_BLOCK.parseItem());
         var7.setTranquil(true);
         var8.setIcon(XMaterial.EMERALD.parseItem());
         var8.setHologramMaterial(XMaterial.EMERALD_BLOCK.parseItem());
         var8.setTranquil(true);
         var4.accept("iron", var5);
         var4.accept("gold", var6);
         var4.accept("diamond", var7);
         var4.accept("emerald", var8);
         if (var12.get() == 0) {
            this.getLogger().info("No spawners were converted as they're all already present");
         } else {
            SpawnerConfig.save();
         }
      }
   }

   private void migrateArenas() {
      File var1 = this.getArenasFolder();
      if (!var1.exists()) {
         this.getLogger().warning("Skipped migration of arenas as the \"Arenas\" folder does not exist");
      } else {
         this.getLogger().info("Trying to locate and load all YAML files of the arenas...");
         Collection var2 = Arrays.stream(var1.listFiles()).filter(var0 -> var0.getName().endsWith(".yml")).flatMap(var1x -> {
            YamlConfiguration var2x = new YamlConfiguration();

            try {
               BufferedReader var3x = java.nio.file.Files.newBufferedReader(var1x.toPath(), StandardCharsets.UTF_8);

               try {
                  var2x.load(var3x);
               } catch (Throwable var7) {
                  if (var3x != null) {
                     try {
                        var3x.close();
                     } catch (Throwable var6x) {
                        var7.addSuppressed(var6x);
                     }
                  }

                  throw var7;
               }

               if (var3x != null) {
                  var3x.close();
               }
            } catch (Exception var8x) {
               this.getLogger().warning("An error occurred while loading the arena file \"" + var1x.getName() + "\"");
               var8x.printStackTrace();
               return Stream.empty();
            }

            return Stream.of(new Pair(var1x, var2x));
         }).collect(Collectors.toList());
         if (var2.isEmpty()) {
            this.getLogger().info("Couldn't find any valid files in the \"Arenas\" folder. Skipping the step");
         } else {
            this.getLogger().info("Loaded " + var2.size() + " arenas. Converting them now");
            int var3 = 0;
            int var4 = 0;

            for (Pair<File, FileConfiguration> var6 : (List<Pair<File, FileConfiguration>>)var2) {
               try {
                  if (this.migrateArena((File)var6.getKey(), (FileConfiguration)var6.getValue())) {
                     var3++;
                  } else {
                     var4++;
                  }
               } catch (Exception var8) {
                  var8.printStackTrace();
                  var4++;
               }
            }

            this.getLogger().info("Finished converting all the arenas. Was successful for " + var3 + (var4 >= 1 ? ", however it failed for " + var4 : ""));
         }
      }
   }

   private boolean migrateArena(File var1, FileConfiguration var2) {
      String var3 = var1.getName().replace(".yml", "");
      if (Service.arenasContainer.resolveLocalArena(var3) != null) {
         this.getLogger().info("Skipped converting arena \"" + var3 + "\" as there's already one with the exact same name");
         return false;
      }

      this.getLogger().info("Converting arena \"" + var3 + "\"...");
      Arena var4 = new Arena();
      World var5 = Bukkit.getWorld(var3);
      ArrayList<Location> var6 = new ArrayList<>();
      ArrayList<Location> var7 = new ArrayList<>();
      if (var5 == null) {
         this.getLogger().warning("Skipped converting arena \"" + var3 + "\" as its world isn't currently loaded");
         return false;
      }

      var4.setName(var3);
      var4.setWorld(var5);
      var4.setRegenerationType(RegenerationType.WORLD);
      if (!var2.getString("display-name", "").isEmpty()) {
         var4.setHasCustomName(true);
         var4.setCustomName(var2.getString("display-name"));
      }

      var4.setMinPlayers(var2.getInt("minPlayers", 2));
      var4.setPlayersPerTeam(var2.getInt("maxInTeam", 2));
      BiConsumer<ConfigurationSection, String> var8 = (var2x, var3x) -> {
         List<String> var4x = var2x.getStringList(var3x);
         if (var4x != null && !var4x.isEmpty()) {
            DropType var5x = DropType.findByNameOrId(var3x, null);
            if (var5x == null) {
               this.getLogger()
                  .warning(
                     "Failed to identify the \""
                        + var3x
                        + "\" spawner. You might want to add the type manually into the spawners config file and into the arena"
                  );
            } else {
               for (String var7x : var4x) {
                  var4.addSpawner(Spawner.create(var5x, var4, parseLocation(var7x)));
               }
            }
         }
      };
      ConfigurationSection var9 = var2.getConfigurationSection("generator");
      if (var9 != null) {
         Service.synchronizer.runOnMainThreadAndWait(() -> {
            var8.accept(var9, "Iron");
            var8.accept(var9, "Gold");
            var8.accept(var9, "Diamond");
            var8.accept(var9, "Emerald");
         });
      }

      ConfigurationSection var10 = var2.getConfigurationSection("Team");
      if (var10 != null && !var10.getKeys(false).isEmpty()) {
         for (String var12 : var10.getKeys(false)) {
            ConfigurationSection var13 = var10.getConfigurationSection(var12);
            String var14 = var13.getString("Color");
            switch (var14.toLowerCase()) {
               case "aqua":
                  var14 = "cyan";
                  break;
               case "dark_green":
                  var14 = "green";
                  break;
               case "green":
                  var14 = "light_green";
                  break;
               case "dark_gray":
                  var14 = "gray";
                  break;
               case "gray":
                  var14 = "light_gray";
            }

            Team var19 = Team.getByName(var14);
            if (var19 == null) {
               this.getLogger().warning("Failed to identify the team \"" + var12 + "\" for arena \"" + var3 + "\". Skipping the arena");
               return false;
            }

            var4.getTeamsHandler().setTeamEnabled(var19, true);
            if (!var13.getString("Spawn", "").isEmpty()) {
               var4.getTeamsHandler().setSpawnLocation(parseLocation(var13.getString("Spawn")), var19);
            }

            if (!var13.getString("Bed", "").isEmpty()) {
               XYZD var20 = new XYZD(parseLocation(var13.getString("Bed")));
               Service.synchronizer
                  .runOnMainThreadAndWait(
                     () -> {
                        byte var7x = 2;
                        boolean var8x = false;

                        for (int var9x = -2; var9x <= 2; var9x++) {
                           for (int var10x = -2; var10x <= 2; var10x++) {
                              for (int var11 = -2; var11 <= 2; var11++) {
                                 Block var12x = var20.clone().add(var9x, var10x, var11).getBlock(var5);
                                 if (MaterialUtil.isBed(var12x.getType(), true)) {
                                    var4.setBedBlock(var12x, var19);
                                    var8x = true;
                                 }
                              }
                           }
                        }

                        if (!var8x) {
                           var4.setBedBlock(var20.getBlock(var5), var19);
                           this.getLogger()
                              .warning(
                                 "Couldn't find existing bed block \""
                                    + var12
                                    + "\" for arena \""
                                    + var3
                                    + "\" and team "
                                    + var19.getDisplayName()
                                    + ". Rotation might be off due that, you have to fix that manually."
                              );
                        }
                     }
                  );
            }

            if (!var13.getString("Shop", "").isEmpty()) {
               var6.add(parseLocation(var13.getString("Shop")).toLocation(var5));
            }

            if (!var13.getString("Upgrade", "").isEmpty()) {
               var7.add(parseLocation(var13.getString("Upgrade")).toLocation(var5));
            }

            var8.accept(var13, "Iron");
            var8.accept(var13, "Gold");
            var8.accept(var13, "Diamond");
         }

         ConfigurationSection var17 = var2.getConfigurationSection("waiting");
         if (var17 != null && !var17.getString("Loc", "").isEmpty()) {
            var4.setLobbyLocation(parseLocation(var17.getString("Loc")).toLocation(var5));
         }

         AtomicBoolean var18 = new AtomicBoolean(false);
         Service.synchronizer
            .runOnMainThreadAndWait(
               () -> {
                  if (!Service.arenasContainer.registerArena(var4)) {
                     this.getLogger().warning("An unknown error occured while adding the arena \"" + var3 + "\"");
                  } else {
                     var4.setStatus(ArenaStatus.STOPPED);
                     SaveBlocksOperation.builder().arena(var4).callback(var2xx -> {
                        if (var2xx.getResult() != SaveResult.SUCCESS) {
                           this.getLogger().warning("Failed to save blocks for arena \"" + var3 + "\": " + var2xx.getResult());
                        }
                     }).build().run();
                     Set var8x = var4.checkIssues(true);
                     if (var8x.isEmpty()) {
                        var4.setStatus(ArenaStatus.LOBBY);
                     }

                     var4.save();
                     ConfigurationSection var13x = var2.getConfigurationSection("game-rules");
                     if (var13x != null) {
                        for (String var10x : var13x.getKeys(false)) {
                           try {
                              var5.setGameRuleValue(var10x, var13x.get(var10x).toString());
                           } catch (Exception var12x) {
                              this.getLogger().warning("Failed to set game-rule \"" + var10x + "\" for arena \"" + var3 + "\": " + var12x.getMessage());
                           }
                        }
                     }

                     BiConsumer<List<Location>, HologramControllerType> var14x = (var1xx, var2xx) -> {
                        ImplWorldStorage var3xx = (ImplWorldStorage)Registry.WORLD_STORAGE.get(var5.getName()).get();

                        for (Location var5xx : var1xx) {
                           var5xx.setWorld(var3xx.asBukkit());
                           boolean var6xx = var3xx.getHolograms()
                              .stream()
                              .anyMatch(var2xxx -> var2xxx.getControllerType() == var2xx && var2xxx.getLocation().distance(var5xx) <= 0.5);
                           if (!var6xx) {
                              var3xx.spawnHologram(var2xx, var5xx).setPersistent(true);
                           }
                        }
                     };
                     var14x.accept(var6, HologramControllerType.DEALER);
                     var14x.accept(var7, HologramControllerType.UPGRADE_DEALER);
                     var18.set(true);
                  }
               }
            );
         return var18.get();
      } else {
         this.getLogger().warning("Skipping arena \"" + var3 + "\" as it doesn't have any teams configured");
         return false;
      }
   }

   private void migratePlayerStats() { try {
      this.getLogger().info("Trying to inject ourselves into the plugin's database...");
      Connection var1 = this.openDatabaseConnection();
      if (var1 != null) {
         PreparedStatement var3 = var1.prepareStatement("SELECT COUNT(*) FROM `global_stats`");

         int var2;
         try {
            ResultSet var4 = var3.executeQuery();
            var4.next();
            var2 = var4.getInt(1);
         } catch (Throwable var22) {
            if (var3 != null) {
               try {
                  var3.close();
               } catch (Throwable var21) {
                  var22.addSuppressed(var21);
               }
            }

            throw var22;
         }

         if (var3 != null) {
            var3.close();
         }

         this.getLogger().info("Starting conversion of " + var2 + " player stats");
         long var23 = System.currentTimeMillis();
         int var5 = 0;
         int var6 = 0;
         ResultSet var7 = var1.prepareStatement("SELECT * FROM `global_stats`").executeQuery();

         while (var7.next()) {
            if (System.currentTimeMillis() - var23 >= 3000L) {
               var23 = System.currentTimeMillis();
               this.getLogger().info("Converted " + (var5 + var6) + " of " + var2 + " player stats (" + Math.round((double)(var5 + var6) / var2 * 100.0) + "%)");
            }

            UUID var8 = UUID.fromString(var7.getString("uuid"));
            String var9 = var7.getString("name");
            int var10 = var7.getInt("wins");
            int var11 = var7.getInt("kills");
            int var12 = var7.getInt("final_kills");
            int var13 = var7.getInt("looses");
            int var14 = var7.getInt("deaths");
            int var15 = var7.getInt("beds_destroyed");
            int var16 = var7.getInt("games_played");
            Timestamp var17 = var7.getTimestamp("last_play");
            AtomicReference var18 = new AtomicReference();
            AtomicReference var19 = new AtomicReference();
            final CountDownLatch var20 = new CountDownLatch(1);
            Service.playerPropertiesStorage.getOrLoad(var8, var2x -> {
               var19.set(var2x);
               var20.countDown();
            });
            if (!var20.await(15L, TimeUnit.SECONDS)) {
               this.fail("Failed to sync properties for player " + var8 + " after 15s. Overloaded database?");
               return;
            }

            if (((PlayerProperties)var19.get()).get("bedwars:username").isPresent()) {
               var6++;
            } else {
               final CountDownLatch var20b = new CountDownLatch(1);
               Service.playerStatsStorage.getOrLoad(var8, var2x -> {
                  var18.set(var2x);
                  var20b.countDown();
               });
               if (!var20b.await(15L, TimeUnit.SECONDS)) {
                  this.fail("Failed to sync stats for player " + var8 + " after 15s. Overloaded database?");
                  return;
               }

               DefaultPlayerStatSet.WINS.setValue((PlayerStats)var18.get(), var10);
               DefaultPlayerStatSet.LOSES.setValue((PlayerStats)var18.get(), var11);
               DefaultPlayerStatSet.KILLS.setValue((PlayerStats)var18.get(), var12);
               DefaultPlayerStatSet.FINAL_KILLS.setValue((PlayerStats)var18.get(), var13);
               DefaultPlayerStatSet.DEATHS.setValue((PlayerStats)var18.get(), var14);
               DefaultPlayerStatSet.BEDS_DESTROYED.setValue((PlayerStats)var18.get(), var15);
               DefaultPlayerStatSet.ROUNDS_PLAYED.setValue((PlayerStats)var18.get(), var16);
               DefaultPlayerStatSet.PLAY_TIME.setValue((PlayerStats)var18.get(), var16 * 60000L * 13L + ThreadLocalRandom.current().nextInt(1200000));
               ((PlayerProperties)var19.get()).set("bedwars:username", var9);
               ((PlayerProperties)var19.get()).set("bedwars:last_login", "" + var17.getTime());
               final CountDownLatch var20c = new CountDownLatch(2);
               ((de.marcely.bedwars.arena.stats.PlayerStats)var18.get()).setReadOnly(false);
               ((de.marcely.bedwars.arena.stats.PlayerStats)var18.get()).save(() -> var20c.countDown());
               ((PlayerProperties)var19.get()).setReadOnly(false);
               ((PlayerProperties)var19.get()).save(() -> var20c.countDown());
               if (!var20c.await(15L, TimeUnit.SECONDS)) {
                  this.fail("Failed to sync changed stats&props for player " + var8 + " after 15s. Overloaded database?");
                  return;
               }

               var5++;
            }
         }

         var1.close();
         this.getLogger()
            .info(
               "Done converting all player stats! "
                  + (var5 + var6)
                  + " in total, "
                  + var5
                  + " successfully and "
                  + var6
                  + " were skipped as they already existed in the database"
            );
      }
    } catch (Throwable _st) { throw BaseBedwars1058Migration._sneakyThrow(_st); } }

   private void migrateConfigs() {
      this.getLogger().info("Copying over some configs...");
      if (!ConfigValue.spawnerhologram_hide_playerbase) {
         ConfigValue.spawnerhologram_hide_playerbase = true;
         Config.save();
      }

      this.getLogger().info("Done applying some changes to the configs!");
   }

   private static XYZYP parseLocation(String var0) {
      String[] var1 = StringUtil.split(var0, ',');
      return new XYZYP(Double.parseDouble(var1[0]), Double.parseDouble(var1[1]), Double.parseDouble(var1[2]), parseFloatOrZero(var1[3]), parseFloatOrZero(var1[4]));
   }

   private static float parseFloatOrZero(String var0) {
      Float var1 = StringUtil.parseFloat(var0);
      return var1 != null ? var1 : 0.0F;
   }

   @SuppressWarnings("unchecked")
   private static <E extends Throwable> RuntimeException _sneakyThrow(Throwable _e) throws E {
      throw (E)_e;
   }
}
