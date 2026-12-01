package de.marcely.bedwars.command.admin;

import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import java.util.Collections;
import java.util.List;
import org.bukkit.Location;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import de.marcely.bedwars.arena.Arena;
import de.marcely.bedwars.arena.BaseData;
import de.marcely.bedwars.command.BaseCommandHandler;
import de.marcely.bedwars.compat.BukkitUtil;
import de.marcely.bedwars.core.Service;
import de.marcely.bedwars.message.Message;
import de.marcely.bedwars.message.Messages;

public final class SetHubPosCommand extends BaseCommandHandler {
   public void onFire(CommandSender var1, String var2, String[] var3) {
      if (!BukkitUtil.isLocalLobbyEnabled()) {
         Message.of(Messages.HubPos_Inactive_Bungee).send(var1);
      } else {
         Location var4 = ((Player)var1).getLocation();
         Arena var5 = Service.arenasContainer.getArenaAt(var4);
         if (var5 != null) {
            Message.of(Messages.InsideArena_GameDoneLocation).withPlaceholder("arena", var5.getName()).send(var1);
         } else {
            BaseData.HUB_LOCATION.set(var4);
            BaseData.save();
            Message.of(Messages.Changed_GameDoneLocation).send(var1);
         }
      }
   }

   @Nullable
   public List<String> onAutocomplete(CommandSender var1, String[] var2) {
      return Collections.emptyList();
   }
}
