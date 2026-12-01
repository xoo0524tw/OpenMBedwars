package de.marcely.bedwars.network.http;

import lombok.Generated;

public final class Response<T> {
   public final boolean rateLimited;
   private final String body;
   private final RequestTarget<T> target;

   public T parse() { try {
      return (T)this.target.getFormat().parse(this.body);
    } catch (Throwable _st) { throw Response._sneakyThrow(_st); } }

   public String getUrl() {
      return this.target.getUrl();
   }

   @Generated
   public Response(boolean var1, String var2, RequestTarget<T> var3) {
      this.rateLimited = var1;
      this.body = var2;
      this.target = var3;
   }

   @SuppressWarnings("unchecked")
   private static <E extends Throwable> RuntimeException _sneakyThrow(Throwable _e) throws E {
      throw (E)_e;
   }
}
