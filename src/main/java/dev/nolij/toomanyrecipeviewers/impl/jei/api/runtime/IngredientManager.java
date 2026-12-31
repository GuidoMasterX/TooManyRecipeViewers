package dev.nolij.toomanyrecipeviewers.impl.jei.api.runtime;

//? if >=21.1 {
import com.mojang.serialization.Codec;
import mezz.jei.api.gui.builder.IClickableIngredientFactory;
import mezz.jei.common.input.ClickableIngredientFactory;
//?}
import dev.emi.emi.api.stack.Comparison;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.api.stack.FluidEmiStack;
import dev.emi.emi.api.stack.ItemEmiStack;
import dev.emi.emi.registry.EmiStackList;
import dev.emi.emi.runtime.EmiReloadManager;
import dev.nolij.toomanyrecipeviewers.TooManyRecipeViewers;
import dev.nolij.toomanyrecipeviewers.impl.ingredient.ErrorEmiStack;
import dev.nolij.toomanyrecipeviewers.impl.ingredient.ErrorIngredient;
import dev.nolij.toomanyrecipeviewers.impl.ingredient.TMRVStack;
import dev.nolij.toomanyrecipeviewers.plugin.JEIPluginManager;
import dev.nolij.toomanyrecipeviewers.util.IItemStackish;
import it.unimi.dsi.fastutil.Hash;
import it.unimi.dsi.fastutil.objects.Object2ReferenceOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectOpenCustomHashSet;
import it.unimi.dsi.fastutil.objects.Reference2ReferenceOpenHashMap;
import it.unimi.dsi.fastutil.objects.ReferenceOpenHashSet;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.helpers.IColorHelper;
import mezz.jei.api.ingredients.IIngredientHelper;
import mezz.jei.api.ingredients.IIngredientRenderer;
import mezz.jei.api.ingredients.IIngredientType;
import mezz.jei.api.ingredients.IIngredientTypeWithSubtypes;
import mezz.jei.api.ingredients.ITypedIngredient;
//? if >=21.1 {
import mezz.jei.api.ingredients.rendering.IIngredientDecorator;
//?}
import mezz.jei.api.ingredients.subtypes.ISubtypeManager;
import mezz.jei.api.ingredients.subtypes.UidContext;
import mezz.jei.api.registration.IExtraIngredientRegistration;
import mezz.jei.api.registration.IIngredientAliasRegistration;
import mezz.jei.api.registration.IModIngredientRegistration;
import mezz.jei.api.runtime.IClickableIngredient;
import mezz.jei.api.runtime.IIngredientManager;
import mezz.jei.common.ingredients.ITypedIngredientFactory;
import mezz.jei.common.input.ClickableIngredient;
import mezz.jei.common.util.ImmutableRect2i;
import mezz.jei.library.ingredients.IngredientInfo;
//? if >=21.1 {
import mezz.jei.common.ingredients.TypedIngredient;
//?} else {
/*import mezz.jei.library.ingredients.TypedIngredient;
*///?}
import mezz.jei.library.plugins.vanilla.ingredients.fluid.FluidIngredientHelper;
import mezz.jei.library.render.FluidTankRenderer;
import mezz.jei.library.render.ItemStackRenderer;
//? if >=21.1 {
import net.minecraft.resources.ResourceLocation;
//?}
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.fluids.FluidStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.Unmodifiable;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Stream;

import static dev.nolij.toomanyrecipeviewers.TooManyRecipeViewers.fluidHelper;
import static dev.nolij.toomanyrecipeviewers.TooManyRecipeViewersMod.LOGGER;

@SuppressWarnings("NonExtendableApiUsage")
public class IngredientManager implements IIngredientManager, IModIngredientRegistration, IExtraIngredientRegistration, IIngredientAliasRegistration, ITypedIngredientFactory, TooManyRecipeViewers.ILockable, TooManyRecipeViewers.IPostBakeListener {
	
	private final TooManyRecipeViewers runtime;
	
	private final Map<IIngredientType<?>, IngredientInfo<?>> typeInfoMap = Collections.synchronizedMap(new Reference2ReferenceOpenHashMap<>());
	private final Map<Class<?>, IIngredientType<?>> classTypeMap = Collections.synchronizedMap(new Reference2ReferenceOpenHashMap<>());
	private final Map<Class<?>, IIngredientTypeWithSubtypes<?, ?>> baseClassTypeMap = Collections.synchronizedMap(new Reference2ReferenceOpenHashMap<>());
	
	private final List<IIngredientListener> listeners = new ArrayList<>();
	
	private @Nullable Collection<ItemStack> itemStacks = new ArrayList<>();
	private @Nullable Collection<FluidStack> fluidStacks = new ArrayList<>();
	
	private class IngredientHashStrategy<T> implements Hash.Strategy<T> {
		private final IIngredientHelper<T> helper;
		
		public IngredientHashStrategy(IIngredientType<T> type) {
			this.helper = getIngredientHelper(type);
		}
		
