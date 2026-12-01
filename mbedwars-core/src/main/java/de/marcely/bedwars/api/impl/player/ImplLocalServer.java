package de.marcely.bedwars.api.impl.player;

import de.marcely.bedwars.api.BedwarsAPI;
import de.marcely.bedwars.api.GameAPI;
import de.marcely.bedwars.api.remote.RemoteArena;
import de.marcely.bedwars.api.remote.RemotePlayer;
import de.marcely.bedwars.api.remote.RemoteServer;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.Validate;
import java.util.Collection;
import org.bukkit.Bukkit;
import de.marcely.bedwars.api.impl.ImplRemoteAPI;
import de.marcely.bedwars.compat.Version;
import de.marcely.bedwars.core.Service;

public final class ImplLocalServer implements RemoteServer {
   private final ImplRemoteAPI Hm;

   public ImplLocalServer(ImplRemoteAPI var1) {
      this.Hm = var1;
   }

   public Collection<? extends RemoteArena> getArenas() {
      return this.Hm.getArenas();
   }

   public boolean isLocal() {
      return true;
   }

   public boolean isOnline() {
      return true;
   }

   public String getBungeeChannelName() {
      return Service.bungeecordManager.getServerName();
   }

   public boolean isHub() {
      return true;
   }

   public int getMinecraftVersion() {
      return Version.getInfo().getMajorVersion();
   }

   public int getMinecraftPatchVersion() {
      return Version.getInfo().getPatchVersion();
   }

   public int getPlayersCount() {
      return Bukkit.getOnlinePlayers().size();
   }

   public Collection<? extends RemotePlayer> getPlayers() {
      return this.Hm.getOnlinePlayers();
   }

   public int getMaxPlayersCount() {
      return Bukkit.getMaxPlayers();
   }

   public int getAPIVersion() {
      return BedwarsAPI.getAPIVersion();
   }

   public String getPluginVersion() {
      return BedwarsAPI.getPlugin().getDescription().getVersion();
   }

   public void executeBedwarsCommand(RemotePlayer var1, String var2, String[] var3) {
      Validate.notNull(var1, "player");
      Validate.notNull(var2, "label");
      Validate.notNullDeep(var3, "args");
      if (var1.isOnline() && var1.getServer().isLocal()) {
         try {
            Service.baseCommandExecutor.onCommand(((ImplRemotePlayer)var1).getPlayer(), null, var2, var3);
         } catch (Exception var5) {
            var5.printStackTrace();
         }
      }
   }

   public void executeBedwarsCommandAsConsole(String var1, String[] var2) {
      Validate.notNull(var1, "label");
      Validate.notNullDeep(var2, "args");

      try {
         Service.baseCommandExecutor.onCommand(Bukkit.getConsoleSender(), null, var1, var2);
      } catch (Exception var4) {
         var4.printStackTrace();
      }
   }

   public void sendConsoleMessage(String... var1) {
      Validate.notNull(var1, "messages");
      Bukkit.getConsoleSender().sendMessage(var1);
   }

   public void sendCustomMessage(String var1, byte[] var2) {
      throw new IllegalStateException("You may not send a custom message to the local server");
   }

   @Nullable
   public RemoteArena getArenaByExactRealName(String var1) {
      return (RemoteArena)GameAPI.get().getArenaByExactName(var1);
   }
}
