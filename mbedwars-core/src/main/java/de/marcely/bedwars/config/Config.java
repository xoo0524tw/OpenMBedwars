package de.marcely.bedwars.config;

import com.google.common.collect.ImmutableMap;
import de.marcely.bedwars.gui.item.handler.ChangeSpeedItemHandler.SpeedLevel;
import de.marcely.bedwars.config.ConfigTypes.f;
import de.marcely.bedwars.config.ConfigTypes.DateTimeFormatterPatterned;
import de.marcely.bedwars.config.ConfigTypes.h;
import de.marcely.bedwars.config.ConfigTypes.PerformanceLevel;
import de.marcely.bedwars.api.player.PlayerStatSet;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.Pair;
import de.marcely.bedwars.tools.PersistentBlockData;
import de.marcely.bedwars.tools.YamlConfigurationDescriptor;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.IOException;
import java.lang.reflect.Field;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collection;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.Map.Entry;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;
import org.bukkit.DyeColor;
import org.bukkit.Material;
import org.bukkit.configuration.MemoryConfiguration;
import org.bukkit.configuration.MemorySection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import de.marcely.bedwars.MBedwars;
import de.marcely.bedwars.compat.material.ItemStackUtil;
import de.marcely.bedwars.compat.material.MaterialUtil;
import de.marcely.bedwars.config.legacy.OldConfig;
import de.marcely.bedwars.core.Console;
import de.marcely.bedwars.core.Files;
import de.marcely.bedwars.core.Registry;
import de.marcely.bedwars.hologram.entity.ArmorStandParameters;
import de.marcely.bedwars.hologram.entity.LivingEntityParameters;
import de.marcely.bedwars.hologram.entity.NPCParameters;
import de.marcely.bedwars.hologram.packet.PacketHologramParameters;
import de.marcely.bedwars.hologram.packet.PacketHologramType;
import de.marcely.bedwars.network.web.WebServiceCommunication;
import de.marcely.bedwars.util.ColorUtil;
import de.marcely.bedwars.util.FastUtil;
import de.marcely.bedwars.util.StringUtil;

public final class Config {
   private static final File CONFIG_FILE = Files.configFile;

   @Nullable
   public static String load() {
      synchronized (CONFIG_FILE) {
         return loadInternal(false);
      }
   }

   @Nullable
   public static String load(boolean var0) {
      synchronized (CONFIG_FILE) {
         return loadInternal(var0);
      }
   }

   @Nullable
   private static String loadInternal(boolean var0) {
      if (!Files.configFile.exists()) {
         if (Files.legacyConfigFile.exists()) {
            return OldConfig.migrate();
         }

         save();
      }

      YamlConfiguration var1 = new YamlConfiguration();

      try {
         BufferedReader var2 = java.nio.file.Files.newBufferedReader(Files.configFile.toPath(), StandardCharsets.UTF_8);

         try {
            var1.load(var2);
         } catch (Throwable var6) {
            if (var2 != null) {
               try {
                  var2.close();
               } catch (Throwable var5) {
                  var6.addSuppressed(var5);
               }
            }

            throw var6;
         }

         if (var2 != null) {
            var2.close();
         }
      } catch (Exception var7) {
         Console.warnConfig(
            "The following error is likely NOT a bug. There is a mistake in your config.yml file. The error below should help you find the mistake.", "Main"
         );
         var7.printStackTrace();
         return null;
      }

      String var8 = var1.getString("version");
      boolean var3 = var8 == null || !var8.equals(MBedwars.getVersion());
      Consumer<Boolean> var4 = var3x -> {
         for (Field var7x : ConfigValue.class.getDeclaredFields()) {
            if (var7x.isAnnotationPresent(f.class)) {
               f var8x = var7x.getAnnotation(f.class);
               if (var8x.bK() == var3x) {
                  String var9 = var7x.getName().replace('_', '-');
                  Object var10 = null;
                  String var11 = null;
                  if (var1.contains(var9)) {
                     var10 = var1.get(var9);
                     var11 = var1.getString(var9);
                  } else {
                     for (String var15 : var8x.bH()) {
                        var15 = var15.replace('_', '-');
                        if (var1.contains(var15)) {
                           var10 = var1.get(var15);
                           var11 = var1.getString(var15);
                           break;
                        }
                     }
                  }

                  if (var10 == null) {
                     if (!var0) {
                        if (!var3) {
                           Console.warnConfig("Your config seems to be missing the config called " + var9 + "'. Have a look in your config.yml", "Main");
                        } else {
                           Console.infoConfig("New config added during update to " + MBedwars.getVersion() + ": " + var9, "Main");
                        }
                     }
                  } else {
                     try {
                        Object var17 = deserializeValue(var7x, var7x.getGenericType(), var11, var10, var8x);
                        if (var17 == null) {
                           Console.warnConfig("There seems to be an issue with the config \"" + var9 + "\". Have a look in your config.yml", "Main");
                        } else {
                           var7x.set(null, var17);
                        }
                     } catch (Exception var16) {
                        Console.warnConfig("There seems to be an issue with the config \"" + var9 + "\". Have a look in your config.yml", "Main");
                        var16.printStackTrace();
                     }
                  }
               }
            }
         }
      };
      var4.accept(true);
      var4.accept(false);
      return var3 ? var8 : null;
   }

