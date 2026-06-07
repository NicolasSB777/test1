// Top-level build file where you can add configuration options common to all sub-projects/modules.
plugins {
    alias(libs.plugins.android.application) apply false
    // Adicione esta linha logo abaixo para registrar o leitor do google-services:
    id("com.google.gms.google-services") version "4.4.2" apply false
}