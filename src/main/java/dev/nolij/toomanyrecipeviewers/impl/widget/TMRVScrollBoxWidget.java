//? if >=21.1 {
package dev.nolij.toomanyrecipeviewers.impl.widget;

import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.widgets.IScrollBoxWidget;
import mezz.jei.api.gui.widgets.ScrollbarVisibility;
import mezz.jei.common.gui.elements.DrawableBlank;
import mezz.jei.common.gui.elements.DrawableWrappedText;
import mezz.jei.common.util.ImmutableRect2i;
import mezz.jei.common.util.MathUtil;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.navigation.ScreenPosition;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.network.chat.FormattedText;

import java.util.List;

import static dev.nolij.toomanyrecipeviewers.TooManyRecipeViewersMod.LOGGER;

/**
 * EMI never dispatches scroll or drag events to recipe widgets, so the content area is
 * drawn unscrolled. JEI's AbstractScrollWidget is not vendored: it reads MezzConfig for
 * its scrollbar visibility and pulls in the whole input-interaction package.
 */
public class TMRVScrollBoxWidget implements IScrollBoxWidget {

	private final ImmutableRect2i area;
	private IDrawable contents = DrawableBlank.EMPTY;

	public TMRVScrollBoxWidget(int width, int height, int x, int y) {
		this.area = new ImmutableRect2i(x, y, width, height);
	}

	@Override
	public IScrollBoxWidget setScrollbarVisibility(ScrollbarVisibility visibility) {
		LOGGER.debug("TMRV does not support scroll bar visibility settings; ignoring {}", visibility);
		return this;
	}

	@Override
	public int getContentAreaWidth() {
		return area.width();
	}

	@Override
	public int getContentAreaHeight() {
		return area.height();
	}

	@Override
	public IScrollBoxWidget setContents(IDrawable contents) {
		this.contents = contents;
		return this;
	}

	@Override
	public IScrollBoxWidget setContents(List<FormattedText> text) {
		this.contents = new DrawableWrappedText(text, getContentAreaWidth());
		return this;
	}

	@Override
	public ScreenPosition getPosition() {
		return area.getScreenPosition();
	}

	@Override
	public ScreenRectangle getArea() {
		return area.toScreenRectangle();
	}
	
	@Override
	public ScreenRectangle getScreenRectangle() {
		return area.toScreenRectangle();
	}

	@Override
	public void drawWidget(GuiGraphics graphics, double mouseX, double mouseY) {
		graphics.pose().pushPose();
		try {
			// the caller already translated the pose to area.x()/area.y(), so the scissor rect must be local
			final var local = new ImmutableRect2i(0, 0, area.width(), area.height());
			final var scissor = MathUtil.transform(local, graphics.pose().last().pose());
			graphics.enableScissor(scissor.left(), scissor.top(), scissor.right(), scissor.bottom());
			contents.draw(graphics);
		} finally {
			graphics.disableScissor();
			graphics.pose().popPose();
		}
	}
}
//?}
