package dev.fabled.mixin;

import dev.fabled.server.speech.VillagerSpeech;
import dev.fabled.speech.SpeechCategory;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.screen.MerchantScreenHandler;
import net.minecraft.village.Merchant;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MerchantScreenHandler.class)
abstract class MerchantSpeechMixin {
    @Shadow @Final private Merchant merchant;

    @Inject(method = "setRecipeIndex", at = @At("TAIL"))
    private void fabled$onUnavailableOffer(int index, CallbackInfo ci) {
        if (merchant instanceof VillagerEntity villager && index >= 0 && index < merchant.getOffers().size()
                && merchant.getOffers().get(index).isDisabled()) {
            VillagerSpeech.request(villager, SpeechCategory.UNAVAILABLE_TRADE);
        }
    }
}
