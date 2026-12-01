package de.marcely.bedwars.gui.arenas;

import de.marcely.bedwars.util.collection.WeakMetadataStore.Marker;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import java.io.BufferedReader;
import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Map;
import java.util.function.Consumer;
import org.bukkit.configuration.Configuration;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import de.marcely.bedwars.arena.picker.CachedArenaCondition;
import de.marcely.bedwars.compat.Version;
import de.marcely.bedwars.core.Console;
import de.marcely.bedwars.core.LoadException;
import de.marcely.bedwars.core.Registry;
import de.marcely.bedwars.core.Service;
import de.marcely.bedwars.util.ColorUtil;
import de.marcely.bedwars.util.io.IOUtil;
import de.marcely.bedwars.util.Util;
import de.marcely.bedwars.gui.arenas.element.AreaDecoElement;
import de.marcely.bedwars.gui.arenas.element.ArenasCollectionElement;
import de.marcely.bedwars.gui.arenas.element.BorderDecoElement;
import de.marcely.bedwars.gui.arenas.element.ChangeLayoutButtonElement;
import de.marcely.bedwars.gui.arenas.element.DynamicElement;
import de.marcely.bedwars.gui.arenas.element.Element;
import de.marcely.bedwars.gui.arenas.element.ExecuteCommandButtonElement;
import de.marcely.bedwars.gui.arenas.element.FillDecoElement;
import de.marcely.bedwars.gui.arenas.element.SingleDecoElement;

public final class ArenasGUIStorage {
   public static void loadAll(File var0) {
      if (!var0.exists()) {
         var0.mkdirs();
      }

      Service.weakMetadataStore.getKeysWithMarker(Marker.OPEN_ARENAS_GUI).forEach(var0x -> ((Player)var0x).closeInventory());
      Registry.ARENAS_GUI_LAYOUT.clear();
      if (var0.listFiles().length == 0) {
         String var1 = Version.getInfo().getMajorVersion() >= 13 ? "13" : "8";
         Consumer var2 = var2x -> IOUtil.saveResource("defaults/arenasgui-layouts/v" + var1 + "/" + var2x + ".yml", new File(var0, var2x + ".yml"));
         var2.accept("default_basic");
         var2.accept("default_solo");
         var2.accept("default_duo");
         var2.accept("default_quadro");
      }

      for (File var4 : var0.listFiles()) {
         String var5 = var4.getName().toLowerCase();
         if (var4.isFile() && (var5.endsWith(".yml") || var5.endsWith(".yaml"))) {
            String var6 = loadFile(var4);
            if (var6 != null) {
               Console.warnArenasGui(var6);
            }
         }
      }
   }

   @Nullable
   private static String loadFile(File var0) {
      try {
         ArenasGUILayout var1 = parseLayout(var0);
         if (var1.getMinVersion() != null && Version.getInfo().getMajorVersion() < var1.getMinVersion().getVersion()) {
            return "\"" + var0.getName() + "\" only accepts 1." + var1.getMinVersion().getVersion() + " or newer. You're running 1." + Version.getInfo().getMajorVersion();
         }

         if (var1.getMaxVersion() != null && Version.getInfo().getMajorVersion() > var1.getMaxVersion().getVersion()) {
            return "\"" + var0.getName() + "\" only accepts 1." + var1.getMaxVersion().getVersion() + " or older. You're running 1." + Version.getInfo().getMajorVersion();
         }

         if (Registry.ARENAS_GUI_LAYOUT.containsKey(var1.getName())) {
            return "Detected multiple layouts with the name \"" + var1.getName() + "\"";
         }

         Registry.ARENAS_GUI_LAYOUT.put(var1.getName(), var1);
         return null;
      } catch (LoadException var2) {
         return "An error occurred while loading \"" + var0.getName() + "\": " + var2.getMessage();
      } catch (Exception var3) {
         var3.printStackTrace();
         return "An unexpected error occurred";
      }
   }

