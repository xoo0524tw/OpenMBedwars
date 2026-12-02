package de.marcely.bedwars.tools.gui;

import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.Validate;
import java.util.List;
import java.util.Random;
import java.util.UUID;
import org.bukkit.inventory.ItemStack;

public final class VillagerOffer {
   private static final long ID_MOST_BIT = new Random().nextInt();
   private static long ID_INDEX = Long.MIN_VALUE;
   private final UUID id;
   private ItemStack result;
   private ItemStack price1;
   private ItemStack price2;

   public VillagerOffer(ItemStack var1, ItemStack var2) {
      this(var1, var2, null);
   }

   public VillagerOffer(ItemStack var1, List<ItemStack> var2) {
      this(var1, (ItemStack)var2.get(0), var2.size() > 1 ? (ItemStack)var2.get(1) : null);
   }

   public VillagerOffer(ItemStack var1, ItemStack var2, @Nullable ItemStack var3) {
      Validate.notNull(var1, "result");
      Validate.notNull(var2, "price1");
      this.id = new UUID(ID_MOST_BIT, ID_INDEX++);
      this.result = var1.clone();
      this.price1 = var2.clone();
      this.price2 = var3 != null ? var3.clone() : null;
   }

   public UUID getId() {
      return this.id;
   }

   public ItemStack getResult() {
      return this.result.clone();
   }

   public ItemStack getFirstPrice() {
      return this.price1.clone();
   }

   @Nullable
   public ItemStack getSecondPrice() {
      return this.price2 != null ? this.price2.clone() : null;
   }

   public boolean hasSecondPrice() {
      return this.price2 != null;
   }

   public void setResult(ItemStack var1) {
      Validate.notNull(var1, "result");
      this.result = var1.clone();
   }

   public void setFirstPrice(ItemStack var1) {
      Validate.notNull(var1, "price1");
      this.price1 = var1.clone();
   }

   public void setSecondPrice(@Nullable ItemStack var1) {
      this.price2 = var1 != null ? var1.clone() : null;
   }

   public static UUID getNextId() {
      return new UUID(ID_MOST_BIT, ID_INDEX);
   }
}
