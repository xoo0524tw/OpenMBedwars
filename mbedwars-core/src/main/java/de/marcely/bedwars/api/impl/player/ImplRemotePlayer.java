package de.marcely.bedwars.api.impl.player;

import de.marcely.bedwars.util.collection.WeakMetadataStore.Key;
import de.marcely.bedwars.api.remote.RemoteAPI;
import de.marcely.bedwars.api.remote.RemoteArena;
import de.marcely.bedwars.api.remote.RemotePlayer;
import de.marcely.bedwars.api.remote.RemoteServer;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.Validate;
import java.time.Instant;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;
import lombok.Generated;
import net.md_5.bungee.api.chat.BaseComponent;
import org.bukkit.entity.Player;
import de.marcely.bedwars.arena.Arena;
import de.marcely.bedwars.arena.spectator.Spectator;
import de.marcely.bedwars.compat.BukkitUtil;
import de.marcely.bedwars.core.Service;

public final class ImplRemotePlayer implements RemotePlayer {
   private final Player Ho;
   private final AtomicReference<Object> Hp = new AtomicReference<>();

   public ImplRemotePlayer(Player var1) {
      this.Ho = var1;
   }

   public UUID getUniqueId() {
      return this.Ho.getUniqueId();
   }

   public void sendMessage(String... var1) {
      this.Ho.sendMessage(var1);
   }

   public void sendMessage(BaseComponent... var1) {
      this.Ho.spigot().sendMessage(var1);
   }

   public RemoteServer getServer() {
      return RemoteAPI.get().getLocalServer();
   }

   public RemoteArena getArena() {
      Arena var1 = Service.arenasContainer.getArenaByPlayer(this.Ho);
      if (var1 != null) {
         return var1.getApiArena();
      }

      Spectator var2 = Service.spectatorsContainer.getSpectator(this.Ho);
      return var2 != null ? var2.getArena().asRemote() : null;
   }

   public boolean isPlaying() {
      return Service.arenasContainer.getArenaByPlayer(this.Ho) != null;
   }

   public boolean isSpectating() {
      return Service.spectatorsContainer.isSpectating(this.Ho);
   }

   public boolean isOnline() {
      return this.Ho.isOnline();
   }

   public boolean isLocal() {
      return true;
   }

   @Nullable
   public Player asBukkit() {
      return this.Ho;
   }

   public void connectTo(String var1) {
      Validate.notNull(var1, "server");
      Service.bungeecordManager.sendToServer(this, var1);
   }

   public void sendToHub() {
      RemoteAPI.get().sendToHub(this);
   }

   public Instant getLoginTime() {
      Instant var1 = (Instant)Service.weakMetadataStore.get(this.Ho, Key.LOGIN_TIME);
      return var1 != null ? var1 : Instant.ofEpochMilli(this.Ho.getLastPlayed());
   }

   @Generated
   @Override
   public boolean equals(Object var1) {
      if (var1 == this) {
         return true;
      }

      if (!(var1 instanceof ImplRemotePlayer)) {
         return false;
      }

      ImplRemotePlayer var2 = (ImplRemotePlayer)var1;
      Player var3 = this.getPlayer();
      Player var4 = var2.getPlayer();
      return var3 == null ? var4 == null : var3.equals(var4);
   }

   @Generated
   @Override
   public int hashCode() {
      byte var1 = 59;
      byte var2 = 1;
      Player var3 = this.getPlayer();
      return var2 * 59 + (var3 == null ? 43 : var3.hashCode());
   }

   @Generated
   public Player getPlayer() {
      return this.Ho;
   }

   @Generated
   public String getName() {
      Object var1 = this.Hp.get();
      if (var1 == null) {
         synchronized (this.Hp) {
            var1 = this.Hp.get();
            if (var1 == null) {
               String var3 = BukkitUtil.getRealName(this.Ho);
               var1 = var3 == null ? this.Hp : var3;
               this.Hp.set(var1);
            }
         }
      }

      return (String)(var1 == this.Hp ? null : var1);
   }
}
