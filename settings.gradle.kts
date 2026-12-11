rootProject.name = "uhc"

@Suppress("UnstableApiUsage")
dependencyResolutionManagement {
    repositoriesMode = RepositoriesMode.FAIL_ON_PROJECT_REPOS

    repositories {
        mavenCentral()
        maven("https://repo.lunarclient.dev")
        maven("https://repo.papermc.io/repository/maven-public/")
        maven("https://jitpack.io")
        maven("https://repo.aikar.co/nexus/content/repositories/aikar/")
        maven("https://repo.codemc.io/repository/maven-releases/")
        maven("https://repo.codemc.io/repository/maven-snapshots/")
        maven("https://hub.spigotmc.org/nexus/content/repositories/public/")
        maven("https://hub.spigotmc.org/nexus/content/repositories/snapshots/")
        maven("https://repo.j4c0b3y.net/public/")

        maven {
            name = "i18n4j"
            url = uri("https://maven.pkg.github.com/kuraiwtf/i18n4j")
            credentials {
                username = providers.gradleProperty("githubActor").orNull ?: System.getenv("GITHUB_ACTOR")
                password = providers.gradleProperty("githubPassword").orNull ?: System.getenv("GITHUB_TOKEN")
            }
        }
    }
}

includeBuild("build-logic")
include("api", "engine")
include("extensions:mumble-extension", "extensions:minigame-extension")