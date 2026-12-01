package de.marcely.bedwars.gui.item;

import de.marcely.bedwars.api.arena.ArenaStatus;
import de.marcely.bedwars.api.arena.Team;
import de.marcely.bedwars.api.world.hologram.HologramControllerType;
import de.marcely.bedwars.libraries.com.google.gson.JsonObject;
import de.marcely.bedwars.tools.Validate;
import lombok.Generated;
import org.bukkit.entity.Player;
import de.marcely.bedwars.arena.Arena;
import de.marcely.bedwars.core.Service;
import de.marcely.bedwars.hologram.packet.PacketHologramController;
import de.marcely.bedwars.message.Message;
import de.marcely.bedwars.message.Messages;

public final class TeamSelectorController extends PacketHologramController implements de.marcely.bedwars.api.world.hologram.controller.TeamSelectorController {
   private Team team = Team.PINK;

   @Override
   public HologramControllerType getType() {
      return HologramControllerType.TEAM_SELECTOR;
   }

   @Override
   public void handleInteract(Player var1) {
      Arena var2 = Service.arenasContainer.getArenaByPlayer(var1);
      if (var2 != null && var2.getStatus() == ArenaStatus.LOBBY) {
         var2.getPlayersHandler().selectTeam(var1, this.team);
      } else {
         Message.of(Messages.Not_Ingame).send(var1);
      }
   }

   @Override
   public void applyProperties() {
      this.getHologramImpl().setDisplayName(this.team.getBungeeChatColor() + this.team.getDisplayName());
   }

   @Override
   public void serialize(JsonObject var1) {
      var1.addProperty("team", this.team.name());
   }

   @Override
   public void deserialize(JsonObject var1) {
      this.team = Team.getByName(var1.get("team").getAsString());
      if (this.team == null) {
         throw new NullPointerException("Unknown team");
      }
   }

   public void setTeam(Team var1) {
      Validate.notNull(var1, "team");
      this.team = var1;
   }

   @Generated
   public Team getTeam() {
      return this.team;
   }
}
