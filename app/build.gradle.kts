import java.util.Properties
import java.util.zip.ZipFile
import java.io.ByteArrayOutputStream
import java.security.MessageDigest
import java.security.KeyStore
import java.io.File

plugins {
    id("com.android.application")
    // Compose compiler (Kotlin itself is built into AGP 9, no kotlin-android plugin).
    id("org.jetbrains.kotlin.plugin.compose")
}

// Release signing. Put a keystore.properties next to settings.gradle.kts (keep it and the
// .jks out of git!) with:
//   storeFile=voltcap-release.jks
//   storePassword=…
//   keyAlias=voltcap
//   keyPassword=…
// Without it, release builds are signed with this PC's debug key as before. Every APK you put
// on GitHub must be signed with the SAME key, or people can't update without uninstalling —
// and the debug key is different on every PC, so make the release key before the first release.
val keystoreProps = Properties().apply {
    val f = rootProject.file("keystore.properties")
    if (f.exists()) f.inputStream().use { load(it) }
}

// Batch 517 (security): 0.6.68 compiled Voltcap's ScreenScraper developer password and Twitch client secret into the APK
// (BuildConfig), where anyone with the APK could read them. They now stay on Voltcap's service (server/voltcap-api); the
// app only knows its address. The gitignored screenscraper.properties / igdb.properties are no longer built in — they are
// read only by verifyNoEmbeddedSecrets below, as the list of values that must never appear in an APK.
//   screenscraper.properties: softName=… (not secret: the software name sent with requests) [devId / devPassword: denylist only]
//   igdb.properties: [clientId / clientSecret: denylist only]
//   voltcap_api.properties: base=https://… (the service's address; empty = no service, the old key fields show)
fun props(name: String) = Properties().apply {
    val f = rootProject.file(name)
    if (f.exists()) f.inputStream().use { load(it) }
}
val screenScraperProps = props("screenscraper.properties")
val igdbProps = props("igdb.properties")
val voltcapApiProps = props("voltcap_api.properties")
// (819: a cloud build takes the service's address from the VOLTCAP_API_BASE variable; the file wins where there is one)
val voltcapApiBase = (voltcapApiProps.getProperty("base")?.takeIf { it.isNotBlank() } ?: System.getenv("VOLTCAP_API_BASE")).orEmpty().trim()
fun buildConfigString(v: String?): String =
    "\"" + (v ?: "").trim().replace("\\", "\\\\").replace("\"", "\\\"") + "\""

// Update 310: compile-only CI check when the proprietary Discord binary is not in GitHub.
// The stub is NEVER included in ordinary local or release builds and CI must not publish it.
// (674o, cloud migration: Claude Code cloud sessions have no Discord binary either - they set VOLTCAP_CLOUD=1, the same stub
// and the same release guard below apply.)
val voltcapCiWithoutDiscord = (System.getenv("GITHUB_ACTIONS") == "true" || System.getenv("VOLTCAP_CLOUD") == "1") &&
    providers.gradleProperty("voltcapCiWithoutDiscord").orNull == "true"
if (voltcapCiWithoutDiscord && gradle.startParameter.taskNames.any { it.contains("release", ignoreCase = true) }) {
    error("CI-only Discord stub must never be used for release builds.")
}

// Update 500 (D295): the isolated QA app "Voltcap QA" (package com.shelf.launcher.qa, own data, no sync / launch / home /
// all-files access: data/QaVariant.kt + src/qa). Build type "qa" (assembleQa).
// Batch 521 (fail-closed): the DEBUG build IS that QA app by default - no file is needed any more, and a missing, stale or
// mistyped qa_variant.properties can no longer turn it back into a build that installs over the owner's Voltcap. Only the
// owner can opt out, in the gitignored root qa_variant.properties, with exactly:
//   debugIsProduction=yes-install-over-my-real-voltcap
// (the old "debugIsQa=false" is ignored). On top of the separate package, the QA builds are signed with this PC's Android
// debug key, NOT the release key: even an APK with the wrong package could not replace the owner's Voltcap (Android refuses
// an update with another signer), and no signature-level permission or data is shared. verifyQaIsolation (below) checks
// every QA / debug APK after it is built and deletes any that carries the production package or the release signer.
val qaVariantProps = props("qa_variant.properties")
val debugIsProduction = qaVariantProps.getProperty("debugIsProduction")?.trim() == "yes-install-over-my-real-voltcap"
val debugIsQa = !debugIsProduction
if (qaVariantProps.getProperty("debugIsQa")?.trim() == "false" && !debugIsProduction)
    logger.warn("Voltcap: qa_variant.properties debugIsQa=false is ignored (Batch 521) - the debug build stays the isolated QA app.")
