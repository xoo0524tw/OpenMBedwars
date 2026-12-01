package de.marcely.bedwars.command.spawn;

import de.marcely.bedwars.api.world.block.BlockType;
import de.marcely.bedwars.api.world.block.RankingSkullBlock;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import java.util.Collections;
import java.util.List;
import org.bukkit.block.Block;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import de.marcely.bedwars.api.impl.world.ImplWorldStorage;
import de.marcely.bedwars.command.BaseCommandHandler;
import de.marcely.bedwars.compat.BukkitUtil;
import de.marcely.bedwars.message.Message;
import de.marcely.bedwars.message.Messages;
import de.marcely.bedwars.util.BlockUtil;
import de.marcely.bedwars.util.StringUtil;

public final class SpawnRankingSkullCommand extends BaseCommandHandler {
   public void onFire(CommandSender var1, String var2, String[] var3) {
      if (var3.length == 0) {
         Message.of(Messages.Usage).withPlaceholder("usage", var2).send(var1);
      } else {
         Player var4 = (Player)var1;
         Block var5 = BukkitUtil.getTargetBlock(var4, 10);
         if (var5 == null || !BlockUtil.isPlayerHead(var5)) {
            Message.of(Messages.NotLooking_AtPlayerHead).send(var1);
         } else if (!StringUtil.isInt(var3[0])) {
            Message.of(Messages.Number_NotOne).withPlaceholder("number", var3[0]).send(var1);
         } else {
            int var6 = Integer.valueOf(var3[0]);
            if (var6 >= 1 && var6 <= 10) {
               RankingSkullBlock var7 = (RankingSkullBlock)ImplWorldStorage.getOrLoad(var4.getWorld()).addBlock(BlockType.RANKING_SKULL, var5);
               if (var7 == null) {
                  Message.of(Messages.SpecialBlock_AlreadyAdded).withPlaceholder("type", StringUtil.formatEnumName(BlockType.RANKING_SKULL)).send(var1);
               } else {
                  var7.setPlace(var6);
                  var7.update();
                  Message.of(Messages.SpecialBlock_Added).withPlaceholder("type", StringUtil.formatEnumName(BlockType.RANKING_SKULL)).send(var1);
               }
            } else {
               Message.of(Messages.Unknown_Place).withPlaceholder("place", var6).send(var1);
            }
         }
      }
   }

   @Nullable
   public List<String> onAutocomplete(CommandSender var1, String[] var2) {
      if (var2.length == 0) {
         return this.completeIntRange(1, 10);
      } else {
         return var2.length == 1 ? this.completeIntRange(var2[0], 1, 10) : Collections.emptyList();
      }
   }
}
