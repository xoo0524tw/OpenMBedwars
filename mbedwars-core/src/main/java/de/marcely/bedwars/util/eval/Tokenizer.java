package de.marcely.bedwars.util.eval;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.StringTokenizer;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class Tokenizer {
   private Pattern pattern;
   private String tokenDelimiters;
   private boolean trimTokens;

   public Tokenizer(List<String> var1) {
      if (this.onlySingleCharDelimiters(var1)) {
         StringBuilder var2 = new StringBuilder();

         for (String var4 : var1) {
            var2.append(var4);
         }

         this.tokenDelimiters = var2.toString();
      } else {
         this.pattern = delimitersToPattern(var1);
      }

      this.trimTokens = true;
   }

   public boolean isTrimTokens() {
      return this.trimTokens;
   }

   public void setTrimTokens(boolean var1) {
      this.trimTokens = var1;
   }

   private boolean onlySingleCharDelimiters(List<String> var1) {
      for (String var3 : var1) {
         if (var3.length() != 1) {
            return false;
         }
      }

      return true;
   }

   private static Pattern delimitersToPattern(List<String> var0) {
      Collections.sort(var0, (var0x, var1x) -> var1x.compareTo(var0x));
      StringBuilder var1 = new StringBuilder();
      var1.append('(');

      for (String var3 : var0) {
         if (var1.length() != 1) {
            var1.append('|');
         }

         var1.append("\\Q").append(var3).append("\\E");
      }

      var1.append(')');
      return Pattern.compile(var1.toString());
   }

   private void addToTokens(List<String> var1, String var2) {
      if (this.trimTokens) {
         var2 = var2.trim();
      }

      if (!var2.isEmpty()) {
         var1.add(var2);
      }
   }

   public Iterator<String> tokenize(String var1) {
      if (this.pattern != null) {
         ArrayList var2 = new ArrayList();
         Matcher var3 = this.pattern.matcher(var1);

         int var4;
         for (var4 = 0; var3.find(); var4 = var3.end()) {
            if (var4 != var3.start()) {
               this.addToTokens(var2, var1.substring(var4, var3.start()));
            }

            this.addToTokens(var2, var3.group());
         }

         if (var4 != var1.length()) {
            this.addToTokens(var2, var1.substring(var4));
         }

         return var2.iterator();
      } else {
         return new Tokenizer.StringTokenizerIterator(new StringTokenizer(var1, this.tokenDelimiters, true));
      }
   }

   public class StringTokenizerIterator implements Iterator<String> {
      private StringTokenizer tokens;
      private String nextToken = null;

      public StringTokenizerIterator(StringTokenizer var2) {
         this.tokens = var2;
      }

      @Override
      public boolean hasNext() {
         return this.advance();
      }

      @Override
      public String next() {
         return this.nextToken();
      }

      public String nextToken() {
         if (!this.advance()) {
            throw new NoSuchElementException();
         }

         String var1 = this.nextToken;
         this.nextToken = null;
         return var1;
      }

      private boolean advance() {
         while (this.nextToken == null && this.tokens.hasMoreTokens()) {
            this.nextToken = this.tokens.nextToken();
            if (Tokenizer.this.trimTokens) {
               this.nextToken = this.nextToken.trim();
            }

            if (this.nextToken.isEmpty()) {
               this.nextToken = null;
            }
         }

         return this.nextToken != null;
      }

      @Override
      public void remove() {
         throw new UnsupportedOperationException();
      }
   }
}
