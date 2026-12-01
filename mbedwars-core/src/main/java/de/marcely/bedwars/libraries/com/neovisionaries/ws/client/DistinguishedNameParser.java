package de.marcely.bedwars.libraries.com.neovisionaries.ws.client;

import javax.security.auth.x500.X500Principal;

final class DistinguishedNameParser {
   private final String dn;
   private final int length;
   private int pos;
   private int beg;
   private int end;
   private int cur;
   private char[] chars;

   public DistinguishedNameParser(X500Principal var1) {
      this.dn = var1.getName("RFC2253");
      this.length = this.dn.length();
   }

   private String nextAT() {
      while (this.pos < this.length && this.chars[this.pos] == ' ') {
         this.pos++;
      }

      if (this.pos == this.length) {
         return null;
      }

      this.beg = this.pos++;

      while (this.pos < this.length && this.chars[this.pos] != '=' && this.chars[this.pos] != ' ') {
         this.pos++;
      }

      if (this.pos >= this.length) {
         throw new IllegalStateException("Unexpected end of DN: " + this.dn);
      }

      this.end = this.pos;
      if (this.chars[this.pos] == ' ') {
         while (this.pos < this.length && this.chars[this.pos] != '=' && this.chars[this.pos] == ' ') {
            this.pos++;
         }

         if (this.chars[this.pos] != '=' || this.pos == this.length) {
            throw new IllegalStateException("Unexpected end of DN: " + this.dn);
         }
      }

      this.pos++;

      while (this.pos < this.length && this.chars[this.pos] == ' ') {
         this.pos++;
      }

      if (this.end - this.beg > 4
         && this.chars[this.beg + 3] == '.'
         && (this.chars[this.beg] == 'O' || this.chars[this.beg] == 'o')
         && (this.chars[this.beg + 1] == 'I' || this.chars[this.beg + 1] == 'i')
         && (this.chars[this.beg + 2] == 'D' || this.chars[this.beg + 2] == 'd')) {
         this.beg += 4;
      }

      return new String(this.chars, this.beg, this.end - this.beg);
   }

   private String quotedAV() {
      this.pos++;
      this.beg = this.pos;

      for (this.end = this.beg; this.pos != this.length; this.end++) {
         if (this.chars[this.pos] == '"') {
            this.pos++;

            while (this.pos < this.length && this.chars[this.pos] == ' ') {
               this.pos++;
            }

            return new String(this.chars, this.beg, this.end - this.beg);
         }

         if (this.chars[this.pos] == '\\') {
            this.chars[this.end] = this.getEscaped();
         } else {
            this.chars[this.end] = this.chars[this.pos];
         }

         this.pos++;
      }

      throw new IllegalStateException("Unexpected end of DN: " + this.dn);
   }

   private String hexAV() {
      if (this.pos + 4 >= this.length) {
         throw new IllegalStateException("Unexpected end of DN: " + this.dn);
      }

      this.beg = this.pos++;

      label57:
      while (true) {
         if (this.pos == this.length || this.chars[this.pos] == '+' || this.chars[this.pos] == ',' || this.chars[this.pos] == ';') {
            this.end = this.pos;
            break;
         }

         if (this.chars[this.pos] == ' ') {
            this.end = this.pos++;

            while (true) {
               if (this.pos >= this.length || this.chars[this.pos] != ' ') {
                  break label57;
               }

               this.pos++;
            }
         }

         if (this.chars[this.pos] >= 'A' && this.chars[this.pos] <= 'F') {
            this.chars[this.pos] = (char)(this.chars[this.pos] + ' ');
         }

         this.pos++;
      }

      int var1 = this.end - this.beg;
      if (var1 >= 5 && (var1 & 1) != 0) {
         byte[] var2 = new byte[var1 / 2];
         int var3 = 0;
         int var4 = this.beg + 1;

         while (var3 < var2.length) {
            var2[var3] = (byte)this.getByte(var4);
            var4 += 2;
            var3++;
         }

         return new String(this.chars, this.beg, var1);
      } else {
         throw new IllegalStateException("Unexpected end of DN: " + this.dn);
      }
   }

