plugins {
    java
    id("org.springframework.boot") version "3.5.6"
    id("io.spring.dependency-management") version "1.1.7"
}

group = "be.kdg.integration3"
version = "0.0.1-SNAPSHOT"
description = "Pawth"

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(21)
    }
}


configurations {
    compileOnly {
        extendsFrom(configurations.annotationProcessor.get())
    }
}

repositories {
    mavenCentral()
    maven {
        url = uri("https://jitpack.io")
    }
}

dependencies {
    implementation("org.springframework.boot:spring-boot-starter-data-jpa")
    implementation("org.springframework.boot:spring-boot-starter-thymeleaf")
    implementation("nz.net.ultraq.thymeleaf:thymeleaf-layout-dialect")
    implementation("org.springframework.boot:spring-boot-starter-web")
    implementation("tech.units:indriya:2.2")
    compileOnly("org.projectlombok:lombok")
    runtimeOnly("org.postgresql:postgresql")
    annotationProcessor("org.projectlombok:lombok")
    testImplementation("org.springframework.boot:spring-boot-starter-test")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
    implementation("org.springframework.boot:spring-boot-starter-validation")
    implementation("org.springframework.boot:spring-boot-starter-security")
    testImplementation("io.cucumber:cucumber-java:6.10.4")
    testImplementation("net.java.dev.jna:jna-platform:5.13.0")
    implementation("com.github.openstreetmap:osmosis:0.48.3")
    implementation("org.openstreetmap.osmosis:osmosis-osm-binary:0.48.3")
    implementation ("com.microsoft.onnxruntime:onnxruntime:1.18.0")

}

tasks.withType<Test> {
    useJUnitPlatform()
}
