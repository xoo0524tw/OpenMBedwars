package de.marcely.bedwars.tools;

import de.marcely.bedwars.api.unsafe.BedwarsAPILayer;
import de.marcely.bedwars.libraries.com.google.gson.JsonObject;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import lombok.Generated;

public final class Skin {
   public static final Skin STEVE = new Skin("", "");
   private final String texture;
   private final String signature;
   private URL textureURL;
   private boolean cachedURL = false;

   private Skin(String var1, String var2) {
      this.texture = var1;
      this.signature = var2;
   }

   public String getTexture() {
      return this.texture;
   }

   @Nullable
   public URL getTextureURL() {
      if (this.cachedURL) {
         return this.textureURL;
      }

      try {
         String var1 = new String(Base64.getDecoder().decode(this.texture), StandardCharsets.UTF_8);
         JsonObject var2 = (JsonObject)BedwarsAPILayer.INSTANCE.getGson().fromJson(var1, JsonObject.class);
         String var3 = var2.getAsJsonObject("textures").getAsJsonObject("SKIN").get("url").getAsString();
         return this.textureURL = new URL(var3);
      } catch (Exception var8) {
         return this.textureURL = null;
      } finally {
         this.cachedURL = true;
      }
   }

   public boolean isTextureValid() {
      return this.getTextureURL() != null;
   }

   public String getSignature() {
      return this.signature;
   }

   public static Skin of(String var0, String var1) {
      Validate.notNull(var0, "texture");
      Validate.notNull(var1, "signature");
      return new Skin(var0, var1);
   }

   public static Skin of(URL var0, String var1) {
      Validate.notNull(var0, "url");
      Validate.notNull(var1, "signature");
      return new Skin(serialize(var0), var1);
   }

   private static String serialize(URL var0) {
      JsonObject var1 = new JsonObject();
      JsonObject var2 = new JsonObject();
      JsonObject var3 = new JsonObject();
      var3.addProperty("url", var0.toString());
      var2.add("SKIN", var3);
      var1.add("textures", var2);
      return Base64.getEncoder().encodeToString(var1.toString().getBytes(StandardCharsets.UTF_8));
   }

   @Generated
   @Override
   public boolean equals(Object var1) {
      if (var1 == this) {
         return true;
      }

      if (!(var1 instanceof Skin)) {
         return false;
      }

      Skin var2 = (Skin)var1;
      if (this.cachedURL != var2.cachedURL) {
         return false;
      }

      String var3 = this.getTexture();
      String var4 = var2.getTexture();
      if (var3 == null ? var4 == null : var3.equals(var4)) {
         String var5 = this.getSignature();
         String var6 = var2.getSignature();
         if (var5 == null ? var6 == null : var5.equals(var6)) {
            URL var7 = this.getTextureURL();
            URL var8 = var2.getTextureURL();
            return var7 == null ? var8 == null : var7.equals(var8);
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   @Generated
   @Override
   public int hashCode() {
      byte var1 = 59;
      int var2 = 1;
      var2 = var2 * 59 + (this.cachedURL ? 79 : 97);
      String var3 = this.getTexture();
      var2 = var2 * 59 + (var3 == null ? 43 : var3.hashCode());
      String var4 = this.getSignature();
      var2 = var2 * 59 + (var4 == null ? 43 : var4.hashCode());
      URL var5 = this.getTextureURL();
      return var2 * 59 + (var5 == null ? 43 : var5.hashCode());
   }

   @Generated
   @Override
   public String toString() {
      return "Skin(texture="
         + this.getTexture()
         + ", signature="
         + this.getSignature()
         + ", textureURL="
         + this.getTextureURL()
         + ", cachedURL="
         + this.cachedURL
         + ")";
   }
}
