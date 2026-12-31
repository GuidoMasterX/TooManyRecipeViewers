package dev.nolij.toomanyrecipeviewers.plugin;

//? if >=21.1 {
import mezz.jei.library.helpers.CodecHelper;
import mezz.jei.library.load.registration.ModInfoRegistration;
import net.minecraft.client.Minecraft;
//?}
import dev.emi.emi.api.EmiEntrypoint;
import dev.emi.emi.api.EmiInitRegistry;
import dev.emi.emi.api.EmiPlugin;
import dev.emi.emi.api.EmiRegistry;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.api.stack.EmiStackInteraction;
import dev.emi.emi.api.widget.Bounds;
import dev.emi.emi.jemi.JemiRecipeHandler;
import dev.emi.emi.jemi.runtime.JemiDragDropHandler;
import dev.emi.emi.registry.EmiRecipeFiller;
import dev.emi.emi.runtime.EmiReloadManager;
import dev.nolij.toomanyrecipeviewers.impl.decorator.TMRVDebugDecorator;
import dev.nolij.toomanyrecipeviewers.impl.jei.api.helpers.ModIDHelper;
import dev.nolij.toomanyrecipeviewers.impl.jei.api.recipe.RecipeManager;
import dev.nolij.toomanyrecipeviewers.impl.jei.api.recipe.advanced.RecipeManagerPluginHelper;
import dev.nolij.toomanyrecipeviewers.impl.jei.api.registration.GuiHandlerRegistration;
import dev.nolij.toomanyrecipeviewers.impl.jei.api.registration.RecipeRegistration;
import dev.nolij.toomanyrecipeviewers.impl.jei.api.registration.RuntimeRegistration;
import dev.nolij.toomanyrecipeviewers.impl.jei.api.runtime.IngredientManager;
import dev.nolij.toomanyrecipeviewers.impl.jei.api.runtime.JEIRuntime;
import dev.nolij.toomanyrecipeviewers.impl.jei.common.network.ConnectionToServer;
import dev.nolij.toomanyrecipeviewers.impl.ingredient.ErrorEmiStack;
import dev.nolij.toomanyrecipeviewers.impl.ingredient.TMRVStack;
import dev.nolij.toomanyrecipeviewers.impl.ingredient.TMRVStackSerializer;
import dev.nolij.toomanyrecipeviewers.TooManyRecipeViewers;
import mezz.jei.api.runtime.IClickableIngredient;
import mezz.jei.common.Internal;
import mezz.jei.common.JeiFeatures;
import mezz.jei.common.config.ClientToggleState;
import mezz.jei.common.util.StackHelper;
import mezz.jei.library.color.ColorHelper;
import mezz.jei.library.config.ColorNameConfig;
import mezz.jei.library.config.EditModeConfig;
import mezz.jei.library.focus.FocusFactory;
import mezz.jei.library.gui.helpers.GuiHelper;
import mezz.jei.library.ingredients.IngredientBlacklistInternal;
import mezz.jei.library.ingredients.IngredientVisibility;
import mezz.jei.library.ingredients.subtypes.SubtypeManager;
import mezz.jei.library.load.registration.AdvancedRegistration;
import mezz.jei.library.load.registration.RecipeTransferRegistration;
import mezz.jei.library.load.registration.SubtypeRegistration;
//? if <21.1 {
/*import mezz.jei.library.plugins.vanilla.ingredients.ItemStackHelper;
*///?}
//? if >=21.1 {
import dev.nolij.toomanyrecipeviewers.impl.jei.common.ingredients.ItemStackHelper;
//?}
import mezz.jei.library.plugins.vanilla.VanillaRecipeFactory;
import mezz.jei.library.runtime.JeiHelpers;
import mezz.jei.library.transfer.RecipeTransferHandlerHelper;
//? if >=21.1 {
import mezz.jei.library.plugins.jei.info.IngredientInfoRecipeCategory;
//?}
import net.minecraft.network.chat.Component;
import net.neoforged.fml.loading.FMLPaths;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Objects;

import static dev.nolij.toomanyrecipeviewers.TooManyRecipeViewers.*;
import static dev.nolij.toomanyrecipeviewers.TooManyRecipeViewersMod.*;