		@Override
		public int hashCode(T ingredient) {
			if (ingredient == null)
				return 0;
			
			//? if >=21.1 {
			return helper.getUid(ingredient, UidContext.Ingredient).hashCode();
			//?} else
			//return helper.getUniqueId(ingredient, UidContext.Ingredient).hashCode();
		}
		
		@Override
		public boolean equals(T leftIngredient, T rightIngredient) {
			if (leftIngredient == null ^ rightIngredient == null)
				return false;
			else if (leftIngredient == rightIngredient ||
				leftIngredient.equals(rightIngredient))
				return true;
			
			//? if >=21.1 {
			return helper.getUid(leftIngredient, UidContext.Ingredient).equals(helper.getUid(rightIngredient, UidContext.Ingredient));
			//?} else
			//return helper.getUniqueId(leftIngredient, UidContext.Ingredient).equals(helper.getUniqueId(rightIngredient, UidContext.Ingredient));
		}
	}
	
	private final Map<IIngredientType<?>, Set<?>> removedIngredients = Collections.synchronizedMap(new Reference2ReferenceOpenHashMap<>());
	private final Map<IIngredientType<?>, List<ITypedIngredient<?>>> typedIngredients = Collections.synchronizedMap(new Reference2ReferenceOpenHashMap<>());
	//? if >=21.1 {
	private final Map<IIngredientType<?>, List<IIngredientDecorator<?>>> ingredientDecorators = Collections.synchronizedMap(new Reference2ReferenceOpenHashMap<>());
	//?}
	
	private record TypedIngredientUID(IIngredientType<?> type, String uid) {}
	
	private final Map<String, IIngredientType<?>> typeUidLookup = Collections.synchronizedMap(new Object2ReferenceOpenHashMap<>());
	/** Built lazily from typedIngredients on the first uid lookup; cleared when ingredients are registered. */
	private volatile @Nullable Map<TypedIngredientUID, Object> ingredientUidLookup;
	/** Immutable copies handed to plugins; invalidated by registerIngredients/registerIngredientType/recipesBaked. */
	private final Map<IIngredientType<?>, List<ITypedIngredient<?>>> typedSnapshots = new Object2ReferenceOpenHashMap<>();
	/** Bases whose default comparison was already registered; the comparison only depends on the base. */
	private final Set<Object> registeredComparisonBases = new ReferenceOpenHashSet<>();
	private @Nullable List<ItemStack> itemStacksSnapshot;
	private @Nullable List<FluidStack> fluidStacksSnapshot;
	private @Nullable Set<IIngredientType<?>> ingredientTypesSnapshot;
	
	private volatile boolean locked = false;
	
	public IngredientManager(TooManyRecipeViewers runtime) {
		runtime.lockAfterRegistration(this);
		runtime.addPostBakeListener(this);
		this.runtime = runtime;
		
		registerIngredientType(new IngredientInfo<>(
			ErrorIngredient.INSTANCE,
			Collections.emptyList(),
			ErrorIngredient.INSTANCE,
			ErrorIngredient.INSTANCE
			//? if >=21.1 {
			, null
			, null
			//?}
		), Collections.emptyList());
		
		registerIngredientType(new IngredientInfo<>(
			VanillaTypes.ITEM_STACK,
			Collections.emptyList(),
			runtime.itemStackHelper,
			new ItemStackRenderer()
			//? if >=21.1 {
			, ItemStack.STRICT_SINGLE_ITEM_CODEC
			, null
			//?}
		), Collections.emptyList());
		
		//noinspection rawtypes,unchecked
		registerIngredientType(new IngredientInfo(
			fluidHelper.getFluidIngredientType(),
			Collections.emptyList(),
			new FluidIngredientHelper<>(runtime.subtypeManager, runtime.colorHelper, fluidHelper),
			new FluidTankRenderer<>(fluidHelper)
			//? if >=21.1 {
			, fluidHelper.getCodec()
			, null
			//?}
		), Collections.emptyList());
		
		for (final var emiStack : EmiStackList.stacks) {
			//noinspection rawtypes
			if (!(emiStack instanceof ITypedIngredient typedIngredient))
				continue;
			
			final var type = typedIngredient.getType();
			final var ingredient = typedIngredient.getIngredient();
			
			switch (ingredient) {
				case ItemStack itemStack -> itemStacks.add(itemStack);
				case FluidStack fluidStack -> fluidStacks.add(fluidStack);
				default -> {}
			}
			
			typedIngredients.get(type).add(typedIngredient);
			//noinspection unchecked
			registerIngredientBaseComparison(type, ingredient);
		}
	}
	
	public EmiIngredient getEMIIngredient(Stream<ItemStack> itemStackStream) {
		return EmiIngredient.of(itemStackStream.map(EmiStack::of).toList());
	}
	
