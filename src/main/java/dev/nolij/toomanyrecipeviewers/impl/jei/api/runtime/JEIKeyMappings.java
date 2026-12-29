package dev.nolij.toomanyrecipeviewers.impl.jei.api.runtime;

import com.mojang.blaze3d.platform.InputConstants;
import dev.emi.emi.config.EmiConfig;
import dev.emi.emi.input.EmiBind;
import mezz.jei.api.runtime.IJeiKeyMapping;
import mezz.jei.common.input.IInternalKeyMappings;
import mezz.jei.common.input.keys.IJeiKeyMappingInternal;
//? if >=21.1 {
import mezz.jei.common.input.keys.IJeiKeyMappingWithExtraModifiers;
//?}
import net.minecraft.client.KeyMapping;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.NotNull;
import org.lwjgl.glfw.GLFW;

import java.util.List;
import java.util.function.Consumer;
import java.util.function.Supplier;

import static dev.nolij.toomanyrecipeviewers.TooManyRecipeViewersMod.LOGGER;

public class JEIKeyMappings implements IInternalKeyMappings {
	
	private static final KeyMapping UNBOUND_KEY_MAPPING = new KeyMapping(
		"key.toomanyrecipeviewers.unbound", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_UNKNOWN, "key.categories.misc");
	
	private record EMIDelegatedJEIKeyMapping(Supplier<EmiBind> delegateGetter) implements IJeiKeyMappingInternal {
		
		@Override
		public boolean isActiveAndMatches(InputConstants.@NotNull Key key) {
			return switch (key.getType()) {
				case KEYSYM -> delegateGetter.get().matchesKey(key.getValue(), 0);
				case SCANCODE -> delegateGetter.get().matchesKey(0, key.getValue());
				case MOUSE -> delegateGetter.get().matchesMouse(key.getValue());
			};
		}
		
		//? if >=21.1 {
		@Override
		public boolean isActiveAndMatchesAllowingExtraModifiers(InputConstants.@NotNull Key key) {
			return isActiveAndMatches(key);
		}
		//?}
		
		@Override
		public boolean isUnbound() {
			return !delegateGetter.get().isBound();
		}
		
		@Override
		public @NotNull Component getTranslatedKeyMessage() {
			return delegateGetter.get().getBindText();
		}
		
		@Override
		public boolean isDown() {
			return delegateGetter.get().isHeld();
		}
		
		@Override
		public IJeiKeyMappingInternal register(Consumer<KeyMapping> consumer) {
			LOGGER.error(new UnsupportedOperationException());
			return this;
		}
		
		//? if >=21.1 {
		@Override
		public KeyMapping getKeyMapping() {
			return UNBOUND_KEY_MAPPING;
		}
		//?}
		
	}
	
	private record MinecraftDelegatedJEIKeyMapping(KeyMapping delegate) implements IJeiKeyMappingInternal {
		
		@Override
		public boolean isActiveAndMatches(InputConstants.@NotNull Key key) {
			return delegate.isActiveAndMatches(key);
		}
		
		//? if >=21.1 {
		@Override
		public boolean isActiveAndMatchesAllowingExtraModifiers(InputConstants.@NotNull Key key) {
			return delegate.isActiveAndMatches(key);
		}
		//?}
		
		@Override
		public boolean isUnbound() {
			return delegate.isUnbound();
		}
		
		@Override
		public @NotNull Component getTranslatedKeyMessage() {
			return delegate.getTranslatedKeyMessage();
		}
		
		@Override
		public boolean isDown() {
			return delegate.isDown();
		}
		
		@Override
		public IJeiKeyMappingInternal register(Consumer<KeyMapping> consumer) {
			consumer.accept(delegate);
			return this;
		}
		
		//? if >=21.1 {
		@Override
		public KeyMapping getKeyMapping() {
			return delegate;
		}
		//?}
		
	}
	
	private static class DummyJEIKeyMapping implements IJeiKeyMappingInternal {
		
		@Override
		public boolean isActiveAndMatches(InputConstants.@NotNull Key key) {
			return false;
		}
		
		//? if >=21.1 {
		@Override
		public boolean isActiveAndMatchesAllowingExtraModifiers(InputConstants.@NotNull Key key) {
			return false;
		}
		//?}
		
		@Override
		public boolean isUnbound() {
			return true;
		}
		
		@Override
		public @NotNull Component getTranslatedKeyMessage() {
			return Component.translatable("key.keyboard.unknown");
		}
		
		@Override
		public boolean isDown() {
			return false;
		}
		
		@Override
		public IJeiKeyMappingInternal register(Consumer<KeyMapping> consumer) {
			return this;
		}
		
		//? if >=21.1 {
		@Override
		public KeyMapping getKeyMapping() {
			return UNBOUND_KEY_MAPPING;
		}
		//?}
		
	}
	
	private final IJeiKeyMappingInternal dummy = new DummyJEIKeyMapping();
	
	private final IJeiKeyMappingInternal toggleVisibility = new EMIDelegatedJEIKeyMapping(() -> EmiConfig.toggleVisibility);
	private final IJeiKeyMappingInternal focusSearch = new EMIDelegatedJEIKeyMapping(() -> EmiConfig.focusSearch);
	private final IJeiKeyMappingInternal back = new EMIDelegatedJEIKeyMapping(() -> EmiConfig.back);
	private final IJeiKeyMappingInternal viewRecipes = new EMIDelegatedJEIKeyMapping(() -> EmiConfig.viewRecipes);
	private final IJeiKeyMappingInternal viewUses = new EMIDelegatedJEIKeyMapping(() -> EmiConfig.viewUses);
	private final IJeiKeyMappingInternal cheatOneToInventory = new EMIDelegatedJEIKeyMapping(() -> EmiConfig.cheatOneToInventory);
	private final IJeiKeyMappingInternal cheatStackToInventory = new EMIDelegatedJEIKeyMapping(() -> EmiConfig.cheatStackToInventory);
	
