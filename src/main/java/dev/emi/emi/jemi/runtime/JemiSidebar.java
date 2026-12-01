package dev.emi.emi.jemi.runtime;

import dev.emi.emi.config.SidebarType;
import dev.emi.emi.screen.EmiScreenManager;
import mezz.jei.api.gui.buttons.ButtonSnapshot;
import net.minecraft.client.gui.navigation.ScreenRectangle;

abstract class JemiSidebar {
   abstract SidebarType sidebarType();
   private EmiScreenManager.SidebarPanel panel() { return EmiScreenManager.getPanelFor(sidebarType()); }
   public boolean hasRoom() { var p = panel(); return p != null && p.space != null && p.space.pageSize > 0; }
   public boolean isListDisplayed() { return hasRoom() && panel().isVisible(); }
   public int getPageIndex() { return isListDisplayed() ? panel().page : -1; }
   public int getPageCount() {
      if (!isListDisplayed()) return 0;
      var space = panel().space;
      return Math.max(1, Math.ceilDiv(space.getStacks().size(), space.pageSize));
   }
   public ScreenRectangle getBounds() {
      if (!isListDisplayed()) return ScreenRectangle.empty();
      var b = panel().getBounds();
      return new ScreenRectangle(b.x(), b.y(), b.width(), b.height());
   }
   public ScreenRectangle getGridBounds() {
      if (!isListDisplayed()) return ScreenRectangle.empty();
      var s = panel().space;
      return new ScreenRectangle(s.tx, s.ty, s.tw * 18, s.th * 18);
   }
   private ButtonSnapshot button(boolean next) {
      if (!isListDisplayed()) return new ButtonSnapshot(ScreenRectangle.empty(), false, false);
      var button = next ? panel().pageRight : panel().pageLeft;
      return new ButtonSnapshot(button.getRectangle(), button.visible, button.active);
   }
   public ButtonSnapshot getNextButton() { return button(true); }
   public ButtonSnapshot getBackButton() { return button(false); }
}