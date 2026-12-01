package de.marcely.bedwars.command.arena.setup;

import de.marcely.bedwars.api.arena.ArenaStatus;
import de.marcely.bedwars.api.arena.RegenerationType;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.CommandSenderWrapper;
import java.util.Collections;
import java.util.List;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import de.marcely.bedwars.arena.Arena;
import de.marcely.bedwars.arena.regen.SaveBlocksOperation;
import de.marcely.bedwars.command.BaseCommandHandler;
import de.marcely.bedwars.core.Service;
import de.marcely.bedwars.message.Message;
import de.marcely.bedwars.message.Messages;

public final class ArenaSetWorldCommand extends BaseCommandHandler {
   public void onFire(CommandSender var1, String var2, String[] var3) {
      if (var3.length == 0) {
         Message.of(Messages.Usage).withPlaceholder("usage", var2).send(var1);
      } else {
         String var4 = String.join(" ", var3);
         Arena var5 = Service.arenasContainer.resolveLocalArena(var4);
         if (var5 == null) {
            Messages.sendArenaNotFound(var1, var4);
         } else if (var5.getCloneInfo().isClone()) {
            Message.of(Messages.ErrorAction_ArenaCloned).send(var1);
         } else if (var5.getRegenerationType() != RegenerationType.WORLD) {
            Message.of(Messages.ArenaType_NotSupported).withPlaceholder("type", var5.getRegenerationType().name()).withPlaceholder("name", var5.getName()).send(var1);
         } else if (var5.getStatus() != ArenaStatus.STOPPED) {
            Message.of(Messages.Arena_HasToBeStopped).withPlaceholder("arena", var5.getName()).withPlaceholder("command", "/bw arena setenabled " + var5.getName() + " false").send(var1);
         } else {
            Player var6 = (Player)var1;
            var5.setWorld(var6.getWorld());
            this.saveArenaBlocks(var5, CommandSenderWrapper.wrap(var1));
            var5.save();
            Message.of(Messages.Changed_ArenaWorld).withPlaceholder("arena", var5.getName()).withPlaceholder("world", var5.getGameWorldName()).send(var1);
            var5.notifyCollidingArena(var6);
         }
      }
   }

   private void saveArenaBlocks(Arena var1, CommandSenderWrapper var2) {
      SaveBlocksOperation.builder().arena(var1).executor(var2).successMessage(true).build().run();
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
