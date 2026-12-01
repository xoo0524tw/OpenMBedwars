package de.marcely.bedwars.hook.slime.asp;

import com.infernalsuite.asp.api.loaders.SlimeLoader;
import com.infernalsuite.asp.api.world.SlimeWorld;
import com.infernalsuite.asp.api.world.properties.SlimePropertyMap;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import java.io.File;

public interface AspAPIWrapper {
   @Nullable
   SlimeWorld getWorld(String var1);

   SlimeWorld loadWorld(SlimeLoader var1, String var2, boolean var3, SlimePropertyMap var4) throws Exception;

   SlimeWorld importWorld(File var1, String var2, @Nullable SlimeLoader var3) throws Exception;

   @Nullable
   SlimePropertyMap getWorldProperties(String var1);

   SlimeWorld generateWorld(SlimeWorld var1) throws Exception;
}
