<div align="center">

# UHC

A modular Ultra Hardcore engine for Paper: game lifecycle, scenarios, teams, roles and powers, with an API to build your own game modes on top.

<a href="https://github.com/kuraiwtf/uhc/commits/main"><img src="https://img.shields.io/github/commit-activity/t/kuraiwtf/uhc?style=for-the-badge&label=commits&color=F5B301&labelColor=18181B" alt="Commits" /></a>
<a href="https://github.com/kuraiwtf/uhc/releases"><img src="https://img.shields.io/github/v/release/kuraiwtf/uhc?style=for-the-badge&color=F5B301&labelColor=18181B" alt="Latest release" /></a>
<a href="https://github.com/kuraiwtf/uhc/stargazers"><img src="https://img.shields.io/github/stars/kuraiwtf/uhc?style=for-the-badge&color=F5B301&labelColor=18181B" alt="Stars" /></a>
<br/>
<img src="https://img.shields.io/badge/Java_25-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white" alt="Java 25" />
<img src="https://img.shields.io/badge/Paper_26.4-4A63FF?style=for-the-badge" alt="Paper 26.4" />

</div>

---

The engine runs a complete UHC on its own. Game modes plug into it as modules, so they only bring their own roles, powers and win conditions instead of rewriting the lobby, the timers and the menus.

## Modules

| Module | What it is |
| --- | --- |
| `api` | Interfaces, annotations and base classes. What a game mode or an extension compiles against. |
| `engine` | The implementation, shipped as the `UHC-Engine` plugin. |
| `extensions/mumble-extension` | Mumble voice channels linked to the game. |
| `extensions/minigame-extension` | Menu-based 1v1 duels: four in a row, tic-tac-toe, rock paper scissors. |

## What's inside

- **Game lifecycle**: scatter, episodes, PvP, border and invincibility timers, disconnects, deaths and win conditions.
- **Scenarios**: 14 built in (Cut Clean, Timber, Hastey Boys, Vein Miner...), toggled from a menu.
- **Roles, camps and powers**: base classes for item, command and passive powers, with cooldown and usage limits.
- **Teams**: invitations, random teams and shared inventories.
- **Commands**: annotation-based, with typed arguments and tab completion.
- **Host tools**: in-game configuration, co-hosts, late scatter, revive, help-op and whitelist, with [HostMC](https://docs.bot-mc.fr/) support.
- **Display**: sidebar, tab list, nicknames and skins.
- **Translations**: MiniMessage files in French and English, following the player's client or their `/lang` choice. Not every message is translated yet.

## Dependency

The API is published to GitHub Packages, which requires authentication even for public packages. Use a GitHub token with the `read:packages` scope.

Replace `VERSION` with the [latest release](https://github.com/kuraiwtf/uhc/releases), newer than `1.20.0`.

### Gradle

Set `githubActor` and `githubPassword` in `~/.gradle/gradle.properties`, or the `GITHUB_ACTOR` and `GITHUB_TOKEN` environment variables.

```kotlin
repositories {
    mavenCentral()
    maven("https://repo.papermc.io/repository/maven-public/")
    maven("https://jitpack.io")

    for (name in listOf("uhc", "i18n4j")) {
        maven("https://maven.pkg.github.com/kuraiwtf/$name") {
            credentials {
                username = providers.gradleProperty("githubActor").orNull ?: System.getenv("GITHUB_ACTOR")
                password = providers.gradleProperty("githubPassword").orNull ?: System.getenv("GITHUB_TOKEN")
            }
        }
    }
}

dependencies {
    compileOnly("io.papermc.paper:paper-api:26.4.build.+")
    compileOnly("dev.kurai.uhc:uhc-api:VERSION")
}
```

### Maven

In `pom.xml`:

```xml
<repositories>
  <repository>
    <id>papermc</id>
    <url>https://repo.papermc.io/repository/maven-public/</url>
  </repository>
  <repository>
    <id>jitpack</id>
    <url>https://jitpack.io</url>
  </repository>
  <repository>
    <id>github-uhc</id>
    <url>https://maven.pkg.github.com/kuraiwtf/uhc</url>
  </repository>
  <repository>
    <id>github-i18n4j</id>
    <url>https://maven.pkg.github.com/kuraiwtf/i18n4j</url>
  </repository>
</repositories>

<dependencies>
  <dependency>
    <groupId>io.papermc.paper</groupId>
    <artifactId>paper-api</artifactId>
    <version>26.4.build.65-alpha</version>
    <scope>provided</scope>
  </dependency>
  <dependency>
    <groupId>dev.kurai.uhc</groupId>
    <artifactId>uhc-api</artifactId>
    <version>VERSION</version>
    <scope>provided</scope>
  </dependency>
</dependencies>
```

In `~/.m2/settings.xml`, with ids matching the repositories above:

```xml
<settings>
  <servers>
    <server>
      <id>github-uhc</id>
      <username>${env.GITHUB_ACTOR}</username>
      <password>${env.GITHUB_TOKEN}</password>
    </server>
    <server>
      <id>github-i18n4j</id>
      <username>${env.GITHUB_ACTOR}</username>
      <password>${env.GITHUB_TOKEN}</password>
    </server>
  </servers>
</settings>
```

> [!IMPORTANT]
> Keep the API as `compileOnly` / `provided`: `UHC-Engine` already provides it on the server.

## Usage

Everything goes through `UltraHardcoreAPI`. Declare `UHC-Engine` as a `depend` in your `plugin.yml`, then:

```java
public final class ExamplePlugin extends JavaPlugin {

    @Override
    public void onEnable() {
        UltraHardcoreAPI.getInstance().commandRegistrar().registerCommand(new HealthCommand());
    }
}

@Command(@CommandMeta(name = "health", permission = "example.command.health"))
public final class HealthCommand {

    @SubCommand(@CommandMeta(name = "reset", description = "Reset a player's health"))
    public void reset(final Player sender, final @Argument(name = "player") Player target) {
        target.setHealth(20);
    }
}
```

A game mode extends `AbstractModule` and is installed with `moduleService().installModule(...)`. Scenarios extend `AbstractScenario` and go through `gameService().scenarioService().registerScenario(...)`.

## Installation

1. Install [PacketEvents](https://github.com/retrooper/packetevents) 2.15.0 or newer on a Paper 26.4 server running Java 25.
2. Drop `uhc-engine.jar` into `plugins/`, along with any extension you want.
3. Start the server once, then set the lobby spawn in `plugins/UHC-Engine/config.yml`.

Apollo-Bukkit is optional and enables the Lunar Client features.

## Building

Requires JDK 25.

```sh
./gradlew build
```

The plugin lands in `engine/build/libs/uhc-engine.jar`, and each extension in its own `build/libs`.

> [!NOTE]
> [i18n4j](https://github.com/kuraiwtf/i18n4j) is hosted on GitHub Packages, so building needs the same credentials as in [Gradle](#gradle).

## License

No license yet: all rights reserved.
