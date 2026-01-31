plugins {
    java
    application
    id("com.github.johnrengelman.shadow") version "8.1.1"
}

group = "de.tum.cit.fop.mazeserver"
version = "1.0"

repositories {
    mavenCentral()
}

dependencies {
    implementation(project(":network"))
}

tasks.distZip {
    enabled = false
}

tasks.distTar {
    enabled = false
}
application {
    mainClass.set("de.tum.cit.fop.mazeserver.Main")
}

tasks.shadowJar {
    archiveClassifier.set("")
}
