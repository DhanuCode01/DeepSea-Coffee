plugins {
    alias(libs.plugins.android.application)
    id("com.google.gms.google-services")

    // Applies the Kotlin Parcelize plugin.
    // Automatically generates Parcelable implementation code for Kotlin classes
    // annotated with @Parcelize, allowing objects such as User to be passed
    // between Activities through Intents.
    alias(libs.plugins.kotlin.parcelize)
}

android {
    namespace = "com.example.login_page"
    compileSdk {
        version = release(36) {
            minorApiLevel = 1
        }
    }

    defaultConfig {
        applicationId = "com.example.login_page"
        minSdk = 24
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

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
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.material)
    implementation(libs.androidx.activity)
    implementation(libs.androidx.constraintlayout)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    implementation(platform("com.google.firebase:firebase-bom:34.18.0"))
    implementation("com.google.android.material:material:1.13.0")

    // Import the BoM for the Firebase platform
    implementation(platform("com.google.firebase:firebase-bom:34.19.0"))

    // Add the dependency for the Firebase Authentication library
    // When using the BoM, you don't specify versions in Firebase library dependencies
        implementation("com.google.firebase:firebase-auth")

    // Declare the dependency for the Cloud Firestore library
    // When using the BoM, you don't specify versions in Firebase library dependencies
    implementation("com.google.firebase:firebase-firestore")


    // Glide library for loading and displaying images.
    dependencies {
        implementation("com.github.bumptech.glide:glide:4.16.0")
        annotationProcessor("com.github.bumptech.glide:compiler:4.16.0")
    }

    // Add the Cloudinary Android SDK dependency.
    // This library allows the application to upload images
    // and manage media using Cloudinary.
    implementation("com.cloudinary:cloudinary-android:3.1.2")

    // RecyclerView for displaying product cards
    implementation("androidx.recyclerview:recyclerview:1.4.0")

    //Image slider
    implementation("androidx.viewpager2:viewpager2:1.1.0")

    //Admin SideNavigator
    implementation("androidx.drawerlayout:drawerlayout:1.2.0")
}