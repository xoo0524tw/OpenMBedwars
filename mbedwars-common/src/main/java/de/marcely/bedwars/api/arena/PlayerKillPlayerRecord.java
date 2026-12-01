package de.marcely.bedwars.api.arena;

import java.time.Instant;
import java.util.UUID;

public final class PlayerKillPlayerRecord {
   private final UUID killedPlayer;
   private final Team killedTeam;
   private final Instant time;

   public PlayerKillPlayerRecord(UUID var1, Team var2, Instant var3) {
      this.killedPlayer = var1;
      this.killedTeam = var2;
      this.time = var3;
   }

   public UUID getKilledPlayer() {
      return this.killedPlayer;
   }

   public Team getKilledTeam() {
      return this.killedTeam;
   }

   public Instant getTime() {
      return this.time;
   }
}
