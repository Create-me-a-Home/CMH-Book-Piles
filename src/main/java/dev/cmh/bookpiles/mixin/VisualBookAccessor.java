package dev.cmh.bookpiles.mixin;

import net.mehvahdjukaar.supplementaries.common.block.tiles.BookPileBlockTile;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(value = BookPileBlockTile.VisualBook.class, remap = false)
public interface VisualBookAccessor {
    @Accessor("stack")
    ItemStack cmh$getStack();
}
