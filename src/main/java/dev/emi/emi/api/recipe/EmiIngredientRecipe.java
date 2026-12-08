package dev.emi.emi.api.recipe;

import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import dev.emi.emi.EmiPort;
import dev.emi.emi.EmiRenderHelper;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.api.stack.ListEmiIngredient;
import dev.emi.emi.api.widget.SlotWidget;
import dev.emi.emi.api.widget.WidgetHolder;
import dev.emi.emi.bom.BoM;
import dev.emi.emi.runtime.EmiDrawContext;

/**
 * Represents a recipe that disambiguates an ingredient.
 */
public abstract class EmiIngredientRecipe implements EmiRecipe {
	private static final int COLUMNS = 8;
	private static final int PAGE_ROWS = 5;
	private static final int SLOT_SIZE = 18;
	private static final int PAGINATION_Y = 20;
	private static final int PAGINATION_HEIGHT = 12;
	private static final int GRID_Y = 24;

	protected abstract EmiIngredient getIngredient();

	protected abstract List<EmiStack> getStacks();

	protected abstract EmiRecipe getRecipeContext(EmiStack stack, int offset);

	@Override
	public List<EmiIngredient> getInputs() {
		return List.of(new ListEmiIngredient(getStacks(), 1));
	}

	@Override
	public List<EmiStack> getOutputs() {
		return List.of();
	}

	@Override
	public int getDisplayHeight() {
		int stackCount = getStacks().size();
		return gridY(stackCount) + gridRows(stackCount) * SLOT_SIZE;
	}

	private static int gridRows(int stackCount) {
		return Math.clamp((stackCount + COLUMNS - 1) / COLUMNS, 1, PAGE_ROWS);
	}

	private static int gridY(int stackCount) {
		return stackCount > COLUMNS * PAGE_ROWS ? GRID_Y + SLOT_SIZE : GRID_Y;
	}

	@Override
	public int getDisplayWidth() {
		return COLUMNS * SLOT_SIZE;
	}

	@Override
	public boolean supportsRecipeTree() {
		return false;
	}

	@Override
	public void addWidgets(WidgetHolder widgets) {
		List<EmiStack> stacks = getStacks();
		widgets.addSlot(getIngredient(), (widgets.getWidth() - SLOT_SIZE) / 2, 0);
		int pageSize = gridRows(stacks.size()) * COLUMNS;
		PageManager manager = new PageManager(stacks, pageSize);
		int slotsY = gridY(stacks.size());
		if (pageSize < stacks.size()) {
			widgets.addButton(2, PAGINATION_Y, 12, PAGINATION_HEIGHT, 0, 0, () -> true, (mouseX, mouseY, button) -> {
				manager.scroll(-1);
			});
			widgets.addButton(widgets.getWidth() - 14, PAGINATION_Y, 12, PAGINATION_HEIGHT, 12, 0, () -> true, (mouseX, mouseY, button) -> {
				manager.scroll(1);
			});
			int textAreaWidth = widgets.getWidth() - 36;
			widgets.addDrawable(18, PAGINATION_Y, textAreaWidth, PAGINATION_HEIGHT, (draw, mouseX, mouseY, delta) -> {
				EmiDrawContext context = EmiDrawContext.wrap(draw);
				Component pageText = EmiPort.literal((manager.currentPage + 1) + " / " + manager.getTotalPages());
				int textWidth = Minecraft.getInstance().font.width(pageText);
				int textX = (textAreaWidth - textWidth) / 2;
				context.drawText(pageText, textX, 2);
			});
		}
		for (int i = 0; i < pageSize; i++) {
			widgets.add(new PageSlotWidget(manager, i, i % COLUMNS * SLOT_SIZE, i / COLUMNS * SLOT_SIZE + slotsY));
		}
	}

	private class PageManager {
		public final List<EmiStack> stacks;
		public final int pageSize;
		public int currentPage;

		public PageManager(List<EmiStack> stacks, int pageSize) {
			this.stacks = stacks;
			this.pageSize = pageSize;
		}

		public void scroll(int delta) {
			currentPage += delta;
			int totalPages = getTotalPages();
			if (currentPage < 0) {
				currentPage = totalPages - 1;
			}
			if (currentPage >= totalPages) {
				currentPage = 0;
			}
		}

		public int getTotalPages() {
			return Math.max(1, (stacks.size() + pageSize - 1) / pageSize);
		}

		public EmiStack getStack(int offset) {
			offset += pageSize * currentPage;
			if (offset < stacks.size()) {
				return stacks.get(offset);
			}
			return EmiStack.EMPTY;
		}

		public EmiRecipe getRecipe(int offset) {
			offset += pageSize * currentPage;
			if (offset < stacks.size()) {
				return getRecipeContext(stacks.get(offset), offset);
			}
			return null;
		}
	}

	private class PageSlotWidget extends SlotWidget {
		public final PageManager manager;
		public final int offset;

		public PageSlotWidget(PageManager manager, int offset, int x, int y) {
			super(EmiStack.EMPTY, x, y);
			this.manager = manager;
			this.offset = offset;
		}

		@Override
		public EmiIngredient getStack() {
			return manager.getStack(offset);
		}

		@Override
		public EmiRecipe getRecipe() {
			return manager.getRecipe(offset);
		}

		@Override
		public void render(GuiGraphics draw, int mouseX, int mouseY, float delta) {
			if (!getStack().isEmpty()) {
				super.render(draw, mouseX, mouseY, delta);
			}
		}
		
		@Override
		public void drawBackground(GuiGraphics draw, int mouseX, int mouseY, float delta) {
			super.drawBackground(draw, mouseX, mouseY, delta);
			EmiDrawContext context = EmiDrawContext.wrap(draw);
			if (BoM.getRecipe(getIngredient()) instanceof EmiResolutionRecipe err && err.stack.equals(getStack())) {
				context.drawTexture(EmiRenderHelper.WIDGETS, x, y, 36, 128, 18, 18);
			}
		}
	}
}
