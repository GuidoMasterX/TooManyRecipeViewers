//? if >=21.1 {
package dev.nolij.toomanyrecipeviewers.impl.widget;

import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.widgets.IScrollBoxWidget;
import mezz.jei.common.gui.elements.DrawableBlank;
import mezz.jei.common.gui.elements.DrawableWrappedText;
import mezz.jei.common.util.ImmutableRect2i;
import mezz.jei.common.util.MathUtil;
import mezz.jei.library.gui.widgets.AbstractScrollWidget;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.FormattedText;

import java.util.List;

public class TMRVScrollBoxWidget extends AbstractScrollWidget implements IScrollBoxWidget {

	private static final int SMOOTH_SCROLL_RATE = 20;

	private IDrawable contents = DrawableBlank.EMPTY;

	public TMRVScrollBoxWidget(int width, int height, int x, int y) {
		super(new ImmutableRect2i(x, y, width, height));
	}

	@Override
	public int getContentAreaWidth() {
		return contentsArea.width();
	}

	@Override
	public int getContentAreaHeight() {
		return contentsArea.height();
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
	protected int getVisibleAmount() {
		return contentsArea.height();
	}

	@Override
	protected int getHiddenAmount() {
		return Math.max(0, contents.getHeight() - contentsArea.height());
	}

	@Override
	protected void drawContents(GuiGraphics graphics, double mouseX, double mouseY, float partialTick) {
		graphics.pose().pushPose();
		try {
			final var area = MathUtil.transform(contentsArea, graphics.pose().last().pose());
			graphics.enableScissor(area.left(), area.top(), area.right(), area.bottom());
			graphics.pose().translate(0.0, -getHiddenAmount() * partialTick, 0.0);
			contents.draw(graphics);
		} finally {
			graphics.disableScissor();
			graphics.pose().popPose();
		}
	}

	@Override
	protected float calculateScrollAmount(double scrollAmount) {
		return (float) (scrollAmount * SMOOTH_SCROLL_RATE / contents.getHeight());
	}
}
//?}
