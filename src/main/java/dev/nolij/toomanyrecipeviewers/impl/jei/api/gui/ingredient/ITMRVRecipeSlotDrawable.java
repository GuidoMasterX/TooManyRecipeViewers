package dev.nolij.toomanyrecipeviewers.impl.jei.api.gui.ingredient;

import dev.emi.emi.screen.EmiScreenManager;
import mezz.jei.api.gui.builder.IIngredientConsumer;
import mezz.jei.api.gui.builder.ITooltipBuilder;
import mezz.jei.api.gui.ingredient.IRecipeSlotDrawable;
import mezz.jei.api.ingredients.ITypedIngredient;
import mezz.jei.api.recipe.RecipeIngredientRole;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.TagKey;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

@SuppressWarnings("NonExtendableApiUsage")
public interface ITMRVRecipeSlotDrawable extends IRecipeSlotDrawable, ITMRVSlotWidget {
	
	@SuppressWarnings("removal")
	@Override
	default void draw(GuiGraphics guiGraphics) {
		render(guiGraphics, EmiScreenManager.lastMouseX, EmiScreenManager.lastMouseY, 0F);
	}
	
	@SuppressWarnings("removal")
	@Override
	default void drawHoverOverlays(GuiGraphics guiGraphics) {}
	
	@SuppressWarnings("removal")
	@Override
	default List<Component> getTooltip() {
		return List.of();
	}
	
	@SuppressWarnings("removal")
	@Override
	default void getTooltip(ITooltipBuilder tooltipBuilder) {}
	
	@Override
	default void drawTooltip(GuiGraphics guiGraphics, int i, int i1) {}
	
	@SuppressWarnings("removal")
	@Override
	default boolean isMouseOver(double x, double y) {
		return getRect().contains((int) x, (int) y);
	}
	
	@SuppressWarnings("removal")
	@Override
	default void addTooltipCallback(mezz.jei.api.gui.ingredient.IRecipeSlotTooltipCallback tooltipCallback) {}
	
	@SuppressWarnings("removal")
	@Override
	default Rect2i getAreaIncludingBackground() {
		return getRect();
	}
	
	@Override
	default void drawHighlight(GuiGraphics guiGraphics, int colour) {}
	
	@Override
	default IIngredientConsumer createDisplayOverrides() {
		return getState().createDisplayOverrides();
	}
	
	@Override
	default void clearDisplayOverrides() {
		getState().clearDisplayOverrides();
	}
	
	@SuppressWarnings("removal")
	@Override
	default Rect2i getRect() {
		return getState().rect().toMutable();
	}
	
	@Override
	default void setPosition(int x, int y) {
		getState().setPosition(x, y);
	}
	
	@Override
	default Stream<ITypedIngredient<?>> getAllIngredients() {
		return getState().activeCollector().stream();
	}
	
	@Override
	default List<@Nullable ITypedIngredient<?>> getAllIngredientsList() {
		return getState().activeCollector().getCollectedIngredients();
	}
	
	@Override
	default Optional<ITypedIngredient<?>> getDisplayedIngredient() {
		return Optional.ofNullable(getState().displayedIngredient());
	}
	
	@Override
	default RecipeIngredientRole getRole() {
		return getState().role;
	}
	
	@Override
	default boolean isEmpty() {
		return getState().activeCollector().isEmpty();
	}
	
	@Override
	default Optional<String> getSlotName() {
		return getState().slotName();
	}
	
	//? if >=21.1
	@Override
	default Optional<TagKey<?>> getTagKey() {
		//? if >=21.1
		return TMRVTagKeys.getTagKeyEquivalent(getState().ingredientManager, getState().activeCollector().getCollectedIngredients());
		//? if <21.1
		//return Optional.empty();
	}
	
	//? if >=21.1
	@Override
	default Stream<ITypedIngredient<?>> getDisplayedIngredients() {
		// every candidate the slot can cycle through, like JEI's RecipeSlotIngredients
		return getAllIngredients();
	}
	
}
