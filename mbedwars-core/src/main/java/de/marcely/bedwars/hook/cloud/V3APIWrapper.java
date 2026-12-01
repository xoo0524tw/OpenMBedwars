package de.marcely.bedwars.hook.cloud;

import com.infernalsuite.aswm.api.AdvancedSlimePaperAPI;
import com.infernalsuite.aswm.api.loaders.SlimeLoader;
import com.infernalsuite.aswm.api.world.SlimeWorld;
import com.infernalsuite.aswm.api.world.properties.SlimePropertyMap;
import com.infernalsuite.aswm.plugin.SWPlugin;
import com.infernalsuite.aswm.plugin.config.ConfigManager;
import com.infernalsuite.aswm.plugin.config.WorldData;
import com.infernalsuite.aswm.plugin.config.WorldsConfig;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import java.io.File;
import org.bukkit.plugin.Plugin;
import de.marcely.bedwars.hook.slime.aswm.AswmAPIWrapper;

public final class V3APIWrapper implements AswmAPIWrapper {
   private final SWPlugin swPlugin;
   private final AdvancedSlimePaperAPI api;

   public V3APIWrapper(Plugin var1) {
      this.swPlugin = (SWPlugin)var1;
      this.api = AdvancedSlimePaperAPI.instance();
   }

   @Nullable
   public SlimeWorld getWorld(String var1) {
      return this.api.getLoadedWorld(var1);
   }

   public SlimeWorld loadWorld(SlimeLoader var1, String var2, boolean var3, SlimePropertyMap var4) {
      return this.api.readWorld(var1, var2, var3, var4);
   }

   public SlimeWorld importWorld(File var1, String var2, @Nullable SlimeLoader var3) {
      return this.api.readVanillaWorld(var1, var2, var3);
   }

   @Nullable
   public SlimePropertyMap getWorldProperties(String var1) {
      WorldsConfig var2 = ConfigManager.getWorldConfig();
      WorldData var3 = (WorldData)var2.getWorlds().get(var1);
      return var3 == null ? null : var3.toPropertyMap();
   }

   public SlimeWorld generateWorld(SlimeWorld var1) {
      return this.api.loadWorld(var1, true);
   }

   public void unlockWorld(SlimeLoader var1, String var2) {
   }
}
