package de.marcely.bedwars.api.impl.player;

import de.marcely.bedwars.api.player.PlayerAchievement;
import lombok.Generated;
import org.bukkit.command.CommandSender;
import org.bukkit.plugin.Plugin;
import de.marcely.bedwars.MBedwars;
import de.marcely.bedwars.core.Registry;
import de.marcely.bedwars.message.Message;
import de.marcely.bedwars.message.Messages;

public final class ImplDefaultPlayerAchievement implements PlayerAchievement {
   private final String Hi;
   private final Messages Hj;
   private final Messages Hk;
   private boolean Hl = true;

   public ImplDefaultPlayerAchievement(String var1, Messages var2, Messages var3) {
      this.Hi = var1;
      this.Hj = var2;
      this.Hk = var3;
   }

   public String getId() {
      return this.Hi;
   }

   public Plugin getPlugin() {
      return MBedwars.instance;
   }

   public String getName(CommandSender var1) {
      return Message.of(this.Hj).done(var1);
   }

   public String getDescription(CommandSender var1) {
      return Message.of(this.Hk).done(var1);
   }

   public static void initDefaults() {
      registerAchievement("rage_quit", Messages.Achievements_name_rageQuit, Messages.Achievements_text_rageQuit);
      registerAchievement("win_round", Messages.Achievements_name_winRound, Messages.Achievements_text_winRound);
      registerAchievement("lose_round", Messages.Achievements_name_loseRound, Messages.Achievements_text_loseRound);
      registerAchievement("own_bed_destroyed", Messages.Achievements_name_ownBedDestroyed, Messages.Achievements_text_ownBedDestroyed);
      registerAchievement("op_bow", Messages.Achievements_name_bestBow, Messages.Achievements_text_bestBow);
      registerAchievement("use_rescue_platform", Messages.Achievements_name_useRescuePlatform, Messages.Achievements_text_useRescuePlatform);
      registerAchievement("use_enderpearl", Messages.Achievements_name_useEndepearl, Messages.Achievements_text_useEndepearl);
      registerAchievement("use_minishop", Messages.Achievements_name_useMinishop, Messages.Achievements_text_useMinishop);
      registerAchievement("use_fireball", Messages.Achievements_name_useFireball, Messages.Achievements_text_useFireball);
      registerAchievement("use_invis_potion", Messages.Achievements_name_useInvisPotion, Messages.Achievements_text_useInvisPotion);
      registerAchievement("use_guarddog", Messages.Achievements_name_useGuardDog, Messages.Achievements_text_useGuardDog);
      registerAchievement("kill_with_bow", Messages.Achievements_name_killSomeoneWithBow, Messages.Achievements_text_killSomeoneWithBow);
      registerAchievement("win_within_time", Messages.Achievements_name_winIn3Minutes, Messages.Achievements_text_winIn3Minutes);
      registerAchievement("kill_with_half_heart", Messages.Achievements_name_killSomeoneWithHalfAHeart, Messages.Achievements_text_killSomeoneWithHalfAHeart);
      registerAchievement("win_100_rounds", Messages.Achievements_name_win100Rounds, Messages.Achievements_text_win100Rounds);
      registerAchievement("use_bridge", Messages.Achievements_name_useBridge, Messages.Achievements_text_useBridge);
      registerAchievement("use_magnet_shoes", Messages.Achievements_name_effectMagnetShoes, Messages.Achievements_text_effectMagnetShoes);
      registerAchievement("use_teleporter", Messages.Achievements_name_useTeleporter, Messages.Achievements_text_useTeleporter);
      registerAchievement("use_tntsheep", Messages.Achievements_name_useTNTSheep, Messages.Achievements_text_useTNTSheep);
      registerAchievement("use_tracker", Messages.Achievements_name_useTracker, Messages.Achievements_text_useTracker);
      registerAchievement("place_trap", Messages.Achievements_name_placeTrap, Messages.Achievements_text_placeTrap);
      registerAchievement("walk_over_trap", Messages.Achievements_name_runOverTrap, Messages.Achievements_text_runOverTrap);
      registerAchievement("spend_200_resources", Messages.Achievements_name_spend200Resources, Messages.Achievements_text_spend200Resources);
      registerAchievement("ranking_top_3", Messages.Achievements_name_rankingInTop3, Messages.Achievements_text_rankingInTop3);
      registerAchievement("good_kd", Messages.Achievements_name_goodKD, Messages.Achievements_text_goodKD);
      registerAchievement("high_play_time", Messages.Achievements_name_highPlayTime, Messages.Achievements_text_highPlayTime);
      registerAchievement("write_gg_endlobby", Messages.Achievements_name_writeGGAtEnd, Messages.Achievements_text_writeGGAtEnd);
      registerAchievement("win_without_bed", Messages.Achievements_name_winWithoutBed, Messages.Achievements_text_winWithoutBed);
      registerAchievement("die_10secs_bed_destructed", Messages.Achievements_name_die10SecsAfterBedDestruction, Messages.Achievements_text_die10SecsAfterBedDestruction);
      registerAchievement("obtain_every_achievement", Messages.Achievements_name_optainEveryAchievement, Messages.Achievements_text_optainEveryAchievement);
   }

   private static void registerAchievement(String var0, Messages var1, Messages var2) {
      var0 = "bedwars:" + var0;
      Registry.PLAYER_ACHIEVEMENT.put(var0, new ImplDefaultPlayerAchievement(var0, var1, var2));
   }

   @Generated
   public boolean isEnabled() {
      return this.Hl;
   }

   @Generated
   public void setEnabled(boolean var1) {
      this.Hl = var1;
   }
}