if (debugIsProduction) logger.warn("Voltcap: qa_variant.properties debugIsProduction - the debug build is com.shelf.launcher with the release key (installs over the real Voltcap).")

// Unit-test JVM settings shared by AGP's unit-test tasks and testDebugHeavyRoboUnitTest (675a).
fun voltcapTestJvm(t: Test, firstOfBuild: Boolean) {
    t.maxHeapSize = "2g"
    // (706a: Robolectric fetches android-all-instrumented itself, outside Gradle - the same mirror as settings.gradle.kts.)
    System.getenv("VOLTCAP_MAVEN_MIRROR")?.trim()?.takeIf { it.startsWith("https://") }?.let {
        t.systemProperty("robolectric.dependency.repo.url", it)
    }
    // (674e, D325: CI 60fd7c4e - the test worker grew to 9.6 GB (native memory of the Compose / Robolectric UI tests, outside
    // the 2 GB heap) and the watchdog stopped the 16 GB runner. A fresh worker every 400 tests gives that memory back.)
    // (674o: CI c7ad53a7 - 9.6 GB again within ~320 tests of one worker (EndlessFillLitRoboTest's parameter rows) and
    // the watchdog stopped the runner; it passes or fails by chance at 400. 150 keeps every worker well under it.)
    // (675a: forkEvery counts CLASSES - it could not help inside that one class of ~500 rows; the heavy classes have their own
    // task now, heavyRoboTests.)
    t.forkEvery = 150L
    // (529j: a failing test's own message and stack in the log - CI's job log showed only "AssertionError at
    // ShelfTextRoboTest.kt:136", and its result files need a signed-in download.)
    t.testLogging {
        events("failed")
        exceptionFormat = org.gradle.api.tasks.testing.logging.TestExceptionFormat.FULL
        showStackTraces = false
    }
    // (673b: CI's Verify job hung twice in this task - 7f7a74d2 lost its runner after 53 min, 9c9f41ac ran past 35 - and
    // its log needs a signed-in download. Every test's start and end goes to build/test-progress.log; the workflow turns it
    // into public annotations (tools/ci/test_progress.py), so a test that never ends is named.)
    // (675a: the heavy task appends to the same file - only the first test task of a build starts it afresh.)
    val progress = t.project.layout.buildDirectory.file("test-progress.log").get().asFile
    t.doFirst { progress.parentFile.mkdirs(); if (firstOfBuild || !progress.exists()) progress.writeText("") }
    t.addTestListener(object : org.gradle.api.tasks.testing.TestListener {
        override fun beforeSuite(suite: org.gradle.api.tasks.testing.TestDescriptor) {}
        override fun afterSuite(suite: org.gradle.api.tasks.testing.TestDescriptor, result: org.gradle.api.tasks.testing.TestResult) {}
        override fun beforeTest(d: org.gradle.api.tasks.testing.TestDescriptor) {
            progress.appendText("START ${d.className}.${d.name.replace(' ', '_')} ${System.currentTimeMillis()}\n")
        }
        override fun afterTest(d: org.gradle.api.tasks.testing.TestDescriptor, r: org.gradle.api.tasks.testing.TestResult) {
            progress.appendText("END ${d.className}.${d.name.replace(' ', '_')} ${r.resultType} ${r.endTime - r.startTime}\n")
        }
    })
}

// 675a (CI memory, G11): Robolectric classes whose rows keep the test JVM's native memory growing (native graphics memory no GC
// returns: CI's worker passed 9 GB inside EndlessFillLitRoboTest). They are excluded from AGP's unit-test tasks and run in
// testDebugHeavyRoboUnitTest with a fresh JVM for every class (EndlessFillLitRoboTest is split into shard classes for that).
// testDebugUnitTest is finalized by it, so CI's ":app:testDebugUnitTest" still runs every test. With --tests on the command
// line it is skipped (run it by name: ":app:testDebugHeavyRoboUnitTest --tests ...").
val heavyRoboTests = listOf("com/shelf/launcher/ui/EndlessFillLitRoboTest*", "com/shelf/launcher/ui/EndlessOnceRoboTest*")

