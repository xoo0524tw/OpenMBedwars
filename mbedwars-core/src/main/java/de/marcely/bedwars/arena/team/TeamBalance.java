package de.marcely.bedwars.arena.team;

import de.marcely.bedwars.api.arena.Team;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import org.apache.commons.lang.mutable.MutableInt;
import org.bukkit.entity.Player;
import de.marcely.bedwars.arena.stats.PlayerRecord;
import de.marcely.bedwars.config.ConfigValue;
import de.marcely.bedwars.util.Util;
import de.marcely.bedwars.arena.Arena;

public final class TeamBalance {
   public static void assignRemainingPlayers(Arena var0) {
      if (ConfigValue.teambalance) {
         assignBalanced(var0);
      } else {
         assignUnbalanced(var0);
      }
   }

   private static void assignUnbalanced(Arena var0) {
      EnumMap<Team, MutableInt> var1 = new EnumMap<>(Team.class);

      for (Team var3 : var0.getTeamsHandler().getEnabledTeams()) {
         List var4 = var0.getPlayersHandler().getPlayersInTeam(var3);
         var1.put(var3, new MutableInt(var4.size()));
      }

      ArrayList<PlayerRecord> var5 = new ArrayList<>(var0.getPlayersHandler().getRecords());
      Collections.shuffle(var5);

      for (PlayerRecord var7 : var5) {
         if (var7.getTeam() == null && !assignToSmallestTeam(var0, var7, var1, false)) {
            assignToSmallestTeam(var0, var7, var1, true);
         }
      }
   }

   private static boolean assignToSmallestTeam(Arena var0, PlayerRecord var1, Map<Team, MutableInt> var2, boolean var3) {
      int var4 = var2.values().stream().filter(var1x -> var3 || var1x.intValue() >= 1).mapToInt(MutableInt::intValue).min().orElse(-1);
      if (var3 || var4 != -1 && var4 < var0.getPlayersPerTeam()) {
         List var5 = var2.entrySet()
            .stream()
            .filter(var1x -> ((MutableInt)var1x.getValue()).intValue() == var4)
            .map(Entry::getKey)
            .collect(Collectors.toList());
         Team var6 = (Team)Util.randomElement(var5);
         ((MutableInt)var2.get(var6)).increment();
         var1.setTeam(var6);
         return true;
      } else {
         return false;
      }
   }

   private static void assignBalanced(Arena var0) {
      Set<Team> var1 = var0.getTeamsHandler().getEnabledTeams();
      ArrayList<PlayerRecord> var2 = new ArrayList<>(var0.getPlayersHandler().getRecords());
      int var3 = var0.getPlayersPerTeam();
      Collections.shuffle(var2);
      EnumMap<Team, List<Player>> var4 = new EnumMap<>(Team.class);

      for (Team var6 : var1) {
         List<Player> var7 = var0.getPlayersHandler().getPlayersInTeam(var6);
         if (!var7.isEmpty()) {
            var4.put(var6, new ArrayList<>(var7));
         }
      }

      int[] var14 = IntStream.range(2, var1.size()).filter(var2x -> var2.size() % var2x == 0 && Math.ceil((double)var2.size() / var2x) <= var3).toArray();
      int var15;
      if (var14.length == 0) {
         var15 = (int)Math.max(Math.ceil((double)var2.size() / var3), Math.max(var4.size(), 2));
      } else {
         var15 = var14[var14.length - 1];
         if (var14.length >= 2) {
            for (int var10 : var14) {
               if (var10 >= var4.size()) {
                  var15 = var10;
                  break;
               }
            }
         }
      }

      if (var4.size() < var15) {
         List<Team> var17 = var0.getTeamsHandler().getEnabledTeams().stream().filter(var1x -> !var4.containsKey(var1x)).collect(Collectors.toList());
         Collections.shuffle(var17);
         int var19 = var15 - var4.size();

         for (int var22 = 0; var22 < var19; var22++) {
            var4.put(var17.get(var22), new ArrayList<>(var0.getPlayersPerTeam()));
         }
      }

      int var18 = (int)Math.ceil((double)var2.size() / var4.size());

      for (Entry<Team, List<Player>> var23 : var4.entrySet()) {
         for (int var25 = var18; var25 < var23.getValue().size(); var25++) {
            Player var11 = var23.getValue().remove(ThreadLocalRandom.current().nextInt(var23.getValue().size()));
            Entry<Team, List<Player>> var12 = var4.entrySet().stream().min(Comparator.comparingInt(var0x -> var0x.getValue().size())).get();
            var12.getValue().add(var11);
            var0.getPlayersHandler().getRecord(var11).setTeam(var12.getKey());
         }
      }

      for (PlayerRecord var24 : var2) {
         if (var24.getTeam() == null) {
            Player var26 = var24.getPlayer();
            int var27 = var4.values().stream().mapToInt(List::size).min().getAsInt();
            List<Entry<Team, List<Player>>> var28 = var4.entrySet().stream().filter(var1x -> var1x.getValue().size() == var27).collect(Collectors.toList());
            Entry<Team, List<Player>> var13 = Util.randomElement(var28);
            var13.getValue().add(var26);
            var0.getPlayersHandler().getRecord(var26).setTeam(var13.getKey());
         }
      }
   }
}
