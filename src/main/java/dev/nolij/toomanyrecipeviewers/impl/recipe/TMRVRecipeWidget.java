package dev.nolij.toomanyrecipeviewers.impl.recipe;

import com.mojang.blaze3d.platform.InputConstants;
import dev.emi.emi.api.recipe.EmiRecipe;
import dev.emi.emi.api.render.EmiTexture;
import dev.emi.emi.api.widget.Bounds;
import dev.emi.emi.api.widget.Widget;
import dev.emi.emi.api.widget.WidgetHolder;
import dev.emi.emi.jemi.impl.JemiTooltipBuilder;
import dev.emi.emi.runtime.EmiDrawContext;
import dev.emi.emi.screen.EmiScreenManager;
import dev.nolij.toomanyrecipeviewers.impl.jei.api.gui.builder.RecipeLayoutBuilder;
import dev.nolij.toomanyrecipeviewers.impl.jei.api.gui.widgets.ScrollGridWidget;
import dev.nolij.toomanyrecipeviewers.impl.widget.DeferredPlaceableWidget;
import dev.nolij.toomanyrecipeviewers.impl.widget.DrawableWidget;
import dev.nolij.toomanyrecipeviewers.impl.widget.FillingFlameWidget;
//? if >=21.1 {
import dev.nolij.toomanyrecipeviewers.impl.widget.JeiDrawableWidget;
//?}
import dev.nolij.toomanyrecipeviewers.impl.widget.TextWidget;
import mezz.jei.api.gui.builder.ITooltipBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotDrawablesView;
import mezz.jei.api.gui.ingredient.IRecipeSlotView;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.gui.inputs.IJeiGuiEventListener;
import mezz.jei.api.gui.inputs.IJeiInputHandler;
import mezz.jei.api.gui.placement.IPlaceable;
//? if >=21.1 {
import mezz.jei.api.gui.widgets.IButtonWidget;
import mezz.jei.api.gui.widgets.ICycleButtonWidget;
import mezz.jei.api.gui.widgets.IDrawableWidget;
//?}
import mezz.jei.api.gui.widgets.IRecipeExtrasBuilder;
import mezz.jei.api.gui.widgets.IRecipeWidget;
import mezz.jei.api.gui.widgets.IScrollBoxWidget;
import mezz.jei.api.gui.widgets.IScrollGridWidget;
import mezz.jei.api.gui.widgets.ISlottedRecipeWidget;
import mezz.jei.api.gui.widgets.ITextWidget;
import mezz.jei.api.recipe.RecipeIngredientRole;
//? if >=21.1 {
import dev.nolij.toomanyrecipeviewers.impl.widget.TMRVScrollBoxWidget;
import mezz.jei.common.input.InputPhase;
import mezz.jei.common.input.UserInput;
//?} else {
/*import mezz.jei.gui.input.InputType;
import mezz.jei.gui.input.UserInput;
import mezz.jei.library.gui.widgets.ScrollBoxRecipeWidget;
*///?}
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.network.chat.FormattedText;
import org.jetbrains.annotations.Unmodifiable;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

abstract class TMRVRecipeWidget extends Widget implements IRecipeExtrasBuilder {
	
	protected static class RecipeSlotsView implements IRecipeSlotsView {
		protected final List<IRecipeSlotView> slots = new ArrayList<>();
		
		@Override
		public @Unmodifiable List<IRecipeSlotView> getSlotViews() {
			return slots;
		}
	}
	
	protected static class RecipeSlotDrawablesView implements IRecipeSlotDrawablesView {
		protected final List<IRecipeSlotDrawable> slots = new ArrayList<>();
		
		@Override
		public @Unmodifiable List<IRecipeSlotDrawable> getSlots() {
			return slots;
		}
	}
	
	private final WidgetHolder widgets;
	protected final RecipeSlotsView slotsView;
	protected final RecipeSlotDrawablesView slotDrawablesView;
	protected final Bounds bounds;
	
