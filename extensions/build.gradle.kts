plugins {
    id("common")
    id("org.openjfx.javafxplugin") version "0.1.0"
}

dependencies {
    implementation("org.springframework.boot:spring-boot-starter-websocket")
    implementation("com.ezylang:EvalEx:3.7.0")
    implementation(project(":core"))
    annotationProcessor(project(":core"))
}

jacoco {
    toolVersion = "0.8.15"
}

javafx {
    version = "26.0.2"
    modules = listOf("javafx.controls")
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