//? if >=21.1 {
package dev.nolij.toomanyrecipeviewers.impl.jei.api.runtime;

import dev.nolij.toomanyrecipeviewers.impl.jei.api.registration.RuntimeRegistration;
import mezz.jei.api.gui.buttons.ButtonSnapshot;
import mezz.jei.api.runtime.IBookmarkManager;
import mezz.jei.api.runtime.IBookmarkOverlay;
import mezz.jei.api.runtime.IIngredientFilter;
import mezz.jei.api.runtime.IIngredientListOverlay;
import mezz.jei.api.runtime.IJeiGuiRuntime;
import mezz.jei.api.runtime.IRecipesGui;

import java.util.Optional;

/**
 * JEI 19.76 GUI runtime facade. The overlays are EMI's Jemi implementations; JEI's own
 * config/bookmark buttons do not exist in TMRV, so those two accessors stay empty.
 */
public class TMRVGuiRuntime implements IJeiGuiRuntime {
	
	private final RuntimeRegistration registration;
	
	public TMRVGuiRuntime(RuntimeRegistration registration) {
		this.registration = registration;
	}
	
	@Override
	public IRecipesGui getRecipesGui() {
		return registration.getRecipesGui();
	}
	
	@Override
	public IIngredientListOverlay getIngredientListOverlay() {
		return registration.getIngredientListOverlay();
	}
	
	@Override
	public IIngredientFilter getIngredientFilter() {
		return registration.getIngredientFilter();
	}
	
	@Override
	public IBookmarkOverlay getBookmarkOverlay() {
		return registration.getBookmarkOverlay();
	}
	
	@Override
	public IBookmarkManager getBookmarkManager() {
		return registration.getBookmarkManager();
	}
	
	@Override
	public Optional<ButtonSnapshot> getConfigButton() {
		return Optional.empty();
	}
	
	@Override
	public Optional<ButtonSnapshot> getBookmarkToggleButton() {
		return Optional.empty();
	}
	
}
//?}
