package dev.nolij.toomanyrecipeviewers.impl.jei.api.gui.builder;

import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.Style;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class TMRVTooltipBuilderTest {
	
	@Test
	void formattedTextKeepsItsStyle() {
		final var style = Style.EMPTY.withBold(true);
		final var text = FormattedText.of("hello", style);
		
		final var component = TMRVTooltipBuilder.toComponent(text);
		assertEquals("hello", component.getString());
		
		final var visited = new Style[1];
		component.visit((lineStyle, line) -> {
			visited[0] = lineStyle;
			return Optional.empty();
		}, Style.EMPTY);
		assertNotNull(visited[0]);
		assertEquals(Boolean.TRUE, visited[0].isBold());
	}
}
