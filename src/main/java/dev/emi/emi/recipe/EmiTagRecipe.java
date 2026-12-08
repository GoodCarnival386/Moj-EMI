package dev.emi.emi.recipe;

import java.util.List;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import dev.emi.emi.EmiPort;
import dev.emi.emi.EmiUtil;
import dev.emi.emi.VanillaPlugin;
import dev.emi.emi.api.recipe.EmiIngredientRecipe;
import dev.emi.emi.api.recipe.EmiRecipe;
import dev.emi.emi.api.recipe.EmiRecipeCategory;
import dev.emi.emi.api.recipe.EmiResolutionRecipe;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.api.stack.TagEmiIngredient;

public class EmiTagRecipe extends EmiIngredientRecipe {
	private final List<EmiStack> stacks;
	private final EmiIngredient ingredient;
	private final EmiRecipeCategory category;
	private final ResourceLocation id;
	public final TagKey<?> key;

	public EmiTagRecipe(TagKey<?> key) {
		this(new TagEmiIngredient(key, 1), VanillaPlugin.TAG,
			EmiPort.id("emi", "/tag/" + key.registry().location().getPath() + "/" + EmiUtil.subId(key.location())));
	}

	public EmiTagRecipe(TagKey<?> key, List<EmiStack> stacks, EmiRecipeCategory category, ResourceLocation id) {
		this(new TagEmiIngredient(key, List.copyOf(stacks), 1), category, id);
	}

	private EmiTagRecipe(TagEmiIngredient ingredient, EmiRecipeCategory category, ResourceLocation id) {
		this.key = ingredient.key;
		this.ingredient = ingredient;
		this.stacks = ingredient.getEmiStacks();
		this.category = category;
		this.id = id;
	}

	@Override
	protected EmiIngredient getIngredient() {
		return ingredient;
	}

	@Override
	protected List<EmiStack> getStacks() {
		return stacks;
	}

	@Override
	protected EmiRecipe getRecipeContext(EmiStack stack, int offset) {
		return new EmiResolutionRecipe(ingredient, stack);
	}

	@Override
	public EmiRecipeCategory getCategory() {
		return category;
	}

	@Override
	public ResourceLocation getId() {
		return id;
	}
}
