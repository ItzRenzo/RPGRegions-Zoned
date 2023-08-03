java {
    disableAutoTargetJvm()
}

repositories {
    maven {
        name = "papermc"
        url = uri("https://repo.papermc.io/repository/maven-public/")
    }
}

dependencies {
    compileOnly(project(":api"))

    compileOnly("dev.folia:folia-api:1.20.1-R0.1-SNAPSHOT")
}
