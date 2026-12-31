package dev.nolij.toomanyrecipeviewers.impl.jei.api.gui.widgets;

import dev.emi.emi.api.widget.SlotWidget;
import dev.emi.emi.api.widget.WidgetHolder;
import dev.nolij.toomanyrecipeviewers.impl.jei.api.gui.ingredient.ITMRVSlotWidget;
import dev.nolij.toomanyrecipeviewers.impl.widget.ScrollBarWidget;
import mezz.jei.api.gui.ingredient.IRecipeSlotDrawable;
import mezz.jei.api.gui.inputs.RecipeSlotUnderMouse;
import mezz.jei.api.gui.placement.HorizontalAlignment;
import mezz.jei.api.gui.placement.VerticalAlignment;
import mezz.jei.api.gui.widgets.IScrollGridWidget;
//? if >=21.1 {
import mezz.jei.api.gui.widgets.ScrollbarVisibility;
//?}
import mezz.jei.common.util.ImmutableRect2i;
import net.minecraft.client.gui.navigation.ScreenPosition;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static dev.nolij.toomanyrecipeviewers.TooManyRecipeViewersMod.LOGGER;

public class ScrollGridWidget implements IScrollGridWidget {
	
	private static final int SLOT_SIZE = 18;
	private static final int SCROLL_BAR_WIDTH = 10;
	
	private final WidgetHolder widgets;
	private final List<ITMRVSlotWidget> slots = new ArrayList<>();
	private final int columns;
	private final int visibleRows;
	
	private ImmutableRect2i rect;
	
	private @Nullable ScrollBarWidget scrollBar;
	
	public ScrollGridWidget(WidgetHolder widgets, List<IRecipeSlotDrawable> slots, int columns, int visibleRows) {
		this.widgets = widgets;
		for (final var slot : slots) {
			final var tmrvSlotWidget = requireSlot(slot);
			tmrvSlotWidget.drawBack(true);
			this.slots.add(tmrvSlotWidget);
		}
		
		this.columns = columns;
		this.visibleRows = visibleRows;
		
		if (rowCount(this.slots.size()) > visibleRows)
			addScrollBar(rowCount(this.slots.size()));
		this.rect = new ImmutableRect2i(0, 0, gridWidth(), SLOT_SIZE * visibleRows);
		placeScrollBar();
		updateGrid();
	}
	
	private static ITMRVSlotWidget requireSlot(IRecipeSlotDrawable slot) {
		if (slot instanceof ITMRVSlotWidget tmrvSlotWidget)
			return tmrvSlotWidget;
		
		throw new IllegalStateException();
	}
	
	private int gridWidth() {
		return SLOT_SIZE * columns + (scrollBar == null ? 0 : SCROLL_BAR_WIDTH);
	}
	
	private int rowCount(int slotCount) {
		return (int) Math.ceil(((double) slotCount) / (double) columns);
	}
	
	private void addScrollBar(int rows) {
		scrollBar = widgets.add(new ScrollBarWidget(ImmutableRect2i.EMPTY, rows, visibleRows, this::updateGrid));
	}
	
	private void placeScrollBar() {
		if (scrollBar != null)
			scrollBar.setRect(rect.keepRight(SCROLL_BAR_WIDTH).addOffset(0, -1));
	}
	
	private void updateGrid() {
		for (var i = 0; i < slots.size(); i++) {
			final var slot = slots.get(i);
			final var column = i % columns;
			final var row = i / columns;
			final var renderRow = scrollBar == null ? row : row - scrollBar.getScroll();
			if (renderRow < 0 || renderRow >= visibleRows) {
				slot.setVisible(false);
			} else {
				slot.setVisible(true);
				slot.setPosition(rect.x() + column * SLOT_SIZE, rect.y() + renderRow * SLOT_SIZE);
			}
		}
	}
	
	@Override
	public ScreenRectangle getScreenRectangle() {
		return rect.toScreenRectangle();
	}
	
	@Override
	public IScrollGridWidget setPosition(int x, int y) {
		rect = rect.setPosition(x + 1, y);
		placeScrollBar();
		updateGrid();
		return this;
	}
	
	@Override
	public IScrollGridWidget setPosition(int x, int y, int width, int height, HorizontalAlignment horizontalAlignment, VerticalAlignment verticalAlignment) {
		return setPosition(x + horizontalAlignment.getXPos(width, getWidth()), y + verticalAlignment.getYPos(height, getHeight()));
	}
	
	@Override
	public int getWidth() {
		return rect.width();
	}
	
	@Override
	public int getHeight() {
		return rect.height();
	}
	
	@Override
	public Optional<RecipeSlotUnderMouse> getSlotUnderMouse(double x, double y) {
		// ISlottedRecipeWidget receives coordinates relative to the widget position (RecipeLayout subtracts it)
		final var mouseX = x + rect.x();
		final var mouseY = y + rect.y();
		if (!rect.contains(mouseX, mouseY))
			return Optional.empty();
		
		for (final var slot : slots) {
			if (slot instanceof SlotWidget widget && widget.getBounds().contains((int) mouseX, (int) mouseY)) {
				// TMRV slot bounds already use recipe coordinates, so the result needs no extra offset
				return Optional.of(new RecipeSlotUnderMouse((IRecipeSlotDrawable) slot, 0, 0));
			}
		}
		
		return Optional.empty();
	}
	
	//? if >=21.1 {
	@Override
	public IScrollGridWidget setSlots(List<IRecipeSlotDrawable> newSlots) {
		final var converted = new ArrayList<ITMRVSlotWidget>(newSlots.size());
		for (final var slot : newSlots) {
			final var tmrvSlotWidget = requireSlot(slot);
			tmrvSlotWidget.drawBack(true);
			converted.add(tmrvSlotWidget);
		}
		
		slots.clear();
		slots.addAll(converted);
		
		final var newRows = rowCount(slots.size());
		if (scrollBar != null) {
			scrollBar.setRows(newRows, visibleRows);
		} else if (newRows > visibleRows) {
			// rows added after the grid was built: grow a scroll bar so they stay reachable
			rect = new ImmutableRect2i(rect.x(), rect.y(), gridWidth() + SCROLL_BAR_WIDTH, rect.height());
			addScrollBar(newRows);
			placeScrollBar();
		}
		
		updateGrid();
		return this;
	}
	
	@Override
	public IScrollGridWidget setScrollbarVisibility(ScrollbarVisibility visibility) {
		LOGGER.debug("TMRV does not support scroll bar visibility settings; ignoring {}", visibility);
		return this;
	}
	//?}
	
	@Override
	public ScreenPosition getPosition() {
		return rect.getScreenPosition();
	}
	
}