@EmiEntrypoint
@ApiStatus.Internal
public final class EMIPlugin implements EmiPlugin {
	
	@Override
	public void initialize(EmiInitRegistry registry) {
		EmiReloadManager.step(Component.literal("[TMRV] Initializing..."), 10L);
		onRuntimeUnavailable();
		
		runtime = new TooManyRecipeViewers();
		Internal.setServerConnection(new ConnectionToServer());
		
		registry.addIngredientSerializer(TMRVStack.class, new TMRVStackSerializer(runtime));
	}
	
	@Override
	public void register(EmiRegistry registry) {
		runtime.emiRegistry = registry;
		runtime.jeiPluginManager = new JEIPluginManager(registry);
		
		LOGGER.info("Loading JEI Plugins: [{}]", runtime.jeiPluginManager.pluginListString);
		
		registerSubtypes();
		registerIngredients();
		registerModAliases();
		createJeiHelpers();
		createRecipeManager();
		registerRecipeTransferHandlers();
		registerGuiHandlers();
		onRuntimeAvailable();
		
		runtime.jeiPluginManager.logLoadTimes();
		
		registry.addGenericStackProvider((screen, x, y) -> {
			final var currentRuntime = runtime;
			if (currentRuntime == null || currentRuntime.screenHelper == null || currentRuntime.ingredientManager == null)
				return new EmiStackInteraction(EmiStack.EMPTY, null, false);
			
			return new EmiStackInteraction(
				currentRuntime.screenHelper
					.getClickableIngredientUnderMouse(screen, x, y)
					.map(IClickableIngredient::getTypedIngredient)
					.map(currentRuntime.ingredientManager::getEMIStack)
					.findFirst()
					.orElse(EmiStack.EMPTY), 
				null, false);
		});
		registry.addGenericDragDropHandler(new JemiDragDropHandler());
		//noinspection UnstableApiUsage
		registry.addRecipeDecorator(new TMRVDebugDecorator(runtime));
		
		runtime.lockRegistration();
	}
	
	public static synchronized void onRuntimeUnavailable() {
		if (runtime != null) {
			final var jeiPlugins = runtime.jeiPluginManager;
			
			// notify plugins first: they may still read Internal.getJeiRuntime() in their cleanup
			if (jeiPlugins != null)
				jeiPlugins.onRuntimeUnavailable();
			
			runtime = null;
			Internal.setRuntime(null);
			Internal.setServerConnection(null);
			// EMI dereferences this field unconditionally, so reset it to a no-op, not null
			EmiRecipeFiller.extraHandlers = (handler, recipe) -> null;
			
			if (jeiPlugins != null)
				jeiPlugins.shutdown();
		}
	}
	
	private void registerSubtypes() {
		final var subtypeRegistration = new SubtypeRegistration();
		runtime.jeiPluginManager.registerItemSubtypes(subtypeRegistration);
		runtime.jeiPluginManager.registerFluidSubtypes(subtypeRegistration, fluidHelper);
		runtime.subtypeManager = new SubtypeManager(subtypeRegistration.getInterpreters());
		runtime.stackHelper = new StackHelper(runtime.subtypeManager);
	}
	
	private static final EditModeConfig.ISerializer VOID_SERIALIZER = new EditModeConfig.ISerializer() {
		@Override
		public void initialize(EditModeConfig editModeConfig) {}
		
		@Override
		public void save(EditModeConfig editModeConfig) {}
		
		@Override
		public void load(EditModeConfig editModeConfig) {}
	};
	
	private static final Path BLACKLIST_PATH = FMLPaths.CONFIGDIR.get().resolve("jei").resolve("blacklist.json");
	
