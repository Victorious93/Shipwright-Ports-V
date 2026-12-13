#pragma once

#include <cstddef>
#include <cstdint>

namespace AndroidFastForward {

inline int TargetFps(int normalFps, int gameFps, bool held) {
    return held ? 2 * gameFps : normalFps;
}

// Keep generating authentic audio ticks (including sequence/SFX updates). Average
// each stereo pair in place to play the time-compressed output at the usual sample
// rate without doubling the size of the playback queue. This raises pitch.
inline std::size_t PrepareAudio(std::int16_t* stereo, std::size_t frames, bool held) {
    if (!held) {
        return frames;
    }
    for (std::size_t src = 0; src + 1 < frames; src += 2) {
        for (std::size_t ch = 0; ch < 2; ch++) {
            stereo[src + ch] = static_cast<std::int16_t>(
                (static_cast<int>(stereo[2 * src + ch]) + stereo[2 * (src + 1) + ch]) / 2);
        }
    }
    if ((frames & 1) != 0) {
        stereo[frames - 1] = stereo[2 * (frames - 1)];
        stereo[frames] = stereo[2 * (frames - 1) + 1];
    }
    return (frames + 1) / 2;
}

} // namespace AndroidFastForward
