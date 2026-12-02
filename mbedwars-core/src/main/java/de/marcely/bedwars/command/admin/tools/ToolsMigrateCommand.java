package de.marcely.bedwars.command.admin.tools;

import de.marcely.bedwars.api.BedwarsAPI;
import de.marcely.bedwars.api.MigrationProcess;
import de.marcely.bedwars.api.MigrationProcess.Callback;
import de.marcely.bedwars.api.MigrationProcess.Origin;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import java.time.Duration;
import java.util.Collections;
import java.util.List;
import org.bukkit.command.CommandSender;
import de.marcely.bedwars.command.BaseCommandHandler;
import de.marcely.bedwars.message.Message;
import de.marcely.bedwars.message.Messages;
import de.marcely.bedwars.util.Util;

public final class ToolsMigrateCommand extends BaseCommandHandler {
   private final Origin origin;

   public ToolsMigrateCommand(Origin var1) {
      this.origin = var1;
   }

   public void onFire(final CommandSender var1, String var2, String[] var3) {
      final String var4 = this.origin.name().toLowerCase();
      if (Util.ACTIVE_MIGRATIONS.stream().anyMatch(var1x -> var1x.getOrigin() == this.origin)) {
         Message.of(Messages.Migration_Failure_AlreadyRunning).send(var1);
      } else {
         Message.of(Messages.Migration_Start).withPlaceholder("origin", var4).send(var1);
         MigrationProcess var5 = BedwarsAPI.prepareMigrationProcess(this.origin);
         var5.addCallback(new Callback() {
            public void onSuccess(Duration var1x) {
               Message.of(Messages.Migration_Success).withPlaceholder("origin", var4).withPlaceholder("time", Math.ceil(var1x.toMillis() / 1000.0) + "s").send(var1);
            }

            public void onFail(Duration var1x, String var2x) {
               Message.of(Messages.Migration_Failure).withPlaceholder("origin", var4).withPlaceholder("time", var1x.toMillis() / 1000.0 + "s").withPlaceholder("error", var2x).send(var1);
            }
         });
         var5.run();
      }
   }

   @Nullable
   public List<String> onAutocomplete(CommandSender var1, String[] var2) {
      return Collections.emptyList();
   }
}
