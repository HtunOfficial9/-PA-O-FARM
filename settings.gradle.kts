pluginManagement {
  repositories {
    google {
      content {
        includeGroupByRegex("com\\.android.*")
        includeGroupByRegex("com\\.google.*")
        includeGroupByRegex("androidx.*")
      }
    }
    mavenCentral()
    gradlePluginPortal()
  }
}

plugins { id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0" }

dependencyResolutionManagement {
  repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
  repositories {
    google()
    mavenCentral()
  }
}

rootProject.name = "PA.O FARM"

// Ensure debug.keystore is always available from debug.keystore.base64 in CI / GitHub Actions
val keystore = rootDir.resolve("debug.keystore")
val b64Keystore = rootDir.resolve("debug.keystore.base64")
if (!keystore.exists() && b64Keystore.exists()) {
  try {
    val bytes = java.util.Base64.getMimeDecoder().decode(b64Keystore.readText())
    keystore.writeBytes(bytes)
  } catch (_: Exception) {}
}

include(":app")
