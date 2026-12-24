#pragma once

// SDL 2.0.22 calls ALooper_pollAll, which NDK 28 marks unavailable. Its only caller polls
// with a zero timeout, where ALooper_pollOnce behaves the same.
#include <android/looper.h>

#define ALooper_pollAll(timeoutMillis, outFd, outEvents, outData) \
    ALooper_pollOnce((timeoutMillis), (outFd), (outEvents), (outData))