	private void registerIngredients() {
		if (shouldShowDebugInfo())
			runtime.emiRegistry.addEmiStack(ErrorEmiStack.INSTANCE);
		
		runtime.colorHelper = new ColorHelper(new ColorNameConfig());
		runtime.itemStackHelper = new ItemStackHelper(
			//? if <21.1
			//runtime.subtypeManager,
			runtime.stackHelper,
			runtime.colorHelper
		);
		runtime.ingredientManager = new IngredientManager(runtime);
		runtime.jeiPluginManager.registerIngredients(runtime.ingredientManager);
		runtime.jeiPluginManager.registerExtraIngredients(runtime.ingredientManager);
		runtime.jeiPluginManager.registerIngredientAliases(runtime.ingredientManager);
		
		runtime.guiHelper = new GuiHelper(runtime.ingredientManager);
		runtime.focusFactory = new FocusFactory(runtime.ingredientManager);
		//? if >=21.1
		runtime.codecHelper = new CodecHelper(runtime.ingredientManager, runtime.focusFactory);
		runtime.vanillaRecipeFactory = new VanillaRecipeFactory(runtime.itemStackHelper);
		
		//? if >=21.1
		runtime.blacklist = new IngredientBlacklistInternal(runtime.ingredientManager);
		//? if <21.1
		//runtime.blacklist = new IngredientBlacklistInternal();
		runtime.ingredientManager.registerIngredientListener(runtime.blacklist);
		runtime.clientToggleState = new ClientToggleState();
		final EditModeConfig.ISerializer serializer;
		//? if >=21.1 {
		final var level = Minecraft.getInstance().level;
		if (Files.exists(BLACKLIST_PATH) && level != null)
			serializer = new EditModeConfig.FileSerializer(BLACKLIST_PATH, level.registryAccess(), runtime.codecHelper);
		else
			serializer = VOID_SERIALIZER;
		//?} else {
		/*if (Files.exists(BLACKLIST_PATH))
			serializer = new EditModeConfig.FileSerializer(BLACKLIST_PATH);
		else
			serializer = VOID_SERIALIZER;
		*///?}
		runtime.editModeConfig = new EditModeConfig(serializer, runtime.ingredientManager);
		runtime.ingredientVisibility = new IngredientVisibility(runtime.blacklist, runtime.clientToggleState, runtime.editModeConfig, runtime.ingredientManager);
	}
	
	private void registerModAliases() {
		//? if >=21.1 {
		final var modInfoRegistration = new ModInfoRegistration();
		runtime.jeiPluginManager.registerModInfo(modInfoRegistration);
		runtime.modAliases = modInfoRegistration.getModAliases();
		//?}
		runtime.modIdHelper = new ModIDHelper(runtime);
	}
	
	private void createJeiHelpers() {
		runtime.jeiHelpers = new JeiHelpers(
			runtime.guiHelper,
			runtime.stackHelper,
			runtime.modIdHelper,
			runtime.focusFactory,
			runtime.colorHelper,
			runtime.ingredientManager,
			runtime.vanillaRecipeFactory,
			//? if >=21.1
			runtime.codecHelper,
			runtime.ingredientVisibility
		);
	}
	
	private void createRecipeManager() {
		runtime.recipeManager = new RecipeManager(runtime);
		runtime.jeiPluginManager.registerCategories(runtime.recipeManager);
		
		//? if >=21.1 {
		// real JEI registers this in JeiInternalPlugin, which TMRV cannot bundle (it reads MezzConfig);
		// without it addIngredientInfo/addItemStackInfo throw when looking up the INFORMATION category
		runtime.recipeManager.addRecipeCategories(new IngredientInfoRecipeCategory(Internal.getTextures()));
		//?}
		
		registerVanillaCategoryExtensions();
		
		runtime.jeiPluginManager.registerRecipeCatalysts(runtime.recipeManager);
		
		final var recipeManagerPluginHelper = new RecipeManagerPluginHelper(runtime.recipeManager);
		final var advancedRegistration = new AdvancedRegistration(runtime.jeiHelpers, new JeiFeatures(), recipeManagerPluginHelper);
		runtime.jeiPluginManager.registerAdvanced(advancedRegistration);
		
		runtime.recipeManager.addPlugins(advancedRegistration.getRecipeManagerPlugins());
		runtime.recipeManager.addDecorators(advancedRegistration.getRecipeCategoryDecorators());
		//? if >=21.1
		runtime.recipeManager.addRecipeButtonControllerFactories(advancedRegistration.getRecipeButtonControllerFactories());
		
		final var recipeRegistration = new RecipeRegistration(runtime.jeiHelpers, runtime.ingredientManager, runtime.recipeManager);
		runtime.jeiPluginManager.registerRecipes(recipeRegistration);
		
		runtime.recipeManager.registerExtendedVanillaRecipes();
	}
	
