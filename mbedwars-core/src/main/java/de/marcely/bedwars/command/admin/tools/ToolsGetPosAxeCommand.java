package de.marcely.bedwars.command.admin.tools;

import de.marcely.bedwars.libraries.com.cryptomorin.xseries.XMaterial;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.ItemBuilder;
import java.util.Collections;
import java.util.List;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import de.marcely.bedwars.command.BaseCommandHandler;
import de.marcely.bedwars.compat.BukkitUtil;
import de.marcely.bedwars.message.Message;
import de.marcely.bedwars.message.Messages;
import de.marcely.bedwars.util.Util;

public final class ToolsGetPosAxeCommand extends BaseCommandHandler {
   public void onFire(CommandSender var1, String var2, String[] var3) {
      Player var4 = (Player)var1;
      ItemStack var5 = ItemBuilder.of(XMaterial.WOODEN_AXE).name(Util.POSITION_AXE_TITLE).build();
      BukkitUtil.giveItem(var4, var5);
      Message.of(Messages.GetPositionAxe).send(var4);
   }

   @Nullable
   public List<String> onAutocomplete(CommandSender var1, String[] var2) {
      return Collections.emptyList();
   }
}
