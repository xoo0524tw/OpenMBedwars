package de.marcely.bedwars.libraries.configmanager2;

import de.marcely.bedwars.api.BedwarsAPI;
import de.marcely.bedwars.libraries.configmanager2.objects.Config;
import de.marcely.bedwars.libraries.configmanager2.objects.Description;
import de.marcely.bedwars.libraries.configmanager2.objects.Tree;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.Helper;
import java.io.File;
import java.io.IOException;
import java.util.List;
import org.bukkit.plugin.Plugin;

@Deprecated
public class ConfigManager extends ConfigFile {
   public ConfigManager(File var1) {
      this(var1, true);
   }

   public ConfigManager(File var1, boolean var2) {
      super(var1);
      if (var1 != null) {
         File var3 = this.getFile().getParentFile();
         if (!var3.exists()) {
            var3.mkdirs();
         }

         if (var2 && !this.getFile().exists()) {
            try {
               this.getFile().createNewFile();
            } catch (IOException var5) {
               var5.printStackTrace();
            }
         }
      }
   }

   public ConfigManager(Plugin var1, String var2) {
      this(var1.getName(), var2);
   }

   public ConfigManager(String var1, String var2) {
      this(new File(BedwarsAPI.getPlugin().getDataFolder().getParentFile(), var1 + "/" + var2));
   }

   public ConfigManager(Plugin var1, String var2, boolean var3) {
      this(var1.getName(), var2, var3);
   }

   public ConfigManager(String var1, String var2, boolean var3) {
      this(new File(BedwarsAPI.getPlugin().getDataFolder().getParentFile(), var1 + "/" + var2));
   }

   @Nullable
   public String getConfigString(String var1) {
      Config var2 = this.getPicker().getConfig(var1);
      return var2 != null ? var2.getValue() : null;
   }

   @Nullable
   public Boolean getConfigBoolean(String var1) {
      String var2 = this.getConfigString(var1);
      return var2 == null || !var2.equalsIgnoreCase("true") && !var2.equalsIgnoreCase("false") ? null : Boolean.valueOf(var2);
   }

   @Nullable
   public Float getConfigFloat(String var1) {
      String var2 = this.getConfigString(var1);
      return var2 != null && Helper.get().parseDouble(var2) != null ? Float.parseFloat(var2) : null;
   }

   @Nullable
   public Double getConfigDouble(String var1) {
      String var2 = this.getConfigString(var1);
      return var2 != null && Helper.get().parseDouble(var2) != null ? Double.valueOf(var2) : null;
   }

   @Nullable
   public Integer getConfigInt(String var1) {
      String var2 = this.getConfigString(var1);
      return var2 != null && Helper.get().parseInt(var2) != null ? Integer.valueOf(var2) : null;
   }

   @Nullable
   public Long getConfigLong(String var1) {
      String var2 = this.getConfigString(var1);
      return var2 != null && Helper.get().parseLong(var2) != null ? Long.valueOf(var2) : null;
   }

   public List<Config> getConfigsWhichStartWith(String var1) {
      return this.getPicker().getConfigsWhichStartWith(var1);
   }

   public List<Config> getConfigsWhichEndWith(String var1) {
      return this.getPicker().getConfigsWhichEndWith(var1);
   }

   public List<Config> getConfigs(String var1) {
      return this.getPicker().getConfigs(var1);
   }

   @Nullable
   public List<String> getListItems(String var1) {
      Tree var2 = this.getPicker().getTree(var1, false);
      return var2 != null ? var2.getRawChilds() : null;
   }

   @Nullable
   public String getDescription(String var1) {
      Description var2 = this.getPicker().getDescription(var1);
      return var2 != null ? var2.getValue() : null;
   }
}
