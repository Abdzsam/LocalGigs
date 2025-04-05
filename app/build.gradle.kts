import java.io.FileInputStream
import java.util.Properties

import com.android.build.api.dsl.Packaging

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.google.gms.google.services)
    alias(libs.plugins.google.android.libraries.mapsplatform.secrets.gradle.plugin)
}

var credntialsPropertiesFile = rootProject.file("gradle.properties")
var credentialsProperties = Properties()
credentialsProperties.load(FileInputStream(credntialsPropertiesFile))

android {
    namespace = "ca.dal.csci3130.g21"
    compileSdk = 35
    buildFeatures {
        buildConfig = true
    }

    defaultConfig {
        applicationId = "ca.dal.csci3130.g21"
        minSdk = 33
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        buildConfigField("String", "PAYPAL_CLIENT_ID", (credentialsProperties["PAYPAL_CLIENT_ID"].toString()))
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
            enableUnitTestCoverage = true
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    buildFeatures {
        viewBinding = true
    }
    packaging {
        resources {
            excludes += "META-INF/INDEX.LIST"
            excludes += "META-INF/DEPENDENCIES"
        }
    }
}

dependencies {

    implementation(libs.appcompat)
    implementation(libs.material)
    implementation(libs.constraintlayout)
    implementation(libs.lifecycle.livedata.ktx)
    implementation(libs.lifecycle.viewmodel.ktx)
    implementation(libs.navigation.fragment)
    implementation(libs.navigation.ui)
    implementation(libs.firebase.database)
    implementation(libs.firebase.auth)
    implementation(libs.play.services.location)
    implementation(libs.activity)
    implementation(libs.preference)
    implementation(libs.uiautomator)
    implementation(libs.play.services.maps)
    implementation(libs.flexbox)

    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.firestore)
    implementation(libs.firebase.auth.v2320)
    implementation(libs.androidx.swiperefreshlayout)

    //Notification
    implementation("com.google.firebase:firebase-messaging:24.1.1")
    implementation("com.firebase:geofire-android:3.2.0")
    implementation("com.google.auth:google-auth-library-oauth2-http:1.22.0")

    //Notification
    implementation("com.google.firebase:firebase-messaging:24.1.1")
    implementation("com.firebase:geofire-android:3.2.0")

    //maps
    implementation (libs.play.services.maps.v1900);
    implementation (libs.play.services.location.v2110);
    implementation (libs.android.maps.utils)
    implementation(libs.volley);
    implementation(libs.androidx.legacy.support.v4)
    implementation(libs.androidx.recyclerview);

    implementation(libs.paypal.android.sdk)
    implementation(libs.converter.gson)

    testImplementation(libs.junit)
    testImplementation(libs.core)
    testImplementation(libs.rules)
    testImplementation (libs.mockito.core)
    androidTestImplementation(libs.ext.junit)
    androidTestImplementation(libs.espresso.core)
    androidTestImplementation(libs.espresso.core)
    androidTestImplementation(libs.ext.junit)
    androidTestImplementation(libs.rules)
    androidTestImplementation(libs.espresso.intents)
    androidTestImplementation (libs.mockito.android)

}