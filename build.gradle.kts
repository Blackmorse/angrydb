plugins {
    kotlin("jvm") version "2.5.0"
    application
}

repositories {
    mavenCentral()
}

dependencies {
    implementation("io.netty:netty-codec-http:4.2.22.Final")
    implementation("com.sksamuel.hoplite:hoplite-core:3.0.11")

    testImplementation(kotlin("test-junit5"))
    testImplementation(platform("org.junit:junit-bom:6.1.3"))
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

kotlin {
    jvmToolchain(25)
}

application {
    mainClass.set("angrydb.MainKt")
}

tasks.test {
    useJUnitPlatform()
}
