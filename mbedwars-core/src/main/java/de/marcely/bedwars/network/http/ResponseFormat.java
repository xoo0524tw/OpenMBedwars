package de.marcely.bedwars.network.http;

import de.marcely.bedwars.libraries.com.google.gson.JsonElement;
import de.marcely.bedwars.libraries.com.google.gson.JsonObject;
import de.marcely.bedwars.tools.Skin;
import java.util.Optional;
import java.util.UUID;
import de.marcely.bedwars.util.StringUtil;
import de.marcely.bedwars.util.Util;

public interface ResponseFormat<T> {
   T parse(String var1) throws Exception;

   interface SkinFormat extends ResponseFormat<Skin> {
      ResponseFormat.SkinFormat MOJANG_AND_MC_HEADS = new ResponseFormat.SkinFormat.MojangSkinFormat();
      ResponseFormat.SkinFormat ASHCON = new ResponseFormat.SkinFormat.a_();

      final class a_ implements ResponseFormat.SkinFormat {
         public Skin parseSkin(String var1) {
            JsonObject var2 = (JsonObject)Util.GSON.fromJson(var1, JsonObject.class);
            if (var2 != null && !var2.has("error")) {
               JsonObject var3 = var2.getAsJsonObject("textures");
               if (var3 != null && var3.get("custom").getAsBoolean()) {
                  JsonObject var4 = var3.getAsJsonObject("raw");
                  return Skin.of(var4.get("value").getAsString(), var4.get("signature").getAsString());
               } else {
                  return Skin.STEVE;
               }
            } else {
               return Skin.STEVE;
            }
         }

         @Override
         public Skin parse(String var1) {
            return this.parseSkin(var1);
         }
      }

      final class MojangSkinFormat implements ResponseFormat.SkinFormat {
         public Skin parseSkin(String var1) {
            JsonObject var2 = (JsonObject)Util.GSON.fromJson(var1, JsonObject.class);
            if (var2 == null) {
               return Skin.STEVE;
            }

            for (JsonElement var5 : var2.getAsJsonArray("properties")) {
               JsonObject var6 = var5.getAsJsonObject();
               String var7 = var6.get("name").getAsString();
               if (var7.equals("textures")) {
                  String var8 = var6.get("value").getAsString();
                  String var9 = var6.get("signature").getAsString();
                  return Skin.of(var8, var9);
               }
            }

            return Skin.STEVE;
         }

         @Override
         public Skin parse(String var1) {
            return this.parseSkin(var1);
         }
      }
   }

   interface UuidFormat extends ResponseFormat<Optional<UUID>> {
      ResponseFormat.UuidFormat DEFAULT = new ResponseFormat.UuidFormat.JsonIdUuidFormat();

      final class JsonIdUuidFormat implements ResponseFormat.UuidFormat {
         public Optional<UUID> parseUUID(String var1) {
            JsonObject var2 = (JsonObject)Util.GSON.fromJson(var1, JsonObject.class);
            return var2 != null && var2.has("id") && !var2.get("id").isJsonNull()
               ? Optional.of(UUID.fromString(StringUtil.formatTrimmedUuid(var2.get("id").getAsString())))
               : Optional.empty();
         }

         @Override
         public Optional<UUID> parse(String var1) {
            return this.parseUUID(var1);
         }
      }
   }
}
