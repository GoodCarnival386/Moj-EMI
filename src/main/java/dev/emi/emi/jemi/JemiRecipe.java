package dev.emi.emi.jemi;

import com.google.common.collect.Lists;
import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.platform.InputConstants.Type;
import dev.emi.emi.EmiPort;
import dev.emi.emi.EmiUtil;
import dev.emi.emi.api.recipe.EmiRecipe;
import dev.emi.emi.api.recipe.EmiRecipeCategory;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.api.widget.Bounds;
import dev.emi.emi.api.widget.Widget;
import dev.emi.emi.api.widget.WidgetHolder;
import dev.emi.emi.jemi.impl.JemiIngredientAcceptor;
import dev.emi.emi.jemi.impl.JemiFallbackExtras;
import mezz.jei.api.gui.widgets.ISlottedRecipeWidget;
import mezz.jei.api.gui.widgets.IRecipeExtrasBuilder;
import dev.emi.emi.jemi.impl.JemiRecipeLayoutBuilder;
import dev.emi.emi.jemi.impl.JemiRecipeSlot;
import dev.emi.emi.jemi.impl.JemiRecipeSlotBuilder;
import dev.emi.emi.jemi.impl.JemiRecipeSlotsView;
import dev.emi.emi.jemi.impl.JemiTooltipBuilder;
import dev.emi.emi.jemi.widget.JemiSlotWidget;
import dev.emi.emi.jemi.widget.JemiTankWidget;
import dev.emi.emi.runtime.EmiDrawContext;
import dev.emi.emi.runtime.EmiLog;
import dev.emi.emi.screen.EmiScreenManager;
import java.util.List;
import mezz.jei.api.gui.IRecipeLayoutDrawable;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.category.IRecipeCategory;
import mezz.jei.library.focus.FocusGroup;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.material.Fluid;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.transformer.throwables.MixinTransformerError;

public class JemiRecipe<T> implements EmiRecipe {
   private static boolean jeiLayoutUnavailable;
   private final JemiRecipeLayoutBuilder builder;
   private final boolean hasUnknownIngredients;
   public List<EmiIngredient> inputs = Lists.newArrayList();
   public List<EmiIngredient> catalysts = Lists.newArrayList();
   public List<EmiStack> outputs = Lists.newArrayList();
   public EmiRecipeCategory recipeCategory;
   public ResourceLocation originalId;
   public ResourceLocation id;
   public IRecipeCategory<T> category;
   public T recipe;
   public boolean allowTree = true;

   public JemiRecipe(EmiRecipeCategory recipeCategory, IRecipeCategory<T> category, T recipe) {
      this.recipeCategory = recipeCategory;
      this.category = category;
      this.recipe = recipe;
      this.originalId = category.getRegistryName(recipe);
      if (this.originalId != null) {
         this.id = EmiPort.id("jei", "/" + EmiUtil.subId(this.originalId));
      }

      builder = new JemiRecipeLayoutBuilder();
      category.setRecipe(builder, recipe, JemiPlugin.runtime.getJeiHelpers().getFocusFactory().getEmptyFocusGroup());
      hasUnknownIngredients = builder.ingredients.stream().anyMatch(JemiIngredientAcceptor::hasUnknownIngredients);
      this.allowTree = !hasUnknownIngredients;

      for (JemiRecipeSlotBuilder jrsb : builder.slots) {
         try {
            jrsb.acceptor.coerceStacks(jrsb.tooltipCallback, jrsb.renderers);
         } catch (RuntimeException | LinkageError | MixinTransformerError e) {
            EmiLog.LOG.debug("[JEMI] Could not derive ingredient amounts from the tooltip for {}", recipeCategory.getId(), e);
         }
      }

      for (JemiIngredientAcceptor acceptor : builder.ingredients) {
         EmiIngredient stack = acceptor.build();
         if (acceptor.role == RecipeIngredientRole.INPUT) {
            this.inputs.add(stack);
         } else if (acceptor.role == RecipeIngredientRole.CATALYST) {
            this.catalysts.add(stack);
         } else if (acceptor.role == RecipeIngredientRole.OUTPUT) {
            if (stack.getEmiStacks().size() > 1) {
               this.allowTree = false;
            }

            this.outputs.addAll(stack.getEmiStacks());
         }
      }
   }

