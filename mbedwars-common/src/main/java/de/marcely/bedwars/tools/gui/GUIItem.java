package de.marcely.bedwars.tools.gui;

import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.Validate;
import org.bukkit.inventory.ItemStack;

public final class GUIItem implements Cloneable {
   private final ItemStack item;
   private final ClickListener listener;
   private Object attachement;

   public GUIItem(ItemStack var1, ClickListener var2) {
      this(var1, var2, null);
   }

   public GUIItem(ItemStack var1, ClickListener var2, @Nullable Object var3) {
      Validate.notNull(var1, "is");
      Validate.notNull(var2, "listener");
      this.item = var1;
      this.listener = var2;
      this.attachement = var3;
   }

   public ItemStack getItem() {
      return this.item;
   }

   public ClickListener getListener() {
      return this.listener;
   }

   @Nullable
   public Object getAttachement() {
      return this.attachement;
   }

   public void setAttachement(@Nullable Object var1) {
      this.attachement = var1;
   }

   public GUIItem clone() {
      GUIItem var1 = new GUIItem(this.item.clone(), this.listener);
      var1.attachement = this.attachement;
      return var1;
   }
}
