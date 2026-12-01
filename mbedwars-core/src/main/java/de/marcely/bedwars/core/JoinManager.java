package de.marcely.bedwars.core;

import de.marcely.bedwars.api.arena.AddPlayerCause;
import de.marcely.bedwars.api.arena.AddPlayerIssue;
import de.marcely.bedwars.api.arena.ArenaStatus;
import de.marcely.bedwars.api.arena.picker.ArenaPicker;
import de.marcely.bedwars.api.arena.picker.ArenaSelectorType;
import de.marcely.bedwars.api.arena.picker.condition.ArenaCondition;
import de.marcely.bedwars.api.arena.picker.condition.ArenaConditionComparative;
import de.marcely.bedwars.api.arena.picker.condition.ArenaConditionComparisonOperator;
import de.marcely.bedwars.api.arena.picker.condition.ArenaConditionGroup;
import de.marcely.bedwars.api.arena.picker.condition.variable.ArenaConditionVariableType;
import de.marcely.bedwars.api.arena.picker.condition.variable.ArenaConditionVariableValueString;
import de.marcely.bedwars.api.hook.PartiesHook;
import de.marcely.bedwars.api.hook.PartiesHook.Member;
import de.marcely.bedwars.api.remote.AddRemotePlayerInfo;
import de.marcely.bedwars.api.remote.RemoteAPI;
import de.marcely.bedwars.api.remote.RemoteArena;
import de.marcely.bedwars.api.remote.RemotePlayer;
import de.marcely.bedwars.api.remote.RemotePlayerAddResult.GeneralResult;
import de.marcely.bedwars.api.remote.RemotePlayerAddResult.PlayerResult;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.CommandSenderWrapper;
import de.marcely.bedwars.tools.LazyReference;
import java.util.Collection;
import java.util.Objects;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import lombok.Generated;
import de.marcely.bedwars.arena.Arena;
import de.marcely.bedwars.arena.picker.ArenaPickerParser;
import de.marcely.bedwars.message.Message;
import de.marcely.bedwars.message.Messages;

public final class JoinManager {
   public void joinByQuery(CommandSenderWrapper var1, String var2, AddPlayerCause var3) {
      JoinManager.JoinTarget var4;
      if (var2.startsWith("%") && var2.endsWith("%")) {
         ArenaPicker var6 = new ArenaPickerParser().tryParse(var2);
         if (var6 == null) {
            Messages.sendArenaNotFound(var1, var2);
            return;
         }

         var4 = JoinManager.JoinTarget.fromPicker(var6);
      } else {
         RemoteArena var5 = RemoteAPI.get().getArenaByExactName(var2);
         if (var5 == null) {
            Messages.sendArenaNotFound(var1, var2);
            return;
         }

         var4 = JoinManager.JoinTarget.fromArena(var5);
      }

      this.joinTarget(var1, var3, var4);
   }

   public void joinByCondition(CommandSenderWrapper var1, ArenaConditionGroup var2, AddPlayerCause var3) {
      this.joinTarget(var1, var3, JoinManager.JoinTarget.fromPicker(new ArenaPicker(ArenaSelectorType.BEST.getInstance(), var2)));
   }

   private void joinTarget(CommandSenderWrapper var1, AddPlayerCause var2, JoinManager.JoinTarget var3) {
      Supplier var4 = LazyReference.of(() -> RemoteAPI.get().getArenas());
      RemoteArena var5;
      if (var3.mode == 0) {
         var5 = var3.arena;
      } else {
         if (var3.mode != 1) {
            throw new IllegalStateException();
         }

         var5 = var3.picker.processRemote((Collection)var4.get());
         if (var5 == null) {
            Messages.sendArenaNotFound(var1, var3.serializedPickerSupplier.get(), true);
            return;
         }
      }

      Runnable var6 = () -> this.executeJoin(var1, var5, var3, var2, null);
      if (!Registry.PARTIES_HOOK.isEmpty() && var5.getStatus() == ArenaStatus.LOBBY) {
         PartiesHook var7 = (PartiesHook)Registry.PARTIES_HOOK.getKeys().iterator().next();
         var7.getMember(
            var1.getUniqueId(),
            var6x -> {
               if (var6x.isPresent() && ((Member)var6x.get()).isLeader()) {
                  ArenaPicker var7x;
                  if (var3.mode == 0) {
                     ArenaConditionVariableValueString var8 = new ArenaConditionVariableValueString(var3.arena.getDisplayName());
                     var7x = new ArenaPicker(
                        ArenaSelectorType.BEST.getInstance(),
                        ArenaConditionGroup.or(
                           new ArenaCondition[]{
                              new ArenaConditionComparative(ArenaConditionVariableType.NAME.getInstance(), ArenaConditionComparisonOperator.SIMILAR, var8),
                              new ArenaConditionComparative(
                                 ArenaConditionVariableType.DISPLAY_NAME.getInstance(), ArenaConditionComparisonOperator.SIMILAR, var8
                              )
                           }
                        )
                     );
                  } else {
                     var7x = var3.picker;
                  }

                  Collection var13 = ((Member)var6x.get())
                     .getParty()
                     .getMembers(true)
                     .stream()
                     .map(var0 -> RemoteAPI.get().getOnlinePlayer(var0.getUniqueId()))
                     .filter(Objects::nonNull)
                     .collect(Collectors.toList());
                  var7x = var7x.asSlotsComparator(var13.size());
                  RemoteArena var9 = null;
                  if (var3.mode == 0 && var7x.getCondition().check(var3.arena)) {
                     var9 = var3.arena;
                  }

                  if (var9 == null) {
                     var9 = var3.picker.processRemote((Collection)var4.get());
                  }

                  if (var9 == null) {
                     Message.of(Messages.NoArenaForParty).send(var1);
                  } else {
                     RemoteArena var10 = var9;
                     JoinManager.JoinTarget var11 = JoinManager.JoinTarget.fromPicker(var7x);
                     Service.synchronizer.runOnMainThread(() -> this.executeJoin(var1, var10, var11, var2, var13));
                  }
               } else {
                  Service.synchronizer.runOnMainThread(var6);
               }
            }
         );
      } else {
         var6.run();
      }
   }

