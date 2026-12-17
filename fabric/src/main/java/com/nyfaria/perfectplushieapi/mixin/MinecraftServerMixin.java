package com.nyfaria.perfectplushieapi.mixin;

import com.nyfaria.perfectplushieapi.init.PlushieBlockEntityInit;
import com.nyfaria.perfectplushieapi.init.PlushieBlockEntityInitState;
import net.minecraft.core.MappedRegistry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.MinecraftServer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MinecraftServer.class)
public class MinecraftServerMixin {
    @Inject(at = @At(value = "INVOKE", target = "Lnet/minecraft/server/MinecraftServer;buildServerStatus()Lnet/minecraft/network/protocol/status/ServerStatus;", ordinal = 0), method = "runServer")
    private void afterSetupServer(CallbackInfo info) {
        // Consumer mods can register the block entity types at the correct time by
        // initializing PlushieBlockEntityInit at the end of their block
        // registration. In that case the registry has not been touched here and
        // this fallback must be skipped: on 1.21.1 the un-freeze hack below no
        // longer re-enables intrusive holders and would throw "This registry
        // can't create intrusive holders".
        if (PlushieBlockEntityInitState.isLoaded()) {
            return;
        }
        ((MappedRegistry)BuiltInRegistries.BLOCK_ENTITY_TYPE).frozen = false;
        PlushieBlockEntityInit.loadClass();
        BuiltInRegistries.BLOCK_ENTITY_TYPE.freeze();
    }
}
