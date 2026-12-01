package de.marcely.bedwars.hook.bedrock;

import java.util.UUID;
import de.marcely.bedwars.hook.PluginHook;

public abstract class BedrockHook extends PluginHook {
   public abstract boolean isBedrockPlayer(UUID var1);
}