   public static void save() {
      synchronized (CONFIG_FILE) {
         saveNow();
      }
   }

   public static void saveNow() {
      YamlConfigurationDescriptor var0 = new YamlConfigurationDescriptor();
      var0.set("version", MBedwars.getVersion());
      var0.addEmptyLine();
      var0.addComment("888b     d888 888888b.                 888                                               ");
      var0.addComment("8888b   d8888 888  \"88b                888                                              ");
      var0.addComment("88888b.d88888 888  .88P                888                                               ");
      var0.addComment("888Y88888P888 8888888K.   .d88b.   .d88888 888  888  888  8888b.  888d888 .d8888b        ");
      var0.addComment("888 Y888P 888 888  \"Y88b d8P  Y8b d88\" 888 888  888  888     \"88b 888P\"   88K        ");
      var0.addComment("888  Y8P  888 888    888 88888888 888  888 888  888  888 .d888888 888     \"Y8888b.      ");
      var0.addComment("888   \"   888 888   d88P Y8b.     Y88b 888 Y88b 888 d88P 888  888 888          X88      ");
      var0.addComment("888       888 8888888P\"   \"Y8888   \"Y88888  \"Y8888888P\"  \"Y888888 888      88888P' ");
      var0.addComment("                                                ______  ______");
      var0.addComment("                                               / ____/ / ____/");
      var0.addComment("                .--.--..-----..----.          /___ \\  /___ \\");
      var0.addComment("                |  |  ||  -__||   _| __      ____/ / ____/ /");
      var0.addComment("                 \\___/ |_____||__|  |__|    /_____(_)_____/");
      var0.addEmptyLine();
      var0.addComment("Thank you for choosing Marcely's Bedwars!");
      var0.addComment("Having trouble getting it set up? Looking for a tutorial?");
      var0.addComment("Check out the official Wiki: https://wiki.mbedwars.com/");
      var0.addComment("###########################################################################");
      var0.addEmptyLine();
      var0.addEmptyLine();
      var0.addEmptyLine();

      for (Field var4 : ConfigValue.class.getDeclaredFields()) {
         if (var4.isAnnotationPresent(f.class)) {
            if (var4.isAnnotationPresent(h.class)) {
               String var5 = ((h)var4.getAnnotation(h.class)).bP();
               var0.addEmptyLine();
               var0.addEmptyLine();
               var0.addComment("========== " + var5 + " ==========");
            }

            f var18 = var4.getAnnotation(f.class);
            String var6 = var4.getName().replace('_', '-');
            if (var18.bG().length > 0) {
               var0.addEmptyLine();
            }

            for (String var10 : var18.bG()) {
               var0.addComment(var10);
            }

            if (var18.bL()) {
               StringBuilder var19 = new StringBuilder();
               boolean var21 = false;

               for (String var12 : WebServiceCommunication.COLLECTED_DATA_DESCRIPTIONS) {
                  if (!var21) {
                     var21 = true;
                  } else {
                     var19.append(", ");
                  }

                  if (var19.length() + var12.length() >= 150) {
                     var0.addComment(var19.toString());
                     var19.setLength(0);
                  }

                  var19.append(var12);
               }

               if (var19.length() > 0) {
                  var0.addComment(var19.toString());
               }
            }

            var4.setAccessible(true);

            try {
               Object var20 = var4.get(ConfigValue.class);
               if (var20 == null) {
                  throw new NullPointerException("Config field is null '" + var6 + "' THIS IS A BUG, please report it to us.");
               }

               var0.set(var6, serializeValue(var4.getGenericType(), var20, var18));
            } catch (Exception var14) {
               Console.warnConfig("Failed to save config '" + var6 + "'. THIS IS A BUG, please report it to us.", "Main");
               var14.printStackTrace();
            }
         }
      }

      try {
         BufferedWriter var17 = java.nio.file.Files.newBufferedWriter(Files.configFile.toPath(), StandardCharsets.UTF_8);

         try {
            var17.write(var0.saveToString());
         } catch (Throwable var15) {
            if (var17 != null) {
               try {
                  var17.close();
               } catch (Throwable var13) {
                  var15.addSuppressed(var13);
               }
            }

            throw var15;
         }

         if (var17 != null) {
            var17.close();
         }
      } catch (IOException var16) {
         var16.printStackTrace();
      }
   }

