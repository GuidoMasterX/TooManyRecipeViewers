# Changelog

## 0.9.7 — audit fixes

Full-repo audit pass: robustness, data safety, tests, build pinning and small clean-ups.

### Fixed

- **A throwing recipe-manager plugin no longer blanks the recipe book.** `IRecipeManagerPlugin.getRecipes` and the crafting/smithing extension lookups now run inside per-plugin try/catch blocks; one broken plugin is logged and skipped instead of aborting TMRV's registration (which skipped `registerRecipes`, the GUI handlers and the runtime for every mod).
- **An unreadable bookmark file is kept, not overwritten.** When `config/tmrv_bookmarks.json` cannot be read, TMRV copies it to `tmrv_bookmarks.json.bak` before writing a fresh file; if that copy fails, saving is blocked for the session. A failed write now also deletes the `.tmp` file.
- **Plugin config file handling is safe.** `tmrv_plugins.json5` is read with a closed reader and written via a temp file + atomic move; the file is only written when it does not exist (previously every reload rewrote it).
- **`getDisplayedIngredient()` returns the ingredient EMI is actually cycling to** (once-per-second cycle for a cycling slot; a tag or single-stack slot reports its first stack), not always the first alternative; `getDisplayedIngredients()` still lists every candidate.
- **`ScrollGridWidget.getSlotUnderMouse()` works** (was a `TODO` returning empty), and `setSlots()` that grows past the visible rows now adds a scroll bar instead of leaving the extra rows unreachable.
- **Bookmarks whose ingredient codec is missing or fails to encode are skipped** instead of being saved as entries that always fail to load.
- **Tooltip lines given as plain `FormattedText` keep their style** instead of being flattened to an unstyled literal.
- **Ingredient list snapshots stay cached after the bake** (`getAllIngredients(ITEM_STACK/fluid)` no longer rebuilds the full list on every call).
- **Catalyst groups are read from a snapshot** under their lock; **TMRV's EMI hooks null-check the runtime** after a disconnect instead of throwing.
- **`TMRVRecipe.id` is private and final.**

### Performance

- **Default ingredient comparisons are registered once per base ingredient** instead of once per stack/variant.

### Changed

- Duplicated slot widget plumbing (`setName`, `setOverlay`, position, slot name, tag key, displayed ingredients, …) moved into default methods on `ITMRVSlotWidget` / `ITMRVRecipeSlotDrawable`.
- Dead code removed: `JEIConfigValue`, the unused `MinecraftDelegatedJEIKeyMapping`, `TMRVBookmarkManager.getBookmarks()`, `TMRVCycleButtonWidget.cycle()` and `FormattedTextConsumer`.

### Build & tests

- **First unit tests**: JUnit 5 tests for plugin-config parsing/round-trip, recipe-transfer slot-index bounds, tooltip style conversion, category sorting and scroll bar clicks run as part of `build`.
- **Pinned toolchain**: unimined is pinned to the 1.3.15 release (was `1.3.16-SNAPSHOT`), `mavenLocal()` was removed from plugin resolution, and every GitHub Actions workflow now pins actions by commit SHA.

---

## 0.9.6 — JEI 19.76, log cleanup and memory savings

The bundled JEI API moves to **19.76.1.484** (from 19.70.0.469) and the TMRV-attributable errors and warnings from the 2026-12-29 Craftoria Perfected log are gone.

### Fixed

