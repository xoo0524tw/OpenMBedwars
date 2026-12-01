package de.marcely.bedwars.libraries.com.neovisionaries.ws.client;

class Token {
   public static boolean isValid(String var0) {
      if (var0 != null && var0.length() != 0) {
         int var1 = var0.length();

         for (int var2 = 0; var2 < var1; var2++) {
            if (isSeparator(var0.charAt(var2))) {
               return false;
            }
         }

         return true;
      } else {
         return false;
      }
   }

   public static boolean isSeparator(char var0) {
      switch (var0) {
         case '\t':
         case ' ':
         case '"':
         case '(':
         case ')':
         case ',':
         case '/':
         case ':':
         case ';':
         case '<':
         case '=':
         case '>':
         case '?':
         case '@':
         case '[':
         case '\\':
         case ']':
         case '{':
         case '}':
            return true;
         default:
            return false;
      }
   }

   public static String unquote(String var0) {
      if (var0 == null) {
         return null;
      } else {
         int var1 = var0.length();
         if (var1 >= 2 && var0.charAt(0) == '"' && var0.charAt(var1 - 1) == '"') {
            var0 = var0.substring(1, var1 - 1);
            return unescape(var0);
         } else {
            return var0;
         }
      }
   }

   public static String unescape(String var0) {
      if (var0 == null) {
         return null;
      }

      if (var0.indexOf(92) < 0) {
         return var0;
      }

      int var1 = var0.length();
      boolean var2 = false;
      StringBuilder var3 = new StringBuilder();

      for (int var4 = 0; var4 < var1; var4++) {
         char var5 = var0.charAt(var4);
         if (var5 == '\\' && !var2) {
            var2 = true;
         } else {
            var2 = false;
            var3.append(var5);
         }
      }

      return var3.toString();
   }
}
