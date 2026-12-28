import org.springframework.boot.gradle.plugin.SpringBootPlugin
import org.springframework.boot.gradle.tasks.run.BootRun

plugins {
    java
    id("org.springframework.boot")
}

java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}

tasks.withType<JavaCompile> {
    options.encoding = "UTF-8"
}

dependencies {
    implementation(platform(SpringBootPlugin.BOM_COORDINATES))
    implementation(project(":core"))
    implementation("org.springframework.boot:spring-boot-starter-web")
    implementation("org.springframework.boot:spring-boot-starter-thymeleaf")
    implementation("com.google.firebase:firebase-admin:9.8.0")
}

// ./gradlew :web:bootRun -Pemulatore usa solo gli emulatori Firebase locali
tasks.named<BootRun>("bootRun") {
    if (project.hasProperty("emulatore")) {
        environment("SPRING_PROFILES_ACTIVE", "emulatore")
        environment("FIRESTORE_EMULATOR_HOST", "127.0.0.1:8080")
        environment("FIREBASE_AUTH_EMULATOR_HOST", "127.0.0.1:9099")
    }
}
