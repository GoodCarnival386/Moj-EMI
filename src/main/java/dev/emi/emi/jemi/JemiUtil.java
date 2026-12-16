package dev.emi.emi.jemi;

import com.google.common.collect.Sets;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.api.stack.EmiRegistryAdapter;
import dev.emi.emi.EmiPort;
import dev.emi.emi.platform.EmiAgnos;
import dev.emi.emi.registry.EmiTags;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.helpers.IPlatformFluidHelper;
import mezz.jei.api.ingredients.IIngredientHelper;
import mezz.jei.api.ingredients.IIngredientType;
import mezz.jei.api.ingredients.IIngredientTypeWithSubtypes;
import mezz.jei.api.ingredients.ITypedIngredient;
import mezz.jei.api.ingredients.subtypes.UidContext;
import mezz.jei.api.runtime.IIngredientManager;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.Fluid;
import org.jetbrains.annotations.Nullable;

public class JemiUtil {
   public static EmiIngredient getIngredient(List<ITypedIngredient<?>> ingredients) {
      return ingredients.isEmpty() ? EmiStack.EMPTY : EmiIngredient.of(ingredients.stream().map(JemiUtil::getStack).filter(i -> !i.isEmpty()).toList());
   }

   public static EmiStack getStack(Object ingredient) {
      if (ingredient == null) {
         return EmiStack.EMPTY;
      }
      var optional = JemiPlugin.runtime.getIngredientManager().getIngredientTypeChecked(ingredient);
      return optional.isPresent() ? getStack(optional.get(), ingredient) : new JemiUnknownStack(ingredient);
   }

   public static EmiStack getStack(ITypedIngredient<?> ingredient) {
      return getStack(ingredient.getType(), ingredient.getIngredient());
   }

   public static EmiStack getStack(IIngredientType<?> type, Object ingredient) {
      if (ingredient == null) {
         return EmiStack.EMPTY;
      }
      IIngredientManager im = JemiPlugin.runtime.getIngredientManager();
      IIngredientType<?> registeredType = resolveType(im, type);
      if (registeredType == null) {
         return new JemiUnknownStack(ingredient);
      }
      type = registeredType;
      if (type == VanillaTypes.ITEM_STACK) {
         return EmiStack.of((ItemStack)ingredient);
      }

      if (type == getFluidType()) {
         return EmiAgnos.createFluidStack(ingredient);
      }

      IIngredientHelper helper = im.getIngredientHelper(type);
      if (!helper.isValidIngredient(ingredient)) {
         return EmiStack.EMPTY;
      }

      Object base = null;
      Object uid = null;
      if (type instanceof IIngredientTypeWithSubtypes subtypeType) {
         // Keep subtype-specific ingredients in their original representation.
         if (JemiPlugin.hasSubtype.test(subtypeType, ingredient)) {
            return new JemiStack<>((IIngredientType<Object>)type, helper, im.getIngredientRenderer((IIngredientType<Object>)type), ingredient);
         }
         base = subtypeType.getBase(ingredient);
      } else {
         // A non-subtype ingredient's JEI UID is its canonical identity. It may itself
         // be a registry object, as with Mekanism's ChemicalStack -> Chemical mapping.
         uid = helper.getUid(ingredient, UidContext.Recipe);
         base = uid;
      }
      if (base != null) {
         EmiRegistryAdapter adapter = EmiTags.ADAPTERS_BY_CLASS.get(base.getClass());
         if (adapter != null) {
            if (adapter.getRegistry().getKey(base) != null && (uid == null || uid == base)) {
               EmiStack stack = adapter.of(base, EmiPort.emptyExtraData(), 1);
               if (!stack.isEmpty()) {
                  return stack;
               }
            }
         }
      }

      return new JemiStack<>((IIngredientType<Object>)type, helper, im.getIngredientRenderer((IIngredientType<Object>)type), ingredient);
   }

   @Nullable
   public static <T> IIngredientType<T> resolveType(IIngredientManager manager, IIngredientType<T> type) {
      if (manager.getRegisteredIngredientTypes().contains(type)) {
         return type;
      }
      return manager.<T>getIngredientTypeChecked(type.getIngredientClass())
         .filter(registered -> registered.getIngredientClass() == type.getIngredientClass())
         .orElse(null);
   }

   public static Optional<ITypedIngredient<?>> getTyped(EmiStack stack) {
      if (stack.isEmpty() || stack instanceof JemiUnknownStack) {
         return Optional.empty();
      } else if (stack.getKey() instanceof Fluid f) {
         return JemiPlugin.runtime
            .getIngredientManager()
            .createTypedIngredient(
               getFluidType(),
               getFluidHelper().create(f.builtInRegistryHolder(), stack.getAmount() == 0L ? 1000L : stack.getAmount(), stack.getComponentChanges())
            );
      } else {
         return stack instanceof JemiStack<?> js
            ? js.getTyped(JemiPlugin.runtime.getIngredientManager()).map(typed -> typed)
            : JemiPlugin.runtime.getIngredientManager().createTypedIngredient(VanillaTypes.ITEM_STACK, stack.getItemStack()).map(typed -> typed);
      }
   }

   public static IPlatformFluidHelper getFluidHelper() {
      return JemiPlugin.runtime.getJeiHelpers().getPlatformFluidHelper();
   }

   public static IIngredientType getFluidType() {
      return getFluidHelper().getFluidIngredientType();
   }

   public static Set<String> getHandledMods() {
      Set<String> set = Sets.newHashSet();

      for (String mod : EmiAgnos.getModsWithPlugins()) {
         set.add(mod);
      }

      return set;
   }
}
