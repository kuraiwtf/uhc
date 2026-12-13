plugins {
  id("uhc.java-library-conventions")
  alias(libs.plugins.shadow)
}

dependencies {
  implementation(project(":api"))
  compileOnly(libs.apollo.api)
  annotationProcessor(libs.lombok)
  compileOnly(libs.packetevents.spigot)
  compileOnly(libs.paper.api)
}

tasks {
  withType<JavaCompile> {
    options.encoding = "UTF-8"
  }

  processResources {
    filteringCharset = "UTF-8"
    filesMatching("plugin.yml") {
      expand("version" to project.version)
    }
  }

  shadowJar {
    archiveFileName.set("${rootProject.name}-${project.name}.jar")
  }

  build {
    dependsOn(shadowJar)
  }
}
