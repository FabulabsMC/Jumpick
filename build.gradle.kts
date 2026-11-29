plugins {
    id("java")
    application
    id("com.gradleup.shadow") version "9.5.+"
}

group = "de.overcooked_industries"
version = "1.0.0"

repositories {
    mavenCentral()
}

dependencies {
    implementation("org.ow2.asm:asm:9.11.1")
    implementation("com.google.code.gson:gson:2.8.9")
}

application {
    mainClass = "Main"
}

tasks.test {
    useJUnitPlatform()
}