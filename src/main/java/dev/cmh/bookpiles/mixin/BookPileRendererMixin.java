package dev.cmh.bookpiles.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.cmh.bookpiles.CmhBookPiles;
import java.util.function.Function;
import net.mehvahdjukaar.supplementaries.client.renderers.tiles.BookPileBlockTileRenderer;
import net.mehvahdjukaar.supplementaries.common.block.placeable_book.BookType;
import net.mehvahdjukaar.supplementaries.common.block.tiles.BookPileBlockTile;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Both the block entity renderer and the baked book pile model (chunk builder threads) draw each book
 * through renderBook, so the book being drawn is kept per thread until its model path is read.
 * Runtime (intermediary) names: Supplementaries is not in the mappings, so this mixin is not remapped.
 */
@Mixin(value = BookPileBlockTileRenderer.class, remap = false)
abstract class BookPileRendererMixin {
    @Unique
    private static final ThreadLocal<BookPileBlockTile.VisualBook> CMH$BOOK = new ThreadLocal<>();

    @Inject(method = "renderBook(Lnet/minecraft/class_4587;Ljava/util/function/Function;IILnet/mehvahdjukaar/supplementaries/common/block/tiles/BookPileBlockTile$VisualBook;FF)V",
            at = @At("HEAD"))
    private static void cmh$rememberBook(MatrixStack matrices, Function<BookPileBlockTile.VisualBook, VertexConsumer> buffers,
                                         int light, int overlay, BookPileBlockTile.VisualBook book, float xRot, float zRot,
                                         CallbackInfo ci) {
        CMH$BOOK.set(book);
    }

    @WrapOperation(method = "renderBook(Lnet/minecraft/class_4587;Ljava/util/function/Function;IILnet/mehvahdjukaar/supplementaries/common/block/tiles/BookPileBlockTile$VisualBook;FF)V",
            at = @At(value = "INVOKE", target = "Lnet/mehvahdjukaar/supplementaries/common/block/placeable_book/BookType;modelPath()Lnet/minecraft/class_2960;"))
    private static Identifier cmh$enchantedBookModel(BookType type, Operation<Identifier> original) {
        BookPileBlockTile.VisualBook book = CMH$BOOK.get();
        CMH$BOOK.remove();
        Identifier custom = book == null ? null : CmhBookPiles.modelFor(((VisualBookAccessor) book).cmh$getStack());
        return custom != null ? custom : original.call(type);
    }
}