- **Ingredient info pages work again.** `addIngredientInfo` / `addItemStackInfo` threw `IllegalStateException` and aborted 13 plugins' `registerRecipes`, because nothing registered a JEI category for `RecipeTypes.INFORMATION` (real JEI does it in its internal plugin, which TMRV cannot bundle). TMRV now registers `IngredientInfoRecipeCategory` after the plugin categories.
- **Sophisticated Storage's duplicate crafting extension error is gone.** `getCraftingCategory()` and friends returned a new wrapper per plugin, so sophisticatedcore's identity guard never matched and JEI's `CraftingExtensionHelper` rejected the second `SpecShapedRecipe` extension. TMRV now hands every plugin one shared category object and attributes extensions to the calling plugin when they are added.
- **The 50 "JEI category with ID … already exists in EMI!" warnings are one debug line** (ids listed at lock time); the dedupe behaviour is unchanged.
- **"Registered 0 recipe(s) from Recipe Manager Plugin" is a debug message**, not an error — focus-only plugins legitimately return nothing there.
- **TMRV's own mixins no longer log "target was not found".** A small mixin config plugin applies `MekanismJEIMixin` only when Mekanism is installed, and `ExtendableRecipeCategoryHelperMixin` only when that JEI class exists (1.20.1).
- **A recipe type with no category now says so** in the exception (`No JEI category registered for recipe type …`).
- **TMRV owns its category registration set**: EMI categories already in EMI's registry are no longer appended a second time (including `emi:info`).

### JEI 19.76 support

- Implemented the new abstract API: `IJeiRuntime.getGuiRuntime()`, `IRuntimeRegistration.setGuiRuntime(...)`, `IIngredientManager.getIngredientDecorators(...)` and `IGuiHandlerRegistration.addIngredientDecorator(...)`.
- TMRV ships its own `GuiHandlerRegistration`: JEI 19.76's version now requires JEI's concrete `IngredientManager`, which TMRV does not instantiate.
- Ingredient decorators (`addIngredientDecorator`) are stored and returned by `IIngredientManager.getIngredientDecorators(...)`, but not drawn yet; a plugin-supplied `IJeiGuiRuntime` (`IRuntimeRegistration.setGuiRuntime`) is ignored — TMRV keeps its own overlay implementations.

### Performance

- **The ingredient UID lookup is built lazily** on the first uid query instead of for every stack at startup (less start-up work, several MB less session heap).
- **Ingredient lists handed to plugins are cached immutable snapshots** (`getAllTypedIngredients`, `getAllIngredients`, `getRegisteredIngredientTypes`) instead of being copied on every call.
- **Recipe original ids are memoised** — `getRegistryName` was called two to three times per recipe.
- **`RecipeLayoutBuilder.extractEMIRecipeData()` walks the slots once** instead of three stream passes.
- **`category()` and the category registry mutations are thread-safe** (`REGISTRATION_LOCK`), so `registerCategories` can be switched to ASYNC via `defaultPhaseOverrides` in `config/tmrv_plugins.json5`; the default stays `SYNC_EMI`.

### Changed

- Custom-ingredient UID lookups now consistently store the raw ingredient (what both lookup methods cast to); previously EmiStackList-seeded custom types held the typed wrapper.

---

## 0.9.5 — release polish

Final pass on the 0.9.4 fixes. The artifact is now published as `toomanyrecipeviewers-0.9.5+mc.21.1.jar`.

### Fixed

