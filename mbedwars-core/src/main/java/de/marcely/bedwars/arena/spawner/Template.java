package de.marcely.bedwars.arena.spawner;

import de.marcely.bedwars.tools.ThrowingConsumer;
import java.io.File;
import java.io.FileOutputStream;
import java.net.URL;
import java.nio.channels.Channels;
import java.nio.channels.ReadableByteChannel;
import java.nio.file.Files;
import java.util.Arrays;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.logging.Level;
import java.util.logging.Logger;
import lombok.Generated;
import org.bukkit.Bukkit;
import org.bukkit.plugin.Plugin;
import de.marcely.bedwars.compat.BukkitUtil;
import de.marcely.bedwars.compat.Version;
import de.marcely.bedwars.compat.VersionInfo;
import de.marcely.bedwars.config.game.LanguageConfig;
import de.marcely.bedwars.core.Console;
import de.marcely.bedwars.core.Service;
import de.marcely.bedwars.network.web.InitSetupHandler;
import de.marcely.bedwars.util.io.IOUtil;
import de.marcely.bedwars.util.StringUtil;

public final class Template {
   private final TemplateType type;
   private final String name2;
   private final Template.Dependency[] avg;
   private final Template.Asset[] assets;

   public void applyAsync(InitSetupHandler var1, Consumer<Boolean> var2) {
      Service.asyncSpontaneousProcessor.execute(() -> {
         Logger var3 = Console.createPrefixedLogger("TemplateApplier");
         boolean var4 = false;
         var3.log(Level.INFO, "Started process of applying template " + this.name2);

         try {
            for (Template.Dependency var8 : this.avg) {
               if (Bukkit.getPluginManager().getPlugin(var8.getPluginName()) != null) {
                  var3.log(Level.INFO, "Skipped download of dependency " + var8.getPluginName() + " as it is already installed");
               } else {
                  var3.log(Level.INFO, "Downloading dependency " + var8.getPluginName() + " (" + var8.source + ")");
                  File var9 = var8.getTargetFile();
                  URL var10 = var8.resolveDownloadUrl();
                  var9.getParentFile().mkdirs();

                  try {
                     FileOutputStream var11 = new FileOutputStream(var9);

                     try {
                        ReadableByteChannel var37 = Channels.newChannel(var10.openStream());

                        try {
                           var11.getChannel().transferFrom(var37, 0L, Long.MAX_VALUE);
                        } catch (Throwable var25) {
                           if (var37 != null) {
                              try {
                                 var37.close();
                              } catch (Throwable var24) {
                                 var25.addSuppressed(var24);
                              }
                           }

                           throw var25;
                        }

                        if (var37 != null) {
                           var37.close();
                        }
                     } catch (Throwable var26) {
                        try {
                           var11.close();
                        } catch (Throwable var23) {
                           var26.addSuppressed(var23);
                        }

                        throw var26;
                     }

                     var11.close();
                  } catch (Exception var27) {
                     Optional var12 = var1.getCommunication().downloadUrl(var10);
                     if (!var12.isPresent()) {
                        throw var27;
                     }

                     Files.write(var9.toPath(), (byte[])var12.get());
                  }

                  if (var9.getName().endsWith(".jar")) {
                     Service.synchronizer.runOnMainThread(() -> {
                        try {
                           Plugin var1xx = BukkitUtil.loadPlugin(var9);
                           if (var1xx != null && !var1xx.isEnabled()) {
                              var1xx.onLoad();
                              Bukkit.getPluginManager().enablePlugin(var1xx);
                           }
                        } catch (Exception var2xx) {
                           var2xx.printStackTrace();
                        }
                     });
                  }
               }
            }

            for (Template.Asset var33 : this.assets) {
               ThrowingConsumer<File> var34 = var3x -> {
                  String var4x = "templates/" + this.type.name().toLowerCase() + "/" + var33.source;
                  String var5 = var3x.getAbsolutePath().replace(de.marcely.bedwars.core.Files.pluginsDir.getAbsolutePath(), "");
                  var3.log(Level.INFO, "Copying over asset " + var5);
                  IOUtil.saveResource(var4x, var3x, true);
               };
               if (var33.behavior == Template.Asset.a_.GENERIC) {
                  var34.accept(new File(de.marcely.bedwars.core.Files.pluginDir, var33.target));
               } else if (var33.behavior == Template.Asset.a_.MESSAGES) {
                  for (String var13 : LanguageConfig.getBundledLanguages()) {
                     var34.accept(LanguageConfig.getLanguageFile(var13));
                  }
               }
            }

            if (this.hasAssetBehavior(Template.Asset.a_.MESSAGES)) {
               var3.log(Level.INFO, "Updating messages files with new entries");
               LanguageConfig.loadAndSaveAll(true);
            }

            var3.log(Level.INFO, "Success!");
            var4 = true;
         } catch (Exception var28) {
            var3.log(Level.SEVERE, "An error occurred while applying template " + this.name2, var28);
         } finally {
            var2.accept(var4);
         }
      });
   }

