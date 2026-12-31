package dev.nolij.toomanyrecipeviewers.impl.jei.api.gui.builder;

import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;
import dev.nolij.toomanyrecipeviewers.impl.jei.api.runtime.IngredientManager;
import mezz.jei.api.gui.builder.IIngredientAcceptor;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.builder.IRecipeSlotBuilder;
import mezz.jei.api.recipe.RecipeIngredientRole;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import static dev.nolij.toomanyrecipeviewers.TooManyRecipeViewersMod.LOGGER;

public class RecipeLayoutBuilder implements IRecipeLayoutBuilder {
	
	public record ExtractedEMIRecipeData(
		List<EmiIngredient> inputs, 
		List<EmiIngredient> catalysts, 
		List<EmiStack> outputs, 
		boolean shapeless,
		boolean supportsRecipeTree
	) {}
	
	private final IngredientManager ingredientManager;
	
	private final List<RecipeSlotBuilder> slots = new ArrayList<>();
	private boolean shapeless = false;
	
	public RecipeLayoutBuilder(IngredientManager ingredientManager) {
		this.ingredientManager = ingredientManager;
	}
	
	public ExtractedEMIRecipeData extractEMIRecipeData() {
		final var inputs = new ArrayList<EmiIngredient>();
		final var catalysts = new ArrayList<EmiIngredient>();
		final var outputs = new ArrayList<EmiStack>();
		var supportsRecipeTree = true;
		
		for (final var slot : slots) {
			switch (slot.role) {
				case INPUT -> inputs.add(slot.getEMIIngredient());
				case OUTPUT -> {
					final var stacks = slot.getEMIStacks();
					outputs.addAll(stacks);
					if (supportsRecipeTree && stacks.size() > 1)
						supportsRecipeTree = false;
				}
				case CATALYST -> catalysts.add(slot.getEMIIngredient());
			}
		}
		
		return new ExtractedEMIRecipeData(
			inputs,
			List.copyOf(catalysts),
			outputs,
			shapeless,
			supportsRecipeTree
		);
	}
	
	public List<RecipeSlotBuilder> getSlots() {
		return slots;
	}
	
	@Override
	public IRecipeSlotBuilder addSlot(RecipeIngredientRole role) {
		final var slot = new RecipeSlotBuilder(ingredientManager, role);
		slots.add(slot);
		return slot;
	}
	
	@SuppressWarnings("removal")
	@Override
	public IRecipeSlotBuilder addSlotToWidget(RecipeIngredientRole role, mezz.jei.api.gui.widgets.ISlottedWidgetFactory<?> widgetFactory) {
		return addSlot(role);
	}
	
	@Override
	public IIngredientAcceptor<?> addInvisibleIngredients(RecipeIngredientRole role) {
		return ((RecipeSlotBuilder) addSlot(role)).setInvisible();
	}
	
	@Override
	public void moveRecipeTransferButton(int x, int y) {
		// EMI draws and places its own transfer button; nothing to move
	}
	
	@Override
	public void setShapeless() {
		shapeless = true;
	}
	
	@Override
	public void setShapeless(int x, int y) {
		shapeless = true;
	}
	
	@Override
	public void createFocusLink(IIngredientAcceptor<?>... ingredientAcceptors) {
		LOGGER.debug("TMRV does not support focus links; ignoring createFocusLink for {} acceptors", ingredientAcceptors.length);
	}
	
	//? if >=21.1 {
	@Override
	public void createFocusLink(Collection<? extends IIngredientAcceptor<?>> ingredientAcceptors) {
		LOGGER.debug("TMRV does not support focus links; ignoring createFocusLink for {} acceptors", ingredientAcceptors.size());
	}
	//?}
	
}