- **EMI no longer fails its reload with a critical error.** JEI 19.70's `VanillaPlugin.registerCategories` constructs `CookingExtensionHelper`, which was missing from the bundled JEI classes. The resulting `NoClassDefFoundError` aborted the vanilla categories and, in turn, TMRV's registration. The class is now bundled, and a failed TMRV registration no longer throws from the post-bake hooks — it logs and lets the EMI reload finish.
- **Search storage registration no longer cuts a plugin off.** `IRuntimeRegistration.getSearchStorageFactory()` and `getSearchStorageBuilderFactory()` threw `UnsupportedOperationException`, which aborted the rest of that plugin's `registerRuntime`. They now return no-op implementations. TMRV searches through EMI, so the storage is never consulted either way.
- **Broken recipes stay out of lookups.** `createRecipeLookup(...).get()` reads TMRV's own registry, which also holds recipes whose conversion threw. Those are now excluded, so a plugin cannot receive a recipe that will throw again inside its own code.
- **Multi-output crafting recipes render.** The input widget used `slot <= inputs.size()`, so the ninth slot of a recipe with fewer than nine inputs threw `IndexOutOfBoundsException` and EMI replaced the recipe with its error panel.
- **Extended crafting and smithing recipes are no longer duplicated.** Recipes with a plugin extension now replace the original EMI entry instead of being listed next to it.
- **Keyboard input reaches recipe widgets.** Key events used screen coordinates instead of recipe-local ones, so key handlers almost never matched.
- **Ingredient tooltips win over the recipe tooltip.** The root recipe widget is drawn before the slots, so its tooltip used to hide the item tooltip under the cursor.
- **Plugin widget tooltips are only queried under the cursor** on 1.21.1, like JEI does (JEI 15.49 has no bounds accessor for them).
- **Category icons are resolved once** instead of re-querying the plugin every frame.
- **Ingredient lists handed to plugins are copies** (items, fluids and typed lists), so a concurrent registration cannot corrupt them mid-iteration.
- **All aliases are returned**, not just the first one per ingredient.
- **Custom ingredient amounts are preserved**, including through `copy()`.
- **Bookmark entries are loaded independently**; one unreadable entry no longer drops the rest of the file.
- **Text widgets show their configured tooltips.**
- **Smithing extension inputs and outputs are cached** instead of re-invoking the plugin on every query.
- **The packaged `pack.mcmeta` uses format 15 on 1.20.1** instead of 6; 1.21.1 keeps JEI's format 34.
- **Recipe input widget bounds** use the same 5-pixel slot expansion as EMI.
- **`config/jei/blacklist.json` can be saved.** `mezz.jei.common.util.PathUtil` was missing from the bundled JEI classes, so hiding or showing an ingredient through the config file threw `NoClassDefFoundError`.
- **A broken `@JeiPlugin` no longer crashes the game at startup.** Class resolution and `onConfigManagerAvailable` are guarded like the rest of plugin construction; the plugin is skipped instead.
- **A `SYNC_MAIN` phase entered from the main thread no longer deadlocks.** It runs inline when the caller is already the client thread.
- **Plugin teardown sees the runtime it is tearing down.** `onRuntimeUnavailable` is dispatched before `Internal` is cleared.
- **A registration failure no longer kills the EMI reload.** If TMRV did not reach `lockRegistration`, the post-bake hook logs and returns instead of throwing three times.
- **A bad config file is no longer overwritten.** If `tmrv_plugins.json5` exists but cannot be read, TMRV keeps it instead of replacing it with defaults.
- **Fluid slots default to one bucket.** `addFluidStack(Fluid)` used 1 mB instead of `fluidHelper.bucketVolume()`.
- **Empty optional ingredients are skipped** instead of becoming red error stacks.
- **Custom cooking recipes no longer throw `ClassCastException`**; the converters accept any `AbstractCookingRecipe`.
- **Ingredient render errors follow JEI's default**: the error is logged and `ERR` is drawn instead of taking the game down.
- **Bookmark writes fall back when the filesystem refuses an atomic move** instead of silently skipping the save.

### Build

- **Release workflows run the jar audit** (`release`, `release_dev`, `release_pre`, `release_rc`), not just push and pull-request builds.

---

## 0.9.4 — lookup, transfer and persistence fixes

A stability and compatibility pass over the JEI 19.70 layer. No API was added or removed.

### Fixed

- **Recipe lookups without a focus now return recipes.** `createRecipeLookup(type).get()` used to return an empty stream unless the caller also called `limitFocus`, because the lookup walked the focus list. It now reads TMRV's own recipe registry, so it also works during plugin registration — when EMI's recipe manager is still empty. Plugins that enumerate recipes (recipe trees, guide books, "uses" lists) see their data again.
- **`includeHidden()` is honoured for recipes and categories.** The flag was accepted and ignored for two of the three lookups, while the catalyst lookup obeyed it. Hidden recipes and categories are now filtered consistently, and the hidden sets are kept after the bake so the filtering still works later.
- **Bookmarks survive a crash.** The bookmark file is written to a temporary file and then moved into place, instead of truncating the real file first. A crash mid-save can no longer erase every bookmark.
- **Bookmark reads and writes are thread safe.** `contains`, `add` and `remove` are synchronized, so a plugin thread and the client cannot corrupt the bookmark set.
- **Recipe transfer cannot crash on a bad slot number.** Slot and transfer-operation indices coming from a transfer packet are range-checked against the open menu; an out-of-range index is logged and the transfer is dropped instead of throwing.
- **Deprecated slot methods no longer throw.** `IRecipeSlotDrawable.getTooltip`, `addTooltipCallback`, `draw`, `drawHoverOverlays`, `drawTooltip` and `drawHighlight` returned `UnsupportedOperationException` on TMRV's slots. They are now safe no-ops (or empty values), so addons still on the older API keep working.
- **Adding an ingredient alias late no longer throws into plugin code.** It logs and ignores the request, like the other late registration methods.
- **The EMI transfer hook is null-safe.** It no longer dereferences a cleared runtime during a reload, and it is cleared on teardown.
- **Missing `blacklist.json` world access no longer aborts registration.** If the blacklist file exists but no world is loaded, TMRV falls back to the in-memory serializer instead of throwing and dropping every JEI plugin.
- **Cheat key mappings point at the right action.** The cursor-cheat getters no longer report the inventory-cheat bind as pressed.

