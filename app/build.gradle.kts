// LightningOS: Gradle build for testing on any phone. The ROM still builds from Android.bp.
plugins {
    alias(libs.plugins.android.application)
}

val srcManifest = rootProject.file("AndroidManifest.xml")
val devManifest = file("build-manifest/AndroidManifest.xml")
devManifest.parentFile.mkdirs()
devManifest.writeText(
    srcManifest.readText()
        .replace(Regex("\\s+package=\"[^\"]+\""), "")
        .replace(Regex("<uses-sdk[^>]*/>"), "")
        .replace(Regex("<original-package[^>]*/>"), "")
        // test builds show crashes on screen (app/devsrc)
        .replace("</application>", """
        <provider android:name="com.android.gallery3d.dev.CrashInstaller"
            android:authorities="com.android.gallery3d.dev.crash" android:exported="false"
            android:initOrder="1000" />
        <activity android:name="com.android.gallery3d.dev.CrashActivity" android:process=":crash"
            android:exported="false" android:theme="@android:style/Theme.Material.NoActionBar" />
    </application>""")
)

android {
    namespace = "com.android.gallery3d"
    compileSdk = 36
    defaultConfig {
        applicationId = "com.android.gallery3d"
        minSdk = 31
        // same as the ROM build, so the app keeps its old storage access
        targetSdk = 29
        versionCode = 40001
        versionName = "1.1.40001-lightning"
        ndk {
            abiFilters += listOf("arm64-v8a")
        }
    }
    buildTypes {
        getByName("debug") { applicationIdSuffix = ".dev" }
    }
    sourceSets.getByName("main") {
        java.srcDir("../src")
        java.srcDir("../src_pd")
        java.srcDir("../gallerycommon/src")
        java.srcDir("devsrc")
        res.srcDir("../res")
        manifest.srcFile(devManifest)
    }
    externalNativeBuild {
        cmake {
            path = file("CMakeLists.txt")
        }
    }
    useLibrary("org.apache.http.legacy")
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    lint {
        abortOnError = false
        checkReleaseBuilds = false
    }
    packaging {
        resources.excludes += listOf("META-INF/*")
    }
}

dependencies {
    // line up the Kotlin libraries the AndroidX libraries pull in
    implementation(platform("org.jetbrains.kotlin:kotlin-bom:1.8.22"))
    implementation("com.google.android.material:material:1.12.0")
    implementation("androidx.annotation:annotation:1.8.2")
    implementation("androidx.fragment:fragment:1.8.3")
    implementation("androidx.heifwriter:heifwriter:1.0.0")
    implementation("androidx.legacy:legacy-support-core-ui:1.0.0")
    implementation("androidx.core:core:1.13.1")
    implementation("androidx.legacy:legacy-support-v13:1.0.0")
    // same libraries the ROM uses (external/xmp_toolkit and external/mp4parser)
    implementation("com.adobe.xmp:xmpcore:5.1.3")
    implementation("com.googlecode.mp4parser:isoparser:1.0.6")
}
