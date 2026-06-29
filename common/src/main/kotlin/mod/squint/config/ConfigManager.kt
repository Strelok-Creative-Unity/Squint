package mod.squint.config

import com.google.gson.Gson
import com.google.gson.GsonBuilder
import mod.squint.Constants
import mod.squint.performance.ConcurrentEntityRenderLimiter
import mod.squint.performance.ConcurrentRenderLimiter
import mod.squint.performance.FpsAdaptiveScaler
import mod.squint.platform.Services
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.StandardCopyOption
import kotlin.io.path.exists
import kotlin.io.path.notExists

object ConfigManager {
    private val gson: Gson = GsonBuilder().setPrettyPrinting().create()
    private const val FILE_NAME = "${Constants.MOD_ID}.json"
    private const val LEGACY_FILE_NAME = "dynamic_block_entity_view.json"

    @Volatile
    var config: SquintConfig = SquintConfig()
        private set

    private var lastModified: Long = -1L
    private var configPath: Path? = null

    fun init() {
        configPath = resolveConfigPath()
        load(force = true)
    }

    fun tickFileWatcher() {
        val path = configPath ?: return
        if (path.notExists()) {
            return
        }
        val modified = Files.getLastModifiedTime(path).toMillis()
        if (modified != lastModified) {
            load(force = true)
        }
    }

    fun save(newConfig: SquintConfig) {
        val path = configPath ?: Services.PLATFORM.configDirectory.resolve(FILE_NAME).also { configPath = it }
        try {
            val wasEnabled = config.enabled
            config = newConfig
            if (wasEnabled && !newConfig.enabled) {
                ConcurrentRenderLimiter.reset()
                ConcurrentEntityRenderLimiter.reset()
            }
            FpsAdaptiveScaler.reset("config saved")
            write(path, newConfig)
            Constants.LOG.info("Saved Squint config to $path")
        } catch (exception: Exception) {
            Constants.LOG.error("Failed to save config to $path", exception)
        }
    }

    fun snapshot(): SquintConfig = config.copy(
        distances = config.distances.copy(),
        entityDistances = config.entityDistances.copy(),
        entityConcurrentLimits = config.entityConcurrentLimits.copy(),
        adaptiveFps = config.adaptiveFps.copy(),
        overrides = config.overrides.toMap(),
    )

    private fun load(force: Boolean) {
        val path = configPath ?: Services.PLATFORM.configDirectory.resolve(FILE_NAME)
        configPath = path
        try {
            if (path.notExists()) {
                write(path, SquintConfig())
            }
            if (!force && path.exists()) {
                val modified = Files.getLastModifiedTime(path).toMillis()
                if (modified == lastModified) {
                    return
                }
            }
            val loaded =
                gson.fromJson(Files.readString(path), SquintConfig::class.java) ?: SquintConfig()
            config = loaded
            if (!loaded.enabled) {
                ConcurrentRenderLimiter.reset()
                ConcurrentEntityRenderLimiter.reset()
            }
            FpsAdaptiveScaler.reset("config loaded")
            lastModified = Files.getLastModifiedTime(path).toMillis()
            Constants.LOG.info("Loaded Squint config from $path")
        } catch (exception: Exception) {
            Constants.LOG.error("Failed to load config from $path", exception)
        }
    }

    private fun write(
        path: Path,
        value: SquintConfig,
    ) {
        Files.createDirectories(path.parent)
        Files.writeString(path, gson.toJson(value))
        lastModified = Files.getLastModifiedTime(path).toMillis()
    }

    private fun resolveConfigPath(): Path {
        val dir = Services.PLATFORM.configDirectory
        val primary = dir.resolve(FILE_NAME)
        val legacy = dir.resolve(LEGACY_FILE_NAME)
        if (primary.notExists() && legacy.exists()) {
            try {
                Files.copy(legacy, primary, StandardCopyOption.REPLACE_EXISTING)
                Constants.LOG.info("Migrated legacy config from $legacy to $primary")
            } catch (exception: Exception) {
                Constants.LOG.warn("Failed to migrate legacy config, using $legacy", exception)
                return legacy
            }
        }
        return primary
    }
}
