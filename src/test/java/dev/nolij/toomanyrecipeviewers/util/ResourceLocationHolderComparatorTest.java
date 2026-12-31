package dev.nolij.toomanyrecipeviewers.util;

import net.minecraft.resources.ResourceLocation;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ResourceLocationHolderComparatorTest {
	
	@Test
	void vanillaComesFirstThenNamespacedOrder() {
		final var comparator = ResourceLocationHolderComparator.<String>create(ResourceLocation::tryParse);
		final var ids = new ArrayList<>(List.of("zeta:item", "minecraft:stone", "alpha:thing", "minecraft:apple"));
		
		ids.sort(comparator);
		
		assertEquals(List.of("minecraft:apple", "minecraft:stone", "alpha:thing", "zeta:item"), ids);
	}
}
