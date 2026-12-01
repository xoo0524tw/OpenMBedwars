package de.marcely.bedwars.compat.wrapper.spigot;

import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.NMSHelper;
import java.lang.reflect.Method;
import java.util.function.Function;
import lombok.Generated;
import org.bukkit.GameRule;
import org.bukkit.World;
import org.bukkit.command.CommandSender;
import de.marcely.bedwars.util.ReflectionUtil;
import de.marcely.bedwars.compat.wrapper.WWorld;

public final class WWorldSpigot implements WWorld {
   private static final WWorldSpigot.GameRuleAccessor<Boolean> IMMEDIATE_RESPAWN_RULE = WWorldSpigot.GameRuleAccessor.create(15, Boolean::parseBoolean, "doImmediateRespawn", "immediate_respawn");
   private static final WWorldSpigot.GameRuleAccessor<Boolean> LOCATOR_BAR_RULE = WWorldSpigot.GameRuleAccessor.create(21, 6, Boolean::parseBoolean, "locatorBar", "locator_bar");
   private static final WWorldSpigot.GameRuleAccessor<Boolean> MOB_GRIEFING_RULE = WWorldSpigot.GameRuleAccessor.create(Boolean::parseBoolean, "mobGriefing", "mob_griefing");
   private static final WWorldSpigot.GameRuleAccessor<Boolean> TNT_EXPLODES_RULE = WWorldSpigot.GameRuleAccessor.create(21, 5, Boolean::parseBoolean, "tntExplodes", "tnt_explodes");

   public boolean isImmediateRespawn(World var1) {
      if (IMMEDIATE_RESPAWN_RULE == null) {
         throw new UnsupportedOperationException();
      } else {
         return IMMEDIATE_RESPAWN_RULE.getValue(var1);
      }
   }

   public boolean isLocatorBarEnabled(World var1) {
      if (LOCATOR_BAR_RULE == null) {
         throw new UnsupportedOperationException();
      } else {
         return LOCATOR_BAR_RULE.getValue(var1);
      }
   }

   public void setMobGriefing(World var1, boolean var2) {
      MOB_GRIEFING_RULE.setValue(var1, var2);
   }

   public void setTntExplodes(World var1, boolean var2) {
      if (TNT_EXPLODES_RULE != null) {
         TNT_EXPLODES_RULE.setValue(var1, var2);
      }
   }

   public void sendMessage(CommandSender var1, String var2) {
      var1.sendMessage(var2);
   }

   public static WWorld create() {
      return new WWorldSpigot();
   }

   public interface GameRuleAccessor<T> {
      T getValue(World var1);

      void setValue(World var1, T var2);

      @Nullable
      static <T> WWorldSpigot.GameRuleAccessor<T> create(int var0, int var1, Function<String, T> var2, String var3, String var4) {
         return NMSHelper.get().getPatchVersion() < var1 ? null : create(var0, var2, var3, var4);
      }

      @Nullable
      static <T> WWorldSpigot.GameRuleAccessor<T> create(int var0, Function<String, T> var1, String var2, String var3) {
         return NMSHelper.get().getVersion() < var0 ? null : create(var1, var2, var3);
      }

      static <T> WWorldSpigot.GameRuleAccessor<T> create(Function<String, T> var0, String var1, String var2) {
         if (WWorldSpigot.GameRuleAccessor.LegacyGameRuleMethods.INSTANCE != null) {
            return new WWorldSpigot.GameRuleAccessor.a_<>(var0, var1);
         }

         String[] var3 = new String[]{var1, var2};

         for (String var7 : var3) {
            GameRule var8;
            try {
               var8 = GameRule.getByName(var7);
            } catch (IncompatibleClassChangeError var10) {
               var8 = (GameRule)ReflectionUtil.invokeStatic(GameRule.class, "getByName", String.class, var7);
            }

            if (var8 != null) {
               return new WWorldSpigot.GameRuleAccessor.ModernGameRuleAccessor<>(var8);
            }
         }

         throw new IllegalStateException("Couldn't find modern GameRule for names: " + String.join(", ", var3));
      }

      class a_<T> implements WWorldSpigot.GameRuleAccessor<T> {
         private final Function<String, T> parser;
         private final String ruleName;

         @Override
         public T getValue(World var1) {
            try {
               String var2 = (String)WWorldSpigot.GameRuleAccessor.LegacyGameRuleMethods.INSTANCE.getGameRuleValueMethod.invoke(var1, this.ruleName);
               return var2 != null ? this.parser.apply(var2) : null;
            } catch (Exception var3) {
               throw new RuntimeException(var3);
            }
         }

         @Override
         public void setValue(World var1, T var2) {
            try {
               WWorldSpigot.GameRuleAccessor.LegacyGameRuleMethods.INSTANCE.setGameRuleValueMethod.invoke(var1, this.ruleName, var2.toString());
            } catch (Exception var4) {
               throw new RuntimeException(var4);
            }
         }

         @Generated
         public a_(Function<String, T> var1, String var2) {
            this.parser = var1;
            this.ruleName = var2;
         }
      }

      class LegacyGameRuleMethods {
         public static final WWorldSpigot.GameRuleAccessor.LegacyGameRuleMethods INSTANCE = initLegacy();
         public final Method getGameRuleValueMethod;
         public final Method setGameRuleValueMethod;

         @Nullable
         private static WWorldSpigot.GameRuleAccessor.LegacyGameRuleMethods initLegacy() {
            try {
               if (NMSHelper.get().getVersion() < 13) {
                  throw new IllegalStateException();
               }

               Class.forName("org.bukkit.GameRule");
               return null;
            } catch (Exception var3) {
               Method var1 = ReflectionUtil.getDeclaredMethodOrNull(World.class, "getGameRuleValue", new Class[]{String.class});
               Method var2 = ReflectionUtil.getDeclaredMethodOrNull(World.class, "setGameRuleValue", new Class[]{String.class, String.class});
               return new WWorldSpigot.GameRuleAccessor.LegacyGameRuleMethods(var1, var2);
            }
         }

         @Generated
         public LegacyGameRuleMethods(Method var1, Method var2) {
            this.getGameRuleValueMethod = var1;
            this.setGameRuleValueMethod = var2;
         }
      }

      class ModernGameRuleAccessor<T> implements WWorldSpigot.GameRuleAccessor<T> {
         private final GameRule<T> gameRule;

         @Override
         public T getValue(World var1) {
            return (T)var1.getGameRuleValue(this.gameRule);
         }

         @Override
         public void setValue(World var1, T var2) {
            var1.setGameRule(this.gameRule, var2);
         }

         @Generated
         public ModernGameRuleAccessor(GameRule<T> var1) {
            this.gameRule = var1;
         }
      }
   }
}
