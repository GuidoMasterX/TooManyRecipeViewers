package dev.nolij.toomanyrecipeviewers.impl.jei.api.gui.ingredient;

import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.ListEmiIngredient;
import dev.emi.emi.api.widget.Bounds;
import dev.nolij.toomanyrecipeviewers.impl.jei.api.gui.builder.TMRVIngredientCollector;
import dev.nolij.toomanyrecipeviewers.impl.jei.api.gui.drawable.OffsetDrawable;
import dev.nolij.toomanyrecipeviewers.impl.jei.api.runtime.IngredientManager;
import mezz.jei.api.gui.builder.IIngredientConsumer;
import mezz.jei.api.gui.ingredient.IRecipeSlotRichTooltipCallback;
import mezz.jei.api.ingredients.ITypedIngredient;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.common.util.ImmutableRect2i;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * State shared by the item slot and the fluid tank. They cannot share a superclass, because the
 * item slot extends EMI's {@code SlotWidget} and the tank extends {@code TankWidget}, so the
 * repeated bookkeeping lives here instead of being copied into both.
 */
final class TMRVSlotState {
	
	final IngredientManager ingredientManager;
	final RecipeIngredientRole role;
	
	private ImmutableRect2i rect;
	private boolean visible = true;
	
	private final TMRVIngredientCollector ingredientCollector;
	private @Nullable TMRVIngredientCollector overrideCollector = null;
	
	private @Nullable String name = null;
	private @Nullable OffsetDrawable background = null;
	private @Nullable OffsetDrawable overlay = null;
	
	private final List<IRecipeSlotRichTooltipCallback> tooltipCallbacks = new ArrayList<>();
	
	private @Nullable Bounds cachedBounds = null;
	private boolean cachedBoundsOutput = false;
	
	TMRVSlotState(IngredientManager ingredientManager, RecipeIngredientRole role, ImmutableRect2i rect) {
		this.ingredientManager = ingredientManager;
		this.role = role;
		this.rect = rect;
		this.ingredientCollector = new TMRVIngredientCollector(ingredientManager);
	}
	
	ImmutableRect2i rect() {
		return rect;
	}
	
	boolean visible() {
		return visible;
	}
	
	void setVisible(boolean visible) {
		this.visible = visible;
	}
	
	TMRVIngredientCollector collector() {
		return ingredientCollector;
	}
	
	TMRVIngredientCollector activeCollector() {
		return overrideCollector == null ? ingredientCollector : overrideCollector;
	}
	
	void setName(@Nullable String name) {
		this.name = name;
	}
	
	void setBackground(@Nullable OffsetDrawable background) {
		this.background = background;
	}
	
	void setOverlay(@Nullable OffsetDrawable overlay) {
		this.overlay = overlay;
	}
	
	@Nullable OffsetDrawable background() {
		return background;
	}
	
	@Nullable OffsetDrawable overlay() {
		return overlay;
	}
	
	void addTooltipCallbacks(List<IRecipeSlotRichTooltipCallback> callbacks) {
		this.tooltipCallbacks.addAll(callbacks);
	}
	
	List<IRecipeSlotRichTooltipCallback> tooltipCallbacks() {
		return tooltipCallbacks;
	}
	
	Bounds bounds(boolean output) {
		if (!visible)
			return Bounds.EMPTY;
		
		if (cachedBounds == null || cachedBoundsOutput != output) {
			// EMI draws output slots with its 26x26 texture at a -5 offset
			final var expanded = this.rect.expandBy(output ? 5 : 1);
			this.cachedBoundsOutput = output;
			this.cachedBounds = new Bounds(expanded.x(), expanded.y(), expanded.width(), expanded.height());
		}
		
		return cachedBounds;
	}
	
	void setPosition(int x, int y) {
		this.rect = new ImmutableRect2i(x, y, rect.width(), rect.height());
		this.cachedBounds = null;
	}
	
	IIngredientConsumer createDisplayOverrides() {
		if (overrideCollector == null)
			overrideCollector = new TMRVIngredientCollector(ingredientManager);
		
		return overrideCollector;
	}
	
	void clearDisplayOverrides() {
		overrideCollector = null;
	}
	
	Optional<String> slotName() {
		return Optional.ofNullable(name);
	}

	@Nullable
	ITypedIngredient<?> displayedIngredient() {
		final var collector = activeCollector();
		final var collected = collector.getCollectedIngredients();
		if (collected.isEmpty())
			return null;

		// EMI builds the rendered ingredient with EmiIngredient.of(EmiStacks): a ListEmiIngredient
		// cycles its entries once per second, a TagEmiIngredient or single stack shows its first stack
		final var emiIngredient = collector.getEMIIngredient();
		if (emiIngredient instanceof ListEmiIngredient list && !list.getIngredients().isEmpty()) {
			final var entries = list.getIngredients();
			final var shown = entries.get((int) ((System.currentTimeMillis() / 1000L) % entries.size()));
			final var typed = firstTypedIngredient(shown);
			if (typed != null)
				return typed;
		} else {
			final var typed = firstTypedIngredient(emiIngredient);
			if (typed != null)
				return typed;
		}

		return collected.get(0);
	}

	private static @Nullable ITypedIngredient<?> firstTypedIngredient(EmiIngredient ingredient) {
		if (ingredient instanceof ITypedIngredient<?> typed)
			return typed;
		for (final var stack : ingredient.getEmiStacks()) {
			if (stack instanceof ITypedIngredient<?> typed)
				return typed;
		}
		return null;
	}

}
