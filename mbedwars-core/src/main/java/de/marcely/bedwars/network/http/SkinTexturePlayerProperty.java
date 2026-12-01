package de.marcely.bedwars.network.http;

import de.marcely.bedwars.libraries.com.google.gson.JsonElement;
import de.marcely.bedwars.libraries.com.google.gson.JsonObject;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.Skin;
import java.time.Duration;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Optional;
import lombok.Generated;
import de.marcely.bedwars.arena.stats.PlayerProperties;
import de.marcely.bedwars.util.Util;

public final class SkinTexturePlayerProperty {
   private static final int CACHE_EXPIRY_DAYS = 7;

   public static void saveSkin(PlayerProperties var0, Skin var1) {
      JsonObject var2 = new JsonObject();
      var2.addProperty("value", var1.getTexture());
      var2.addProperty("signature", var1.getSignature());
      var2.addProperty("last_update", DateTimeFormatter.ISO_OFFSET_DATE_TIME.format(OffsetDateTime.now()));
      var0.remove("bedwars:skin_texture_last_update");
      var0.set("bedwars:skin_texture", var2.toString());
   }

   public static SkinTexturePlayerProperty.StoredSkin loadSkin(PlayerProperties var0) {
      try {
         Optional<String> var1 = var0.get("bedwars:skin_texture");
         return var1.<SkinTexturePlayerProperty.StoredSkin>map(var0x -> new SkinTexturePlayerProperty.StoredSkin((JsonObject)Util.GSON.fromJson(var0x, JsonObject.class)))
            .orElseGet(() -> new SkinTexturePlayerProperty.StoredSkin(null));
      } catch (Exception var2) {
         var2.printStackTrace();
         return new SkinTexturePlayerProperty.StoredSkin(null);
      }
   }

   public static final class StoredSkin {
      @Nullable
      private final JsonObject json;

      public boolean isExpired() {
         if (this.json == null) {
            return true;
         }

         JsonElement var1 = this.json.get("last_update");
         if (var1 == null) {
            return true;
         }

         OffsetDateTime var2 = OffsetDateTime.parse(var1.getAsString(), DateTimeFormatter.ISO_OFFSET_DATE_TIME);
         return Duration.between(var2, OffsetDateTime.now()).toDays() > 7L;
      }

      @Nullable
      public Skin getSkin() {
         if (this.json == null) {
            return null;
         }

         JsonElement var1 = this.json.get("value");
         JsonElement var2 = this.json.get("signature");
         return var1 != null && var2 != null ? Skin.of(var1.getAsString(), var2.getAsString()) : null;
      }

      @Generated
      public StoredSkin(@Nullable JsonObject var1) {
         this.json = var1;
      }
   }
}
