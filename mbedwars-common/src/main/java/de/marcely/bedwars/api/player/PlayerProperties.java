package de.marcely.bedwars.api.player;

import de.marcely.bedwars.api.game.shop.ShopItem;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.StringMapSerializationHelper;
import java.util.Collection;
import java.util.Optional;
import java.util.UUID;

public interface PlayerProperties extends StringMapSerializationHelper {
   UUID getPlayerUUID();

   Optional<String> get(String var1);

   Collection<String> getStoredKeys();

   default void set(String var1, String var2) {
      this.set(var1, var2, AttributeChangeCause.GENERIC);
   }

   void set(String var1, String var2, AttributeChangeCause var3);

   default Optional<String> replace(String var1, String var2) {
      return this.replace(var1, var2, AttributeChangeCause.GENERIC);
   }

   Optional<String> replace(String var1, String var2, AttributeChangeCause var3);

   default Optional<String> remove(String var1) {
      return this.remove(var1, AttributeChangeCause.GENERIC);
   }

   Optional<String> remove(String var1, AttributeChangeCause var2);

   boolean isReadOnly();

   void setReadOnly(boolean var1);

   default void save() {
      this.save(null);
   }

   void save(@Nullable Runnable var1);

   ShopItem[] getShopHypixelV2QuickBuyItems();

   void setShopHypixelV2QuickBuyItems(ShopItem[] var1);
}
