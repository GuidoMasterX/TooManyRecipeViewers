package dev.nolij.toomanyrecipeviewers.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import dev.emi.emi.platform.EmiAgnos;
import dev.emi.emi.registry.EmiPluginContainer;
import dev.nolij.toomanyrecipeviewers.plugin.TMRVPluginConfig;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

import java.util.List;
import java.util.Set;

import static dev.nolij.toomanyrecipeviewers.TooManyRecipeViewersMod.LOGGER;
import static dev.nolij.toomanyrecipeviewers.TooManyRecipeViewersMod.PLUGIN_CONFIG_FILE;

@Mixin(value = EmiAgnos.class, remap = false)
public class EmiAgnosMixin {
	
	@Unique
	private static volatile @Nullable Set<String> tmrv$blockedPluginModIDs = null;
	
	@Unique
	private static volatile long tmrv$pluginConfigStamp = -1;
	
	/**
	 * EMI asks for the plugin list on every reload, so the config is only re-read when the file actually changed.
	 */
	@Unique
	private static Set<String> tmrv$getBlockedPluginModIDs() {
		final var stamp = PLUGIN_CONFIG_FILE.lastModified();
		if (stamp != tmrv$pluginConfigStamp) {
			final var config = TMRVPluginConfig.readOrCreate(PLUGIN_CONFIG_FILE);
			tmrv$blockedPluginModIDs = Set.copyOf(config.blockedEMIPluginModIDs);
			tmrv$pluginConfigStamp = stamp;
			
			if (!tmrv$blockedPluginModIDs.isEmpty())
				LOGGER.error("User has configured `blockedEMIPluginModIDs`. Support will not be provided! Do not report errors caused by using this setting!");
		}
		
		return tmrv$blockedPluginModIDs;
	}
	
	@WrapMethod(method = "isModLoaded")
	private static boolean tmrv$isModLoaded(String id, Operation<Boolean> original) {
		if (id.equals("jei"))
			return false; // suppress JEMI
		
		return original.call(id);
	}
	
	@WrapMethod(method = "getPlugins")
	private static List<EmiPluginContainer> tmrv$getPlugins(Operation<List<EmiPluginContainer>> original) {
		final var blocked = tmrv$getBlockedPluginModIDs();
		
		final var plugins = original.call();
		
		if (blocked.isEmpty())
			return plugins;
		
		return plugins.stream()
			.filter(x -> !blocked.contains(x.id()))
			.toList();
	}
	
}
