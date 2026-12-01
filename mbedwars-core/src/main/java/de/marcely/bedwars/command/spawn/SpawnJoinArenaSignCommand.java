package de.marcely.bedwars.command.spawn;

import de.marcely.bedwars.api.world.block.BlockType;
import de.marcely.bedwars.api.world.block.JoinArenaSignBlock;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import java.util.Collections;
import java.util.List;
import org.bukkit.block.Block;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import de.marcely.bedwars.api.impl.world.ImplWorldStorage;
import de.marcely.bedwars.command.BaseCommandHandler;
import de.marcely.bedwars.compat.BukkitUtil;
import de.marcely.bedwars.core.Service;
import de.marcely.bedwars.message.Message;
import de.marcely.bedwars.message.Messages;
import de.marcely.bedwars.util.BlockUtil;
import de.marcely.bedwars.util.StringUtil;

public final class SpawnJoinArenaSignCommand extends BaseCommandHandler {
   public void onFire(CommandSender var1, String var2, String[] var3) {
      if (var3.length == 0) {
         Message.of(Messages.Usage).withPlaceholder("usage", var2).send(var1);
      } else {
         Player var4 = (Player)var1;
         Block var5 = BukkitUtil.getTargetBlock(var4, 10);
         String var6 = var3[0];
         if (var5 == null || !BlockUtil.isSign(var5)) {
            Message.of(Messages.NotLooking_AtSign).send(var1);
         } else if (Service.arenasContainer.resolveRemoteArena(var6) == null) {
            Messages.sendArenaNotFound(var4, var6);
         } else {
            JoinArenaSignBlock var7 = (JoinArenaSignBlock)ImplWorldStorage.getOrLoad(var4.getWorld()).addBlock(BlockType.JOIN_ARENA_SIGN, var5);
            if (var7 == null) {
               Message.of(Messages.SpecialBlock_AlreadyAdded).withPlaceholder("type", StringUtil.formatEnumName(BlockType.JOIN_ARENA_SIGN)).send(var1);
            } else {
               var7.setArenaName(var6);
               var7.update();
               Message.of(Messages.SpecialBlock_Added).withPlaceholder("type", StringUtil.formatEnumName(BlockType.JOIN_ARENA_SIGN)).send(var1);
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