	@SuppressWarnings("UnstableApiUsage")
	public EmiStack getEMIStack(ItemStack stack) {
		if (stack == null || stack.isEmpty())
			return ItemEmiStack.EMPTY;
		
		return ItemEmiStack.of(stack);
	}
	
	@SuppressWarnings("UnstableApiUsage")
	public EmiStack getEMIStack(FluidStack stack) {
		if (stack == null || stack.isEmpty())
			return FluidEmiStack.EMPTY;
		
		return FluidEmiStack.of(stack.getFluid(), stack.getComponentsPatch(), stack.getAmount());
	}
	
	@SuppressWarnings("UnstableApiUsage")
	public EmiStack getEMIStack(ItemLike itemLike) {
		if (itemLike == null)
			return ItemEmiStack.EMPTY;
		
		return ItemEmiStack.of(itemLike);
	}
	
	public <T> EmiStack getEMIStack(IIngredientType<T> jeiType, T ingredient) {
		if (ingredient == null)
			return EmiStack.EMPTY;
		else if (jeiType == null || ingredient == ErrorIngredient.INSTANCE)
			return ErrorEmiStack.INSTANCE;
		else if (ingredient instanceof ItemStack itemStack)
			return getEMIStack(itemStack);
		else if (ingredient instanceof FluidStack fluidStack)
			return getEMIStack(fluidStack);
		
		final var ingredientInfo = getIngredientInfo(jeiType);
		if (ingredientInfo == null)
			return ErrorEmiStack.INSTANCE;
		
		return TMRVStack.create(jeiType, ingredientInfo.getIngredientHelper(), ingredientInfo.getIngredientRenderer(), ingredient);
	}
	
	@SuppressWarnings("UnstableApiUsage")
	public <T> EmiStack getEMIStack(@Nullable ITypedIngredient<T> typedIngredient) {
		return switch ((Object) typedIngredient) {
			case null -> EmiStack.EMPTY;
			case EmiStack emiStack -> emiStack;
			case IItemStackish<?> typedItemStack ->
				ItemEmiStack.of(typedItemStack.tmrv$getItem(), typedItemStack.tmrv$getDataComponentPatch(), typedItemStack.tmrv$getAmount());
			default -> getEMIStack(typedIngredient.getType(), typedIngredient.getIngredient());
		};
	}
	
	public ITypedIngredient<?> getTypedIngredient(EmiStack emiStack) {
		if (emiStack instanceof ITypedIngredient<?> typedIngredient)
			return typedIngredient;
		
		return null;
	}
	
	public <T> IIngredientType<T> getIngredientType(String uid) {
		//noinspection unchecked
		return (IIngredientType<T>) typeUidLookup.get(uid);
	}
	
	public <T> IngredientInfo<T> getIngredientInfo(IIngredientType<T> jeiType) {
		//noinspection unchecked
		return (IngredientInfo<T>) typeInfoMap.get(jeiType);
	}
	
	//region IIngredientManager	
	public synchronized @Unmodifiable <V> Collection<ITypedIngredient<V>> getAllTypedIngredients(IIngredientType<V> jeiType) {
		//noinspection rawtypes,unchecked
		return (Collection) typedSnapshots.computeIfAbsent(jeiType, t -> {
			final var typed = (List<ITypedIngredient<?>>) (List) typedIngredients.get(t);
			return typed == null ? List.of() : List.copyOf(typed);
		});
	}
	
	@SuppressWarnings("unchecked")
	@Override
	public @Unmodifiable <V> Collection<V> getAllIngredients(IIngredientType<V> jeiType) {
		synchronized (this) {
			if (jeiType == VanillaTypes.ITEM_STACK) {
				if (itemStacksSnapshot == null)
					itemStacksSnapshot = itemStacks != null ? List.copyOf(itemStacks) : extractItemSnapshot();
				return (Collection<V>) (Collection<?>) itemStacksSnapshot;
			} else if (jeiType == fluidHelper.getFluidIngredientType()) {
				if (fluidStacksSnapshot == null)
					fluidStacksSnapshot = fluidStacks != null ? List.copyOf(fluidStacks) : extractFluidSnapshot();
				return (Collection<V>) (Collection<?>) fluidStacksSnapshot;
			}
		}
		
		return getAllTypedIngredients(jeiType)
			.stream()
			.map(ITypedIngredient::getIngredient)
			.toList();
	}
	
	@SuppressWarnings("unchecked")
	private List<ItemStack> extractItemSnapshot() {
		final var typed = typedIngredients.get(VanillaTypes.ITEM_STACK);
		if (typed == null)
			return List.of();
		return typed.stream().map(t -> ((ITypedIngredient<ItemStack>) t).getIngredient()).toList();
	}
	
	@SuppressWarnings("unchecked")
	private List<FluidStack> extractFluidSnapshot() {
		final var typed = typedIngredients.get(fluidHelper.getFluidIngredientType());
		if (typed == null)
			return List.of();
		return typed.stream().map(t -> ((ITypedIngredient<FluidStack>) t).getIngredient()).toList();
	}
	
