#include "AndroidFastForward.h"

#include <cassert>
#include <cstdint>

int main() {
    // One rendered submission per authentic game tick while held, irrespective of interpolation setting.
    assert(AndroidFastForward::TargetFps(20, 20, false) == 20);
    assert(AndroidFastForward::TargetFps(60, 20, false) == 60);
    assert(AndroidFastForward::TargetFps(120, 20, true) == 40);
    assert(AndroidFastForward::TargetFps(60, 30, true) == 60);
    assert(AndroidFastForward::TargetFps(60, 30, false) == 60);
    assert(AndroidFastForward::TargetFps(60, 60, true) == 120);

    std::int16_t normal[] = { 100, -100, 300, -300, 10, 1000, 30, 3000 };
    assert(AndroidFastForward::PrepareAudio(normal, 4, false) == 4);
    assert(normal[0] == 100 && normal[1] == -100 && normal[7] == 3000);
    assert(AndroidFastForward::PrepareAudio(normal, 4, true) == 2);
    assert(normal[0] == 200 && normal[1] == -200);
    assert(normal[2] == 20 && normal[3] == 2000);
    std::int16_t edge[] = { -32768, 32767, -32768, 32767, 45, -30 };
    assert(AndroidFastForward::PrepareAudio(edge, 3, true) == 2);
    assert(edge[0] == -32768 && edge[1] == 32767 && edge[2] == 45 && edge[3] == -30);
}
