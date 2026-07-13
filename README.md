# Qualcomm AI Hub Android Semantic Segmentation (LiteRT V2 CompiledModel)

An Android application demonstrating real-time semantic segmentation on live camera streams and images using Google AI Edge's **LiteRT V2 CompiledModel API** (`com.google.ai.edge.litert`) with **Qualcomm QNN NPU**, GPU, and CPU hardware acceleration.

This project was migrated from Qualcomm AI Hub's legacy TensorFlow Lite V1 app ([`semantic_segmentation_android`](https://github.com/qualcomm/ai-hub-apps/tree/apps/v0.32.2/semantic_segmentation_android)) to LiteRT V2.

---

## 🚀 Migration & Architectural Enhancements

* **LiteRT V2 CompiledModel API**: Replaced legacy `org.tensorflow.lite.Interpreter` with modern `com.google.ai.edge.litert.CompiledModel`.
* **Qualcomm QNN NPU Acceleration**: Integrated `HardwareAccelerator.NPU`, leveraging Qualcomm Hexagon Tensor Processor (HTP) via Qualcomm QNN SDK.
* **Automatic Hardware Cascade**: Built-in dynamic fallback sequence:
  $$\text{Qualcomm QNN NPU (Hexagon)} \longrightarrow \text{OpenCL GPU} \longrightarrow \text{Multi-threaded CPU}$$
* **Qualcomm FastRPC Integration**: Configured `<uses-native-library android:name="libcdsprpc.so" android:required="false" />` in `AndroidManifest.xml` for low-latency DSP channel binding on Android 12+ (API level 31+).
* **Zero-Copy Memory Access**: Replaced legacy tensor helpers with direct `FloatBuffer` and native OpenCV matrix memory bindings.
* **Automated Instrumentation Test Suite**: Includes `MigrationValidationTest.kt` to verify model loading, zero-copy buffer performance, and latency metrics on physical hardware.

---

## 🔄 Before vs. After Migration Architecture

| Legacy TFLite V1 Implementation | Modern LiteRT V2 Standard |
| :--- | :--- |
| `org.tensorflow.lite.Interpreter` | `com.google.ai.edge.litert.CompiledModel` |
| `com.quicinc.tflite.TFLiteHelpers` custom delegates | `HardwareAccelerator.NPU` & `HardwareAccelerator.GPU` |
| `org.tensorflow:tensorflow-lite:2.14.0` | `com.google.ai.edge.litert:litert:2.1.6` |
| Legacy manual byte buffer allocations | Managed `createInputBuffer()` & `createOutputBuffer()` |

---

## 🛠️ Project Structure

```text
QC-AI-Hub-Segmentation-CompiledModel/
├── app/
│   ├── build.gradle               # Dependency configs for com.google.ai.edge.litert:2.1.6
│   └── src/
│       ├── main/
│       │   ├── AndroidManifest.xml # Includes libcdsprpc.so FastRPC declaration
│       │   ├── assets/
│       │   │   └── segmenter.tflite # Semantic segmentation LiteRT flatbuffer
│       │   └── java/com/quicinc/semanticsegmentation/
│       │       ├── MainActivity.java
│       │       └── SemanticSegmentation.java # LiteRT V2 CompiledModel runner
│       └── androidTest/java/com/quicinc/semanticsegmentation/
│           └── MigrationValidationTest.kt    # Instrumentation validation test suite
├── README.md
└── build.gradle
```

---

## ⚙️ How to Build & Run in Android Studio

### Prerequisites
* **Android Studio**: Ladybug (2024.2.1+) or newer.
* **JDK Version**: Java 17 or Java 21.
* **Target Android SDK**: API Level 34 (Android 14).
* **Minimum Android SDK**: API Level 31 (Android 12).
* **Hardware Device**: Qualcomm Snapdragon device with Hexagon NPU (e.g. Snapdragon 8 Gen 1/2/3/4) recommended for hardware NPU testing.

### Steps
1. Clone this repository:
   ```bash
   git clone git@github.com:ch1ntanpar1kh/QC-AI-Hub-Segmentation-CompiledModel.git
   cd QC-AI-Hub-Segmentation-CompiledModel
   ```
2. Open the project in **Android Studio** and perform a Gradle Sync.
3. Connect your physical Android device with **USB Debugging** enabled.
4. Select the `app` target and press **Run ▶** (`Shift + F10`).

---

## 🧪 Running Automated Instrumentation Tests

To run `MigrationValidationTest.kt` in Android Studio:
1. Open the project tool window and navigate to `app/src/androidTest/java/com/quicinc/semanticsegmentation/`.
2. Right-click **`MigrationValidationTest`** and click **Run 'MigrationValidationTest'**.

Or execute via terminal:
```bash
./gradlew assembleDebug assembleDebugAndroidTest
adb shell am instrument -w -r -e class com.quicinc.semanticsegmentation.MigrationValidationTest com.quicinc.semanticsegmentation.test/androidx.test.runner.AndroidJUnitRunner
```

---

## 📄 License
This repository is released under the [BSD 3-Clause License](LICENSE).
