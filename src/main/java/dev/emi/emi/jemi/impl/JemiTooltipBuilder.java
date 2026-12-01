package dev.emi.emi.jemi.impl;

import java.util.List;
import mezz.jei.common.gui.JeiTooltip;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.locale.Language;

public class JemiTooltipBuilder extends JeiTooltip {
   public List<ClientTooltipComponent> components() {
      return getLines().stream().map(line -> line.map(
         text -> ClientTooltipComponent.create(Language.getInstance().getVisualOrder(text)),
         ClientTooltipComponent::create)).toList();
   }
}