import dev.lambdaurora.mcdev.api.McVersionLookup

plugins {
	id("create_x_lambdynamiclights")
	alias(libs.plugins.licenser)
}

val baseVersion = project.property("mod_version").toString()
val modNamespace = project.property("mod_namespace").toString();
val mcVersion = libs.versions.minecraft.get()
version = "${baseVersion}+${McVersionLookup.getVersionTag(mcVersion)}"
val javaVersion = Integer.parseInt(project.property("java_version").toString())

if (!(System.getenv("CURSEFORGE_TOKEN") != null
			|| System.getenv("MODRINTH_TOKEN") != null
			|| System.getenv("LDL_MAVEN") != null)
) {
	version = (version as String) + "-local"
}

repositories {
	mavenCentral()
	maven {
		name = "Gegy"
		url = uri("https://maven.gegy.dev")
		content {
			includeGroupAndSubgroups("dev.lambdaurora")
			includeGroup("io.github.queerbric")
		}
	}
	maven {
		url = uri("https://mvn.devos.one/releases")
		content {
			includeGroup("io.github.fabricators_of_create.Porting-Lib")
		}
	}
	maven {
		url = uri("https://mvn.devos.one/snapshots")
		content {
			includeGroupAndSubgroups("com.simibubi.create")
			includeGroup("com.tterrag.registrate_fabric")
			includeGroup("io.github.fabricators_of_create.Porting-Lib")
			includeGroupAndSubgroups("io.github.tropheusj")
		}
	}
	maven {
		url = uri("https://maven.jamieswhiteshirt.com/libs-release")
		content {
			includeGroup("com.jamieswhiteshirt")
		}
	}
}

dependencies {
	minecraft(libs.minecraft)
	mappings(loom.layered {
		officialMojangMappings()
		// Parchment is currently broken when used with the hacked mojmap layer due to remapping shenanigans.
		//parchment("org.parchmentmc.data:parchment-${Constants.getMcVersionString()}:${libs.versions.mappings.parchment.get()}@zip")
		mappings("dev.lambdaurora:yalmm:${libs.versions.minecraft.get()}+build.${libs.versions.mappings.yalmm.get()}")
	})
	modImplementation(libs.fabric.loader)
	modImplementation(libs.fabric.api)
	modCompileOnly(libs.lambdynamiclights.api)
	modLocalRuntime(libs.lambdynamiclights.runtime)
	modCompileOnly(libs.create.v5) {
		exclude(group = "com.jozufozu.flywheel")
		exclude(group = "fuzs.forgeconfigapiport")
	}
}

lambdamcdev {
	namespace = modNamespace
	manifests {
		fmj {
			val sourcesLink = project.property("mod_sources_link").toString()

			this.withName(project.property("mod_name").toString())
			this.withDescription(project.property("mod_description").toString())
			this.withContact {
				it.withSources(sourcesLink)
					.withIssues("$sourcesLink/issues")
			}
			this.withLicense(project.property("mod_license").toString())
			this.withIcon("assets/$modNamespace/icon.png")
			this.withEnvironment("client")
			this.withEntrypoints(
				"lambdynlights:initializer",
				"dev.lambdaurora.lambdynamiclights.create.CreateDynamicLights"
			)
			this.withDepend("fabricloader", ">=${libs.versions.fabric.loader.get()}")
			this.withDepend("minecraft", project.property("fabric_mc_constraints").toString())
			this.withDepend("lambdynlights", ">=${libs.versions.lambdynamiclights.get()}")
			this.withDepend("java", ">=${javaVersion}")
			this.withModMenu {
				it.withCurseForge("https://www.curseforge.com/minecraft/mc-mods/create_x_lambdynamiclights")
					.withDiscord("https://discord.lambdaurora.dev/")
					.withGitHubReleases("$sourcesLink/releases")
					.withModrinth("https://modrinth.com/mod/create_x_lambdynamiclights")
					.withLink("modmenu.bluesky", "https://bsky.app/profile/lambdaurora.dev")
					.withLink("modmenu.donate", "https://donate.lambdaurora.dev/")
			}
		}
	}
}

java {
	sourceCompatibility = JavaVersion.toVersion(javaVersion)
	targetCompatibility = JavaVersion.toVersion(javaVersion)

	withSourcesJar()
}

tasks.withType<JavaCompile>().configureEach {
	options.encoding = "UTF-8"

	options.release.set(javaVersion)
}

loom {
	@Suppress("UnstableApiUsage")
	mixin {
		useLegacyMixinAp = false
	}
}

tasks.jar {
	inputs.property("namespace", modNamespace)

	from(file("LICENSE")) {
		rename { "${it}_${inputs.properties["namespace"]}" }
	}
}

tasks.getByName("sourcesJar").dependsOn("generateFmj")

license {
	rule(file("metadata/HEADER"))
}
