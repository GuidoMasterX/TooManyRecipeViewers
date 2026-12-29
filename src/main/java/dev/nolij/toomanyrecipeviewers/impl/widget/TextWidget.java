package dev.nolij.toomanyrecipeviewers.impl.widget;

import dev.emi.emi.api.widget.Bounds;
import dev.emi.emi.api.widget.Widget;
import dev.emi.emi.runtime.EmiDrawContext;
import dev.emi.emi.jemi.impl.JemiTooltipBuilder;
import mezz.jei.api.gui.placement.HorizontalAlignment;
import mezz.jei.api.gui.placement.VerticalAlignment;
//? if >=21.1 {
import mezz.jei.api.gui.widgets.IRecipeWidgetTooltipCallback;
//?}
import mezz.jei.api.gui.widgets.ITextWidget;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.world.inventory.tooltip.TooltipComponent;

import java.util.Collection;
import java.util.List;

public class TextWidget extends Widget implements ITextWidget {
	
	private final mezz.jei.common.gui.elements.TextWidget delegate;
	
	public TextWidget(List<FormattedText> lines, int maxWidth, int maxHeight) {
		this.delegate = new mezz.jei.common.gui.elements.TextWidget(lines, 0, 0, maxWidth, maxHeight);
	}
	
	@Override
	public ITextWidget setPosition(int x, int y) {
		delegate.setPosition(x, y);
		return this;
	}
	
	@Override
	public ITextWidget setPosition(int x, int y, int width, int height, HorizontalAlignment horizontalAlignment, VerticalAlignment verticalAlignment) {
		delegate.setPosition(x + horizontalAlignment.getXPos(width, getWidth()), y + verticalAlignment.getYPos(height, getHeight()));
		return this;
	}
	
	@Override
	public int getWidth() {
		return delegate.getWidth();
	}
	
	@Override
	public int getHeight() {
		return delegate.getHeight();
	}
	
	@Override
	public Bounds getBounds() {
		final var position = delegate.getPosition();
		return new Bounds(position.x(), position.y(), getWidth(), getHeight());
	}
	
	@Override
	public void render(GuiGraphics draw, int mouseX, int mouseY, float delta) {
		final var position = delegate.getPosition();
		final var context = EmiDrawContext.wrap(draw);
		context.push();
		context.matrices().translate(position.x(), position.y(), 0);
		delegate.drawWidget(context.raw(), mouseX, mouseY);
		context.pop();
	}
	
	//region ITextWidget
	@Override
	public List<ClientTooltipComponent> getTooltip(int mouseX, int mouseY) {
		final var builder = new JemiTooltipBuilder();
		final var position = delegate.getPosition();
		delegate.getTooltip(builder, mouseX - position.x(), mouseY - position.y());
		return builder.tooltip;
	}
	
	@Override
	public ITextWidget setFont(Font font) {
		delegate.setFont(font);
		return this;
	}
	
	@Override
	public ITextWidget setColor(int colour) {
		delegate.setColor(colour);
		return this;
	}
	
	@Override
	public ITextWidget setLineSpacing(int spacing) {
		delegate.setLineSpacing(spacing);
		return this;
	}
	
	@Override
	public ITextWidget setShadow(boolean shadow) {
		delegate.setShadow(shadow);
		return this;
	}
	
	@Override
	public ITextWidget setTextAlignment(HorizontalAlignment horizontalAlignment) {
		delegate.setTextAlignment(horizontalAlignment);
		return this;
	}
	
	@Override
	public ITextWidget setTextAlignment(VerticalAlignment verticalAlignment) {
		delegate.setTextAlignment(verticalAlignment);
		return this;
	}
	
	//? if >=21.1 {
	@Override
	public ITextWidget setTooltip(FormattedText text) {
		delegate.setTooltip(text);
		return this;
	}
	
	@Override
	public ITextWidget setTooltip(Collection<? extends FormattedText> texts) {
		delegate.setTooltip(texts);
		return this;
	}
	
	@Override
	public ITextWidget setTooltip(TooltipComponent tooltipComponent) {
		delegate.setTooltip(tooltipComponent);
		return this;
	}
	
	@Override
	public ITextWidget setTooltip(IRecipeWidgetTooltipCallback tooltipCallback) {
		delegate.setTooltip(tooltipCallback);
		return this;
	}
	//?}
	//endregion
	
}