android {
    // Update 245 (#79): android.* calls in unit tests return defaults instead of throwing ("Method ... not mocked").
    testOptions {
        unitTests.isReturnDefaultValues = true
        // (Popup native pages, 12 Nov: the Robolectric + Compose UI tests compose the real game windows and drive them with
        // key events; they need the app's resources. Test-only: nothing of this reaches an APK.)
        unitTests.isIncludeAndroidResources = true
        // (Robolectric loads the whole app's classes; the default test heap ran out.)
        unitTests.all {
            voltcapTestJvm(it, firstOfBuild = true)
            // (675a: the heavy Robolectric classes run in testDebugHeavyRoboUnitTest, a fresh JVM per class - below.)
            it.exclude(heavyRoboTests)
        }
    }
    namespace = "com.shelf.launcher"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.shelf.launcher"
        minSdk = 24
        // Android 16. Play needs 36 for new apps since 31 Aug 2026; GitHub builds just benefit.
        targetSdk = 36
        versionCode = 83
        versionName = "0.7.2"

        // (Batch 517: no credential is built in any more — see above. Only these two non-secret values.)
        buildConfigField("String", "SS_SOFT_NAME", buildConfigString(screenScraperProps.getProperty("softName")))
        buildConfigField("String", "VOLTCAP_API_BASE", buildConfigString(voltcapApiBase))

        // Handheld CPUs only — also keeps Discord's native library small.
        ndk {
            abiFilters += listOf("arm64-v8a", "armeabi-v7a")
            // (674o, emulator QA: the x86_64 emulator ran the ARM build through its ARM translation and crashed ~90 s in
            // (runs 43615955063 .. 43702622416). The emulator build adds x86_64 - only with the Discord stub (Discord's own
            // library is ARM only), never in a handheld or release build.)
            if (voltcapCiWithoutDiscord && providers.gradleProperty("voltcapEmulatorAbi").orNull == "true") abiFilters += "x86_64"
        }
    }

    // Small native bridge to the Discord Social SDK (Rich Presence), see src/main/cpp.
    // AGP 9.3 builds it with NDK 28 (Android Studio offers to install it), which lays the
    // library out for 16 KB memory pages. Discord's own library is already 16 KB aligned.
    if (!voltcapCiWithoutDiscord) {
        externalNativeBuild {
            cmake {
                path = file("src/main/cpp/CMakeLists.txt")
            }
        }
    } else {
        // CI can check Kotlin/Compose without licensing/releasing the Discord SDK.
        sourceSets.getByName("main").java.srcDir("src/ciDiscordStubs/java")
    }

    signingConfigs {
        // (676h, owner 16 Nov: the isolated QA app for handhelds is signed in GitHub Actions with ONE pinned key - the
        // repository secret, restored by .github/workflows/qa-device-apk.yml to a temp file named here. Debug (QA) only;
        // the release key is never touched. Without the variable nothing changes.)
        System.getenv("VOLTCAP_QA_KEYSTORE_PATH")?.takeIf { it.isNotBlank() && file(it).isFile }?.let { qaKey ->
            getByName("debug") {
                this.storeFile = file(qaKey)
                storePassword = "android"; keyAlias = "androiddebugkey"; keyPassword = "android"
            }
        }
        val storeFile = keystoreProps.getProperty("storeFile")?.trim()?.trim('"')
        // (Update 144: only when the key file is really there — a wrong path in keystore.properties made every build
        // stop at validateSigningDebug; then this PC's debug key signs, with a warning.)
        val keyFile = storeFile?.let { rootProject.file(it) }
        if (keyFile != null && !keyFile.isFile) logger.warn("Voltcap: keystore.properties points to $keyFile, which doesn't exist - signing with the debug key.")
        if (keyFile != null && keyFile.isFile) {
            create("release") {
                this.storeFile = keyFile
                storePassword = keystoreProps.getProperty("storePassword")?.trim()
                keyAlias = keystoreProps.getProperty("keyAlias")?.trim()
                keyPassword = keystoreProps.getProperty("keyPassword")?.trim()
            }
        }
    }

    buildTypes {
        // Update 144: one key for every build. With keystore.properties (your release key) the debug builds Android
        // Studio installs are signed with it too, so they, the GitHub releases and the in-app updater all install over
        // each other. Without it, everything stays on this PC's debug key as before.
        getByName("debug") {
            // (Batch 521: only while the owner opted out of the QA debug build - see debugIsProduction above.)
            signingConfig = if (debugIsProduction) signingConfigs.findByName("release") ?: signingConfigs.getByName("debug")
                else signingConfigs.getByName("debug")
        }
        release {
            // R8: strips the unused parts of the libraries (Material icons alone is tens of MB of
            // classes), optimises Compose and the rest, and drops unused resources. Voltcap's own
            // classes are kept whole (see src/main/keepRules/rules.keep) because settings are
            // saved with Gson, which reads field names at run time.
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "src/main/keepRules/rules.keep"
            )
            signingConfig = signingConfigs.findByName("release") ?: signingConfigs.getByName("debug")
        }
        // Update 410: the FULL build is "release" (listener in the main manifest). "compat" = the optional build WITHOUT the
        // notification-listener service (src/compat removes it): Voltcap-<version>-compat.apk. Same package id and signing key.
        create("compat") {
            initWith(getByName("release"))
            matchingFallbacks += "release"
        }
        // Update 500: the isolated QA app (see debugIsQa above). Other package id = its own data; same key, R8 as release.
        create("qa") {
            initWith(getByName("release"))
            matchingFallbacks += "release"
            applicationIdSuffix = ".qa"
            versionNameSuffix = "-qa"
            // Batch 521: never the release key (see debugIsQa above).
            signingConfig = signingConfigs.getByName("debug")
        }
        if (debugIsQa) getByName("debug") {
            applicationIdSuffix = ".qa"
            versionNameSuffix = "-qa"
            signingConfig = signingConfigs.getByName("debug")
            isDebuggable = false
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "src/main/keepRules/rules.keep"
            )
        }
    }
    // (Update 500: the debug-as-QA build uses the QA app's manifest / name / icon.)
    if (debugIsQa) sourceSets.getByName("debug") {
        manifest.srcFile("src/qa/AndroidManifest.xml")
        res.srcDir("src/qa/res")
        // (Batch 523: the popup design lab's fonts - Inter, Manrope, SIL OFL 1.1 - in the QA app only, never the release APK.)
        assets.srcDir("src/qa/assets")
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }
}