   @Nullable
   public static Object deserializeValue(Field var0, Type var1, String var2, Object var3, f var4) {
      if (var1 instanceof ParameterizedType) {
         ParameterizedType var25 = (ParameterizedType)var1;
         Class var27 = (Class)var25.getRawType();
         Type[] var28 = var25.getActualTypeArguments();
         if (Collection.class.isAssignableFrom(var27)) {
            if (!Collection.class.isAssignableFrom(var3.getClass())) {
               return null;
            }

            Collection var31 = (Collection)var3;
            Collection var35;
            if (List.class.isAssignableFrom(var27)) {
               var35 = new CopyOnWriteArrayList();
            } else {
               if (!Set.class.isAssignableFrom(var27)) {
                  throw new IllegalStateException("Unable to deserialize " + var0.getName());
               }

               if (Enum.class.isAssignableFrom((Class<?>)var28[0])) {
                  var35 = EnumSet.noneOf((Class)var28[0]);
               } else {
                  var35 = FastUtil.newObjectSet();
               }
            }

            for (Object var39 : var31) {
               if (var39 != null) {
                  Object var41 = deserializeValue(var0, var28[0], var39.toString(), var39, var4);
                  if (var41 != null) {
                     var35.add(var41);
                  }
               }
            }

            if (var4.bM()) {
               MaterialUtil.addAllColors((Set)var35);
            }

            return var35;
         } else if (Map.class.isAssignableFrom(var27)) {
            if (var3 instanceof List) {
               HashMap var30 = new HashMap();

               for (String var38 : (Collection<String>)var3) {
                  String[] var40 = StringUtil.split(var38, ':');
                  if (var40.length >= 2) {
                     var30.put(var40[0], var40[1]);
                  }
               }

               return ImmutableMap.copyOf(var30);
            } else {
               if (!MemorySection.class.isAssignableFrom(var3.getClass())) {
                  return null;
               }

               MemorySection var29 = (MemorySection)var3;
               Map var33;
               if (var28[0] == Integer.class) {
                  var33 = FastUtil.newLinkedIntMap();
               } else {
                  var33 = new HashMap();
               }

               for (String var11 : var29.getKeys(false)) {
                  Object var12 = deserializeValue(var0, var28[0], var11, var11, var4);
                  if (var12 != null) {
                     Object var13 = var29.get(var11);
                     Object var14 = deserializeValue(var0, var28[1], var13.toString(), var13, var4);
                     if (var14 != null) {
                        var33.put(var12, var14);
                     }
                  }
               }

               return var33 instanceof HashMap ? ImmutableMap.copyOf(var33) : var33;
            }
         } else {
            return var27 == Pair.class && var28[0] == PacketHologramType.class && var28[1] == PacketHologramParameters.class ? parseHologramEntry(var2) : null;
         }
      } else {
         if (var1 == boolean.class || var1 == Boolean.class) {
            return var3 instanceof Boolean ? var3 : null;
         }

         if (var1 == int.class || var1 == Integer.class) {
            return StringUtil.parseInt(var2);
         }

         if (var1 == double.class || var1 == Double.class) {
            return StringUtil.parseDouble(var2);
         }

         if (var1 == float.class || var1 == Float.class) {
            return StringUtil.parseFloat(var2);
         }

         if (var1 == long.class || var1 == Long.class) {
            return StringUtil.parseLong(var2);
         }

         if (var1 == String.class) {
            if (var4.bJ()) {
               var2 = var2.toLowerCase();
            }

            if (var4.bI()) {
               var2 = ColorUtil.translateColorCodes(var2);
            }

            return var2;
         } else {
            if (var1 == ItemStack.class) {
               ItemStack var5 = ItemStackUtil.parseItemStack(var2);
               if (var5 != null) {
                  return var5;
               }

               Console.warnConfig("Failed to parse ItemStack \"" + var2 + "\"", "Main");
            } else if (var1 == Material.class) {
               Material var17 = MaterialUtil.parseMaterial(var2);
               if (var17 != null) {
                  return var17;
               }

               Console.warnConfig("Failed to parse Material \"" + var2 + "\"", "Main");
            } else if (var1 == DyeColor.class) {
               DyeColor var18 = ColorUtil.parseDyeColor(var2);
               if (var18 != null) {
                  return var18;
               }

               Console.warnConfig("Failed to parse DyeColor \"" + var2 + "\"", "Main");
            } else if (var1 == PotionEffect.class) {
               String[] var19 = StringUtil.split(var2, ':');
               if (var19.length == 3) {
                  if (StringUtil.isInt(var19[1]) && StringUtil.isInt(var19[2])) {
                     PotionEffectType var6 = PotionEffectType.getByName(var19[0]);
                     if (var6 != null) {
                        return new PotionEffect(var6, Integer.parseInt(var19[1]), Integer.parseInt(var19[2]) - 1);
                     }

                     Console.warnConfig(var19[0] + " isn't a valid effect type", "Main");
                  } else {
                     Console.warnConfig(var19[1] + " or " + var19[2] + " isn't a valid number", "Main");
                  }
               } else {
                  Console.warnConfig(var2 + "\" has " + var19.length + " :, but 3 are needed", "Main");
               }
            } else if (var1 == PlayerStatSet.class) {
               Optional var20 = Registry.PLAYER_STAT_SET.get(var2);
               if (var20.isPresent()) {
                  return var20.get();
               }

               Console.warnConfig("Unknown stat set \"" + var2 + "\"", "Main");
            } else if (var1 == PersistentBlockData.class) {
               PersistentBlockData var21 = PersistentBlockData.parse(var2);
               if (var21 != null) {
                  return var21;
               }

               Console.warnConfig("Failed to parse block data \"" + var2 + "\"", "Main");
            } else if (var1 == SpeedLevel.class) {
               String[] var22 = StringUtil.split(var2, ':');
               if (var22.length >= 2) {
                  if (StringUtil.isDouble(var22[1])) {
                     return new SpeedLevel(ColorUtil.translateColorCodes(var22[0]), Float.parseFloat(var22[1]));
                  }

                  Console.warnConfig("Speed value in a SpeedType isn't a number", "Main");
               } else {
                  Console.warnConfig("SpeedTypes requires at least 2 parameter", "Main");
               }
            } else if (var1 == DateTimeFormatterPatterned.class) {
               try {
                  return DateTimeFormatterPatterned.of(var2);
               } catch (Exception var15) {
                  Console.warnConfig("Failed to parse DateTimeFormat \"" + var2 + "\": " + var15.getMessage(), "Main");
               }
            } else if (var1 == PerformanceLevel.class) {
               PerformanceLevel var23 = PerformanceLevel.fromName(var2);
               if (var23 != null) {
                  return var23;
               }

               Console.warnConfig("Invalid performance level \"" + var2 + "\"", "Main");
            } else if (Enum.class.isAssignableFrom((Class<?>)var1)) {
               var2 = var2.replaceAll("[ \\-_]", "");

               for (Object var8 : ((Class)var1).getEnumConstants()) {
                  String var9 = ((Enum)var8).name();
                  var9 = var9.replaceAll("[ \\-_]", "");
                  if (var9.equalsIgnoreCase(var2)) {
                     return var8;
                  }
               }
            }

            return null;
         }
      }
   }

