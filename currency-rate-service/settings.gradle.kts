rootProject.name = "currency-rate-service"

dependencyResolutionManagement {
    versionCatalogs {
        create("libs") {
            from(files("../_gradle/libs.versions.toml"))
        }
    }
}