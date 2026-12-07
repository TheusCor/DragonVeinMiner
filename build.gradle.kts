plugins {
    java
    id("com.gtnewhorizons.retrofuturagradle") version "2.0.2"
}
group = "br.dragon.veinminer"
version = "0.1.0"
java { toolchain { languageVersion.set(JavaLanguageVersion.of(8)) } }
minecraft { mcVersion.set("1.7.10") }
