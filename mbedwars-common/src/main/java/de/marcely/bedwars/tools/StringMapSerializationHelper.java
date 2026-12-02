package de.marcely.bedwars.tools;

import java.util.Optional;
import org.bukkit.inventory.ItemStack;

public interface StringMapSerializationHelper {
   Optional<String> get(String var1);

   void set(String var1, String var2);

   default Optional<Integer> getInt(String var1) {
      Optional var2 = this.get(var1);
      return !var2.isPresent() ? Optional.empty() : Optional.ofNullable(Helper.get().parseInt((String)var2.get()));
   }

   default Optional<Long> getLong(String var1) {
      Optional var2 = this.get(var1);
      return !var2.isPresent() ? Optional.empty() : Optional.ofNullable(Helper.get().parseLong((String)var2.get()));
   }

   default Optional<Boolean> getBoolean(String var1) {
      Optional var2 = this.get(var1);
      if (!var2.isPresent()) {
         return Optional.empty();
      }

      switch (((String)var2.get()).toLowerCase()) {
         case "true":
         case "1":
            return Optional.of(true);
         case "false":
         case "0":
            return Optional.of(false);
         default:
            return Optional.empty();
      }
   }

   default Optional<Double> getDouble(String var1) {
      Optional var2 = this.get(var1);
      return !var2.isPresent() ? Optional.empty() : Optional.ofNullable(Helper.get().parseDouble((String)var2.get()));
   }

   default Optional<ItemStack> getItemStack(String var1) {
      Optional var2 = this.get(var1);
      return !var2.isPresent() ? Optional.empty() : Optional.ofNullable(Helper.get().parseItemStack((String)var2.get()));
   }

   default void set(String var1, Number var2) {
      Validate.notNull(var2, "value");
      this.set(var1, var2.toString());
   }

   default void set(String var1, ItemStack var2) {
      Validate.notNull(var2, "value");
      this.set(var1, Helper.get().composeItemStack(var2));
   }

   default void set(String var1, boolean var2) {
      this.set(var1, Boolean.toString(var2));
   }
}
