package de.marcely.bedwars.arena.picker;

import de.marcely.bedwars.core.Registry.PluginEntry;
import de.marcely.bedwars.api.arena.picker.ArenaPicker;
import de.marcely.bedwars.api.arena.picker.ArenaSelector;
import de.marcely.bedwars.api.arena.picker.ArenaSelectorType;
import de.marcely.bedwars.api.arena.picker.condition.ArenaConditionComparative;
import de.marcely.bedwars.api.arena.picker.condition.ArenaConditionComparisonOperator;
import de.marcely.bedwars.api.arena.picker.condition.ArenaConditionGroup;
import de.marcely.bedwars.api.arena.picker.condition.variable.ArenaConditionVariableType;
import de.marcely.bedwars.api.arena.picker.condition.variable.ArenaConditionVariableValueString;
import de.marcely.bedwars.api.exception.ArenaPickerParseException;
import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Optional;
import lombok.Generated;
import de.marcely.bedwars.core.Registry;

public final class ArenaPickerParser {
   private int position = 0;

   public ArenaPicker parseOrDefault(String var1, boolean var2) {
      return var1.startsWith("%") && var1.endsWith("%")
         ? this.tryParse(var1)
         : new ArenaPicker(
            ArenaSelectorType.BEST.getInstance(),
            new ArenaConditionGroup(
               Arrays.asList(
                  new ArenaConditionComparative(
                     ArenaConditionVariableType.NAME.getInstance(),
                     var2 ? ArenaConditionComparisonOperator.EQUAL : ArenaConditionComparisonOperator.SIMILAR,
                     new ArenaConditionVariableValueString(var1)
                  )
               )
            )
         );
   }

   public ArenaPicker tryParse(String var1) {
      try {
         return new ArenaPickerParser().parse(var1);
      } catch (Exception var3) {
         var3.printStackTrace();
         return null;
      }
   }

   public ArenaPicker parse(String var1) {
      return this.parseBytes(var1.getBytes(StandardCharsets.UTF_8));
   }

   public ArenaPicker parseBytes(byte[] var1) { try {
      ByteArrayOutputStream var2 = new ByteArrayOutputStream();
      byte var3 = 0;
      byte[] var4 = null;
      ArenaConditionGroup var5 = null;

      while (this.position < var1.length) {
         byte var6 = var1[this.position];
         if (var3 == 0) {
            if (var6 != 37) {
               throw new ArenaPickerParseException("Missing first enclosing (Must start with a %)");
            }

            var3 = 1;
         } else if (var6 == 37) {
            var3 = 2;
            var4 = var2.toByteArray();
            break;
         }

         if (var6 == 91) {
            ArenaConditionParser var7 = new ArenaConditionParser();
            var5 = var7.parseFrom(new String(var1, StandardCharsets.UTF_8), this.position);
            this.position = var7.getPosition() - 1;
         } else if ((var6 < 48 || var6 > 58) && (var6 < 97 || var6 > 122) && var6 != 95 && var6 != 64) {
            if (var6 >= 65 && var6 <= 90) {
               var2.write(var6 - 17);
            }
         } else {
            var2.write(var6);
         }

         this.position++;
      }

      if (var3 == 1) {
         throw new ArenaPickerParseException("Missing last enclosing (Must end with a %)");
      } else if (var5 == null) {
         throw new ArenaPickerParseException("Missing condition group (Must have an attached condition e.g. '[status=2]')");
      } else {
         Optional var8 = Registry.ARENA_SELECTOR.get(new String(var4));
         if (!var8.isPresent()) {
            throw new ArenaPickerParseException("Unknown picker type \"" + new String(var4) + "\"");
         } else {
            return new ArenaPicker((ArenaSelector)((PluginEntry)var8.get()).get(), var5);
         }
      }
    } catch (Throwable _st) { throw ArenaPickerParser._sneakyThrow(_st); } }

   public void reset() {
      this.position = 0;
   }

   @Generated
   public int getPosition() {
      return this.position;
   }

   @Generated
   public void setPosition(int var1) {
      this.position = var1;
   }

   @SuppressWarnings("unchecked")
   private static <E extends Throwable> RuntimeException _sneakyThrow(Throwable _e) throws E {
      throw (E)_e;
   }
}
