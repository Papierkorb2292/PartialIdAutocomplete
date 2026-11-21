package net.papierkorb2292.partial_id_autocomplete.client.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.brigadier.suggestion.Suggestions;
import net.minecraft.client.gui.components.CommandSuggestions;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.commands.SuggestionBox;
import net.papierkorb2292.partial_id_autocomplete.PartialIdGenerator;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

import java.util.concurrent.CompletableFuture;

@Mixin(CommandSuggestions.class)
public class CommandSuggestionsMixin {

    @Shadow @Final
    private EditBox input;

    // Uses WrapOperation such that CommandCrafter can specify an order that wraps around this,
    // so that partial id suggestions are not generated for custom suggestions, which should already have them
    @WrapOperation(
            method = "updateCommandInfo",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/commands/SuggestionBox$Result;computeSuggestions(I)Ljava/util/concurrent/CompletableFuture;"
            )
    )
    private CompletableFuture<Suggestions> partial_id_autocomplete$addPartialIdSuggestions(SuggestionBox.Result instance, int cursorPosition, Operation<CompletableFuture<Suggestions>> original) {
        var suggestionsFuture = original.call(instance, cursorPosition);
        return suggestionsFuture.thenApply(suggestions -> {
            if(!PartialIdGenerator.areSuggestionsIds(suggestions))
                return suggestions;
            return new PartialIdGenerator(suggestions).getCompleteSuggestions(input.getValue().substring(suggestions.getRange().getStart()), true);
        });
    }
}
