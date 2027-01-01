plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}


rootProject.name = "AI-GUI"

include("core")
include("extensions")
include("sqlite")