   @Nullable
   public static Object serializeValue(Type var0, Object var1, f var2) {
      if (var0 instanceof ParameterizedType) {
         ParameterizedType var14 = (ParameterizedType)var0;
         Class var4 = (Class)var14.getRawType();
         Type[] var5 = var14.getActualTypeArguments();
         if (Collection.class.isAssignableFrom(var4)) {
            ArrayList var16 = new ArrayList();

            for (Object var21 : (Collection)var1) {
               Object var22 = serializeValue(var5[0], var21, var2);
               if (var22 != null) {
                  var16.add(var22.toString());
               }
            }

            return var16;
         } else if (Map.class.isAssignableFrom(var4)) {
            MemoryConfiguration var15 = new MemoryConfiguration();
            Map<?, ?> var17 = (Map<?, ?>)var1;

            for (Entry var9 : var17.entrySet()) {
               Object var10 = serializeValue(var5[0], var9.getKey(), var2);
               Object var11 = serializeValue(var5[1], var9.getValue(), var2);
               if (var10 != null) {
                  var15.set(var10.toString(), var11);
               }
            }

            return var15;
         } else {
            if (var4 == Pair.class) {
               Pair var6 = (Pair)var1;
               Object var7 = var6.getKey();
               Object var8 = var6.getValue();
               if (var7 instanceof PacketHologramType && var8 instanceof PacketHologramParameters) {
                  return serializeHologramEntry(new Pair((PacketHologramType)var7, (PacketHologramParameters)var8));
               }
            }

            return null;
         }
      } else if (var0 == String.class) {
         String var13 = var1.toString();
         if (var2.bJ()) {
            var13 = var13.toLowerCase();
         }

         if (var2.bI()) {
            var13 = ColorUtil.untranslateColorCodes(var13);
         }

         return var13;
      } else if (var0 == ItemStack.class) {
         return ItemStackUtil.serializeItemStack((ItemStack)var1);
      } else if (var0 == Material.class) {
         return MaterialUtil.toConfigName((Material)var1);
      } else if (var0 == DyeColor.class) {
         return ((DyeColor)var1).name();
      } else if (var0 == PotionEffect.class) {
         PotionEffect var12 = (PotionEffect)var1;
         return var12.getType().getName() + ":" + var12.getDuration() + ":" + (var12.getAmplifier() + 1);
      } else if (var0 == PlayerStatSet.class) {
         return ((PlayerStatSet)var1).getId();
      } else if (var0 == PersistentBlockData.class) {
         return ((PersistentBlockData)var1).getAsString();
      } else if (var0 == SpeedLevel.class) {
         SpeedLevel var3 = (SpeedLevel)var1;
         return ColorUtil.untranslateColorCodes(var3.displayName) + ":" + var3.speed;
      } else if (var0 == DateTimeFormatterPatterned.class) {
         return ((DateTimeFormatterPatterned)var1).getPattern();
      } else if (var0 == PerformanceLevel.class) {
         return ((PerformanceLevel)var1).name;
      } else {
         return Enum.class.isAssignableFrom((Class<?>)var0) ? var1.toString() : var1;
      }
   }

