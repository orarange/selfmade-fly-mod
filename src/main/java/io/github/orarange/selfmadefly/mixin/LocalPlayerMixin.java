package io.github.orarange.selfmadefly.mixin;

import io.github.orarange.selfmadefly.SelfmadeFly;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * サーバーに位置を送るところ（LocalPlayer.sendPosition）の「地面にいる」だけを変える。
 * この mod で飛んでいるあいだは「地面にいる」にして、降りたときの落下のダメージを受けないようにする。
 * 位置・向き・速さには、さわらない。
 */
@Mixin(LocalPlayer.class)
public abstract class LocalPlayerMixin {
    @Redirect(
            method = "sendPosition",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;onGround()Z"))
    private boolean selfmadeFly$reportedOnGround(LocalPlayer self) {
        return SelfmadeFly.STATE.reportedOnGround(self.onGround(), self.getAbilities().flying);
    }
}
