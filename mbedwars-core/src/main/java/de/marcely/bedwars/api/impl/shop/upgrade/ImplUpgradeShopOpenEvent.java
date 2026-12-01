package de.marcely.bedwars.api.impl.shop.upgrade;

import de.marcely.bedwars.api.arena.Arena;
import de.marcely.bedwars.api.arena.Team;
import de.marcely.bedwars.api.game.upgrade.UpgradeLevel;
import de.marcely.bedwars.api.game.upgrade.UpgradeState;
import de.marcely.bedwars.api.game.upgrade.layout.UpgradeShopLayout;
import de.marcely.bedwars.api.game.upgrade.layout.UpgradeShopLayoutHandler.OpenEvent;
import de.marcely.bedwars.api.player.PlayerProperties;
import java.util.List;
import lombok.Generated;
import org.bukkit.entity.Player;

public abstract class ImplUpgradeShopOpenEvent implements OpenEvent {
   private final UpgradeShopLayout layout;
   private final Player player;
   private final Arena arena;
   private final Team team;
   private final PlayerProperties playerProperties;
   private final List<UpgradeLevel> upgradeLevels;
   private final UpgradeState upgradeState;
   private final String defaultGUITitle;
   private final Object data;

   public <T> T getData(T var1) {
      return (T)(this.data != null ? this.data : var1);
   }

   @Generated
   public UpgradeShopLayout getLayout() {
      return this.layout;
   }

   @Generated
   public Player getPlayer() {
      return this.player;
   }

   @Generated
   public Arena getArena() {
      return this.arena;
   }

   @Generated
   public Team getTeam() {
      return this.team;
   }

   @Generated
   public PlayerProperties getPlayerProperties() {
      return this.playerProperties;
   }

   @Generated
   public List<UpgradeLevel> getUpgradeLevels() {
      return this.upgradeLevels;
   }

   @Generated
   public UpgradeState getUpgradeState() {
      return this.upgradeState;
   }

   @Generated
   public String getDefaultGUITitle() {
      return this.defaultGUITitle;
   }

   @Generated
   public Object getData() {
      return this.data;
   }

   @Generated
   public ImplUpgradeShopOpenEvent(
      UpgradeShopLayout var1, Player var2, Arena var3, Team var4, PlayerProperties var5, List<UpgradeLevel> var6, UpgradeState var7, String var8, Object var9
   ) {
      this.layout = var1;
      this.player = var2;
      this.arena = var3;
      this.team = var4;
      this.playerProperties = var5;
      this.upgradeLevels = var6;
      this.upgradeState = var7;
      this.defaultGUITitle = var8;
      this.data = var9;
   }
}
