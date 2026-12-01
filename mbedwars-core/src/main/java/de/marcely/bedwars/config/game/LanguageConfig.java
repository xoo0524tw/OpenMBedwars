package de.marcely.bedwars.config.game;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Iterator;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Consumer;
import de.marcely.bedwars.MBedwars;
import de.marcely.bedwars.core.Console;
import de.marcely.bedwars.core.Files;
import de.marcely.bedwars.message.Messages;
import de.marcely.bedwars.message.MessagesContainer;
import de.marcely.bedwars.util.StringUtil;
import de.marcely.bedwars.config.ConfigValue;

public final class LanguageConfig {
   public static String[] getBundledLanguages() {
      return new String[]{
         "English",
         "German",
         "Afrikaans",
         "Arabic",
         "Bulgarian",
         "Chinese Simplified",
         "Chinese Traditional",
         "Croatian",
         "Czech",
         "Danish",
         "Dutch",
         "Finnish",
         "French",
         "Greek",
         "Hungarian",
         "Indonesian",
         "Irish",
         "Italian",
         "Japanese",
         "Korean",
         "Norwegian",
         "Persian",
         "Portuguese",
         "Portuguese, Brazilian",
         "Polish",
         "Romanian",
         "Russian",
         "Spanish",
         "Swedish",
         "Turkish",
         "Ukrainian",
         "Vietnamese",
         "Luxembourgish"
      };
   }

   public static File getLanguageFile(String var0) {
      return new File(Files.languageDir, var0.toLowerCase() + ".yml");
   }

   public static double getTranslationCompleteness(String var0) {
      if (!var0.equalsIgnoreCase("english") && !var0.equalsIgnoreCase("german")) {
         reloadLanguages(true, true, true, false);
         Locale var1 = StringUtil.parseLocale(var0);
         if (var1 == null) {
            return -1.0;
         }

         MessagesContainer var2 = Messages.getLocalesPack().getContainer(var1);
         int var3 = Messages.VALUES.length;
         int var4 = 0;

         for (Messages var8 : Messages.VALUES) {
            if (var2.get(var8.getId()) != null) {
               var4++;
            }
         }

         byte var9 = 30;
         return Math.min((double)(var4 + 30) / var3, 1.0) * 100.0;
      } else {
         return 100.0;
      }
   }

   public static void loadAndSaveAll(boolean var0) {
      try {
         boolean var1 = !ConfigValue.language_per_user && (var0 || !Files.languageDir.exists() || !Files.languageDir.isDirectory() || Files.languageDir.list().length < getBundledLanguages().length);
         reloadLanguages(false, ConfigValue.language_per_user || var1, false, true);

         for (MessagesContainer var3 : Messages.getLocalesPack().getContainers().values()) {
            if (var3.isForceWrite() || var3.isModified()) {
               if (!var3.isForceWrite() && var3.isModified()) {
                  Console.infoConfig("Detected changes in language file \"" + var3.getFile().getName() + "\". Updating its entries", "Language");
               }

               Files.languageDir.mkdirs();
               BufferedWriter var4 = java.nio.file.Files.newBufferedWriter(var3.getFile().toPath(), StandardCharsets.UTF_8);

               try {
                  var3.save(var4);
               } catch (Throwable var8) {
                  if (var4 != null) {
                     try {
                        var4.close();
                     } catch (Throwable var7) {
                        var8.addSuppressed(var7);
                     }
                  }

                  throw var8;
               }

               if (var4 != null) {
                  var4.close();
               }
            }
         }

         if (var1) {
            Iterator var10 = Messages.getLocalesPack().getContainers().values().iterator();

            while (var10.hasNext()) {
               if (var10.next() != Messages.getLocalesPack().getDefaultContainer()) {
                  var10.remove();
               }
            }
         }

         deduplicateWithDefault();
      } catch (IOException var9) {
         var9.printStackTrace();
      }
   }

   public static boolean isFallbackEmpty() {
      return Messages.getLocalesPack().getFallbackContainer().isEmpty();
   }

   public static boolean isLoaded() {
      return !Messages.getLocalesPack().getContainers().isEmpty();
   }

   private static void deduplicateWithDefault() {
      if (!isFallbackEmpty()) {
         MessagesContainer var0 = Messages.getLocalesPack().getDefaultContainer();
         MessagesContainer var1 = Messages.getLocalesPack().getFallbackContainer();

         for (MessagesContainer var3 : Messages.getLocalesPack().getContainers().values()) {
            if (var3 != var0) {
               var3.removeEqualEntries(var0);
            }
         }

         var0.putMissingEntries(var1);
         var1.clear();
      }
   }

   public static void reloadLanguages(boolean var0, boolean var1, boolean var2, boolean var3) {
      try { if (false) throw (IOException)null;
         loadLanguagesInternal(var0, var1, var2, var3);
      } catch (IOException var5) {
         var5.printStackTrace();
      }
   }

