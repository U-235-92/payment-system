rootProject.name = "fake-payment-provider-service"

dependencyResolutionManagement {
    versionCatalogs {
        create("libs") {
            from(files("../_gradle/libs.versions.toml"))
        }
    }
}