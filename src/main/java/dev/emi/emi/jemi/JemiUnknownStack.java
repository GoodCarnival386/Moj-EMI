package dev.emi.emi.jemi;

import dev.emi.emi.api.stack.EmiStack;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

public final class JemiUnknownStack extends EmiStack {
   private record Key(Class<?> type, Object ingredient) {}

   private final Key key;

   public JemiUnknownStack(Object ingredient) {
      this(new Key(ingredient.getClass(), ingredient));
   }

   private JemiUnknownStack(Key key) {
      this.key = key;
   }

   @Override
   public EmiStack copy() {
      return new JemiUnknownStack(key).setAmount(getAmount()).setChance(getChance());
   }

   @Override
   public boolean isEmpty() {
      return false;
   }

   @Override
   public DataComponentPatch getComponentChanges() {
      return DataComponentPatch.EMPTY;
   }

   @Override
   public Object getKey() {
      return key;
   }

   @Override
   public ResourceLocation getId() {
      return ResourceLocation.fromNamespaceAndPath("emi", "unknown_jei_ingredient");
   }

   @Override
   public Component getName() {
      return Component.literal("Unregistered JEI ingredient: " + key.type().getSimpleName()).withStyle(ChatFormatting.RED);
   }

   @Override
   public List<Component> getTooltipText() {
      return List.of(getName(), Component.literal(key.type().getName()).withStyle(ChatFormatting.GRAY));
   }

   @Override
   public List<ClientTooltipComponent> getTooltip() {
      return getTooltipText().stream().map(text -> ClientTooltipComponent.create(text.getVisualOrderText())).toList();
   }

   @Override
   public void render(GuiGraphics draw, int x, int y, float delta, int flags) {
      if ((flags & RENDER_ICON) != 0) {
         draw.drawString(Minecraft.getInstance().font, "?", x + 5, y + 4, 0xFFFF5555);
      }
   }
}