	@Override
	public <V> IIngredientHelper<V> getIngredientHelper(V ingredient) {
		return getIngredientHelper(getIngredientType(ingredient));
	}
	
	@Override
	public <V> IIngredientHelper<V> getIngredientHelper(IIngredientType<V> jeiType) {
		return getIngredientInfo(jeiType).getIngredientHelper();
	}
	
	@Override
	public <V> IIngredientRenderer<V> getIngredientRenderer(V ingredient) {
		return getIngredientRenderer(getIngredientType(ingredient));
	}
	
	@Override
	public <V> IIngredientRenderer<V> getIngredientRenderer(IIngredientType<V> jeiType) {
		return getIngredientInfo(jeiType).getIngredientRenderer();
	}
	
	//? if >=21.1 {
	@Override
	public <V> Codec<V> getIngredientCodec(IIngredientType<V> jeiType) {
		return getIngredientInfo(jeiType).getIngredientCodec();
	}
	//?}
	
	@Override
	public synchronized @Unmodifiable Collection<IIngredientType<?>> getRegisteredIngredientTypes() {
		if (ingredientTypesSnapshot == null)
			ingredientTypesSnapshot = Set.copyOf(classTypeMap.values());
		return ingredientTypesSnapshot;
	}
	
	//? if >=21.1 {
	@Override
	public synchronized <T> List<IIngredientDecorator<T>> getIngredientDecorators(IIngredientType<T> jeiType) {
		//noinspection unchecked
		final var decorators = (List<IIngredientDecorator<T>>) (List<?>) ingredientDecorators.get(jeiType);
		return decorators == null ? List.of() : List.copyOf(decorators);
	}
	
	public synchronized <T> void addIngredientDecorator(IIngredientType<T> jeiType, IIngredientDecorator<T> decorator) {
		//noinspection unchecked
		((List<IIngredientDecorator<T>>) (List<?>) ingredientDecorators.computeIfAbsent(jeiType, t -> new ArrayList<>())).add(decorator);
		// TMRV keeps decorators for API completeness but does not draw them in its slot widgets
		LOGGER.debug("Ingredient decorator {} registered for {} - ingredient decorators are not rendered by TMRV", decorator.getClass().getName(), jeiType.getUid());
	}
	//?}
	
	@Override
	public Optional<IIngredientType<?>> getIngredientTypeForUid(String uid) {
		return Optional.ofNullable(typeUidLookup.getOrDefault(uid, null));
	}
	
	//? if >=21.1 {
	@Override
	public Optional<ResourceLocation> getRegisteringPluginUid(IIngredientType<?> jeiType) {
		final var ingredientInfo = typeInfoMap.get(jeiType);
		if (ingredientInfo == null)
			return Optional.empty();
		
		return ingredientInfo.getRegisteringPluginUid();
	}
	//?}
	
	@Override
	public <V> void addIngredientsAtRuntime(IIngredientType<V> jeiType, Collection<V> ingredients) {
		if (locked) {
			LOGGER.error("Tried to add ingredients after registry is locked", new IllegalStateException());
			return;
		}
		
		final var ingredientInfo = getIngredientInfo(jeiType);
		final var ingredientHelper = ingredientInfo.getIngredientHelper();
		
		final var validIngredients = ingredients.stream()
			.filter(ingredient -> {
				if (!ingredientHelper.isValidIngredient(ingredient)) {
					LOGGER.error("Attempted to add an invalid Ingredient: {}", ingredientHelper.getErrorInfo(ingredient));
					return false;
				}
				if (!ingredientHelper.isIngredientOnServer(ingredient)) {
					LOGGER.error("Attempted to add an Ingredient that is not on the server: {}", ingredientHelper.getErrorInfo(ingredient));
					return false;
				}
				return true;
			})
			.toList();
		
		registerIngredients(jeiType, validIngredients);
		
		if (!this.listeners.isEmpty()) {
			final var typedIngredients = validIngredients.stream()
				.map(i -> TypedIngredient.createUnvalidated(jeiType, i))
				.toList();
			
			this.listeners.forEach(listener -> listener.onIngredientsAdded(ingredientHelper, typedIngredients));
		}
	}
	
	//? if >=21.1 {
	@Override
	public <V> void refreshIngredientsAtRuntime(IIngredientType<V> jeiType, Collection<V> ingredients) {
		// EMI bakes its stack list on reload; there is no in-place refresh to forward to.
		LOGGER.warn("TMRV cannot refresh {} {}s at runtime, ignoring the request", ingredients.size(), jeiType.getIngredientClass().getSimpleName());
	}
	//?}
	
