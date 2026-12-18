package com.voiceosai.app

import android.accessibilityservice.AccessibilityService
import android.view.accessibility.AccessibilityEvent

/**
 * Minimal opt-in service foundation.
 * No autonomous screen scanning, tapping, or data transmission is implemented.
 * Add narrowly scoped, user-initiated features only after policy and UX review.
 */
class VoiceAccessibilityService : AccessibilityService() {
    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        // Intentionally empty in the starter build.
    }

    override fun onInterrupt() {
        // Stop any active assistance when Android interrupts the service.
    }
}