### Changed

- **Recipe inputs and outputs stay cached after a bake.** Previously they were cleared and rebuilt on first use, which ran a plugin's `setRecipe` again on whichever thread opened the recipe page — usually the render thread. The per-recipe post-bake listener is gone with it.
- **Dispatch phase names are explicit.** The phase used to be read from a stack trace, so a refactor could silently stop a `tmrv_plugins.json5` override from matching.
- **Slot and tank widgets share their state.** `TMRVSlotWidget` and `TMRVTankWidget` had near-identical copies of position, visibility, bounds, collector and tooltip bookkeeping; both now use `TMRVSlotState` and can no longer drift apart.
- **Vanilla recipe conversion lives in `RecipeConversions`.** The info, cooking, stonecutting, anvil, brewing, fuel and composting converters moved out of `RecipeManager`. Crafting and smithing stay there because they consult plugin extensions.
- **Unsupported API calls are logged at debug level** instead of failing silently: focus links, slot hover padding and scroll bar visibility.

### Build

- **The audit now checks every JEI type a mixin names.** A JEI update that moves a method turns into a build failure instead of a startup crash.
- **CI runs `tools/audit_jar.ps1`** on the built jar for every push and pull request.

---

## 0.9.3 — JEI 19.70 support

Updated the bundled JEI plugin API from **19.57.0.449** to **19.70.0.469** (NeoForge 1.21.1). Every new abstract API member is implemented, so plugins compiled against 19.70 load and run instead of failing with `AbstractMethodError`.

### Added

- **Recipe buttons** — `IRecipeExtrasBuilder.addButton(...)` and `addCycleButton(...)` now return real widget objects. They render nothing by design: EMI does not route clicks to recipe widgets, so interactive recipe buttons cannot be supported without patching EMI's screen.
- **Cooking category extensions** — `getSmeltingCategory()`, `getBlastingCategory()`, `getSmokingCategory()` and `getCampfireCookingCategory()` are implemented, so plugins can register extensions without crashing.
- **Runtime ingredient refresh** — `IIngredientManager.refreshIngredientsAtRuntime(...)` is implemented (see *Known limitations*).
- **Recipe ingredient roles** — `IRecipeManager.getRecipeIngredients(category, recipe, roles)` in addition to the existing two-argument form.
- **Focus links and hover padding** — `IRecipeLayoutBuilder.createFocusLink(Collection)` and `IRecipeSlotBuilder.setHoverPadding(...)`.
- **Scroll grid updates** — `IScrollGridWidget.setSlots(...)` and `setScrollbarVisibility(...)`; the scroll bar range now follows the slot count instead of going stale.
- **New key mappings** — the six key bindings added in 19.70 (transfer GUI, max transfer, cheat-to-inventory, tab key, hide-when-not-searching) plus `isActiveAndMatchesAllowingExtraModifiers`.

### Changed

