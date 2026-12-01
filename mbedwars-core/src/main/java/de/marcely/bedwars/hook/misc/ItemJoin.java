package de.marcely.bedwars.hook.misc;

import java.util.Arrays;
import java.util.Set;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.plugin.Plugin;
import de.marcely.bedwars.util.FastUtil;
import de.marcely.bedwars.util.StringUtil;
import de.marcely.bedwars.hook.HookTarget;
import de.marcely.bedwars.hook.PluginHook;

public final class ItemJoin extends PluginHook {
   @Override
   public HookTarget getTarget() {
      return HookTarget.ItemJoin;
   }

   @Override
   public void onEnable(Plugin var1) {
   }

   @Override
   public void onDisable() {
   }

   private ConfigurationSection getConfig() {
      return me.RockinChaos.itemjoin.ItemJoin.getCore().getConfig("config.yml");
   }

   private String[] getPreventValues(String var1) {
      String var2 = this.getConfig().getString("Prevent." + var1);
      return var2 == null ? new String[0] : Arrays.stream(StringUtil.split(var2, ' ')).map(String::trim).toArray(String[]::new);
   }

   public boolean hasPreventValue(String var1, String... var2) {
      Set var3 = Arrays.stream(var2).map(String::toUpperCase).collect(FastUtil.toSetCollector());

      for (String var7 : this.getPreventValues(var1)) {
         if (var3.contains(var7.toUpperCase())) {
            return true;
         }
      }

      return false;
   }

   private String[] getGlobalPreventKeywords() {
      return new String[]{"TRUE", "ALL", "GLOBAL"};
   }

   public boolean isPreventEnabled(String var1) {
      return this.hasPreventValue(var1, this.getGlobalPreventKeywords());
   }
}
