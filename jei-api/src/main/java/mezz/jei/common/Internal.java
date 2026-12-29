//? if >=21.1 {
package mezz.jei.common;

import com.google.common.base.Preconditions;
import mezz.jei.api.runtime.IJeiRuntime;
import mezz.jei.common.config.ClientToggleState;
import mezz.jei.common.config.IClientConfigs;
import mezz.jei.common.config.IClientToggleState;
import mezz.jei.common.gui.textures.Textures;
import mezz.jei.common.input.IInternalKeyMappings;
import mezz.jei.common.network.IConnectionToServer;
import mezz.jei.modshade.net.mezzdev.deduplicatingrunner.DelayedExecutor;
import mezz.jei.modshade.net.mezzdev.deduplicatingrunner.DelayedTaskScheduler;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.Connection;
import net.minecraft.world.item.crafting.RecipeHolder;

import java.time.Duration;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

/**
 * TMRV-owned replacement for JEI's Internal. Same public surface, with the one MezzConfig
 * read in getClientToggleState() replaced by the plain local toggle state.
 */
public final class Internal {
	private static Textures textures;
	private static IConnectionToServer serverConnection;
	private static IInternalKeyMappings keyMappings;
	private static IClientToggleState toggleState;
	private static IClientConfigs jeiClientConfigs;
	private static IJeiRuntime jeiRuntime;
	private static Runnable restartJeiRunnable;
	private static ClientRecipes clientRecipes;

	private static final JeiFeatures jeiFeatures = new JeiFeatures();
	private static final DelayedExecutor delayedExecutor = new DelayedExecutor(Duration.ofSeconds(10), "JEI Delayed Executor");

	private Internal() {}

	public static Textures getTextures() {
		if (textures == null) {
			textures = new Textures(Minecraft.getInstance().getGuiSprites());
		}
		return textures;
	}

	public static IConnectionToServer getServerConnection() {
		Preconditions.checkState(serverConnection != null, "Server Connection has not been created yet.");
		return serverConnection;
	}

	public static void setServerConnection(IConnectionToServer serverConnection) {
		Internal.serverConnection = serverConnection;
	}

	public static IInternalKeyMappings getKeyMappings() {
		Preconditions.checkState(keyMappings != null, "Key Mappings have not been created yet.");
		return keyMappings;
	}

	public static void setKeyMappings(IInternalKeyMappings keyMappings) {
		Internal.keyMappings = keyMappings;
	}

	public static IClientToggleState getClientToggleState() {
		if (toggleState == null) {
			toggleState = new ClientToggleState();
		}
		return toggleState;
	}

	public static IClientConfigs getClientConfigs() {
		Preconditions.checkState(jeiClientConfigs != null, "Jei Client Configs have not been created yet.");
		return jeiClientConfigs;
	}

	public static Optional<IClientConfigs> getOptionalClientConfigs() {
		return Optional.ofNullable(jeiClientConfigs);
	}

	public static void setClientConfigs(IClientConfigs jeiClientConfigs) {
		Internal.jeiClientConfigs = jeiClientConfigs;
	}

	public static void registerRuntimeListenerRemoval(Runnable runnable) {
		getClientConfigs().registerRuntimeListenerRemoval(runnable);
	}

	public static JeiFeatures getJeiFeatures() {
		return jeiFeatures;
	}

	public static DelayedTaskScheduler getDelayedExecutor() {
		return delayedExecutor;
	}

	public static void setRuntime(IJeiRuntime jeiRuntime) {
		Internal.jeiRuntime = jeiRuntime;
	}

	public static IJeiRuntime getJeiRuntime() {
		Preconditions.checkState(jeiRuntime != null, "Jei Runtime has not been created yet.");
		return jeiRuntime;
	}

	public static Optional<IJeiRuntime> getOptionalJeiRuntime() {
		return Optional.ofNullable(jeiRuntime);
	}

	public static void setRestartJeiRunnable(Runnable restartJeiRunnable) {
		Internal.restartJeiRunnable = restartJeiRunnable;
	}

	public static void restartJei() {
		Preconditions.checkState(restartJeiRunnable != null, "JEI restart handler has not been created yet.");
		restartJeiRunnable.run();
	}

	private static String getRemoteConnectionId() {
		ClientPacketListener listener = Minecraft.getInstance().getConnection();
		if (listener == null) {
			return null;
		}
		Connection connection = listener.getConnection();
		if (!connection.isConnected()) {
			return null;
		}
		return connection.getLoggableAddress(true);
	}

	public static void setClientSyncedRecipes(List<RecipeHolder<?>> recipes) {
		setClientRecipes(recipes, true);
	}

	public static void setClientFallbackRecipes(List<RecipeHolder<?>> recipes) {
		setClientRecipes(recipes, false);
	}

	private static void setClientRecipes(List<RecipeHolder<?>> recipes, boolean syncedWithServer) {
		String connectionId = getRemoteConnectionId();
		if (connectionId != null) {
			clientRecipes = new ClientRecipes(List.copyOf(recipes), connectionId, syncedWithServer);
		}
	}

	public static List<RecipeHolder<?>> getClientSyncedRecipes() {
		ClientRecipes recipes = getClientRecipes();
		if (recipes == null) {
			return Collections.emptyList();
		}
		return recipes.recipes();
	}

	public static boolean hasClientSyncedRecipes() {
		ClientRecipes recipes = getClientRecipes();
		return recipes != null && recipes.syncedWithServer();
	}

	public static boolean hasClientFallbackRecipes() {
		ClientRecipes recipes = getClientRecipes();
		return recipes != null && !recipes.syncedWithServer();
	}

	public static boolean hasClientRecipes() {
		return getClientRecipes() != null;
	}

	public static void clearClientRecipes() {
		clientRecipes = null;
	}

	private static ClientRecipes getClientRecipes() {
		if (clientRecipes != null && getRemoteConnectionId() != null
			&& getRemoteConnectionId().equals(clientRecipes.connectionId())) {
			return clientRecipes;
		}
		return null;
	}

	public static void onRuntimeStopped() {
		closeRecipeGuiIfOpen();
		if (clientRecipes != null && getRemoteConnectionId() != null
			&& !getRemoteConnectionId().equals(clientRecipes.connectionId())) {
			clientRecipes = null;
		}
		if (jeiClientConfigs != null) {
			jeiClientConfigs.onRuntimeStopped();
		}
		if (toggleState != null) {
			toggleState.clearListeners();
		}
		if (serverConnection != null) {
			serverConnection.onRuntimeStopped();
		}
		jeiRuntime = null;
	}

	private static void closeRecipeGuiIfOpen() {
		if (jeiRuntime == null) {
			return;
		}
		if (jeiRuntime.getRecipesGui() instanceof Screen screen && Minecraft.getInstance().screen == screen) {
			screen.onClose();
		}
	}

	public static void onClientStopping() {
		onRuntimeStopped();
		restartJeiRunnable = null;
		delayedExecutor.shutdown();
	}

	private record ClientRecipes(List<RecipeHolder<?>> recipes, String connectionId, boolean syncedWithServer) {}
}
//?}
