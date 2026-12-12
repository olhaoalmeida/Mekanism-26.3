# Notas de port para MC 26.3 / Mekanism 26.3

Descobertas acumuladas (atualizar a cada rodada).

## Minecraft / NeoForge 26.3
- `ResourceLocation` -> `Identifier`; GUI retained-mode (`GuiGraphicsExtractor`); `PoseStack` 2D = `Matrix3x2fStack` (pushMatrix/popMatrix/translate(x,y)).
- Datapacks: receitas, advancements e loot tables mudaram de formato.
- `assets/<ns>/items/<id>.json` é obrigatório para cada item.

## Mekanism 10.8 (26.3)
- Recipes usam displays: `recipe.getInput().display()`, `getOutputDisplay()` (substitui `getRepresentations()` / `getOutputDefinition()`).
- `TileEntityRecipeMachine<RECIPE, CACHE_LOOKUP extends RecipeCacheLookupMonitor<RECIPE>>` tem 2 parâmetros de tipo.
- `ItemBlockTooltip` não é mais genérica.
- `mekanism.api.chemical.attribute.*` removido: `ChemicalAttributeValidator` agora em `mekanism.api.chemical`.
- `QuadTransformation`, `GuiUpArrow/GuiDownArrow` (usar `GuiTexturedElement.upArrow/downArrow`), `HashedItem`, `Action` removidos/substituídos (transações NeoForge, `ItemResource`).
- `Outlines` movido para `mekanism.client.render.outline`; `ComputerConstants` para `mekanism.common.integration.computer`; `ResourceType` para `mekanism.common.resource`.

## Ferramentas
- `scratchpad/fiximports.py` (relocar imports de classes do Mekanism por nome simples único).
- Workflows: build, boot, client (headless), release, moremachine.

## More Machine -> Mekanism 26.3 (plano da camada de receitas)
- `MekanismRecipe<INPUT, BOOK_CATEGORY, BOOK_INFO>` (3 params) + `Recipe.CommonInfo` + `experience`; receitas de 1 item estendem `SingleInputRecipe.ItemInputRecipe<OUTPUT, CAT, INFO>`.
- Cada receita precisa de `display()` (`List<RecipeDisplay>`), `getOutputDisplay()` (`SlotDisplay`), `getOutputDefinition(ContextMap)`.
- `MekanismRecipeType<INPUT, CAT, INFO, RECIPE, CACHE>` (5 params); `register(name, MekanismRecipeBookCategories.X, cacheFactory)`.
- Book categories registradas por `RecipeBookCategoryDeferredRegister` do Mekanism. Atalho para o MM: reutilizar `*BookCategory/*BookInfo` existentes (ex.: Sawing/Crushing) em vez de registrar novos.
- O MM usa um mixin em `MekanismRecipeType` (registra tipos sob o modid do Mekanism): precisa ser revisto para a nova assinatura.
- Tiles: `getRecipe(int)` devolve `RecipeHolder<R>`; `createNewCachedRecipe(recipe, idx, ContextMap)`; novos: `hasItemOutput()`, `getRecipeContainers(int)`, `energyContainer()`; `updateAndProcess(level)`; `*UpgradeData` novo padrão.
- Ordem: receitas -> registros/tipos -> tiles/fábricas -> GUI/JEI -> modelos.

## More Machine port — deltas learned (batch 2)

- **Item+Chemical→Item recipes** (Planting): extend `ItemStackChemicalToObjectRecipe<OUT, InjectingBookCategory, InjectingBookInfo>`; implement `getOutput(TypedInstance<Item>, TypedInstance<Chemical>)`, `getOutputDefinition(ContextMap)`, `getOutputDisplay()`; `display()` → `InjectingRecipeDisplay(itemDisplay, chemicalDisplay, perTick, experience, outputDisplay, craftingStation)`. Serializer groups gain `Recipe.CommonInfo.MAP_CODEC` + `XBookInfo.MAP_CODEC` first (Function8 etc.).
- **Chemical per-tick input**: `InputHelper.getConstantInputHandler` is gone → `getInputHandler(tank, RecipeError.NOT_ENOUGH_SECONDARY_INPUT)`; constant usage is flagged in `calculateOperationsCanSupport(tracker, stack, true, usage)`.
- **Ejector**: `setCanTankEject(tank->…)` → `setCanChemicalTankEject((dataType, tank)->…)`.
- **Tiles**: `recalculateUpgrades(HolderGetter<Upgrade>, Holder<Upgrade>, int)` with `UpgradeIds.SPEED/CHEMICAL/XP_CONTAINMENT` and `UpgradeUtils.getTicks/getOperationsPerTick/getBaseUsage/getGasPerTickMeanMultiplier(upgrades, tile)`; `getRecipe()` returns `RecipeHolder<R>`; `createNewCachedRecipe(recipe, idx, ContextMap)` and end with `setCommonSettings(cached)`; `recipeCacheLookupMonitor.updateAndProcess(level)`; `usedSoFar` is `int` (`getIntOr/putInt`, `used -> usedSoFar = used`).
- **UpgradeData**: `MachineUpgradeData(provider, redstone, control, energyContainer, energySlot, monitor(s), inputSlot(s), outputSlot(s)[, sorting], components, problemPath)`; `data.progress` removed → `cacheLookupMonitors[i].getSavedOperatingTicks(i)` / `monitor.inheritSavedOperatingTicks(...)`. AdvancedMachineUpgradeData takes monitor(s) + `usedSoFar` before chemical tank.
- **Factories**: `CommonWorldTickHandler.flushTagAndRecipeCaches` → `Mekanism.worldTickHandler.flushTagAndRecipeCaches`; `findRecipe` returns `RecipeHolder<RECIPE>`; `updateCachedRecipe(holder, SlotDisplayContext.fromLevel(level))`; `updateAndProcess(SlotDisplayContext.fromLevel(level))`.
- **Block shapes**: `VoxelShape[]` + `VoxelShapeUtils.setShape(shape, arr)` → `Map<Direction, VoxelShape> X = Shapes.rotateHorizontal(shape)` (script: scratchpad `fixshapes.py`, balanced-paren parser).
- `MekanismRecipe<?>` → `MekanismRecipe<?, ?, ?>` (global sed).
- Large* machines (meklm) are copies of Mekanism machines: Electrolytic Separator now extends `TileEntityExponentialMachine<R, RecipeCacheLookupMonitor<R>>` with `ElectroSeparatorEnergyContainer`; `FixedUsageEnergyContainer`/`NBTUtils` no longer exist (use ValueInput/ValueOutput).