   private String escapedAV() {
      this.beg = this.pos;
      this.end = this.pos;

      while (this.pos < this.length) {
         switch (this.chars[this.pos]) {
            case ' ':
               this.cur = this.end;
               this.pos++;

               for (this.chars[this.end++] = ' '; this.pos < this.length && this.chars[this.pos] == ' '; this.pos++) {
                  this.chars[this.end++] = ' ';
               }

               if (this.pos == this.length || this.chars[this.pos] == ',' || this.chars[this.pos] == '+' || this.chars[this.pos] == ';') {
                  return new String(this.chars, this.beg, this.cur - this.beg);
               }
               break;
            case '+':
            case ',':
            case ';':
               return new String(this.chars, this.beg, this.end - this.beg);
            case '\\':
               this.chars[this.end++] = this.getEscaped();
               this.pos++;
               break;
            default:
               this.chars[this.end++] = this.chars[this.pos];
               this.pos++;
         }
      }

      return new String(this.chars, this.beg, this.end - this.beg);
   }

   private char getEscaped() {
      this.pos++;
      if (this.pos == this.length) {
         throw new IllegalStateException("Unexpected end of DN: " + this.dn);
      }

      switch (this.chars[this.pos]) {
         case ' ':
         case '"':
         case '#':
         case '%':
         case '*':
         case '+':
         case ',':
         case ';':
         case '<':
         case '=':
         case '>':
         case '\\':
         case '_':
            return this.chars[this.pos];
         default:
            return this.getUTF8();
      }
   }

   private char getUTF8() {
      int var1 = this.getByte(this.pos);
      this.pos++;
      if (var1 < 128) {
         return (char)var1;
      }

      if (var1 >= 192 && var1 <= 247) {
         byte var2;
         if (var1 <= 223) {
            var2 = 1;
            var1 &= 31;
         } else if (var1 <= 239) {
            var2 = 2;
            var1 &= 15;
         } else {
            var2 = 3;
            var1 &= 7;
         }

         for (int var4 = 0; var4 < var2; var4++) {
            this.pos++;
            if (this.pos == this.length || this.chars[this.pos] != '\\') {
               return '?';
            }

            this.pos++;
            int var3 = this.getByte(this.pos);
            this.pos++;
            if ((var3 & 192) != 128) {
               return '?';
            }

            var1 = (var1 << 6) + (var3 & 63);
         }

         return (char)var1;
      } else {
         return '?';
      }
   }

   private int getByte(int var1) {
      if (var1 + 1 >= this.length) {
         throw new IllegalStateException("Malformed DN: " + this.dn);
      }

      int var2 = this.chars[var1];
      if (var2 >= 48 && var2 <= 57) {
         var2 -= 48;
      } else if (var2 >= 97 && var2 <= 102) {
         var2 -= 87;
      } else {
         if (var2 < 65 || var2 > 70) {
            throw new IllegalStateException("Malformed DN: " + this.dn);
         }

         var2 -= 55;
      }

      int var3 = this.chars[var1 + 1];
      if (var3 >= 48 && var3 <= 57) {
         var3 -= 48;
      } else if (var3 >= 97 && var3 <= 102) {
         var3 -= 87;
      } else {
         if (var3 < 65 || var3 > 70) {
            throw new IllegalStateException("Malformed DN: " + this.dn);
         }

         var3 -= 55;
      }

      return (var2 << 4) + var3;
   }

   public String findMostSpecific(String var1) {
      this.pos = 0;
      this.beg = 0;
      this.end = 0;
      this.cur = 0;
      this.chars = this.dn.toCharArray();
      String var2 = this.nextAT();
      if (var2 == null) {
         return null;
      }

      do {
         String var3 = "";
         if (this.pos == this.length) {
            return null;
         }

         switch (this.chars[this.pos]) {
            case '"':
               var3 = this.quotedAV();
               break;
            case '#':
               var3 = this.hexAV();
            case '+':
            case ',':
            case ';':
               break;
            default:
               var3 = this.escapedAV();
         }

         if (var1.equalsIgnoreCase(var2)) {
            return var3;
         }

         if (this.pos >= this.length) {
            return null;
         }

         if (this.chars[this.pos] != ',' && this.chars[this.pos] != ';' && this.chars[this.pos] != '+') {
            throw new IllegalStateException("Malformed DN: " + this.dn);
         }

         this.pos++;
         var2 = this.nextAT();
      } while (var2 != null);

      throw new IllegalStateException("Malformed DN: " + this.dn);
   }
}
