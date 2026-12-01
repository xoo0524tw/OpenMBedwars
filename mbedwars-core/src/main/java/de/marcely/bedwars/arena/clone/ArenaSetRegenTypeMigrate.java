package de.marcely.bedwars.arena.clone;

import de.marcely.bedwars.api.arena.ArenaStatus;
import de.marcely.bedwars.api.arena.RegenerationType;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.CommandSenderWrapper;
import de.marcely.bedwars.tools.location.XYZ;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;
import org.bukkit.World;
import de.marcely.bedwars.arena.regen.world.CustomWorldFormat;
import de.marcely.bedwars.command.BaseCommandHandlerWrappedSender;
import de.marcely.bedwars.core.Service;
import de.marcely.bedwars.message.Message;
import de.marcely.bedwars.message.Messages;
import de.marcely.bedwars.arena.Arena;

public final class ArenaSetRegenTypeMigrate extends BaseCommandHandlerWrappedSender {
   public void onFire(CommandSenderWrapper var1, String var2, String[] var3) {
      if (var3.length <= 1) {
         Message.of(Messages.Usage).withPlaceholder("usage", var2).send(var1);
      } else {
         this.resolveLocalOrForwardArena(
            var1,
            var3,
            0,
            var2x -> {
               if (var2x.getCloneInfo().isClone()) {
                  Message.of(Messages.ErrorAction_ArenaCloned).send(var1);
               } else if (!var2x.getRegenerationType().isNormal()) {
                  Message.of(Messages.ArenaType_NotSupported).withPlaceholder("type", var2x.getRegenerationType().name()).withPlaceholder("name", var2x.getName()).send(var1);
               } else if (var2x.getStatus() != ArenaStatus.STOPPED) {
                  Message.of(Messages.Arena_HasToBeStopped).withPlaceholder("arena", var2x.getName()).withPlaceholder("command", "/bw arena setenabled " + var2x.getName() + " false").send(var1);
               } else if (var2x.isSavingBlocks()) {
                  Message.of(Messages.ArenaProblem_SavingBlocks).send(var1);
               } else {
                  RegenerationType var3x = var2x.getRegenerationType();
                  RegenerationType var4 = RegenerationType.fromId(var3[1]);
                  if (var4 != null && var4.isNormal() && var4 != var3x) {
                     var2x.setRegenerationType(var4);
                     var2x.setWorld((World)null);
                     var2x.setCustomWorldFormat((CustomWorldFormat)null);
                     var2x.setRegionCorners(new XYZ(), new XYZ());
                     var2x.save();
                     Message.of(Messages.ArenaConvert_Done).withPlaceholder("prev", var3x.getId()).withPlaceholder("new", var4.getId()).withPlaceholder("arena", var2x.getName()).send(var1);
                  } else {
                     Message.of(Messages.ArenaConvert_OnlySpecifcTypes)
                        .withPlaceholder("arena", var2x.getName())
                        .withPlaceholder(
                           "types",
                           Arrays.stream(RegenerationType.values())
                              .filter(var1xx -> var1xx.isNormal() && var1xx != var3x)
                              .map(var0x -> var0x.getId())
                              .collect(Collectors.joining(", "))
                        )
                        .send(var1);
                  }
               }
            }
         );
      }
   }

   @Nullable
   public List<String> onAutocomplete(CommandSenderWrapper var1, String[] var2) {
      if (var2.length == 0) {
         return this.completeArenas();
      } else if (var2.length == 1) {
         return this.completeArenas(var2[0]);
      } else if (var2.length == 2) {
         Arena var3 = Service.arenasContainer.resolveLocalArena(var2[0]);
         return this.completeOptions(
            var2[1],
            Arrays.stream(RegenerationType.values())
               .filter(var1x -> var1x.isNormal() && (var3 == null || var3.getRegenerationType() != var1x))
               .map(var0 -> var0.getId())
               .toArray(String[]::new)
         );
      } else {
         return Collections.emptyList();
      }
   }
}
