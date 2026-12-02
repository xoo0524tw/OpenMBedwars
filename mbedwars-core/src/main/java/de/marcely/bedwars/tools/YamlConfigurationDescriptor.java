package de.marcely.bedwars.tools;

import java.util.ArrayList;
import java.util.List;
import org.apache.commons.lang.StringUtils;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;

public class YamlConfigurationDescriptor extends YamlConfiguration {
   private final List<String> comments = new ArrayList<>();
   private int emptyLineIndex = 0;

   public void addComment(String var1) {
      Validate.notNull(var1, "comment");
      this.comments.add(var1);
      this.set("@@@TMP_DESCRIPTOR_COMMENT" + this.comments.size(), "tmp");
   }

   public void addEmptyLine() {
      this.set("@@@TMP_DESCRIPTOR_EMPTYLINE" + ++this.emptyLineIndex, "tmp");
   }

   public void addEmptyLine(ConfigurationSection var1) {
      var1.set("@@@TMP_DESCRIPTOR_EMPTYLINE" + ++this.emptyLineIndex, "tmp");
   }

   public String saveToString() {
      String var1 = super.saveToString();

      for (int var2 = 0; var2 < this.comments.size(); var2++) {
         String var3 = this.comments.get(var2);
         String var4 = "#";
         if (var3.length() >= 1 && var3.charAt(0) != '#') {
            var4 = var4 + " " + var3;
         } else {
            var4 = var4 + var3;
         }

         var1 = StringUtils.replaceOnce(var1, "'@@@TMP_DESCRIPTOR_COMMENT" + (var2 + 1) + "': tmp", var4);
      }

      for (int var5 = 0; var5 < this.emptyLineIndex; var5++) {
         var1 = StringUtils.replaceOnce(var1, "'@@@TMP_DESCRIPTOR_EMPTYLINE" + (var5 + 1) + "': tmp", "");
      }

      return var1;
   }
}
