plugins {
  id("uhc.maven-publishing-conventions")
}

java {
  toolchain { languageVersion = JavaLanguageVersion.of(25) }

  withSourcesJar()
  withJavadocJar()
}

val menuApiJar = file("../libs/MenuAPI-core-1.5.5.jar")

dependencies {
  api(libs.bundles.jackson)
  api(libs.bundles.i18n4j) {
    exclude(group = "net.kyori")
  }
  compileOnlyApi(libs.apollo.api)
  compileOnlyApi(files(menuApiJar))
  api(libs.entity.lib)
  api(libs.actionbar.api)
  compileOnlyApi(libs.lombok)
  api(libs.fastutil)
  annotationProcessor(libs.lombok)
  compileOnly(libs.packetevents.spigot)
  compileOnly(libs.paper.api)
}

tasks.jar {
  from(zipTree(menuApiJar)) {
    exclude("META-INF/**")
  }
}

publishing {
  publications {
    create<MavenPublication>("maven") {
      from(components["java"])

      groupId = project.group.toString()
      artifactId = "${rootProject.name}-${project.name}"
      version = project.version.toString()
    }
  }
}
