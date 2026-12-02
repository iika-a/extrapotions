package pink.iika.extrapotions.block

import com.mojang.serialization.MapCodec
import net.minecraft.block.Block
import net.minecraft.block.BlockState
import net.minecraft.block.Blocks
import net.minecraft.block.NetherWartBlock
import net.minecraft.block.PlantBlock
import net.minecraft.block.ShapeContext
import net.minecraft.item.ItemStack
import net.minecraft.server.world.ServerWorld
import net.minecraft.state.StateManager
import net.minecraft.state.property.IntProperty
import net.minecraft.state.property.Properties
import net.minecraft.state.property.Property
import net.minecraft.util.math.BlockPos
import net.minecraft.util.math.random.Random
import net.minecraft.util.shape.VoxelShape
import net.minecraft.world.BlockView
import net.minecraft.world.WorldView
import pink.iika.extrapotions.item.ModItems

class WarpedWartBlock(settings: Settings) : PlantBlock(settings) {
    public override fun getCodec(): MapCodec<WarpedWartBlock?> {
        return CODEC
    }

    override fun getOutlineShape(
        state: BlockState,
        world: BlockView?,
        pos: BlockPos?,
        context: ShapeContext?
    ): VoxelShape? {
        return SHAPES_BY_AGE[state.get(AGE)]
    }

    override fun canPlantOnTop(floor: BlockState, world: BlockView?, pos: BlockPos?): Boolean {
        return floor.isOf(Blocks.SOUL_SAND)
    }

    override fun hasRandomTicks(state: BlockState): Boolean {
        return state.get(AGE) < 3
    }

    override fun randomTick(state: BlockState, world: ServerWorld, pos: BlockPos?, random: Random) {
        var state = state
        val i = state.get(AGE) as Int
        if (i < 3 && random.nextInt(10) == 0) {
            state = state.with(NetherWartBlock.AGE, i + 1)!!
            world.setBlockState(pos, state, 2)
        }
    }

    override fun getPickStack(world: WorldView?, pos: BlockPos?, state: BlockState?, includeData: Boolean): ItemStack {
        return ItemStack(ModItems.WARPED_WART)
    }

    override fun appendProperties(builder: StateManager.Builder<Block?, BlockState?>) {
        builder.add(*arrayOf<Property<*>?>(AGE))
    }

    init {
        this.defaultState = (this.stateManager.getDefaultState() as BlockState).with(AGE, 0)
    }

    companion object {
        val CODEC: MapCodec<WarpedWartBlock?> =
            createCodec<WarpedWartBlock?> { settings: Settings? -> WarpedWartBlock(settings!!) }
        const val MAX_AGE: Int = 3
        val AGE: IntProperty = Properties.AGE_3
        private val SHAPES_BY_AGE: Array<VoxelShape?> =
            createShapeArray(3) { age: Int -> createColumnShape(16.0, 0.0, (5 + age * 3).toDouble()) }
    }
}