package dev.nolij.toomanyrecipeviewers.impl.jei.api.gui.ingredient;

import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.widget.Bounds;
import dev.emi.emi.api.widget.TankWidget;
import dev.emi.emi.screen.EmiScreenManager;
import dev.nolij.toomanyrecipeviewers.impl.jei.api.gui.builder.TMRVIngredientCollector;
import dev.nolij.toomanyrecipeviewers.impl.jei.api.gui.drawable.OffsetDrawable;
import dev.nolij.toomanyrecipeviewers.impl.jei.api.runtime.IngredientManager;
import dev.nolij.toomanyrecipeviewers.impl.ingredient.ErrorEmiStack;
import dev.nolij.toomanyrecipeviewers.util.FluidRendererParameters;
import mezz.jei.api.gui.builder.IIngredientConsumer;
import mezz.jei.api.gui.ingredient.IRecipeSlotRichTooltipCallback;
import mezz.jei.api.ingredients.ITypedIngredient;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.common.util.ImmutableRect2i;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.tags.TagKey;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.Unmodifiable;

import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

public class TMRVTankWidget extends TankWidget implements ITMRVRecipeSlotDrawable, ITMRVSlotWidget {
	
	private final TMRVSlotState state;
	
	public TMRVTankWidget(IngredientManager ingredientManager, RecipeIngredientRole role, FluidRendererParameters fluidRendererParameters, ImmutableRect2i rect) {
		super(ErrorEmiStack.INSTANCE, rect.x(), rect.y(), rect.width(), rect.height(), fluidRendererParameters.capacity());
		this.state = new TMRVSlotState(ingredientManager, role, rect);
	}
	
	@Override
	public TMRVIngredientCollector getIngredientCollector() {
		return state.collector();
	}
	
	@Override
	public void setName(@Nullable String name) {
		state.setName(name);
	}
	
	@Override
	public void setBackground(@Nullable OffsetDrawable background) {
		state.setBackground(background);
	}
	
	@Override
	public void setOverlay(@Nullable OffsetDrawable overlay) {
		state.setOverlay(overlay);
	}
	
	@Override
	public void addTooltipCallbacks(List<IRecipeSlotRichTooltipCallback> tooltipCallbacks) {
		state.addTooltipCallbacks(tooltipCallbacks);
	}
	
	@Override
	public void setVisible(boolean visible) {
		state.setVisible(visible);
	}
	
	//region SlotWidget
	@Override
	public void render(GuiGraphics draw, int mouseX, int mouseY, float delta) {
		if (!state.visible())
			return;
		
		super.render(draw, mouseX, mouseY, delta);
	}
	
	@Override
	public Bounds getBounds() {
		return state.bounds(this.output);
	}
	
	@Override
	public void drawBackground(GuiGraphics draw, int mouseX, int mouseY, float delta) {
		final var rect = state.rect();
		TMRVSlotWidget.drawJEIBackground(state.background(), draw, rect.x(), rect.y());
		
		super.drawBackground(draw, mouseX, mouseY, delta);
	}
	
	@Override
	public void drawOverlay(GuiGraphics draw, int mouseX, int mouseY, float delta) {
		final var rect = state.rect();
		TMRVSlotWidget.drawJEIOverlay(state.overlay(), draw, rect.x(), rect.y());
		
		super.drawOverlay(draw, mouseX, mouseY, delta);
	}
	
	@Override
	public EmiIngredient getStack() {
		return state.activeCollector().getEMIIngredient();
	}
	
	@Override
	protected void addSlotTooltip(List<ClientTooltipComponent> list) {
		TMRVSlotWidget.applyTooltipCallbacks(list, state.tooltipCallbacks(), this);
		
		super.addSlotTooltip(list);
	}
	//endregion
	
	//region ITMRVRecipeSlotDrawable
	@Override
	public void draw(GuiGraphics guiGraphics) {
		render(guiGraphics, EmiScreenManager.lastMouseX, EmiScreenManager.lastMouseY, 0F);
	}
	
	@Override
	public IIngredientConsumer createDisplayOverrides() {
		return state.createDisplayOverrides();
	}
	
	@Override
	public void clearDisplayOverrides() {
		state.clearDisplayOverrides();
	}
	
	@SuppressWarnings("removal")
	@Override
	public Rect2i getRect() {
		return state.rect().toMutable();
	}
	
	@Override
	public void setPosition(int x, int y) {
		state.setPosition(x, y);
	}
	
	@Override
	public Stream<ITypedIngredient<?>> getAllIngredients() {
		return state.activeCollector().stream();
	}
	
	@Override
	public @Unmodifiable List<@Nullable ITypedIngredient<?>> getAllIngredientsList() {
		return state.activeCollector().getCollectedIngredients();
	}
	
	@Override
	public Optional<ITypedIngredient<?>> getDisplayedIngredient() {
		final var ingredients = state.activeCollector().getCollectedIngredients();
		if (ingredients.isEmpty())
			return Optional.empty();
		
		return Optional.ofNullable(ingredients.get(0));
	}
	
	@Override
	public RecipeIngredientRole getRole() {
		return state.role;
	}
	
	@Override
	public boolean isEmpty() {
		return state.activeCollector().isEmpty();
	}
	
	@Override
	public Optional<String> getSlotName() {
		return state.slotName();
	}
	
	//? if >=21.1
	@Override
	public Optional<TagKey<?>> getTagKey() {
		//? if >=21.1
		return TMRVTagKeys.getTagKeyEquivalent(state.ingredientManager, state.activeCollector().getCollectedIngredients());
		//? if <21.1
		//return Optional.empty();
	}
	
	//? if >=21.1
	@Override
	public Stream<ITypedIngredient<?>> getDisplayedIngredients() {
		return getAllIngredients();
	}
	//endregion
	
}
