if (providers.gradleProperty("gemrender.run").orNull != "false") {
    apply(from = rootProject.file("../Golem-Core/gradle/mod/gemrender-local.gradle.kts"))
    repositories {
        exclusiveContent {
            forRepository { maven("https://cursemaven.com") { name = "CurseMaven" } }
            filter { includeGroup("curse.maven") }
        }
        maven("https://maven.createmod.net") {
            name = "CreateMod"
            content { includeGroup("dev.engine-room.flywheel") }
        }
    }
    val runtimeConfiguration = extra["golem.build.gemrender.runtimeConfiguration"] as String
    val gemRender = extra.properties["golem.gemrender.local"]
        ?: property("deps.gemrender").toString().takeIf { it.isNotBlank() }?.let { "curse.maven:gemrender-1735539:$it" }
    if (gemRender != null) dependencies.add(runtimeConfiguration, gemRender)
    if (project.name == "1.21.11-fabric" && gemRender != null) {
        val jar = configurations.detachedConfiguration(dependencies.create(gemRender)).apply { isTransitive = false }
        val libs = zipTree(jar.singleFile).matching {
            include("META-INF/jars/*.jar")
            exclude("META-INF/jars/fabric-*.jar")
        }
        dependencies.add("runtimeOnly", files(libs))
    }
    val flywheel = (findProperty("deps.gemrender_flywheel") as String?)?.takeIf { it.isNotBlank() }
    if (flywheel != null) {
        val minecraft = project.name.substringBefore('-')
        dependencies.add(runtimeConfiguration, "dev.engine-room.flywheel:flywheel-fabric-$minecraft:$flywheel")
    }
}
