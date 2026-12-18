package me.stellarletter.worldsi18n.mixin;

import me.stellarletter.worldsi18n.WorldsText;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 在服务端把发给玩家的 mc-worlds 文本解析成中文成品后再下发。
 *
 * <p>只拦截 {@code sendSystemMessage(Component, boolean)} 这一个重载：{@code sendSystemMessage(Component)}
 * 与 {@code sendOverlayMessage(Component)} 内部都会转调它，所以聊天栏、动作栏（overlay）都覆盖到，
 * 且不会对同一份文本处理两遍。</p>
 */
@Mixin(ServerPlayer.class)
public abstract class ServerPlayerMixin {

    @Inject(method = "sendSystemMessage(Lnet/minecraft/network/chat/Component;Z)V", at = @At("HEAD"), cancellable = true)
    private void worldsi18n$sendWorldsText(Component message, boolean actionBar, CallbackInfo ci) {
        Component localized = WorldsText.localize(message);
        if (localized != null) {
            ((ServerPlayer) (Object) this).sendSystemMessage(localized, actionBar);
            ci.cancel();
        }
    }
}