- **Input handling** migrated from JEI's removed `InputType` (`SIMULATE`/`EXECUTE`/`IMMEDIATE`) to the new `InputPhase` (`PRESS`/`RELEASE`). Mouse clicks and key presses are translated through `UserInput.fromVanilla`.
- **Scroll boxes** no longer extend JEI's `AbstractScrollWidget`. The class is dropped by the vendoring filter and pulls in a new interaction package, so `TMRVScrollBoxWidget` implements `IScrollBoxWidget` directly. Scissor clipping is now applied in local coordinates, matching the pose translation the caller already performs.
- **Recipe transfer handler helper** now passes the ingredient manager, as required by the new constructor.
- **Ingredient supplier** gained the roles overload from 19.70's `IngredientSupplierHelper`.
- **Mod description** now states JEI 19.70.

### Fixed

- **Bookmark overlay state** now reports `overlayEnabled && bookmarkEnabled`, matching JEI instead of ignoring the global overlay toggle.
- **Scroll grid slot replacement** validates the new slots before clearing the old list, so a bad slot list can no longer leave the widget half-empty; growing a non-scrolling grid past the visible rows now warns instead of silently hiding rows.

### Internal

- Two JEI classes are now supplied by TMRV because the vendoring filter removes JEI's copies (they reference the excluded config library): `mezz.jei.common.Internal` and `mezz.jei.common.config.ClientToggleState`. Both are dependency-free reimplementations with the same behaviour.
- The JEI API vendoring list includes `NavigationVisibility` at its new 19.70 package.
- The release audit (`tools/audit_jar.ps1`) gained `RecipeCategorySortingConfig$Snapshot` to its reviewed allowlist and still reports **zero** config-library references in the shipped jar.

### Known limitations

- **Cooking extensions are registered but not applied.** TMRV converts vanilla cooking recipes straight to EMI recipes, so an extension's slot layout, cooking time, experience and `isHandled` cannot take effect. A warning names the class and plugin once per registration.
- **`refreshIngredientsAtRuntime` is a no-op** with a warning: EMI bakes its stack list during a reload, so refreshed ingredient data is ignored until the next reload.
- **Recipe buttons are inert** (see *Added*).
- Double input dispatch on mouse click is unchanged from previous releases: the plugin's category `handleInput` runs for both the press and the release phase.

---

## 0.9.2 — Correctness, performance and parity

### Added

- **Bookmarks** now work: `IBookmarkManager` is wired through the runtime and persisted to `config/tmrv_bookmarks.json`. Bookmarks are keyed by the converted EMI ingredient, so they survive reloads and match by ingredient identity rather than object identity.
- **`getRegisteringPluginUid`** is reported, letting plugins attribute ingredients to the mod that registered them.
- **Block-tag parity**: item stack helpers now answer tag queries for both item and block tags, and slots report a tag key when exactly one ingredient is displayed.

### Changed

- **Recipe layout snapshots** are memoised in a volatile record and rebuilt at most once per bake, instead of rebuilding the whole layout on every lookup.
- **Widgets** cache their EMI ingredient and bounds; the category background is fetched once per widget build rather than per frame.
- **Registration** is serialised around the EMI registry and catalyst groups; placeholder error ingredients are no longer registered as real workstations.
- **Config reloads** no longer re-read `tmrv_plugins.json5` on every plugin query — only when the file changes.

### Fixed

- `isJeiOnServer()` returns the real server flag instead of a hardcoded `true`.
- `IRecipeCategory.onDisplayedIngredientsUpdate` is invoked, so plugins that rewrite slots render fresh ingredients.
- Runtime ingredient additions register the validated collection, missing ingredient UIDs no longer throw, and the alias lookup is invalidated when aliases change.
- `ClassNotFoundException: mezz.jei.common.util.SafeIngredientUtil` when a recipe category draws an ingredient icon (for example Dungeon's Delight).
- Invalid mixin configuration that prevented the game from starting.

---

## 0.9.1 — JEI 19.57 and stability

- Bundled JEI plugin API 19.57.0.449.
- Fixed a crash caused by a mixin targeting a method removed in 19.57.
- Fixed the subtype comparison running before the JEI runtime existed, which flooded the log and slowed reloads.
- Added ingredient, stack and alias caches; plugin dispatch pools are shut down on runtime teardown.

---

## 0.9.0 and earlier

- Initial public releases: JEI plugin compatibility layered on EMI, with asynchronous plugin registration.
