package com.github.eterdelta.broomsmod.mixin;

import com.github.eterdelta.broomsmod.entity.WoodenBroomEntity;
import com.mojang.authlib.GameProfile;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.player.ClientInput;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.player.Input;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LocalPlayer.class)
public class LocalPlayerMixin extends AbstractClientPlayer {
    @Shadow
    public ClientInput input;

    @Shadow
    private boolean handsBusy;

    public LocalPlayerMixin(ClientLevel clientLevel, GameProfile gameProfile) {
        super(clientLevel, gameProfile);
    }

    @Inject(at = @At("TAIL"), method = "rideTick()V")
    private void rideTick(CallbackInfo callbackInfo) {
        if (this.getVehicle() instanceof WoodenBroomEntity broomVehicle) {
            Input keys = this.input.keyPresses;
            broomVehicle.setInputs(keys.left(), keys.right(), keys.forward(), keys.backward(), keys.jump());
            this.handsBusy |= keys.left() || keys.right() || keys.forward() || keys.backward() || keys.jump();
        }
    }
}
