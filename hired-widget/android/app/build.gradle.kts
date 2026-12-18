import java.util.Properties

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

val props = Properties().apply {
    val f = rootProject.file("local.properties")
    if (f.exists()) f.inputStream().use { load(it) }
}
fun p(k: String) = (props.getProperty(k) ?: "").replace("\"", "")

android {
    namespace = "com.ilf.hiredwidget"
    compileSdk = 35
    defaultConfig {
        applicationId = "com.ilf.hiredwidget"
        minSdk = 26
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"
        buildConfigField("String", "DATA_URL", "\"${p("widget.url")}\"")
        buildConfigField("String", "TOKEN", "\"${p("widget.token")}\"")
        buildConfigField("String", "OPEN_URL", "\"${p("widget.open").ifEmpty { "https://claude.ai/artifact/2vvUmFQ49Wqd6N4orBoCX1" }}\"")
    }
    buildFeatures { buildConfig = true }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
}