	@Override
	public <V> void removeIngredientsAtRuntime(IIngredientType<V> jeiType, Collection<V> ingredients) {
		if (locked) {
			LOGGER.error("Tried to remove ingredients after registry is locked", new IllegalStateException());
			return;
		}
		
		final var threadContext = JEIPluginManager.threadContext.get();
		if (threadContext != null && threadContext.plugin().type().partialLoad)
			return;
		
		final var ingredientInfo = getIngredientInfo(jeiType);
		final var ingredientHelper = ingredientInfo.getIngredientHelper();
		
		for (final var ingredient : ingredients) {
			//noinspection rawtypes,unchecked
			((Set) removedIngredients.computeIfAbsent(jeiType, _ -> new ObjectOpenCustomHashSet<>(new IngredientHashStrategy<>(jeiType)))).add(ingredient);
		}
		
		if (!this.listeners.isEmpty()) {
			final var typedIngredients = TypedIngredient.createAndFilterInvalidNonnullList(this, jeiType, ingredients, false);
			this.listeners.forEach(listener -> listener.onIngredientsRemoved(ingredientHelper, typedIngredients));
		}
	}
	
	//? if >=21.1
	@Override
	public @Nullable <V> IIngredientType<V> getIngredientType(V ingredient) {
		//noinspection unchecked
		return (IIngredientType<V>) classTypeMap.get(ingredient.getClass());
	}
	
	@Override
	public <V> Optional<IIngredientType<V>> getIngredientTypeChecked(V ingredient) {
		return Optional.ofNullable(getIngredientType(ingredient));
	}
	
	@Override
	public <B, I> Optional<IIngredientTypeWithSubtypes<B, I>> getIngredientTypeWithSubtypesFromBase(B baseIngredient) {
		//noinspection unchecked
		return Optional.ofNullable((IIngredientTypeWithSubtypes<B, I>) baseClassTypeMap.get(baseIngredient.getClass()));
	}
	
	@Override
	public <V> Optional<IIngredientType<V>> getIngredientTypeChecked(Class<? extends V> ingredientClass) {
		//noinspection unchecked
		return Optional.ofNullable((IIngredientType<V>) classTypeMap.get(ingredientClass));
	}
	
	@Override
	public <V> @NotNull Optional<ITypedIngredient<V>> createTypedIngredient(@NotNull IIngredientType<V> jeiType, @NotNull V ingredient, boolean normalize) {
		final var result = TypedIngredient.createAndFilterInvalid(this, jeiType, ingredient, normalize);
		
		return Optional.ofNullable(result);
	}
	
	//? if >=21.1
	@Override
	public <V> @NotNull ITypedIngredient<V> checkTypedIngredientFromApi(@NotNull ITypedIngredient<V> typedIngredient) {
		if (typedIngredient instanceof TMRVStack<?> || typedIngredient instanceof TypedIngredient<?>)
			return typedIngredient;
		
		final var type = typedIngredient.getType();
		final var ingredientHelper = getIngredientHelper(type);
		return TypedIngredient.createUnvalidated(type, ingredientHelper.copyIngredient(typedIngredient.getIngredient()));
	}
	
	//? if >=21.1
	@SuppressWarnings("removal")
	@Override
	public <V> Optional<ITypedIngredient<V>> createTypedIngredient(IIngredientType<V> jeiType, V ingredient) {
		return createTypedIngredient(jeiType, ingredient, false);
	}
	
	@Override
	public <V> ITypedIngredient<V> normalizeTypedIngredient(ITypedIngredient<V> typedIngredient) {
		final var type = typedIngredient.getType();
		final var ingredientHelper = getIngredientHelper(type);
		//? if >=21.1
		return typedIngredient.normalize(ingredientHelper);
		//? if <21.1
		//return TypedIngredient.normalize(typedIngredient, ingredientHelper);
	}
	
	//? if >=21.1
	@SuppressWarnings("removal")
	@Override
	public <V> Optional<IClickableIngredient<V>> createClickableIngredient(IIngredientType<V> jeiType, V ingredient, Rect2i area, boolean normalize) {
		final var typedIngredient = TypedIngredient.createAndFilterInvalid(this, jeiType, ingredient, normalize);
		if (typedIngredient == null) {
			return Optional.empty();
		}
		final var slotArea = new ImmutableRect2i(area);
		final var clickableIngredient = new ClickableIngredient<>(typedIngredient, slotArea);
		return Optional.of(clickableIngredient);
	}
	
	//? if >=21.1
	@SuppressWarnings("removal")
	private <V> TypedIngredientUID getLegacyUid(IIngredientType<V> jeiType, V ingredient) {
		final var ingredientInfo = getIngredientInfo(jeiType);
		final var ingredientHelper = ingredientInfo.getIngredientHelper();
		
		try {
			return new TypedIngredientUID(jeiType, ingredientHelper.getUniqueId(ingredient, UidContext.Ingredient));
		} catch (Throwable throwable) {
			LOGGER.error("Failed to get legacy UID for broken ingredient", throwable);
			return null;
		}
	}
	
