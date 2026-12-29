import org.gradle.api.attributes.java.TargetJvmVersion
import java.util.jar.JarFile
import org.gradle.api.tasks.compile.JavaCompile

plugins {
    java
    id("com.gradleup.shadow") version "8.3.6"
}

group = "me.sedattr.deluxebazaar"
version = "10.6"

// The plugin itself targets Java 17 bytecode (see pom.xml history:
// maven.compiler.release=17). We intentionally do NOT pin a Gradle
// toolchain: the Spigot 26.x API is compiled for a newer JDK, so the
// build must run on JDK 21+ (CI uses Temurin 21) while still emitting
// Java 17 class files via --release (below).
//
// targetCompatibility is 21 (not 17) on purpose: several provided APIs
// (eco, EcoItems, ...) publish Gradle module metadata declaring
// "compatible with JVM 21+", and Gradle's variant selection refuses
// them for a Java 17 target. Maven ignored that metadata; Gradle
// does not. The shipped bytecode is still Java 17 thanks to --release.
java {
    sourceCompatibility = JavaVersion.VERSION_21
    targetCompatibility = JavaVersion.VERSION_21
}

tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"
    options.release.set(17)
}

// Gradle derives the requested TargetJvmVersion from --release (17),
// which makes variant selection reject JVM-21 libraries such as eco
// ("only compatible with JVM runtime version 21 or newer") - Maven
// simply ignored that metadata. Request JVM 21 for resolution; the
// emitted bytecode stays at 17 via --release above.
configurations.configureEach {
    attributes {
        attribute(TargetJvmVersion.TARGET_JVM_VERSION_ATTRIBUTE, 21)
    }
    resolutionStrategy {
        // Pin libreforge to the version EcoItems 5.59.2 was built
        // against (the old system-scoped jar): newer libreforge
        // releases moved/removed com.willfp.libreforge.Holder, which
        // EcoItem implements, and Gradle would otherwise pick the
        // newest transitive libreforge (via eco) and fail compilation
        // with "cannot access Holder".
        force("com.willfp:libreforge:4.73.0")
    }
}

// ---------------------------------------------------------------------------
// RoyaleEconomy compile-time stubs.
// RoyaleEconomy has no public Maven artifact ("no maven import, you will
// have to manually add it" - upstream docs), which is why pom.xml used a
// system-scoped local jar. To make the build reproducible in CI we compile
// against minimal stub sources in api-stubs/ that mirror the upstream
// signatures (verified against qKing12/RoyaleEconomy). The stubs are
// compileOnly: they are NOT packaged into the plugin jar, the real classes
// are provided by the RoyaleEconomy plugin at runtime (softdepend).
// ---------------------------------------------------------------------------
// (Inherits the project's Java 21 source/target compatibility by convention.)
val apiStubs = sourceSets.create("apiStubs") {
    java.srcDir("api-stubs/src/main/java")
}

repositories {
    mavenCentral()

    maven { name = "spigot-repo"; url = uri("https://hub.spigotmc.org/nexus/content/repositories/snapshots/") }
    maven { name = "papermc"; url = uri("https://repo.papermc.io/repository/maven-public/") }
    maven { name = "wesjd"; url = uri("https://mvn.wesjd.net/") }
    maven { name = "auxilor-repo"; url = uri("https://repo.auxilor.io/repository/maven-public/") }
    maven { name = "nightexpress-releases"; url = uri("https://repo.nightexpressdev.com/releases") }
    maven { name = "placeholderapi"; url = uri("https://repo.extendedclip.com/content/repositories/placeholderapi/") }
    maven { name = "codemc-repo"; url = uri("https://repo.codemc.io/repository/maven-public/") }
    maven { name = "codemc-snapshots"; url = uri("https://repo.codemc.io/repository/maven-snapshots/") }
    maven { name = "jitpack.io"; url = uri("https://jitpack.io") }
    maven { name = "phoenix"; url = uri("https://nexus.phoenixdevt.fr/repository/maven-public/") }
    maven { name = "dmulloy2-repo"; url = uri("https://repo.dmulloy2.net/repository/public/") }
    maven { name = "techscode"; url = uri("https://repo.techscode.com/repository/techscode-apis/") }
    // Formerly local (system-scoped) jars from libraries/, now resolved
    // from their public repositories:
    maven { name = "rosewood-repo"; url = uri("https://repo.rosewooddev.io/repository/public/") } // PlayerPoints
    maven { name = "edlicense-repo"; url = uri("https://repo.edlicense.com/repository/maven-releases/") } // EdPrison
    maven { name = "splugins-repository-releases"; url = uri("https://repo.ssomar.com/releases") } // SCore / ExecutableItems
    maven { name = "lumine-repo"; url = uri("https://mvn.lumine.io/repository/maven-public/") } // MythicLib
}

