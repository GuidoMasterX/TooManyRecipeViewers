package dev.nolij.toomanyrecipeviewers.impl.jei.api.recipe;

//? if >=21.1 {
import mezz.jei.api.ingredients.IIngredientSupplier;
import mezz.jei.api.recipe.category.extensions.vanilla.crafting.IExtendableCraftingRecipeCategory;
import mezz.jei.common.gui.RecipeLayoutDrawableErrored;
import mezz.jei.library.util.IngredientSupplierHelper;
import net.minecraft.world.item.crafting.RecipeHolder;
//?} else {
/*import com.mojang.blaze3d.platform.InputConstants;
import dev.nolij.toomanyrecipeviewers.util.ITMRVExtendableRecipeCategoryHelper;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.builder.ITooltipBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.gui.widgets.IRecipeExtrasBuilder;
import mezz.jei.api.recipe.category.extensions.IExtendableRecipeCategory;
import mezz.jei.library.gui.recipes.layout.RecipeLayoutDrawableErrored;
import net.minecraft.client.gui.GuiGraphics;

import java.util.function.Predicate;
*///?}
import com.google.common.collect.ImmutableListMultimap;
import com.google.common.collect.ImmutableMap;
import dev.emi.emi.EmiPort;
import dev.emi.emi.EmiUtil;
import dev.emi.emi.api.EmiApi;
import dev.emi.emi.api.EmiRegistry;
import dev.emi.emi.api.recipe.EmiCraftingRecipe;
import dev.emi.emi.api.recipe.EmiInfoRecipe;
import dev.emi.emi.api.recipe.EmiPatternCraftingRecipe;
import dev.emi.emi.api.recipe.EmiRecipe;
import dev.emi.emi.api.recipe.EmiRecipeCategory;
import dev.emi.emi.api.recipe.VanillaEmiRecipeCategories;
import dev.emi.emi.api.render.EmiTexture;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.api.widget.SlotWidget;
import dev.emi.emi.api.widget.WidgetHolder;
import dev.emi.emi.recipe.EmiBrewingRecipe;
import dev.emi.emi.recipe.EmiCompostingRecipe;
import dev.emi.emi.recipe.EmiCookingRecipe;
import dev.emi.emi.recipe.EmiFuelRecipe;
import dev.emi.emi.recipe.EmiShapedRecipe;
import dev.emi.emi.recipe.EmiShapelessRecipe;
import dev.emi.emi.recipe.EmiSmithingRecipe;
import dev.emi.emi.recipe.EmiStonecuttingRecipe;
import dev.emi.emi.registry.EmiRecipes;
import dev.emi.emi.runtime.EmiReloadManager;
import dev.nolij.toomanyrecipeviewers.TooManyRecipeViewers;
import dev.nolij.toomanyrecipeviewers.impl.ingredient.ErrorEmiStack;
import dev.nolij.toomanyrecipeviewers.impl.jei.api.runtime.IngredientManager;
import dev.nolij.toomanyrecipeviewers.impl.jei.api.gui.builder.RecipeLayoutBuilder;
//? if >=21.1 {
import dev.nolij.toomanyrecipeviewers.impl.jei.api.gui.builder.TMRVIngredientCollector;
import mezz.jei.api.gui.builder.IIngredientAcceptor;
//?}
import dev.nolij.toomanyrecipeviewers.impl.recipe.ExtendedCraftingRecipe;
import dev.nolij.toomanyrecipeviewers.impl.recipe.ExtendedRecipe;
import dev.nolij.toomanyrecipeviewers.impl.recipe.ExtendedSmithingRecipe;
import dev.nolij.toomanyrecipeviewers.impl.recipe.TMRVCategory;
import dev.nolij.toomanyrecipeviewers.impl.recipe.TMRVRecipe;
import dev.nolij.toomanyrecipeviewers.mixin.CraftingRecipeCategoryAccessor;
import dev.nolij.toomanyrecipeviewers.mixin.SmithingRecipeCategoryAccessor;
import dev.nolij.toomanyrecipeviewers.plugin.JEIPluginManager;
import dev.nolij.toomanyrecipeviewers.plugin.Plugin;
import dev.nolij.toomanyrecipeviewers.plugin.PluginType;
import dev.nolij.toomanyrecipeviewers.util.ResourceLocationHolderComparator;
import it.unimi.dsi.fastutil.objects.Object2ReferenceOpenHashMap;
import it.unimi.dsi.fastutil.objects.Reference2ReferenceOpenHashMap;
import it.unimi.dsi.fastutil.objects.ReferenceOpenHashSet;
import mezz.jei.api.constants.RecipeTypes;
import mezz.jei.api.gui.IRecipeLayoutDrawable;
import mezz.jei.api.gui.drawable.IScalableDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotDrawable;
import mezz.jei.api.helpers.IJeiHelpers;
import mezz.jei.api.ingredients.IIngredientType;
import mezz.jei.api.ingredients.ITypedIngredient;
import mezz.jei.api.recipe.IFocus;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.IRecipeCatalystLookup;
import mezz.jei.api.recipe.IRecipeCategoriesLookup;
import mezz.jei.api.recipe.IRecipeLookup;
import mezz.jei.api.recipe.IRecipeManager;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.advanced.IRecipeButtonControllerFactory;
import mezz.jei.api.recipe.advanced.IRecipeManagerPlugin;
import mezz.jei.api.recipe.category.IRecipeCategory;
import mezz.jei.api.recipe.category.extensions.IRecipeCategoryDecorator;
import mezz.jei.api.recipe.category.extensions.vanilla.brewing.IBrewingCategoryExtension;
import mezz.jei.api.recipe.category.extensions.vanilla.brewing.IExtendableBrewingRecipeCategory;
//? if >=21.1 {
import mezz.jei.api.recipe.category.extensions.vanilla.cooking.ICookingCategoryExtension;
import mezz.jei.api.recipe.category.extensions.vanilla.cooking.IExtendableCookingRecipeCategory;
//?}
import mezz.jei.api.recipe.category.extensions.vanilla.crafting.ICraftingCategoryExtension;
import mezz.jei.api.recipe.category.extensions.vanilla.smithing.IExtendableSmithingRecipeCategory;
import mezz.jei.api.recipe.category.extensions.vanilla.smithing.ISmithingCategoryExtension;
import mezz.jei.api.recipe.vanilla.IJeiAnvilRecipe;
import mezz.jei.api.recipe.vanilla.IJeiBrewingRecipe;
import mezz.jei.api.recipe.vanilla.IJeiCompostingRecipe;
import mezz.jei.api.recipe.vanilla.IJeiFuelingRecipe;
import mezz.jei.api.recipe.vanilla.IJeiIngredientInfoRecipe;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IVanillaCategoryExtensionRegistration;
import mezz.jei.api.runtime.IIngredientManager;
import mezz.jei.api.runtime.IIngredientVisibility;
import mezz.jei.common.gui.elements.DrawableBlank;
import mezz.jei.common.Internal;
import mezz.jei.common.util.ErrorUtil;
import mezz.jei.library.focus.FocusGroup;
import mezz.jei.library.gui.ingredients.CycleTimer;
import mezz.jei.library.gui.recipes.RecipeLayout;
import mezz.jei.library.gui.recipes.layout.builder.RecipeSlotBuilder;
import mezz.jei.library.util.RecipeDebugUtil;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.AbstractCookingRecipe;
import net.minecraft.world.item.crafting.BlastingRecipe;
import net.minecraft.world.item.crafting.CampfireCookingRecipe;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.item.crafting.ShapelessRecipe;
import net.minecraft.world.item.crafting.SmeltingRecipe;
import net.minecraft.world.item.crafting.SmithingRecipe;
import net.minecraft.world.item.crafting.SmokingRecipe;
import net.minecraft.world.item.crafting.StonecutterRecipe;
import net.minecraft.world.level.ItemLike;
import org.apache.logging.log4j.Level;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.Unmodifiable;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.stream.Stream;

