package de.marcely.bedwars.hook.bedrock;

import java.util.UUID;
import org.bukkit.plugin.Plugin;
import org.geysermc.floodgate.api.FloodgateApi;
import de.marcely.bedwars.hook.HookTarget;

public final class Floodgate extends BedrockHook {
   @Override
   public HookTarget getTarget() {
      return HookTarget.Floodgate;
   }

   @Override
   public void onEnable(Plugin var1) {
   }

   @Override
   public void onDisable() {
   }

   @Override
   public boolean isBedrockPlayer(UUID var1) {
      return FloodgateApi.getInstance().isFloodgatePlayer(var1);
   }
}
