plugins {
    id("common")
    id("application")
    id("org.springframework.boot")
}

dependencies {
    implementation(project(":sqlite"))
}

application {
    mainClass.set("io.github.hero_premium.program.Main")
}