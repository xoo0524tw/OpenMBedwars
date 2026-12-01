package de.marcely.bedwars.storage.sql;

import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import java.io.IOException;
import java.io.InputStream;
import de.marcely.bedwars.MBedwars;
import de.marcely.bedwars.util.io.IOUtil;

public enum SQLQuery {
   OPTIMIZE,
   SQLITE_INDEXING_CREATE,
   SQLITE_INDEXING_FETCH_LEADERBOARD,
   SQLITE_INDEXING_FETCH_RANK,
   PLAYER_STATS_CREATE_SHARED,
   PLAYER_STATS_CREATE_LEGACY,
   PLAYER_STATS_CREATE_MODERN,
   PLAYER_STATS_GET_BY_UUID,
   PLAYER_STATS_GET_BY_NAME,
   PLAYER_STATS_FETCH_LEADERBOARD,
   PLAYER_STATS_FETCH_LEADERBOARD_POSITION,
   PLAYER_ACHIEVEMENTS_CREATE,
   PLAYER_ACHIEVEMENTS_GET,
   PLAYER_PROPERTIES_CREATE,
   PLAYER_PROPERTIES_GET,
   PLAYER_LOCKS_CREATE,
   PLAYER_LOCKS_GET,
   PLAYER_LOCKS_SET,
   PLAYER_LOCKS_UNSET,
   PLAYER_LOCKS_UNSET_ALL,
   PLAYER_UUID_GET_BY_NAME,
   PLAYER_UUIDS_GET,
   PLAYER_UUIDS_COUNT,
   PLAYER_PURGE,
   PLAYER_ALL_PURGE,
   PLAYER_PURGE_STAT_SET,
   PLAYER_USERNAMES_MIGRATE;

   private String cachedQuery;

   public String get() {
      return this.format(null, true);
   }

   public String get(@Nullable String var1) {
      return this.format(var1, true);
   }

   public String format(@Nullable String var1, boolean var2) {
      if (this.cachedQuery != null) {
         try {
            return var1 != null ? this.cachedQuery.replace("{table}", var1) : this.cachedQuery;
         } finally {
            if (!var2) {
               this.cachedQuery = null;
            }
         }
      } else {
         try { if (false) throw (IOException)null;
            InputStream var3 = MBedwars.instance.getResource("sql_queries/" + this.name().toLowerCase() + ".sql");
            if (var3 == null) {
               throw new IllegalStateException("Failed to find internal file " + this.name().toLowerCase() + ".sql");
            }

            this.cachedQuery = new String(IOUtil.readNBytes(var3, -1, true));
         } catch (IOException var7) {
            var7.printStackTrace();
         }

         return this.format(var1, var2);
      }
   }
}
