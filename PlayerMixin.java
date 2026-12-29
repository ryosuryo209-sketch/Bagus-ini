package id.tierdisplay.mixin;

import id.tierdisplay.TierFormat;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Tier di atas kepala (nametag). */
@Mixin(Player.class)
public class PlayerMixin {
    @Inject(method = "getDisplayName", at = @At("RETURN"), cancellable = true)
    private void tierdisplay$nametag(CallbackInfoReturnable<Component> cir) {
        Player player = (Player) (Object) this;
        if (!player.level().isClientSide()) return;
        cir.setReturnValue(TierFormat.decorate(player.getGameProfile().name(), cir.getReturnValue()));
    }
}
