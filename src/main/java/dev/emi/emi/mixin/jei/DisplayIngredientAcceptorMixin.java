package dev.emi.emi.mixin.jei;

import dev.emi.emi.jemi.JemiUtil;
import java.util.Collections;
import java.util.List;
import mezz.jei.api.ingredients.IIngredientType;
import mezz.jei.api.ingredients.ITypedIngredient;
import mezz.jei.api.runtime.IIngredientManager;
import mezz.jei.common.ingredients.TypedIngredient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Pseudo
@Mixin(targets = {
   "mezz.jei.library.ingredients.DisplayIngredientAcceptor",
   "mezz.jei.library.ingredients.SimpleIngredientAcceptor"
}, remap = false)
public class DisplayIngredientAcceptorMixin {
   @Redirect(method = {"addIngredientInternal", "addIngredient"}, require = 0, at = @At(value = "INVOKE", target =
      "Lmezz/jei/common/ingredients/TypedIngredient;createAndFilterInvalid(Lmezz/jei/api/runtime/IIngredientManager;Lmezz/jei/api/ingredients/IIngredientType;Ljava/lang/Object;Z)Lmezz/jei/api/ingredients/ITypedIngredient;"))
   private <T> ITypedIngredient<?> emi$resolveIngredient(IIngredientManager manager, IIngredientType<T> type, T ingredient, boolean normalize) {
      if (ingredient == null) {
         return null;
      }
      // JEI uses null for an invalid/empty variant. Keep collecting subsequent slots for its index.
      IIngredientType<T> registered = JemiUtil.resolveType(manager, type);
      return registered == null ? null : TypedIngredient.createAndFilterInvalid(manager, registered, ingredient, normalize);
   }

   @Redirect(method = "addIngredients", require = 0, at = @At(value = "INVOKE", target =
      "Lmezz/jei/common/ingredients/TypedIngredient;createAndFilterInvalidList(Lmezz/jei/api/runtime/IIngredientManager;Lmezz/jei/api/ingredients/IIngredientType;Ljava/util/List;Z)Ljava/util/List;"))
   private <T> List<ITypedIngredient<T>> emi$resolveIngredients(IIngredientManager manager, IIngredientType<T> type, List<T> ingredients, boolean normalize) {
      IIngredientType<T> registered = JemiUtil.resolveType(manager, type);
      return registered == null ? Collections.nCopies(ingredients.size(), null)
         : TypedIngredient.createAndFilterInvalidList(manager, registered, ingredients, normalize);
   }

   @Redirect(method = "addIngredientsUnsafe", require = 0, at = @At(value = "INVOKE", target =
      "Lmezz/jei/common/ingredients/TypedIngredient;createAndFilterInvalid(Lmezz/jei/api/runtime/IIngredientManager;Ljava/lang/Object;Z)Lmezz/jei/api/ingredients/ITypedIngredient;"))
   private ITypedIngredient<?> emi$resolveUntypedIngredient(IIngredientManager manager, Object ingredient, boolean normalize) {
      if (ingredient == null) {
         return null;
      }
      return manager.getIngredientTypeChecked(ingredient)
         .map(type -> TypedIngredient.createAndFilterInvalid(manager, type, ingredient, normalize)).orElse(null);
   }
}