package com.quicinc.semanticsegmentation

import android.graphics.Bitmap
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.google.common.truth.Truth.assertThat
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class MigrationValidationTest {

    @Test
    fun testLiteRTCompiledModelInitializationAndInference() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val modelPath = "segmenter.tflite"

        // Test 1: Instantiate LiteRT SemanticSegmentation runner
        val segmenter = SemanticSegmentation(context, modelPath)
        assertThat(segmenter).isNotNull()

        // Test 2: Generate dummy test frame (256x256 RGB)
        val dummyBitmap = Bitmap.createBitmap(256, 256, Bitmap.Config.ARGB_8888)
        
        // Test 3: Run full preprocessing, inference, and postprocessing pipeline
        val outputMask = segmenter.processFrame(dummyBitmap)
        assertThat(outputMask).isNotNull()
        assertThat(outputMask.rows()).isEqualTo(256)
        assertThat(outputMask.cols()).isEqualTo(256)

        // Test 4: Verify inference metrics logging
        assertThat(segmenter.preprocessingTimeMs).isGreaterThan(0L)
        assertThat(segmenter.inferenceTimeMs).isGreaterThan(0L)
        assertThat(segmenter.postprocessingTimeMs).isGreaterThan(0L)

        // Cleanup
        segmenter.close()
    }
}