	@SuppressWarnings({"removal", "unchecked", "rawtypes"})
	private Map<TypedIngredientUID, Object> ingredientUidLookup() {
		var lookup = ingredientUidLookup;
		if (lookup != null)
			return lookup;
		
		synchronized (this) {
			lookup = ingredientUidLookup;
			if (lookup != null)
				return lookup;
			
			lookup = new Object2ReferenceOpenHashMap<>();
			for (final var typedList : typedIngredients.values()) {
				for (final var typed : typedList) {
					try {
						final var type = (IIngredientType) typed.getType();
						final var ingredient = typed.getIngredient();
						lookup.put(getLegacyUid(type, ingredient),
							(type == VanillaTypes.ITEM_STACK || type == fluidHelper.getFluidIngredientType())
								? typed : ingredient);
					} catch (Throwable t) {
						LOGGER.error("Error adding UID lookup entry for stack {}", typed, t);
					}
				}
			}
			
			ingredientUidLookup = lookup;
			return lookup;
		}
	}
	
	@SuppressWarnings({
		//? if >=21.1
		"removal",
		"unchecked"})
	@Override
	public <V> Optional<V> getIngredientByUid(IIngredientType<V> jeiType, String uid) {
		final var lookedUp = ingredientUidLookup().get(new TypedIngredientUID(jeiType, uid));
		if (lookedUp == null)
			return Optional.empty();
		
		if (jeiType == VanillaTypes.ITEM_STACK || jeiType == fluidHelper.getFluidIngredientType())
			//noinspection unchecked
			return Optional.ofNullable(((ITypedIngredient<V>) lookedUp).getIngredient());
		
		//noinspection unchecked
		return Optional.of((V) lookedUp);
	}
	
	@SuppressWarnings({
		//? if >=21.1
		"removal", 
		"unchecked"})
	@Override
	public <V> Optional<ITypedIngredient<V>> getTypedIngredientByUid(IIngredientType<V> jeiType, String uid) {
		final var lookedUp = ingredientUidLookup().get(new TypedIngredientUID(jeiType, uid));
		if (lookedUp == null)
			return Optional.empty();
		
		if (jeiType == VanillaTypes.ITEM_STACK || jeiType == fluidHelper.getFluidIngredientType())
			//noinspection unchecked
			return Optional.of((ITypedIngredient<V>) lookedUp);
		
		//noinspection unchecked
		return Optional.ofNullable((ITypedIngredient<V>) getEMIStack(jeiType, (V) lookedUp));
	}
	
	@Override
	public Collection<String> getIngredientAliases(ITypedIngredient<?> typedIngredient) {
		final var emiStack = getEMIStack(typedIngredient);
		final var normalizedEMIStack = emiStack.getEmiStacks().getFirst();
		
		final var aliases = getAliasLookup();
		final var registeredAlias = aliases.get(normalizedEMIStack);
		
		return registeredAlias != null ? registeredAlias : Collections.emptyList();
	}
	
	// ponytail: built lazily on first search query; aliases are lock-guarded during
	// registration so it cannot go stale within one IngredientManager lifetime
	private volatile @Nullable Map<EmiIngredient, Collection<String>> aliasLookup;
	private synchronized Map<EmiIngredient, Collection<String>> getAliasLookup() {
		final var result = aliasLookup;
		if (result != null)
			return result;
		
		final var lookup = new HashMap<EmiIngredient, Collection<String>>();
		for (final var alias : EmiStackList.registryAliases) {
			final var strings = alias.text().stream()
				.map(Component::getString)
				.toList();
			for (final var stack : alias.stacks())
				lookup.merge(stack, strings, (first, second) -> {
					final var merged = new ArrayList<String>(first);
					merged.addAll(second);
					return merged;
				});
		}
		
		aliasLookup = lookup;
		return lookup;
	}
	
	@Override
	public void registerIngredientListener(IIngredientListener listener) {
		final var threadContext = JEIPluginManager.threadContext.get();
		if (threadContext != null && threadContext.plugin().type().partialLoad)
			return;
		
		listeners.add(listener);
	}
	//endregion
	
	//region IModIngredientRegistration
	@Override
	public ISubtypeManager getSubtypeManager() {
		return runtime.subtypeManager;
	}
	
	@Override
	public IColorHelper getColorHelper() {
		return runtime.colorHelper;
	}
	
	//? if >=21.1 {
	@Override
	public <V> void register(IIngredientType<V> jeiType, Collection<V> ingredients, IIngredientHelper<V> ingredientHelper, IIngredientRenderer<V> ingredientRenderer, Codec<V> codec) {
		registerIngredientType(new IngredientInfo<>(jeiType, Collections.emptyList(), ingredientHelper, ingredientRenderer, codec, getCurrentPluginUid()), ingredients);
	}
	//?}
	
