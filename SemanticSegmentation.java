// ---------------------------------------------------------------------
// Copyright (c) 2026 Qualcomm Technologies, Inc. & Google LiteRT Migration.
// SPDX-License-Identifier: BSD-3-Clause
// ---------------------------------------------------------------------
package com.quicinc.semanticsegmentation;

import android.content.Context;
import android.graphics.Bitmap;
import android.util.Log;

import com.google.ai.edge.litert.CompiledModel;
import com.google.ai.edge.litert.HardwareAccelerator;
import com.google.ai.edge.litert.TensorBuffer;

import org.opencv.android.Utils;
import org.opencv.core.CvType;
import org.opencv.core.Mat;
import org.opencv.imgproc.Imgproc;
import org.opencv.osgi.OpenCVNativeLoader;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;

/**
 * Modernized Semantic Segmentation runner leveraging LiteRT V2 CompiledModel API.
 */
public class SemanticSegmentation implements AutoCloseable {
    private static final String TAG = "LiteRT_SemanticSegmentation";
    private static final int NUM_CLASSES = 19; // CityScapes dataset palette

    private final CompiledModel compiledModel;
    private final TensorBuffer inputTensorBuffer;
    private final TensorBuffer outputTensorBuffer;

    private final int inputWidth;
    private final int inputHeight;
    private final int inputChannels;

    private long preprocessingTimeMs;
    private long inferenceTimeMs;
    private long postprocessingTimeMs;

    /**
     * Constructs a SemanticSegmentation instance using LiteRT V2 CompiledModel API.
     * Automatically attempts acceleration: NPU (QNN) -> GPU (OpenCL) -> Multi-threaded CPU.
     *
     * @param context Application context.
     * @param modelPath Model asset or file path.
     * @throws IOException If loading model fails.
     */
    public SemanticSegmentation(Context context, String modelPath) throws IOException {
        // 1. Initialize OpenCV native library
        new OpenCVNativeLoader().init();

        // 2. Build LiteRT CompiledModel with acceleration cascade
        Log.i(TAG, "Initializing LiteRT V2 CompiledModel from path: " + modelPath);
        this.compiledModel = CompiledModel.builder()
                .setModelPath(modelPath)
                .addHardwareAccelerator(HardwareAccelerator.NPU) // Qualcomm Hexagon / QNN NPU
                .addHardwareAccelerator(HardwareAccelerator.GPU) // OpenCL GPU fallback
                .build(context);

        // 3. Obtain I/O TensorBuffers
        this.inputTensorBuffer = compiledModel.createInputBuffer(0);
        this.outputTensorBuffer = compiledModel.createOutputBuffer(0);

        int[] inputShape = inputTensorBuffer.getShape(); // [Batch, Height, Width, Channels]
        this.inputHeight = inputShape[1];
        this.inputWidth = inputShape[2];
        this.inputChannels = inputShape[3];

        Log.i(TAG, String.format("LiteRT Model initialized successfully. Input shape: [%d, %d, %d, %d]",
                inputShape[0], inputHeight, inputWidth, inputChannels));
    }

    /**
     * Performs semantic segmentation inference on an input frame Bitmap.
     *
     * @param inputBitmap Input RGBA Bitmap image.
     * @return Formatted categorical class overlay Mat.
     */
    public Mat processFrame(Bitmap inputBitmap) {
        long startTime = System.currentTimeMillis();

        // Step A: Preprocessing with OpenCV into Input TensorBuffer
        Mat resizedMat = new Mat();
        Bitmap scaledBitmap = Bitmap.createScaledBitmap(inputBitmap, inputWidth, inputHeight, true);
        Utils.bitmapToMat(scaledBitmap, resizedMat);
        Imgproc.cvtColor(resizedMat, resizedMat, Imgproc.COLOR_RGBA2RGB);

        resizedMat.convertTo(resizedMat, CvType.CV_32FC3, 1.0 / 255.0);

        float[] floatValues = new float[inputWidth * inputHeight * inputChannels];
        resizedMat.get(0, 0, floatValues);

        ByteBuffer byteBuffer = inputTensorBuffer.getBuffer();
        byteBuffer.rewind();
        FloatBuffer floatBuffer = byteBuffer.order(ByteOrder.nativeOrder()).asFloatBuffer();
        floatBuffer.put(floatValues);

        long preDone = System.currentTimeMillis();
        this.preprocessingTimeMs = preDone - startTime;

        // Step B: LiteRT CompiledModel Execution
        compiledModel.run(inputTensorBuffer, outputTensorBuffer);
        long inferDone = System.currentTimeMillis();
        this.inferenceTimeMs = inferDone - preDone;

        // Step C: Postprocessing Output Class Categories
        FloatBuffer outputFloatBuffer = outputTensorBuffer.getBuffer().order(ByteOrder.nativeOrder()).asFloatBuffer();
        Mat segmentationMask = new Mat(inputHeight, inputWidth, CvType.CV_8UC1);

        byte[] maskBytes = new byte[inputHeight * inputWidth];
        for (int i = 0; i < inputHeight * inputWidth; i++) {
            int maxClass = 0;
            float maxScore = Float.NEGATIVE_INFINITY;
            for (int c = 0; c < NUM_CLASSES; c++) {
                float score = outputFloatBuffer.get(i * NUM_CLASSES + c);
                if (score > maxScore) {
                    maxScore = score;
                    maxClass = c;
                }
            }
            maskBytes[i] = (byte) maxClass;
        }
        segmentationMask.put(0, 0, maskBytes);

        this.postprocessingTimeMs = System.currentTimeMillis() - inferDone;
        return segmentationMask;
    }

    public long getPreprocessingTimeMs() { return preprocessingTimeMs; }
    public long getInferenceTimeMs() { return inferenceTimeMs; }
    public long getPostprocessingTimeMs() { return postprocessingTimeMs; }

    @Override
    public void close() {
        if (compiledModel != null) {
            compiledModel.close();
            Log.i(TAG, "LiteRT CompiledModel resource closed.");
        }
    }
}
