package de.marcely.bedwars.gui.editor.page;

import de.marcely.bedwars.api.BedwarsAPI;
import de.marcely.bedwars.api.arena.RegenerationType;
import de.marcely.bedwars.libraries.com.cryptomorin.xseries.XMaterial;
import de.marcely.bedwars.tools.ItemBuilder;
import de.marcely.bedwars.tools.gui.type.AnvilGUI;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import de.marcely.bedwars.arena.Arena;
import de.marcely.bedwars.config.SkullTexture;
import de.marcely.bedwars.config.Sounds;
import de.marcely.bedwars.core.Service;
import de.marcely.bedwars.message.Message;
import de.marcely.bedwars.message.Messages;
import de.marcely.bedwars.gui.editor.MainPage;

public final class CreateArenaPage extends MainPage.TabPage {
   public CreateArenaPage(MainPage var1, Player var2) {
      super(var1, var2);
   }

   @Override
   public void render() {
      this.Yb.setHeight(5);
      this.Yb
         .setItem(
            SkullTexture.FRAMED_CUBE.createItemBuilder().friendlyDescription("" + ChatColor.WHITE + ChatColor.BOLD + Message.of(Messages.SetupGUI_Create_Type_Region).done(this.Yc), ChatColor.GRAY).build(),
            2,
            3,
            (var1, var2, var3) -> this.startArenaCreation(RegenerationType.REGION)
         );
      this.Yb
         .setItem(
            SkullTexture.GLOBE.createItemBuilder().friendlyDescription("" + ChatColor.WHITE + ChatColor.BOLD + Message.of(Messages.SetupGUI_Create_Type_World).done(this.Yc), ChatColor.GRAY).build(),
            4,
            3,
            (var1, var2, var3) -> this.startArenaCreation(RegenerationType.WORLD)
         );
      this.Yb
         .setItem(
            ItemBuilder.of(XMaterial.PAPER)
               .friendlyDescription("" + ChatColor.WHITE + ChatColor.BOLD + Message.of(Messages.SetupGUI_Create_Type_Voting).done(this.Yc), ChatColor.GRAY)
               .build(),
            6,
            3,
            (var1, var2, var3) -> this.startArenaCreation(RegenerationType.VOTING)
         );
   }

   private void startArenaCreation(RegenerationType var1) {
      this.promptArenaName(var1, Message.of(Messages.Lobby_PrintMapInfo_ArenaName).done(this.Yc));
   }

   private void promptArenaName(RegenerationType var1, String var2) {
      AnvilGUI var3 = new AnvilGUI(var2);
      var3.setTitle(Message.of(Messages.SetupGUI_Create_Title).done(this.Yc));
      var3.addListener((var2x, var3x) -> {
         if (!Arena.isValidName(var3x)) {
            Message.of(Messages.ArenaName_Contains_IllegalChars).send(var2x);
            this.promptArenaName(var1, var3x);
         } else if (BedwarsAPI.getGameAPI().getArenaByExactName(var3x) != null) {
            Message.of(Messages.Exists_Arena).withPlaceholder("arena", var3x).send(var2x);
            this.promptArenaName(var1, var3x);
         } else {
            Arena var4 = new Arena();
            var4.setName(var3x);
            var4.setRegenerationType(var1);
            Service.setupGUIManager.openConfigurePage(var2x, var4, this.Yb, true, () -> {
               if (BedwarsAPI.getGameAPI().getArenaByExactName(var4.getName()) != null) {
                  Message.of(Messages.Exists_Arena).withPlaceholder("arena", var4.getName()).send(var2x);
               } else {
                  Service.arenasContainer.registerArena(var4, var2x);
                  var4.save();
                  Sounds.SETUPGUI_CLICK_CREATE.play(var2x);
                  Message.of(Messages.Create_Arena).withPlaceholder("arena", var4.getName()).send(var2x);
               }
            });
         }
      });
      Sounds.SETUPGUI_CLICK_PRIMARY.play(this.Yc);
      var3.open(this.Yc);
   }
}