// Update 209: the APKs come out named Voltcap-<version>-debug.apk / Voltcap-<version>-release.apk (were app-debug.apk /
// app-release.apk).
base { archivesName.set("Voltcap-" + (android.defaultConfig.versionName ?: "dev")) }

composeCompiler {
    // Lists, maps and Voltcap's own data classes are never changed in place (state is copied),
    // so Compose may skip redrawing parts of the screen whose inputs didn't change.
    // (Kotlin 2's Compose compiler also has "strong skipping" switched on by default.)
    stabilityConfigurationFiles.add(project.layout.projectDirectory.file("compose_stability.conf"))
}

dependencies {
    // Update 245 (#79): plain JVM unit tests for the parsers and matchers (app/src/test, gradlew testDebugUnitTest).
    testImplementation("junit:junit:4.13.2")
    // (12 Nov: real focus / key behaviour of the game windows on the JVM - Robolectric + Compose UI test. Test-only.)
    testImplementation("org.robolectric:robolectric:4.16")
    testImplementation(platform("androidx.compose:compose-bom:2026.02.01"))
    testImplementation("androidx.compose.ui:ui-test-junit4")
    testImplementation("androidx.compose.ui:ui-test-manifest")
    implementation(platform("androidx.compose:compose-bom:2026.02.01"))
    // (682as, owner 24 Nov - Arcade B "profile exactly what happens when moving from one game to the next": composable names in
    // an atrace of the QA app. Only in a build asked for with -PvoltcapComposeTracing=true, debug (QA app) only; never a release.)
    if (providers.gradleProperty("voltcapComposeTracing").orNull == "true") debugImplementation("androidx.compose.runtime:runtime-tracing")

    implementation("androidx.core:core-ktx:1.16.0")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.9.0")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.9.0")
    implementation("androidx.lifecycle:lifecycle-viewmodel-ktx:2.9.0")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.9.0")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.10.2")
    implementation("androidx.activity:activity-compose:1.10.1")
    // Installs the baseline profile (src/main/baseline-prof.txt + the Compose libraries' own) on
    // sideloaded installs too, so the UI code is compiled ahead of time instead of interpreted.
    implementation("androidx.profileinstaller:profileinstaller:1.4.1")

    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3")
    // No longer updated (last release 1.7.8) — pinned so newer BOMs can't drop it.
    implementation("androidx.compose.material:material-icons-extended:1.7.8")

    // Image loading (grid covers + hero backgrounds from SteamGridDB)
    implementation("io.coil-kt:coil-compose:2.7.0")
    // Console logos (ES-DE system-logos, SVG) on the blank CDs: Coil's SVG decoder (update 84).
    implementation("io.coil-kt:coil-svg:2.7.0")

    // Encrypts the saved API keys at rest (see SgdbKeyStore.kt / SecureStore.kt).
    implementation("androidx.security:security-crypto:1.1.0-alpha06")

    // Discord Social SDK (Rich Presence: "Playing … on Voltcap"), downloaded
    // from discord.com/developers into app/libs/discord. Custom Tabs is what
    // it opens Discord's sign-in with.
    if (!voltcapCiWithoutDiscord) implementation(files("libs/discord/lib/release/discord_partner_sdk.aar"))
    implementation("androidx.browser:browser:1.8.0")

    // Networking. Retrofit 2.11 ships the R8 rules its suspend functions need.
    implementation("com.squareup.retrofit2:retrofit:2.11.0")
    implementation("com.squareup.retrofit2:converter-gson:2.11.0")
    implementation("com.squareup.okhttp3:okhttp:4.12.0")
    implementation("com.squareup.okhttp3:logging-interceptor:4.12.0")

    // Google Drive sync (Settings › Sync): Play Services hands out the Drive
    // access token; the Drive calls themselves go through OkHttp above.
    implementation("com.google.android.gms:play-services-auth:21.2.0")
    // Settings transfer by QR code: Play services' own scanner screen (no camera permission, no
    // camera code in Voltcap). Devices without it type the short code instead.
    implementation("com.google.android.gms:play-services-code-scanner:16.1.0")
    // Background Google Drive sync every few hours (data/CloudSyncWorker.kt).
    implementation("androidx.work:work-runtime-ktx:2.10.1")

    // LZMA decoder for reading CHD disc images (RetroAchievements hashing).
    implementation("org.tukaani:xz:1.9")

    debugImplementation("androidx.compose.ui:ui-tooling")
}

