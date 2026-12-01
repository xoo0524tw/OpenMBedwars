package de.marcely.bedwars.gui.setup;

import de.marcely.bedwars.gui.setup.SetupToolSession.HotbarItem.a_;
import de.marcely.bedwars.libraries.com.cryptomorin.xseries.XMaterial;
import de.marcely.bedwars.message.Message;

public abstract class SetupToolComponent {
   protected final SetupToolSession Yd;

   public SetupToolComponent(SetupToolSession var1) {
      this.Yd = var1;
   }

   public abstract void onRegister();

   public void onUnregister() {
   }

   protected a_ createSpacerBuilder() {
      return new a_().item(XMaterial.GRAY_STAINED_GLASS_PANE.parseItem()).name(Message.ofString(" "));
   }

   protected void setSlot(int var1, a_ var2) {
      this.Yd.setSlot(var1, var2.component(this));
   }
}
