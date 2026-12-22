plugins { id("com.android.application"); id("org.jetbrains.kotlin.android"); id("org.jetbrains.kotlin.plugin.compose") }
kotlin { jvmToolchain(17) }
android {
 compileOptions {
  sourceCompatibility = JavaVersion.VERSION_17
  targetCompatibility = JavaVersion.VERSION_17
 }
 namespace = "fi.vladi.makeit"
 compileSdk = 36
 defaultConfig { applicationId = "fi.vladi.makeit"; minSdk = 24; targetSdk = 36; versionCode = 6; versionName = "0.1.5" }
 sourceSets.getByName("main").assets.srcDir(layout.buildDirectory.dir("generated/ideaAssets"))
 buildFeatures { compose = true; buildConfig = true }
 val interstitialId = providers.environmentVariable("MAKEIT_ADMOB_INTERSTITIAL_ID").orElse("").get()
 require(interstitialId.isBlank() || interstitialId.matches(Regex("ca-app-pub-[0-9]+/[0-9]+"))) { "Invalid MakeIt interstitial unit ID" }
 buildTypes {
  debug { buildConfigField("String", "INTERSTITIAL_ID", "\"ca-app-pub-3940256099942544/1033173712\"") }
  release { buildConfigField("String", "INTERSTITIAL_ID", "\"$interstitialId\"") }
 }
 splits { abi { isEnable = true; reset(); include("arm64-v8a"); if(providers.gradleProperty("makeitQaX86").orNull=="true") include("x86_64"); isUniversalApk = false } }
}
dependencies {
 testImplementation("junit:junit:4.13.2")
 implementation("com.google.android.gms:play-services-ads:25.5.0")
 implementation("com.google.android.ump:user-messaging-platform:4.0.0")
 implementation("org.opencv:opencv:4.13.0")
 implementation(platform("androidx.compose:compose-bom:2024.12.01"))
 implementation("androidx.activity:activity-compose:1.10.0")
 implementation("androidx.compose.material3:material3")
 implementation("androidx.compose.ui:ui")
}

val prepareIdeaAssets by tasks.registering(Exec::class) {
 val originals = rootProject.file("ideas")
 val output = layout.buildDirectory.dir("generated/ideaAssets")
 inputs.dir(originals)
 outputs.dir(output)
 val script = rootProject.file("scripts/prepare_ideas.py")
 inputs.file(script)
 val venv = layout.buildDirectory.dir("ideaPython").get().asFile
 commandLine("bash", "-c", "python3 -m venv \"\$1\" && \"\$1/bin/python\" -m pip install --disable-pip-version-check Pillow==11.3.0 && \"\$1/bin/python\" \"\$2\" \"\$3\" \"\$4\"", "prepare-ideas", venv.absolutePath, script.absolutePath, originals.absolutePath, output.get().asFile.absolutePath)
}
val validateLocalizations by tasks.registering(Exec::class) {
 inputs.files(fileTree("src/main/java") { include("**/*.kt") })
 inputs.file(rootProject.file("scripts/check_localizations.py"))
 commandLine("python3", rootProject.file("scripts/check_localizations.py").absolutePath)
}
tasks.named("preBuild") { dependsOn(prepareIdeaAssets,validateLocalizations) }
