# Findings

## Issue #95 root cause (confirmed via screenshot)
- Error screen: "Mod data_energistics only supports jei 19.44.0.401 or above. Currently, jei is 19.39.0.368" (+ mekmm 1.3.3 vs 14.0).
- NeoForge dependency version check. TMRV's `src/main/resources/META-INF/neoforge.mods.toml` declares a SECOND `[[mods]]` entry: `modId = "jei"`, `version = "${jei_version}"`, displayName "TMRV JEI Stub", description "Provides JEI for mods that require JEI".
- So `jei` mod version reported to other mods = `jei_version` from `versions/21.1-neoforge/gradle.properties`.
- Released TMRV 0.9.1-dev.2 was built with jei_version=19.39.0.368 → fails addon ranges `[19.44.0.401,)`.
- Fix: bump jei_version; rebuild vendored jei-api subset; extend impl for API changes between versions.

## Versions
- JEI maven (maven.blamejared.com, jei-1.21.1-neoforge): latest = **19.51.0.417** (lastUpdated 2026-08-30). Local master pin: 19.44.0.403.
- Version history: 19.44.0.403 → 19.44.0.405/406/413 → 19.50.0.414 → 19.51.0.416/417.
- LexForge 1.20.1 variant already pins 15.49.0.191 (up to date). User wants NeoForge 1.21.1 focus.
- EMI: emi-neoforge 1.1.24+1.21.1, range `[1.1.20,)`.

## Repo architecture
- Stonecutter multi-version (0.9.4): versions/21.1-neoforge (java 21, NeoForge 238? mod_loader_version=238) and versions/20.1-lexforge (java 17).
- TMRV = compat layer: runs JEI plugins (via @JeiPlugin scan) on EMI. `JEIPluginManager` dispatches plugin phases (SYNC_EMI/SYNC_MAIN/ASYNC/SKIP via TMRVPluginConfig) on a ForkJoinPool.
- `jei-api` subproject: shadowJar extracts a curated subset of REAL JEI classes (mezz/jei/api/** + internal support classes) from `mezz.jei:jei-1.21.1-neoforge:<jei_version>` into a stub mod (modId "jei_api", @Mod JEIAPIStub) that plugins compile against. Include list lives in jei-api/build.gradle.kts (~150 patterns). Excluded: mezz/jei/gui/plugins/**, package-info.*.
- TMRV impl: `src/main/java/dev/nolij/toomanyrecipeviewers/impl/jei/**` implements JEI API interfaces itself; `impl/jei/forge/JustEnoughItems.java` is integration entry.
- Plugins loaded via ModList scan data for @JeiPlugin; JemiPlugin (EMI's) removed from list; VanillaPlugin + JeiInternalPlugin from vendored jei-api classes.

## Where the error string comes from
- NOT in JEI 19.51.0.417 jar (grepped classes: no "not sufficient"/"requires JEI"), NOT in TMRV source. The issue title paraphrases; actual screenshot = NeoForge dependency check as above.

## API diff review 19.44.0.403 -> 19.51.0.417 (applied)
- New API classes: IDrawableWidget, IRecipeWidgetBuilder, IRecipeWidgetTooltipCallback (gui/widgets)
- IPlaceable: 6-arg setPosition now ABSTRACT; formula from JEI PlaceableUtil: x + hAlign.getXPos(width, getWidth()), y + vAlign.getYPos(height, getHeight())
- ITypedIngredient: new abstract normalize(IIngredientHelper) = helper.normalizeIngredient + isValidIngredient check (null if invalid)
- IRecipeExtrasBuilder: +addDrawableWidget, +addTooltipArea, +addRecipeArrowWidget, +addRecipePlusSignWidget, +addAnimatedRecipeArrowWidget, +addAnimatedRecipeFlameWidget (all return IDrawableWidget)
- ITextWidget now extends IRecipeWidgetBuilder (needs setTooltip x4); delegate mezz.jei.common.gui.elements.TextWidget has them
- IScrollGridWidget: +covariant setPosition x2, +getSlotUnderMouse (TMRV already had latter)
- Consumer-only changes (TMRV does not implement): IRecipeSlotView, IGuiHelper, IIngredientRenderer, IRecipeTransferError, IVanillaRecipeFactory, IIngredientVisibility, IRecipeSlotBuilder additions beyond setPosition
- jei-api include list: added mezz/jei/common/util/PlaceableUtil.class (needed by AbstractRecipeWidgetBuilder.setPosition 6-arg)

## Edits made
- versions/21.1-neoforge/gradle.properties: jei_version 19.44.0.403 -> 19.51.0.417
- TextWidget: +6-arg setPosition (forwards to delegate), +setTooltip x4 (forwards to delegate)
- ScrollBarWidget/DrawableWidget/DeferredPlaceableWidget/ScrollGridWidget/RecipeSlotBuilder: +6-arg setPosition
- TMRVStackMixin: normalize via TMRVStack.create (shadowed renderer field); null on invalid, this if unchanged
- ItemEmiStackMixin: normalize -> ItemEmiStack.of(helper.normalizeIngredient(...)); FluidEmiStackMixin: FluidEmiStack.of(fluid, patch, amount)
- NEW impl/widget/JeiDrawableWidget.java: extends EMI Widget, implements IDrawableWidget; drawable / static texture / animated fill (arrow horizontal, flame vertical) / invisible tooltip-area modes; setTooltip x4; tooltip via JemiTooltipBuilder
- TMRVRecipeWidget: implemented 6 new IRecipeExtrasBuilder methods using JeiDrawableWidget
