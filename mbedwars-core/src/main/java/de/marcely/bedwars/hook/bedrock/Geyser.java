package de.marcely.bedwars.hook.bedrock;

import java.util.UUID;
import org.bukkit.plugin.Plugin;
import de.marcely.bedwars.hook.HookTarget;

public final class Geyser extends BedrockHook {
   @Override
   public HookTarget getTarget() {
      return HookTarget.Geyser;
   }

   @Override
   public void onEnable(Plugin var1) {
   }

   @Override
   public void onDisable() {
   }

   @Override
   public boolean isBedrockPlayer(UUID var1) {
      return org.geysermc.api.Geyser.api().isBedrockPlayer(var1);
   }
}