import static dev.nolij.toomanyrecipeviewers.TooManyRecipeViewersConstants.MOD_ID;
import static dev.nolij.toomanyrecipeviewers.TooManyRecipeViewersMod.LOGGER;

public abstract class RecipeConversions<T> {
	
	protected abstract T jeiRecipe();
	
	protected abstract ResourceLocation recipeId();
	
	protected abstract IngredientManager ingredientManager();
	
	protected abstract TooManyRecipeViewers runtime();
	
	protected abstract <R extends IJeiBrewingRecipe> RecipeManager.ExtensionLookupResult<IBrewingCategoryExtension<? super R>> brewingExtension(R recipe);
	
	@SuppressWarnings("DataFlowIssue")
	protected @NotNull EmiInfoRecipe convertEMIInfoRecipe() {
		final var jeiRecipe = (IJeiIngredientInfoRecipe) jeiRecipe();
		
		final var emiIngredients = jeiRecipe
			.getIngredients()
			.stream()
			.map(ingredientManager()::getEMIStack)
			.map(EmiIngredient.class::cast)
			.toList();
		
		final var lines = jeiRecipe
			.getDescription()
			.stream()
			.map(formattedText -> {
				if (formattedText instanceof Component component)
					return component;
				
				var result = Component.literal("");
				
				formattedText.visit((style, string) -> {
					result.append(Component.literal(string).withStyle(style));
					
					return Optional.empty();
				}, Style.EMPTY);
				
				return result;
			})
			.toList();
		
		return new EmiInfoRecipe(emiIngredients, lines, null);
	}

