package de.marcely.bedwars.message;

import de.marcely.bedwars.libraries.configmanager2.ConfigManager;
import de.marcely.bedwars.libraries.configmanager2.objects.Config;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.ThrowingSupplier;
import de.marcely.bedwars.tools.YamlConfigurationDescriptor;
import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.Map.Entry;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.regex.Pattern;
import lombok.Generated;
import org.bukkit.configuration.InvalidConfigurationException;
import org.bukkit.configuration.file.YamlConfiguration;
import de.marcely.bedwars.util.ColorUtil;
import de.marcely.bedwars.util.StringUtil;

public final class MessagesContainer implements Cloneable {
   private static final Pattern VALID_KEY_PATTERN = Pattern.compile("^([a-z_0-9])*$");
   private final String localeCode;
   private final Map<String, MessageConstruct> constructs;
   private boolean modified = false;
   private File file;
   private boolean forceWrite;

   public MessagesContainer(Locale var1) {
      this.localeCode = LocalesPack.formatLocale(var1);
      this.constructs = new HashMap<>();
   }

   public MessagesContainer(String var1, Map<String, MessageConstruct> var2) {
      this.localeCode = var1;
      this.constructs = new HashMap<>(var2);
   }

   @Nullable
   public MessageConstruct get(String var1) {
      return this.constructs.get(var1.toLowerCase());
   }

   @Nullable
   public MessageConstruct put(String var1, String var2) {
      return this.put(var1, var2, true);
   }

   @Nullable
   public MessageConstruct put(String var1, String var2, boolean var3) {
      MessageConstruct var4 = MessageConstructParser.parse(var2, Messages.getLocalesPack(), this);
      return var3 ? this.constructs.put(var1.toLowerCase(), var4) : this.constructs.putIfAbsent(var1.toLowerCase(), var4);
   }

   public boolean isEmpty() {
      return this.constructs.isEmpty();
   }

   public void clear() {
      this.constructs.clear();
   }

   public void removeEqualEntries(MessagesContainer var1) {
      Iterator var2 = this.constructs.entrySet().iterator();

      while (var2.hasNext()) {
         Entry var3 = (Entry)var2.next();
         MessageConstruct var4 = var1.constructs.get(var3.getKey());
         if (Objects.equals(var3.getValue(), var4)) {
            var2.remove();
         }
      }
   }

   public void putMissingEntries(MessagesContainer var1) {
      for (Entry var3 : var1.constructs.entrySet()) {
         this.constructs.putIfAbsent((String)var3.getKey(), (MessageConstruct)var3.getValue());
      }
   }

   public Set<String> keySet() {
      return this.constructs.keySet();
   }

   public void load(ThrowingSupplier<Reader> var1, Consumer<String> var2) {
      this.load(var1, var2, false);
   }

   public void load(ThrowingSupplier<Reader> var1, Consumer<String> var2, boolean var3) { try {
      YamlConfiguration var4 = new YamlConfiguration();

      try {
         try {
            Reader var5 = (Reader)var1.get();

            try {
               var4.load(var5);
            } catch (Throwable var16) {
               if (var5 != null) {
                  try {
                     var5.close();
                  } catch (Throwable var14) {
                     var16.addSuppressed(var14);
                  }
               }

               throw var16;
            }

            if (var5 != null) {
               var5.close();
            }
         } catch (InvalidConfigurationException var17) {
            ConfigManager var6 = new ConfigManager(null);
            Reader var8 = (Reader)var1.get();

            int var7;
            try {
               if (var8 instanceof BufferedReader) {
                  var7 = var6.load((BufferedReader)var8);
               } else {
                  var7 = var6.load(new BufferedReader(var8));
               }
            } catch (Throwable var15) {
               if (var8 != null) {
                  try {
                     var8.close();
                  } catch (Throwable var13) {
                     var15.addSuppressed(var13);
                  }
               }

               throw var15;
            }

            if (var8 != null) {
               var8.close();
            }

            boolean var25 = !var6.getRootTree().getChilds().isEmpty() && ((Config)var6.getRootTree().getChilds().get(0)).getType() == 4;
            if (var7 != 0 || var25) {
               throw new IOException(var17);
            }

            for (Config var10 : var6.getRootTree().getConfigChilds()) {
               String var11 = var10.getName().toLowerCase();
               String var12 = var10.getValue();
               var4.set(var11, var12);
            }
         }

         for (String var21 : var4.getKeys(false)) {
            String var23 = null;
            if (var4.isString(var21)) {
               var23 = var4.getString(var21);
            } else if (var4.isList(var21)) {
               var23 = String.join("\n", var4.getStringList(var21));
            }

            var23 = ColorUtil.translateColorCodes(var23.replace("\\\\n", "\n").replace("\n", "\\n"));
            var21 = var21.toLowerCase();
            if (!isValidKey(var21)) {
               var2.accept("Failed to add message \"" + var21 + "\": Ids can only persists of the following characters: 0-9, _, a-z");
            } else if (var3) {
               if (this.put(var21, var23, false) == null) {
                  this.modified = true;
               }
            } else {
               this.put(var21, var23);
            }
         }
      } catch (IOException var18) {
         throw var18;
      } catch (Exception var19) {
         throw new IOException(var19);
      }
    } catch (Throwable _st) { throw MessagesContainer._sneakyThrow(_st); } }

