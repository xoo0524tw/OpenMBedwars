package de.marcely.bedwars.gui.arenas;

import de.marcely.bedwars.api.arena.picker.condition.ArenaConditionGroup;
import de.marcely.bedwars.api.exception.ArenaConditionParseException;
import de.marcely.bedwars.api.world.hologram.HologramControllerType;
import de.marcely.bedwars.api.world.hologram.controller.ArenasGUIController;
import de.marcely.bedwars.libraries.com.google.gson.JsonObject;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.LazyReference;
import de.marcely.bedwars.tools.Validate;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import lombok.Generated;
import org.bukkit.entity.Player;
import de.marcely.bedwars.arena.picker.ArenaConditionParser;
import de.marcely.bedwars.core.Registry;
import de.marcely.bedwars.core.Service;
import de.marcely.bedwars.hologram.packet.PacketHologramController;
import de.marcely.bedwars.message.Message;
import de.marcely.bedwars.message.Messages;

public final class ArenasGUIOpenerController extends PacketHologramController implements ArenasGUIController {
   private String layoutId = "";
   private String name = "";
   private LazyReference<ArenaConditionGroup> arenasCondition;
   private String arenasConditionRaw;

   @Override
   public HologramControllerType getType() {
      return HologramControllerType.ARENASGUI_OPENER;
   }

   @Override
   public void handleInteract(Player var1) {
      ArenasGUILayout var2 = (ArenasGUILayout)Registry.ARENAS_GUI_LAYOUT.get(this.layoutId).orElse(null);
      if (var2 == null) {
         Message.of(Messages.Unknown_Layout).withPlaceholder("layout", this.layoutId).send(var1);
      } else {
         ArenaConditionGroup var3 = null;
         if (this.arenasCondition != null) {
            try {
               var3 = (ArenaConditionGroup)this.arenasCondition.get();
            } catch (RuntimeException var6) {
               ArenaConditionParseException var5 = (ArenaConditionParseException)var6.getCause();
               Message.of(Messages.Error_Occurred_Syntax).withPlaceholder("message", var5.getMessage()).send(var1);
               return;
            }
         }

         Service.arenasGUIRenderer.openGUI(var1, var2, var3);
      }
   }

   @Override
   public void applyProperties() {
      this.getHologramImpl().setDisplayName(this.name);
   }

   @Override
   public void serialize(JsonObject var1) {
      var1.addProperty("layout-id", this.layoutId);
      var1.addProperty("name-base64", Base64.getEncoder().encodeToString(this.name.getBytes(StandardCharsets.UTF_8)));
      if (this.arenasConditionRaw != null) {
         var1.addProperty("condition", this.arenasConditionRaw);
      }
   }

   @Override
   public void deserialize(JsonObject var1) {
      this.layoutId = var1.get("layout-id").getAsString();
      if (var1.has("name")) {
         this.name = var1.get("name").getAsString();
      } else if (var1.has("name-base64")) {
         this.name = new String(Base64.getDecoder().decode(var1.get("name-base64").getAsString().getBytes()), StandardCharsets.UTF_8);
      } else {
         this.name = "Nameless Holo";
      }

      if (var1.has("condition")) {
         this.setArenasConditionRaw(var1.get("condition").getAsString());
      }
   }

   public void setLayoutId(String var1) {
      Validate.notNull(var1, "layoutId");
      this.layoutId = var1;
   }

   public void setName(String var1) {
      Validate.notNull(var1, "name");
      this.name = var1;
   }

   public void setArenasCondition(@Nullable ArenaConditionGroup var1) {
      if (var1 != null) {
         this.arenasCondition = new LazyReference(() -> var1);
         this.arenasConditionRaw = var1.toString();
      } else {
         this.arenasCondition = null;
         this.arenasConditionRaw = null;
      }
   }

   public void setArenasConditionRaw(@Nullable String var1) {
      if (var1 != null) {
         this.arenasCondition = new LazyReference(() -> {
            try { if (false) throw (ArenaConditionParseException)null;
               return new ArenaConditionParser().parse(var1);
            } catch (ArenaConditionParseException var2) {
               throw new RuntimeException(var2);
            }
         });
         this.arenasConditionRaw = var1;
      } else {
         this.arenasCondition = null;
         this.arenasConditionRaw = null;
      }
   }

   @Generated
   public String getLayoutId() {
      return this.layoutId;
   }

   @Generated
   public String getName() {
      return this.name;
   }

   @Generated
   public LazyReference<ArenaConditionGroup> getArenasCondition() {
      return this.arenasCondition;
   }
}
