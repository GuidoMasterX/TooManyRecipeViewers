package dev.nolij.toomanyrecipeviewers.impl.widget;

import mezz.jei.common.util.ImmutableRect2i;
import org.junit.jupiter.api.Test;

import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

class ScrollBarWidgetTest {
	
	@Test
	void clicksScrollAndClamp() {
		final var scrolls = new AtomicInteger();
		final var bar = new ScrollBarWidget(new ImmutableRect2i(0, 0, 10, 50), 10, 5, scrolls::incrementAndGet);
		
		assertEquals(0, bar.getScroll());
		assertFalse(bar.mouseClicked(5, 5, 0)); // top button: cannot scroll below zero
		assertTrue(bar.mouseClicked(5, 45, 0)); // bottom button: one row down
		assertEquals(1, bar.getScroll());
		assertEquals(1, scrolls.get());
		
		assertTrue(bar.mouseClicked(5, 30, 0)); // track click jumps to the matching row (maxScroll = 5)
		assertEquals(4, bar.getScroll());
		
		bar.setRows(3, 5); // fewer rows than visible rows: scroll clamps back to zero
		assertEquals(0, bar.getScroll());
	}
}
