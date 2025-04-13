package io.github.myrddraall.ae_quantum.common.definitions;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Supplier;

import net.minecraft.world.item.Item;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;

public class BlockDefinition<TBlock extends Block>  implements ItemLike, Supplier<TBlock>{
        private static final List<BlockDefinition<?>> _blocks = new ArrayList<>();

    public static List<BlockDefinition<?>> getItems() {
        return Collections.unmodifiableList(_blocks);
    }

    @Override
    public TBlock get() {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'get'");
    }

    @Override
    public Item asItem() {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'asItem'");
    }
}
