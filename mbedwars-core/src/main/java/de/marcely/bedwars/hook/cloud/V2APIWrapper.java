package de.marcely.bedwars.hook.cloud;

import com.grinderwolf.swm.plugin.config.ConfigManager;
import com.grinderwolf.swm.plugin.config.WorldData;
import com.grinderwolf.swm.plugin.config.WorldsConfig;
import com.infernalsuite.aswm.api.SlimePlugin;
import com.infernalsuite.aswm.api.loaders.SlimeLoader;
import com.infernalsuite.aswm.api.world.SlimeWorld;
import com.infernalsuite.aswm.api.world.properties.SlimePropertyMap;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import java.io.File;
import org.bukkit.plugin.Plugin;
import de.marcely.bedwars.hook.slime.aswm.AswmAPIWrapper;

public final class V2APIWrapper implements AswmAPIWrapper {
   private final SlimePlugin slimePlugin;

   public V2APIWrapper(Plugin var1) {
      this.slimePlugin = (SlimePlugin)var1;
   }

   @Nullable
   public SlimeWorld getWorld(String var1) {
      return this.slimePlugin.getWorld(var1);
   }

   public SlimeWorld loadWorld(SlimeLoader var1, String var2, boolean var3, SlimePropertyMap var4) {
      return this.slimePlugin.loadWorld(var1, var2, var3, var4);
   }

   public SlimeWorld importWorld(File var1, String var2, @Nullable SlimeLoader var3) {
      return this.slimePlugin.importVanillaWorld(var1, var2, var3);
   }

   @Nullable
   public SlimePropertyMap getWorldProperties(String var1) {
      WorldsConfig var2 = ConfigManager.getWorldConfig();
      WorldData var3 = (WorldData)var2.getWorlds().get(var1);
      if (var3 == null) {
         return null;
      }

      try {
         return (SlimePropertyMap)WorldData.class.getMethod("toPropertyMap").invoke(var3);
      } catch (Exception var5) {
         throw new RuntimeException(var5);
      }
   }

   public SlimeWorld generateWorld(SlimeWorld var1) {
      return this.slimePlugin.loadWorld(var1);
   }

   public void unlockWorld(SlimeLoader var1, String var2) {
      if (var1.isWorldLocked(var2)) {
         var1.unlockWorld(var2);
      }
   }
}
