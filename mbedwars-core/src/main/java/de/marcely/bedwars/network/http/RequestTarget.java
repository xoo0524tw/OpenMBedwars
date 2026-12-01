package de.marcely.bedwars.network.http;

import de.marcely.bedwars.network.http.ResponseFormat.SkinFormat;
import de.marcely.bedwars.network.http.ResponseFormat.UuidFormat;
import de.marcely.bedwars.tools.Skin;
import java.util.Optional;
import java.util.UUID;
import lombok.Generated;

public final class RequestTarget<T> {
   private final String url;
   private final ResponseFormat<T> format;

   public static RequestTarget<Skin>[] forSkin(UUID var0) {
      return new RequestTarget[]{
         new RequestTarget("https://sessionserver.mojang.com/session/minecraft/profile/" + var0 + "?unsigned=false", SkinFormat.MOJANG_AND_MC_HEADS),
         new RequestTarget("https://mc-heads.net/minecraft/profile/" + var0 + "/signed", SkinFormat.MOJANG_AND_MC_HEADS),
         new RequestTarget("https://api.ashcon.app/mojang/v2/user/" + var0, SkinFormat.ASHCON)
      };
   }

   public static RequestTarget<Optional<UUID>>[] forUUID(String var0) {
      return new RequestTarget[]{
         new RequestTarget("https://api.mojang.com/users/profiles/minecraft/" + var0, UuidFormat.DEFAULT), new RequestTarget("https://api.minetools.eu/uuid/" + var0, UuidFormat.DEFAULT)
      };
   }

   @Generated
   public RequestTarget(String var1, ResponseFormat<T> var2) {
      this.url = var1;
      this.format = var2;
   }

   @Generated
   public String getUrl() {
      return this.url;
   }

   @Generated
   public ResponseFormat<T> getFormat() {
      return this.format;
   }
}
