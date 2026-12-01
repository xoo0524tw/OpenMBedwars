package de.marcely.bedwars.command.arena.setup;

import de.marcely.bedwars.api.arena.ArenaStatus;
import de.marcely.bedwars.api.arena.RegenerationType;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.CommandSenderWrapper;
import de.marcely.bedwars.tools.location.XYZ;
import java.util.Collections;
import java.util.List;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import de.marcely.bedwars.arena.Arena;
import de.marcely.bedwars.arena.regen.region.RegionEdit;
import de.marcely.bedwars.arena.regen.region.RegionEditPlayer;
import de.marcely.bedwars.arena.regen.SaveBlocksOperation;
import de.marcely.bedwars.command.BaseCommandHandler;
import de.marcely.bedwars.core.Service;
import de.marcely.bedwars.message.Message;
import de.marcely.bedwars.message.Messages;

public final class ArenaSetCornersCommand extends BaseCommandHandler {
   public void onFire(CommandSender var1, String var2, String[] var3) {
      Player var4 = (Player)var1;
      RegionEditPlayer var5 = ((RegionEdit)Service.hookManager.getHook(RegionEdit.class)).getPlayerSelection(var4);
      if (!var5.hasSelection()) {
         Message.of(Messages.Missing_WorldeditPoints).send(var1);
      } else if (var3.length == 0) {
         Message.of(Messages.Usage).withPlaceholder("usage", var2).send(var1);
      } else {
         String var6 = String.join(" ", var3);
         Arena var7 = Service.arenasContainer.resolveLocalArena(var6);
         if (var7 == null) {
            Messages.sendArenaNotFound(var1, var6);
         } else if (var7.getRegenerationType() != RegenerationType.REGION) {
            Message.of(Messages.ArenaType_NotSupported).withPlaceholder("type", var7.getRegenerationType().name()).withPlaceholder("name", var7.getName()).send(var1);
         } else if (var7.getStatus() != ArenaStatus.STOPPED) {
            Message.of(Messages.Arena_HasToBeStopped).withPlaceholder("arena", var7.getName()).withPlaceholder("command", "/bw arena setenabled " + var7.getName() + " false").send(var1);
         } else if (var7.getCloneInfo().isClone()) {
            Message.of(Messages.ErrorAction_ArenaCloned).send(var1);
         } else {
            var7.setWorld(var4.getWorld());
            var7.setRegionCorners(new XYZ(var5.getMinCorner()), new XYZ(var5.getMaxCorner()));
            var7.save();
            Message.of(Messages.Changed_Postitions).send(var1);
            this.saveArenaBlocks(var7, CommandSenderWrapper.wrap(var1));
            var7.notifyCollidingArena(var4);
         }
      }
   }

   private void saveArenaBlocks(Arena var1, CommandSenderWrapper var2) {
      SaveBlocksOperation.builder().arena(var1).executor(var2).successMessage(true).isAuto(true).build().run();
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
