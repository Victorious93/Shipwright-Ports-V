#include <cassert>
#include <iostream>
#include "ship/port/mobile/TouchStartLatch.h"

int main() {
    Ship::TouchStartLatch start;
    assert(!start.Sample());
    start.SetHeld(true);
    start.SetHeld(false);
    assert(start.Sample()); // One tap survived without a poll during the press.
    assert(!start.Sample());

    start.SetHeld(true);
    assert(start.Sample());
    assert(start.Sample()); // A hold persists without auto-repeating.
    start.SetHeld(false);
    start.SetHeld(true);
    start.SetHeld(false);
    assert(!start.Sample()); // Expose a release between rapid presses.
    assert(start.Sample());
    assert(!start.Sample());

    start.SetHeld(true);
    start.Cancel();
    assert(!start.Sample()); // A cancelled but unread tap must not open pause.
    start.SetHeld(true);
    assert(start.Sample());
    start.Cancel();
    assert(!start.Sample()); // Backgrounding releases a previously seen hold.
    start.SetHeld(false);
    assert(!start.Sample()); // Old ACTION_UP cannot re-arm the button.
    std::cout << "Start latch short tap, hold, re-press, cancellation passed\n";
}
