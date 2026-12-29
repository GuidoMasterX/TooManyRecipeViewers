//? if >=21.1 {
package mezz.jei.common.config;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * TMRV-owned replacement for JEI's class, which is unusable here because it reads a
 * MezzConfig value. The overlay flag is a plain local boolean; JEI's config screen is
 * not shipped by TMRV so nothing needs to observe a config value.
 */
public class ClientToggleState implements IClientToggleState {
	private final List<IEditModeListener> editModeListeners = new ArrayList<>();
	private final List<Consumer<Boolean>> overlayEnabledListeners = new ArrayList<>();
	private final List<Consumer<Boolean>> bookmarkEnabledListeners = new ArrayList<>();
	private final List<Consumer<Boolean>> cheatItemsEnabledListeners = new ArrayList<>();
	private final List<Consumer<Boolean>> editModeEnabledListeners = new ArrayList<>();

	private boolean overlayEnabled = true;
	private boolean cheatItemsEnabled = false;
	private boolean editModeEnabled = false;
	private boolean bookmarkOverlayEnabled = true;

	public ClientToggleState() {}

	private static <T> Runnable addListener(List<Consumer<T>> listeners, Consumer<T> listener) {
		listeners.add(listener);
		return () -> listeners.remove(listener);
	}

	private static <T> void notifyListeners(List<Consumer<T>> listeners, T value) {
		for (Consumer<T> listener : List.copyOf(listeners)) {
			listener.accept(value);
		}
	}

	@Override
	public boolean isOverlayEnabled() {
		return overlayEnabled;
	}

	@Override
	public void toggleOverlayEnabled() {
		setOverlayEnabled(!overlayEnabled);
	}

	@Override
	public void setOverlayEnabled(boolean overlayEnabled) {
		if (this.overlayEnabled != overlayEnabled) {
			this.overlayEnabled = overlayEnabled;
			notifyListeners(overlayEnabledListeners, overlayEnabled);
		}
	}

	@Override
	public Runnable addOverlayEnabledListener(Consumer<Boolean> listener) {
		return addListener(overlayEnabledListeners, listener);
	}

	@Override
	public boolean isBookmarkOverlayEnabled() {
		return overlayEnabled && bookmarkOverlayEnabled;
	}

	@Override
	public boolean isBookmarkEnabled() {
		return bookmarkOverlayEnabled;
	}

	@Override
	public void toggleBookmarkEnabled() {
		setBookmarkEnabled(!bookmarkOverlayEnabled);
	}

	@Override
	public void setBookmarkEnabled(boolean enabled) {
		if (this.bookmarkOverlayEnabled != enabled) {
			this.bookmarkOverlayEnabled = enabled;
			notifyListeners(bookmarkEnabledListeners, enabled);
		}
	}

	@Override
	public Runnable addBookmarkEnabledListener(Consumer<Boolean> listener) {
		return addListener(bookmarkEnabledListeners, listener);
	}

	@Override
	public boolean isCheatItemsEnabled() {
		return cheatItemsEnabled;
	}

	@Override
	public void toggleCheatItemsEnabled() {
		setCheatItemsEnabled(!cheatItemsEnabled);
	}

	@Override
	public void setCheatItemsEnabled(boolean enabled) {
		if (this.cheatItemsEnabled != enabled) {
			this.cheatItemsEnabled = enabled;
			notifyListeners(cheatItemsEnabledListeners, enabled);
		}
	}

	@Override
	public Runnable addCheatItemsEnabledListener(Consumer<Boolean> listener) {
		return addListener(cheatItemsEnabledListeners, listener);
	}

	@Override
	public boolean isEditModeEnabled() {
		return editModeEnabled;
	}

	@Override
	public void toggleEditModeEnabled() {
		setEditModeEnabled(!editModeEnabled);
	}

	@Override
	public void setEditModeEnabled(boolean enabled) {
		if (this.editModeEnabled != enabled) {
			this.editModeEnabled = enabled;
			notifyListeners(editModeEnabledListeners, enabled);
			for (IEditModeListener listener : List.copyOf(editModeListeners)) {
				listener.onEditModeChanged();
			}
		}
	}

	@Override
	public Runnable addEditModeEnabledListener(Consumer<Boolean> listener) {
		return addListener(editModeEnabledListeners, listener);
	}

	@Override
	public void addEditModeToggleListener(IEditModeListener listener) {
		editModeListeners.add(listener);
	}

	@Override
	public void clearListeners() {
		editModeListeners.clear();
		overlayEnabledListeners.clear();
		bookmarkEnabledListeners.clear();
		cheatItemsEnabledListeners.clear();
		editModeEnabledListeners.clear();
	}
}
//?}
