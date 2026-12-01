package de.marcely.bedwars.arena.stats;

import de.marcely.bedwars.api.event.player.PlayerPropertyChangeEvent;
import de.marcely.bedwars.api.game.shop.ShopItem;
import de.marcely.bedwars.api.game.shop.layout.ShopLayoutHandler;
import de.marcely.bedwars.api.game.shop.layout.ShopLayoutType;
import de.marcely.bedwars.api.player.AttributeChangeCause;
import de.marcely.bedwars.game.shop.layout.hypixelv2.HypixelV2ShopLayout;
import de.marcely.bedwars.game.shop.layout.hypixelv2.QuickBuySettings;
import de.marcely.bedwars.game.shop.layout.hypixelv2.QuickBuyStorage;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.Validate;
import java.nio.charset.StandardCharsets;
import java.util.Collection;
import java.util.Collections;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import org.bukkit.Bukkit;
import de.marcely.bedwars.core.Registry;
import de.marcely.bedwars.core.Service;
import de.marcely.bedwars.storage.player.AbstractPlayerData;
import de.marcely.bedwars.storage.player.AbstractPlayerDataService;
import de.marcely.bedwars.storage.player.PlayerDataCallback;

public final class PlayerProperties extends AbstractPlayerData<PlayerProperties, String> implements de.marcely.bedwars.api.player.PlayerProperties {
   private static final PlayerProperties.PlayerPropertiesService SERVICE = Service.playerPropertiesStorage;

   public PlayerProperties(UUID var1, boolean var2) {
      super(var1, var2);
   }

   public PlayerProperties(UUID var1, boolean var2, Map<String, String> var3) {
      super(var1, var2, var3);
   }

   @Override
   protected AbstractPlayerDataService<PlayerProperties, String> getService() {
      return this.getPropertiesService();
   }

   protected PlayerProperties.PlayerPropertiesService getPropertiesService() {
      return SERVICE;
   }

   public Optional<String> get(String var1) {
      return Optional.ofNullable(this.entries.get(var1.toLowerCase()));
   }

   public Collection<String> getStoredKeys() {
      return Collections.unmodifiableCollection(this.entries.keySet());
   }

   public void set(String var1, String var2, AttributeChangeCause var3) {
      this.updateProperty(var1, var2, true, var3);
   }

   public Optional<String> replace(String var1, String var2, AttributeChangeCause var3) {
      return Optional.ofNullable(this.updateProperty(var1, var2, true, var3));
   }

   public Optional<String> remove(String var1, AttributeChangeCause var2) {
      return Optional.ofNullable(this.updateProperty(var1, null, false, var2));
   }

   @Nullable
   private String updateProperty(String var1, @Nullable String var2, boolean var3, AttributeChangeCause var4) {
      if (var3) {
         Validate.notNull(var2, "value");
         SERVICE.validateKey(var1);
         SERVICE.validateValueLength(var2);
      }

      var1 = var1.toLowerCase();
      String var5 = this.entries.get(var1);
      if (Objects.equals(var5, var2)) {
         return var5;
      }

      if (var4 == AttributeChangeCause.GENERIC || var4 == AttributeChangeCause.REMOTE) {
         PlayerPropertyChangeEvent var6 = new PlayerPropertyChangeEvent(this, var4 == AttributeChangeCause.REMOTE, !Bukkit.isPrimaryThread(), var1, var5, var2);
         Bukkit.getPluginManager().callEvent(var6);
         if (var6.isCancelled()) {
            return var5;
         }

         var2 = var6.getNewValue();
      }

      if (Objects.equals(var5, var2)) {
         return var5;
      }

      if (var4 == AttributeChangeCause.GENERIC) {
         this.dirty = true;
      }

      if (var2 != null) {
         this.entries.put(var1, var2);
      } else {
         this.entries.remove(var1);
      }

      return var5;
   }

   public ShopItem[] getShopHypixelV2QuickBuyItems() {
      int var1 = HypixelV2ShopLayout.getQuickBuySlotsCount(Registry.SHOP_PAGE.size());
      if (var1 == 0) {
         return new ShopItem[0];
      }

      ShopLayoutHandler var2 = ShopLayoutType.HYPIXEL_V2.getLayout().getHandler();
      QuickBuySettings var3 = ((HypixelV2ShopLayout)var2).quickBuyStorage.load(null, this, var1, Registry.SHOP_PAGE.getValues(), false);
      return var3.getAll();
   }

   public void setShopHypixelV2QuickBuyItems(ShopItem[] var1) {
      Validate.notNull(var1, "items");
      QuickBuyStorage.saveItems(this, var1);
   }

   public static final class PlayerPropertiesService extends AbstractPlayerDataService<PlayerProperties, String> {
      @Override
      public PlayerProperties createEmpty(UUID var1, boolean var2) {
         return this.newProperties(var1, var2);
      }

      @Override
      protected PlayerProperties createFromMap(UUID var1, boolean var2, Map<String, String> var3) {
         return this.newProperties(var1, var2, var3);
      }

      public PlayerProperties newProperties(UUID var1, boolean var2) {
         return new PlayerProperties(var1, var2);
      }

      protected PlayerProperties newProperties(UUID var1, boolean var2, Map<String, String> var3) {
         return new PlayerProperties(var1, var2, var3);
      }

      @Override
      protected Registry<UUID, PlayerProperties> getCacheRegistry() {
         return Registry.PLAYER_PROPERTIES_CACHE;
      }

      @Override
      protected void saveData(PlayerProperties var1, @Nullable Runnable var2) {
         Service.storageConnector.getPropertiesHandler().saveProperties(var1, var2);
      }

      @Override
      protected void saveAllData(Collection<PlayerProperties> var1, @Nullable Runnable var2) {
         Service.storageConnector.getPropertiesHandler().saveAllProperties(var1, var2);
      }

      @Override
      protected void loadData(UUID var1, PlayerDataCallback<PlayerProperties> var2) {
         Service.storageConnector.getPropertiesHandler().loadProperties(var1, var2);
      }

      public void validateValueLength(String var1) {
         byte[] var2 = var1.getBytes(StandardCharsets.UTF_8);
         if (var2.length > 8192) {
            throw new IllegalStateException("Value is longer than allowed (" + var2.length + "/8192)");
         }
      }
   }
}