   public boolean hasAssetBehavior(Template.Asset.a_ var1) {
      for (Template.Asset var5 : this.assets) {
         if (var5.behavior == var1) {
            return true;
         }
      }

      return false;
   }

   @Generated
   public static Template.TemplateBuilder builder() {
      return new Template.TemplateBuilder();
   }

   @Generated
   public Template(TemplateType var1, String var2, Template.Dependency[] var3, Template.Asset[] var4) {
      this.type = var1;
      this.name2 = var2;
      this.avg = var3;
      this.assets = var4;
   }

   @Generated
   public TemplateType getType() {
      return this.type;
   }

   @Generated
   public String getName() {
      return this.name2;
   }

   @Generated
   public Template.Dependency[] getDependencies() {
      return this.avg;
   }

   @Generated
   public Template.Asset[] getAssets() {
      return this.assets;
   }

   @Generated
   @Override
   public boolean equals(Object var1) {
      if (var1 == this) {
         return true;
      }

      if (!(var1 instanceof Template)) {
         return false;
      }

      Template var2 = (Template)var1;
      TemplateType var3 = this.getType();
      TemplateType var4 = var2.getType();
      if (var3 == null ? var4 == null : var3.equals(var4)) {
         String var5 = this.getName();
         String var6 = var2.getName();
         if (var5 == null ? var6 == null : var5.equals(var6)) {
            return !Arrays.deepEquals(this.getDependencies(), var2.getDependencies()) ? false : Arrays.deepEquals(this.getAssets(), var2.getAssets());
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   @Generated
   @Override
   public int hashCode() {
      byte var1 = 59;
      int var2 = 1;
      TemplateType var3 = this.getType();
      var2 = var2 * 59 + (var3 == null ? 43 : var3.hashCode());
      String var4 = this.getName();
      var2 = var2 * 59 + (var4 == null ? 43 : var4.hashCode());
      var2 = var2 * 59 + Arrays.deepHashCode(this.getDependencies());
      return var2 * 59 + Arrays.deepHashCode(this.getAssets());
   }

   @Generated
   @Override
   public String toString() {
      return "Template(type="
         + this.getType()
         + ", name="
         + this.getName()
         + ", dependencies="
         + Arrays.deepToString(this.getDependencies())
         + ", assets="
         + Arrays.deepToString(this.getAssets())
         + ")";
   }

   public static final class Asset {
      private final String source;
      private final String target;
      private final Template.Asset.a_ behavior;

      public Asset(String var1) {
         this(var1, var1, Template.Asset.a_.GENERIC);
      }

      public Asset(String var1, Template.Asset.a_ var2) {
         this(var1, var1, var2);
      }

      public Asset(String var1, String var2) {
         this(var1, var2, Template.Asset.a_.GENERIC);
      }

      @Generated
      public Asset(String var1, String var2, Template.Asset.a_ var3) {
         this.source = var1;
         this.target = var2;
         this.behavior = var3;
      }

      @Generated
      public String getSource() {
         return this.source;
      }

      @Generated
      public String getTarget() {
         return this.target;
      }

      @Generated
      public Template.Asset.a_ getBehavior() {
         return this.behavior;
      }

      @Generated
      @Override
      public boolean equals(Object var1) {
         if (var1 == this) {
            return true;
         }

         if (!(var1 instanceof Template.Asset)) {
            return false;
         }

         Template.Asset var2 = (Template.Asset)var1;
         String var3 = this.getSource();
         String var4 = var2.getSource();
         if (var3 == null ? var4 == null : var3.equals(var4)) {
            String var5 = this.getTarget();
            String var6 = var2.getTarget();
            if (var5 == null ? var6 == null : var5.equals(var6)) {
               Template.Asset.a_ var7 = this.getBehavior();
               Template.Asset.a_ var8 = var2.getBehavior();
               return var7 == null ? var8 == null : var7.equals(var8);
            } else {
               return false;
            }
         } else {
            return false;
         }
      }

      @Generated
      @Override
      public int hashCode() {
         byte var1 = 59;
         int var2 = 1;
         String var3 = this.getSource();
         var2 = var2 * 59 + (var3 == null ? 43 : var3.hashCode());
         String var4 = this.getTarget();
         var2 = var2 * 59 + (var4 == null ? 43 : var4.hashCode());
         Template.Asset.a_ var5 = this.getBehavior();
         return var2 * 59 + (var5 == null ? 43 : var5.hashCode());
      }

      @Generated
      @Override
      public String toString() {
         return "Template.Asset(source=" + this.getSource() + ", target=" + this.getTarget() + ", behavior=" + this.getBehavior() + ")";
      }

      public enum a_ {
         GENERIC,
         MESSAGES;
      }
   }

   public static final class Dependency {
      private final String pluginName;
      private final String author;
      private final String source;
      private final String target;

      public URL getSourceUrl() { try {
         return new URL(this.source);
       } catch (Throwable _st) { throw Template._sneakyThrow(_st); } }

      public URL resolveDownloadUrl() { try {
         URL var1 = this.getSourceUrl();
         switch (var1.getHost().toLowerCase()) {
            case "mbedwars.com":
               return var1.toURI().resolve("./download").toURL();
            case "spigotmc.org":
            case "www.spigotmc.org":
               String var4 = StringUtil.split(var1.getPath().substring(1), '/')[1];
               if (var4.contains(".")) {
                  var4 = StringUtil.split(var4, '.')[1];
               }

               return new URL("https://api.spiget.org/v2/resources/" + var4 + "/download");
            default:
               throw new IllegalStateException("Unsupported host " + var1.getHost());
         }
       } catch (Throwable _st) { throw Template._sneakyThrow(_st); } }

      public File getTargetFile() {
         VersionInfo var1 = Version.getInfo();
         return var1.isPaper() && var1.getMajorVersion() == 19 && var1.getPatchVersion() >= 3 && this.target.endsWith(".jar") && this.target.contains("add-ons/")
            ? new File(de.marcely.bedwars.core.Files.pluginsDir, new File(this.target).getName())
            : new File(de.marcely.bedwars.core.Files.pluginDir, this.target);
      }

      @Generated
      public Dependency(String var1, String var2, String var3, String var4) {
         this.pluginName = var1;
         this.author = var2;
         this.source = var3;
         this.target = var4;
      }

      @Generated
      public String getPluginName() {
         return this.pluginName;
      }

      @Generated
      public String getAuthor() {
         return this.author;
      }

      @Generated
      public String getSource() {
         return this.source;
      }

      @Generated
      public String getTarget() {
         return this.target;
      }

      @Generated
      @Override
      public boolean equals(Object var1) {
         if (var1 == this) {
            return true;
         }

         if (!(var1 instanceof Template.Dependency)) {
            return false;
         }

         Template.Dependency var2 = (Template.Dependency)var1;
         String var3 = this.getPluginName();
         String var4 = var2.getPluginName();
         if (var3 == null ? var4 == null : var3.equals(var4)) {
            String var5 = this.getAuthor();
            String var6 = var2.getAuthor();
            if (var5 == null ? var6 == null : var5.equals(var6)) {
               String var7 = this.getSource();
               String var8 = var2.getSource();
               if (var7 == null ? var8 == null : var7.equals(var8)) {
                  String var9 = this.getTarget();
                  String var10 = var2.getTarget();
                  return var9 == null ? var10 == null : var9.equals(var10);
               } else {
                  return false;
               }
            } else {
               return false;
            }
         } else {
            return false;
         }
      }

      @Generated
      @Override
      public int hashCode() {
         byte var1 = 59;
         int var2 = 1;
         String var3 = this.getPluginName();
         var2 = var2 * 59 + (var3 == null ? 43 : var3.hashCode());
         String var4 = this.getAuthor();
         var2 = var2 * 59 + (var4 == null ? 43 : var4.hashCode());
         String var5 = this.getSource();
         var2 = var2 * 59 + (var5 == null ? 43 : var5.hashCode());
         String var6 = this.getTarget();
         return var2 * 59 + (var6 == null ? 43 : var6.hashCode());
      }

      @Generated
      @Override
      public String toString() {
         return "Template.Dependency(pluginName=" + this.getPluginName() + ", author=" + this.getAuthor() + ", source=" + this.getSource() + ", target=" + this.getTarget() + ")";
      }
   }

   @Generated
   public static class TemplateBuilder {
      @Generated
      private TemplateType type;
      @Generated
      private String name;
      @Generated
      private Template.Dependency[] avg;
      @Generated
      private Template.Asset[] assets;

      @Generated
      public TemplateBuilder() {
      }

      @Generated
      public Template.TemplateBuilder type(TemplateType var1) {
         this.type = var1;
         return this;
      }

      @Generated
      public Template.TemplateBuilder name(String var1) {
         this.name = var1;
         return this;
      }

      @Generated
      public Template.TemplateBuilder dependencies(Template.Dependency[] var1) {
         this.avg = var1;
         return this;
      }

      @Generated
      public Template.TemplateBuilder assets(Template.Asset[] var1) {
         this.assets = var1;
         return this;
      }

      @Generated
      public Template build() {
         return new Template(this.type, this.name, this.avg, this.assets);
      }

      @Generated
      @Override
      public String toString() {
         return "Template.TemplateBuilder(type="
            + this.type
            + ", name="
            + this.name
            + ", dependencies="
            + Arrays.deepToString(this.avg)
            + ", assets="
            + Arrays.deepToString(this.assets)
            + ")";
      }
   }

   @SuppressWarnings("unchecked")
   private static <E extends Throwable> RuntimeException _sneakyThrow(Throwable _e) throws E {
      throw (E)_e;
   }
}