	@Override
	public IJeiKeyMapping getToggleOverlay() {
		return toggleVisibility;
	}
	
	@Override
	public IJeiKeyMapping getFocusSearch() {
		return focusSearch;
	}
	
	@Override
	public IJeiKeyMapping getToggleCheatMode() {
		return dummy;
	}
	
	@Override
	public IJeiKeyMapping getToggleEditMode() {
		return dummy;
	}
	
	@Override
	public IJeiKeyMapping getToggleCheatModeConfigButton() {
		return dummy;
	}
	
	@Override
	public IJeiKeyMapping getRecipeBack() {
		return back;
	}
	
	//? if >=21.1
	@Override
	public IJeiKeyMapping getRecipeForward() {
		return dummy;
	}
	
	@Override
	public IJeiKeyMapping getPreviousCategory() {
		return dummy;
	}
	
	@Override
	public IJeiKeyMapping getNextCategory() {
		return dummy;
	}
	
	@Override
	public IJeiKeyMapping getPreviousRecipePage() {
		return dummy;
	}
	
	@Override
	public IJeiKeyMapping getNextRecipePage() {
		return dummy;
	}
	
	@Override
	public IJeiKeyMapping getPreviousPage() {
		return dummy;
	}
	
	@Override
	public IJeiKeyMapping getNextPage() {
		return dummy;
	}
	
	@Override
	public IJeiKeyMapping getCloseRecipeGui() {
		return dummy;
	}
	
	//? if >=21.1 {
	@Override
	public IJeiKeyMappingWithExtraModifiers getBookmark() {
		return dummy;
	}
	//?} else {
	/*@Override
	public IJeiKeyMapping getBookmark() {
		return dummy;
	}
	*///?}
	
	@Override
	public IJeiKeyMapping getToggleBookmarkOverlay() {
		return dummy;
	}
	
	//? if >=21.1 {
	@Override
	public @NotNull IJeiKeyMappingWithExtraModifiers getShowRecipe() {
		return viewRecipes;
	}
	
	@Override
	public @NotNull IJeiKeyMappingWithExtraModifiers getShowUses() {
		return viewUses;
	}
	//?} else {
	/*@Override
	public @NotNull IJeiKeyMapping getShowRecipe() {
		return viewRecipes;
	}
	
	@Override
	public @NotNull IJeiKeyMapping getShowUses() {
		return viewUses;
	}
	*///?}
	
	@Override
	public IJeiKeyMapping getTransferRecipeBookmark() {
		return dummy;
	}
	
	@Override
	public IJeiKeyMapping getMaxTransferRecipeBookmark() {
		return dummy;
	}
	
	@Override
	public IJeiKeyMapping getQuickMove() {
		return dummy;
	}
	
	@Override
	public IJeiKeyMapping getCheatOneItem() {
		//? if >=21.1 {
		// EMI only has "give to inventory" binds, so the cursor variants stay unbound
		return dummy;
		//?} else {
		/*return cheatOneToInventory;
		*///?}
	}
	
	@Override
	public IJeiKeyMapping getCheatItemStack() {
		//? if >=21.1 {
		return dummy;
		//?} else {
		/*return cheatStackToInventory;
		*///?}
	}
	
	@Override
	public IJeiKeyMapping getToggleHideIngredient() {
		return dummy;
	}
	
	@Override
	public IJeiKeyMapping getToggleWildcardHideIngredient() {
		return dummy;
	}
	
	@Override
	public IJeiKeyMapping getHoveredClearSearchBar() {
		return dummy;
	}
	
	@Override
	public IJeiKeyMapping getPreviousSearch() {
		return dummy;
	}
	
	@Override
	public IJeiKeyMapping getNextSearch() {
		return dummy;
	}
	
	@Override
	public IJeiKeyMapping getCopyRecipeId() {
		return dummy;
	}
	
	@Override
	public IJeiKeyMapping getEscapeKey() {
		return dummy; // TODO
	}
	
	@Override
	public IJeiKeyMapping getLeftClick() {
		return dummy; // TODO
	}
	
	@Override
	public IJeiKeyMapping getRightClick() {
		return dummy; // TODO
	}
	
	@Override
	public IJeiKeyMapping getEnterKey() {
		return dummy; // TODO
	}
	
	@Override
	public IJeiKeyMapping getShareToChat() {
		return dummy; // TODO
	}
	
	//? if >=21.1 {
	@Override
	public List<KeyMapping> getConfigKeyMappings() {
		return List.of();
	}
	
	@Override
	public IJeiKeyMapping getToggleHideIngredientsWhenNotSearching() {
		return dummy; // TODO
	}
	
	@Override
	public IJeiKeyMapping getTransferRecipeGui() {
		return dummy; // TODO
	}
	
	@Override
	public IJeiKeyMapping getMaxTransferRecipeGui() {
		return dummy; // TODO
	}
	
	@Override
	public IJeiKeyMapping getCheatOneItemToInventory() {
		return cheatOneToInventory;
	}
	
	@Override
	public IJeiKeyMapping getCheatItemStackToInventory() {
		return cheatStackToInventory;
	}
	
	@Override
	public IJeiKeyMapping getTabKey() {
		return dummy; // TODO
	}
	//?}
	
	//? if <21.1 {
	/*@Override
	public IJeiKeyMappingInternal getShowBookmarkTooltipFeatures() {
		return dummy; // TODO
	}
	*///?}
	
	@Override
	public IJeiKeyMappingInternal getPauseRecipeCycling() {
		return dummy; // TODO
	}
	
}
