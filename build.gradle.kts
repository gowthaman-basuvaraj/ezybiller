val kotlin_version: String by project
val logback_version: String by project

plugins {
    application
    kotlin("jvm") version "1.7.0"
    kotlin("kapt") version "1.7.0"
    id("io.ebean") version "13.6.3"
    id("com.github.johnrengelman.shadow") version "7.1.2"
}

group = "ezybiller"
version = "0.0.1"

application {
    mainClass.set("ezybiller.Application")
}

kapt {
    useBuildCache = false
}



repositories {
    mavenCentral()
    maven("https://maven.basuvaraj.com/releases"){
        credentials {
            username = "gowthamanb"
            password = "gngBr00k"
        }
    }
}

dependencies {
    implementation("ch.qos.logback:logback-classic:$logback_version")
    implementation("io.ebean:ebean:13.6.3")
    implementation("io.ebean:ebean-migration:13.6.0")
    implementation("io.ebean:ebean-ddl-generator:13.6.4")
    implementation("com.fasterxml.jackson.module:jackson-module-kotlin:2.13.3")
    implementation("com.fasterxml.jackson.core:jackson-databind:2.13.3")
    implementation("com.fasterxml.jackson.core:jackson-annotations:2.13.3")
    implementation("com.fasterxml.jackson.datatype:jackson-datatype-jsr310:2.13.3")
    implementation("org.aeonbits.owner:owner-java8:1.0.12")
    implementation("com.github.ajalt.clikt:clikt:3.5.0")

    implementation("jakarta.xml.bind:jakarta.xml.bind-api:2.3.3")
    implementation("org.glassfish.jaxb:jaxb-runtime:2.3.3")
    implementation("io.javalin:javalin:4.6.3")
    implementation("io.jsonwebtoken:jjwt-api:0.11.5")
    implementation("io.jsonwebtoken:jjwt-impl:0.11.5")
    implementation("io.jsonwebtoken:jjwt-jackson:0.11.5")
    implementation("redis.clients:jedis:4.2.3")
    implementation("org.apache.httpcomponents:httpclient:4.5.13")
    implementation("org.postgresql:postgresql:42.3.6")
    implementation("gowthaman.info:javalin-vue-reload:1.0.1")
    implementation("org.threeten:threeten-extra:1.7.0")

    // query bean generation
    kapt("io.ebean:kotlin-querybean-generator:13.6.3")

}