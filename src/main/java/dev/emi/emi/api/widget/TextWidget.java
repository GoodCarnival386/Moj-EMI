package dev.emi.emi.api.widget;

import dev.emi.emi.runtime.EmiDrawContext;
import java.util.List;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.FormattedCharSequence;

public class TextWidget extends Widget {
	private static final Minecraft CLIENT = Minecraft.getInstance();
	protected final FormattedCharSequence text;
	protected final int x, y;
	protected final int color;
	protected final boolean shadow;
	protected Alignment horizontalAlignment = Alignment.START;
	protected Alignment verticalAlignment = Alignment.START;
	private int containerWidth = -1;

	public void fitWithin(int width) {
		containerWidth = width;
	}

	private int fittedWidth(int width) {
		if (x < 0 || x >= containerWidth) return width;
		int available = switch (horizontalAlignment) {
			case START -> containerWidth - x;
			case END -> x;
			case CENTER -> 2 * Math.min(x, containerWidth - x);
		};
		return available > 0 ? Math.min(width, available) : width;
	}

	@Override
	public List<ClientTooltipComponent> getTooltip(int mouseX, int mouseY) {
		int width = CLIENT.font.width(text);
		return fittedWidth(width) < width ? List.of(ClientTooltipComponent.create(text)) : List.of();
	}

	public TextWidget(FormattedCharSequence text, int x, int y, int color, boolean shadow) {
		this.text = text;
		this.x = x;
		this.y = y;
		this.color = color;
		this.shadow = shadow;
	}

	public TextWidget horizontalAlign(Alignment alignment) {
		this.horizontalAlignment = alignment;
		return this;
	}

	public TextWidget verticalAlign(Alignment alignment) {
		this.verticalAlignment = alignment;
		return this;
	}

	@Override
	public Bounds getBounds() {
		int width = fittedWidth(CLIENT.font.width(text));
		int xOff = horizontalAlignment.offset(width);
		int yOff = verticalAlignment.offset(CLIENT.font.lineHeight);
		return new Bounds(x + xOff, y + yOff, width, CLIENT.font.lineHeight);
	}

	@Override
	public void render(GuiGraphics draw, int mouseX, int mouseY, float delta) {
		EmiDrawContext context = EmiDrawContext.wrap(draw);
		context.push();
		int naturalWidth = CLIENT.font.width(text);
		int width = fittedWidth(naturalWidth);
		float scale = width < naturalWidth ? (float) width / naturalWidth : 1;
		int xOff = horizontalAlignment.offset(width);
		int yOff = verticalAlignment.offset(CLIENT.font.lineHeight);
		context.matrices().translate(x + xOff, y + yOff + (1 - scale) * CLIENT.font.lineHeight / 2, 300);
		context.matrices().scale(scale, scale, 1);
		if (shadow) {
			context.drawTextWithShadow(text, 0, 0, color);
		} else {
			context.drawText(text, 0, 0, color);
		}
		context.pop();
	}

	public enum Alignment {
		START, CENTER, END;

		public int offset(int length) {
			return switch (this) {
				case START -> 0;
				case CENTER -> -(length / 2);
				case END -> -length;
			};
		}
	}
}
