//? if >=21.1 {
package dev.nolij.toomanyrecipeviewers.impl.widget;

import dev.emi.emi.api.render.EmiTexture;
import dev.emi.emi.api.widget.Bounds;
import dev.emi.emi.api.widget.Widget;
import dev.emi.emi.jemi.impl.JemiTooltipBuilder;
import dev.emi.emi.runtime.EmiDrawContext;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.placement.HorizontalAlignment;
import mezz.jei.api.gui.placement.VerticalAlignment;
import mezz.jei.api.gui.widgets.IDrawableWidget;
import mezz.jei.api.gui.widgets.IRecipeWidgetTooltipCallback;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import org.jetbrains.annotations.Nullable;

import java.util.Collection;
import java.util.List;

public class JeiDrawableWidget extends Widget implements IDrawableWidget {
	
	private final @Nullable IDrawable drawable;
	private final @Nullable EmiTexture baseTexture;
	private final @Nullable EmiTexture fillTexture;
	private final long animationTime;
	
	private final int width, height;
	private int x, y;
	private @Nullable IRecipeWidgetTooltipCallback tooltipCallback;
	
	public JeiDrawableWidget(IDrawable drawable) {
		this.drawable = drawable;
		this.baseTexture = null;
		this.fillTexture = null;
		this.animationTime = -1;
		this.width = drawable.getWidth();
		this.height = drawable.getHeight();
	}
	
	public JeiDrawableWidget(int x, int y, int width, int height) {
		this.drawable = null;
		this.baseTexture = null;
		this.fillTexture = null;
		this.animationTime = -1;
		this.width = width;
		this.height = height;
		this.x = x;
		this.y = y;
	}
	
	public JeiDrawableWidget(EmiTexture baseTexture) {
		this.drawable = null;
		this.baseTexture = baseTexture;
		this.fillTexture = null;
		this.animationTime = -1;
		this.width = baseTexture.width;
		this.height = baseTexture.height;
	}
	
	public JeiDrawableWidget(EmiTexture baseTexture, EmiTexture fillTexture, long animationTime) {
		this.drawable = null;
		this.baseTexture = baseTexture;
		this.fillTexture = fillTexture;
		this.animationTime = animationTime;
		this.width = baseTexture.width;
		this.height = baseTexture.height;
	}
	
	@Override
	public JeiDrawableWidget setPosition(int x, int y) {
		this.x = x;
		this.y = y;
		return this;
	}
	
	@Override
	public JeiDrawableWidget setPosition(int x, int y, int width, int height, HorizontalAlignment horizontalAlignment, VerticalAlignment verticalAlignment) {
		return setPosition(x + horizontalAlignment.getXPos(width, getWidth()), y + verticalAlignment.getYPos(height, getHeight()));
	}
	
	@Override
	public int getWidth() {
		return width;
	}
	
	@Override
	public int getHeight() {
		return height;
	}
	
	@Override
	public JeiDrawableWidget setTooltip(FormattedText text) {
		this.tooltipCallback = builder -> builder.add(text);
		return this;
	}
	
	@Override
	public JeiDrawableWidget setTooltip(Collection<? extends FormattedText> texts) {
		final var copy = List.copyOf(texts);
		this.tooltipCallback = builder -> builder.addAll(copy);
		return this;
	}
	
	@Override
	public JeiDrawableWidget setTooltip(TooltipComponent tooltipComponent) {
		this.tooltipCallback = builder -> builder.add(tooltipComponent);
		return this;
	}
	
	@Override
	public JeiDrawableWidget setTooltip(IRecipeWidgetTooltipCallback tooltipCallback) {
		this.tooltipCallback = tooltipCallback;
		return this;
	}
	
	@Override
	public Bounds getBounds() {
		return new Bounds(x, y, width, height);
	}
	
	@Override
	public void render(GuiGraphics draw, int mouseX, int mouseY, float delta) {
		if (drawable != null) {
			drawable.draw(draw, x, y);
			return;
		}
		
		if (baseTexture == null)
			return; // invisible tooltip area
		
		final var context = EmiDrawContext.wrap(draw);
		context.drawTexture(baseTexture.texture, x, y, baseTexture.width, baseTexture.height, baseTexture.u, baseTexture.v, baseTexture.regionWidth, baseTexture.regionHeight, baseTexture.textureWidth, baseTexture.textureHeight);
		
		if (fillTexture != null) {
			final var progress = (System.currentTimeMillis() % animationTime) / (double) animationTime;
			if (baseTexture.regionWidth > baseTexture.regionHeight) {
				// horizontal fill (arrow)
				final var fillWidth = (int) (baseTexture.regionWidth * progress);
				context.drawTexture(fillTexture.texture, x, y, fillWidth, baseTexture.height, fillTexture.u, fillTexture.v, fillWidth, fillTexture.regionHeight, fillTexture.textureWidth, fillTexture.textureHeight);
			} else {
				// vertical bottom-up fill (flame)
				final var fillHeight = (int) (baseTexture.regionHeight * progress);
				context.drawTexture(fillTexture.texture, x, y + baseTexture.height - fillHeight, baseTexture.width, fillHeight, fillTexture.u, fillTexture.v + fillTexture.regionHeight - fillHeight, fillTexture.regionWidth, fillHeight, fillTexture.textureWidth, fillTexture.textureHeight);
			}
		}
	}
	
	@Override
	public List<ClientTooltipComponent> getTooltip(int mouseX, int mouseY) {
		if (tooltipCallback == null)
			return List.of();
		
		final var builder = new JemiTooltipBuilder();
		tooltipCallback.onTooltip(builder);
		return builder.tooltip;
	}
	
}
//?}
