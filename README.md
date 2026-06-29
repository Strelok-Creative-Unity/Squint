# Squint

See farther — or see less. Client-side control over block entity and entity render distances.

**Languages:** English · [Русский](README.ru.md)

---

### What is Squint?

Squint is a **client-only** mod for Minecraft **1.21.1** that replaces vanilla’s one-size-fits-all render rules with per-category distances, optional far render, and fine-grained limits.

Want signs and chests visible from across the valley? Raise the caps and extend entity draw distance. Want a stable framerate in a laggy base? Turn on concurrent limits or adaptive FPS. Squint does not force either — you pick the balance.

---

### Features

**Distances & far render**

- Per-category distances for block entities (signs, chests, banners, skulls, etc.) — up to hundreds of blocks
- Per-category distances for entities (mobs, paintings, item frames, other)
- Separate sign **text** distance (independent of the sign model)
- Global distance multiplier for all distance settings
- **Extend entity render distance** — push paintings, item frames, and mobs beyond vanilla’s ~64 block culling
- **Render within loaded chunks** — draw out to view distance instead of a fixed block cap
- Per-mod block entity overrides in `config/squint.json` (ResourceLocation keys)

**Render limits** *(optional)*

- Max concurrent block entity renders (keeps the closest; stable tie-break by position)
- Per-category entity limits (mobs, paintings, item frames, other)
- `0` = no limit for that category

**Adaptive FPS** *(optional)*

- Target FPS (default 60)
- When FPS stays below target, gradually lowers concurrent render limits step by step
- Slow recovery when performance improves (with grace period so limits do not bounce)
- Distances are not changed — only how many things draw at once

**Other**

- In-game config via **Mod Menu** + **Cloth Config**
- Debug overlay (live limit / FPS stats in the top-left corner)

---

### Requirements

| | |
|---|---|
| Minecraft | 1.21.1 |
| Loaders | **NeoForge** or **Fabric** |
| Side | Client only |
| Config UI | Cloth Config (bundled on NeoForge; Fabric needs Cloth Config + Mod Menu) |
| Mod ID | `squint` |
| Author | Throw New Error |

---

### Installation

1. Install **NeoForge** or **Fabric** for Minecraft 1.21.1
2. On Fabric: install **Fabric API**, **Fabric Language Kotlin**, **Cloth Config**, and **Mod Menu**
3. On NeoForge: install **Kotlin for Forge** if your instance does not already include it
4. Put the **Squint** jar in your `mods` folder

Do not rename the mod or replace the jar with an unofficial build in public modpacks.

---

### Configuration

Config file: `config/squint.json`

If you previously used Dynamic Block Entity View, Squint migrates from `config/dynamic_block_entity_view.json` on first launch.

Open settings in-game: **Mod Menu → Squint**.

---

### Building from source

```bash
./gradlew :neoforge:build
./gradlew :fabric:build
```

Output jars are under `neoforge/build/libs/` and `fabric/build/libs/`.

---

### License

Custom **All Rights Reserved** license. See [LICENSE](LICENSE).

Playing, streaming, and including the official jar in modpacks on CurseForge/Modrinth is allowed under the terms in LICENSE. Redistribution, forks, and commercial use require written permission.

Contact: therror@justcoders.ru
