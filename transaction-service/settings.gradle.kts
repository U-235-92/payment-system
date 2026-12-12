rootProject.name = "transaction-service"

dependencyResolutionManagement {
    versionCatalogs {
        create("libs") {
            from(files("../_gradle/libs.versions.toml"))
        }
    }
}