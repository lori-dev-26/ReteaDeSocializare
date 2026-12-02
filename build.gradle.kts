plugins {
    application
    // Lab 7: pluginul JavaFX
    id("org.openjfx.javafxplugin") version "0.1.0"
}

repositories {
    mavenCentral()
}

dependencies {
    implementation("org.postgresql:postgresql:42.7.7")
}

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(21)
    }
}

// Lab 7: modulele JavaFX folosite
javafx {
    version = "21.0.6"
    modules("javafx.controls", "javafx.fxml")
}

application {
    // Lab 7: pornim din modulul din module-info.java
    mainModule = "socialnetwork"
    mainClass = "app.StartApplication"
}
