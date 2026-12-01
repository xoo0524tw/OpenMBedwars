package de.marcely.bedwars.nms.v1_26_R1_3;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.protocol.game.ClientboundMoveEntityPacket;
import net.minecraft.network.protocol.game.VecDelta;
import net.minecraft.network.protocol.game.ClientboundMoveEntityPacket.Pos;
import net.minecraft.network.protocol.game.ClientboundMoveEntityPacket.PosRot;
import net.minecraft.network.protocol.game.VecDelta.Linear;
import net.minecraft.network.protocol.game.VecDelta.Stepped;
import net.minecraft.network.protocol.game.VecDelta.Stepped.DeltaStep;
import net.minecraft.util.Mth;

public final class HelperR1_26_3 {
   public static Object stripYDeltaPacket(Object var0, int var1) {
      ClientboundMoveEntityPacket var2 = (ClientboundMoveEntityPacket)var0;
      if (!var2.hasPosition()) {
         return var2;
      }

      VecDelta var3 = var2.getPositionDelta();
      Object var4;
      if (var3 instanceof Linear) {
         Linear var5 = (Linear)var3;
         var4 = new Linear(var5.xa(), (short)0, var5.za());
      } else {
         if (!(var3 instanceof Stepped)) {
            return var2;
         }

         List<DeltaStep> var9 = ((Stepped)var3).steps();
         ArrayList var6 = new ArrayList(var9.size());

         for (DeltaStep var8 : var9) {
            var6.add(new DeltaStep(var8.xa(), (short)0, var8.za(), var8.ticks()));
         }

         var4 = new Stepped(var6);
      }

      return var2.hasRotation()
         ? new PosRot(var1, (VecDelta)var4, Mth.packDegrees(var2.getYRot()), Mth.packDegrees(var2.getXRot()), var2.isOnGround())
         : new Pos(var1, (VecDelta)var4, var2.isOnGround());
   }
}
