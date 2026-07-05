pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "VoiceAgent"

include(
    ":app",
    ":core:domain",
    ":core:common",
    ":core:ui",
    ":feature:dashboard",
    ":feature:playground",
    ":feature:settings",
    ":feature:onboarding",
    ":data:llm",
    ":data:speech",
    ":data:accessibility",
    ":data:tools",
    ":data:models",
    ":data:settings",
)
