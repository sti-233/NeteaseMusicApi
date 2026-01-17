plugins {
    kotlin("jvm") version "2.1.10"
    application
}

group = "lib.sever.local"
version = "1.0"

repositories {
    mavenCentral()
}

dependencies {
    testImplementation(kotlin("test"))
}

tasks.test {
    useJUnitPlatform()
}
kotlin {
    jvmToolchain(23)
}

application {
    mainClass.set("LocalSever.NeteaseMusicApi.MainKt")
}

tasks.jar {
    manifest {
        attributes["Main-Class"] = "LocalSever.NeteaseMusicApi.MainKt"
    }
    from(configurations.runtimeClasspath.get().map { if (it.isDirectory) it else zipTree(it) }) {
        duplicatesStrategy = DuplicatesStrategy.EXCLUDE
    }
}

dependencies {
    implementation("commons-cli:commons-cli:1.4")
    implementation("com.squareup.retrofit2:retrofit:3.0.0")
    implementation("com.squareup.retrofit2:converter-gson:3.0.0")
    implementation("com.squareup.retrofit2:converter-scalars:3.0.0")
    implementation("com.squareup.okhttp3:okhttp-brotli:5.3.0")
    implementation("org.brotli:dec:0.1.2")
    implementation("org.json:json:20251224")
    implementation("io.coil-kt.coil3:coil-network-okhttp:3.3.0")
}