	private void registerVanillaCategoryExtensions() {
		runtime.craftingCategory = JEIPluginManager.vanillaPlugin.getCraftingCategory()
			.orElseThrow(() -> new AssertionError("JEI Vanilla plugin has no crafting category!"));
		runtime.smithingCategory = JEIPluginManager.vanillaPlugin.getSmithingCategory()
			.orElseThrow(() -> new AssertionError("JEI Vanilla plugin has no smithing category!"));
		runtime.brewingExtensionHelper = JEIPluginManager.vanillaPlugin.getBrewingExtensionHelper()
			.orElseThrow(() -> new AssertionError("JEI Vanilla plugin has no brewing category!"));
		runtime.jeiPluginManager.registerVanillaCategoryExtensions(runtime.recipeManager);
	}
	
	private void registerRecipeTransferHandlers() {
		final var stackHelper = runtime.stackHelper;
		//? if >=21.1 {
		final var handlerHelper = new RecipeTransferHandlerHelper(stackHelper, runtime.ingredientManager, runtime.craftingCategory, Internal.getServerConnection());
		//?} else {
		/*final var handlerHelper = new RecipeTransferHandlerHelper(stackHelper, runtime.craftingCategory, Internal.getServerConnection());
		*///?}
		final var recipeTransferRegistration = new RecipeTransferRegistration(stackHelper, handlerHelper, runtime.jeiHelpers, Internal.getServerConnection());
		runtime.jeiPluginManager.registerRecipeTransferHandlers(recipeTransferRegistration);
		runtime.recipeTransferManager = recipeTransferRegistration.createRecipeTransferManager();
		
		EmiRecipeFiller.extraHandlers = (handler, recipe) -> {
			final var currentRuntime = runtime;
			if (currentRuntime == null || currentRuntime.recipeManager == null)
				return null;
			
			final var jeiCategory = currentRuntime.recipeManager.category(recipe.getCategory()).getJEICategory();
			if (jeiCategory != null) {
				return currentRuntime.recipeTransferManager
					.getRecipeTransferHandler(handler, jeiCategory)
					.map(JemiRecipeHandler::new)
					.orElse(null);
			}
			return null;
		};
	}
	
	private void registerGuiHandlers() {
		final var guiHandlerRegistration = new GuiHandlerRegistration(runtime.jeiHelpers, runtime.ingredientManager);
		runtime.jeiPluginManager.registerGuiHandlers(guiHandlerRegistration);
		runtime.screenHelper = guiHandlerRegistration.createGuiScreenHelper();
		
		runtime.emiRegistry.addGenericExclusionArea((screen, consumer) -> {
			final var currentRuntime = runtime;
			if (currentRuntime == null || currentRuntime.screenHelper == null)
				return;
			
			final var exclusions = currentRuntime.screenHelper.getGuiExclusionAreas(screen).filter(Objects::nonNull).toList();
			for (final var exclusion : exclusions) {
				consumer.accept(new Bounds(exclusion.getX(), exclusion.getY(), exclusion.getWidth(), exclusion.getHeight()));
			}
		});
	}
	
	private void onRuntimeAvailable() {
		final var runtimeRegistration = registerRuntime();
		
		runtime.jeiRuntime = new JEIRuntime(runtimeRegistration, jeiKeyMappings, jeiConfigManager);
		Internal.setRuntime(runtime.jeiRuntime);
		runtime.jeiPluginManager.onRuntimeAvailable(runtime.jeiRuntime);
	}
	
	private @NotNull RuntimeRegistration registerRuntime() {
		final var runtimeRegistration = new RuntimeRegistration(runtime);
		
		runtime.jeiPluginManager.registerRuntime(runtimeRegistration);
		
		return runtimeRegistration;
	}
	
}
