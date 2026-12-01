package de.marcely.bedwars.message;

import de.marcely.bedwars.message.MessageConstruct.PlaceholderPart;
import de.marcely.bedwars.message.MessageConstruct.ConstructPart;
import de.marcely.bedwars.message.MessageConstruct.LiteralTextPart;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import java.util.ArrayList;
import lombok.Generated;

public final class MessageConstructParser {
   public static MessageConstruct parse(String var0, LocalesPack var1, @Nullable MessagesContainer var2) {
      ArrayList<ConstructPart> var3 = new ArrayList<>();
      MessageConstructParser.TokenScanner var4 = new MessageConstructParser.TokenScanner(var0);
      int var5 = 0;

      while (var4.next()) {
         int var6 = var4.It;
         int var7 = var4.endIndex;
         String var8 = var0.substring(var6 + 1, var7);
         if (var5 < var6) {
            var3.add(new LiteralTextPart(var0.substring(var5, var6)));
         }

         if (var4.Is) {
            var3.add(new PlaceholderPart(var8));
         } else {
            var3.add(new de.marcely.bedwars.message.MessageConstruct.MessageReferencePart(var1, var2, var8));
         }

         var5 = var7 + 1;
      }

      if (var5 < var0.length()) {
         var3.add(new LiteralTextPart(var0.substring(var5)));
      }

      return new MessageConstruct(var0, var3.toArray(new ConstructPart[0]));
   }

   public static final class TokenScanner {
      public final String Ir;
      public boolean Is;
      public int It;
      public int endIndex;

      public boolean next() {
         boolean var1 = false;

         for (int var2 = this.endIndex; var2 < this.Ir.length(); var2++) {
            char var3 = this.Ir.charAt(var2);
            switch (var3) {
               case '%':
                  if (var1 && !this.Is) {
                     this.endIndex = var2;
                     return true;
                  }

                  this.Is = false;
                  var1 = true;
                  this.It = var2;
                  break;
               case '{':
                  this.Is = true;
                  var1 = true;
                  this.It = var2;
                  break;
               case '}':
                  if (var1 && this.Is) {
                     this.endIndex = var2;
                     return true;
                  }
                  break;
               default:
                  if (var1) {
                     if (this.Is && !this.isValidPlaceholderChar(var3)) {
                        var1 = false;
                     } else if (!this.Is && !this.isValidMessageKeyChar(var3)) {
                        var1 = false;
                     }
                  }
            }
         }

         return false;
      }

      private boolean isValidPlaceholderChar(char var1) {
         return var1 >= '0' && var1 <= '9' || var1 >= 'a' && var1 <= 'z' || var1 >= 'A' && var1 <= 'Z' || var1 == '_' || var1 == '-';
      }

      private boolean isValidMessageKeyChar(char var1) {
         return this.isValidPlaceholderChar(var1);
      }

      @Generated
      public TokenScanner(String var1) {
         this.Ir = var1;
      }
   }
}
