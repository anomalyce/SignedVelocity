package io.github._4drian3d.signedvelocity.fabric.mixins;

import io.github._4drian3d.signedvelocity.shared.PropertyHolder;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.server.players.PlayerList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = PlayerList.class, priority = 1)
public abstract class PlayerListSystemMessageMixin {
    private static final boolean SUPPRESS_JOIN_LEAVE_MESSAGES = PropertyHolder.readBoolean(
            "io.github._4drian3d.signedvelocity.suppressVanillaJoinLeaveMessages",
            true
    );

    @Inject(
            method = "broadcastSystemMessage(Lnet/minecraft/network/chat/Component;Z)V",
            at = @At("HEAD"),
            cancellable = true
    )
    public void signedVelocity$suppressJoinLeaveMessages(
            Component component,
            boolean overlay,
            CallbackInfo ci
    ) {
        if (!SUPPRESS_JOIN_LEAVE_MESSAGES) {
            return;
        }
        if (component.getContents() instanceof TranslatableContents translatable
                && isJoinLeaveTranslation(translatable.getKey())) {
            ci.cancel();
        }
    }

    private static boolean isJoinLeaveTranslation(final String key) {
        return key.equals("multiplayer.player.joined")
                || key.equals("multiplayer.player.joined.renamed")
                || key.equals("multiplayer.player.left");
    }
}
