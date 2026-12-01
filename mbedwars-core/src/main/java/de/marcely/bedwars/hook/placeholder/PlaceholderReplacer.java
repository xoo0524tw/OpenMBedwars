package de.marcely.bedwars.hook.placeholder;

import de.marcely.bedwars.util.collection.Pool.Poolable;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;
import java.util.function.UnaryOperator;
import de.marcely.bedwars.util.collection.Pool;

public final class PlaceholderReplacer implements Poolable {
   private static final Pool<PlaceholderReplacer> POOL = new Pool(PlaceholderReplacer::new);
   public static final UnaryOperator<String> DEFAULT_FALLBACK = var0 -> '{' + var0 + '}';
   private String template;
   private final StringBuilder builder = new StringBuilder();
   private final Map<String, Object> placeholders = new HashMap<>();
   private UnaryOperator<String> fallbackOperator = DEFAULT_FALLBACK;

   private PlaceholderReplacer() {
   }

   public void reset() {
      this.template = null;
      this.builder.setLength(0);
      this.placeholders.clear();
      this.fallbackOperator = DEFAULT_FALLBACK;
   }

   public PlaceholderReplacer set(String var1, String var2) {
      this.placeholders.put(var1, var2);
      return this;
   }

   public PlaceholderReplacer set(String var1, Supplier<String> var2) {
      this.placeholders.put(var1, var2);
      return this;
   }

   public PlaceholderReplacer fallback(UnaryOperator<String> var1) {
      this.fallbackOperator = var1;
      return this;
   }

   public String done() {
      String var1 = this.replace();
      POOL.release(this);
      return var1;
   }

   private String replace() {
      StringBuilder var1 = this.builder;
      int var2 = this.template.length();
      boolean var3 = false;
      int var4 = -1;

      for (int var5 = 0; var5 < var2; var5++) {
         char var6 = this.template.charAt(var5);
         if (var6 == '{') {
            if (var3) {
               var1.append(this.template, var4, var5);
            }

            var3 = true;
            var4 = var5;
         } else if (var6 == '}' && var3) {
            var3 = false;
            String var7 = this.template.substring(var4 + 1, var5);
            Object var8 = this.placeholders.get(var7);
            if (var8 == null) {
               var1.append(this.fallbackOperator.apply(var7));
            } else if (var8 instanceof Supplier) {
               var1.append((String)((Supplier)var8).get());
            } else {
               var1.append(var8.toString());
            }
         } else if (!var3) {
            var1.append(var6);
         }
      }

      if (var3) {
         var1.append(this.template, var4, var2);
      }

      return var1.toString();
   }

   public static PlaceholderReplacer of(String var0) {
      PlaceholderReplacer var1 = (PlaceholderReplacer)POOL.acquire();
      var1.template = var0;
      return var1;
   }
}
