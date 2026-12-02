#include <jni.h>
#include <vector>
#include <cmath>
#include <algorithm>
#include <cstring>

namespace mixsora {

struct RenderParams {
    float exposureGain;
    float contrast;
    float lookIntensity;
    float skinSmoothing;
    float texturePreservation;
    float skinProtect;
    float shadowTintR, shadowTintG, shadowTintB;
    float highTintR, highTintG, highTintB;
};

inline float srgbToLinear(float c) {
    return (c <= 0.04045f) ? (c / 12.92f) : std::pow((c + 0.055f) / 1.055f, 2.4f);
}

inline float linearToSrgb(float c) {
    c = std::clamp(c, 0.0f, 1.0f);
    return (c <= 0.0031308f) ? (c * 12.92f) : (1.055f * std::pow(c, 1.0f / 2.4f) - 0.055f);
}

void applyFrequencySeparationTile(
    std::vector<float>& linearRgb,
    const uint8_t* skinMask,
    int width,
    int height,
    float smoothStrength,
    float detailKeep
) {
    if (smoothStrength <= 0.001f) return;

    std::vector<float> lowFreq(linearRgb.size());
    const int radius = 4;

    for (int y = 0; y < height; ++y) {
        for (int x = 0; x < width; ++x) {
            int idx = y * width + x;
            float maskWeight = (skinMask != nullptr) ? (skinMask[idx] / 255.0f) : 0.0f;
            if (maskWeight < 0.05f) {
                lowFreq[idx * 3 + 0] = linearRgb[idx * 3 + 0];
                lowFreq[idx * 3 + 1] = linearRgb[idx * 3 + 1];
                lowFreq[idx * 3 + 2] = linearRgb[idx * 3 + 2];
                continue;
            }

            float sumR = 0.0f, sumG = 0.0f, sumB = 0.0f;
            int count = 0;
            for (int dy = -radius; dy <= radius; dy += 2) {
                int ny = std::clamp(y + dy, 0, height - 1);
                for (int dx = -radius; dx <= radius; dx += 2) {
                    int nx = std::clamp(x + dx, 0, width - 1);
                    int nIdx = (ny * width + nx) * 3;
                    sumR += linearRgb[nIdx + 0];
                    sumG += linearRgb[nIdx + 1];
                    sumB += linearRgb[nIdx + 2];
                    ++count;
                }
            }
            lowFreq[idx * 3 + 0] = sumR / count;
            lowFreq[idx * 3 + 1] = sumG / count;
            lowFreq[idx * 3 + 2] = sumB / count;
        }
    }

    for (int i = 0; i < width * height; ++i) {
        float maskWeight = ((skinMask != nullptr) ? (skinMask[i] / 255.0f) : 0.0f) * smoothStrength;
        if (maskWeight <= 0.001f) continue;

        for (int c = 0; c < 3; ++c) {
            float orig = linearRgb[i * 3 + c];
            float low = lowFreq[i * 3 + c];
            float high = orig - low;
            float reconstructed = low + (high * detailKeep);
            linearRgb[i * 3 + c] = orig + (reconstructed - orig) * maskWeight;
        }
    }
}

void processImageTile(
    uint8_t* rgbaBuffer,
    const uint8_t* skinMask,
    int width,
    int height,
    const RenderParams& params
) {
    const size_t pixelCount = static_cast<size_t>(width) * height;
    std::vector<float> linearRgb(pixelCount * 3);

    for (size_t i = 0; i < pixelCount; ++i) {
        linearRgb[i * 3 + 0] = srgbToLinear(rgbaBuffer[i * 4 + 0] / 255.0f);
        linearRgb[i * 3 + 1] = srgbToLinear(rgbaBuffer[i * 4 + 1] / 255.0f);
        linearRgb[i * 3 + 2] = srgbToLinear(rgbaBuffer[i * 4 + 2] / 255.0f);
    }

    applyFrequencySeparationTile(
        linearRgb, skinMask, width, height,
        params.skinSmoothing, params.texturePreservation
    );

    for (size_t i = 0; i < pixelCount; ++i) {
        float r0 = linearRgb[i * 3 + 0];
        float g0 = linearRgb[i * 3 + 1];
        float b0 = linearRgb[i * 3 + 2];

        float r = r0 * params.exposureGain;
        float g = g0 * params.exposureGain;
        float b = b0 * params.exposureGain;

        float luma = 0.2126f * r + 0.7152f * g + 0.0722f * b;
        float skinFactor = (skinMask != nullptr) ? (skinMask[i] / 255.0f) : 0.0f;
        float tintAttenuation = 1.0f - (skinFactor * params.skinProtect);

        float shadowW = std::clamp(1.0f - luma * 1.8f, 0.0f, 1.0f) * tintAttenuation;
        float highW = std::clamp((luma - 0.45f) * 1.8f, 0.0f, 1.0f) * tintAttenuation;

        r += params.shadowTintR * shadowW + params.highTintR * highW;
        g += params.shadowTintG * shadowW + params.highTintG * highW;
        b += params.shadowTintB * shadowW + params.highTintB * highW;

        r = 0.18f + (r - 0.18f) * params.contrast;
        g = 0.18f + (g - 0.18f) * params.contrast;
        b = 0.18f + (b - 0.18f) * params.contrast;

        float outR = r0 + (r - r0) * params.lookIntensity;
        float outG = g0 + (g - g0) * params.lookIntensity;
        float outB = b0 + (b - b0) * params.lookIntensity;

        rgbaBuffer[i * 4 + 0] = static_cast<uint8_t>(std::round(linearToSrgb(outR) * 255.0f));
        rgbaBuffer[i * 4 + 1] = static_cast<uint8_t>(std::round(linearToSrgb(outG) * 255.0f));
        rgbaBuffer[i * 4 + 2] = static_cast<uint8_t>(std::round(linearToSrgb(outB) * 255.0f));
    }
}

} // namespace mixsora

extern "C" JNIEXPORT void JNICALL
Java_com_mixsora_engine_NativeBridge_nativeProcessTile(
    JNIEnv* env,
    jobject /* thiz */,
    jbyteArray rgbaTile,
    jbyteArray skinMaskTile,
    jint width,
    jint height,
    jfloatArray paramsArray
) {
    jbyte* rgbaPtr = env->GetByteArrayElements(rgbaTile, nullptr);
    jbyte* maskPtr = (skinMaskTile != nullptr) ? env->GetByteArrayElements(skinMaskTile, nullptr) : nullptr;
    jfloat* p = env->GetFloatArrayElements(paramsArray, nullptr);

    mixsora::RenderParams params{
        p[0], p[1], p[2], p[3], p[4], p[5],
        p[6], p[7], p[8], p[9], p[10], p[11]
    };

    mixsora::processImageTile(
        reinterpret_cast<uint8_t*>(rgbaPtr),
        reinterpret_cast<const uint8_t*>(maskPtr),
        width,
        height,
        params
    );

    env->ReleaseFloatArrayElements(paramsArray, p, JNI_ABORT);
    if (maskPtr != nullptr) env->ReleaseByteArrayElements(skinMaskTile, maskPtr, JNI_ABORT);
    env->ReleaseByteArrayElements(rgbaTile, rgbaPtr, 0);
}