   @Override
   public EmiRecipeCategory getCategory() {
      return this.recipeCategory;
   }

   @Nullable
   @Override
   public RecipeHolder<?> getBackingRecipe() {
      return EmiPort.getRecipe(this.originalId);
   }

   @Nullable
   @Override
   public ResourceLocation getId() {
      return this.id;
   }

   @Override
   public List<EmiIngredient> getInputs() {
      return this.inputs;
   }

   @Override
   public List<EmiIngredient> getCatalysts() {
      return this.catalysts;
   }

   @Override
   public List<EmiStack> getOutputs() {
      return this.outputs;
   }

   @Override
   public int getDisplayWidth() {
      return this.category.getWidth();
   }

   @Override
   public int getDisplayHeight() {
      return this.category.getHeight();
   }

   @Override
   public boolean supportsRecipeTree() {
      return this.allowTree && EmiRecipe.super.supportsRecipeTree();
   }

   @Override
   public void addWidgets(WidgetHolder widgets) {
      List<JemiRecipeSlot> slots = builder.slots.stream().map(JemiRecipeSlot::new).toList();
      IRecipeLayoutDrawable<T> layout = createJeiLayout();
      for (JemiRecipeSlot slot : slots) {
         // Construct the slot widget before exposing the fallback view to JEI callbacks.
         if (slot.tankInfo != null && slot.stack.getEmiStacks().stream().anyMatch(stack -> stack.getKey() instanceof Fluid)) {
            new JemiTankWidget(slot, this);
         } else {
            new JemiSlotWidget(slot, this);
         }
      }
      var page = new JemiWidget(0, 0, getDisplayWidth(), getDisplayHeight(), new JemiRecipeSlotsView(slots), layout);
      boolean[] owned = new boolean[slots.size()];
      try {
         if (layout instanceof IRecipeExtrasBuilder extras) {
            var remaining = extras.getRecipeSlots().getSlots();
            var all = layout.getRecipeSlotsView().getSlotViews();
            if (all.size() == slots.size()) {
               for (int i = 0; i < slots.size(); i++) owned[i] = !remaining.contains(all.get(i));
            }
         } else if (layout == null && !hasUnknownIngredients) {
            page.extras = JemiFallbackExtras.create(category, recipe, slots);
            for (int i = 0; i < slots.size(); i++) owned[i] = page.extras.owns(i);
         }
      } catch (RuntimeException | LinkageError | MixinTransformerError e) {
         EmiLog.LOG.debug("[JEMI] Could not collect extra widgets for {}", recipeCategory.getId(), e);
      }
      widgets.add(page);
      for (int i = 0; i < slots.size(); i++) {
         if (!owned[i]) widgets.add(slots.get(i).widget);
      }
   }

   @Nullable
   private IRecipeLayoutDrawable<T> createJeiLayout() {
      if (jeiLayoutUnavailable || hasUnknownIngredients) {
         return null;
      }
      try {
         return JemiPlugin.runtime.getRecipeManager().createRecipeLayoutDrawable(this.category, this.recipe, FocusGroup.EMPTY).orElse(null);
      } catch (MixinTransformerError e) {
         // A broken third-party injection can prevent RecipeLayout from loading for every category.
         jeiLayoutUnavailable = true;
         EmiLog.LOG.warn("[JEMI] JEI layout transformation failed. Using EMI recipe slots", e);
      } catch (RuntimeException | LinkageError e) {
         EmiLog.LOG.warn("[JEMI] Using EMI recipe slots for {}", this.id, e);
      }
      return null;
   }

   public class JemiWidget extends Widget {
      private @Nullable IRecipeLayoutDrawable<T> recipeLayoutDrawable;
      private final IRecipeSlotsView fallbackSlots;
      private JemiFallbackExtras extras;
      private boolean categoryDrawFailed;
      private boolean categoryTooltipFailed;
      private final Bounds bounds;
      private final int x;
      private final int y;

