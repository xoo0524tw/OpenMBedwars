package de.marcely.bedwars.config;

import de.marcely.bedwars.tools.ItemBuilder;
import java.io.IOException;
import java.util.UUID;
import org.bukkit.block.Skull;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.SkullMeta;
import de.marcely.bedwars.MBedwars;
import de.marcely.bedwars.compat.material.MItemStack;
import de.marcely.bedwars.compat.material.MMaterial;
import de.marcely.bedwars.compat.Version;
import de.marcely.bedwars.util.io.IOUtil;

public enum SkullTexture {
   GLOBE,
   FRAMED_CUBE,
   DARK_QUESTIONMARK,
   IRON_STEVE,
   GREEN_PLUS,
   RED_MINUS,
   GREEN_BALL,
   RED_BALL,
   YELLOW_BALL,
   NUMBER_SLICK_1,
   NUMBER_SLICK_2;

   private final UUID profileUuid = UUID.randomUUID();
   private String textureValue;

   public String getTextureValue() {
      if (this.textureValue != null) {
         return this.textureValue;
      }

      try { if (false) throw (IOException)null;
         this.textureValue = new String(IOUtil.readNBytes(MBedwars.instance.getResource("skulls/" + this.name().toLowerCase()), -1, true));
      } catch (IOException var2) {
         var2.printStackTrace();
      }

      return this.textureValue;
   }

   private ItemStack applyToItemStack(ItemStack var1) {
      SkullMeta var2 = (SkullMeta)var1.getItemMeta();
      Version.getHandler().setSkullTexture(var2, this.getTextureValue(), this.profileUuid);
      var1.setItemMeta(var2);
      return var1;
   }

   public void applyToBlock(Skull var1) {
      Version.getHandler().setSkullTexture(var1, this.getTextureValue(), this.profileUuid);
   }

   public ItemStack createItemStack() {
      return this.applyToItemStack(MItemStack.create(MMaterial.PLAYER_HEAD_ITEM));
   }

   public ItemBuilder createItemBuilder() {
      return ItemBuilder.of(this.createItemStack());
   }
}
