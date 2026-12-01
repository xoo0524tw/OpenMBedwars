package de.marcely.bedwars.command.arena.spawner;

import de.marcely.bedwars.api.arena.RegenerationType;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import java.util.Collections;
import java.util.List;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import de.marcely.bedwars.arena.Arena;
import de.marcely.bedwars.command.BaseCommandHandler;
import de.marcely.bedwars.core.Service;
import de.marcely.bedwars.message.Message;
import de.marcely.bedwars.message.Messages;

public final class ArenaSpawnerDisplayCommand extends BaseCommandHandler {
   public void onFire(CommandSender var1, String var2, String[] var3) {
      if (var3.length == 0) {
         Message.of(Messages.Usage).withPlaceholder("usage", var2).send(var1);
      } else {
         String var4 = String.join(" ", var3);
         Arena var5 = Service.arenasContainer.resolveLocalArena(var4);
         if (var5 == null) {
            Messages.sendArenaNotFound(var1, var4);
         } else if (!var5.getRegenerationType().isNormal()) {
            Message.of(Messages.ArenaType_NotSupported).withPlaceholder("type", var5.getRegenerationType().name()).withPlaceholder("name", var5.getName()).send(var1);
         } else if (var5.getGameWorld() == null) {
            String var8 = var5.getRegenerationType() == RegenerationType.REGION ? "setcorners" : "setworld";
            Message.of(Messages.Problem_Arena_World).withPlaceholder("arena", var5.getName()).send(var1);
            var1.sendMessage(Message.of(Messages.FixProblemWith).done(var1) + "/" + this.getBukkitLabel(var2) + " arena " + var8 + " " + var5.getName());
         } else {
            Player var6 = (Player)var1;
            if (!var6.getWorld().equals(var5.getGameWorld())) {
               Message.of(Messages.NotSameWorld_Arena).withPlaceholder("arena", var5.getName()).withPlaceholder("world", var5.getGameWorld().getName()).send(var6);
            } else {
               boolean var7 = !var5.isSpawnersVisible();
               var5.setSpawnersVisible(var7);
               Message.of(var7 ? Messages.Toggle_Display_Spawner_Enable : Messages.Toggle_Display_Spawner_Disable).withPlaceholder("arena", var5.getName()).send(var6);
            }
         }
      }
   }

   @Nullable
   public List<String> onAutocomplete(CommandSender var1, String[] var2) {
      if (var2.length == 0) {
         return this.completeArenas();
      } else {
         return var2.length == 1 ? this.completeArenas(var2[0]) : Collections.emptyList();
      }
   }
}
