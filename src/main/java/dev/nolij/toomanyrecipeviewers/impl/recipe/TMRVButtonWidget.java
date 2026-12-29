//? if >=21.1 {
package dev.nolij.toomanyrecipeviewers.impl.recipe;

import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.placement.HorizontalAlignment;
import mezz.jei.api.gui.placement.VerticalAlignment;
import mezz.jei.api.gui.widgets.ICycleButtonWidget;
import mezz.jei.api.gui.widgets.IButtonWidget;
import mezz.jei.api.gui.widgets.IRecipeWidgetTooltipCallback;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.world.inventory.tooltip.TooltipComponent;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;

/**
 * EMI does not deliver clicks to recipe widgets, so recipe buttons are inert.
 * They exist to satisfy the JEI 19.70 builder API without dropping a plugin's widget registration.
 */
class TMRVButtonWidget implements IButtonWidget<TMRVButtonWidget> {
	private int x;
	private int y;
	private int width = 20;
	private int height = 20;

	TMRVButtonWidget(int x, int y) {
		this.x = x;
		this.y = y;
	}

	@Override
	public TMRVButtonWidget setMessage(Component message) {
		return this;
	}

	@Override
	public TMRVButtonWidget setIcon(IDrawable icon) {
		return this;
	}

	@Override
	public TMRVButtonWidget setActive(boolean active) {
		return this;
	}

	@Override
	public TMRVButtonWidget setVisible(boolean visible) {
		return this;
	}

	@Override
	public TMRVButtonWidget setTooltip(FormattedText tooltip) {
		return this;
	}

	@Override
	public TMRVButtonWidget setTooltip(Collection<? extends FormattedText> tooltip) {
		return this;
	}

	@Override
	public TMRVButtonWidget setTooltip(TooltipComponent tooltip) {
		return this;
	}

	@Override
	public TMRVButtonWidget setTooltip(IRecipeWidgetTooltipCallback callback) {
		return this;
	}

	@Override
	public TMRVButtonWidget setPosition(int x, int y) {
		this.x = x;
		this.y = y;
		return this;
	}

	@Override
	public TMRVButtonWidget setPosition(int x, int y, int width, int height, HorizontalAlignment horizontalAlignment, VerticalAlignment verticalAlignment) {
		this.x = x + horizontalAlignment.getXPos(width, getWidth());
		this.y = y + verticalAlignment.getYPos(height, getHeight());
		return this;
	}

	@Override
	public int getWidth() {
		return width;
	}

	@Override
	public int getHeight() {
		return height;
	}
}

class TMRVCycleButtonWidget<T> implements ICycleButtonWidget<T> {
	private final List<T> values;
	private final Consumer<T> onValueChanged;
	private T value;
	private int x;
	private int y;

	TMRVCycleButtonWidget(List<T> values, T initialValue, int x, int y, Consumer<T> onValueChanged) {
		this.values = new ArrayList<>(values);
		this.value = initialValue;
		this.x = x;
		this.y = y;
		this.onValueChanged = onValueChanged;
	}

	@Override
	public ICycleButtonWidget<T> setMessage(Function<T, Component> message) {
		return this;
	}

	@Override
	public ICycleButtonWidget<T> setIcon(Function<T, IDrawable> icon) {
		return this;
	}

	@Override
	public T getValue() {
		return value;
	}

	@Override
	public ICycleButtonWidget<T> setValue(T value) {
		this.value = value;
		return this;
	}

	@Override
	public ICycleButtonWidget<T> setMessage(Component message) {
		return this;
	}

	@Override
	public ICycleButtonWidget<T> setIcon(IDrawable icon) {
		return this;
	}

	@Override
	public ICycleButtonWidget<T> setActive(boolean active) {
		return this;
	}

	@Override
	public ICycleButtonWidget<T> setVisible(boolean visible) {
		return this;
	}

	@Override
	public ICycleButtonWidget<T> setTooltip(FormattedText tooltip) {
		return this;
	}

	@Override
	public ICycleButtonWidget<T> setTooltip(Collection<? extends FormattedText> tooltip) {
		return this;
	}

	@Override
	public ICycleButtonWidget<T> setTooltip(TooltipComponent tooltip) {
		return this;
	}

	@Override
	public ICycleButtonWidget<T> setTooltip(IRecipeWidgetTooltipCallback callback) {
		return this;
	}

	@Override
	public ICycleButtonWidget<T> setPosition(int x, int y) {
		this.x = x;
		this.y = y;
		return this;
	}

	@Override
	public ICycleButtonWidget<T> setPosition(int x, int y, int width, int height, HorizontalAlignment horizontalAlignment, VerticalAlignment verticalAlignment) {
		this.x = x + horizontalAlignment.getXPos(width, getWidth());
		this.y = y + verticalAlignment.getYPos(height, getHeight());
		return this;
	}

	@Override
	public int getWidth() {
		return 20;
	}

	@Override
	public int getHeight() {
		return 20;
	}

	/**
	 * EMI has no click delivery to recipe widgets; the callback stays unused so the
	 * builder chain a plugin expects still resolves.
	 */
	@SuppressWarnings("unused")
	private void cycle() {
		int index = values.indexOf(value);
		if (index < 0 || values.isEmpty()) return;
		value = values.get((index + 1) % values.size());
		onValueChanged.accept(value);
	}
}
//?}
