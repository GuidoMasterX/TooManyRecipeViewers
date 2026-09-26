//? if >=21.1 {
package dev.nolij.toomanyrecipeviewers.impl.jei.common.ingredients;

import mezz.jei.api.constants.Tags;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.helpers.IColorHelper;
import mezz.jei.api.ingredients.IIngredientHelper;
import mezz.jei.api.ingredients.IIngredientType;
import mezz.jei.api.ingredients.ITypedIngredient;
import mezz.jei.api.ingredients.subtypes.UidContext;
import mezz.jei.common.platform.Services;
import mezz.jei.common.util.ErrorUtil;
import mezz.jei.common.util.RegistryUtil;
import mezz.jei.common.util.StackHelper;
import mezz.jei.common.util.TagUtil;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;

import java.util.Collection;
import java.util.Optional;
import java.util.stream.Stream;

public class ItemStackHelper implements IIngredientHelper<ItemStack> {

	private final StackHelper stackHelper;
	private final IColorHelper colorHelper;
	private final TagKey<Item> itemHiddenFromRecipeViewers;
	private final TagKey<Block> blockHiddenFromRecipeViewers;

	public ItemStackHelper(StackHelper stackHelper, IColorHelper colorHelper) {
		this.stackHelper = stackHelper;
		this.colorHelper = colorHelper;
		this.itemHiddenFromRecipeViewers = TagKey.create(Registries.ITEM, Tags.HIDDEN_FROM_RECIPE_VIEWERS);
		this.blockHiddenFromRecipeViewers = TagKey.create(Registries.BLOCK, Tags.HIDDEN_FROM_RECIPE_VIEWERS);
	}

	@Override
	public IIngredientType<ItemStack> getIngredientType() {
		return VanillaTypes.ITEM_STACK;
	}

	@Override
	public String getDisplayName(ItemStack ingredient) {
		return ingredient.getHoverName().getString();
	}

	@Override
	public String getUniqueId(ItemStack ingredient, UidContext type) {
		return stackHelper.getUniqueIdentifierForStack(ingredient, type);
	}

	@Override
	public Object getUid(ItemStack ingredient, UidContext type) {
		return stackHelper.getUidForStack(ingredient, type);
	}

	@Override
	public Object getUid(ITypedIngredient<ItemStack> typedIngredient, UidContext type) {
		return stackHelper.getUidForStack(typedIngredient, type);
	}

	@Override
	public Object getGroupingUid(ITypedIngredient<ItemStack> typedIngredient) {
		return typedIngredient.getBaseIngredient(VanillaTypes.ITEM_STACK);
	}

	@Override
	public Object getGroupingUid(ItemStack ingredient) {
		return ingredient.getItem();
	}

	@Override
	public boolean hasSubtypes(ItemStack ingredient) {
		return stackHelper.hasSubtypes(ingredient);
	}

	@Override
	public String getWildcardId(ItemStack ingredient) {
		return StackHelper.getRegistryNameForStack(ingredient);
	}

	@Override
	public String getDisplayModId(ItemStack ingredient) {
		return Services.PLATFORM.getItemStackHelper().getCreatorModId(ingredient).or(() -> getNamespace(ingredient)).orElseThrow();
	}

	private Optional<String> getNamespace(ItemStack ingredient) {
		return Optional.ofNullable(RegistryUtil.getRegistry(Registries.ITEM).getKey(ingredient.getItem()))
			.map(ResourceLocation::getNamespace);
	}

	@Override
	public long getAmount(ItemStack ingredient) {
		return ingredient.getCount();
	}

	@Override
	public ItemStack copyWithAmount(ItemStack ingredient, long amount) {
		final ItemStack copy = ingredient.copy();
		copy.setCount(Math.toIntExact(amount));
		return copy;
	}

	@Override
	public Iterable<Integer> getColors(ItemStack ingredient) {
		return colorHelper.getColors(ingredient, 2);
	}

	@Override
	public ResourceLocation getResourceLocation(ItemStack ingredient) {
		final ResourceLocation id = RegistryUtil.getRegistry(Registries.ITEM).getKey(ingredient.getItem());
		if (id == null) {
			throw new IllegalStateException("Can't get the ResourceLocation of an unregistered ItemStack: " + getErrorInfo(ingredient));
		}
		return id;
	}

	@Override
	public ItemStack getCheatItemStack(ItemStack ingredient) {
		return ingredient;
	}

	@Override
	public ItemStack copyIngredient(ItemStack ingredient) {
		return ingredient.copy();
	}

	@Override
	public ItemStack normalizeIngredient(ItemStack ingredient) {
		if (ingredient.getCount() == 1) {
			return ingredient;
		}
		return ingredient.copyWithCount(1);
	}

	@Override
	public boolean isValidIngredient(ItemStack ingredient) {
		return !ingredient.isEmpty();
	}

	@Override
	public boolean isIngredientOnServer(ItemStack ingredient) {
		return RegistryUtil.getRegistry(Registries.ITEM).getKey(ingredient.getItem()) != null;
	}

	// ponytail: JEI gates block tags behind its client config, which TMRV cannot read
	// (MezzConfig is not on the classpath). Block tags are always included, matching the
	// upstream default.
	@Override
	public Stream<ResourceLocation> getTagStream(ItemStack ingredient) {
		final Stream<ResourceLocation> itemTags = ingredient.getTags().map(TagKey::location);
		if (!(ingredient.getItem() instanceof BlockItem blockItem)) {
			return itemTags;
		}
		return Stream.concat(itemTags, blockItem.getBlock().defaultBlockState().getTags().map(TagKey::location));
	}
	
	@Override
	public boolean isHiddenFromRecipeViewersByTags(ItemStack ingredient) {
		return isHiddenFromRecipeViewersByTags(ingredient.getItemHolder());
	}
	
	@Override
	public boolean isHiddenFromRecipeViewersByTags(ITypedIngredient<ItemStack> typedIngredient) {
		final Item item = typedIngredient.getBaseIngredient(VanillaTypes.ITEM_STACK);
		return isHiddenFromRecipeViewersByTags(item.builtInRegistryHolder());
	}
	
	private boolean isHiddenFromRecipeViewersByTags(Holder<Item> itemHolder) {
		if (itemHolder.is(itemHiddenFromRecipeViewers)) {
			return true;
		}
		if (!(itemHolder.value() instanceof BlockItem blockItem)) {
			return false;
		}
		return blockItem.getBlock().builtInRegistryHolder().is(blockHiddenFromRecipeViewers);
	}
	
	@Override
	@SuppressWarnings({"unchecked", "rawtypes"})
	public Optional<TagKey<?>> getTagKeyEquivalent(Collection<ItemStack> ingredients) {
		// raw registry on purpose: JEI infers VALUE from the key function, matching its own helper
		final Registry itemRegistry = RegistryUtil.getRegistry(Registries.ITEM);
		return TagUtil.getTagEquivalent(
			ingredients,
			stack -> itemRegistry.getKey(stack.getItem()),
			itemRegistry::getTags
		);
	}
	
	@Override
	public String getErrorInfo(ItemStack ingredient) {
		return ErrorUtil.getItemStackInfo(ingredient);
	}
}
//?}