dependencies {
    add("apiStubsCompileOnly", "org.spigotmc:spigot-api:26.3-R0.1-SNAPSHOT")
    compileOnly(apiStubs.output)

    // Server API and soft-dependency integrations (provided at runtime
    // by the respective plugins, like Maven's provided scope before).
    compileOnly("org.spigotmc:spigot-api:26.3-R0.1-SNAPSHOT")
    compileOnly("me.clip:placeholderapi:2.12.3")
    compileOnly("com.willfp:eco:2026.49")
    compileOnly("com.willfp:EcoItems:5.59.2")
    // EcoItem implements libreforge's Holder, so javac needs libreforge
    // on the compile classpath even though no DeluxeBazaar source
    // imports it directly (this was the old system-scoped jar).
    compileOnly("com.willfp:libreforge:4.73.0")
    compileOnly("com.arcaniax:HeadDatabase-API:1.3.2")
    compileOnly("com.github.MilkBowl:VaultAPI:1.7.1")
    compileOnly("net.Indyuce:MMOItems-API:6.10.1-SNAPSHOT")
    compileOnly("com.github.angeschossen:LandsAPI:7.25.4")
    compileOnly("me.TechsCode:UltraEconomyAPI:1.1.2")
    compileOnly("io.lumine:MythicLib-dist:1.7.1-SNAPSHOT")
    compileOnly("org.black_ixx:playerpoints:3.2.2")
    compileOnly("com.ssomar:SCore:5.26.12.28")
    compileOnly("com.edwardbelt:edprison:5.6")
    compileOnly("com.github.Realizedd:TokenManager:3.2.4") {
        isTransitive = false
    }

    // Bundled into the plugin jar via shadowJar (relocated below),
    // mirrors the compile-scope dependencies of the old pom.xml.
    implementation("de.rapha149.signgui:signgui:2.5.4")
    implementation("net.wesjd:anvilgui:1.10.13-SNAPSHOT")
    implementation("de.tr7zw:item-nbt-api:2.16.1")
    implementation("net.objecthunter:exp4j:0.4.8")

    // Lombok (@Getter/@Setter all over the codebase).
    compileOnly("org.projectlombok:lombok:1.18.48")
    annotationProcessor("org.projectlombok:lombok:1.18.48")
    testAnnotationProcessor("org.projectlombok:lombok:1.18.48")

    // NOTE: JUnit 5.11.x is used instead of the pom's 6.1.3 because the
    // Gradle 8.10 test worker fully supports the JUnit Platform 5.11
    // launcher line, while JUnit Platform 6.x needs a newer Gradle.
    // The tests only use stable Jupiter APIs, so sources are unchanged.
    testImplementation("org.junit.jupiter:junit-jupiter:5.11.4")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher:5.11.4")
}

tasks.withType<Test>().configureEach {
    useJUnitPlatform()
    testLogging {
        events("passed", "failed", "skipped")
    }
}

// The plain jar is useless without the shaded libraries - only the
// shadow jar is shipped (build/libs/DeluxeBazaar-10.6.jar).
tasks.named("jar") {
    enabled = false
}

tasks.shadowJar {
    archiveClassifier.set("")

    // Same relocations as maven-shade-plugin in the old pom.xml.
    relocate("de.tr7zw.changeme.nbtapi", "me.sedattr.deluxebazaar.nbtapi")
    relocate("net.wesjd.anvilgui", "me.sedattr.deluxebazaar.anvilgui")
    relocate("de.rapha149.signgui", "me.sedattr.deluxebazaar.signgui")
    relocate("net.objecthunter.exp4j", "me.sedattr.deluxebazaar.exp4j")

    exclude(
        "META-INF/MANIFEST.MF",
        "META-INF/*.SF",
        "META-INF/*.DSA",
        "META-INF/*.RSA",
        "META-INF/INDEX.LIST"
    )
    mergeServiceFiles()
}

// `./gradlew build` produces the shaded plugin jar as well.
tasks.named("build") {
    dependsOn(tasks.shadowJar)
}

// TEMPORARY diagnostic (removed once EcoItems/libreforge resolves):
// lists the resolved eco/libreforge jars and whether they contain
// com/willfp/libreforge/Holder.
tasks.register("probeEcoLibs") {
    doLast {
        println("PROBE START")
        val resolved = try {
            configurations.named("compileClasspath").get().resolve()
        } catch (e: Exception) {
            println("PROBE ERR-RESOLVE ${e.message}")
            emptySet<File>()
        }
        resolved.forEach { f ->
            if (f.name.contains("libreforge") || f.name.contains("EcoItems") || f.name.startsWith("eco-")) {
                println("PROBE FILE ${f.name} ${f.absolutePath}")
                try {
                    JarFile(f).use { jar ->
                        val names = jar.entries().toList().map { it.name }
                        val holders = names.filter { it.contains("Holder") || it.contains("EcoItem") }
                        println("PROBE ENTRIES total=${names.size} matches=$holders")
                        println("PROBE LIBREFORGE-PKG=${names.count { it.startsWith("com/willfp/libreforge/") }} ECO-PKG=${names.count { it.startsWith("com/willfp/eco") }}")
                    }
                } catch (e: Exception) {
                    println("PROBE ERR ${f.name}: ${e.message}")
                }
            }
        }
        println("PROBE DONE")
    }
}
