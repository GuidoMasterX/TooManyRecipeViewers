//? if >=21.1 {
package mezz.jei.common.util;

import mezz.jei.api.gui.builder.ITooltipBuilder;
import mezz.jei.api.ingredients.IIngredientRenderer;
import mezz.jei.api.ingredients.IIngredientType;
import mezz.jei.api.ingredients.ITypedIngredient;
import mezz.jei.api.ingredients.rendering.BatchRenderElement;
import mezz.jei.api.runtime.IIngredientManager;
import mezz.jei.common.Internal;
import mezz.jei.common.gui.JeiGuiColors;
import mezz.jei.common.platform.Services;
import net.minecraft.ChatFormatting;
import net.minecraft.CrashReport;
import net.minecraft.ReportedException;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.TooltipFlag;
import com.mojang.blaze3d.systems.RenderSystem;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * TMRV-owned copy of JEI 19.57's {@code SafeIngredientUtil}. The original is dropped from the
 * vendored JEI stub by the MezzConfig byte-scan filter (its {@code shouldCatchRenderErrors()} helper
 * returns a {@code net.mezzdev.config} value), but {@code DrawableIngredient} calls into it, so every
 * recipe category with an ingredient icon would fail with a {@code ClassNotFoundException}.
 * <p>
 * The only behavioural difference is {@link #shouldCatchRenderErrors()}: TMRV deliberately does not
 * ship MezzConfig's client configs, so this mirrors JEI's own default and rethrows the error.
 */
public final class SafeIngredientUtil {
	private static final Logger LOGGER = LogManager.getLogger();
	
	private static final Set<IIngredientRenderer<?>> CRASHING_INGREDIENT_BATCH_RENDERERS = new HashSet<>();
	private static final Set<Object> CRASHING_INGREDIENT_RENDERERS = new HashSet<>();
	private static final Set<Object> CRASHING_INGREDIENT_TOOLTIPS = new HashSet<>();
	
	private SafeIngredientUtil() {}
	
	public static <T> void getRichTooltip(ITooltipBuilder tooltipBuilder, IIngredientManager ingredientManager, IIngredientRenderer<T> ingredientRenderer, ITypedIngredient<T> ingredient) {
		final var mc = Minecraft.getInstance();
		
		var tooltipFlag = mc != null && mc.options.advancedItemTooltips
			? TooltipFlag.Default.ADVANCED
			: TooltipFlag.Default.NORMAL;
		tooltipFlag = tooltipFlag.asCreative();
		
		getRichTooltip(tooltipBuilder, ingredientManager, ingredientRenderer, ingredient, tooltipFlag);
	}
	
	public static <T> void getRichTooltip(ITooltipBuilder tooltipBuilder, IIngredientManager ingredientManager, IIngredientRenderer<T> ingredientRenderer, ITypedIngredient<T> ingredient, TooltipFlag tooltipFlag) {
		final var ingredientValue = ingredient.getIngredient();
		if (CRASHING_INGREDIENT_TOOLTIPS.contains(ingredientValue)) {
			getTooltipErrorTooltip(tooltipBuilder);
			return;
		}
		
		tooltipFlag = Services.PLATFORM.getInputHelper().getClientTooltipFlag(tooltipFlag);
		
		try {
			tooltipBuilder.setIngredient(ingredient);
			
			final var mc = Minecraft.getInstance();
			final Item.TooltipContext tooltipContext;
			final Player player;
			if (mc != null) {
				tooltipContext = Item.TooltipContext.of(mc.level);
				player = mc.player;
			} else {
				tooltipContext = Item.TooltipContext.EMPTY;
				player = null;
			}
			
			ingredientRenderer.getTooltip(tooltipBuilder, ingredientValue, tooltipContext, player, tooltipFlag);
			
			if (CRASHING_INGREDIENT_RENDERERS.contains(ingredientValue)) {
				getRenderErrorTooltip(tooltipBuilder);
			}
		} catch (RuntimeException | LinkageError e) {
			CRASHING_INGREDIENT_TOOLTIPS.add(ingredientValue);
			ErrorUtil.logIngredientCrash(e, "Caught an error getting an Ingredient's tooltip", ingredientManager, ingredient.getType(), ingredientValue);
			getTooltipErrorTooltip(tooltipBuilder);
		}
	}
	
	public static <T> List<Component> getPlainTooltipForSearch(IIngredientManager ingredientManager, IIngredientRenderer<T> ingredientRenderer, ITypedIngredient<T> ingredient, TooltipFlag tooltipFlag) {
		final var ingredientValue = ingredient.getIngredient();
		if (CRASHING_INGREDIENT_TOOLTIPS.contains(ingredientValue)) {
			return List.of();
		}
		
		try {
			final var mc = Minecraft.getInstance();
			final Item.TooltipContext tooltipContext;
			final Player player;
			if (mc != null) {
				tooltipContext = Item.TooltipContext.of(mc.level);
				player = mc.player;
			} else {
				tooltipContext = Item.TooltipContext.EMPTY;
				player = null;
			}
			
			return ingredientRenderer.getTooltip(ingredientValue, tooltipContext, player, tooltipFlag);
		} catch (RuntimeException | LinkageError e) {
			CRASHING_INGREDIENT_TOOLTIPS.add(ingredientValue);
			ErrorUtil.logIngredientCrash(e, "Caught an error getting an Ingredient's tooltip", ingredientManager, ingredient.getType(), ingredientValue);
			return List.of();
		}
	}
	
	private static void getTooltipErrorTooltip(ITooltipBuilder tooltipBuilder) {
		tooltipBuilder.add(Component.translatable("jei.tooltip.error.crash").withStyle(ChatFormatting.RED));
	}
	
	private static void getRenderErrorTooltip(ITooltipBuilder tooltipBuilder) {
		tooltipBuilder.add(Component.translatable("jei.tooltip.error.render.crash").withStyle(ChatFormatting.RED));
	}
	
	public static <T> void renderBatch(GuiGraphics guiGraphics, IIngredientType<T> ingredientType, IIngredientRenderer<T> ingredientRenderer, List<BatchRenderElement<T>> batchElements) {
		if (CRASHING_INGREDIENT_BATCH_RENDERERS.contains(ingredientRenderer)) {
			for (final var element : batchElements) {
				render(guiGraphics, ingredientRenderer, ingredientType, element);
			}
			return;
		}
		
		try {
			ingredientRenderer.renderBatch(guiGraphics, batchElements);
		} catch (RuntimeException | LinkageError e) {
			CRASHING_INGREDIENT_BATCH_RENDERERS.add(ingredientRenderer);
			LOGGER.error("Caught an error while rendering a batch of Ingredients with ingredient renderer: {}", ingredientRenderer.getClass(), e);
		}
	}
	
	public static <T> void render(GuiGraphics guiGraphics, IIngredientRenderer<T> ingredientRenderer, ITypedIngredient<T> ingredient, int x, int y) {
		render(guiGraphics, ingredientRenderer, ingredient.getType(), ingredient.getIngredient(), x, y);
	}
	
	public static <T> void render(GuiGraphics guiGraphics, IIngredientRenderer<T> ingredientRenderer, IIngredientType<T> ingredientType, BatchRenderElement<T> element) {
		render(guiGraphics, ingredientRenderer, ingredientType, element.ingredient(), element.x(), element.y());
	}
	
	public static <T> void render(GuiGraphics guiGraphics, IIngredientRenderer<T> ingredientRenderer, IIngredientType<T> ingredientType, T ingredient, int x, int y) {
		if (CRASHING_INGREDIENT_RENDERERS.contains(ingredient)) {
			renderError(guiGraphics);
			return;
		}
		
		try {
			ingredientRenderer.render(guiGraphics, ingredient, x, y);
		} catch (RuntimeException | LinkageError e) {
			CRASHING_INGREDIENT_RENDERERS.add(ingredient);
			
			final var runtimeIngredientManager = Internal.getJeiRuntime().getIngredientManager();
			if (shouldCatchRenderErrors()) {
				ErrorUtil.logIngredientCrash(e, "Caught an error rendering an Ingredient", runtimeIngredientManager, ingredientType, ingredient);
				renderError(guiGraphics);
			} else {
				final var report = ErrorUtil.createIngredientCrashReport(e, "Rendering ingredient", runtimeIngredientManager, ingredientType, ingredient);
				throw new ReportedException(report);
			}
		}
	}
	
	// TMRV never installs JEI's client configs (MezzConfig is deliberately not vendored), so this
	// matches JEI's default: an ingredient renderer that throws draws ERR and logs instead of
	// taking the game down.
	private static boolean shouldCatchRenderErrors() {
		return true;
	}
	
	private static void renderError(GuiGraphics guiGraphics) {
		final var font = Minecraft.getInstance().font;
		final var color = JeiGuiColors.getColor(JeiGuiColors.GuiColor.INGREDIENT_RENDER_ERROR_TEXT);
		
		guiGraphics.drawString(font, "ERR", 0, 0, color, false);
		guiGraphics.drawString(font, "OR", 0, 8, color, false);
		RenderSystem.setShaderColor(1F, 1F, 1F, 1F);
	}
}
//?}
