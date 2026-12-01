package de.marcely.bedwars.command.admin;

import de.marcely.bedwars.core.Registry.PluginEntry;
import de.marcely.bedwars.config.Sounds.SoundEntry;
import de.marcely.bedwars.api.GameAPI;
import de.marcely.bedwars.api.arena.AddPlayerCause;
import de.marcely.bedwars.api.arena.ArenaPersistentStorage;
import de.marcely.bedwars.api.arena.ArenaStatus;
import de.marcely.bedwars.api.arena.KickReason;
import de.marcely.bedwars.api.arena.RegenerationType;
import de.marcely.bedwars.api.arena.Team;
import de.marcely.bedwars.api.arena.BedDestructionInfo.Cause;
import de.marcely.bedwars.api.arena.picker.ArenaPicker;
import de.marcely.bedwars.api.arena.picker.condition.ArenaConditionGroup;
import de.marcely.bedwars.api.event.player.PlayerUseSpecialItemEvent;
import de.marcely.bedwars.api.exception.ArenaConditionParseException;
import de.marcely.bedwars.api.exception.ArenaPickerParseException;
import de.marcely.bedwars.api.game.scoreboard.ScoreboardType;
import de.marcely.bedwars.api.game.specialitem.SpecialItem;
import de.marcely.bedwars.api.game.specialitem.SpecialItemType;
import de.marcely.bedwars.api.game.spectator.SpectatorItemHandler;
import de.marcely.bedwars.api.player.DefaultPlayerStatSet;
import de.marcely.bedwars.api.remote.RemoteAPI;
import de.marcely.bedwars.api.remote.RemoteArena;
import de.marcely.bedwars.api.world.hologram.HologramControllerType;
import de.marcely.bedwars.api.world.hologram.HologramEntity;
import de.marcely.bedwars.api.world.hologram.HologramSkinType;
import de.marcely.bedwars.api.world.hologram.HologramEquipment.Slot;
import de.marcely.bedwars.api.world.hologram.skin.LivingEntityHologramSkin;
import de.marcely.bedwars.libraries.com.cryptomorin.xseries.XMaterial;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.DynamicItemStack;
import de.marcely.bedwars.tools.Either;
import de.marcely.bedwars.tools.Pair;
import de.marcely.bedwars.tools.Skin;
import de.marcely.bedwars.tools.VarParticle;
import de.marcely.bedwars.tools.gui.type.AnvilGUI;
import de.marcely.bedwars.tools.location.XYZ;
import de.marcely.bedwars.tools.location.XYZYP;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.Map.Entry;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Function;
import java.util.stream.Collectors;
import net.md_5.bungee.api.chat.BaseComponent;
import net.md_5.bungee.api.chat.ComponentBuilder;
import net.md_5.bungee.api.chat.HoverEvent;
import net.md_5.bungee.api.chat.TextComponent;
import net.md_5.bungee.api.chat.HoverEvent.Action;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.OfflinePlayer;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.WorldCreator;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.Skull;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.SkullMeta;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;
import org.bukkit.util.Vector;
import de.marcely.bedwars.MBedwars;
import de.marcely.bedwars.api.impl.world.ImplWorldStorage;
import de.marcely.bedwars.arena.Arena;
import de.marcely.bedwars.arena.Border;
import de.marcely.bedwars.arena.spawner.Spawner;
import de.marcely.bedwars.arena.spectator.Spectator;
import de.marcely.bedwars.arena.picker.ArenaConditionParser;
import de.marcely.bedwars.arena.picker.ArenaPickerParser;
import de.marcely.bedwars.arena.regen.block.RBlock;
import de.marcely.bedwars.arena.regen.RegenerationQueue;
import de.marcely.bedwars.arena.regen.Regenerator;
import de.marcely.bedwars.arena.regen.region.RegionContainerFile;
import de.marcely.bedwars.arena.regen.region.RegionContainerReadData;
import de.marcely.bedwars.arena.stats.PlayerRecord;
import de.marcely.bedwars.command.BaseCommandHandler;
import de.marcely.bedwars.compat.BukkitUtil;
import de.marcely.bedwars.compat.material.MItemStack;
import de.marcely.bedwars.compat.material.MMaterial;
import de.marcely.bedwars.compat.material.MaterialDye;
import de.marcely.bedwars.compat.material.MaterialDyeGroup;
import de.marcely.bedwars.compat.material.MaterialUtil;
import de.marcely.bedwars.compat.Version;
import de.marcely.bedwars.config.ConfigValue;
import de.marcely.bedwars.config.Sounds;
import de.marcely.bedwars.core.Console;
import de.marcely.bedwars.core.Registry;
import de.marcely.bedwars.core.Service;
import de.marcely.bedwars.gui.item.SpectatorItem;
import de.marcely.bedwars.hologram.entity.ArmorStand;
import de.marcely.bedwars.hologram.entity.ArmorStandParameters;
import de.marcely.bedwars.hologram.packet.PacketHologram;
import de.marcely.bedwars.hologram.packet.PacketHologramFactory;
import de.marcely.bedwars.hologram.packet.PacketHologramType;
import de.marcely.bedwars.hook.placeholder.PlaceholderHook;
import de.marcely.bedwars.message.Message;
import de.marcely.bedwars.message.Messages;
import de.marcely.bedwars.util.ColorUtil;
import de.marcely.bedwars.util.CryptoUtil;
import de.marcely.bedwars.util.Util;

public final class DebugCommand extends BaseCommandHandler {
   private HologramEntity debugHologram;
   private BukkitTask tpsLagTask;

