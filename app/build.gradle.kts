/*
 * Copyright (c) 2018.
 *
 * This file is part of MoneyWallet.
 *
 * MoneyWallet is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * MoneyWallet is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with MoneyWallet.  If not, see <http://www.gnu.org/licenses/>.
 */

import java.util.Properties

plugins {
    id("com.android.application")
    id("kotlin-android")
    id("io.gitlab.arturbosch.detekt")
}

detekt {
    toolVersion = "1.23.6"
    config.setFrom(files("${rootProject.projectDir}/config/detekt/detekt.yml"))
    buildUponDefaultConfig = false
    allRules = false
    autoCorrect = false
    ignoreFailures = true
}

android {
    namespace = "com.oriondev.moneywallet"
    compileSdk = 36

    buildFeatures {
        buildConfig = true
        compose = true
    }

    composeOptions {
        kotlinCompilerExtensionVersion = libs.versions.compose.compiler.get()
    }

    androidResources {
        generateLocaleConfig = true
    }

    val localProperties = Properties()
    val localPropertiesFile = rootProject.file("local.properties")
    if (localPropertiesFile.exists()) {
        localPropertiesFile.inputStream().use { localProperties.load(it) }
    }
    val appId = localProperties.getProperty("APPLICATION_ID", "io.github.solomonrajan.cashledger")

    defaultConfig {
        applicationId = appId
        minSdk = 24
        targetSdk = 35
        versionCode = 96
        versionName = "3.0.1"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
        freeCompilerArgs = freeCompilerArgs + listOf(
            "-Xskip-metadata-version-check",
            "-Xjvm-default=all"
        )
    }

    signingConfigs {
        getByName("debug") {
            storeFile = file("debug.keystore")
            storePassword = "android"
            keyAlias = "androiddebugkey"
            keyPassword = "android"
        }
        create("release") {
            // Use the default debug signing config for release as well for now
            // To sign a release build properly, configure a real keystore on CI
        }
    }

    buildTypes {
        getByName("release") {
            signingConfig = signingConfigs.getByName("debug")
            isMinifyEnabled = false
            proguardFiles(getDefaultProguardFile("proguard-android.txt"), "proguard-rules.pro")
            vcsInfo {
                include = false
            }
        }
        getByName("debug") {
            signingConfig = signingConfigs.getByName("debug")
            applicationIdSuffix = ".dev"
            isDebuggable = true
        }
    }

    dependenciesInfo {
        includeInApk = false
        includeInBundle = false
    }

    // One flavor per dimension. The F-Droid recipe builds with gradle: [floss, osm] and copies
    // that list into every new version's build block, so both names stay.
    flavorDimensions += listOf("version", "map")
    productFlavors {
        create("floss") {
            dimension = "version"
        }
        create("osm") {
            dimension = "map"
        }
    }

    lint {
        baseline = file("lint-baseline.xml")
        abortOnError = true
        // A baseline entry matches on the message text, and a MissingTranslation
        // message lists the locales a string is still missing from. Translating one
        // string rewrites that list, so the entry stops matching and the string is
        // reported fresh. At error severity that turns a translation contribution
        // into a red build, so this check reports without failing anything.
        warning += "MissingTranslation"
        // These four ask a Google hosted index whether a dependency is flagged, so
        // their answer can change with no commit here. At error severity that means
        // a build that passed this morning can fail this afternoon on untouched code.
        // The last one is registered but never reported by this version of lint, and
        // is named so that a plugin bump cannot quietly put it back on the wire.
        warning += listOf(
            "PlaySdkIndexVulnerability",
            "PlaySdkIndexNonCompliant",
            "PlaySdkIndexDeprecated",
            "PlaySdkIndexGenericIssues"
        )
        // These three only report that a newer version exists. Each looks that up
        // over the network on every run and writes the answer into its message, so a
        // baseline entry for one stops matching as soon as that project ships.
        // AndroidGradlePluginVersion also sits on the root gradle wrapper, outside
        // this module, which is the one location a baseline cannot record portably.
        disable += listOf("AndroidGradlePluginVersion", "NewerVersionAvailable", "GradleDependency")
    }

    testOptions {
        unitTests {
            isIncludeAndroidResources = true
            all {
                it.maxHeapSize = "2g"
                it.systemProperty("robolectric.dependency.repo.url", "https://repo1.maven.org/maven2/")
                it.systemProperty("robolectric.dependency.repo.id", "central")
            }
        }
    }
}

configurations.all {
    exclude(group = null, module = "commons-logging")
}

dependencies {
    add("detektPlugins", libs.detekt.formatting)
    val composeBom = platform(libs.androidx.compose.bom)
    implementation(composeBom)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.activity)
    implementation(libs.androidx.annotation)
    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.biometric)
    implementation(libs.androidx.cardview)
    implementation(libs.androidx.collection)
    implementation(libs.androidx.constraintlayout)
    implementation(libs.androidx.coordinatorlayout)
    implementation(libs.androidx.core)
    implementation(libs.androidx.datastore.preferences)
    implementation(libs.androidx.documentfile)
    implementation(libs.androidx.drawerlayout)
    implementation(libs.androidx.fragment)
    implementation(libs.androidx.loader)
    implementation(libs.androidx.localbroadcastmanager)
    implementation(libs.androidx.preference)
    implementation(libs.androidx.recyclerview)
    implementation(libs.androidx.swiperefreshlayout)
    implementation(libs.androidx.viewpager)
    implementation(libs.appintro)
    implementation(libs.commons.io)
    implementation(libs.glide)
    implementation(libs.itextpdf)
    implementation(libs.jxl)
    implementation(libs.lib.recur)
    implementation(libs.material)
    implementation(libs.material.about.library)
    implementation(libs.mpandroidchart)
    implementation(libs.okhttp)
    implementation(libs.opencsv) {
        // Nothing on the path of the classes this app uses names either artifact. Those are
        // CSVReaderHeaderAware, CSVReader built through CSVReaderBuilder and
        // CSVParserBuilder, CSVParser, and CSVWriter, and the unit tests drive each of them
        // with the two artifacts left out, since the test classpath inherits these
        // exclusions. Taking the two artifacts out
        // drops about 480 KB from the release APK, which is not minified, so nothing else
        // would.
        exclude(group = "commons-beanutils")
        exclude(group = "org.apache.commons", module = "commons-collections4")
    }
    implementation(libs.patternlockview)
    implementation(libs.pinlockview)
    implementation(libs.zip4j)

    // osm flavor
    add("osmImplementation", libs.osmdroid)

    // test dependencies (local tests)
    testImplementation(libs.junit)
    testImplementation(libs.mockito.core)
    testImplementation(libs.robolectric)
    testImplementation(libs.androidx.test.core)

    // android test dependencies (on-device tests)
    androidTestImplementation(libs.junit)
    androidTestImplementation(libs.androidx.test.runner)
}