   private static ArenasGUILayout parseLayout(File var0) { try {
      YamlConfiguration var1 = new YamlConfiguration();
      String var2 = null;
      String var3 = "1.0";
      String var4 = "Unknown";
      String var5 = "Nameless ArenasGUI";
      String var6 = "4";
      Version var7 = null;
      Version var8 = null;
      CachedArenaCondition var9 = CachedArenaCondition.EMPTY;
      ArrayList<Element> var10 = new ArrayList<>();
      BufferedReader var11 = Files.newBufferedReader(var0.toPath(), StandardCharsets.UTF_8);

      try {
         var1.load(var11);
      } catch (Throwable var19) {
         if (var11 != null) {
            try {
               var11.close();
            } catch (Throwable var18) {
               var19.addSuppressed(var18);
            }
         }

         throw var19;
      }

      if (var11 != null) {
         var11.close();
      }

      if (!var1.contains("header")) {
         throw new LoadException("Missing \"header\" section");
      }

      if (!var1.isConfigurationSection("header")) {
         throw new LoadException("\"header\" is not a valid section");
      }

      ConfigurationSection var23 = var1.getConfigurationSection("header");
      if (!var23.contains("name")) {
         throw new LoadException("Missing \"name\" in header");
      }

      if (!var23.isString("name")) {
         throw new LoadException("\"name\" in header isn't a string");
      }

      var2 = var23.getString("name");
      if (!var2.matches("^([a-zA-Z0-9\\@\\_\\-\\:])*$")) {
         throw new LoadException("\"name\" contains illegal characters");
      }

      if (var23.contains("version")) {
         if (!var23.isString("version")) {
            throw new LoadException("\"version\" in header isn't a string");
         }

         var3 = var23.getString("version");
      }

      if (var23.contains("author")) {
         if (!var23.isString("author")) {
            throw new LoadException("\"author\" in header isn't a string");
         }

         var4 = var23.getString("author");
      }

      if (var23.contains("title")) {
         if (!var23.isString("title")) {
            throw new LoadException("\"title\" in header isn't a string");
         }

         var5 = ColorUtil.translateColorCodes(var23.getString("title"));
      }

      var7 = parseVersion(var23, "min-version");
      var8 = parseVersion(var23, "max-version");
      if (var23.contains("height")) {
         if (var23.isInt("height")) {
            var6 = "" + var23.getInt("height");
         } else {
            if (!var23.isString("height")) {
               throw new LoadException("\"height\" in header isn't an integer or a string");
            }

            var6 = "" + var23.getString("height");
         }
      }

      if (var23.contains("arena-condition")) {
         if (!var23.isString("arena-condition")) {
            throw new LoadException("\"arena-condition\" in header isn't a string");
         }

         var9 = new CachedArenaCondition(
            var23.getString("arena-condition"),
            var0x -> new LoadException("An error occurred while parsing \"arena-condition\":" + var0x.getMessage()).printStackTrace()
         );
      }

      if (!var1.contains("elements")) {
         throw new LoadException("Missing \"elements\" section");
      }

      if (!var1.isList("elements")) {
         throw new LoadException("\"elements\" is not a list (Make sure add a - before the names!)");
      }

      for (Map var12 : var1.getMapList("elements")) {
         String var13 = (String)var12.remove("type");
         if (var13 == null) {
            throw new LoadException("An entry in \"elements\" is missing the type");
         }

         Configuration var14 = Util.mapToConfiguration(var12);
         Element var15 = null;
         switch (var13.toLowerCase()) {
            case "fill-deco":
               var15 = new FillDecoElement();
               break;
            case "single-deco":
               var15 = new SingleDecoElement();
               break;
            case "border-deco":
               var15 = new BorderDecoElement();
               break;
            case "area-deco":
               var15 = new AreaDecoElement();
               break;
            case "arenas-collection":
               var15 = new ArenasCollectionElement();
               break;
            case "changelayout-button":
               var15 = new ChangeLayoutButtonElement();
               break;
            case "executecommand-button":
               var15 = new ExecuteCommandButtonElement();
               break;
            default:
               throw new LoadException("\"" + var13 + "\" is not a valid type for an elements entry");
         }

         var15.loadConfig(var14);
         var10.add(var15);
      }

      return new ArenasGUILayout(
         var2,
         var3,
         var4,
         var5,
         var6,
         var7,
         var8,
         var9,
         var10.toArray(new Element[0]),
         (int)var10.stream().filter(var0x -> var0x instanceof DynamicElement).count()
      );
    } catch (Throwable _st) { throw ArenasGUIStorage._sneakyThrow(_st); } }

   private static Version parseVersion(ConfigurationSection var0, String var1) {
      if (var0.contains(var1)) {
         if (!var0.isString(var1)) {
            throw new LoadException("\"" + var1 + "\" in header isn't a string");
         } else {
            Version var2 = Version.parse(var0.getString(var1));
            if (var2 == null) {
               throw new LoadException("\"" + var1 + "\" isn't a valid version");
            } else {
               return var2;
            }
         }
      } else {
         return null;
      }
   }

   @SuppressWarnings("unchecked")
   private static <E extends Throwable> RuntimeException _sneakyThrow(Throwable _e) throws E {
      throw (E)_e;
   }
}
