rootProject.name = "create_x_lambdynamiclights"

pluginManagement {
	repositories {
		gradlePluginPortal()
		maven {
			name = "Fabric"
			url = uri("https://maven.fabricmc.net/")
		}
		maven {
			name = "Gegy"
			url = uri("https://maven.gegy.dev/releases/")
			content {
				includeGroupAndSubgroups("dev.lambdaurora")
			}
		}
	}
}

includeBuild("build_logic")
