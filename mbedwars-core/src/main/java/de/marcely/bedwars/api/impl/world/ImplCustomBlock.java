package de.marcely.bedwars.api.impl.world;

import de.marcely.bedwars.api.world.block.BlockType;
import de.marcely.bedwars.api.world.block.CustomBlock;
import de.marcely.bedwars.api.world.block.CustomBlock.Handler;
import de.marcely.bedwars.libraries.com.google.gson.JsonObject;
import de.marcely.bedwars.tools.Validate;
import lombok.Generated;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerInteractEvent;

public final class ImplCustomBlock extends ImplSpecialBlock implements CustomBlock {
   private String id = "bedwars:undefined_custom_block";
   private Handler handler;

   public ImplCustomBlock(ImplWorldStorage var1, int var2, short var3, int var4) {
      super(var1, var2, var3, var4);
   }

   public BlockType getType() {
      return BlockType.CUSTOM;
   }

   public void setId(String var1) {
      Validate.notNull(var1, "id");
      this.id = var1;
   }

   public void update() {
      if (this.handler != null) {
         this.handler.update(this);
      }
   }

   public void onInteract(Player var1, PlayerInteractEvent var2) {
      if (this.handler != null) {
         this.handler.onInteract(this, var1, var2);
      }
   }

   @Override
   public void deserializeData(JsonObject var1) {
      this.id = var1.get("id").getAsString();
      if (this.handler != null && var1.has("storage")) {
         this.handler.load(this, var1.getAsJsonObject("storage"));
      }
   }

   @Override
   public void serializeData(JsonObject var1) {
      var1.addProperty("id", this.id);
      if (this.handler != null) {
         JsonObject var2 = new JsonObject();
         this.handler.save(this, var2);
         var1.add("storage", var2);
      }
   }

   @Generated
   public String getId() {
      return this.id;
   }

   @Generated
   public Handler getHandler() {
      return this.handler;
   }

   @Generated
   public void setHandler(Handler var1) {
      this.handler = var1;
   }
}
