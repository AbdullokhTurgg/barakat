rootProject.name = "Barakat"

enableFeaturePreview("TYPESAFE_PROJECT_ACCESSORS")

pluginManagement {
    includeBuild("build-logic")
    repositories {
        google {
            mavenContent {
                includeGroupAndSubgroups("androidx")
                includeGroupAndSubgroups("com.android")
                includeGroupAndSubgroups("com.google")
            }
        }
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositories {
        google {
            mavenContent {
                includeGroupAndSubgroups("androidx")
                includeGroupAndSubgroups("com.android")
                includeGroupAndSubgroups("com.google")
            }
        }
        mavenCentral()
    }
}

include(":androidApp")
include(":composeApp")

include(":core:model")
include(":core:common")
include(":core:data")
include(":core:auth")
include(":core:designsystem")
include(":core:navigation")
include(":core:ui")

include(":feature:onboarding")
include(":feature:home")
include(":feature:operations")
include(":feature:stock")
include(":feature:debts")
include(":feature:reports")
include(":feature:settings")
