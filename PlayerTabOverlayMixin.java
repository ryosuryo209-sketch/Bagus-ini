package id.tierdisplay.mixin;

import id.tierdisplay.TierFormat;
import net.minecraft.client.gui.components.PlayerTabOverlay;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Tier di daftar TAB. */
@Mixin(PlayerTabOverlay.class)
public class PlayerTabOverlayMixin {
    @Inject(method = "getNameForDisplay", at = @At("RETURN"), cancellable = true)
    private void tierdisplay$tab(PlayerInfo info, CallbackInfoReturnable<Component> cir) {
        cir.setReturnValue(TierFormat.decorate(info.getProfile().name(), cir.getReturnValue()));
    }
}
