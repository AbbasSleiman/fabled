package dev.fabled.mixin;

import dev.fabled.server.speech.VillagerSpeech;
import dev.fabled.speech.SpeechCategory;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.village.TradeOffer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(VillagerEntity.class)
abstract class VillagerSpeechMixin {
    @Inject(method = "setCustomer", at = @At("TAIL"))
    private void fabled$onTrading(PlayerEntity customer, CallbackInfo ci) {
        if (customer != null) {
            VillagerSpeech.request((VillagerEntity) (Object) this, SpeechCategory.TRADING);
        }
    }

    @Inject(method = "afterUsing", at = @At("TAIL"))
    private void fabled$onTradeCompleted(TradeOffer offer, CallbackInfo ci) {
        VillagerSpeech.request((VillagerEntity) (Object) this, SpeechCategory.SUCCESSFUL_TRADE);
    }

    @Inject(method = "playWorkSound", at = @At("TAIL"))
    private void fabled$onWork(CallbackInfo ci) {
        VillagerSpeech.request((VillagerEntity) (Object) this, SpeechCategory.WORKING);
    }
}
