# MultipleScoreboards

Production-ready Paper plugin that shows **independent scoreboards per world** (or any other condition) using a configuration style familiar to administrators coming from [TAB by NEZNAMY](https://github.com/NEZNAMY/TAB).

This is an independent implementation. It does not include TAB source code. TAB-like YAML, placeholders, animations, conditions and line syntax are supported so existing scoreboard configs are easy to migrate.

## Requirements

- Paper **26.1.2** (compiled against Paper API 26.1.2)
- Java 25+ (required by Paper 26.1.2)
- PlaceholderAPI (optional but recommended)
- LuckPerms / Vault placeholders work through PlaceholderAPI expansions

## Download (Paper 26.1.2)

Plugin JAR: `dist/MultipleScoreboards-1.0.0-paper-26.1.2.jar`

Direct download:
https://github.com/vladgaming166-prog/MultipleScoreboards/raw/cursor/multiplescoreboards-plugin-fa81/dist/MultipleScoreboards-1.0.0-paper-26.1.2.jar

## Installation

1. Download the Paper 26.1.2 plugin JAR (see above) or build it yourself.
2. Place the JAR in the server `plugins/` folder.
3. Restart the server once so `config.yml` and `animations.yml` are generated.
4. Edit those files, then run `/msb reload`.

## Build

**Windows:** double-click `BUILD.bat`, or run it from a command prompt. It checks for Java, runs Gradle, prints errors if compilation fails, and waits for a keypress so the window never closes silently.

**Linux / macOS:**

```bash
chmod +x gradlew
./gradlew build
```

The compiled Paper 26.1.2 plugin is:

```text
build/libs/MultipleScoreboards-1.0.0-paper-26.1.2.jar
dist/MultipleScoreboards-1.0.0-paper-26.1.2.jar
```

Target: Paper 26.1.2 API, Java 25. `api-version` is `26.1.2`, so this JAR loads on Paper 26.1.2. It will not load on older 1.21.x servers.

## Commands

| Command | Permission | Description |
|---|---|---|
| `/msb` | any of the permissions below | Help |
| `/msb reload` | `multiplescoreboards.reload` | Reload `config.yml` and `animations.yml` without restarting |
| `/msb list` | admin / reload / debug / show | List configured scoreboards |
| `/msb debug [player]` | `multiplescoreboards.debug` | Show the assigned board, world, force state, TAB conflict, PlaceholderAPI hook |
| `/msb show <player> <scoreboard>` | `multiplescoreboards.show` | Force a scoreboard (ignores conditions until reset) |
| `/msb reset <player>` | `multiplescoreboards.show` | Clear a forced board and return to automatic selection |
| `/msb enabledimensionsync <true\|false>` | `multiplescoreboards.admin` / `reload` | Make `world_nether` and `world_the_end` use the same scoreboard as `world` |

`multiplescoreboards.admin` grants every subcommand. Tab completion is included.

With dimension sync on, `%world%=world` also matches `world_nether` and `world_the_end`. The same rule applies to custom groups (`survival_nether` → `survival`). Lines still show the real world name. Toggle persists in `data.yml`.

## Configuration overview

Scoreboards live in `config.yml` under `scoreboards:`. They are **not** hardcoded to world names. Assignment is entirely condition-based.

Boards are checked in file order unless you set `priority` (higher wins). The first matching board is shown — the same chaining model as TAB.

```yaml
scoreboards:
  lobby:
    display-condition:
      - "%world%=lobby"
    priority: 100
    title: "<shadow:black:1><gradient:#00FF00:#00FFFF:#0000FF>BlazeMC</gradient></shadow>"
    lines:
      - "<white>Welcome, <gradient:#00FF00:#00FFFF>%player%</gradient></white>"
      - "<white>Players: <gradient:#00FF00:#FFFF00>%online%</gradient></white>"
```

### Text formatting

Titles, lines, animations and command messages support TAB-style colors plus MiniMessage:

- MiniMessage: `<white>`, `<bold>`, `</bold>`, `<reset>`, nested tags
- Shadow (real Adventure `ShadowColor`): `<shadow:black:1>`, `<shadow:#000000:0.5>`
- Hex: `<#00FF00>`, `&#00FF00`, `{#00FF00}`, `#00FF00`, `#<00FF00>`, `&x&0&0&F&F&0&0`
- Two-color gradients: `<#00FF00>text</#FF0000>`, `{#00FF00>}text{#FF0000<}`, `<$#00FF00>text<$#FF0000>`
- Multi-stop gradients: `<gradient:#00FF00:#00FFFF:#0000FF>text</gradient>`
- Legacy `&` / `§` codes still work and mix with the tags above

Share one board across worlds with TAB-style OR:

```yaml
display-condition: "%world%=lobby|%world%=hub"
```

Permission-based boards:

```yaml
display-condition: "permission:multiplescoreboards.vip"
```

### Conditions

Supported operators (TAB short format):

| Example | Meaning |
|---|---|
| `%world%=lobby` | equals |
| `%world%!=lobby` | not equals |
| `%world%=lobby\|hub` | equals any of the values |
| `%world%=lobby\|%world%=hub` | OR of two conditions |
| `%world%=lobby;%ping%>=50` | AND (`;`) |
| `%ping%>`, `>=`, `<`, `<=` | numeric |
| `%world%<-lobby` | contains |
| `%world%\|-lobby-` | starts with |
| `%world%-\|_nether` | ends with |
| `permission:node` / `!permission:node` | permission |

Named conditions:

```yaml
conditions:
  in-lobby:
    type: OR
    conditions:
      - "%world%=lobby"
      - "%world%=hub"
```

Use the name as `display-condition: in-lobby` or `%condition:in-lobby%` inside lines.

### Lines

TAB line syntax:

- `left text`
- `left text||right text` — right-aligned text on 1.20.3+ (Paper number format)
- `left text||right text||12` — custom score number on older clients
- `""` — keep an empty line
- a line that is only a placeholder which resolves empty is hidden (TAB behaviour)

Colors: `&` codes, `&#RRGGBB`, `&x&R&R&G&G&B&B`, and TAB-style `<#RRGGBB>`.

### Animations

Defined in `animations.yml`:

```yaml
animations:
  server-name:
    change-interval: 200   # milliseconds
    texts:
      - "&a&lBlazeMC"
      - "&2&lBlazeMC"
```

Use `%animation:server-name%` in titles, lines, conditions and other animations. One global scheduler advances frames; players are not given their own repeating tasks. Updating a frame does not recreate the scoreboard.

### Fallback when a world has no board

| Setting | Behaviour |
|---|---|
| `settings.fallback-scoreboard` | Board to use when nothing matches |
| `settings.hide-when-no-match: true` | Hide the sidebar when nothing matches and no fallback is set |
| `settings.keep-last-when-no-match: true` | Keep the previous world’s scoreboard |

A board with **no** `display-condition` matches everyone who did not match an earlier board (TAB catch-all). Leave that out if unconfigured worlds should hide or use fallback.

## Placeholders

PlaceholderAPI is a **soft dependency**. When it is installed, every expansion (LuckPerms, Vault, Statistics, …) works in titles, lines, animations and conditions. Values are resolved **per player**. Missing expansions never crash the plugin.

Without PlaceholderAPI, built-in placeholders still work:

- `%player%`
- `%world%`
- `%online%`
- `%max_players%`
- `%ping%`
- `%server%` (from `settings.server-name`)

Also provided: `%uuid%`, `%gamemode%`, `%health%`, `%food%`, `%level%`, `%x%`, `%y%`, `%z%`.

## Stability

Each player has an isolated Bukkit `Scoreboard` session:

- Teams and unique entries are created **once**
- Title and line text are updated only when the resolved string actually changed
- Identical-looking lines use different internal entries, so they do not collapse
- Empty lines are real rows (a blank prefix), not missing scores
- World change, teleport, respawn and join all re-evaluate immediately
- Rapid world switches run on the server thread and reuse the same session
- Quit and plugin disable unregister objectives/teams and restore the main scoreboard
- Reload cancels nothing extra: the same repeating task keeps running and reapplies boards

Minecraft clients still only display **15** sidebar lines.

## TAB compatibility

MultipleScoreboards and TAB can both send a sidebar. They **must not** both be enabled for the same players.

- Disable TAB’s scoreboard (`scoreboard.enabled: false`) if you want MultipleScoreboards to own the sidebar.
- Or disable this plugin (`settings.enabled: false`) if TAB should own it.
- `/msb debug` reports whether TAB is present and whether another plugin currently owns the player’s Bukkit scoreboard.
- `settings.reclaim-stolen-scoreboards` can take the Bukkit scoreboard back. Leave it `false` when you intentionally run another sidebar plugin.

LuckPerms and Vault are **not** in conflict. Their data is read through PlaceholderAPI expansions.

## Permissions

| Permission | Default |
|---|---|
| `multiplescoreboards.admin` | OP |
| `multiplescoreboards.reload` | OP |
| `multiplescoreboards.debug` | OP |
| `multiplescoreboards.show` | OP |

Scoreboard-specific permission checks belong in `display-condition` / `permission:` as shown above.

## Project layout

```text
src/main/java/ro/blazemc/multiplescoreboards/
  MultipleScoreboards.java
  config/          settings, YAML loading, named conditions
  animation/       centralized animation engine
  placeholder/     PlaceholderAPI hook + built-in placeholders
  scoreboard/      assignment, conditions, flicker-free renderer
  player/          per-player sessions
  command/         /msb
  listener/        join, quit, world, respawn, plugin hooks
  scheduler/       single repeating update task
  compatibility/   TAB / PAPI / LuckPerms / Vault diagnostics
  util/            colors and text helpers
```
