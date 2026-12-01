package de.marcely.bedwars.message;

import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import java.util.Collections;
import java.util.Map;
import lombok.Generated;
import de.marcely.bedwars.util.ColorUtil;

public final class MessageConstruct {
   private final String Ik;
   private final MessageConstruct.ConstructPart[] Il;

   public String render(@Nullable Message var1) {
      Map var2 = var1 != null ? var1.getPlaceholders() : Collections.emptyMap();
      return this.renderPlaceholders(var2);
   }

   private String renderPlaceholders(Map<String, String> var1) {
      if (this.Il.length == 1) {
         return this.Il[0].render(var1);
      }

      StringBuilder var2 = new StringBuilder();

      for (MessageConstruct.ConstructPart var6 : this.Il) {
         var2.append(var6.render(var1));
      }

      return var2.toString();
   }

   @Override
   public boolean equals(Object var1) {
      if (var1 == this) {
         return true;
      }

      if (!(var1 instanceof MessageConstruct)) {
         return false;
      }

      MessageConstruct var2 = (MessageConstruct)var1;
      return this.Ik.equals(var2.Ik);
   }

   @Generated
   public MessageConstruct(String var1, MessageConstruct.ConstructPart[] var2) {
      this.Ik = var1;
      this.Il = var2;
   }

   @Generated
   public String getRawInput() {
      return this.Ik;
   }

   public static final class MessageReferencePart implements MessageConstruct.ConstructPart {
      public final LocalesPack Im;
      @Nullable
      public final MessagesContainer In;
      public final String Io;

      @Override
      public String render(Map<String, String> var1) {
         MessageConstruct var2 = this.Im.getConstruct(this.In, this.Io);
         return var2 != null ? var2.renderPlaceholders(var1) : "%" + this.Io + "%";
      }

      @Generated
      public MessageReferencePart(LocalesPack var1, @Nullable MessagesContainer var2, String var3) {
         this.Im = var1;
         this.In = var2;
         this.Io = var3;
      }
   }

   public static final class PlaceholderPart implements MessageConstruct.ConstructPart {
      public final String Ip;

      @Override
      public String render(Map<String, String> var1) {
         String var2 = (String)var1.get(this.Ip);
         return var2 != null ? ColorUtil.translateColorCodes(var2) : "{" + this.Ip + "}";
      }

      @Generated
      public PlaceholderPart(String var1) {
         this.Ip = var1;
      }
   }

   public interface ConstructPart {
      String render(Map<String, String> var1);
   }

   public static final class LiteralTextPart implements MessageConstruct.ConstructPart {
      public final String Iq;

      public LiteralTextPart(String var1) {
         this.Iq = ColorUtil.translateColorCodes(var1);
      }

      @Override
      public String render(Map<String, String> var1) {
         return this.Iq;
      }
   }
}
