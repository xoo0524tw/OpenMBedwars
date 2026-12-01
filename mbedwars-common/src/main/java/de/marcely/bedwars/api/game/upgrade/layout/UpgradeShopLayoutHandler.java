package de.marcely.bedwars.api.game.upgrade.layout;

import de.marcely.bedwars.api.arena.Arena;
import de.marcely.bedwars.api.game.upgrade.Upgrade;
import de.marcely.bedwars.api.game.upgrade.UpgradeLevel;
import de.marcely.bedwars.api.game.upgrade.UpgradeState;
import de.marcely.bedwars.api.game.upgrade.Upgrade.State;
import de.marcely.bedwars.api.player.PlayerProperties;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.gui.GUI;
import de.marcely.bedwars.tools.gui.GUIItem;
import java.util.List;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;

public interface UpgradeShopLayoutHandler {
   GUI build(UpgradeShopLayoutHandler.OpenEvent var1);

   default void readConfigProperties(ConfigurationSection var1) {
   }

   default void writeConfigProperties(ConfigurationSection var1) {
   }

   interface OpenEvent {
      UpgradeShopLayout getLayout();

      Player getPlayer();

      @Nullable
      Arena getArena();

      PlayerProperties getPlayerProperties();

      String getDefaultGUITitle();

      List<UpgradeLevel> getUpgradeLevels();

      UpgradeState getUpgradeState();

      Object getData();

      <T> T getData(T var1);

      void refresh();

      void refresh(Object var1);

      State getUpgradeState(Upgrade var1);

      GUIItem build(UpgradeLevel var1);

      GUIItem build(UpgradeLevel var1, Object var2);

      List<GUIItem> buildTrapsQueue();
   }
}