   public void save(Writer var1) { try {
      HashMap<String, Map<String, String>> var2 = new HashMap<>();
      String[][] var3 = new String[][]{
         {"Setup GUI", "SetupGUI"},
         {"Setup Tool", "SetupTool"},
         {"Shop Layouts", "Shop_D"},
         {"Achievements", "Achievements"},
         {"Shop", "Shop"},
         {"Upgrade Shop", "UpgradeShop"}
      };
      this.constructs.forEach((var2x, var3x) -> {
         String var4x = "Custom";
         if (Messages.byId(var2x) != null) {
            var4x = null;

            for (String[] var8 : var3) {
               if (var2x.startsWith(var8[1].toLowerCase())) {
                  var4x = var8[0];
                  break;
               }
            }
         }

         var2.compute(var4x, (var2xx, var3xx) -> {
            if (var3xx == null) {
               var3xx = new LinkedHashMap<>();
            }

            var3xx.put(var2x, var3x.getRawInput());
            return var3xx;
         });
      });
      YamlConfigurationDescriptor var4 = new YamlConfigurationDescriptor();
      BiConsumer<String, String> var5 = (var1x, var2x) -> {
         if (var1x != null && !var1x.isEmpty()) {
            var2x = ColorUtil.untranslateColorCodes(var2x.replace("\n", "\\n"));
            String[] var3x = StringUtil.splitNewlines(var2x);
            if (var3x.length == 1) {
               var4.set(var1x, var2x);
            } else {
               var4.set(var1x, Arrays.asList(var3x));
            }
         }
      };
      BiConsumer<String, Map<String, String>> var6 = (var2x, var3x) -> {
         if (var3x != null) {
            var4.addEmptyLine();
            var4.addEmptyLine();
            var4.addComment("##########################");
            var4.addComment("# " + var2x);
            var4.addComment("##########################");
            if (var2x.equals("Custom")) {
               var3x.forEach(var5);
            } else {
               ArrayList<String> var4x = new ArrayList<>(var3x.keySet());
               Collections.sort(var4x, (var0x, var1xx) -> {
                  Messages var2xx = Messages.byId(var0x);
                  Messages var3xx = Messages.byId(var1xx);
                  int var4xx = var2xx != null ? var2xx.ordinal() : Integer.MAX_VALUE;
                  int var5x = var3xx != null ? var3xx.ordinal() : Integer.MAX_VALUE;
                  return Integer.compare(var4xx, var5x);
               });

               for (String var6x : var4x) {
                  var5.accept(var6x, var3x.get(var6x));
               }
            }
         }
      };
      var4.addComment("########################");
      var4.addComment("# Visit the wiki page for further info: https://s.marcely.de/mbww11");
      var4.addComment("########################");
      var4.addEmptyLine();
      var6.accept("Miscellaneous", var2.get(null));

      for (String[] var10 : var3) {
         var6.accept(var10[0], var2.get(var10[0]));
      }

      var6.accept("Custom", (Map)var2.get("Custom"));
      var1.write(var4.saveToString());
    } catch (Throwable _st) { throw MessagesContainer._sneakyThrow(_st); } }

   public MessagesContainer copy() {
      return new MessagesContainer(this.localeCode, this.constructs);
   }

   public static boolean isValidKey(String var0) {
      return VALID_KEY_PATTERN.matcher(var0).matches();
   }

   @Generated
   public String getLocaleCode() {
      return this.localeCode;
   }

   @Generated
   public boolean isModified() {
      return this.modified;
   }

   @Generated
   public File getFile() {
      return this.file;
   }

   @Generated
   public void setFile(File var1) {
      this.file = var1;
   }

   @Generated
   public boolean isForceWrite() {
      return this.forceWrite;
   }

   @Generated
   public void setForceWrite(boolean var1) {
      this.forceWrite = var1;
   }

   @SuppressWarnings("unchecked")
   private static <E extends Throwable> RuntimeException _sneakyThrow(Throwable _e) throws E {
      throw (E)_e;
   }
}
