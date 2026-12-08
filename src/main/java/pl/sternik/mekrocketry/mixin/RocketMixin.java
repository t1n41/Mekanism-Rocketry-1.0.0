package pl.sternik.mekrocketry.mixin;

import earth.terrarium.adastra.common.entities.vehicles.Rocket;
import earth.terrarium.botarium.common.fluid.base.FluidContainer;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pl.sternik.mekrocketry.common.launchpad.RocketPower;

@Mixin(value = Rocket.class, remap = false)
public abstract class RocketMixin {

    /** No fuelling with buckets from the rocket inventory: fuel comes only from the Mekanism launch pad. */
    @Redirect(method = {"tick", "m_8119_"}, require = 0,
          at = @At(value = "INVOKE", target = "Learth/terrarium/adastra/common/utils/FluidUtils;moveItemToContainer(Lnet/minecraft/world/Container;Learth/terrarium/botarium/common/fluid/base/FluidContainer;III)V"))
    private void mekrocketry$noBucketFuel(Container container, FluidContainer fluids, int from, int to, int tank) {
    }

    @Redirect(method = {"tick", "m_8119_"}, require = 0,
          at = @At(value = "INVOKE", target = "Learth/terrarium/adastra/common/utils/FluidUtils;moveContainerToItem(Lnet/minecraft/world/Container;Learth/terrarium/botarium/common/fluid/base/FluidContainer;III)V"))
    private void mekrocketry$noBucketDrain(Container container, FluidContainer fluids, int from, int to, int tank) {
    }

    /** The rocket also needs energy to launch. */
    @Inject(method = "initiateLaunchSequence", at = @At("HEAD"), cancellable = true)
    private void mekrocketry$needEnergy(CallbackInfo ci) {
        Rocket self = (Rocket) (Object) this;
        if (self.level().isClientSide) {
            return;
        }
        long need = RocketPower.required(self);
        long have = RocketPower.stored(self);
        if (have < need) {
            ci.cancel();
            for (var e : self.getPassengers()) {
                if (e instanceof Player p) {
                    p.displayClientMessage(Component.literal(String.format("Not enough energy: %,d / %,d FE. Charge the rocket on a Mekanism launch pad.", have, need))
                          .withStyle(ChatFormatting.RED), true);
                }
            }
            return;
        }
        RocketPower.set(self, have - need);
    }
}