   public void onFire(final CommandSender var1, String var2, String[] var3) {
      final Player var4 = var1 instanceof Player ? (Player)var1 : null;
      if (var3.length == 0) {
         String var31 = "mbedwars";
         var1.sendMessage(ChatColor.YELLOW + "/" + "mbedwars" + " debug 0 <arena> = Region file info of arena");
         var1.sendMessage(ChatColor.YELLOW + "/" + "mbedwars" + " debug 1 <name> [pitch] [volume] = Play the sound");
         var1.sendMessage(ChatColor.YELLOW + "/" + "mbedwars" + " debug 2 <arena picker> = Test arena picker");
         var1.sendMessage(ChatColor.YELLOW + "/" + "mbedwars" + " debug 3 = Info about the regen queue");
         var1.sendMessage(ChatColor.YELLOW + "/" + "mbedwars" + " debug 4 = Test the border");
         var1.sendMessage(ChatColor.YELLOW + "/" + "mbedwars" + " debug 5 [winner team] = Ends your current arena");
         var1.sendMessage(ChatColor.YELLOW + "/" + "mbedwars" + " debug 6 <arena> <1/2> = Changes your scoreboard to the arena one");
         var1.sendMessage(ChatColor.YELLOW + "/" + "mbedwars" + " debug 7 <team> [arena] = Fake bed break");
         var1.sendMessage(ChatColor.YELLOW + "/" + "mbedwars" + " debug 8 = Save all (remote) player data");
         var1.sendMessage(ChatColor.YELLOW + "/" + "mbedwars" + " debug 9 <radius> <arena picker> = Remove duped spawners (same type within radius)");
         var1.sendMessage(ChatColor.YELLOW + "/" + "mbedwars" + " debug 10 [...] = Test the hologram API");
         var1.sendMessage(ChatColor.YELLOW + "/" + "mbedwars" + " debug 11 = Open a test anvil gui");
         var1.sendMessage(ChatColor.YELLOW + "/" + "mbedwars" + " debug 12 <number in milis> [uuid] = Change your playtime to the number");
         var1.sendMessage(ChatColor.YELLOW + "/" + "mbedwars" + " debug 13 [arena] = Force start an arena");
         var1.sendMessage(ChatColor.YELLOW + "/" + "mbedwars" + " debug 14 <arena> = Test bed placement (can break arena!)");
         var1.sendMessage(ChatColor.YELLOW + "/" + "mbedwars" + " debug 15 = Test looking blockface detection");
         var1.sendMessage(ChatColor.YELLOW + "/" + "mbedwars" + " debug 16 = Spawns a holographic armorstand at your location");
         var1.sendMessage(ChatColor.YELLOW + "/" + "mbedwars" + " debug 17 = Returns the arenas that are at your current position");
         var1.sendMessage(ChatColor.YELLOW + "/" + "mbedwars" + " debug 18 = Get all dyes");
         var1.sendMessage(ChatColor.YELLOW + "/" + "mbedwars" + " debug 19 <1/2> = Set/Get a skull texture of a block");
         var1.sendMessage(ChatColor.YELLOW + "/" + "mbedwars" + " debug 20 <achievement> = (Forcefully) gives you this achievement");
         var1.sendMessage(ChatColor.YELLOW + "/" + "mbedwars" + " debug 21 [arena] = Spawn every bed in your arena");
         var1.sendMessage(ChatColor.YELLOW + "/" + "mbedwars" + " debug 22 <arena> <team> = Join arena with team");
         var1.sendMessage(ChatColor.YELLOW + "/" + "mbedwars" + " debug 23 = Returns the data of the look at which you are looking at");
         var1.sendMessage(ChatColor.YELLOW + "/" + "mbedwars" + " debug 24 = Returns if config is enabled: tab-removenonplayers | player-color");
         var1.sendMessage(ChatColor.YELLOW + "/" + "mbedwars" + " debug 25 = Remove all holographic watchers and by that cause them to resend");
         var1.sendMessage(ChatColor.YELLOW + "/" + "mbedwars" + " debug 26 <arena> = Test chunk unloads for region arena");
         var1.sendMessage(ChatColor.YELLOW + "/" + "mbedwars" + " debug 27 <item> = Parse&get item");
         var1.sendMessage(ChatColor.YELLOW + "/" + "mbedwars" + " debug 28 <name> = Get value of a config of config.yml");
         var1.sendMessage(ChatColor.YELLOW + "/" + "mbedwars" + " debug 29 <team> = Change your team");
         var1.sendMessage(ChatColor.YELLOW + "/" + "mbedwars" + " debug 30 = Use the fireball item");
         var1.sendMessage(ChatColor.YELLOW + "/" + "mbedwars" + " debug 31 <special item> [amount] = Gives you the special item");
         var1.sendMessage(ChatColor.YELLOW + "/" + "mbedwars" + " debug 32 <key> = Remove property");
         var1.sendMessage(ChatColor.YELLOW + "/" + "mbedwars" + " debug 33 <key> <value> = Set property value");
         var1.sendMessage(ChatColor.YELLOW + "/" + "mbedwars" + " debug 34 <new time> = Change the game time of your arena (in seconds)");
         var1.sendMessage(ChatColor.YELLOW + "/" + "mbedwars" + " debug 35 <str> = Parse message string with keys and papi");
         var1.sendMessage(ChatColor.YELLOW + "/" + "mbedwars" + " debug 36 <text> = Parse the placeholders under your name using a PAPI plugin");
         var1.sendMessage(ChatColor.YELLOW + "/" + "mbedwars" + " debug 37 = Manually run autosave");
         var1.sendMessage(ChatColor.YELLOW + "/" + "mbedwars" + " debug 38 [target tps] = Fake TPS lag (no arg to cancel)");
         var1.sendMessage(ChatColor.YELLOW + "/" + "mbedwars" + " debug 39 [handler id] = Use spectator item with id or list all handlers");
         var1.sendMessage(ChatColor.YELLOW + "/" + "mbedwars" + " debug 40 = Info about team states in an arena");
         var1.sendMessage(ChatColor.YELLOW + "/" + "mbedwars" + " debug 41 = Debug info of bungee message transmitter");
         var1.sendMessage(ChatColor.YELLOW + "/" + "mbedwars" + " debug 42 <arena> = Get perma loaded chunks");
         var1.sendMessage(ChatColor.YELLOW + "/" + "mbedwars" + " debug 43 = Auto cloning manager info");
         var1.sendMessage(ChatColor.YELLOW + "/" + "mbedwars" + " debug 44 <uuid> = Try to fetch skin and get skull");
         var1.sendMessage(ChatColor.YELLOW + "/" + "mbedwars" + " debug 45 <arena> = Display persistent storage entries (hover over them)");
         var1.sendMessage(ChatColor.YELLOW + "/" + "mbedwars" + " debug 46 = Leave the match without ending it");
         var1.sendMessage(ChatColor.YELLOW + "/" + "mbedwars" + " debug 47 = Reload config.yml");
         var1.sendMessage(ChatColor.YELLOW + "/" + "mbedwars" + " debug 48 = Debug info of ParallelFileIO");
         var1.sendMessage(ChatColor.YELLOW + "/" + "mbedwars" + " debug 49 = Test fireball knockback");
         var1.sendMessage(ChatColor.YELLOW + "/" + "mbedwars" + " debug 50 <name> = Create a new void world");
         var1.sendMessage(ChatColor.YELLOW + "/" + "mbedwars" + " debug 51 = Remove garbage maps (1.8.8 only)");
      } else {
         String var5 = var3[0];
         if (var5.equals("0")) {
            if (var3.length == 1) {
               var1.sendMessage("Missing arena");
               return;
            }

            Arena var6 = Service.arenasContainer.resolveLocalArena(var3[1]);
            if (var6 == null) {
               var1.sendMessage("Unknown arena");
               return;
            }

            if (var6.getRegenerationType() != RegenerationType.REGION) {
               var1.sendMessage("Region only");
               return;
            }

            try {
               RegionContainerReadData var7 = RegionContainerFile.readFromFile(Regenerator.getSaveFile(var6), 0, 0);

               try {
                  var1.sendMessage("Result: " + var7.getResult());
                  var1.sendMessage("Container Version: " + var7.getFormatVersion());
                  var1.sendMessage("MC Version: " + var7.getMinecraftVersion());
                  var1.sendMessage("Entities: " + var7.getEntities().size());
                  int var9 = 0;

                  RBlock var8;
                  while ((var8 = var7.getFetcher().fetchNextBlock()) != null && !var8.isSentinel()) {
                     var9++;
                  }

                  var1.sendMessage("Non-Air Blocks: " + var9);
               } catch (Throwable var29) {
                  if (var7 != null) {
                     try {
                        var7.close();
                     } catch (Throwable var20) {
                        var29.addSuppressed(var20);
                     }
                  }

                  throw var29;
               }

               if (var7 != null) {
                  var7.close();
               }
            } catch (Exception var30) {
               var30.printStackTrace();
            }
         } else if (var5.equals("1")) {
            SoundEntry var32 = Sounds.getById(var3[1]);
            float var71 = var3.length > 2 ? Float.parseFloat(var3[2]) : 1.0F;
            float var97 = var3.length > 3 ? Float.parseFloat(var3[3]) : 1.0F;
            if (var32 == null) {
               Sound var128 = BukkitUtil.parseSound(var3[1]);
               if (var128 == null) {
                  var1.sendMessage(ChatColor.RED + "Unknown sound");
               } else {
                  var4.playSound(var4.getLocation(), var128, var97, var71);
               }
            } else {
               var32.getSound().play(var4);
            }
         } else if (var5.equals("2")) {
            ArenaPicker var33 = null;
            ArrayList<RemoteArena> var72 = null;
            boolean var98 = var3[1].equals("log");

            try { if (false) throw (ArenaPickerParseException)null; if (false) throw (ArenaConditionParseException)null;
               var33 = new ArenaPickerParser().parse(String.join(" ", Arrays.copyOfRange(var3, var98 ? 2 : 1, var3.length)));
            } catch (ArenaPickerParseException | ArenaConditionParseException var27) {
               var1.sendMessage(ChatColor.RED + "A syntax error occurred: " + ChatColor.GOLD + var27.getMessage());
               if (var98) {
                  var27.printStackTrace();
               }

               return;
            }

            if (var98) {
               Console.info(var33.toString());
            }

            if (var33.getCondition() != null) {
               var72 = new ArrayList<>();

               for (RemoteArena var10 : RemoteAPI.get().getArenas()) {
                  if (var33.getCondition().check(var10)) {
                     var72.add(var10);
                  }
               }
            } else {
               var72 = new ArrayList<>(RemoteAPI.get().getArenas());
            }

            var1.sendMessage(ChatColor.GRAY + "Testing picker: " + var33.serialize());
            if (var72.isEmpty()) {
               var1.sendMessage(ChatColor.GREEN + "Success! But no arenas were found.");
            } else {
               var1.sendMessage(ChatColor.GREEN + "Success! Arenas: " + String.join(", ", var72.stream().map(var0 -> var0.getName()).toArray(String[]::new)));
            }
         } else if (var5.equals("3")) {
            Function<Collection<RegenerationQueue.QueuedEntry>, String> var35 = var0 -> var0.stream().map(var0x -> var0x.getArena().getName()).collect(Collectors.joining(", "));
            var1.sendMessage("Queued [" + Service.regenerationQueue.getPendingQueue().size() + "] " + var35.apply(Service.regenerationQueue.getPendingQueue()));
            var1.sendMessage("Processing [" + Service.regenerationQueue.getActiveEntries().size() + "] " + var35.apply(Service.regenerationQueue.getActiveEntries()));
         } else if (var5.equals("4")) {
            final Location var36 = var4.getLocation();
            (new BukkitRunnable() {
               public int tickCount = 0;

               public void run() {
                  if (++this.tickCount >= 600) {
                     this.cancel();
                  } else {
                     Border.renderForPlayer(var4, new XYZ(var36).add(-5.0, -5.0, -5.0), new XYZ(var36).add(10.0, 10.0, 10.0));
                  }
               }
            }).runTaskTimer(MBedwars.instance, 0L, 2L);
         } else if (var5.equals("5")) {
            Team var37 = var3.length >= 2 ? Team.getByName(var3[1]) : null;
            Service.arenasContainer.getArenaByPlayer(var4, true).getEndHandler().endRound(var37);
         } else if (var5.equals("6")) {
            if (var3[2].equals("1")) {
               GameAPI.get().getScoreboardHandler().display(var4, Service.arenasContainer.resolveLocalArena(var3[1]).getApiArena(), ScoreboardType.INGAME);
            } else {
               GameAPI.get().getScoreboardHandler().display(var4, Service.arenasContainer.resolveLocalArena(var3[1]).getApiArena(), ScoreboardType.LOBBY);
            }
         } else if (var5.equals("7")) {
            Arena var38 = var3.length >= 3 ? Service.arenasContainer.resolveLocalArena(var3[2]) : Service.arenasContainer.getArenaByPlayer(var4);
            Team var74 = Team.getByName(var3[1]);
            var38.breakBed(var4, null, var38.getTeamsHandler().getBedLocation(var74).toLocation(var38.getGameWorld()), var74, Cause.DEBUG);
         } else if (var5.equals("8")) {
            long var39 = System.currentTimeMillis();
            int var99 = RemoteAPI.get().getServers().size();
            var1.sendMessage("Ok, starting. RemoteAPI implemented: " + RemoteAPI.get().isAPIActive());
            RemoteAPI.get()
               .saveAllPlayerData(
                  true,
                  true,
                  true,
                  () -> var1.sendMessage("Done! Took " + (System.currentTimeMillis() - var39) / 1000.0 + "s on " + var99 + " servers (incl. local)")
               );
         } else if (var5.equals("9")) {
            try { if (false) throw (ArenaConditionParseException)null;
               boolean var40 = var3[var3.length - 1].equalsIgnoreCase("confirm");
               double var75 = Double.parseDouble(var3[1]);
               ArenaConditionGroup var130 = new ArenaConditionParser().parse(String.join(" ", Arrays.copyOfRange(var3, 2, var3.length)));
               Collection<Arena> var141 = Service.arenasContainer.getAll().stream().filter(var1x -> var130.check((de.marcely.bedwars.api.arena.Arena)var1x.getApiArena())).collect(Collectors.toList());
               ArrayList var11 = new ArrayList();
               var1.sendMessage(ChatColor.GRAY + "Found following cases:");

               for (Arena var13 : var141) {
                  int var14 = 0;

                  boolean var15;
                  do {
                     var15 = false;

                     for (Spawner var17 : var13.getSpawners()) {
                        if (!var11.contains(var17)) {
                           for (Spawner var19 : var13.getSpawners()) {
                              if (var17 != var19
                                 && var17.getInternalDropType() == var19.getInternalDropType()
                                 && !var11.contains(var19)
                                 && !(var17.getLocation().distance(var19.getLocation()) > var75)) {
                                 var14++;
                                 if (var40) {
                                    var19.remove();
                                 }

                                 var11.add(var19);
                                 var15 = true;
                                 break;
                              }
                           }

                           if (var15) {
                              break;
                           }
                        }
                     }
                  } while (var15);

                  if (var14 >= 1) {
                     var1.sendMessage(var13.getName() + ": " + var14);
                  }
               }

               var1.sendMessage("");
               if (!var40) {
                  var1.sendMessage(ChatColor.YELLOW + "Add confirm as the last argument to remove the spawners");
               } else {
                  var1.sendMessage(ChatColor.GREEN + "Removed " + var11.size() + " spawners in total");
               }
            } catch (ArenaConditionParseException var28) {
               throw new RuntimeException(var28);
            }
         } else if (var5.equals("10")) {
            if (var3.length == 1) {
               var1.sendMessage(
                  ChatColor.YELLOW
                     + "Possible args: "
                     + ChatColor.RESET
                     + "spawnbyskin (skin), spawnbycontroller (controller), despawn, tp, move, name (name), info, visradius (number), visperplayer, controller (controller), looknearby, follow, entitytype (type)"
               );
               return;
            }

            switch (var3[1].toLowerCase()) {
               case "spawnbyskin":
                  if (this.debugHologram != null) {
                     this.debugHologram.remove();
                  }

                  if (var3.length == 2) {
                     var1.sendMessage("Missing \"skin\" argument");
                     return;
                  }

                  HologramSkinType var108 = null;

                  try {
                     var108 = HologramSkinType.valueOf(var3[2].toUpperCase());
                  } catch (Exception var26) {
                     var1.sendMessage(
                        "Unknown skin. Possible options: " + Arrays.stream(HologramSkinType.values()).map(Enum::name).collect(Collectors.joining(", "))
                     );
                     return;
                  }

                  this.debugHologram = ImplWorldStorage.getOrLoad(var4.getWorld()).spawnHologram(var108, var4.getLocation());
                  break;
               case "spawnbycontroller":
                  if (this.debugHologram != null) {
                     this.debugHologram.remove();
                  }

                  if (var3.length == 2) {
                     var1.sendMessage("Missing \"controller\" argument");
                     return;
                  }

                  HologramControllerType var106 = null;

                  try {
                     var106 = HologramControllerType.valueOf(var3[2].toUpperCase());
                  } catch (Exception var25) {
                     var1.sendMessage(
                        "Unkown controller. Possible options: "
                           + Arrays.stream(HologramControllerType.values()).map(Enum::name).collect(Collectors.joining(", "))
                     );
                     return;
                  }

                  this.debugHologram = ImplWorldStorage.getOrLoad(var4.getWorld()).spawnHologram(var106, var4.getLocation());
                  break;
               case "despawn":
                  this.debugHologram.remove();
                  break;
               case "tp":
                  this.debugHologram.teleport(var4.getLocation());
                  break;
               case "move":
                  if (!this.debugHologram.exists()) {
                     return;
                  }

                  (new BukkitRunnable() {
                     public void run() {
                        if (!DebugCommand.this.debugHologram.exists()) {
                           this.cancel();
                        } else {
                           Location var1 = DebugCommand.this.debugHologram.getLocation().add(0.01, 0.0, 0.1);
                           var1.setYaw(var1.getYaw() + 0.2F);
                           var1.setPitch(var1.getPitch() + 0.2F);
                           DebugCommand.this.debugHologram.teleport(var1);
                        }
                     }
                  }).runTaskTimer(MBedwars.instance, 1L, 1L);
                  break;
               case "name":
                  this.debugHologram.setDisplayName(ColorUtil.translateColorCodes(var3[2]));
                  break;
               case "info":
                  Location var105 = this.debugHologram.getLocation();
                  var1.sendMessage(ChatColor.YELLOW + "Exists: " + ChatColor.RESET + this.debugHologram.exists());
                  var1.sendMessage(ChatColor.YELLOW + "Skin: " + ChatColor.RESET + this.debugHologram.getSkinType());
                  var1.sendMessage(ChatColor.YELLOW + "Controller: " + ChatColor.RESET + this.debugHologram.getControllerType());
                  var1.sendMessage(
                     ChatColor.YELLOW
                        + "Location: "
                        + ChatColor.RESET
                        + "W:"
                        + var105.getWorld().getName()
                        + " X:"
                        + var105.getX()
                        + " Y:"
                        + var105.getY()
                        + " Z:"
                        + var105.getZ()
                        + " YAW:"
                        + var105.getYaw()
                        + " PITCH:"
                        + var105.getPitch()
                  );
                  var1.sendMessage(ChatColor.YELLOW + "Min Visibility Radius: " + ChatColor.RESET + this.debugHologram.getMinVisibilityRadius());
                  var1.sendMessage(
                     ChatColor.YELLOW
                        + "Nearby players: "
                        + ChatColor.RESET
                        + Arrays.stream(this.debugHologram.getSeeingPlayers()).<CharSequence>map(OfflinePlayer::getName).collect(Collectors.joining(", "))
                  );
                  break;
               case "visradius":
                  this.debugHologram.setMinVisibilityRadius(Integer.parseInt(var3[2]));
                  break;
               case "visperplayer":
                  final AtomicInteger var104 = new AtomicInteger();
                  (new BukkitRunnable() {
                     public void run() {
                        if (!DebugCommand.this.debugHologram.exists()) {
                           this.cancel();
                        } else {
                           var104.incrementAndGet();
                           DebugCommand.this.debugHologram.updatePerPlayerVisibility();
                        }
                     }
                  }).runTaskTimer(MBedwars.instance, 20L, 20L);
                  this.debugHologram.setPerPlayerVisibility(var2x -> var2x == var4 && var104.get() % 2 == 0);
                  break;
               case "controller":
                  HologramControllerType var102 = null;

                  try {
                     var102 = HologramControllerType.valueOf(var3[2].toUpperCase());
                  } catch (Exception var24) {
                     var1.sendMessage(
                        "Unkown controller. Possible options: "
                           + Arrays.stream(HologramControllerType.values()).map(Enum::name).collect(Collectors.joining(", "))
                     );
                     return;
                  }

                  this.debugHologram.setControllerType(var102);
                  break;
               case "looknearby":
                  if (!this.debugHologram.exists()) {
                     return;
                  }

                  final float var101 = this.debugHologram.getLocation().getYaw();
                  final float var131 = this.debugHologram.getLocation().getPitch();
                  (new BukkitRunnable() {
                     public void run() {
                        if (!DebugCommand.this.debugHologram.exists()) {
                           this.cancel();
                        } else {
                           Collection<Entity> var1 = DebugCommand.this.debugHologram.getWorld().asBukkit().getNearbyEntities(DebugCommand.this.debugHologram.getLocation(), 5.0, 5.0, 5.0);
                           Location var2 = DebugCommand.this.debugHologram.getLocation();
                           if (var1.isEmpty()) {
                              var2.setYaw(var101);
                              var2.setPitch(var131);
                              DebugCommand.this.debugHologram.teleport(var2);
                           } else {
                              Entity var3 = var1.stream().min(Comparator.comparingDouble(var1x -> var2.distance(var1x.getLocation()))).get();
                              Vector var4 = var3.getLocation().toVector().subtract(var2.toVector());
                              var2.setDirection(var4);
                              DebugCommand.this.debugHologram.teleport(var2);
                           }
                        }
                     }
                  }).runTaskTimer(MBedwars.instance, 2L, 2L);
                  break;
               case "follow":
                  if (!this.debugHologram.exists()) {
                     return;
                  }

                  (new BukkitRunnable() {
                     public void run() {
                        if (!DebugCommand.this.debugHologram.exists()) {
                           this.cancel();
                        } else {
                           Collection<Entity> var1 = DebugCommand.this.debugHologram.getWorld().asBukkit().getNearbyEntities(DebugCommand.this.debugHologram.getLocation(), 15.0, 15.0, 15.0);
                           Location var2 = DebugCommand.this.debugHologram.getLocation();

                           for (Entity var4 : var1) {
                              if (var4.getType() == EntityType.PLAYER) {
                                 Location var5 = var4.getLocation();
                                 var2.add((var5.getX() - var2.getX()) / 10.0, (var5.getY() - var2.getY()) / 10.0, (var5.getZ() - var2.getZ()) / 10.0);
                                 DebugCommand.this.debugHologram.teleport(var2);
                                 return;
                              }
                           }
                        }
                     }
                  }).runTaskTimer(MBedwars.instance, 2L, 2L);
                  break;
               case "entitytype":
                  if (!this.debugHologram.exists()) {
                     return;
                  }

                  if (this.debugHologram.getSkinType() != HologramSkinType.LIVING) {
                     var1.sendMessage(ChatColor.RED + "Skin must be LIVING");
                     return;
                  }

                  EntityType var100 = BukkitUtil.parseEntityType(var3[2]);
                  if (var100 == null) {
                     var1.sendMessage(ChatColor.RED + "Unknown EntityType");
                     return;
                  }

                  if (!LivingEntity.class.isAssignableFrom(var100.getEntityClass())) {
                     var1.sendMessage(ChatColor.RED + "Not a LivingEntity");
                     return;
                  }

                  ((LivingEntityHologramSkin)this.debugHologram.getSkin()).setEntityType(var100);
                  break;
               default:
                  var1.sendMessage("Unknown arg. Remove it to see all commands");
            }
         } else if (var5.equals("11")) {
            AnvilGUI var42 = new AnvilGUI("Cool name xD");
            var42.setTitle("The title is also working on newer versions :)");
            var42.addListener((var1x, var2x) -> var1.sendMessage("Your message: " + var2x));
            var42.open(var4);
         } else if (var5.equals("12")) {
            UUID var43 = var3.length >= 3 ? UUID.fromString(var3[2]) : var4.getUniqueId();
            Service.playerStatsStorage.getOrLoad(var43, var2x -> {
               DefaultPlayerStatSet.PLAY_TIME.setValue(var2x, Long.valueOf(var3[1]));
               var1.sendMessage("ok, done");
            });
         } else if (var5.equals("13")) {
            Arena var44 = var3.length >= 2 ? Service.arenasContainer.resolveLocalArena(var3[1]) : Service.arenasContainer.getArenaByPlayer(var4);
            if (var44 == null) {
               var1.sendMessage("Unknown arena (or you're not inside one)");
               return;
            }

            var44.setStatus(ArenaStatus.LOBBY);
            int var77 = var44.getMinPlayers();
            var44.setMinPlayers(0);
            var44.setStatus(ArenaStatus.RUNNING);
            var44.setMinPlayers(var77);
         } else if (var5.equals("14")) {
            if (var3.length < 2) {
               var1.sendMessage("Need arena name");
               return;
            }

            Arena var45 = Service.arenasContainer.resolveLocalArena(var3[1]);
            if (var45 == null) {
               var1.sendMessage("Unknown arena");
               return;
            }

            Block var78 = BukkitUtil.getTargetBlock(var4);
            if (var78 == null || !MaterialUtil.isBed(var78.getType(), true)) {
               var1.sendMessage("Not looking at a bed");
               return;
            }

            Team var110 = (Team)var45.getTeamsHandler().getEnabledTeams().iterator().next();
            var45.setBedBlock(var78, var110);
            var45.getTeamsHandler().setBedLocation(var45.getTeamsHandler().getBedLocation(var110).clone().add(0.0, 2.0, 0.0), var110);
            var45.getTeamsHandler().placeBedBlocks(var110);
         } else if (var5.equals("15")) {
            (new BukkitRunnable() {
               public int tickCount = 0;
               public BlockFace lastBlockFace = null;

               public void run() {
                  if (++this.tickCount >= 600) {
                     this.cancel();
                  } else {
                     byte var1 = 5;
                     Block var2 = BukkitUtil.getTargetBlock(var4, 5);
                     if (var2 != null) {
                        Pair var3 = BukkitUtil.raycastBlockFace(var4, var2);
                        BlockFace var4x = var3 != null ? (BlockFace)var3.getKey() : null;
                        if (!Objects.equals(this.lastBlockFace, var4x)) {
                           var4.sendMessage(var4x != null ? var4x.name() : "air");
                        }

                        if (var4x != null) {
                           VarParticle var5 = VarParticle.newDyedMobSpell(Color.LIME);
                           var5.play(((Vector)var3.getValue()).toLocation(var4.getWorld()));
                        }
                     }
                  }
               }
            }).runTaskTimer(MBedwars.instance, 2L, 2L);
         } else if (var5.equals("16")) {
            final PacketHologram var46 = PacketHologramFactory.spawn(PacketHologramType.ARMOR_STAND, new ArmorStandParameters(), var4.getLocation());
            final ArmorStand var79 = (ArmorStand)var46.getSkinImpl();
            (new BukkitRunnable() {
               public int tickCount = 0;

               public void run() {
                  Location var1 = var79.getLocation();
                  if (this.tickCount <= 200) {
                     var1.setYaw(var1.getYaw() < 360.0F ? var1.getYaw() + 2.0F : 0.0F);
                  } else if (this.tickCount <= 350) {
                     var1.setYaw(var1.getYaw() < 360.0F ? var1.getYaw() + 2.0F : 0.0F);
                     var1.setY(var1.getY() + 0.1);
                  } else {
                     var1.setY(var1.getY() - 0.1);
                  }

                  var46.teleport(var1);
                  var79.setCustomName("DEBUG ENTITY | " + this.tickCount);
                  if (ThreadLocalRandom.current().nextInt(10) == 0) {
                     var79.getEquipmentImpl().setItem(Slot.HELMET, new ItemStack((Material)Util.randomElement(Material.values())));
                  }

                  var79.updateBukkitMetadata();
                  if (this.tickCount >= 500) {
                     var46.remove();
                     this.cancel();
                  }

                  this.tickCount++;
               }
            }).runTaskTimer(MBedwars.instance, 0L, 0L);
         } else if (var5.equals("17")) {
            List<Arena> var47 = Service.arenasContainer.getArenasAt(var4.getLocation());
            var1.sendMessage("Arenas:");
            if (var47.isEmpty()) {
               var1.sendMessage(ChatColor.RED + " None");
            } else {
               for (Arena var111 : var47) {
                  var1.sendMessage(" - " + var111.getName());
               }
            }
         } else if (var5.equals("18")) {
            HashSet<MaterialDyeGroup> var48 = new HashSet<>();
            HashMap<Material, MaterialDyeGroup> var81 = new HashMap<>();

            for (Material var147 : Material.values()) {
               MaterialDye var153 = MaterialDye.fromMaterial(var147);
               if (var153 != null) {
                  var48.add(var153.getGroup());
                  if (!var153.getGroup().getMaterials().contains(var147)) {
                     var81.put(var147, var153.getGroup());
                  }
               }
            }

            for (MaterialDyeGroup var133 : var48) {
               var1.sendMessage("- [" + var133.getMaterials().stream().map(Enum::name).collect(Collectors.joining(", ")) + "]");
            }

            var1.sendMessage("SPECIAL:");

            for (Entry var134 : var81.entrySet()) {
               var1.sendMessage(((Material)var134.getKey()).name() + " -> " + ((MaterialDyeGroup)var134.getValue()).getMaterials().iterator().next() + "...");
            }
         } else if (var5.equals("19")) {
            Block var49 = BukkitUtil.getTargetBlock(var4);
            ItemStack var82 = var4.getItemInHand();
            String var115 = "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvN2RjZDdkZjUyNjQ1YzY4Y2RhZDg1NDhlNjFiM2Y3NjU5NjQwNzcyMjZiYTg3MmI5ZDJiZDQ1YzQzOWQifX19";
            if (var3[1].equals("1")) {
               Skull var135 = (Skull)var49.getState();
               Version.getHandler()
                  .setSkullTexture(
                     var135,
                     "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvN2RjZDdkZjUyNjQ1YzY4Y2RhZDg1NDhlNjFiM2Y3NjU5NjQwNzcyMjZiYTg3MmI5ZDJiZDQ1YzQzOWQifX19",
                     UUID.randomUUID()
                  );
               var135.update(true, false);
            } else if (var3[1].equals("2")) {
               var1.sendMessage(Version.getHandler().getSkullTexture((Skull)var49.getState()));
            } else if (var3[1].equals("3")) {
               SkullMeta var136 = (SkullMeta)var82.getItemMeta();
               Version.getHandler()
                  .setSkullTexture(
                     var136,
                     "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvN2RjZDdkZjUyNjQ1YzY4Y2RhZDg1NDhlNjFiM2Y3NjU5NjQwNzcyMjZiYTg3MmI5ZDJiZDQ1YzQzOWQifX19",
                     UUID.randomUUID()
                  );
               var82.setItemMeta(var136);
            } else if (var3[1].equals("4")) {
               var1.sendMessage(Version.getHandler().getSkullTexture((SkullMeta)var82.getItemMeta()));
            }
         } else if (var5.equals("20")) {
            Service.playerAchievementsStorage.getOrLoadSync(var4, var1x -> var1x.earnById(var3[1], false, false));
         } else if (var5.equals("21")) {
            Arena var50 = var3.length >= 2 ? Service.arenasContainer.resolveLocalArena(var3[1]) : Service.arenasContainer.getArenaByPlayer(var4);

            for (Team var116 : var50.getTeamsHandler().getEnabledTeams()) {
               var50.getTeamsHandler().setBedDestroyed(var116, false);
               var50.getTeamsHandler().placeBedBlocks(var116);
            }
         } else if (var5.equals("22")) {
            Arena var51 = Service.arenasContainer.resolveLocalArena(var3[1]);
            Team var84 = Team.getByName(var3[2]);
            var1.sendMessage("Issue: " + var51.getPlayersHandler().addPlayer(var4, var84, AddPlayerCause.COMMAND));
         } else if (var5.equals("23")) {
            Block var52 = BukkitUtil.getTargetBlock(var4);
            var1.sendMessage(var52.getType() + ":" + var52.getData());
         } else if (var5.equals("24")) {
            var1.sendMessage(ConfigValue.tab_removenonplayers + " | " + ConfigValue.player_color);
         } else if (var5.equals("25")) {
            Service.packetHologramsContainer.despawnAll();
         } else if (var5.equals("26")) {
            Arena var53 = Service.arenasContainer.resolveLocalArena(var3[1]);
            if (var53.getRegenerationType() != RegenerationType.REGION) {
               var1.sendMessage("Not region arena");
               return;
            }

            World var85 = var53.getGameWorld();
            long[] var117 = var53.getRegionChunkKeys();
            long var137 = Arrays.stream(var117).filter(var1x -> var85.isChunkLoaded(CryptoUtil.unpackLowInt(var1x), CryptoUtil.unpackHighInt(var1x))).count();
            Arrays.stream(var117).forEach(var1x -> var85.unloadChunk(CryptoUtil.unpackLowInt(var1x), CryptoUtil.unpackHighInt(var1x)));
            long var148 = Arrays.stream(var117).filter(var1x -> var85.isChunkLoaded(CryptoUtil.unpackLowInt(var1x), CryptoUtil.unpackHighInt(var1x))).count();
            var1.sendMessage("Total chunks: " + var117.length);
            var1.sendMessage("Pre-unload chunks: " + var137);
            var1.sendMessage("Post-unload chunks: " + var148);
         } else if (var5.equals("27")) {
            DynamicItemStack var54 = DynamicItemStack.from(String.join(" ", Arrays.copyOfRange(var3, 1, var3.length)));
            if (var54 == null) {
               var1.sendMessage("invalid");
            } else {
               if (var54.get().getType() != Material.AIR) {
                  BukkitUtil.giveItem(var4, var54.get(var4));
               } else {
                  var1.sendMessage("Can't drop the given item");
               }

               var1.sendMessage(ChatColor.YELLOW + "Spigot Item: " + ChatColor.RESET + var54);
               var1.sendMessage(ChatColor.YELLOW + "Encoded item: " + ChatColor.RESET + var54.getInput());
            }
         } else if (var5.equals("28")) {
            try {
               String var55 = var3[1];
               Field var86 = ConfigValue.class.getField(var55.replace('-', '_'));
               if (!Modifier.isStatic(var86.getModifiers())) {
                  var1.sendMessage(ChatColor.RED + "Config does not exist");
                  return;
               }

               Object var118 = var86.get(null);
               var1.sendMessage("Value: " + var118.toString());
            } catch (NoSuchFieldException var22) {
               var1.sendMessage(ChatColor.RED + "Config does not exist");
            } catch (Exception var23) {
               var23.printStackTrace();
            }
         } else if (var5.equals("29")) {
            PlayerRecord var56 = Service.arenasContainer.getPlayerRecord(var4);
            var56.setTeam(Team.getByName(var3[1]));
         } else if (var5.equals("30")) {
            ItemStack var57 = SpecialItemType.FIREBALL.getItem().getItemStack();
            SpecialItemType.FIREBALL
               .getItem()
               .getHandler()
               .openSession(new PlayerUseSpecialItemEvent(var4, SpecialItemType.FIREBALL.getItem(), null, var57, false, null, null, false));
         } else if (var5.equals("31")) {
            SpecialItem var58 = var3.length >= 2 ? GameAPI.get().getSpecialItem(var3[1]) : null;
            if (var58 == null) {
               var1.sendMessage("Unknown item.");
               var1.sendMessage("All available items: " + String.join(", ", Registry.SPECIAL_ITEM.getKeys()));
               return;
            }

            int var87 = var3.length >= 3 ? Integer.parseInt(var3[2]) : 1;
            ItemStack var119 = var58.getItemStack();
            var119.setAmount(var87);
            BukkitUtil.giveItem(var4, var119);
         } else if (var5.equals("32")) {
            Service.playerPropertiesStorage.getOrLoad(var4, var2x -> {
               String var3x = var3[1];
               String var4x = (String)var2x.remove(var3x).orElse(null);
               var1.sendMessage("Removed. Previous value: " + var4x);
            });
         } else if (var5.equals("33")) {
            Service.playerPropertiesStorage.getOrLoad(var4, var2x -> {
               var2x.set(var3[1], String.join(" ", Arrays.copyOfRange(var3, 2, var3.length)));
               var1.sendMessage("Ok");
            });
         } else if (var5.equals("34")) {
            Service.arenasContainer.getArenaByPlayer(var4).setRemainingTime(Integer.parseInt(var3[1]));
         } else if (var5.equals("35")) {
            String var59 = String.join(" ", Arrays.copyOfRange(var3, 1, var3.length));
            var1.sendMessage(ChatColor.YELLOW + "1. Raw: " + ChatColor.RESET + var59);
            var59 = Message.ofString(var59).done(var1);
            var1.sendMessage(ChatColor.YELLOW + "2. Parsed message keys: " + ChatColor.RESET + var59);

            for (PlaceholderHook var120 : Service.hookManager.getHooks(PlaceholderHook.class)) {
               var59 = var120.replacePlaceholders(var4, var59);
            }

            var1.sendMessage(ChatColor.YELLOW + "3. Parsed PAPI: " + ChatColor.RESET + var59);
            var1.sendMessage(ChatColor.YELLOW + "4. Removed chatcolor: " + ChatColor.RESET + ColorUtil.untranslateColorCodes(var59));
         } else if (var5.equals("36")) {
            String var61 = String.join(" ", Arrays.copyOfRange(var3, 1, var3.length));

            for (PlaceholderHook var121 : Service.hookManager.getHooks(PlaceholderHook.class)) {
               var61 = var121.replacePlaceholders((Player)var1, var61);
            }

            var1.sendMessage(var61);
         } else if (var5.equals("37")) {
            MBedwars.instance.saveAllAsync();
            var1.sendMessage("Auto saving");
         } else if (var5.equals("38")) {
            if (var3.length == 1) {
               if (this.tpsLagTask == null) {
                  var1.sendMessage(ChatColor.RED + "Not running. At target TPS as param to start");
               } else {
                  var1.sendMessage(ChatColor.YELLOW + "Stopped");
                  this.tpsLagTask.cancel();
                  this.tpsLagTask = null;
               }

               return;
            }

            if (this.tpsLagTask != null) {
               var1.sendMessage(ChatColor.RED + "Already running");
               return;
            }

            final double var62 = Double.parseDouble(var3[1]);
            final long var122 = (long)(1000.0 / var62);
            this.tpsLagTask = (new BukkitRunnable() {
               public long lastTickTime = -1L;
               public long lastReportTime = System.currentTimeMillis();

               public void run() {
                  if (!var4.isOnline()) {
                     this.cancel();
                     DebugCommand.this.tpsLagTask = null;
                  } else {
                     long var1x = System.currentTimeMillis();
                     if (this.lastTickTime != -1L) {
                        long var3 = Math.max(var122 - (var1x - this.lastTickTime), 0L);
                        if (var3 > 0L) {
                           Util.sleepQuietly(var3);
                        }

                        if (var1x - this.lastReportTime > 4000L) {
                           this.lastReportTime = var1x;
                           double var5 = Math.min(Math.round((1050L - (var1x - this.lastTickTime)) / 50.0 * 100.0) / 100.0, 20.0);
                           var1.sendMessage(ChatColor.YELLOW + "Original TPS: ~" + var5 + "  Target TPS: " + var62 + "  Slept this tick: " + var3 + "ms");
                           Console.warn("Debug TPS lagger is running (started by " + var4.getName() + ")! Disable it using /bw debug 38");
                        }
                     }

                     this.lastTickTime = System.currentTimeMillis();
                  }
               }
            }).runTaskTimer(MBedwars.instance, 1L, 1L);
         } else if (var5.equals("39")) {
            if (var3.length == 1) {
               var1.sendMessage("Spectator item handler ids:");

               for (String var91 : Registry.SPECTATOR_ITEM_HANDLER.getKeys()) {
                  var1.sendMessage(" - " + var91);
               }

               return;
            }

            Spectator var63 = Service.spectatorsContainer.getSpectator(var4);
            if (var63 == null) {
               var1.sendMessage(ChatColor.RED + "You must be spectating a game");
               return;
            }

            Optional var90 = Registry.SPECTATOR_ITEM_HANDLER.get(var3[1]);
            if (!var90.isPresent()) {
               var1.sendMessage(ChatColor.RED + "There's no handler with that id");
               return;
            }

            SpectatorItem var123 = new SpectatorItem("DEBUG", 0, XMaterial.APPLE.parseItem(), "DEBUG");
            ((SpectatorItemHandler)((PluginEntry)var90.get()).get()).handleUse(var63, var123);
         } else if (var5.equals("40")) {
            Arena var65 = Service.arenasContainer.getArenaByPlayer(var4);
            var1.sendMessage("PER PLAYER");

            for (PlayerRecord var124 : var65.getPlayersHandler().getRecords()) {
               var1.sendMessage(var124.getPlayer().getName() + " - " + var124.getTeam());
            }

            var1.sendMessage("IN TEAMS");

            for (Team var125 : var65.getTeamsHandler().getEnabledTeams()) {
               var1.sendMessage(var125.getBungeeChatColor() + var125.name());
               if (!var65.getPlayersHandler().getPlayersInTeam(var125).isEmpty()) {
                  for (Player var143 : var65.getPlayersHandler().getPlayersInTeam(var125)) {
                     var1.sendMessage(" - " + var143.getName());
                  }
               }
            }
         } else if (var5.equals("41")) {
            var1.sendMessage(Service.bungeecordManager.getTransmitter().getDebugStatus());
         } else if (var5.equals("42")) {
            var1.sendMessage(Service.arenasContainer.resolveLocalArena(var3[1]).getPermaLoadedChunksTracker().getChunks().stream().map(Object::toString).collect(Collectors.joining(" ")));
            var1.sendMessage("Worlds: " + Service.chunksPermaLoader.getTrackedWorlds().size());
         } else if (var5.equals("43")) {
            Arrays.stream(Service.arenaCloningManager.getDebugInfo()).forEach(var1::sendMessage);
         } else if (var5.equals("44")) {
            UUID var66 = UUID.fromString(var3[1]);
            var1.sendMessage("Executing...");
            Service.skinFetcher.fetchAsync(Either.left(var66), var3x -> {
               if (!var3x.isPresent()) {
                  var1.sendMessage(ChatColor.RED + "No skin :(");
               } else {
                  ItemStack var4x = MItemStack.create(MMaterial.PLAYER_HEAD_ITEM);
                  SkullMeta var5x = (SkullMeta)var4x.getItemMeta();
                  Version.getHandler().setSkullTexture(var5x, ((Skin)var3x.get()).getTexture(), var66);
                  var4x.setItemMeta(var5x);
                  BukkitUtil.giveItem(var4, var4x);
                  var1.sendMessage("Done!");
               }
            });
         } else if (var5.equals("checksum")) {
            long[] var67 = Util.readJarMetadata(true);

            for (int var94 = 0; var94 < var67.length; var94++) {
               var1.sendMessage(var94 + ": " + var67[var94]);
            }
         } else if (var5.equals("45")) {
            RemoteArena var68 = RemoteAPI.get().getArenaByName(var3[1]);
            if (!(var1 instanceof Player)) {
               Message.of(Messages.OnlyAs_Player).send(var1);
               return;
            }

            if (var68 == null) {
               var1.sendMessage("Unknown arena");
               return;
            }

            ArenaPersistentStorage var95 = var68.getPersistentStorage();
            var1.sendMessage(net.md_5.bungee.api.ChatColor.YELLOW + "LOCAL " + net.md_5.bungee.api.ChatColor.GREEN + "SYNCED");
            var1.sendMessage("");
            if (var95.getKeys().isEmpty()) {
               var1.sendMessage(net.md_5.bungee.api.ChatColor.RED + Message.of(Messages.None).done(var1));
            } else {
               ComponentBuilder var126 = new ComponentBuilder("");

               for (String var144 : var95.getKeys()) {
                  boolean var149 = var95.getSynchronizedFlag(var144);
                  String var154 = var95.get(var144).orElse("%NULL");
                  var126.append(var144 + " ")
                     .color(var149 ? net.md_5.bungee.api.ChatColor.GREEN : net.md_5.bungee.api.ChatColor.YELLOW)
                     .event(new HoverEvent(Action.SHOW_TEXT, new BaseComponent[]{new TextComponent(var154)}));
               }

               ((Player)var1).spigot().sendMessage(var126.create());
            }
         } else if (var5.equals("46")) {
            Service.arenasContainer.getArenaByPlayer(var4).getPlayersHandler().kickPlayer(var4, KickReason.DEBUG);
         } else if (var5.equals("47")) {
            Service.pluginConfigsLoader.checkVersionAndBackup(var1, true, false, true);
            var1.sendMessage("Ok");
         } else if (var5.equals("48")) {
            try {
               var1.sendMessage(Service.parallelFileIO.dumpDiagnostics());
            } catch (Exception var21) {
               throw new RuntimeException(var21);
            }
         } else if (var5.equals("49")) {
            Arena var69 = Service.arenasContainer.getArenaByPlayer(var4);
            if (var69 == null) {
               var69 = Service.arenasContainer
                  .getAll()
                  .stream()
                  .filter(var0 -> var0.getStatus() == ArenaStatus.LOBBY)
                  .filter(var0 -> var0.getRegenerationType().isNormal())
                  .filter(var0 -> var0.getPlayersCount() == 0)
                  .findAny()
                  .orElse(null);
               if (var69 == null) {
                  var1.sendMessage(ChatColor.RED + "No free arena found");
                  return;
               }

               if (var69.getPlayersHandler().addPlayer(var4, (Team)var69.getTeamsHandler().getEnabledTeams().iterator().next(), AddPlayerCause.COMMAND) != null) {
                  var1.sendMessage(ChatColor.RED + "Failed to join");
                  return;
               }
            }

            int var96 = var69.getMinPlayers();
            var69.setMinPlayers(0);
            var69.setStatus(ArenaStatus.RUNNING);
            var69.setMinPlayers(var96);
            XYZYP var127 = var69.getTeamsHandler().getSpawnLocation(var69.getPlayersHandler().getRecord(var4).getTeam());
            final Block var140 = var127.getBlock(var69.getGameWorld()).getRelative(BlockFace.DOWN);
            Block var145 = var140;

            for (int var150 = 0; var150 < 10 && var69.isInside(var145.getLocation()); var150++) {
               var145.setType(Material.STONE);
               var145 = var145.getRelative(BlockFace.WEST);
            }

            var145 = var140.getRelative(BlockFace.DOWN);

            for (int var151 = 0; var151 < 30; var151++) {
               var145 = var145.getRelative(BlockFace.EAST);
               if (!var69.isInside(var145.getLocation())) {
                  break;
               }

               var145.getRelative(BlockFace.UP).setType(Material.AIR);
               if (var151 <= 4) {
                  var145.setType(Material.AIR);
               } else {
                  var145.setType(XMaterial.REDSTONE_BLOCK.get());
               }
            }

            var4.getInventory().addItem(new ItemStack[]{SpecialItemType.FIREBALL.getItem().getItemStack()});
            final Arena var152 = var69;
            (new BukkitRunnable() {
                  public void run() {
                     if (var152.getStatus() == ArenaStatus.RUNNING && var152.getPlayersHandler().contains(var4)) {
                        Vector var1 = var4.getVelocity();
                        Version.getHandler()
                           .sendActionBar(
                              var4,
                              "X"
                                 + Math.round(var1.getX() * 100.0) / 100.0
                                 + " Y"
                                 + Math.round(var1.getY() * 100.0) / 100.0
                                 + " Z"
                                 + Math.round(var1.getZ() * 100.0) / 100.0
                           );
                        Location var2 = var4.getLocation();
                        Location var3 = var140.getLocation().add(-4.5, 1.0, 0.5);
                        var3.setYaw(-90.0F);
                        var3.setPitch(0.0F);
                        if (var2.getBlockY() < var140.getY() - 2) {
                           var4.setFallDistance(0.0F);
                           var152.teleport(var4, var3);
                           var4.sendMessage(ChatColor.RED + "Failed");
                           var4.getInventory().addItem(new ItemStack[]{SpecialItemType.FIREBALL.getItem().getItemStack()});
                           var4.setHealth(20.0);
                        } else if (var2.getBlockZ() == var140.getZ()) {
                           if (var2.getBlockX() - var140.getX() >= 4 && var140.getY() == var2.getBlockY()) {
                              int var4x = var2.getBlockX() - var140.getX() - 1;
                              if (var4x > 4) {
                                 var4.setFallDistance(0.0F);
                                 var152.teleport(var4, var3);
                                 var4.sendMessage(ChatColor.GREEN + "Success! Distance: " + var4x);
                                 var4.getInventory().addItem(new ItemStack[]{SpecialItemType.FIREBALL.getItem().getItemStack()});
                                 var4.setHealth(20.0);
                              }
                           }
                        }
                     } else {
                        this.cancel();
                     }
                  }
               })
               .runTaskTimer(MBedwars.instance, 5L, 5L);
         } else if (var5.equals("50")) {
            String var70 = var3[1];
            BukkitUtil.createWorld(new WorldCreator(var70).generator(Version.getHandler().createVoidChunkGenerator()));
            var4.sendMessage("ok, created");
         } else if (var5.equals("51")) {
            var1.sendMessage("Start... Might cause lag");
            Version.getHandler().processWorld((World)Bukkit.getWorlds().get(0), 1, var1x -> var1.sendMessage("Deleted " + var1x));
            var1.sendMessage("Done!");
         }
      }
   }

   @Nullable
   public List<String> onAutocomplete(CommandSender var1, String[] var2) {
      return null;
   }
}