	@SuppressWarnings("removal")
	@Override
	public <V> void register(IIngredientType<V> jeiType, Collection<V> ingredients, IIngredientHelper<V> ingredientHelper, IIngredientRenderer<V> ingredientRenderer) {
		registerIngredientType(new IngredientInfo<>(jeiType, Collections.emptyList(), ingredientHelper, ingredientRenderer
		//? if >=21.1 {
			, null
			, getCurrentPluginUid()
		//?}
		), ingredients);
	}
	//endregion
	
	//? if >=21.1 {
	private static @Nullable ResourceLocation getCurrentPluginUid() {
		final var threadContext = JEIPluginManager.threadContext.get();
		return threadContext == null ? null : threadContext.plugin().id();
	}
	//?}
	
	//region IExtraIngredientRegistration
	@Override
	public <V> void addExtraIngredients(IIngredientType<V> jeiType, Collection<V> ingredients) {
		addIngredientsAtRuntime(jeiType, ingredients);
	}
	//endregion
	
	//region IIngredientAliasRegistration
	@Override
	public synchronized <I> void addAlias(ITypedIngredient<I> typedIngredient, String alias) {
		if (locked) {
			LOGGER.error("Tried to add ingredient alias `{}` after registry is locked", alias);
			return;
		}
		
		final var threadContext = JEIPluginManager.threadContext.get();
		if (threadContext != null && threadContext.plugin().type().partialLoad)
			return;
		
		final var emiStack = getEMIStack(typedIngredient);
		if (emiStack.isEmpty() || emiStack instanceof ErrorEmiStack) {
			LOGGER.error("Failed to register alias `{}` for invalid or null ingredient", alias);
			return;
		}
		
		//noinspection UnstableApiUsage
		runtime.emiRegistry.addAlias(emiStack, Component.translatable(alias));
		aliasLookup = null;
	}
	
	@Override
	public <I> void addAlias(IIngredientType<I> type, I ingredient, String alias) {
		addAlias(TypedIngredient.createAndFilterInvalid(this, type, ingredient, true), alias);
	}
	
	@Override
	public <I> void addAliases(Collection<ITypedIngredient<I>> typedIngredients, Collection<String> aliases) {
		for (final var typedIngredient : typedIngredients) {
			for (final var alias : aliases) {
				addAlias(typedIngredient, alias);
			}
		}
	}
	
	@Override
	public <I> void addAliases(Collection<ITypedIngredient<I>> typedIngredients, String alias) {
		for (final var typedIngredient : typedIngredients) {
			addAlias(typedIngredient, alias);
		}
	}
	
	@Override
	public <I> void addAliases(IIngredientType<I> type, Collection<I> ingredients, Collection<String> aliases) {
		for (final var ingredient : ingredients) {
			for (final var alias : aliases) {
				addAlias(type, ingredient, alias);
			}
		}
	}
	
	@Override
	public <I> void addAliases(IIngredientType<I> type, Collection<I> ingredients, String alias) {
		for (final var ingredient : ingredients) {
			addAlias(type, ingredient, alias);
		}
	}
	
	@Override
	public <I> void addAliases(IIngredientType<I> type, I ingredient, Collection<String> aliases) {
		for (final var alias : aliases) {
			addAlias(type, ingredient, alias);
		}
	}
	
	@Override
	public void addAlias(Fluid fluid, String alias) {
		addAlias(fluidHelper.getFluidIngredientType(), fluid, alias);
	}
	
	@Override
	public <B, I> void addAlias(IIngredientTypeWithSubtypes<B, I> type, B base, String alias) {
		addAlias(type, type.getDefaultIngredient(base), alias);
	}
	
	@Override
	public void addAliases(Fluid fluid, Collection<String> aliases) {
		addAliases(fluidHelper.getFluidIngredientType(), fluid, aliases);
	}
	
	@Override
	public <B, I> void addAliases(IIngredientTypeWithSubtypes<B, I> type, B base, Collection<String> aliases) {
		addAliases(type, type.getDefaultIngredient(base), aliases);
	}
	
	@Override
	public <I> void addAliases(ITypedIngredient<I> typedIngredient, Collection<String> aliases) {
		for (final var alias : aliases) {
			addAlias(typedIngredient, alias);
		}
	}
	//endregion
	
    //? if >=21.1 {
    @Override
    public IClickableIngredientFactory getClickableIngredientFactory() {
        return new ClickableIngredientFactory(this);
    }
    //?}

