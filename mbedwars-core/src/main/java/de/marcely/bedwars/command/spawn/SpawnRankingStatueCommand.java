package de.marcely.bedwars.command.spawn;

import de.marcely.bedwars.api.world.hologram.HologramControllerType;
import de.marcely.bedwars.api.world.hologram.HologramEntity;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import org.bukkit.Location;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import de.marcely.bedwars.api.impl.world.ImplWorldStorage;
import de.marcely.bedwars.command.BaseCommandHandler;
import de.marcely.bedwars.core.Registry;
import de.marcely.bedwars.hologram.RankingStatueController;
import de.marcely.bedwars.message.Message;
import de.marcely.bedwars.message.Messages;
import de.marcely.bedwars.util.StringUtil;

public final class SpawnRankingStatueCommand extends BaseCommandHandler {
   public void onFire(CommandSender var1, String var2, String[] var3) {
      if (var3.length < 1) {
         Message.of(Messages.Usage).withPlaceholder("usage", var2).send(var1);
      } else if (!StringUtil.isInt(var3[0])) {
         Message.of(Messages.Number_NotOne).withPlaceholder("number", var3[2]).send(var1);
      } else {
         int var4 = Integer.parseInt(var3[0]);
         if (var4 >= 1 && var4 <= 3) {
            Player var5 = (Player)var1;
            Location var6 = var5.getLocation();
            var6.setX(Math.floor(var6.getX()) + Math.round(var6.getX() % 1.0 * 4.0) / 4.0);
            var6.setZ(Math.floor(var6.getZ()) + Math.round(var6.getZ() % 1.0 * 4.0) / 4.0);
            HologramEntity var7 = ((ImplWorldStorage)Registry.WORLD_STORAGE.get(var5.getWorld().getName()).get())
               .spawnHologram(HologramControllerType.RANKING_STATUE, var5.getLocation());
            RankingStatueController var8 = (RankingStatueController)var7.getController();
            var7.setPersistent(true);
            var8.setPlace(var4);
            var8.applyProperties();
            Message.of(Messages.Spawn_Ranking).withPlaceholder("place", var4).send(var1);
         } else {
            Message.of(Messages.Unknown_Place).withPlaceholder("place", var4).send(var1);
         }
      }
   }

   @Nullable
   public List<String> onAutocomplete(CommandSender var1, String[] var2) {
      if (var2.length == 0) {
         return Arrays.asList("1", "2", "3");
      } else {
         return var2.length == 1 ? this.completeOptions(var2[0], "1", "2", "3") : Collections.emptyList();
      }
   }
}