// Batch 517 (security): every APK this build makes is checked for credentials before it can be shipped. The values from the
// local screenscraper.properties / igdb.properties (the keys 0.6.68 leaked — and any later ones kept there) and from an
// optional secret_denylist.txt (one value per line) must not appear anywhere in the APK (dex, resources, assets), and no
// BuildConfig credential field may exist. Fails the build otherwise. Values are never printed — only their names.
val buildStartedAt = System.currentTimeMillis()
// 819 (D518): v0.7.1 was built without voltcap_api.properties, and nothing said so: every user was asked for a ScreenScraper
// developer ID and IGDB keys again. A release / compat build stops at once without the production address. A fork that has no
// service of its own passes -PvoltcapNoService=true.
gradle.taskGraph.whenReady {
    val shipped = allTasks.any { it.project == project && it.name in setOf("packageRelease", "packageCompat", "packageReleaseBundle", "packageCompatBundle") }
    if (shipped && providers.gradleProperty("voltcapNoService").orNull != "true" && (!voltcapApiBase.startsWith("https://") || "staging" in voltcapApiBase))
        throw GradleException("This release would ask every user for a ScreenScraper developer ID and IGDB keys: voltcap_api.properties (base=https://...) in " +
            "the project root is missing, or isn't the production address. Copy it from the folder v0.7.0 was built in.")
}