## Evolved Mekanism (addons/evolvedmekanism) — lições do port
- Enum extension via mixin (`initEnums()` idempotente, chamado em `static {}` de `EMBlockTypes`/`EMBlocks` e no ctor). `MekanismBlocksMixin.getFactory` deve retornar cedo para tier/tipo vanilla (senão força `EMBlocks.<clinit>` durante o ctor do Mekanism → NPE).
- `neoforge.mods.toml` precisa de `enumExtensions="META-INF/enumextensions.json"` dentro de `[[mods]]` (senão `RecipeBookType.X` não existe).
- Datapack 26.3: `worldgen/configured_feature` → `worldgen/feature` (sem `config`, `state` como string/`{id,Properties}`); trim_material usa `palette_id` (`assets/<ns>/textures/palettes/trim/<ns>_<nome>.png`); advancement `recipe`→`recipes`; ingredientes de item viram string (`"#tag"`/`"id"`), stack ingredients `{count, ingredient}`, químico/fluido `{amount, ingredient}`; saídas não podem ser tag (precisam de `id`); módulos não são mais itens.
- Assets 26.3: todo item precisa de `assets/<ns>/items/<nome>.json`; balde usa `neoforge:fluid_container` como *tipo de modelo de item*; modelo base do bin é `mekanism:block/bin/base` (+`top`).
- **Cuidado com `.gitignore`**: `bin/` ignora qualquer pasta `bin` (modelos, texturas, receitas) — usar `/bin/`.
- Pendente: chemical JSONs, 94 receitas "Incomplete recipe" (tags vazias/químicos), receitas melting/solidifying com saída por tag de outros mods (1440 removidas), módulos extras, datagen/Curios/JEI/EMI, mixins removidos (ver TODO(port)).

## Sincronização com o upstream 26.3 (2026-12-12)
- Core sincronizado com `mekanism/mekanism` branch `26.3` (commit `4d21f25c`, NeoForge 26.3.0.119). Versão do port = **0.1** (baseada no Mekanism 10.8.0); autor "Almeida (port 26.3)" nos 4 `neoforge.mods.toml`.
- Addons Evolved Mekanism e More Machine: versão **0.1**, dependência `mekanism [0.1,)`, NeoForge 26.3.0.119.
- Mudanças de API que os addons precisaram acompanhar: `ItemBlockTooltip` e subclasses removidas (usar `MekanismBlockItem` + `forItemHolder`/containers no registro); `registerDetails` -> `registerMekItem` (componente DETAILS removido); `withEnergyConfig` -> `withEnergyUsage` + `withEnergyStorage`; `AttributeEnergy(usage, ticks)` + `scaleForFactory(tier)` (armazenamento das fábricas mudou: usage x max(ticks,4) x processes); `MachineEnergyContainer` com ctor `(tile, calc, listener)`; `AttributeEnergyStorage.validateBlock` para geradores; GUI: `energyDisplayOf` (IGuiWrapper), `GuiEnergyTab(gui, Function<IGuiWrapper,..>)`, `IBarInfoHandler.getTooltip(IGuiWrapper)`.
- Validado no CI: build do core, compilação dos dois addons e boot do servidor até `Done`. Não testado em jogo. Pendentes conhecidos: armazenamento de energia das fábricas dos addons mudou; itens de bloco de máquinas dos addons (energia/containers em forma de item) conferir em jogo; receita `mekmm:presser/reflector` incompleta; avisos de loot "Unreachable entry" no Evolved.