	private final ArrayList<IRecipeWidget> recipeWidgets = new ArrayList<>();
	private final ArrayList<IJeiInputHandler> inputHandlers = new ArrayList<>();
	private final ArrayList<IJeiGuiEventListener> guiEventListeners = new ArrayList<>();
	
	// recipe-local mouse position, captured in render; key events arrive without coordinates
	private int lastMouseX = 0;
	private int lastMouseY = 0;
	
	TMRVRecipeWidget(WidgetHolder widgets, int width, int height) {
		this.widgets = widgets;
		this.slotsView = new RecipeSlotsView();
		this.slotDrawablesView = new RecipeSlotDrawablesView();
		this.bounds = new Bounds(0, 0, width, height);
	}
	
	void addSlotWidgets(RecipeLayoutBuilder builder, EmiRecipe emiRecipe) {
		for (final var slot : builder.getSlots()) {
			if (!slot.isVisible())
				continue;
			
			final var widget = widgets.add(slot.build());
			slotsView.slots.add((IRecipeSlotView) widget);
			slotDrawablesView.slots.add((IRecipeSlotDrawable) widget);
			
			if (slot.role == RecipeIngredientRole.OUTPUT)
				widget.recipeContext(emiRecipe);
		}
	}
	
	@Override
	public Bounds getBounds() {
		return bounds;
	}
	
	protected abstract void renderSetup(EmiDrawContext context, int mouseX, int mouseY, float delta);
	
	@Override
	public void render(GuiGraphics draw, int mouseX, int mouseY, float delta) {
		lastMouseX = mouseX;
		lastMouseY = mouseY;
		
		final var context = EmiDrawContext.wrap(draw);
		
		renderSetup(context, mouseX, mouseY, delta);
		
		for (final var recipeWidget : recipeWidgets) {
			context.push();
			
			final var position = recipeWidget.getPosition();
			context.matrices().translate(position.x(), position.y(), 0F);
			
			recipeWidget.drawWidget(context.raw(), mouseX - position.x(), mouseY - position.y());
			
			context.resetColor();
			context.pop();
		}
	}
	
	protected abstract void buildTooltip(ITooltipBuilder builder, int mouseX, int mouseY);
	
	@Override
	public List<ClientTooltipComponent> getTooltip(int mouseX, int mouseY) {
		// this widget renders before the slots; a non-empty list here would hide the ingredient
		// tooltip under the cursor, so let the slot widget own that case
		for (final var slot : slotDrawablesView.slots) {
			// EMI widgets expose the real (expanded) bounds; ITMRVRecipeSlotDrawable.isMouseOver uses the
			// inner 16x16 rect, which would miss the output slot border
			final var hovered = slot instanceof dev.emi.emi.api.widget.Widget widget
				? widget.getBounds().contains(mouseX, mouseY)
				: slot.isMouseOver(mouseX, mouseY);
			if (hovered)
				return List.of();
		}
		
		final var tooltipBuilder = new JemiTooltipBuilder();
		buildTooltip(tooltipBuilder, mouseX, mouseY);
		for (final var recipeWidget : recipeWidgets) {
			// JEI 15.49 has no getScreenRectangle() on IRecipeWidget
			//? if >=21.1 {
			final var rect = recipeWidget.getScreenRectangle();
			if (rect != null && !containsPoint(rect, mouseX, mouseY))
				continue;
			//?}
			
			final var position = recipeWidget.getPosition();
			recipeWidget.getTooltip(tooltipBuilder, mouseX - position.x(), mouseY - position.y());
		}
		
		return tooltipBuilder.tooltip;
	}
	