val verifyNoEmbeddedSecrets by tasks.registering {
    group = "verification"
    description = "Fails when an APK built now contains a confidential value (batch 517)."
    doLast {
        val denied = linkedMapOf<String, String>()
        screenScraperProps.getProperty("devPassword")?.trim()?.takeIf { it.length >= 4 }?.let { denied["screenscraper.devPassword"] = it }
        screenScraperProps.getProperty("devId")?.trim()?.takeIf { it.length >= 4 }?.let { denied["screenscraper.devId"] = it }
        igdbProps.getProperty("clientSecret")?.trim()?.takeIf { it.length >= 4 }?.let { denied["igdb.clientSecret"] = it }
        rootProject.file("secret_denylist.txt").takeIf { it.isFile }?.readLines()?.map { it.trim() }
            ?.filter { it.length >= 6 && !it.startsWith("#") }?.forEachIndexed { i, v -> denied["secret_denylist.txt line ${i + 1}"] = v }
        val fieldNames = listOf("SS_DEV_PASSWORD", "SS_DEV_ID", "IGDB_CLIENT_SECRET", "IGDB_CLIENT_ID")
        val apks = layout.buildDirectory.dir("outputs/apk").get().asFile.walkTopDown()
            .filter { it.isFile && it.name.endsWith(".apk") && it.lastModified() >= buildStartedAt - 1000 }.toList()
        val problems = mutableListOf<String>()
        for (apk in apks) {
            ZipFile(apk).use { z ->
                val all = ByteArrayOutputStream()
                z.entries().asSequence().filter { !it.isDirectory }.forEach { e -> z.getInputStream(e).use { it.copyTo(all) } }
                val text = String(all.toByteArray(), Charsets.ISO_8859_1)
                denied.forEach { (name, v) -> if (text.contains(v)) problems += "${apk.name}: contains $name" }
                fieldNames.forEach { f -> if (text.contains(f)) problems += "${apk.name}: has a BuildConfig field named $f" }
            }
            logger.lifecycle("verifyNoEmbeddedSecrets: ${apk.name} checked against ${denied.size} values")
        }
        if (problems.isNotEmpty()) throw GradleException("Confidential values in the APK:\n" + problems.joinToString("\n"))
    }
}
tasks.matching { it.name.startsWith("assemble") && it.name != "assemble" }.configureEach { finalizedBy(verifyNoEmbeddedSecrets) }