   private static void loadLanguagesInternal(boolean var0, boolean var1, boolean var2, boolean var3) { try {
      if (!var3 && isLoaded()) {
         if (isFallbackEmpty() == var0) {
            return;
         }

         boolean var4 = Messages.getLocalesPack().getContainers().size() > 1;
         if (var4 == var1) {
            return;
         }

         if (Messages.getLocalesPack().isForceWriteDefault() == var2) {
            return;
         }
      }

      Messages.getLocalesPack().clear();
      Messages.getLocalesPack().setForceWriteDefault(var2);
      Messages.getLocalesPack().setFallbackContainer(loadContainer(Locale.ENGLISH, "english", true, false));
      String var11 = stripYamlExtension(ConfigValue.language_file);
      Locale var5 = StringUtil.parseLocale(var11);
      if (var5 == null) {
         var5 = Locale.ENGLISH;
         Console.warnConfig("Unable to parse language type \"" + var11 + "\" (from config language-file). Falling back to English", "Language");
      }

      Messages.getLocalesPack().registerContainer(var5, loadContainer(var5, ConfigValue.language_file, true, !var2), true);
      if (var1) {
         for (File var7 : Files.languageDir.listFiles()) {
            if (!var7.isDirectory()) {
               String var8 = stripYamlExtension(var7.getName());
               if (!var8.equals(var7.getName())) {
                  Locale var9 = StringUtil.parseLocale(var8);
                  if (var9 == null) {
                     Console.warnConfig(
                        "Unable to parse language type \"" + var8 + "\" (From file \"" + var7.getCanonicalPath() + "\"). Not making use of it", "Language"
                     );
                  } else {
                     MessagesContainer var10 = Messages.getLocalesPack().getContainer(var9);
                     if (var10 != null) {
                        if (var10 != Messages.getLocalesPack().getDefaultContainer()) {
                           Console.warnConfig(
                              "Skipped loading language \""
                                 + var7.getCanonicalPath()
                                 + "\" as there's already a language of the type \""
                                 + var9.toString()
                                 + "\" loaded",
                              "Language"
                           );
                        }
                     } else {
                        Messages.getLocalesPack().registerContainer(var9, loadContainer(var9, var8, true, !var2), false);
                     }
                  }
               }
            }
         }

         for (String var17 : getBundledLanguages()) {
            Locale var18 = StringUtil.parseLocale(var17);
            if (var18 == null) {
               Console.warnConfig("Internal error: Failed to obtain Locale from " + var17, "Language");
            } else {
               MessagesContainer var19 = Messages.getLocalesPack().getContainer(var18);
               if (var19 == null) {
                  Messages.getLocalesPack().registerContainer(var18, loadContainer(var18, var17, true, !var2), false);
               }
            }
         }
      }

      if (var0) {
         deduplicateWithDefault();
      }
    } catch (Throwable _st) { throw LanguageConfig._sneakyThrow(_st); } }

   private static MessagesContainer loadContainer(Locale var0, String var1, boolean var2, boolean var3) {
      MessagesContainer var4 = new MessagesContainer(var0);
      String var5 = var1;
      Consumer var6 = var1x -> Console.warnConfig(var5 + ": " + var1x, "Language");
      var1 = stripYamlExtension(var1);
      String var7 = var1.toLowerCase();
      File var8 = new File(Files.languageDir, var1 + ".yml");
      var4.setFile(var8);
      var4.setForceWrite(true);
      if (var3) {
         try { if (false) throw (IOException)null;
            if (var8.exists()) {
               var4.setForceWrite(false);
               var4.load(() -> java.nio.file.Files.newBufferedReader(var8.toPath(), StandardCharsets.UTF_8), var6);
            }
         } catch (IOException var12) {
            if (!var2) {
               var6.accept("An error occurred while loading file");
               throw LanguageConfig._sneakyThrow(var12);
            }

            if (var4.isEmpty()) {
               var6.accept("An error occurred while loading file. Not making use of the language");
            } else {
               var6.accept("An error occurred while loading file. Just using internal messages");
            }

            var12.printStackTrace();
         }
      }

      if (var2) {
         String var9 = Arrays.stream(getBundledLanguages()).filter(var1x -> var1x.equalsIgnoreCase(var7)).findFirst().orElse("");
         String var10 = "languages/" + var9 + ".yml";
         AtomicReference var11 = new AtomicReference<>(MBedwars.instance.getResource(var10));
         if (var11.get() == null) {
            var6.accept("Couldn't import default entries as it doesn't exist");
         } else {
            var4.load(() -> {
               if (var11.get() == null) {
                  var11.set(MBedwars.instance.getResource(var10));
               }

               BufferedReader var2x = new BufferedReader(new InputStreamReader((InputStream)var11.get(), StandardCharsets.UTF_8));
               var11.set(null);
               return var2x;
            }, var6, true);
         }
      }

      return var4;
   }

   private static String stripYamlExtension(String var0) {
      String[] var1 = new String[]{".yml", ".yaml"};
      var0 = var0.toLowerCase();

      for (String var5 : var1) {
         if (var0.endsWith(var5)) {
            return var0.substring(0, var0.length() - var5.length());
         }
      }

      return var0;
   }

   @SuppressWarnings("unchecked")
   private static <E extends Throwable> RuntimeException _sneakyThrow(Throwable _e) throws E {
      throw (E)_e;
   }
}
