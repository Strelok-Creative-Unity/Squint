val modDevRunDir = rootProject.file("../Mod/run")
val solasShaderDir = rootProject.file("Solas-Shader")
val devModsDir = layout.projectDirectory.dir("dev-mods")

tasks.register<Copy>("syncNeoForgeDevExtraMods") {
    group = "neoforge"
    description = "Copy bundled dev mods (FPS Overlay, etc.) into neoforge/run/mods"
    from(devModsDir)
    include("*.jar")
    into(layout.projectDirectory.dir("run/mods"))
}

tasks.register<Copy>("syncNeoForgeDevMods") {
    group = "neoforge"
    description = "Copy third-party mods from Mod/run/mods into neoforge/run/mods"
    onlyIf { modDevRunDir.resolve("mods").isDirectory }
    from(modDevRunDir.resolve("mods")) {
        include("*.jar")
        exclude("strange-tweaks-*.jar")
        exclude("strange_tweaks-*.jar")
        exclude("open-hands-lib-*.jar")
    }
    into(layout.projectDirectory.dir("run/mods"))
}

tasks.register<Copy>("syncNeoForgeDevSettings") {
    group = "neoforge"
    description = "Copy options.txt and config from Mod/run into neoforge/run"
    onlyIf { modDevRunDir.isDirectory }
    from(modDevRunDir) {
        include("options.txt")
        include("config/**")
    }
    into(layout.projectDirectory.dir("run"))
    duplicatesStrategy = DuplicatesStrategy.INCLUDE
}

tasks.register<Copy>("syncNeoForgeDevDefaults") {
    group = "neoforge"
    description = "Apply Render Mod dev defaults (Iris + Solas shader)"
    mustRunAfter("syncNeoForgeDevSettings")
    from("dev-defaults")
    into(layout.projectDirectory.dir("run"))
}

tasks.register("syncNeoForgeDevShaderpacks") {
    group = "neoforge"
    description = "Symlink Solas-Shader into neoforge/run/shaderpacks"
    doLast {
        if (!solasShaderDir.isDirectory) {
            logger.warn("Solas-Shader not found at ${solasShaderDir.absolutePath} — skip shaderpack sync")
            return@doLast
        }
        if (!solasShaderDir.resolve("shaders").isDirectory) {
            logger.warn("Solas-Shader has no shaders/ folder — skip shaderpack sync")
            return@doLast
        }

        val shaderpacksDir = layout.projectDirectory.dir("run/shaderpacks").asFile
        shaderpacksDir.mkdirs()
        val target = shaderpacksDir.resolve("Solas-Shader")

        if (target.exists()) {
            return@doLast
        }

        java.nio.file.Files.createSymbolicLink(target.toPath(), solasShaderDir.toPath())
        logger.lifecycle("Linked Solas-Shader -> ${target.absolutePath}")
    }
}

tasks.register("syncNeoForgeDevRun") {
    group = "neoforge"
    description = "Sync mods, settings, shaderpack and dev defaults from Mod project"
    dependsOn(
        "syncNeoForgeDevMods",
        "syncNeoForgeDevExtraMods",
        "syncNeoForgeDevSettings",
        "syncNeoForgeDevDefaults",
        "syncNeoForgeDevShaderpacks",
    )
}

afterEvaluate {
    if (findProperty("sync_mod_dev_run") != "false") {
        tasks.matching { it.name == "prepareClientRun" }.configureEach {
            dependsOn("syncNeoForgeDevRun")
        }
    }
}