	protected static class EMICookingRecipeWithCustomID extends EmiCookingRecipe {
		
		private final ResourceLocation id;
		
		public EMICookingRecipeWithCustomID(AbstractCookingRecipe recipe, EmiRecipeCategory category, int fuelMultiplier, boolean infiniBurn, ResourceLocation id) {
			super(recipe, category, fuelMultiplier, infiniBurn);
			this.id = id;
		}
		
		@Override
		public ResourceLocation getId() {
			return id;
		}
		
	}
	
	//? if >=21.1
	@SuppressWarnings("DataFlowIssue")
	protected @NotNull EmiCookingRecipe convertEMISmeltingRecipe() {
		//? if >=21.1 {
		@SuppressWarnings("unchecked")
		final var recipe = ((RecipeHolder<AbstractCookingRecipe>) jeiRecipe()).value();
		//?} else
		//final var recipe = (AbstractCookingRecipe) jeiRecipe();
		
		return new EMICookingRecipeWithCustomID(recipe, VanillaEmiRecipeCategories.SMELTING, 1, false, recipeId());
	}
	
	//? if >=21.1
	@SuppressWarnings("DataFlowIssue")
	protected @NotNull EmiCookingRecipe convertEMIBlastingRecipe() {
		//? if >=21.1 {
		@SuppressWarnings("unchecked")
		final var recipe = ((RecipeHolder<AbstractCookingRecipe>) jeiRecipe()).value();
		//?} else
		//final var recipe = (AbstractCookingRecipe) jeiRecipe();
		
		return new EMICookingRecipeWithCustomID(recipe, VanillaEmiRecipeCategories.BLASTING, 2, false, recipeId());
	}
	
	//? if >=21.1
	@SuppressWarnings("DataFlowIssue")
	protected @NotNull EmiCookingRecipe convertEMISmokingRecipe() {
		//? if >=21.1 {
		@SuppressWarnings("unchecked")
		final var recipe = ((RecipeHolder<AbstractCookingRecipe>) jeiRecipe()).value();
		//?} else
		//final var recipe = (AbstractCookingRecipe) jeiRecipe();
		
		return new EMICookingRecipeWithCustomID(recipe, VanillaEmiRecipeCategories.SMOKING, 2, false, recipeId());
	}
	
	//? if >=21.1
	@SuppressWarnings("DataFlowIssue")
	protected @NotNull EmiCookingRecipe convertEMICampfireRecipe() {
		//? if >=21.1 {
		@SuppressWarnings("unchecked")
		final var recipe = ((RecipeHolder<AbstractCookingRecipe>) jeiRecipe()).value();
		//?} else
		//final var recipe = (AbstractCookingRecipe) jeiRecipe();
		
		return new EMICookingRecipeWithCustomID(recipe, VanillaEmiRecipeCategories.CAMPFIRE_COOKING, 1, true, recipeId());
	}
	
