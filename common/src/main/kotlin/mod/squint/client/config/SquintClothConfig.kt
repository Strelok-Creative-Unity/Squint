package mod.squint.client.config

import mod.squint.config.AdaptiveFpsConfig
import mod.squint.config.SquintConfig
import mod.squint.config.CategoryDistances
import mod.squint.config.EntityCategoryConcurrentLimits
import mod.squint.config.EntityCategoryDistances
import mod.squint.config.ConfigManager
import me.shedaniel.clothconfig2.api.AbstractConfigListEntry
import me.shedaniel.clothconfig2.api.ConfigBuilder
import me.shedaniel.clothconfig2.api.ConfigEntryBuilder
import me.shedaniel.clothconfig2.gui.entries.BooleanListEntry
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.screens.Screen
import net.minecraft.network.chat.Component

object SquintClothConfig {
    private val defaults = SquintConfig()
    private var activeUiSync: Runnable? = null

    fun tickActiveUiSync() {
        activeUiSync?.run()
    }

    fun createScreen(parent: Screen): Screen {
        val current = ConfigManager.snapshot()

        var enabled = current.enabled
        var disableDistanceLimit = current.disableDistanceLimit
        var extendEntityRenderDistance = current.extendEntityRenderDistance
        var globalMultiplier = current.globalMultiplier
        var debugOverlay = current.debugOverlay
        var signTextDistance = current.signTextDistance
        var maxConcurrentRenders = current.maxConcurrentRenders

        var signDistance = current.distances.sign
        var hangingSignDistance = current.distances.hangingSign
        var chestDistance = current.distances.chest
        var enderChestDistance = current.distances.enderChest
        var bannerDistance = current.distances.banner
        var skullDistance = current.distances.skull
        var otherDistance = current.distances.other

        var paintingDistance = current.entityDistances.painting
        var itemFrameDistance = current.entityDistances.itemFrame
        var mobDistance = current.entityDistances.mob
        var otherEntityDistance = current.entityDistances.other

        var mobConcurrentLimit = current.entityConcurrentLimits.mob
        var paintingConcurrentLimit = current.entityConcurrentLimits.painting
        var itemFrameConcurrentLimit = current.entityConcurrentLimits.itemFrame
        var otherEntityConcurrentLimit = current.entityConcurrentLimits.other

        var adaptiveEnabled = current.adaptiveFps.enabled
        var adaptiveTargetFps = current.adaptiveFps.targetFps
        var adaptiveReductionPercent = current.adaptiveFps.reductionPercent
        var adaptiveReductionStepInterval = current.adaptiveFps.reductionStepIntervalSeconds
        var adaptiveRecoveryInterval = current.adaptiveFps.recoveryIntervalSeconds
        var adaptiveRecoveryGrace = current.adaptiveFps.recoveryGraceSeconds

        val distanceControlledEntries = mutableListOf<AbstractConfigListEntry<*>>()
        var disableDistanceLimitEntry: BooleanListEntry? = null
        var extendEntityEntry: AbstractConfigListEntry<*>? = null

        fun applyDistanceLimitMode() {
            val chunkMode = disableDistanceLimitEntry?.value ?: disableDistanceLimit
            val distancesActive = !chunkMode
            distanceControlledEntries.forEach { it.isEditable = distancesActive }
            extendEntityEntry?.isEditable = distancesActive
        }

        val builder =
            ConfigBuilder.create()
                .setParentScreen(parent)
                .setTitle(Component.translatable("config.squint.title"))
                .setSavingRunnable {
                    ConfigManager.save(
                        SquintConfig(
                            enabled = enabled,
                            disableDistanceLimit = disableDistanceLimit,
                            extendEntityRenderDistance = extendEntityRenderDistance,
                            globalMultiplier = globalMultiplier,
                            debugOverlay = debugOverlay,
                            signTextDistance = signTextDistance,
                            maxConcurrentRenders = maxConcurrentRenders,
                            distances =
                                CategoryDistances(
                                    sign = signDistance,
                                    hangingSign = hangingSignDistance,
                                    chest = chestDistance,
                                    enderChest = enderChestDistance,
                                    banner = bannerDistance,
                                    skull = skullDistance,
                                    other = otherDistance,
                                ),
                            entityDistances =
                                EntityCategoryDistances(
                                    painting = paintingDistance,
                                    itemFrame = itemFrameDistance,
                                    mob = mobDistance,
                                    other = otherEntityDistance,
                                ),
                            entityConcurrentLimits =
                                EntityCategoryConcurrentLimits(
                                    mob = mobConcurrentLimit,
                                    painting = paintingConcurrentLimit,
                                    itemFrame = itemFrameConcurrentLimit,
                                    other = otherEntityConcurrentLimit,
                                ),
                            adaptiveFps =
                                AdaptiveFpsConfig(
                                    enabled = adaptiveEnabled,
                                    targetFps = adaptiveTargetFps.coerceIn(1, 240),
                                    reductionPercent = adaptiveReductionPercent.coerceIn(1, 90),
                                    reductionStepIntervalSeconds = adaptiveReductionStepInterval.coerceAtLeast(1),
                                    recoveryIntervalSeconds = adaptiveRecoveryInterval.coerceAtLeast(5),
                                    recoveryGraceSeconds = adaptiveRecoveryGrace.coerceIn(1, 10),
                                ),
                            overrides = current.overrides,
                        ),
                    )
                }

        val entryBuilder = builder.entryBuilder

        val general =
            builder.getOrCreateCategory(
                Component.translatable("config.squint.category.general"),
            )
        general.addEntry(
            entryBuilder.startBooleanToggle(
                Component.translatable("config.squint.enabled"),
                enabled,
            ).setDefaultValue(defaults.enabled)
                .setSaveConsumer { enabled = it }
                .build(),
        )
        general.addEntry(
            entryBuilder.startBooleanToggle(
                Component.translatable("config.squint.disableDistanceLimit"),
                disableDistanceLimit,
            ).setDefaultValue(defaults.disableDistanceLimit)
                .setTooltip(Component.translatable("config.squint.disableDistanceLimit.tooltip"))
                .setSaveConsumer { disableDistanceLimit = it }
                .build()
                .also { disableDistanceLimitEntry = it as BooleanListEntry },
        )
        extendEntityEntry =
            entryBuilder.startBooleanToggle(
                Component.translatable("config.squint.extendEntityRenderDistance"),
                extendEntityRenderDistance,
            ).setDefaultValue(defaults.extendEntityRenderDistance)
                .setTooltip(Component.translatable("config.squint.extendEntityRenderDistance.tooltip"))
                .setSaveConsumer { extendEntityRenderDistance = it }
                .build()
        general.addEntry(extendEntityEntry)
        general.addEntry(
            entryBuilder.startDoubleField(
                Component.translatable("config.squint.globalMultiplier"),
                globalMultiplier,
            ).setDefaultValue(defaults.globalMultiplier)
                .setMin(0.0)
                .setMax(16.0)
                .setTooltip(Component.translatable("config.squint.globalMultiplier.tooltip"))
                .setSaveConsumer { globalMultiplier = it.coerceAtLeast(0.0) }
                .build(),
        )
        general.addEntry(
            entryBuilder.startBooleanToggle(
                Component.translatable("config.squint.debugOverlay"),
                debugOverlay,
            ).setDefaultValue(defaults.debugOverlay)
                .setTooltip(Component.translatable("config.squint.debugOverlay.tooltip"))
                .setSaveConsumer { debugOverlay = it }
                .build(),
        )

        val limitsCategory =
            builder.getOrCreateCategory(
                Component.translatable("config.squint.category.limits"),
            )
        limitsCategory.addEntry(
            entryBuilder.startTextDescription(
                Component.translatable("config.squint.limits.block_entities"),
            ).build(),
        )
        limitsCategory.addEntry(
            entryBuilder.startIntField(
                Component.translatable("config.squint.maxConcurrentRenders"),
                maxConcurrentRenders,
            ).setDefaultValue(defaults.maxConcurrentRenders)
                .setMin(0)
                .setMax(10000)
                .setTooltip(Component.translatable("config.squint.maxConcurrentRenders.tooltip"))
                .setSaveConsumer { maxConcurrentRenders = it.coerceAtLeast(0) }
                .build(),
        )
        limitsCategory.addEntry(
            entryBuilder.startTextDescription(
                Component.translatable("config.squint.limits.entities"),
            ).build(),
        )
        limitsCategory.addEntry(
            limitField(entryBuilder, "mob", defaults.entityConcurrentLimits.mob, mobConcurrentLimit) {
                mobConcurrentLimit = it
            },
        )
        limitsCategory.addEntry(
            limitField(entryBuilder, "painting", defaults.entityConcurrentLimits.painting, paintingConcurrentLimit) {
                paintingConcurrentLimit = it
            },
        )
        limitsCategory.addEntry(
            limitField(
                entryBuilder,
                "item_frame",
                defaults.entityConcurrentLimits.itemFrame,
                itemFrameConcurrentLimit,
            ) {
                itemFrameConcurrentLimit = it
            },
        )
        limitsCategory.addEntry(
            limitField(entryBuilder, "other_entity", defaults.entityConcurrentLimits.other, otherEntityConcurrentLimit) {
                otherEntityConcurrentLimit = it
            },
        )

        val categoryDistances =
            builder.getOrCreateCategory(
                Component.translatable("config.squint.category.distances"),
            )
        categoryDistances.addEntry(
            distanceField(entryBuilder, "sign", defaults.distances.sign, signDistance, distanceControlledEntries) {
                signDistance = it
            },
        )
        categoryDistances.addEntry(
            distanceField(
                entryBuilder,
                "hanging_sign",
                defaults.distances.hangingSign,
                hangingSignDistance,
                distanceControlledEntries,
            ) {
                hangingSignDistance = it
            },
        )
        categoryDistances.addEntry(
            entryBuilder.startIntField(
                Component.translatable("config.squint.signTextDistance"),
                signTextDistance,
            ).setDefaultValue(defaults.signTextDistance)
                .setMin(0)
                .setMax(512)
                .setTooltip(Component.translatable("config.squint.signTextDistance.tooltip"))
                .setSaveConsumer { signTextDistance = it.coerceAtLeast(0) }
                .build(),
        )
        categoryDistances.addEntry(
            distanceField(entryBuilder, "chest", defaults.distances.chest, chestDistance, distanceControlledEntries) {
                chestDistance = it
            },
        )
        categoryDistances.addEntry(
            distanceField(
                entryBuilder,
                "ender_chest",
                defaults.distances.enderChest,
                enderChestDistance,
                distanceControlledEntries,
            ) {
                enderChestDistance = it
            },
        )
        categoryDistances.addEntry(
            distanceField(entryBuilder, "banner", defaults.distances.banner, bannerDistance, distanceControlledEntries) {
                bannerDistance = it
            },
        )
        categoryDistances.addEntry(
            distanceField(entryBuilder, "skull", defaults.distances.skull, skullDistance, distanceControlledEntries) {
                skullDistance = it
            },
        )
        categoryDistances.addEntry(
            distanceField(entryBuilder, "other", defaults.distances.other, otherDistance, distanceControlledEntries) {
                otherDistance = it
            },
        )

        val entityDistancesCategory =
            builder.getOrCreateCategory(
                Component.translatable("config.squint.category.entity_distances"),
            )
        entityDistancesCategory.addEntry(
            distanceField(
                entryBuilder,
                "painting",
                defaults.entityDistances.painting,
                paintingDistance,
                distanceControlledEntries,
            ) {
                paintingDistance = it
            },
        )
        entityDistancesCategory.addEntry(
            distanceField(
                entryBuilder,
                "item_frame",
                defaults.entityDistances.itemFrame,
                itemFrameDistance,
                distanceControlledEntries,
            ) {
                itemFrameDistance = it
            },
        )
        entityDistancesCategory.addEntry(
            distanceField(entryBuilder, "mob", defaults.entityDistances.mob, mobDistance, distanceControlledEntries) {
                mobDistance = it
            },
        )
        entityDistancesCategory.addEntry(
            distanceField(
                entryBuilder,
                "other_entity",
                defaults.entityDistances.other,
                otherEntityDistance,
                distanceControlledEntries,
            ) {
                otherEntityDistance = it
            },
        )

        val fpsCategory =
            builder.getOrCreateCategory(
                Component.translatable("config.squint.category.adaptive_fps"),
            )
        fpsCategory.addEntry(
            entryBuilder.startBooleanToggle(
                Component.translatable("config.squint.adaptiveFps.enabled"),
                adaptiveEnabled,
            ).setDefaultValue(defaults.adaptiveFps.enabled)
                .setTooltip(Component.translatable("config.squint.adaptiveFps.enabled.tooltip"))
                .setSaveConsumer { adaptiveEnabled = it }
                .build(),
        )
        fpsCategory.addEntry(
            entryBuilder.startIntField(
                Component.translatable("config.squint.adaptiveFps.targetFps"),
                adaptiveTargetFps,
            ).setDefaultValue(defaults.adaptiveFps.targetFps)
                .setMin(1)
                .setMax(240)
                .setTooltip(Component.translatable("config.squint.adaptiveFps.targetFps.tooltip"))
                .setSaveConsumer { adaptiveTargetFps = it.coerceIn(1, 240) }
                .build(),
        )
        fpsCategory.addEntry(
            entryBuilder.startIntField(
                Component.translatable("config.squint.adaptiveFps.reductionPercent"),
                adaptiveReductionPercent,
            ).setDefaultValue(defaults.adaptiveFps.reductionPercent)
                .setMin(1)
                .setMax(90)
                .setTooltip(Component.translatable("config.squint.adaptiveFps.reductionPercent.tooltip"))
                .setSaveConsumer { adaptiveReductionPercent = it.coerceIn(1, 90) }
                .build(),
        )
        fpsCategory.addEntry(
            entryBuilder.startIntField(
                Component.translatable("config.squint.adaptiveFps.reductionStepIntervalSeconds"),
                adaptiveReductionStepInterval,
            ).setDefaultValue(defaults.adaptiveFps.reductionStepIntervalSeconds)
                .setMin(1)
                .setMax(60)
                .setTooltip(Component.translatable("config.squint.adaptiveFps.reductionStepIntervalSeconds.tooltip"))
                .setSaveConsumer { adaptiveReductionStepInterval = it.coerceAtLeast(1) }
                .build(),
        )
        fpsCategory.addEntry(
            entryBuilder.startIntField(
                Component.translatable("config.squint.adaptiveFps.recoveryIntervalSeconds"),
                adaptiveRecoveryInterval,
            ).setDefaultValue(defaults.adaptiveFps.recoveryIntervalSeconds)
                .setMin(5)
                .setMax(600)
                .setTooltip(Component.translatable("config.squint.adaptiveFps.recoveryIntervalSeconds.tooltip"))
                .setSaveConsumer { adaptiveRecoveryInterval = it.coerceAtLeast(5) }
                .build(),
        )
        fpsCategory.addEntry(
            entryBuilder.startIntField(
                Component.translatable("config.squint.adaptiveFps.recoveryGraceSeconds"),
                adaptiveRecoveryGrace,
            ).setDefaultValue(defaults.adaptiveFps.recoveryGraceSeconds)
                .setMin(1)
                .setMax(10)
                .setTooltip(Component.translatable("config.squint.adaptiveFps.recoveryGraceSeconds.tooltip"))
                .setSaveConsumer { adaptiveRecoveryGrace = it.coerceIn(1, 10) }
                .build(),
        )

        val overrides =
            builder.getOrCreateCategory(
                Component.translatable("config.squint.category.overrides"),
            )
        overrides.addEntry(
            entryBuilder.startTextDescription(
                Component.translatable("config.squint.overrides.hint"),
            ).build(),
        )

        applyDistanceLimitMode()

        builder.setAfterInitConsumer { screen ->
            var lastChunkMode = disableDistanceLimitEntry?.value ?: disableDistanceLimit
            activeUiSync =
                Runnable {
                    if (Minecraft.getInstance().screen !== screen) {
                        activeUiSync = null
                        return@Runnable
                    }
                    val current = disableDistanceLimitEntry?.value ?: return@Runnable
                    if (current != lastChunkMode) {
                        lastChunkMode = current
                        applyDistanceLimitMode()
                    }
                }
        }

        return builder.build()
    }

    private fun distanceField(
        entryBuilder: ConfigEntryBuilder,
        key: String,
        defaultValue: Int,
        value: Int,
        distanceControlledEntries: MutableList<AbstractConfigListEntry<*>>,
        save: (Int) -> Unit,
    ): AbstractConfigListEntry<*> =
        entryBuilder.startIntField(
            Component.translatable("config.squint.distance.$key"),
            value,
        ).setDefaultValue(defaultValue)
            .setMin(0)
            .setMax(512)
            .setSaveConsumer { save(it.coerceAtLeast(0)) }
            .build()
            .also { distanceControlledEntries += it }

    private fun limitField(
        entryBuilder: ConfigEntryBuilder,
        key: String,
        defaultValue: Int,
        value: Int,
        save: (Int) -> Unit,
    ) = entryBuilder.startIntField(
        Component.translatable("config.squint.entity_limit.$key"),
        value,
    ).setDefaultValue(defaultValue)
        .setMin(0)
        .setMax(10000)
        .setTooltip(Component.translatable("config.squint.entity_limit.tooltip"))
        .setSaveConsumer { save(it.coerceAtLeast(0)) }
        .build()
}
