package de.marcely.bedwars.command.spawn;

import de.marcely.bedwars.api.world.hologram.HologramControllerType;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import java.util.Collections;
import java.util.List;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import de.marcely.bedwars.api.impl.world.ImplWorldStorage;
import de.marcely.bedwars.command.BaseCommandHandler;
import de.marcely.bedwars.core.Registry;
import de.marcely.bedwars.message.Message;
import de.marcely.bedwars.message.Messages;

public final class SpawnUpgradeDealerCommand extends BaseCommandHandler {
   public void onFire(CommandSender var1, String var2, String[] var3) {
      Player var4 = (Player)var1;
      ((ImplWorldStorage)Registry.WORLD_STORAGE.get(var4.getWorld().getName()).get())
         .spawnHologram(HologramControllerType.UPGRADE_DEALER, var4.getLocation())
         .setPersistent(true);
      Message.of(Messages.Spawned_UpgradeDealer).send(var1);
   }

   @Nullable
   public List<String> onAutocomplete(CommandSender var1, String[] var2) {
      return Collections.emptyList();
   }
}
