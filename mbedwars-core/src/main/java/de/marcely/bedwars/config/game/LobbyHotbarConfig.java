package de.marcely.bedwars.config.game;

import de.marcely.bedwars.tools.YamlConfigurationDescriptor;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.inventory.ItemStack;
import de.marcely.bedwars.arena.spectator.LobbyItem;
import de.marcely.bedwars.compat.material.ItemStackUtil;
import de.marcely.bedwars.compat.Version;
import de.marcely.bedwars.config.legacy.OldLobbyConfig;
import de.marcely.bedwars.core.Console;
import de.marcely.bedwars.core.Files;
import de.marcely.bedwars.core.Registry;
import de.marcely.bedwars.util.io.IOUtil;

public final class LobbyHotbarConfig {
   public static void load() {
      if (!Files.lobbyHotbarFile.exists()) {
         if (Files.legacyLobbyFile.exists()) {
            OldLobbyConfig.migrate();
            save();
            return;
         }

         String var0 = Version.getInfo().getMajorVersion() >= 13 ? "13" : "8";
         IOUtil.saveResource("defaults/configs/v" + var0 + "/lobby-hotbar.yml", Files.lobbyHotbarFile);
      }

      YamlConfiguration var14 = new YamlConfiguration();

      try {
         BufferedReader var1 = java.nio.file.Files.newBufferedReader(Files.lobbyHotbarFile.toPath(), StandardCharsets.UTF_8);

         try {
            var14.load(var1);
         } catch (Throwable var12) {
            if (var1 != null) {
               try {
                  var1.close();
               } catch (Throwable var11) {
                  var12.addSuppressed(var11);
               }
            }

            throw var12;
         }

         if (var1 != null) {
            var1.close();
         }
      } catch (Exception var13) {
         var13.printStackTrace();
         return;
      }

      Registry.LOBBY_ITEMS_BY_SLOT.clear();

      for (String var2 : var14.getKeys(false)) {
         if (!var14.isConfigurationSection(var2)) {
            Console.warnConfig("Skipped id \"" + var2 + "\": failed to load as it's not a valid section", "Lobby-Hotbar");
         } else {
            ConfigurationSection var3 = var14.getConfigurationSection(var2);
            if (!var3.contains("slot")) {
               Console.warnConfig("Item of id \"" + var2 + "\" wasn't added as the \"slot\" config is missing", "Lobby-Hotbar");
            } else if (!var3.contains("item")) {
               Console.warnConfig("Item of id \"" + var2 + "\" wasn't added as the \"item\" config is missing", "Lobby-Hotbar");
            } else {
               String var4 = var3.getString("name", var2);
               int var5 = var3.getInt("slot");
               String var6 = var3.getString("handler", null);
               ItemStack var7 = ItemStackUtil.parseItemStack(var3.getString("item", ""));
               List<String> var8 = var3.getStringList("add-commands");
               boolean var9 = var3.getBoolean("commands-as-console", false);
               if (var5 < 0 || var5 > 8) {
                  Console.warnConfig("Item of id \"" + var2 + "\" wasn't added as the configured is out of bounds (has to be between 0 and 8)", "Lobby-Hotbar");
               } else if (var6 == null && var8.isEmpty()) {
                  Console.warnConfig("Item of id \"" + var2 + "\" wasn't added as there is no handlers or commands set!", "Lobby-Hotbar");
               } else {
                  LobbyItem var10 = new LobbyItem(var2, var5, var7, var4);
                  var10.setHandlerId(var6);
                  var8.forEach(var1x -> var10.addCommand(var1x));
                  var10.setCommandsAsConsole(var9);
                  registerItem(var10);
               }
            }
         }
      }
   }

   public static void save() {
      YamlConfigurationDescriptor var0 = new YamlConfigurationDescriptor();
      var0.addComment("########################");
      var0.addComment("# Visit the wiki page for further info: https://s.marcely.de/mbww8");
      var0.addComment("########################");
      var0.addEmptyLine();

      for (Collection<LobbyItem> var2 : Registry.LOBBY_ITEMS_BY_SLOT.getValues()) {
         for (LobbyItem var4 : var2) {
            ConfigurationSection var5 = var0.createSection(var4.getId());
            var5.set("name", var4.getConfigName());
            var5.set("slot", var4.getSlot());
            var5.set("handler", var4.getHandlerId());
            var5.set("item", ItemStackUtil.serializeItemStack(var4.getItem()));
            if (!var4.getCommands().isEmpty()) {
               var5.set("add-commands", var4.getCommands());
               var5.set("commands-as-console", var4.isCommandsAsConsole());
            }

            var0.addEmptyLine();
         }
      }

      var0.addEmptyLine();
      var0.addComment("You're able to add custom items by simply copy & pasting the existing ones");
      var0.addComment("Only make sure that there aren't multiple items with the same id");
      var0.addComment("Furthermore, you might want to check out the API for adding your custom handlers");

      try {
         BufferedWriter var9 = java.nio.file.Files.newBufferedWriter(Files.lobbyHotbarFile.toPath(), StandardCharsets.UTF_8);

         try {
            var9.write(var0.saveToString());
         } catch (Throwable var7) {
            if (var9 != null) {
               try {
                  var9.close();
               } catch (Throwable var6) {
                  var7.addSuppressed(var6);
               }
            }

            throw var7;
         }

         if (var9 != null) {
            var9.close();
         }
      } catch (IOException var8) {
         var8.printStackTrace();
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
