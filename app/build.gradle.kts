plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "com.example.chessadvisor"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.example.chessadvisor"
        minSdk = 24
        targetSdk = 35
        versionCode = 7
        versionName = "1.5"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
        debug {
            // גרסת הבדיקה מותקנת לצד הגרסה שפורסמה
            applicationIdSuffix = ".debug"
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }

    packaging {
        jniLibs {
            // חובה: גורם לאנדרואיד לחלץ את libstockfish.so לתיקייה שממנה אפשר להריץ אותו
            useLegacyPackaging = true
            // libstockfish.so הוא קובץ הרצה ולא ספרייה אמיתית, אז לא מנסים "לנקות" אותו
            keepDebugSymbols += "**/libstockfish.so"
        }
    }
}

dependencies {
    implementation(libs.appcompat)
    implementation(libs.material)
    implementation(libs.activity)
    implementation(libs.constraintlayout)

    // ספריית חוקי השחמט (מהלכים חוקיים, מט, FEN)
    implementation("com.github.bhlangonijr:chesslib:1.3.3")

    testImplementation(libs.junit)
    androidTestImplementation(libs.ext.junit)
    androidTestImplementation(libs.espresso.core)
}
