package de.marcely.bedwars.gui.editor;

import de.marcely.bedwars.api.command.CommandsCollection;
import de.marcely.bedwars.api.command.SubCommand;
import de.marcely.bedwars.api.event.player.PlayerOpenArenaEditorInSetupGUI.Button;
import de.marcely.bedwars.api.remote.RemoteArena;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.ItemBuilder;
import de.marcely.bedwars.tools.gui.type.ChestGUI;
import java.util.function.Consumer;
import lombok.Generated;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitTask;
import de.marcely.bedwars.MBedwars;
import de.marcely.bedwars.config.Sounds;
import de.marcely.bedwars.core.Service;
import de.marcely.bedwars.message.Message;
import de.marcely.bedwars.message.Messages;
import de.marcely.bedwars.util.StringUtil;

public abstract class SetupPage extends ChestGUI {
   public final Player player;
   private SetupPage.PendingConfirmation pendingConfirmation;

   public SetupPage(Player var1) {
      this.player = var1;
   }

   public void onArenaAdd(RemoteArena var1) {
   }

   public void onArenaRemove(RemoteArena var1) {
   }

   public void onArenaUpdate(RemoteArena var1, de.marcely.bedwars.event.ArenaUpdateListener.UpdateType var2) {
   }

   public boolean shouldSaveInHistory() {
      return true;
   }

   public boolean isValid() {
      return true;
   }

   public void onClose(Player var1) {
      if (this.pendingConfirmation != null) {
         this.cancelConfirmation();
      }
   }

   public void requestConfirmation(Button var1, Runnable var2) {
      this.requestConfirmation("B" + var1.hashCode(), var1.getIcon(), var1::setIcon, var2);
   }

   public void requestConfirmation(String var1, @Nullable ItemStack var2, Consumer<ItemStack> var3, Runnable var4) {
      if (this.pendingConfirmation != null) {
         if (this.pendingConfirmation.actionId.equals(var1)) {
            this.cancelConfirmation();
            var4.run();
            Sounds.SETUPGUI_CLICK_PRIMARY.play(this.player);
            return;
         }

         this.cancelConfirmation();
      }

      Sounds.SETUPGUI_CLICK_SWITCH.play(this.player);
      Message.of(Messages.SetupGUI_Confirm_Action).send(this.player);
      BukkitTask var5 = Bukkit.getScheduler().runTaskLater(MBedwars.instance, () -> this.cancelConfirmation(), 100L);
      if (var2 != null) {
         var3.accept(ItemBuilder.of(var2).cloned().glowing().build());
      }

      this.pendingConfirmation = new SetupPage.PendingConfirmation(var1, var5, var2, var3);
   }

   private void cancelConfirmation() {
      this.pendingConfirmation.timeoutTask.cancel();
      this.pendingConfirmation.iconSetter.accept(this.pendingConfirmation.originalIcon);
      this.pendingConfirmation = null;
   }

   public void runArenaCommand(String var1, String var2, String... var3) {
      var2 = "arena " + var2;
      SubCommand var4 = this.findSubCommand(var2);
      if (var4 != null) {
         String var5 = "/mbedwars " + var2;
         if (var3.length >= 1) {
            var5 = var5 + " " + String.join(" ", var3);
         }

         if (!var4.getUsage().isEmpty()) {
            var5 = var5 + " " + var4.getUsage();
         }

         for (int var6 = 0; var6 < var3.length; var6++) {
            var3[var6] = String.format(var3[var6], var1);
         }

         var4.getHandler().onFire(this.player, var5, var3);
      }
   }

   public void runCommand(String var1) {
      SubCommand var2 = this.findSubCommand(var1);
      if (var2 != null) {
         Sounds.SETUPGUI_CLICK_PRIMARY.play(this.player);
         String var3 = "/mbedwars " + var1;
         var2.getHandler().onFire(this.player, var3, null);
      }
   }

   private SubCommand findSubCommand(String var1) {
      String[] var2 = StringUtil.split(var1, ' ');
      CommandsCollection var3 = Service.baseCommandExecutor.getCommandsCollection();

      for (int var4 = 0; var4 < var2.length - 1; var4++) {
         SubCommand var5 = var3.getCommand(var2[var4]);
         if (!(var5 instanceof CommandsCollection)) {
            return null;
         }

         var3 = (CommandsCollection)var5;
      }

      return var3.getCommand(var2[var2.length - 1]);
   }

   public ItemStack buildArenaIcon(RemoteArena var1) {
      ItemBuilder var2 = ItemBuilder.of(var1.getIcon());
      ChatColor var3;
      switch (var1.getStatus()) {
         case LOBBY:
            var3 = ChatColor.YELLOW;
            break;
         case RUNNING:
            var3 = ChatColor.GOLD;
            break;
         case RESETTING:
         case END_LOBBY:
            var3 = ChatColor.AQUA;
            break;
         case STOPPED:
            var3 = ChatColor.RED;
            break;
         default:
            var3 = ChatColor.GREEN;
      }

      var2.name(ChatColor.WHITE + var1.getName()).clearLore().addLore(var3 + ChatColor.stripColor(var1.getStatus().getSignName(this.player)));
      if (var1.getStatus().canHavePlayers()) {
         var2.addLore("" + ChatColor.GRAY + var1.getPlayersCount() + " / " + var1.getMaxPlayers());
      }

      return var2.build();
   }

   @Generated
   public Player getPlayer() {
      return this.player;
   }

   public static final class PendingConfirmation {
      private final String actionId;
      private final BukkitTask timeoutTask;
      private final ItemStack originalIcon;
      private final Consumer<ItemStack> iconSetter;

      @Generated
      public PendingConfirmation(String var1, BukkitTask var2, ItemStack var3, Consumer<ItemStack> var4) {
         this.actionId = var1;
         this.timeoutTask = var2;
         this.originalIcon = var3;
         this.iconSetter = var4;
      }
   }
}
