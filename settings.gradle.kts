rootProject.name = "diabot"
include("bot", "utilities", "nightscout-api", "bg-graph")

dependencyResolutionManagement {
    repositories {
        mavenCentral()
        maven("https://jitpack.io")
        maven("https://m2.chew.pro/releases")
    }
}
