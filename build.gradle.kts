plugins {
    id("org.polyfrost.mod")
    kotlin("jvm")
    kotlin("plugin.compose")
}

val polycomposeVersion = polyfrost.prop("deps.polycompose")

polyfrost {
    oneconfig()
    modJson {
        property("polycompose_version", polycomposeVersion)
        optionalMixins("mixins.vanillahud.soundfix.json")
        onlyOn("ornithe") { mixin("mixins.vanillahud.soundfix.json") }
        propOrNull("deps.fabric_api")?.let { fabricApi -> onlyOn("fabric") { depends("fabric-api", ">=$fabricApi") } }
    }
}

dependencies {
    modImplementation("org.polyfrost:polycompose-${sc.current.project}:$polycomposeVersion")
    // kotlinx.serialization comes from Fabric Language Kotlin, which needs no remapping
    implementation("net.fabricmc:fabric-language-kotlin:${polyfrost.prop("deps.fabric_language_kotlin")}")
    // a local SoundFix jar for testing the 1.8.9 closed captions compat in the dev client
    if (sc.current.project.endsWith("-ornithe")) {
        providers.gradleProperty("vanillahud.soundfix").orNull?.let { modRuntimeOnly(files(it)) }
    }
}
