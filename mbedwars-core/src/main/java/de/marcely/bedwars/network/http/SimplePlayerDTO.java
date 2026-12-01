package de.marcely.bedwars.network.http;

import de.marcely.bedwars.api.arena.QuitPlayerMemory;
import de.marcely.bedwars.api.arena.Team;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.Either;
import java.time.Duration;
import java.util.UUID;
import lombok.Generated;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import de.marcely.bedwars.arena.Arena;
import de.marcely.bedwars.arena.stats.PlayerRecord;
import de.marcely.bedwars.compat.BukkitUtil;
import de.marcely.bedwars.core.Service;

public abstract class SimplePlayerDTO {
   public abstract String getRealName();

   public abstract String getDisplayName();

   public abstract UUID getUniqueId();

   public abstract Arena getArena();

   public abstract boolean isOnline();

   @Nullable
   public abstract Player asBukkit();

   @Nullable
   public abstract Team getTeam();

   public abstract Duration getPlayTime();

   public abstract boolean isPlaying();

   @Nullable
   public abstract PlayerRecord getPlayerRecord();

   @Nullable
   public static SimplePlayerDTO fromArena(Arena var0, UUID var1) {
      Player var2 = Bukkit.getPlayer(var1);
      if (var2 != null) {
         PlayerRecord var3 = var0.getPlayersHandler().getRecord(var2);
         if (var3 != null) {
            return new SimplePlayerDTO.OnlinePlayerDTO(var3);
         }
      }

      QuitPlayerMemory var4 = (QuitPlayerMemory)var0.getQuitPlayerMemories().get(var1);
      return var4 != null ? new SimplePlayerDTO.QuitMemoryPlayerDTO(var4, var0) : null;
   }

   @Nullable
   public static SimplePlayerDTO fromArena(Arena var0, Player var1) {
      PlayerRecord var2 = var0.getPlayersHandler().getRecord(var1);
      if (var2 != null) {
         return new SimplePlayerDTO.OnlinePlayerDTO(var2);
      }

      QuitPlayerMemory var3 = (QuitPlayerMemory)var0.getQuitPlayerMemories().get(var1.getUniqueId());
      return var3 != null ? new SimplePlayerDTO.QuitMemoryPlayerDTO(var3, var0) : null;
   }

   @Nullable
   public static SimplePlayerDTO fromArena(Arena var0, Either<Player, UUID> var1) {
      return var1.hasLeft() ? fromArena(var0, (Player)var1.left()) : fromArena(var0, (UUID)var1.right());
   }

   @Nullable
   public static SimplePlayerDTO fromEither(Either<Player, UUID> var0) {
      UUID var1;
      if (var0.hasLeft()) {
         PlayerRecord var2 = Service.arenasContainer.getPlayerRecord((Player)var0.left());
         if (var2 != null) {
            return new SimplePlayerDTO.OnlinePlayerDTO(var2);
         }

         var1 = ((Player)var0.left()).getUniqueId();
      } else {
         var1 = (UUID)var0.right();
      }

      for (Arena var3 : Service.arenasContainer.getActiveArenas()) {
         QuitPlayerMemory var4 = (QuitPlayerMemory)var3.getQuitPlayerMemories().get(var1);
         if (var4 != null) {
            return new SimplePlayerDTO.QuitMemoryPlayerDTO(var4, var3);
         }
      }

      return null;
   }

   public static SimplePlayerDTO fromRecord(PlayerRecord var0) {
      return new SimplePlayerDTO.OnlinePlayerDTO(var0);
   }

   public static SimplePlayerDTO fromQuitMemory(QuitPlayerMemory var0, Arena var1) {
      return new SimplePlayerDTO.QuitMemoryPlayerDTO(var0, var1);
   }

   public static final class OnlinePlayerDTO extends SimplePlayerDTO {
      private final PlayerRecord playerRecord;

      @Override
      public String getRealName() {
         return BukkitUtil.getRealName(this.playerRecord.getPlayer());
      }

      @Override
      public String getDisplayName() {
         return BukkitUtil.getPlayerDisplayName(this.playerRecord.getPlayer());
      }

      @Override
      public UUID getUniqueId() {
         return this.playerRecord.getPlayer().getUniqueId();
      }

      @Override
      public Arena getArena() {
         return this.playerRecord.getArena();
      }

      @Override
      public boolean isOnline() {
         return true;
      }

      @Nullable
      @Override
      public Player asBukkit() {
         return this.playerRecord.getPlayer();
      }

      @Override
      public Team getTeam() {
         return this.playerRecord.getTeam();
      }

      @Override
      public Duration getPlayTime() {
         return this.playerRecord.getPlayTime();
      }

      @Override
      public boolean isPlaying() {
         return true;
      }

      @Generated
      public OnlinePlayerDTO(PlayerRecord var1) {
         this.playerRecord = var1;
      }

      @Generated
      @Override
      public PlayerRecord getPlayerRecord() {
         return this.playerRecord;
      }
   }

   public static final class QuitMemoryPlayerDTO extends SimplePlayerDTO {
      private final QuitPlayerMemory quitMemory;
      private final Arena arena;
      private Player player;
      private boolean playerResolved;

      @Override
      public String getRealName() {
         return this.quitMemory.getUsername();
      }

      @Override
      public String getDisplayName() {
         return this.quitMemory.getUsername();
      }

      @Override
      public UUID getUniqueId() {
         return this.quitMemory.getUniqueId();
      }

      @Override
      public boolean isOnline() {
         return this.asBukkit() != null;
      }

      @Nullable
      @Override
      public Player asBukkit() {
         if (this.playerResolved) {
            return this.player;
         }

         this.playerResolved = true;
         return this.player = Bukkit.getPlayer(this.getUniqueId());
      }

      @Nullable
      @Override
      public Team getTeam() {
         return this.quitMemory.getTeam();
      }

      @Override
      public Duration getPlayTime() {
         return this.quitMemory.getPlayTime();
      }

      @Override
      public boolean isPlaying() {
         return false;
      }

      @Nullable
      @Override
      public PlayerRecord getPlayerRecord() {
         return null;
      }

      @Generated
      public QuitMemoryPlayerDTO(QuitPlayerMemory var1, Arena var2) {
         this.quitMemory = var1;
         this.arena = var2;
      }

      @Generated
      @Override
      public Arena getArena() {
         return this.arena;
      }
   }
}