      public JemiWidget(int x, int y, int w, int h, IRecipeSlotsView fallbackSlots, @Nullable IRecipeLayoutDrawable<T> recipeLayoutDrawable) {
         this.recipeLayoutDrawable = recipeLayoutDrawable;
         this.fallbackSlots = fallbackSlots;
         this.bounds = new Bounds(x, y, w, h);
         this.x = x;
         this.y = y;
      }

      @Override
      public Bounds getBounds() {
         return this.bounds;
      }

      @Override
      public void render(GuiGraphics draw, int mouseX, int mouseY, float delta) {
         EmiDrawContext context = EmiDrawContext.wrap(draw);
         context.push();
         try {
            context.matrices().translate(this.x, this.y, 0.0F);
            if (!categoryDrawFailed) {
               try {
                  IDrawable background = category.getBackground();
                  if (background != null) {
                     background.draw(draw);
                  }
                  category.draw(recipe, slotsView(), draw, mouseX, mouseY);
               } catch (RuntimeException | LinkageError | MixinTransformerError e) {
                  categoryDrawFailed = true;
                  EmiLog.LOG.warn("[JEMI] Category drawing failed for {} ({})", id, recipeCategory.getId(), e);
               }
            }

            if (recipeLayoutDrawable != null || extras != null) {
               try {
                  for (var widget : extras != null ? extras.widgets : recipeLayoutDrawable.getWidgets()) {
                     var pos = widget.getPosition();
                     context.push();
                     try {
                        context.matrices().translate(pos.x(), pos.y(), 0);
                        widget.drawWidget(draw, mouseX - pos.x(), mouseY - pos.y());
                     } finally {
                        context.pop();
                     }
                  }
               } catch (RuntimeException | LinkageError | MixinTransformerError e) {
                  recipeLayoutDrawable = null;
                   extras = null;
                  EmiLog.LOG.warn("[JEMI] Layout widget drawing failed for {} ({})", id, recipeCategory.getId(), e);
               }
            }
         } finally {
            context.resetColor();
            context.pop();
         }
      }

      @Override
      public List<ClientTooltipComponent> getTooltip(int mouseX, int mouseY) {
         if (!categoryTooltipFailed) {
            try {
               JemiTooltipBuilder builder = new JemiTooltipBuilder();
                if (extras != null) {
                   for (var widget : extras.widgets) {
                      var pos = widget.getPosition();
                      int mx = mouseX - pos.x(), my = mouseY - pos.y();
                      if (widget instanceof ISlottedRecipeWidget grid) grid.getSlotUnderMouse(mx, my).ifPresent(hit -> hit.slot().getTooltip(builder));
                      widget.getTooltip(builder, mx, my);
                   }
                }
               category.getTooltip(builder, recipe, slotsView(), mouseX, mouseY);
               return builder.components();
            } catch (RuntimeException | LinkageError | MixinTransformerError e) {
               categoryTooltipFailed = true;
               EmiLog.LOG.warn("[JEMI] Category tooltip failed for {} ({})", id, recipeCategory.getId(), e);
            }
         }
         return List.of();
      }

      private IRecipeSlotsView slotsView() {
         return recipeLayoutDrawable == null ? fallbackSlots : recipeLayoutDrawable.getRecipeSlotsView();
      }

      @Override
      public boolean mouseClicked(int mouseX, int mouseY, int button) {
         if (extras != null && extras.click(mouseX, mouseY, button, false)) return true;
         return JemiRecipe.this.category.handleInput(JemiRecipe.this.recipe, mouseX, mouseY, Type.MOUSE.getOrCreate(button));
      }

      public boolean mouseDragged(double x, double y, int button, double dx, double dy) {
         return extras != null && extras.drag(x,y,button,dx,dy);
      }
      public boolean mouseReleased(double x, double y, int button) {
         return extras != null && extras.click(x,y,button,true);
      }
      public boolean mouseScrolled(double x, double y, double dx, double dy) {
         return extras != null && extras.scroll(x,y,dx,dy);
      }

      public @Nullable IRecipeLayoutDrawable<T> layout() { return recipeLayoutDrawable; }

      @Override
      public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
         return JemiRecipe.this.category
            .handleInput(JemiRecipe.this.recipe, EmiScreenManager.lastMouseX, EmiScreenManager.lastMouseY, InputConstants.getKey(keyCode, scanCode));
      }
   }
}