// Batch 521 (fail-closed QA isolation): after every assemble, each APK in outputs/apk/qa (and outputs/apk/debug while the
// debug build is the QA app) must carry the QA package and must NOT be signed with the release key. One that does is
// deleted at once - so no install tool can pick it up - and the build fails. The production identity is pinned here and
// also read from keystore.properties' key when that is on this PC. Same rules as tools/adb_mcp/guard.js (the install side).
val productionPackage = "com.shelf.launcher"
val productionSignerSha256 = "88ce4b67ae3825a04585114aec25cfaf5023e0b55cfdb61f375d30945f344197"
fun hex(b: ByteArray) = b.joinToString("") { "%02x".format(it) }
/** SHA-256 of every signer certificate in the APK Signature Scheme v2 / v3 blocks (empty = unsigned or unreadable). */
fun apkSignerDigests(apk: File): Set<String> = runCatching {
    val raw = apk.readBytes()
    fun u32(p: Int) = (raw[p].toLong() and 0xff) or ((raw[p + 1].toLong() and 0xff) shl 8) or
        ((raw[p + 2].toLong() and 0xff) shl 16) or ((raw[p + 3].toLong() and 0xff) shl 24)
    fun u64(p: Int) = u32(p) or (u32(p + 4) shl 32)
    var eocd = -1
    for (i in raw.size - 22 downTo maxOf(0, raw.size - 22 - 65535))
        if (raw[i] == 0x50.toByte() && raw[i + 1] == 0x4b.toByte() && raw[i + 2] == 5.toByte() && raw[i + 3] == 6.toByte()) { eocd = i; break }
    if (eocd < 0) return@runCatching emptySet<String>()
    val cd = u32(eocd + 16).toInt()
    if (cd < 24 || String(raw, cd - 16, 16, Charsets.ISO_8859_1) != "APK Sig Block 42") return@runCatching emptySet<String>()
    val size = u64(cd - 24).toInt()
    var p = cd - size
    val out = mutableSetOf<String>()
    while (p < cd - 24) {
        val len = u64(p).toInt(); val id = u32(p + 8)
        if (id == 0x7109871aL || id == 0xf05368c0L) {
            // signers(len) > signer(len) > signed data(len) > digests(len, ...) > certificates(len) > cert(len)
            var q = p + 12 + 4 + 4 + 4
            q += 4 + u32(q).toInt()
            q += 4
            val clen = u32(q).toInt(); q += 4
            out += hex(MessageDigest.getInstance("SHA-256").digest(raw.copyOfRange(q, q + clen)))
        }
        p += 8 + len
    }
    out
}.getOrDefault(emptySet())
val releaseKeyDigest: String? = runCatching {
    val f = keystoreProps.getProperty("storeFile")?.trim()?.trim('"')?.let { rootProject.file(it) }?.takeIf { it.isFile }
        ?: return@runCatching null
    val ks = KeyStore.getInstance(KeyStore.getDefaultType())
    f.inputStream().use { ks.load(it, keystoreProps.getProperty("storePassword")?.trim()?.toCharArray()) }
    ks.getCertificate(keystoreProps.getProperty("keyAlias")?.trim())?.encoded?.let { hex(MessageDigest.getInstance("SHA-256").digest(it)) }
}.getOrNull()
val verifyQaIsolation by tasks.registering {
    doLast {
        val dirs = listOfNotNull("qa", if (debugIsQa) "debug" else null)
        val forbidden = setOfNotNull(productionSignerSha256, releaseKeyDigest)
        val problems = mutableListOf<String>()
        for (d in dirs) {
            val dir = layout.buildDirectory.dir("outputs/apk/$d").get().asFile
            if (!dir.isDirectory) continue
            val meta = File(dir, "output-metadata.json").takeIf { it.isFile }?.readText() ?: ""
            val appId = Regex("\"applicationId\"\\s*:\\s*\"([^\"]+)\"").find(meta)?.groupValues?.get(1)
            // Only the APK this build wrote may stay: a stray one (copied in, or left from another setting) is never judged
            // by the folder's metadata - it is removed.
            val listed = Regex("\"outputFile\"\\s*:\\s*\"([^\"]+)\"").findAll(meta).map { it.groupValues[1] }.toSet()
            dir.listFiles { f -> f.isFile && f.name.endsWith(".apk") }?.forEach { apk ->
                val signers = apkSignerDigests(apk)
                val why = when {
                    apk.name !in listed -> "not this build's output (stray APK)"
                    appId == null -> "no applicationId in output-metadata.json"
                    appId == productionPackage || !appId.endsWith(".qa") -> "package $appId is not the QA package"
                    signers.isEmpty() -> "signer certificate unreadable"
                    signers.any { it in forbidden } -> "signed with the release key"
                    else -> null
                }
                if (why != null) { apk.delete(); problems += "${apk.name}: $why - APK deleted" }
                else logger.lifecycle("verifyQaIsolation: ${apk.name} = $appId, signer ${signers.first().take(16)}... (not the release key)")
            }
        }
        if (problems.isNotEmpty()) throw GradleException("QA isolation check failed:\n" + problems.joinToString("\n"))
    }
}
tasks.matching { it.name == "assembleQa" || (debugIsQa && it.name == "assembleDebug") }.configureEach { finalizedBy(verifyQaIsolation) }

// 675a: the heavy Robolectric classes (heavyRoboTests, above), a fresh test JVM for each class.
val heavyRoboTask = tasks.register<Test>("testDebugHeavyRoboUnitTest") {
    group = "verification"
    description = "Runs the heavy Robolectric unit tests of the debug build, one JVM per class (675a)."
    val base = tasks.named<Test>("testDebugUnitTest").get()
    testClassesDirs = base.testClassesDirs
    classpath = base.classpath
    javaLauncher.set(base.javaLauncher)
    systemProperties(base.systemProperties)
    jvmArgs(base.jvmArgs ?: emptyList<String>())
    include(heavyRoboTests.map { "$it.class" })
    voltcapTestJvm(this, firstOfBuild = false)
    forkEvery = 1L
    onlyIf("no --tests filter given for the other unit-test tasks") {
        gradle.startParameter.taskRequests.flatMap { r -> r.args }.none { a -> a == "--tests" } ||
            gradle.startParameter.taskRequests.flatMap { r -> r.args }.any { a -> a.contains("HeavyRobo") }
    }
}
tasks.matching { it.name == "testDebugUnitTest" }.configureEach { finalizedBy(heavyRoboTask) }