    // ponytail: async plugin workers all funnel through here and EMI's stack list plus the maps below
    // are plain collections. the expensive part (plugins enumerating their items) stays parallel.
    private synchronized <V> void registerIngredients(IIngredientType<V> jeiType, Collection<V> ingredients) {
		if (locked)
			throw new IllegalStateException("Tried to add ingredients after registry is locked");
		
		final var threadContext = JEIPluginManager.threadContext.get();
		if (threadContext != null && threadContext.plugin().type().partialLoad)
			return;
		
		clearIngredientSnapshots();
		ingredientUidLookup = null;
		
		if (itemStacks != null && jeiType == VanillaTypes.ITEM_STACK)
			//noinspection unchecked
			itemStacks.addAll((Collection<ItemStack>) ingredients);
		else if (fluidStacks != null && jeiType == fluidHelper.getFluidIngredientType())
			//noinspection unchecked
			fluidStacks.addAll((Collection<FluidStack>) ingredients);
		
		final var typedIngredients = this.typedIngredients.get(jeiType);
		
		for (final var ingredient : ingredients) {
			final var emiStack = getEMIStack(jeiType, ingredient);
			
			//noinspection unchecked
			typedIngredients.add((ITypedIngredient<V>) emiStack);
			
			registerIngredientBaseComparison(jeiType, ingredient);
			
			if (!emiStack.isEmpty())
				runtime.emiRegistry.addEmiStack(emiStack);
		}
	}
	
	private <V> void registerIngredientBaseComparison(IIngredientType<V> jeiType, V ingredient) {
		if (!(jeiType instanceof IIngredientTypeWithSubtypes<?, V> jeiTypeWithSubtypes &&
			runtime.subtypeManager.hasSubtypes(jeiTypeWithSubtypes, ingredient)))
			return;
		
		final var base = jeiTypeWithSubtypes.getBase(ingredient);
		if (!registeredComparisonBases.add(base))
			return;
		
		runtime.emiRegistry.setDefaultComparison(base, Comparison.compareData(stack -> {
			try {
				//noinspection rawtypes
				if (stack instanceof ITypedIngredient typedIngredient) {
					//? if >=21.1 {
					// the raw overload must be used here: the ITypedIngredient overload goes through
					// TypedIngredientUtil.checkTypedIngredientFromApi, which requires the JEI runtime to exist.
					// the comparison lambda can fire during registration, before the runtime is created.
					// these ingredients are created internally, so no validation is needed.
					//noinspection unchecked,rawtypes
					return runtime.subtypeManager.getSubtypeData(jeiTypeWithSubtypes, (V) typedIngredient.getIngredient(), UidContext.Ingredient);
					//?} else {
					/*//noinspection unchecked
					return runtime.subtypeManager.getSubtypeInfo(jeiTypeWithSubtypes, (V) typedIngredient.getIngredient(), UidContext.Ingredient);
					*///?}
				}
			} catch (Throwable t) {
				LOGGER.error("Exception thrown getting subtype data for stack: {}", stack, t);
			}
			return null;
		}));
	}
	
	private void clearIngredientSnapshots() {
		typedSnapshots.clear();
		itemStacksSnapshot = null;
		fluidStacksSnapshot = null;
		ingredientTypesSnapshot = null;
	}
	
	private synchronized <V> void registerIngredientType(IngredientInfo<V> ingredientInfo, Collection<V> ingredients) {
		if (locked)
			throw new IllegalStateException("Tried to add ingredient type after registry is locked");
		
		clearIngredientSnapshots();
		
		final var jeiType = ingredientInfo.getIngredientType();
		
		if (typeInfoMap.containsKey(jeiType))
			throw new IllegalStateException();
		typeInfoMap.put(jeiType, ingredientInfo);
		classTypeMap.put(jeiType.getIngredientClass(), jeiType);
		if (jeiType instanceof IIngredientTypeWithSubtypes<?, ?> jeiTypeWithSubtypes)
			baseClassTypeMap.put(jeiTypeWithSubtypes.getIngredientBaseClass(), jeiTypeWithSubtypes);
		typeUidLookup.put(jeiType.getUid(), jeiType);
		
		typedIngredients.put(jeiType, new ArrayList<>());
		
		if (jeiType == VanillaTypes.ITEM_STACK ||
			jeiType == fluidHelper.getFluidIngredientType())
			return;
		
		registerIngredients(jeiType, ingredients);
	}
	
	@Override
	public synchronized void lock() throws IllegalStateException {
		if (locked)
			throw new IllegalStateException();
		locked = true;
		
		EmiReloadManager.step(Component.literal("[TMRV] Locking JEI Ingredient Registry..."), 100L);
		
		if (!removedIngredients.isEmpty()) {
			runtime.emiRegistry.removeEmiStacks(stack -> {
				final var typedIngredient = getTypedIngredient(stack);
				if (typedIngredient == null)
					return false;
				
				final var set = removedIngredients.getOrDefault(typedIngredient.getType(), null);
				if (set == null)
					return false;
				
				final var ingredient = typedIngredient.getIngredient();
				return ingredient != null && set.contains(typedIngredient.getIngredient());
			});
		}
	}
	
	@Override
	public synchronized void recipesBaked() throws IllegalStateException {
		if (!locked) {
			// registration failed earlier; do not take the whole EMI reload down with it
			LOGGER.error("Ingredients were baked before TMRV finished registering, skipping post-bake cleanup");
			return;
		}
		
		removedIngredients.clear();
		clearIngredientSnapshots();
		
		itemStacks = null;
		fluidStacks = null;
	}
	
}
