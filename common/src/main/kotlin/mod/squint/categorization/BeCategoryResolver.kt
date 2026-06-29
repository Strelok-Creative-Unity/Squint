package mod.squint.categorization

import mod.squint.config.BeCategory
import net.minecraft.world.level.block.AbstractBannerBlock
import net.minecraft.world.level.block.Blocks
import net.minecraft.world.level.block.CeilingHangingSignBlock
import net.minecraft.world.level.block.EnderChestBlock
import net.minecraft.world.level.block.SkullBlock
import net.minecraft.world.level.block.StandingSignBlock
import net.minecraft.world.level.block.WallHangingSignBlock
import net.minecraft.world.level.block.WallSignBlock
import net.minecraft.world.level.block.entity.BlockEntity
import net.minecraft.world.level.block.entity.BlockEntityType
import net.minecraft.world.level.block.state.BlockState

object BeCategoryResolver {
    fun resolve(blockEntity: BlockEntity): BeCategory = resolve(blockEntity.type, blockEntity.blockState)

    fun resolve(
        type: BlockEntityType<*>,
        state: BlockState,
    ): BeCategory {
        val block = state.block
        return when {
            block is StandingSignBlock || block is WallSignBlock -> BeCategory.SIGN
            block is CeilingHangingSignBlock || block is WallHangingSignBlock -> BeCategory.HANGING_SIGN
            block is EnderChestBlock || block == Blocks.ENDER_CHEST -> BeCategory.ENDER_CHEST
            block is AbstractBannerBlock -> BeCategory.BANNER
            block is SkullBlock -> BeCategory.SKULL
            block == Blocks.CHEST ||
                block == Blocks.TRAPPED_CHEST ||
                block == Blocks.BARREL -> BeCategory.CHEST
            type == BlockEntityType.SIGN -> BeCategory.SIGN
            type == BlockEntityType.HANGING_SIGN -> BeCategory.HANGING_SIGN
            type == BlockEntityType.CHEST ||
                type == BlockEntityType.TRAPPED_CHEST ||
                type == BlockEntityType.BARREL -> BeCategory.CHEST
            type == BlockEntityType.ENDER_CHEST -> BeCategory.ENDER_CHEST
            type == BlockEntityType.BANNER -> BeCategory.BANNER
            type == BlockEntityType.SKULL -> BeCategory.SKULL
            else -> BeCategory.OTHER
        }
    }
}
