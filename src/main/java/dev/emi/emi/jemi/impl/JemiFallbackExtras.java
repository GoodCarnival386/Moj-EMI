package dev.emi.emi.jemi.impl;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Proxy;
import java.util.*;
import dev.emi.emi.jemi.JemiPlugin;
import mezz.jei.api.gui.ingredient.*;
import mezz.jei.api.gui.widgets.*;
import mezz.jei.api.gui.inputs.*;
import mezz.jei.api.recipe.category.IRecipeCategory;
import mezz.jei.library.focus.FocusGroup;
import mezz.jei.library.gui.ingredients.CycleTicker;
import mezz.jei.library.gui.recipes.layout.builder.RecipeSlotBuilder;

/** Per-page extras collected without loading JEI's RecipeLayout class. */
public final class JemiFallbackExtras {
   public final List<IRecipeWidget> widgets = new ArrayList<>();
   public final List<IJeiInputHandler> handlers = new ArrayList<>();
   public final List<IJeiGuiEventListener> listeners = new ArrayList<>();
   private final List<IRecipeSlotDrawable> slots = new ArrayList<>();
   private final Set<IRecipeSlotDrawable> owned = Collections.newSetFromMap(new IdentityHashMap<>());

   public boolean owns(int index) { return owned.contains(slots.get(index)); }

   private interface Event<T> { boolean send(T target, double x, double y); }
   private static <T> boolean dispatch(List<T> targets, java.util.function.Function<T, net.minecraft.client.gui.navigation.ScreenRectangle> area, double x, double y, Event<T> event) {
      for (T target : targets) {
         var rect = area.apply(target);
         if (mezz.jei.common.util.MathUtil.contains(rect, x, y) && event.send(target, x - rect.left(), y - rect.top())) return true;
      }
      return false;
   }

   public boolean click(double x, double y, int button, boolean release) {
      var phase = release ? mezz.jei.common.input.InputPhase.RELEASE : mezz.jei.common.input.InputPhase.PRESS;
      var input = mezz.jei.common.input.UserInput.fromVanilla(x, y, button, phase);
      return input.isPresent() && dispatch(handlers, IJeiInputHandler::getArea, x, y, (h,a,b) -> h.handleInput(a,b,input.get()))
         || dispatch(listeners, IJeiGuiEventListener::getArea, x, y, (l,a,b) -> release ? l.mouseReleased(a,b,button) : l.mouseClicked(a,b,button));
   }
   public boolean drag(double x, double y, int button, double dx, double dy) {
      var key = com.mojang.blaze3d.platform.InputConstants.Type.MOUSE.getOrCreate(button);
      return dispatch(handlers, IJeiInputHandler::getArea, x, y, (h,a,b) -> h.handleMouseDragged(a,b,key,dx,dy))
         || dispatch(listeners, IJeiGuiEventListener::getArea, x, y, (l,a,b) -> l.mouseDragged(a,b,button,dx,dy));
   }
   public boolean scroll(double x, double y, double dx, double dy) {
      return dispatch(handlers, IJeiInputHandler::getArea, x, y, (h,a,b) -> h.handleMouseScrolled(a,b,dx,dy))
         || dispatch(listeners, IJeiGuiEventListener::getArea, x, y, (l,a,b) -> l.mouseScrolled(a,b,dx,dy));
   }

   public static <T> JemiFallbackExtras create(IRecipeCategory<T> category, T recipe, List<JemiRecipeSlot> source) {
      var extras = new JemiFallbackExtras();
      var ticker = CycleTicker.createWithRandomOffset();
      for (var slot : source) {
         var b = new RecipeSlotBuilder(JemiPlugin.runtime.getIngredientManager(), extras.slots.size(), slot.role);
         b.addTypedIngredients(slot.getAllIngredientsList());
         slot.name.ifPresent(b::setSlotName);
         b.setPosition(slot.x, slot.y);
         if (slot.defaultBackground) { if (slot.large) b.setOutputSlotBackground(); else b.setStandardSlotBackground(); }
         if (slot.background != null) b.setBackground(slot.background.drawable(), slot.background.xOff(), slot.background.yOff());
         if (slot.overlay != null) b.setOverlay(slot.overlay.drawable(), slot.overlay.xOff(), slot.overlay.yOff());
         if (slot.tooltipCallback != null) b.addTooltipCallback(slot.tooltipCallback);
         if (slot.richTooltipCallback != null) b.addRichTooltipCallback(slot.richTooltipCallback);
         if (slot.tankInfo != null) b.setFluidRenderer(slot.tankInfo.capacity(), slot.tankInfo.showCapacity(), slot.tankInfo.width(), slot.tankInfo.height());
         if (slot.renderers != null) slot.renderers.values().forEach(r -> setRenderer(b, r));
         extras.slots.add(b.build(FocusGroup.EMPTY, ticker).second());
      }
      category.createRecipeExtras(extras.builder(), recipe, FocusGroup.EMPTY);
      return extras;
   }

   private static <T> void setRenderer(RecipeSlotBuilder builder, JemiRecipeSlot.IngredientRenderer<T> renderer) {
      builder.setCustomRenderer(renderer.type(), renderer.renderer());
   }

   private IRecipeExtrasBuilder builder() {
      // Only expose operations we can reproduce without RecipeLayout. An unsupported
      // helper aborts construction atomically; the caller keeps all ordinary EMI slots.
      return (IRecipeExtrasBuilder) Proxy.newProxyInstance(IRecipeExtrasBuilder.class.getClassLoader(),
         new Class<?>[]{IRecipeExtrasBuilder.class}, (proxy, method, args) -> {
            if (method.isDefault()) return InvocationHandler.invokeDefault(proxy, method, args);
            switch (method.getName()) {
               case "getRecipeSlots": return (IRecipeSlotDrawablesView) () -> slots.stream().filter(s -> !owned.contains(s)).toList();
               case "addWidget": widgets.add((IRecipeWidget) args[0]); break;
               case "addSlottedWidget":
                  widgets.add((ISlottedRecipeWidget) args[0]);
                  owned.addAll((List<IRecipeSlotDrawable>) args[1]); break;
               case "addInputHandler": handlers.add((IJeiInputHandler) args[0]); break;
               case "addGuiEventListener": listeners.add((IJeiGuiEventListener) args[0]); break;
               default: throw new UnsupportedOperationException(method.toString());
            }
            return null;
         });
   }
}