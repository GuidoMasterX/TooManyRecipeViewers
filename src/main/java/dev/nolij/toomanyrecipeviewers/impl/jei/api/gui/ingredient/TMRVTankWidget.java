package dev.nolij.toomanyrecipeviewers.impl.jei.api.gui.ingredient;

import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.widget.Bounds;
import dev.emi.emi.api.widget.TankWidget;
import dev.nolij.toomanyrecipeviewers.impl.jei.api.runtime.IngredientManager;
import dev.nolij.toomanyrecipeviewers.impl.ingredient.ErrorEmiStack;
import dev.nolij.toomanyrecipeviewers.util.FluidRendererParameters;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.common.util.ImmutableRect2i;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;

import java.util.List;

public class TMRVTankWidget extends TankWidget implements ITMRVRecipeSlotDrawable {
	
	private final TMRVSlotState state;
	
	public TMRVTankWidget(IngredientManager ingredientManager, RecipeIngredientRole role, FluidRendererParameters fluidRendererParameters, ImmutableRect2i rect) {
		super(ErrorEmiStack.INSTANCE, rect.x(), rect.y(), rect.width(), rect.height(), fluidRendererParameters.capacity());
		this.state = new TMRVSlotState(ingredientManager, role, rect);
	}
	
	@Override
	public TMRVSlotState getState() {
		return state;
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
	
}