   public static List<Material> parseMaterialList(String var0) {
      if (var0 == null) {
         return null;
      }

      ArrayList var1 = new ArrayList();

      for (String var5 : StringUtil.split(var0, ',')) {
         for (Material var7 : MaterialUtil.BY_NAME.values()) {
            if (var7.name().equalsIgnoreCase(var5) || StringUtil.remove(var7.name(), '_').equalsIgnoreCase(var5)) {
               var1.add(var7);
            }
         }
      }

      return var1;
   }

   @Nullable
   public static Pair<PacketHologramType, PacketHologramParameters> parseHologramEntry(String var0) {
      try {
         String var1 = var0;

         for (int var2 = 0; var2 < var0.length(); var2++) {
            char var3 = var0.charAt(var2);
            if (var3 == '[' || var3 == '{') {
               var1 = var0.substring(0, var2);
               var0 = var0.substring(var2 + 1, var0.length() - 1);
               break;
            }
         }

         PacketHologramType var7 = null;
         Object var8 = null;
         switch (var1.toLowerCase()) {
            case "villager":
               var7 = PacketHologramType.VILLAGER;
               var8 = LivingEntityParameters.villagerDefault();
               break;
            case "armorstand":
               var7 = PacketHologramType.ARMOR_STAND;
               var8 = ArmorStandParameters.parseJson("{" + var0 + "}");
               break;
            case "npc":
               if (var0.equalsIgnoreCase("self")) {
                  var7 = PacketHologramType.NPC_SELF;
                  var8 = new NPCParameters();
               } else {
                  if (!StringUtil.isUuid(var0)) {
                     Console.warnConfig("Config: ENTITY TYPE - NPC: UUID argument is not valid!", "Main");
                     return null;
                  }

                  var7 = PacketHologramType.NPC;
                  var8 = new NPCParameters().skinUuid(UUID.fromString(var0));
               }
               break;
            default:
               Console.warnConfig("Config: ENTITY TYPE - Unknown type \"" + var1 + "\"", "Main");
         }

         return var7 != null ? new Pair(var7, var8) : null;
      } catch (Exception var6) {
         var6.printStackTrace();
         return null;
      }
   }

   public static String serializeHologramEntry(Pair<PacketHologramType, PacketHologramParameters> var0) {
      switch ((PacketHologramType)var0.getKey()) {
         case VILLAGER:
            return "Villager";
         case ARMOR_STAND:
            return "ArmorStand" + ((ArmorStandParameters)var0.getValue()).toJsonString();
         case NPC_SELF:
            return "NPC[self]";
         case NPC:
            return "NPC[" + ((NPCParameters)var0.getValue()).skinUuid.toString() + "]";
         default:
            throw new IllegalStateException("Unsupported hologram type");
      }
   }
}
