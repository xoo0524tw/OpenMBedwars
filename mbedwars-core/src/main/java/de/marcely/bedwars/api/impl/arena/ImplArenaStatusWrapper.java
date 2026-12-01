package de.marcely.bedwars.api.impl.arena;

import de.marcely.bedwars.api.arena.ArenaStatus;
import de.marcely.bedwars.api.unsafe.ArenaStatusWrapper;
import java.lang.reflect.Field;
import org.bukkit.command.CommandSender;
import de.marcely.bedwars.message.Message;
import de.marcely.bedwars.message.Messages;

public final class ImplArenaStatusWrapper implements ArenaStatusWrapper {
   private final Messages Fj;

   public ImplArenaStatusWrapper(Messages var1) {
      this.Fj = var1;
   }

   public String getSignName(CommandSender var1) {
      return Message.of(this.Fj).done(var1);
   }

   public static void initDefaults() {
      registerWrapper("STOPPED", Messages.Sign_Stopped);
      registerWrapper("LOBBY", Messages.Sign_Lobby);
      registerWrapper("RUNNING", Messages.Sign_Running);
      registerWrapper("RESETTING", Messages.Sign_Reseting);
      registerWrapper("END_LOBBY", Messages.Sign_Reseting);
   }

   private static void registerWrapper(String var0, Messages var1) {
      try {
         Field var2 = ArenaStatus.class.getDeclaredField("wrapper");
         var2.setAccessible(true);
         var2.set(ArenaStatus.valueOf(var0), new ImplArenaStatusWrapper(var1));
      } catch (Exception var3) {
         var3.printStackTrace();
      }
   }
}
