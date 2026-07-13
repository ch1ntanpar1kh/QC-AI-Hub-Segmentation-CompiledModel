# LiteRT V2 Fast Migration Report

**App**: Qualcomm AI Hub [`semantic_segmentation_android`](https://github.com/qualcomm/ai-hub-apps/tree/apps/v0.32.2/semantic_segmentation_android)  
**Target Migration Standard**: Google AI Edge LiteRT V2 CompiledModel API (`com.google.ai.edge.litert`)

---

## 🛠️ Summary of Executed Configurations

1. **API Selection**: `com.google.ai.edge.litert.CompiledModel` (V2 Java/Android SDK)
2. **Acceleration Cascade**: Hardware Accelerator Cascade (`NPU` (QNN) -> `GPU` (OpenCL) -> Multi-threaded `CPU`)
3. **Automated Testing**: Dedicated Android Instrumentation Test (`MigrationValidationTest.kt`)

---

## 📂 Generated Migrated Files

- **Source Code**: [SemanticSegmentation.java](file:///usr/local/google/home/chintanparikh/.gemini/jetski/brain/e983efa0-88a5-45c9-9b64-d6ecdcd954a0/SemanticSegmentation.java)
- **Instrumentation Suite**: [MigrationValidationTest.kt](file:///usr/local/google/home/chintanparikh/.gemini/jetski/brain/e983efa0-88a5-45c9-9b64-d6ecdcd954a0/MigrationValidationTest.kt)

---

## 🔄 Gradle Build Dependencies Update (`build.gradle`)

Replace legacy `org.tensorflow:tensorflow-lite` dependencies in `semantic_segmentation_android/build.gradle`:

```gradle
dependencies {
    // Replace legacy org.tensorflow:tensorflow-lite
    implementation 'com.google.ai.edge.litert:litert:2.1.6'
    implementation 'com.google.ai.edge.litert:litert-gpu:2.1.6'

    // Android Testing
    androidTestImplementation 'androidx.test.ext:junit:1.1.5'
    androidTestImplementation 'com.google.truth:truth:1.1.5'
}
```

---

## 📋 Manifest Configuration (`AndroidManifest.xml`)

Add Hexagon DSP FastRPC Native Library declaration for Qualcomm Snapdragon devices (Android 12+):

```xml
<application>
    <!-- Bind Qualcomm FastRPC DSP channel for NPU acceleration -->
    <uses-native-library
        android:name="libcdsprpc.so"
        android:required="false" />
</application>
```
