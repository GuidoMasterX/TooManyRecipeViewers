//? if >=21.1 {
package dev.nolij.toomanyrecipeviewers.impl.jei.api.runtime;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.serializer.EmiIngredientSerializer;
import dev.nolij.toomanyrecipeviewers.TooManyRecipeViewers;
import dev.nolij.toomanyrecipeviewers.impl.ingredient.ErrorEmiStack;
import mezz.jei.api.ingredients.ITypedIngredient;
import mezz.jei.api.runtime.IBookmarkManager;
import net.neoforged.fml.loading.FMLPaths;
import org.jetbrains.annotations.Nullable;

import java.io.IOException;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.LinkedHashSet;
import java.util.Set;

import static dev.nolij.toomanyrecipeviewers.TooManyRecipeViewersMod.LOGGER;

/**
 * Bookmarks for JEI plugins, persisted to {@code config/tmrv_bookmarks.json}.
 * <p>
 * Keyed by the converted {@link EmiIngredient} instead of the JEI ingredient: JEI's
 * {@link ITypedIngredient} implementations use identity equality, so a {@code Set} of them
 * would never detect an already-bookmarked ingredient.
 */
public class TMRVBookmarkManager implements IBookmarkManager {

	private static final Path PATH = FMLPaths.CONFIGDIR.get().resolve("tmrv_bookmarks.json");
	private static final Path BACKUP_PATH = FMLPaths.CONFIGDIR.get().resolve("tmrv_bookmarks.json.bak");
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

	private final TooManyRecipeViewers runtime;
	private final Set<EmiIngredient> bookmarks = new LinkedHashSet<>();

	private boolean loaded = false;
	private boolean saveBlocked = false;

	public TMRVBookmarkManager(TooManyRecipeViewers runtime) {
		this.runtime = runtime;
	}

	private @Nullable EmiIngredient keyOf(@Nullable ITypedIngredient<?> ingredient) {
		if (ingredient == null)
			return null;

		final var emiIngredient = runtime.ingredientManager.getEMIStack(ingredient);
		if (emiIngredient == null || emiIngredient instanceof ErrorEmiStack)
			return null;

		return emiIngredient;
	}

	private synchronized Set<EmiIngredient> loaded() {
		if (!loaded) {
			loaded = true;
			load();
		}

		return bookmarks;
	}

	private void load() {
		if (!Files.exists(PATH))
			return;

		try {
			final JsonArray array = JsonParser.parseString(Files.readString(PATH)).getAsJsonArray();
			for (JsonElement element : array) {
				try {
					final var ingredient = EmiIngredientSerializer.getDeserialized(element);
					if (ingredient != null && !ingredient.isEmpty() && !(ingredient instanceof ErrorEmiStack))
						bookmarks.add(ingredient);
				} catch (Exception entryException) {
					// one broken entry must not drop the rest of the list
					LOGGER.error("Skipping unreadable TMRV bookmark {}", element, entryException);
				}
			}
		} catch (Exception exception) {
			bookmarks.clear();
			backupUnreadableFile(exception);
		}
	}

	private void backupUnreadableFile(Exception exception) {
		try {
			Files.copy(PATH, BACKUP_PATH, StandardCopyOption.REPLACE_EXISTING);
			LOGGER.error("Failed to load TMRV bookmarks from {}; keeping the unreadable file as {}", PATH, BACKUP_PATH, exception);
		} catch (Exception backupException) {
			// no copy: never overwrite the only copy of the user's bookmarks
			saveBlocked = true;
			LOGGER.error("Failed to load TMRV bookmarks from {} and could not back it up to {}; changes will not be saved",
				PATH, BACKUP_PATH, exception);
			LOGGER.error("TMRV bookmark backup failure", backupException);
		}
	}

	private void save() {
		if (saveBlocked) {
			LOGGER.error("Not saving TMRV bookmarks: the existing file could not be read or backed up");
			return;
		}

		final var array = new JsonArray();
		for (var bookmark : bookmarks) {
			final var serialized = EmiIngredientSerializer.getSerialized(bookmark);
			if (serialized != null && !serialized.isJsonNull())
				array.add(serialized);
		}

		// write-then-rename, so a crash mid-write cannot leave a truncated bookmark file behind
		final var temp = PATH.resolveSibling(PATH.getFileName() + ".tmp");
		try {
			Files.writeString(temp, GSON.toJson(array));
			try {
				Files.move(temp, PATH, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
			} catch (AtomicMoveNotSupportedException exception) {
				Files.move(temp, PATH, StandardCopyOption.REPLACE_EXISTING);
			}
		} catch (IOException exception) {
			LOGGER.error("Failed to save TMRV bookmarks to {}", PATH, exception);
			try {
				Files.deleteIfExists(temp);
			} catch (IOException ignored) {
			}
		}
	}

	@Override
	public synchronized boolean contains(ITypedIngredient<?> ingredient) {
		final var key = keyOf(ingredient);
		return key != null && loaded().contains(key);
	}

	@Override
	public synchronized boolean add(ITypedIngredient<?> ingredient) {
		final var key = keyOf(ingredient);
		if (key == null || !loaded().add(key))
			return false;

		save();
		return true;
	}

	@Override
	public synchronized boolean remove(ITypedIngredient<?> ingredient) {
		final var key = keyOf(ingredient);
		if (key == null || !loaded().remove(key))
			return false;

		save();
		return true;
	}
}
//?}