   public void joinArena(CommandSenderWrapper var1, RemoteArena var2, AddPlayerCause var3) {
      this.executeJoin(var1, var2, null, var3, null);
   }

   private void executeJoin(CommandSenderWrapper var1, RemoteArena var2, JoinManager.JoinTarget var3, AddPlayerCause var4, @Nullable Collection<RemotePlayer> var5) {
      if ((!var1.isBukkitPlayer() || Service.arenasContainer.getArenaByPlayer(var1.getBukkitPlayer()) == null) && (!var1.isRemotePlayer() || !var1.getRemotePlayer().isPlaying())) {
         if (var1.isBukkitPlayer() && var2.isLocal()) {
            String var8 = ((Arena)var2.getLocal().getNative()).tryJoinOrRejoin(var1.getBukkitPlayer(), var4);
            if (var8 != null) {
               var1.sendMessage(var8);
            }
         } else {
            AddRemotePlayerInfo var6 = new AddRemotePlayerInfo();
            RemotePlayer var7 = var1.getRemotePlayer();
            if (var7 == null) {
               var7 = RemoteAPI.get().getOnlinePlayer(var1.getBukkitPlayer());
            }

            if (var7 == null) {
               return;
            }

            if (var3.serializedPickerSupplier != null) {
               var6.setFallbackArenaPicker(var3.serializedPickerSupplier.get());
            }

            var6.setCause(var4);
            if (var3.picker == null || !var3.picker.getCondition().isRequiringStatus(ArenaStatus.LOBBY)) {
               var6.setSpectatorFallback(true);
            }

            if (var5 != null) {
               var6.addPlayers(var5);
               var6.setAutoAssignTeam(true);
            } else {
               var6.addPlayers(new RemotePlayer[]{var7});
            }

            var2.addPlayer(var6, var3x -> {
               GeneralResult var4x = var3x.getGeneralResult();
               if (var4x != GeneralResult.SUCCESS) {
                  PlayerResult var5x = var3x.getPlayerResult(var1.getUniqueId());
                  if (var5x == PlayerResult.HAS_ISSUE) {
                     AddPlayerIssue var8x = var3x.getPlayerIssue(var1.getUniqueId());
                     Message var7x = (Message)var8x.getHintMessage(var2);
                     if (var7x != null) {
                        if (var8x == AddPlayerIssue.FULL && var5 != null) {
                           Message.of(Messages.NoArenaForParty).send(var1);
                        } else {
                           var7x.send(var1);
                        }
                     }
                  } else {
                     if (var5x == PlayerResult.ALREADY_MOVING) {
                        Message.of(Messages.Try_Again_Shortly).send(var1);
                     }

                     if (var4x == GeneralResult.ARENA_NOT_LOBBY) {
                        ArenaStatus var6x = var2.getStatus();
                        if (var6x != ArenaStatus.END_LOBBY && var6x != ArenaStatus.RESETTING) {
                           Message.of(Messages.JoinMessage_stopped).withPlaceholder("arena", var2.getDisplayName()).send(var1);
                        } else {
                           Message.of(Messages.JoinMessage_reseting).withPlaceholder("arena", var2.getDisplayName()).send(var1);
                        }
                     } else {
                        Message.of(Messages.Join_Fail).withPlaceholder("reason", "[" + var4x.name() + ", " + var5x.name() + "]").send(var1);
                     }
                  }
               }
            });
         }
      } else {
         Message.of(Messages.AlreadyInside_Arena).send(var1);
      }
   }

   public static final class JoinTarget {
      public static final byte MODE_ARENA = 0;
      public static final byte MODE_PICKER = 1;
      public final byte mode;
      public final RemoteArena arena;
      public final ArenaPicker picker;
      public final Supplier<String> serializedPickerSupplier;

      public static JoinManager.JoinTarget fromArena(RemoteArena var0) {
         return new JoinManager.JoinTarget((byte)0, var0, null, null);
      }

      public static JoinManager.JoinTarget fromPicker(ArenaPicker var0) {
         return new JoinManager.JoinTarget((byte)1, null, var0, LazyReference.of(var0::serialize));
      }

      @Generated
      public JoinTarget(byte var1, RemoteArena var2, ArenaPicker var3, Supplier<String> var4) {
         this.mode = var1;
         this.arena = var2;
         this.picker = var3;
         this.serializedPickerSupplier = var4;
      }
   }
}
