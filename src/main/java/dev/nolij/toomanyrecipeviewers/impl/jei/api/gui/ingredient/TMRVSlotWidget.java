package dev.nolij.toomanyrecipeviewers.impl.jei.api.gui.ingredient;

import com.mojang.blaze3d.systems.RenderSystem;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.widget.Bounds;
import dev.emi.emi.api.widget.SlotWidget;
import dev.emi.emi.runtime.EmiDrawContext;
import dev.emi.emi.screen.EmiScreenManager;
import dev.nolij.toomanyrecipeviewers.impl.jei.api.gui.builder.TMRVIngredientCollector;
import dev.nolij.toomanyrecipeviewers.impl.jei.api.gui.builder.TMRVTooltipBuilder;
import dev.nolij.toomanyrecipeviewers.impl.jei.api.gui.drawable.OffsetDrawable;
import dev.nolij.toomanyrecipeviewers.impl.jei.api.runtime.IngredientManager;
import dev.nolij.toomanyrecipeviewers.impl.ingredient.ErrorEmiStack;
import mezz.jei.api.gui.builder.IIngredientConsumer;
import mezz.jei.api.gui.ingredient.IRecipeSlotRichTooltipCallback;
import mezz.jei.api.gui.ingredient.IRecipeSlotView;
import mezz.jei.api.ingredients.IIngredientRenderer;
import mezz.jei.api.ingredients.IIngredientType;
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
import java.util.Map;
import java.util.Optional;
import java.util.stream.Stream;

import static dev.nolij.toomanyrecipeviewers.TooManyRecipeViewersMod.LOGGER;

public class TMRVSlotWidget extends SlotWidget implements ITMRVRecipeSlotDrawable, ITMRVSlotWidget {
	
	static void drawJEIBackground(@Nullable OffsetDrawable background, GuiGraphics draw, int x, int y) {
		if (background == null)
			return;
		
		background.draw(draw, x, y);
	}
	
	static void drawJEIOverlay(@Nullable OffsetDrawable overlay, GuiGraphics draw, int x, int y) {
		if (overlay == null)
			return;
		
		final var context = EmiDrawContext.wrap(draw);
		
		RenderSystem.enableBlend();
		context.push();
		context.matrices().translate(0.0F, 0.0F, 200.0F);
		overlay.draw(context.raw(), x, y);
		context.pop();
	}
	
	static void applyTooltipCallbacks(List<ClientTooltipComponent> list, List<IRecipeSlotRichTooltipCallback> tooltipCallbacks, IRecipeSlotView slotView) {
		final var builder = new TMRVTooltipBuilder(list);
		
		for (final var tooltipCallback : tooltipCallbacks) {
			try {
				tooltipCallback.onRichTooltip(slotView, builder);
			} catch (Throwable t) {
				LOGGER.error("Error invoking JEI tooltip callback: ", t);
			}
		}
		
		list.clear();
		list.addAll(builder.getClientTooltipComponents());
	}
	
	private final TMRVSlotState state;
	private final Map<IIngredientType<?>, IIngredientRenderer<?>> rendererOverrides;
	
	public TMRVSlotWidget(IngredientManager ingredientManager, RecipeIngredientRole role, ImmutableRect2i rect, Map<IIngredientType<?>, IIngredientRenderer<?>> rendererOverrides) {
		super(ErrorEmiStack.INSTANCE, rect.x(), rect.y());
		this.state = new TMRVSlotState(ingredientManager, role, rect);
		this.rendererOverrides = rendererOverrides;
	}
	
	public TMRVSlotWidget(IngredientManager ingredientManager, RecipeIngredientRole role, ImmutableRect2i rect) {
		this(ingredientManager, role, rect, Map.of());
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
		drawJEIBackground(state.background(), draw, rect.x(), rect.y());
		
		super.drawBackground(draw, mouseX, mouseY, delta);
	}
	
	@Override
	public void drawOverlay(GuiGraphics draw, int mouseX, int mouseY, float delta) {
		final var rect = state.rect();
		drawJEIOverlay(state.overlay(), draw, rect.x(), rect.y());
		
		super.drawOverlay(draw, mouseX, mouseY, delta);
	}
	
	@Override
	public EmiIngredient getStack() {
		return state.activeCollector().getEMIIngredient(rendererOverrides);
	}
	
	@Override
	protected void addSlotTooltip(List<ClientTooltipComponent> list) {
		applyTooltipCallbacks(list, state.tooltipCallbacks(), this);
		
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
