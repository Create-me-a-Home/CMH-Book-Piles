package dev.cmh.bookpiles;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.Reader;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.model.loading.v1.PreparableModelLoadingPlugin;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.client.render.block.entity.BlockEntityRendererFactories;
import net.minecraft.item.EnchantedBookItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import net.minecraft.registry.Registries;
import net.minecraft.resource.Resource;
import net.minecraft.resource.ResourceManager;
import net.minecraft.util.Identifier;

/** Per-enchantment looks for enchanted books placed in Supplementaries book piles and in chiseled bookshelves. */
public class CmhBookPiles implements ClientModInitializer {
    public static final String MOD_ID = "cmh_book_piles";
    private static final String DIR = "block/book_pile/";
    private static final Identifier COLORS = new Identifier(MOD_ID, "book_colors.json");
    // Books that are not enchanted books: item id, or item id#CustomModelData, -> book name.
    private static final Identifier ITEMS = new Identifier(MOD_ID, "book_items.json");

    private record Books(Set<Identifier> models, Map<String, int[]> colors, Map<String, String> items) {}

    // Read at each resource reload: assets/cmh_book_piles/models/block/book_pile/<book>.json, book_colors.json and book_items.json.
    private static volatile Books books = new Books(Set.of(), Map.of(), Map.of());

    @Override
    public void onInitializeClient() {
        PreparableModelLoadingPlugin.register(
                (manager, executor) -> CompletableFuture.supplyAsync(() -> load(manager), executor),
                (found, context) -> {
                    books = found;
                    context.addModels(found.models());
                });
        BlockEntityRendererFactories.register(BlockEntityType.CHISELED_BOOKSHELF, ctx -> new ChiseledShelfBooksRenderer());
    }

    private static Books load(ResourceManager manager) {
        Set<Identifier> models = manager.findResources("models/" + DIR.substring(0, DIR.length() - 1), id -> id.getPath().endsWith(".json"))
                .keySet().stream()
                .filter(id -> id.getNamespace().equals(MOD_ID))
                .map(id -> new Identifier(MOD_ID, id.getPath().substring("models/".length(), id.getPath().length() - ".json".length())))
                .collect(Collectors.toUnmodifiableSet());
        Map<String, int[]> colors = new HashMap<>();
        for (Resource resource : manager.getAllResources(COLORS)) {
            try (Reader reader = resource.getReader()) {
                JsonObject json = JsonParser.parseReader(reader).getAsJsonObject();
                for (Map.Entry<String, JsonElement> entry : json.entrySet()) {
                    var pair = entry.getValue().getAsJsonArray();
                    colors.put(entry.getKey(), new int[] {
                            Integer.parseInt(pair.get(0).getAsString().substring(1), 16),
                            Integer.parseInt(pair.get(1).getAsString().substring(1), 16)});
                }
            } catch (Exception e) {
                org.slf4j.LoggerFactory.getLogger(MOD_ID).warn("Ignoring broken {} in {}", COLORS, resource.getResourcePackName(), e);
            }
        }
        Map<String, String> items = new HashMap<>();
        for (Resource resource : manager.getAllResources(ITEMS)) {
            try (Reader reader = resource.getReader()) {
                for (Map.Entry<String, JsonElement> entry : JsonParser.parseReader(reader).getAsJsonObject().entrySet())
                    items.put(entry.getKey(), entry.getValue().getAsString());
            } catch (Exception e) {
                org.slf4j.LoggerFactory.getLogger(MOD_ID).warn("Ignoring broken {} in {}", ITEMS, resource.getResourcePackName(), e);
            }
        }
        return new Books(models, Map.copyOf(colors), Map.copyOf(items));
    }

    /**
     * Book name: the enchantment path (namespace/path for mods), or null for anything else. A book with several enchantments
     * shows its highest one; on a tie the first of the book wins (same rule as the item icon in the pack's KubeJS script).
     */
    private static String bookName(ItemStack stack) {
        if (stack == null || stack.isEmpty()) return null;
        if (!stack.isOf(Items.ENCHANTED_BOOK)) return itemBookName(stack);
        NbtList enchantments = EnchantedBookItem.getEnchantmentNbt(stack);
        Identifier best = null;
        int bestLevel = 0;
        for (int i = 0; i < enchantments.size(); i++) {
            NbtCompound entry = enchantments.getCompound(i);
            Identifier id = Identifier.tryParse(entry.getString("id"));
            if (id == null || !Registries.ENCHANTMENT.containsId(id)) continue;  // the icon skips unknown enchantments too
            int level = entry.getInt("lvl");
            if (best == null || level > bestLevel) {
                best = id;
                bestLevel = level;
            }
        }
        if (best == null) return null;
        return best.getNamespace().equals("minecraft") ? best.getPath() : best.getNamespace() + "/" + best.getPath();
    }

    /** Name of a book that is not an enchanted book, from book_items.json: its CustomModelData entry first, then its item id. */
    private static String itemBookName(ItemStack stack) {
        String item = Registries.ITEM.getId(stack.getItem()).toString();
        NbtCompound nbt = stack.getNbt();
        if (nbt != null && nbt.contains("CustomModelData", NbtElement.NUMBER_TYPE)) {
            String named = books.items().get(item + "#" + nbt.getInt("CustomModelData"));
            if (named != null) return named;
        }
        return books.items().get(item);
    }

    /** Model for this book in a Supplementaries pile, or null to keep Supplementaries' own book. */
    public static Identifier modelFor(ItemStack stack) {
        String name = bookName(stack);
        Identifier model = name == null ? null : Identifier.tryParse(MOD_ID + ":" + DIR + name);
        return model != null && books.models().contains(model) ? model : null;
    }

    /** {cover, accent} RGB for this book on a shelf, or null to keep the vanilla shelf texture. */
    public static int[] colorsFor(ItemStack stack) {
        String name = bookName(stack);
        return name == null ? null : books.colors().get(name);
    }
}
