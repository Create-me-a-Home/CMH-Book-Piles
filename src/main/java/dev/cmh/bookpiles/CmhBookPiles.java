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
import net.minecraft.nbt.NbtList;
import net.minecraft.resource.Resource;
import net.minecraft.resource.ResourceManager;
import net.minecraft.util.Identifier;

/** Per-enchantment looks for enchanted books placed in Supplementaries book piles and in chiseled bookshelves. */
public class CmhBookPiles implements ClientModInitializer {
    public static final String MOD_ID = "cmh_book_piles";
    private static final String DIR = "block/book_pile/";
    private static final Identifier COLORS = new Identifier(MOD_ID, "book_colors.json");

    private record Books(Set<Identifier> models, Map<String, int[]> colors) {}

    // Read at each resource reload: assets/cmh_book_piles/models/block/book_pile/<book>.json and book_colors.json.
    private static volatile Books books = new Books(Set.of(), Map.of());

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
        return new Books(models, Map.copyOf(colors));
    }

    /** Book name: the enchantment path (namespace/path for mods), "multiple", or null for anything else. */
    private static String bookName(ItemStack stack) {
        if (stack == null || !stack.isOf(Items.ENCHANTED_BOOK)) return null;
        NbtList enchantments = EnchantedBookItem.getEnchantmentNbt(stack);
        if (enchantments.size() > 1) return "multiple";
        if (enchantments.isEmpty()) return null;
        Identifier id = Identifier.tryParse(enchantments.getCompound(0).getString("id"));
        if (id == null) return null;
        return id.getNamespace().equals("minecraft") ? id.getPath() : id.getNamespace() + "/" + id.getPath();
    }

    /** Model for this book in a Supplementaries pile, or null to keep Supplementaries' own enchanted book. */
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
