package com.seanlb.parafactory.external;

import com.arsmeteorites.arsmeteorites.common.RecipeRegistry.MeteoriteType;
import com.arsmeteorites.arsmeteorites.jei.MeteoritesJeiPlugin;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;
import mezz.jei.api.recipe.IRecipeManager;
import mezz.jei.api.recipe.RecipeType;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

public class ArsMeteoriteJeiIndex {
    public final Map<RecipeKey, MeteoriteType> indexed = new LinkedHashMap<>();
    public Set<RecipeKey> visible = new LinkedHashSet<>();

    public ArsMeteoriteJeiIndex(List<MeteoriteType> initialRecipes) {
        for (MeteoriteType recipe : initialRecipes) {
            RecipeKey key = RecipeKey.of(recipe);
            indexed.put(key, recipe);
            visible.add(key);
        }
    }

    public static Runnable bind(IRecipeManager manager) {
        RecipeType<MeteoriteType> type = MeteoritesJeiPlugin.METEORITES_RECIPE_TYPE;
        ArsMeteoriteJeiIndex index = new ArsMeteoriteJeiIndex(manager.createRecipeLookup(type).get().toList());
        return ArsMeteoriteClientRecipes.subscribe(recipes -> index.replace(recipes,
                obsolete -> manager.hideRecipes(type, obsolete),
                additions -> manager.addRecipes(type, additions),
                returning -> manager.unhideRecipes(type, returning)));
    }

    public void replace(List<MeteoriteType> recipes, Consumer<List<MeteoriteType>> hide,
                 Consumer<List<MeteoriteType>> add, Consumer<List<MeteoriteType>> unhide) {
        Set<RecipeKey> next = new LinkedHashSet<>();
        List<MeteoriteType> newRecipes = new ArrayList<>();
        List<MeteoriteType> returning = new ArrayList<>();
        for (MeteoriteType recipe : recipes) {
            RecipeKey key = RecipeKey.of(recipe);
            if (!next.add(key) || visible.contains(key)) continue;

            MeteoriteType old = indexed.putIfAbsent(key, recipe);
            if (old == null) newRecipes.add(recipe);
            else returning.add(old);
        }

        List<MeteoriteType> obsolete = visible.stream()
                .filter(key -> !next.contains(key))
                .map(indexed::get)
                .toList();
        if (!obsolete.isEmpty()) hide.accept(obsolete);
        if (!newRecipes.isEmpty()) add.accept(newRecipes);
        if (!returning.isEmpty()) unhide.accept(returning);
        visible = next;
    }

    // MeteoriteType is a record whose array members use identity in its own equals method.
    public record RecipeKey(String id, Item input, double source, int model, Item catalyst,
                             List<Block> blocks, List<Integer> weights, int totalWeight, List<Integer> layers) {
        public static RecipeKey of(MeteoriteType recipe) {
            return new RecipeKey(recipe.id(), recipe.input(), recipe.source(), recipe.model(), recipe.consumeitem(),
                    List.of(recipe.meteorites()), Arrays.stream(recipe.weights()).boxed().toList(),
                    recipe.totalWeight(), recipe.layer() == null ? null : Arrays.stream(recipe.layer()).boxed().toList());
        }
    }
}


