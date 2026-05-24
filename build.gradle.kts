plugins {
    id("java")
    id("org.flywaydb.flyway") version "12.6.2"
}

group = "org.example"
version = "1.0-SNAPSHOT"

repositories {
    mavenCentral()
}

dependencies {
    implementation("com.h2database:h2:2.4.240")
    implementation("org.flywaydb:flyway-core:12.6.2")
    testImplementation(platform("org.junit:junit-bom:5.10.0"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testImplementation("com.h2database:h2:2.4.240")
    testImplementation("org.flywaydb:flyway-core:12.6.2")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

tasks.test {
    useJUnitPlatform()
}

flyway {
    url = "jdbc:h2:file:~/my_db"
    user = "sa"
    password = ""
    cleanDisabled = false
}