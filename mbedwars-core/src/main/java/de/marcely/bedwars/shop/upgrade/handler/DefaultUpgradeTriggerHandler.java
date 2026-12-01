package de.marcely.bedwars.shop.upgrade.handler;

import de.marcely.bedwars.api.GameAPI;
import de.marcely.bedwars.api.game.upgrade.UpgradeTriggerHandler;
import de.marcely.bedwars.api.game.upgrade.UpgradeTriggerHandlerType;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import org.bukkit.command.CommandSender;
import de.marcely.bedwars.MBedwars;
import de.marcely.bedwars.message.Message;
import de.marcely.bedwars.message.Messages;
import de.marcely.bedwars.util.StringUtil;
import de.marcely.bedwars.shop.upgrade.trap.AlarmTrapHandler;
import de.marcely.bedwars.shop.upgrade.trap.CounterOffensiveTrapHandler;
import de.marcely.bedwars.shop.upgrade.trap.MiningFatigueTrapHandler;
import de.marcely.bedwars.shop.upgrade.trap.RegularTrapHandler;

public abstract class DefaultUpgradeTriggerHandler extends UpgradeTriggerHandler {
   private final UpgradeTriggerHandlerType type;
   private final Messages nameMessage;
   private final Messages descriptionMessage;

   public DefaultUpgradeTriggerHandler(UpgradeTriggerHandlerType var1, Messages var2, Messages var3, boolean var4) {
      super(var1.getId(), var4, MBedwars.instance);
      this.type = var1;
      this.nameMessage = var2;
      this.descriptionMessage = var3;
   }

   @Override
   public UpgradeTriggerHandlerType getType() {
      return this.type;
   }

   @Override
   public String getName(CommandSender var1) {
      return Message.of(this.nameMessage).done(var1, false);
   }

   @Override
   public List<String> getDescriptionLines(CommandSender var1) {
      String var2 = Message.of(this.descriptionMessage).done(var1, false);
      return var2 != null ? Arrays.asList(StringUtil.splitNewlines(var2)) : Collections.emptyList();
   }

   public static void initDefaults() {
      GameAPI.get().registerUpgradeTriggerHandler(new ArmorProtectionUpgradeHandler());
      GameAPI.get().registerUpgradeTriggerHandler(new FeatherFallUpgradeHandler());
      GameAPI.get().registerUpgradeTriggerHandler(new HasteUpgradeHandler());
      GameAPI.get().registerUpgradeTriggerHandler(new HealPoolUpgradeHandler());
      GameAPI.get().registerUpgradeTriggerHandler(new SpawnerMultiplierUpgradeHandler());
      GameAPI.get().registerUpgradeTriggerHandler(new SharpnessUpgradeHandler());
      GameAPI.get().registerUpgradeTriggerHandler(new AlarmTrapHandler());
      GameAPI.get().registerUpgradeTriggerHandler(new CounterOffensiveTrapHandler());
      GameAPI.get().registerUpgradeTriggerHandler(new MiningFatigueTrapHandler());
      GameAPI.get().registerUpgradeTriggerHandler(new RegularTrapHandler());
   }
}