	//? if >=21.1
	@SuppressWarnings("DataFlowIssue")
	protected @NotNull EmiStonecuttingRecipe convertEMIStonecuttingRecipe() {
		//? if >=21.1 {
		@SuppressWarnings("unchecked")
		final var recipe = ((RecipeHolder<StonecutterRecipe>) jeiRecipe()).value();
		//?} else
		//final var recipe = (StonecutterRecipe) jeiRecipe();
		
		return new EmiStonecuttingRecipe(recipe) {
			@Override
			public ResourceLocation getId() {
				return recipeId();
			}
		};
	}

	protected @NotNull EmiRecipe convertEMIAnvilRecipe() {
		final var jeiRecipe = (IJeiAnvilRecipe) jeiRecipe();
		
		final var id = recipeId();
		final var leftInputs = jeiRecipe.getLeftInputs().stream().map(ingredientManager()::getEMIStack).toList();
		final var rightInputs = jeiRecipe.getRightInputs().stream().map(ingredientManager()::getEMIStack).toList();
		final var outputs = jeiRecipe.getOutputs().stream().map(ingredientManager()::getEMIStack).toList();
		return new EmiRecipe() {
			@Override
			public EmiRecipeCategory getCategory() {
				return VanillaEmiRecipeCategories.ANVIL_REPAIRING;
			}
			
			@Override
			public @Nullable ResourceLocation getId() {
				return id;
			}
			
			@Override
			public List<EmiIngredient> getInputs() {
				return Stream.concat(leftInputs.stream().map(EmiIngredient.class::cast), rightInputs.stream()).toList();
			}
			
			@Override
			public List<EmiStack> getOutputs() {
				return outputs;
			}
			
			@Override
			public boolean supportsRecipeTree() {
				return false;
			}
			
			@Override
			public int getDisplayWidth() {
				return 125;
			}
			
			@Override
			public int getDisplayHeight() {
				return 18;
			}
			
			@Override
			public void addWidgets(WidgetHolder widgets) {
				widgets.addTexture(EmiTexture.PLUS, 27, 3);
				widgets.addTexture(EmiTexture.EMPTY_ARROW, 75, 1);
				widgets.addSlot(EmiIngredient.of(leftInputs), 0, 0);
				widgets.addSlot(EmiIngredient.of(rightInputs), 49, 0);
				widgets.addSlot(EmiIngredient.of(outputs), 107, 0).recipeContext(this);
			}
		};
	}
	
	@SuppressWarnings("DataFlowIssue")
	protected @NotNull EmiBrewingRecipe convertEMIBrewingRecipe() {
		final var jeiRecipe = (IJeiBrewingRecipe) jeiRecipe();
		
		final var extension = brewingExtension(jeiRecipe);
		if (extension != null) {
			LOGGER.error("Plugin ID `{}` uses brewing extensions, which are currently not supported. Please report an issue with this plugin ID.", extension.plugin().toString());
//					return new ExtendedBrewingRecipe(runtime(), jeiRecipe, extension.extension(), recipeId());
		}
		
		return new EmiBrewingRecipe(
			ingredientManager().getEMIStack(jeiRecipe.getPotionInputs().getFirst()),
			ingredientManager().getEMIIngredient(jeiRecipe.getIngredients().stream()),
			ingredientManager().getEMIStack(jeiRecipe.getPotionOutput()),
			recipeId());
	}
	
	@SuppressWarnings("DataFlowIssue")
	protected @NotNull EmiFuelRecipe convertEMIFuelRecipe() {
		final var jeiRecipe = (IJeiFuelingRecipe) jeiRecipe();
		
		return new EmiFuelRecipe(ingredientManager().getEMIIngredient(jeiRecipe.getInputs().stream()), jeiRecipe.getBurnTime(), recipeId());
	}
	
	@SuppressWarnings("DataFlowIssue")
	protected @NotNull EmiCompostingRecipe convertEMICompostingRecipe() {
		final var jeiRecipe = (IJeiCompostingRecipe) jeiRecipe();
		
		return new EmiCompostingRecipe(ingredientManager().getEMIIngredient(jeiRecipe.getInputs().stream()), jeiRecipe.getChance(), recipeId());
	}
	//endregion
}