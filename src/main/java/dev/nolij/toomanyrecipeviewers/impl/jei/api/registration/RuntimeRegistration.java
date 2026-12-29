package dev.nolij.toomanyrecipeviewers.impl.jei.api.registration;

import dev.emi.emi.jemi.runtime.JemiBookmarkOverlay;
import dev.emi.emi.jemi.runtime.JemiIngredientFilter;
import dev.emi.emi.jemi.runtime.JemiIngredientListOverlay;
import dev.emi.emi.jemi.runtime.JemiRecipesGui;
import dev.nolij.toomanyrecipeviewers.TooManyRecipeViewers;
import mezz.jei.api.helpers.IJeiHelpers;
import mezz.jei.api.recipe.IRecipeManager;
import mezz.jei.api.recipe.transfer.IRecipeTransferManager;
import mezz.jei.api.registration.IRuntimeRegistration;
import mezz.jei.api.runtime.IBookmarkOverlay;
//? if >=21.1 {
import dev.nolij.toomanyrecipeviewers.impl.jei.api.runtime.TMRVBookmarkManager;
import dev.nolij.toomanyrecipeviewers.impl.jei.api.runtime.TMRVGuiRuntime;
import mezz.jei.api.runtime.IBookmarkManager;
import mezz.jei.api.runtime.IJeiGuiRuntime;
//?}
import mezz.jei.api.runtime.IEditModeConfig;
import mezz.jei.api.runtime.IIngredientFilter;
import mezz.jei.api.runtime.IIngredientListOverlay;
import mezz.jei.api.runtime.IIngredientManager;
import mezz.jei.api.runtime.IRecipesGui;
import mezz.jei.api.runtime.IScreenHelper;
import mezz.jei.api.search.ISearchStorage;
import mezz.jei.api.search.ISearchStorageBuilder;
import mezz.jei.api.search.ISearchStorageBuilderFactory;
import mezz.jei.api.search.ISearchStorageFactory;
import org.jetbrains.annotations.NotNull;

import java.util.Collection;
import java.util.List;
import java.util.function.Consumer;

import static dev.nolij.toomanyrecipeviewers.TooManyRecipeViewersMod.LOGGER;

@SuppressWarnings("NonExtendableApiUsage")
public class RuntimeRegistration implements IRuntimeRegistration {
	
	private final IRecipeManager recipeManager;
	private final IJeiHelpers jeiHelpers;
	private final IEditModeConfig editModeConfig;
	private final IIngredientManager ingredientManager;
	private final IRecipeTransferManager recipeTransferManager;
	private final IScreenHelper screenHelper;
	
	public RuntimeRegistration(TooManyRecipeViewers runtime) {
		this.recipeManager = runtime.recipeManager;
		this.jeiHelpers = runtime.jeiHelpers;
		this.editModeConfig = runtime.editModeConfig;
		this.ingredientManager = runtime.ingredientManager;
		this.recipeTransferManager = runtime.recipeTransferManager;
		this.screenHelper = runtime.screenHelper;
		//? if >=21.1 {
		this.bookmarkManager = new TMRVBookmarkManager(runtime);
		//?}
	}
	
	private final IIngredientListOverlay ingredientListOverlay = new JemiIngredientListOverlay();
	private final IBookmarkOverlay bookmarkOverlay = new JemiBookmarkOverlay();
	//? if >=21.1 {
	private volatile IBookmarkManager bookmarkManager;
	private final IJeiGuiRuntime guiRuntime = new TMRVGuiRuntime(this);
	//?}
	private final IRecipesGui recipesGui = new JemiRecipesGui();
	private final IIngredientFilter ingredientFilter = new JemiIngredientFilter();
	
	@Override
	public void setIngredientListOverlay(@NotNull IIngredientListOverlay ingredientListOverlay) {
		LOGGER.error(new UnsupportedOperationException());
	}
	
	@Override
	public void setBookmarkOverlay(@NotNull IBookmarkOverlay bookmarkOverlay) {
		LOGGER.error(new UnsupportedOperationException());
	}
	
