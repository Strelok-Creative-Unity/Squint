package mod.squint.categorization

import mod.squint.config.EntityCategory
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.MobCategory
import net.minecraft.world.entity.decoration.ItemFrame
import net.minecraft.world.entity.decoration.Painting

object EntityCategoryResolver {
    fun resolve(entity: Entity): EntityCategory = resolve(entity.type)

    fun resolve(type: EntityType<*>): EntityCategory =
        when (type) {
            EntityType.PAINTING -> EntityCategory.PAINTING
            EntityType.ITEM_FRAME, EntityType.GLOW_ITEM_FRAME -> EntityCategory.ITEM_FRAME
            else ->
                when (type.category) {
                    MobCategory.MONSTER,
                    MobCategory.CREATURE,
                    MobCategory.AMBIENT,
                    MobCategory.AXOLOTLS,
                    MobCategory.UNDERGROUND_WATER_CREATURE,
                    MobCategory.WATER_CREATURE,
                    MobCategory.WATER_AMBIENT,
                    -> EntityCategory.MOB
                    else -> EntityCategory.OTHER
                }
        }

    fun isFlatDecoration(entity: Entity): Boolean = entity is Painting || entity is ItemFrame
}
