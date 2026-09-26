//? if >=21.1 {
package dev.nolij.toomanyrecipeviewers.impl.jei.api.gui.ingredient;

import dev.nolij.toomanyrecipeviewers.impl.jei.api.runtime.IngredientManager;
import mezz.jei.api.ingredients.ITypedIngredient;
import net.minecraft.tags.TagKey;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Optional;

final class TMRVTagKeys {

	private TMRVTagKeys() {
	}

	// ponytail: only single-ingredient slots report a tag. JEI also tries to match a tag
	// across a whole set of alternatives; a wrong tag would substitute the wrong ingredient,
	// so slots with alternatives report nothing until that is actually needed.
	static Optional<TagKey<?>> getTagKeyEquivalent(IngredientManager ingredientManager, List<@Nullable ITypedIngredient<?>> ingredients) {
		if (ingredients.size() != 1) {
			return Optional.empty();
		}

		final ITypedIngredient<?> typedIngredient = ingredients.get(0);
		if (typedIngredient == null) {
			return Optional.empty();
		}

		return getTagKeyEquivalent(ingredientManager, typedIngredient);
	}

	private static <T> Optional<TagKey<?>> getTagKeyEquivalent(IngredientManager ingredientManager, ITypedIngredient<T> typedIngredient) {
		return ingredientManager.getIngredientHelper(typedIngredient.getType())
			.getTagKeyEquivalent(List.of(typedIngredient.getIngredient()));
	}
}
//?}