	//? if >=21.1 {
	@Override
	public void setBookmarkManager(@NotNull IBookmarkManager bookmarkManager) {
		this.bookmarkManager = bookmarkManager;
	}
	
	@Override
	public void setGuiRuntime(@NotNull IJeiGuiRuntime guiRuntime) {
		LOGGER.debug("Ignoring plugin-supplied IJeiGuiRuntime; TMRV keeps its own overlay implementations");
	}
	//?}
	
	@Override
	public void setRecipesGui(@NotNull IRecipesGui recipesGui) {
		LOGGER.error(new UnsupportedOperationException());
	}
	
	@Override
	public void setIngredientFilter(@NotNull IIngredientFilter ingredientFilter) {
		LOGGER.error(new UnsupportedOperationException());
	}
	
	@Override
	public @NotNull IRecipeManager getRecipeManager() {
		return this.recipeManager;
	}
	
	@Override
	public @NotNull IJeiHelpers getJeiHelpers() {
		return this.jeiHelpers;
	}
	
	@Override
	public @NotNull IIngredientManager getIngredientManager() {
		return this.ingredientManager;
	}
	
	@Override
	public @NotNull IScreenHelper getScreenHelper() {
		return this.screenHelper;
	}
	
	@Override
	public @NotNull IRecipeTransferManager getRecipeTransferManager() {
		return this.recipeTransferManager;
	}
	
	@Override
	public @NotNull IEditModeConfig getEditModeConfig() {
		return this.editModeConfig;
	}
	
	//? if >=21.1
	@SuppressWarnings("removal")
	@Override
	public ISearchStorageFactory getSearchStorageFactory() {
		// TMRV searches through EMI; a plugin-supplied storage is never consulted, so hand back a
		// no-op instead of throwing and cutting the plugin's registerRuntime short.
		return NOOP_SEARCH_STORAGE_FACTORY;
	}
	
	@Override
	public ISearchStorageBuilderFactory getSearchStorageBuilderFactory() {
		return NOOP_SEARCH_BUILDER_FACTORY;
	}
	
	private static <T> ISearchStorage<T> noopSearchStorage() {
		return new ISearchStorage<>() {
			@Override
			public void getSearchResults(String searchString, Consumer<Collection<T>> resultsConsumer) {
				resultsConsumer.accept(List.of());
			}
			
			@Override
			public void getAllElements(Consumer<Collection<T>> resultsConsumer) {
				resultsConsumer.accept(List.of());
			}
			
			@Override
			public void put(String searchString, T element) {}
			
			@Override
			public String statistics() {
				return "TMRV no-op search storage";
			}
		};
	}
	
	private static final ISearchStorageFactory NOOP_SEARCH_STORAGE_FACTORY = new ISearchStorageFactory() {
		@Override
		public <T> ISearchStorage<T> createSearchStorage() {
			return noopSearchStorage();
		}
	};
	
	private static final ISearchStorageBuilderFactory NOOP_SEARCH_BUILDER_FACTORY = new ISearchStorageBuilderFactory() {
		@Override
		public <T> ISearchStorageBuilder<T> create() {
			return new ISearchStorageBuilder<>() {
				@Override
				public void put(String searchString, T element) {}
				
				@Override
				public ISearchStorage<T> build() {
					return noopSearchStorage();
				}
			};
		}
	};
	
	public IIngredientListOverlay getIngredientListOverlay() {
		return ingredientListOverlay;
	}
	
	public IBookmarkOverlay getBookmarkOverlay() {
		return bookmarkOverlay;
	}
	
	//? if >=21.1 {
	public IBookmarkManager getBookmarkManager() {
		return bookmarkManager;
	}
	
	public IJeiGuiRuntime getGuiRuntime() {
		return guiRuntime;
	}
	//?}
	
	public IRecipesGui getRecipesGui() {
		return recipesGui;
	}
	
	public IIngredientFilter getIngredientFilter() {
		return this.ingredientFilter;
	}
	
}
