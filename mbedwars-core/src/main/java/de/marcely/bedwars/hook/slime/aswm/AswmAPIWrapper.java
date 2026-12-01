package de.marcely.bedwars.hook.slime.aswm;

import com.infernalsuite.aswm.api.loaders.SlimeLoader;
import com.infernalsuite.aswm.api.world.SlimeWorld;
import com.infernalsuite.aswm.api.world.properties.SlimePropertyMap;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import java.io.File;

public interface AswmAPIWrapper {
   @Nullable
   SlimeWorld getWorld(String var1);

   SlimeWorld loadWorld(SlimeLoader var1, String var2, boolean var3, SlimePropertyMap var4) throws Exception;

   SlimeWorld importWorld(File var1, String var2, @Nullable SlimeLoader var3) throws Exception;

   @Nullable
   SlimePropertyMap getWorldProperties(String var1);

   SlimeWorld generateWorld(SlimeWorld var1) throws Exception;

   void unlockWorld(SlimeLoader var1, String var2) throws Exception;
}
