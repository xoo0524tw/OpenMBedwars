package de.marcely.bedwars.achievements;

import de.marcely.bedwars.api.player.DefaultPlayerAchievement;
import de.marcely.bedwars.api.player.PlayerAchievement;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;

@Deprecated
public enum Achievement {
   RageQuit("Default_Leave_Ingame"),
   WinRound("Default_Win_Round"),
   LoseRound("Default_LoseRounds"),
   @Deprecated
   Unlucky("Default_Unlucky"),
   OPBow("Default_OPBow"),
   useRescuePlatform("Default_Use_RescuePlatform"),
   useEnderpearl("Default_Use_EnderPearl"),
   useMinishop("Default_Use_MiniShop"),
   killWithBow(" Default_Kill_WBow"),
   winRoundIn3Minutes("Default_WinInTime"),
   killEnemyWithHalfHeart("Default_Kill_WHalfHeart"),
   win100Rounds("Default_Win_AmountRounds"),
   useBridge("Default_Use_Bridge"),
   useGuardDog("Default_Use_GD"),
   effectMagnetShoes("Default_Use_MagnetShoes"),
   useTeleporter("Default_Use_Teleporter"),
   useTNTSheep("Default_Use_TNTSheep"),
   useTracker("Default_Use_Tracker"),
   placeTrap("Default_Trap_Place"),
   runOverTrap("Default_Trap_Interact"),
   rankingInTop3("Default_Rank_InTop3"),
   goodKD("Default_Stats_GoodKD"),
   highPlayTime("Default_Stats_HighPlaytIME"),
   writeGGAtEnd("Default_WriteGG_End"),
   winWithoutBed("Default_Win_WithoutBed"),
   die10SecsAfterBedDestruction("Default_Die_SecsAfterBedDestroyed"),
   optainEveryAchievement("Default_WinEveryAchievement"),
   useFireball("Default_Use_Fireball");

   public final String id;

   Achievement(String var3) {
      this.id = var3;
   }

   public PlayerAchievement getModern() {
      switch (this) {
         case RageQuit:
            return DefaultPlayerAchievement.RAGE_QUIT;
         case WinRound:
            return DefaultPlayerAchievement.WIN_ROUND;
         case LoseRound:
            return DefaultPlayerAchievement.LOSE_ROUND;
         case Unlucky:
            return DefaultPlayerAchievement.OWN_BED_DESTROYED;
         case OPBow:
            return DefaultPlayerAchievement.OP_BOW;
         case useRescuePlatform:
            return DefaultPlayerAchievement.USE_RESCUE_PLATFORM;
         case useEnderpearl:
            return DefaultPlayerAchievement.USE_ENDERPEARL;
         case useMinishop:
            return DefaultPlayerAchievement.USE_MINISHOP;
         case killWithBow:
            return DefaultPlayerAchievement.KILL_WITH_BOW;
         case winRoundIn3Minutes:
            return DefaultPlayerAchievement.WIN_100_ROUNDS;
         case killEnemyWithHalfHeart:
            return DefaultPlayerAchievement.KILL_WITH_HALF_HEART;
         case win100Rounds:
            return DefaultPlayerAchievement.WIN_100_ROUNDS;
         case useBridge:
            return DefaultPlayerAchievement.USE_BRIDGE;
         case useGuardDog:
            return DefaultPlayerAchievement.USE_GUARD_DOG;
         case effectMagnetShoes:
            return DefaultPlayerAchievement.USE_MAGNET_SHOES;
         case useTeleporter:
            return DefaultPlayerAchievement.USE_TELEPORTER;
         case useTNTSheep:
            return DefaultPlayerAchievement.USE_TNT_SHEEP;
         case useTracker:
            return DefaultPlayerAchievement.USE_TRACKER;
         case placeTrap:
            return DefaultPlayerAchievement.PLACE_TRAP;
         case runOverTrap:
            return DefaultPlayerAchievement.WALK_OVER_TRAP;
         case rankingInTop3:
            return DefaultPlayerAchievement.RANKING_TOP_3;
         case goodKD:
            return DefaultPlayerAchievement.GOOD_KD;
         case highPlayTime:
            return DefaultPlayerAchievement.HIGH_PLAY_TIME;
         case writeGGAtEnd:
            return DefaultPlayerAchievement.WRITE_GG_IN_ENDLOBBY;
         case winWithoutBed:
            return DefaultPlayerAchievement.WIN_WITHOUT_BED;
         case die10SecsAfterBedDestruction:
            return DefaultPlayerAchievement.DIE_10_SECONDS_AFTER_BED_DESTRUCTION;
         case optainEveryAchievement:
            return DefaultPlayerAchievement.OBTAIN_EVERY_ACHIEVEMENT;
         case useFireball:
            return DefaultPlayerAchievement.USE_FIREBALL;
         default:
            return null;
      }
   }

   @Nullable
   public static Achievement fromId(String var0) {
      for (Achievement var4 : values()) {
         if (var4.id.equals(var0)) {
            return var4;
         }
      }

      return null;
   }
}
