#pragma once
/*
 * SDL 2.0.22 calls ALooper_pollAll(), which NDK r28 declares unavailable
 * ("may ignore wakes, use ALooper_pollOnce"). Its only caller (SDL_androidsensor.c) passes a
 * zero timeout, where pollAll and pollOnce behave the same, so map one to the other.
 * Force-included into the SDL2 target only; SDL's own sources stay untouched.
 */
#include <android/looper.h>

#define ALooper_pollAll(timeoutMillis, outFd, outEvents, outData) \
    ALooper_pollOnce((timeoutMillis), (outFd), (outEvents), (outData))
