package de.marcely.bedwars.api.impl.world;

import de.marcely.bedwars.api.command.SubCommand;
import de.marcely.bedwars.api.world.block.BlockType;
import de.marcely.bedwars.api.world.block.RankingSignBlock;
import de.marcely.bedwars.libraries.com.google.gson.JsonObject;
import lombok.Generated;
import org.bukkit.block.Block;
import org.bukkit.block.Sign;
import org.bukkit.entity.Player;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import de.marcely.bedwars.arena.stats.PlayerStats;
import de.marcely.bedwars.arena.stats.RankingCalculator;
import de.marcely.bedwars.config.ConfigValue;
import de.marcely.bedwars.core.Service;
import de.marcely.bedwars.hook.placeholder.PlaceholderReplacer;
import de.marcely.bedwars.hook.placeholder.stats.PlaceholderReplacerStats;
import de.marcely.bedwars.util.BlockUtil;

public final class ImplRankingSignBlock extends ImplSpecialBlock implements RankingSignBlock {
   private int place = 2;

   public ImplRankingSignBlock(ImplWorldStorage var1, int var2, short var3, int var4) {
      super(var1, var2, var3, var4);
   }

   public BlockType getType() {
      return BlockType.RANKING_SIGN;
   }

   public void setPlace(int var1) {
      this.place = Math.max(1, Math.min(10, var1));
   }

   public void update() {
      this.asBukkitAsync(this::updateSignBlock);
   }

   private void updateSignBlock(Block var1) {
      if (!BlockUtil.isSign(var1)) {
         this.remove();
      } else {
         Sign var2 = (Sign)var1.getState();
         PlayerStats var3 = RankingCalculator.TOP_STATS[this.place - 1];
         String var4 = RankingCalculator.TOP_NAMES[this.place - 1];
         if (var3 != null) {
            if (var4 == null) {
               var4 = "?";
            }

            for (int var5 = 1; var5 <= 4; var5++) {
               String var6 = PlaceholderReplacer.of(getLineTemplate(var5)).set("player", var4).set("rank", () -> "" + this.place).fallback(PlaceholderReplacerStats.createReplacer(var3)).done();
               var2.setLine(var5 - 1, var6);
            }
         } else {
            for (int var7 = 1; var7 <= 4; var7++) {
               String var8 = PlaceholderReplacer.of(getLineTemplate(var7)).set("player", "/").set("rank", () -> "" + this.place).fallback(PlaceholderReplacerStats.createReplacer(null)).done();
               var2.setLine(var7 - 1, var8);
            }
         }

         var2.update();
      }
   }

   public void onInteract(Player var1, PlayerInteractEvent var2) {
      if (var2.getAction() == Action.RIGHT_CLICK_BLOCK) {
         PlayerStats var3 = RankingCalculator.TOP_STATS[this.place - 1];
         String var4 = RankingCalculator.TOP_NAMES[this.place - 1];
         if (var3 != null) {
            SubCommand var5 = Service.baseCommandExecutor.getCommandsCollection().getCommand("stats");
            if (var5 != null && var4 != null) {
               var5.getHandler().onFire(var1, "/mbedwars stats [player]", new String[]{var4});
            }
         }
      }
   }

   @Override
   public void deserializeData(JsonObject var1) {
      this.setPlace(var1.get("place").getAsInt());
   }

   @Override
   public void serializeData(JsonObject var1) {
      var1.addProperty("place", this.place);
   }

   private static String getLineTemplate(int var0) {
      switch (var0) {
         case 1:
            return ConfigValue.statssign_line1;
         case 2:
            return ConfigValue.statssign_line2;
         case 3:
            return ConfigValue.statssign_line3;
         case 4:
            return ConfigValue.statssign_line4;
         default:
            return null;
      }
   }

   @Generated
   public int getPlace() {
      return this.place;
   }
}
