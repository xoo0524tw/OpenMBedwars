package de.marcely.bedwars.gui.item.handler;

import de.marcely.bedwars.api.arena.AddPlayerCause;
import de.marcely.bedwars.api.arena.ArenaStatus;
import de.marcely.bedwars.api.arena.KickReason;
import de.marcely.bedwars.api.event.player.SpectatorItemUseNextRoundEvent;
import de.marcely.bedwars.api.game.spectator.KickSpectatorReason;
import de.marcely.bedwars.api.game.spectator.SpectateReason;
import de.marcely.bedwars.api.game.spectator.Spectator;
import de.marcely.bedwars.api.game.spectator.SpectatorItem;
import de.marcely.bedwars.api.game.spectator.SpectatorItemHandlerType;
import de.marcely.bedwars.api.hook.PartiesHook;
import de.marcely.bedwars.api.hook.PartiesHook.Member;
import de.marcely.bedwars.api.hook.PartiesHook.Party;
import de.marcely.bedwars.api.remote.RemoteAPI;
import de.marcely.bedwars.api.remote.RemoteArena;
import de.marcely.bedwars.api.remote.RemotePlayer;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.CommandSenderWrapper;
import java.util.Collection;
import java.util.Objects;
import java.util.stream.Collectors;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import de.marcely.bedwars.arena.Arena;
import de.marcely.bedwars.arena.spectator.HubOption;
import de.marcely.bedwars.config.Sounds;
import de.marcely.bedwars.core.Registry;
import de.marcely.bedwars.core.Service;
import de.marcely.bedwars.message.Message;
import de.marcely.bedwars.message.Messages;

public final class NextRoundItemHandler extends DefaultSpectatorItemHandler {
   public NextRoundItemHandler() {
      super(SpectatorItemHandlerType.NEXT_ROUND);
   }

   @Override
   public void handleUse(Spectator var1, SpectatorItem var2) {
      Player var3 = var1.getPlayer();
      Arena var4 = (Arena)var1.getArena().getNative();
      checkPartyAndRun(var4, var3, () -> this.findAndJoinNextRound(var1, var3, var4));
   }

   private void findAndJoinNextRound(Spectator var1, Player var2, Arena var3) {
      if (var2.isOnline() && var1.isPresent()) {
         RemoteArena var4 = findBestArena(var3, var1);
         if (var4 == null) {
            Sounds.SPECTATOR_CHANGE_ARENA_FAIL.play(var2);
            Message.of(Messages.Spectator_ChangeArena_NoneAvailable).send(var2);
         } else {
            if (var4.isLocal()) {
               if (!var3.getPlayersHandler().kickPlayer(var2, KickReason.SPECTATE_ITEM_NEXT_ROUND)) {
                  var1.kick(KickSpectatorReason.CHANGE_ARENA);
               }

               String var5 = ((Arena)var4.getLocal().getNative()).tryJoinOrRejoin(var2, AddPlayerCause.SPECTATOR_FIND_NEXT_ROUND);
               if (var5 != null) {
                  var1 = var3.getApiArena().addSpectator(var2, SpectateReason.ARENA_CHANGE_FAILED);
                  Sounds.SPECTATOR_CHANGE_ARENA_FAIL.play(var2);
                  var2.sendMessage(var5);
                  if (var1 == null) {
                     Service.inventoryDataProvider.restoreInventory(var2, HubOption.TELEPORT_OR_KICK);
                  }
               }
            } else {
               Service.joinManager.joinArena(CommandSenderWrapper.wrap(var1.getPlayer()), var4, AddPlayerCause.SPECTATOR_FIND_NEXT_ROUND);
            }
         }
      }
   }

   @Override
   public boolean isVisible(Spectator var1, SpectatorItem var2) {
      return var1.getReason() != SpectateReason.DEATH;
   }

   @Nullable
   private static RemoteArena findBestArena(Arena var0, Spectator var1) {
      String var2 = var0.getCustomMode() != null ? var0.getCustomMode().getName() : null;
      Collection<RemoteArena> var3 = RemoteAPI.get()
         .getArenas()
         .stream()
         .filter(var0x -> var0x.getStatus() == ArenaStatus.LOBBY)
         .filter(var0x -> var0x.getPlayersCount() < var0x.getMaxPlayers())
         .filter(var1x -> Objects.equals(var1x.getCustomModeName(), var2))
         .collect(Collectors.toList());
      if (!var3.isEmpty()) {
         Collection<RemoteArena> var4 = var3.stream().filter(var1x -> var1x.getPlayersPerTeam() == var0.getPlayersPerTeam()).collect(Collectors.toList());
         if (!var4.isEmpty()) {
            var3 = var4;
         }
      }

      SpectatorItemUseNextRoundEvent var5 = new SpectatorItemUseNextRoundEvent(var1, var3);
      Bukkit.getPluginManager().callEvent(var5);
      return var5.getBestOption();
   }

   private static void checkPartyAndRun(Arena var0, Player var1, Runnable var2) {
      if (!Registry.PARTIES_HOOK.isEmpty() && var0.getStatus() == ArenaStatus.RUNNING) {
         PartiesHook var3 = (PartiesHook)Registry.PARTIES_HOOK.getKeys().iterator().next();
         var3.getMember(var1, var3x -> {
            if (!var3x.isPresent()) {
               Service.synchronizer.runOnMainThread(var2);
            } else {
               Party var4 = ((Member)var3x.get()).getParty();
               if (!((Member)var3x.get()).isLeader()) {
                  for (Member var9 : var4.getLeaders()) {
                     RemotePlayer var10 = RemoteAPI.get().getOnlinePlayer(var9.getUniqueId());
                     if (var10 != null) {
                        Message.of(Messages.Party_ChangeArena_LeaderOnly).send(var1);
                        return;
                     }
                  }

                  Service.synchronizer.runOnMainThread(var2);
               } else {
                  for (Member var6 : var4.getMembers(true)) {
                     Player var7 = Bukkit.getPlayer(var6.getUniqueId());
                     if (var7 != null && var0.getPlayersHandler().contains(var7)) {
                        Message.of(Messages.Party_ChangeArena_StillPlaying).send(var1);
                        return;
                     }
                  }

                  Service.synchronizer.runOnMainThread(var2);
               }
            }
         });
      } else {
         var2.run();
      }
   }
}