	@Override
	public boolean mouseClicked(int mouseX, int mouseY, int button) {
		//? if >=21.1 {
		return
			handleInput(mouseX, mouseY, InputConstants.Type.MOUSE.getOrCreate(button), 0, InputPhase.PRESS) &&
				handleInput(mouseX, mouseY, InputConstants.Type.MOUSE.getOrCreate(button), 0, InputPhase.RELEASE);
		//?} else {
		/*return
			handleInput(mouseX, mouseY, InputConstants.Type.MOUSE.getOrCreate(button), 0, InputType.SIMULATE) &&
				handleInput(mouseX, mouseY, InputConstants.Type.MOUSE.getOrCreate(button), 0, InputType.EXECUTE);
		*///?}
	}
	
	@Override
	public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
		//? if >=21.1 {
		return handleInput(lastMouseX, lastMouseY, UserInput.fromVanilla(keyCode, scanCode, modifiers));
		//?} else {
		/*return handleInput(lastMouseX, lastMouseY, InputConstants.getKey(keyCode, scanCode), modifiers, InputType.IMMEDIATE);
		*///?}
	}
	
	private static boolean containsPoint(ScreenRectangle area, int x, int y) {
		return
			area.top() <= y && y <= area.bottom() &&
				area.left() <= x && x <= area.right();
	}
	
	protected abstract boolean handleInput(int mouseX, int mouseY, InputConstants.Key key);
	
	//? if >=21.1 {
	private boolean handleInput(int mouseX, int mouseY, InputConstants.Key key, int modifiers, InputPhase phase) {
		return handleInput(mouseX, mouseY, new UserInput(key, mouseX, mouseY, modifiers, phase));
	}
	//?} else {
	/*private boolean handleInput(int mouseX, int mouseY, InputConstants.Key key, int modifiers, InputType inputType) {
		return handleInput(mouseX, mouseY, new UserInput(key, mouseX, mouseY, modifiers, inputType));
	}
	*///?}
	
	private boolean handleInput(int mouseX, int mouseY, UserInput input) {
		
		for (final var inputHandler : inputHandlers) {
			final var area = inputHandler.getArea();
			if (containsPoint(area, mouseX, mouseY)) {
				final var position = area.position();
				if (inputHandler.handleInput(mouseX - position.x(), mouseY - position.y(), input))
					return true;
			}
		}
		final var key = input.getKey();
		for (final var guiEventListener : guiEventListeners) {
			final var area = guiEventListener.getArea();
			if (containsPoint(area, mouseX, mouseY)) {
				final var position = area.position();
				final var x = mouseX - position.x();
				final var y = mouseY - position.y();
				if (switch (key.getType()) {
					case MOUSE -> guiEventListener.mouseReleased(x, y, key.getValue());
					case KEYSYM -> guiEventListener.keyPressed(x, y, key.getValue(), 0, input.getModifiers());
					default -> false;
				})
					return true;
			}
		}
		
		return handleInput(mouseX, mouseY, key);
	}
	
	@Override
	public IRecipeSlotDrawablesView getRecipeSlots() {
		return slotDrawablesView;
	}
	
	@Override
	public void addDrawable(IDrawable drawable, int x, int y) {
		widgets.add(new DrawableWidget(drawable, x, y));
	}
	
	@Override
	public IPlaceable<?> addDrawable(IDrawable drawable) {
		return widgets.add(new DrawableWidget(drawable));
	}
	
	//? if >=21.1 {
	@Override
	public IDrawableWidget addDrawableWidget(IDrawable drawable) {
		return widgets.add(new JeiDrawableWidget(drawable));
	}

	@Override
	public IDrawableWidget addTooltipArea(int x, int y, int width, int height) {
		return widgets.add(new JeiDrawableWidget(x, y, width, height));
	}

	@Override
	public IButtonWidget<?> addButton(int x, int y, Runnable onPress) {
		return new TMRVButtonWidget(x, y);
	}

	@Override
	public <T> ICycleButtonWidget<T> addCycleButton(List<T> values, T initialValue, int x, int y, Consumer<T> onValueChanged) {
		return new TMRVCycleButtonWidget<>(values, initialValue, x, y, onValueChanged);
	}
	//?}
	
	@Override
	public void addWidget(IRecipeWidget recipeWidget) {
		recipeWidgets.add(recipeWidget);
	}
	
	@Override
	public void addSlottedWidget(ISlottedRecipeWidget slottedRecipeWidget, List<IRecipeSlotDrawable> slots) {
		addWidget(slottedRecipeWidget);
		if (slottedRecipeWidget instanceof IJeiInputHandler inputHandler)
			addInputHandler(inputHandler);
		if (slottedRecipeWidget instanceof IJeiGuiEventListener guiEventListener)
			addGuiEventListener(guiEventListener);
	}
	
	@Override
	public void addInputHandler(IJeiInputHandler inputHandler) {
		inputHandlers.add(inputHandler);
	}
	
	@Override
	public void addGuiEventListener(IJeiGuiEventListener listener) {
		guiEventListeners.add(listener);
	}
	
	@Override
	public IScrollBoxWidget addScrollBoxWidget(int width, int height, int x, int y) {
		//? if >=21.1 {
		final var widget = new TMRVScrollBoxWidget(width, height, x, y);
		//?} else {
		/*final var widget = new ScrollBoxRecipeWidget(width, height, x, y);
		*///?}
		addWidget(widget);
		addInputHandler(widget);
		return widget;
	}
	
	@Override
	public IScrollGridWidget addScrollGridWidget(List<IRecipeSlotDrawable> slots, int columns, int visibleRows) {
		return new ScrollGridWidget(widgets, slots, columns, visibleRows);
	}
	
	private DeferredPlaceableWidget addTexture(EmiTexture texture) {
		return new DeferredPlaceableWidget((x, y) -> widgets.addTexture(texture, x, y), texture.width, texture.height);
	}
	
	@Override
	public IPlaceable<?> addRecipeArrow() {
		return addTexture(EmiTexture.EMPTY_ARROW);
	}
	
	@Override
	public IPlaceable<?> addRecipePlusSign() {
		return addTexture(EmiTexture.PLUS);
	}
	
	@Override
	public IPlaceable<?> addAnimatedRecipeArrow(int cookTime) {
		return new DeferredPlaceableWidget((x, y) -> widgets.addFillingArrow(x, y, cookTime * 50), EmiTexture.EMPTY_ARROW.width, EmiTexture.EMPTY_ARROW.height);
	}
	
	@Override
	public IPlaceable<?> addAnimatedRecipeFlame(int cookTime) {
		return new DeferredPlaceableWidget((x, y) -> widgets.add(new FillingFlameWidget(x, y, cookTime * 50)), EmiTexture.EMPTY_FLAME.width, EmiTexture.EMPTY_FLAME.height);
	}
	
	//? if >=21.1 {
	@Override
	public IDrawableWidget addRecipeArrowWidget() {
		return widgets.add(new JeiDrawableWidget(EmiTexture.EMPTY_ARROW));
	}

	@Override
	public IDrawableWidget addRecipePlusSignWidget() {
		return widgets.add(new JeiDrawableWidget(EmiTexture.PLUS));
	}

	@Override
	public IDrawableWidget addAnimatedRecipeArrowWidget(int cookTime) {
		return widgets.add(new JeiDrawableWidget(EmiTexture.EMPTY_ARROW, EmiTexture.FULL_ARROW, cookTime * 50L));
	}

	@Override
	public IDrawableWidget addAnimatedRecipeFlameWidget(int cookTime) {
		return widgets.add(new JeiDrawableWidget(EmiTexture.EMPTY_FLAME, EmiTexture.FULL_FLAME, cookTime * 50L));
	}
	//?}
	
	@Override
	public ITextWidget addText(List<FormattedText> lines, int maxWidth, int maxHeight) {
		return widgets.add(new TextWidget(lines, maxWidth, maxHeight));
	}
	
}
