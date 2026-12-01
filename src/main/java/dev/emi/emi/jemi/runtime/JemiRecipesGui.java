package dev.emi.emi.jemi.runtime;

import dev.emi.emi.api.EmiApi;
import dev.emi.emi.api.recipe.EmiRecipeCategory;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.jemi.JemiUtil;
import dev.emi.emi.screen.RecipeScreen;
import java.util.List;
import java.util.Optional;
import mezz.jei.api.ingredients.IIngredientType;
import mezz.jei.api.ingredients.ITypedIngredient;
import mezz.jei.api.recipe.IFocus;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import mezz.jei.api.runtime.IRecipesGui;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;

public class JemiRecipesGui implements IRecipesGui {
   private List<IFocus<?>> focuses = List.of();
   private RecipeScreen focusedScreen;
   private RecipeScreen screen() { return Minecraft.getInstance().screen instanceof RecipeScreen s ? s : null; }
   public boolean isOpen() { return screen() != null; }
   public int getPageIndex() { return isOpen() ? screen().getPageIndex() : -1; }
   public int getPageCount() { return isOpen() ? screen().getPageCount() : 0; }
   public List<IFocus<?>> getFocuses() { return isOpen() && screen() == focusedScreen ? focuses : List.of(); }
   public List<IRecipeCategory<?>> getRecipeCategories() {
      return !isOpen() ? List.of() : screen().getOpenCategories().stream().map(dev.emi.emi.jemi.JemiPlugin::jeiCategory).filter(java.util.Objects::nonNull).toList();
   }
   public Optional<IRecipeCategory<?>> getSelectedRecipeCategory() {
      return isOpen() && getPageCount() > 0 ? Optional.ofNullable(dev.emi.emi.jemi.JemiPlugin.jeiCategory(screen().getFocusedCategory())) : Optional.empty();
   }
   public boolean setRecipeCategory(RecipeType<?> type) {
      if (isOpen()) for (var category : screen().getOpenCategories()) {
         var jei = dev.emi.emi.jemi.JemiPlugin.jeiCategory(category);
         if (jei != null && type.equals(jei.getRecipeType())) { screen().focusCategory(category); return true; }
      }
      return false;
   }
   public List<mezz.jei.api.gui.IRecipeLayoutDrawable<?>> getVisibleRecipeLayouts() {
      if (!isOpen()) return List.of();
      var layouts = new java.util.ArrayList<mezz.jei.api.gui.IRecipeLayoutDrawable<?>>();
      for (var widget : screen().getVisibleWidgets()) {
         if (widget instanceof dev.emi.emi.jemi.JemiRecipe<?>.JemiWidget w && w.layout() != null) {
            layouts.add(w.layout());
         }
      }
      return List.copyOf(layouts);
   }
   public void show(List<IFocus<?>> focuses) {
      for (IFocus<?> focus : focuses) {
         EmiStack stack = JemiUtil.getStack(focus.getTypedValue());
         if (!stack.isEmpty()) {
            RecipeIngredientRole role = focus.getRole();
            if (role == RecipeIngredientRole.OUTPUT) {
               EmiApi.displayRecipes(stack);
            } else {
               EmiApi.displayUses(stack);
            }
         }
      }
      this.focuses = List.copyOf(focuses);
      focusedScreen = screen();
   }

   public void showTypes(List<RecipeType<?>> recipeTypes) {
      focusedScreen = null;
      for (RecipeType<?> type : recipeTypes) {
         for (EmiRecipeCategory category : EmiApi.getRecipeManager().getCategories()) {
            if (category.getId().equals(type.getUid())) {
               EmiApi.displayRecipeCategory(category);
            }
         }
      }
   }

   public <T> void showRecipes(IRecipeCategory<T> recipeCategory, List<T> recipes, List<IFocus<?>> focuses) {
      this.showTypes(List.of(recipeCategory.getRecipeType()));
   }

   public <T> Optional<T> getIngredientUnderMouse(IIngredientType<T> ingredientType) {
      Minecraft client = Minecraft.getInstance();
      if (client.screen instanceof RecipeScreen screen) {
         EmiIngredient stack = screen.getHoveredStack();
         if (!stack.isEmpty()) {
            Optional<ITypedIngredient<?>> opt = JemiUtil.getTyped(stack.getEmiStacks().get(0));
            if (opt.isPresent()) {
               return opt.get().getIngredient(ingredientType);
            }
         }
      }

      return Optional.empty();
   }

   public Optional<Screen> getParentScreen() {
      return isOpen() ? Optional.ofNullable(screen().old) : Optional.empty();
   }
}
