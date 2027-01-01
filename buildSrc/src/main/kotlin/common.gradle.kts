plugins {
    `java-library`
    kotlin("jvm")
    jacoco
}

group = "io.github.hero_premium"
version = "v0.2.0"

repositories {
    mavenCentral()
}

val minJava = 25
if (JavaVersion.current() < JavaVersion.toVersion(minJava)) {
    throw GradleException("AI-GUI needs JDK $minJava or newer (found ${JavaVersion.current()}).")
}

jacoco {
    toolVersion = "0.8.15"
}

dependencies {
    testImplementation(platform("org.junit:junit-bom:6.0.0"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testImplementation(kotlin("test"))
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
    implementation("com.google.code.gson:gson:2.14.0")
    implementation("org.springframework.boot:spring-boot-starter-web")
    implementation(platform("org.springframework.boot:spring-boot-dependencies:4.1.1"))
    compileOnly("org.jetbrains:annotations:26.1.0")
}

kotlin {
    jvmToolchain(minJava)
}

tasks.test {
    useJUnitPlatform()
    finalizedBy(tasks.jacocoTestReport)
}

tasks.jacocoTestReport {
    dependsOn(tasks.test)
    reports {
        html.required = true
        xml.required = true
    }
}