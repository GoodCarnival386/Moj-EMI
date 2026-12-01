package dev.emi.emi.api.widget;

import java.util.List;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;

public abstract class Widget implements Renderable {

	public abstract Bounds getBounds();
	
	public abstract void render(GuiGraphics draw, int mouseX, int mouseY, float delta);

	public List<ClientTooltipComponent> getTooltip(int mouseX, int mouseY) {
		return List.of();
	}
	
	public boolean mouseClicked(int mouseX, int mouseY, int button) {
		return false;
	}

	public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
		return false;
	}

	public boolean mouseScrolled(double x, double y, double horizontal, double vertical) {
		return false;
	}

	public boolean mouseDragged(double x, double y, int button, double dx, double dy) {
		return false;
	}

	public boolean mouseReleased(double x, double y, int button) {
		return false;
	}
}
