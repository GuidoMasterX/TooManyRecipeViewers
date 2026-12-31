package dev.nolij.toomanyrecipeviewers.impl.jei.api.gui.ingredient;

import dev.emi.emi.api.widget.SlotWidget;
import dev.nolij.toomanyrecipeviewers.impl.jei.api.gui.builder.TMRVIngredientCollector;
import dev.nolij.toomanyrecipeviewers.impl.jei.api.gui.drawable.OffsetDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotRichTooltipCallback;
import net.minecraft.client.gui.GuiGraphics;
import org.jetbrains.annotations.Nullable;

import java.util.List;

@SuppressWarnings("UnusedReturnValue")
public interface ITMRVSlotWidget {
	
	TMRVSlotState getState();
	
	void render(GuiGraphics draw, int mouseX, int mouseY, float delta);
	
	default void setName(@Nullable String name) {
		getState().setName(name);
	}
	
	default void setBackground(@Nullable OffsetDrawable background) {
		getState().setBackground(background);
	}
	
	default void setOverlay(@Nullable OffsetDrawable overlay) {
		getState().setOverlay(overlay);
	}
	
	default void addTooltipCallbacks(List<IRecipeSlotRichTooltipCallback> tooltipCallbacks) {
		getState().addTooltipCallbacks(tooltipCallbacks);
	}
	
	default void setPosition(int x, int y) {
		getState().setPosition(x, y);
	}
	
	default void setVisible(boolean visible) {
		getState().setVisible(visible);
	}
	
	default TMRVIngredientCollector getIngredientCollector() {
		return getState().collector();
	}
	
	SlotWidget drawBack(boolean drawBack);
	
	SlotWidget large(boolean large);
	
}
