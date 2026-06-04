package com.naval.autohold

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.graphics.Path
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.accessibility.AccessibilityEvent

const val PREFS = "hold"
const val KEY_X = "x"
const val KEY_Y = "y"
const val KEY_TAP1_X = "tap1_x"
const val KEY_TAP1_Y = "tap1_y"
const val KEY_TAP1_ENABLED = "tap1_enabled"
const val KEY_TAP2_X = "tap2_x"
const val KEY_TAP2_Y = "tap2_y"
const val KEY_TAP2_ENABLED = "tap2_enabled"
const val KEY_RESET_ENABLED = "reset_enabled"
const val KEY_MENU_X = "menu_x"
const val KEY_MENU_Y = "menu_y"
const val KEY_LEAVE_X = "leave_x"
const val KEY_LEAVE_Y = "leave_y"
const val KEY_CONFIRM_X = "confirm_x"
const val KEY_CONFIRM_Y = "confirm_y"
const val KEY_LOOK_DOWN_X = "look_down_x"
const val KEY_LOOK_DOWN_Y = "look_down_y"
const val KEY_FAV1_X = "fav1_x"
const val KEY_FAV1_Y = "fav1_y"
const val KEY_FAV2_X = "fav2_x"
const val KEY_FAV2_Y = "fav2_y"
const val KEY_FAV3_X = "fav3_x"
const val KEY_FAV3_Y = "fav3_y"
const val KEY_FAV4_X = "fav4_x"
const val KEY_FAV4_Y = "fav4_y"
const val KEY_FAV5_X = "fav5_x"
const val KEY_FAV5_Y = "fav5_y"

class HoldAccessibilityService : AccessibilityService() {
    private val main = Handler(Looper.getMainLooper())
    private val restartHold = Runnable {
        if (active && !resetting) dispatchHold()
    }
    private val tap1 = Runnable {
        if (active && !resetting && tap1Enabled) dispatchTap(tap1X, tap1Y, "Tap 1")
    }
    private val tap2 = Runnable {
        if (active && !resetting && tap2Enabled) dispatchTap(tap2X, tap2Y, "Tap 2")
    }
    private val scheduledReset = Runnable {
        if (active && resetEnabled) beginReset()
    }
    private val resetMenu = Runnable {
        if (active && resetting) dispatchTap(menuX, menuY, "Menu")
    }
    private val resetLeave = Runnable {
        if (active && resetting) dispatchTap(leaveX, leaveY, "Leave")
    }
    private val resetConfirm = Runnable {
        if (active && resetting) dispatchTap(confirmX, confirmY, "Confirm")
    }
    private val resetFavorites = Runnable {
        if (active && resetting) startFavoriteTapsThenResume()
    }
    private val resetResume = Runnable {
        resumeAfterReset()
    }
    private var currentStroke: GestureDescription.StrokeDescription? = null
    private var active = false
    private var resetting = false
    private var strokeIndex = 0
    private var x = -1
    private var y = -1
    private var tap1X = -1
    private var tap1Y = -1
    private var tap1Enabled = false
    private var tap2X = -1
    private var tap2Y = -1
    private var tap2Enabled = false
    private var menuX = -1
    private var menuY = -1
    private var leaveX = -1
    private var leaveY = -1
    private var confirmX = -1
    private var confirmY = -1
    private var resetEnabled = false
    private var lookDownX = -1
    private var lookDownY = -1
    private var fav1X = -1
    private var fav1Y = -1
    private var fav2X = -1
    private var fav2Y = -1
    private var fav3X = -1
    private var fav3Y = -1
    private var fav4X = -1
    private var fav4Y = -1
    private var fav5X = -1
    private var fav5Y = -1
    private val favoriteTapRunnables = mutableListOf<Runnable>()

    override fun onServiceConnected() {
        instance = this
        updateSavedCoordinates()
        HoldTileService.setActive(active)
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent) {
    }

    override fun onInterrupt() {
        stopHold()
    }

    override fun onDestroy() {
        stopHold()
        if (instance === this) instance = null
        super.onDestroy()
    }

    fun toggleHold() {
        if (active) stopHold() else startHold()
    }

    private fun startHold() {
        updateSavedCoordinates()
        if (active) return
        if (x < 0 || y < 0) {
            Log.e(TAG, "Cannot start: coordinates not saved")
            return
        }
        active = true
        resetting = false
        strokeIndex = 0
        currentStroke = null
        HoldTileService.setActive(true)
        dispatchLookDownThenHold()
        scheduleReset()
    }

    private fun stopHold() {
        if (!active && currentStroke == null) return
        active = false
        resetting = false
        cancelPendingWork()
        strokeIndex = 0
        HoldTileService.setActive(false)
        releaseCurrentTouch()
    }

    private fun dispatchHold() {
        if (!active || resetting) return
        val nextStroke = GestureDescription.StrokeDescription(strokePath(strokeIndex), 0, STROKE_MS, false)
        currentStroke = nextStroke

        val dispatched = dispatchGesture(
            GestureDescription.Builder().addStroke(nextStroke).build(),
            object : GestureResultCallback() {
                override fun onCompleted(gestureDescription: GestureDescription) {
                    if (!active || resetting) return
                    currentStroke = null
                    strokeIndex++
                    main.postDelayed(restartHold, RELEASE_MS)
                    if (tap1Enabled) main.postDelayed(tap1, FIRST_TAP_DELAY_MS)
                    if (tap2Enabled) {
                        main.postDelayed(
                            tap2,
                            if (tap1Enabled) SECOND_TAP_DELAY_MS else FIRST_TAP_DELAY_MS
                        )
                    }
                }

                override fun onCancelled(gestureDescription: GestureDescription) {
                    if (active && !resetting) {
                        Log.e(TAG, "Hold gesture cancelled")
                        stopHold()
                    }
                }
            },
            main
        )
        if (!dispatched) {
            Log.e(TAG, "Hold gesture rejected")
            stopHold()
        }
    }

    private fun beginReset() {
        resetting = true
        cancelPendingWork()
        releaseCurrentTouch()
        main.postDelayed(resetMenu, RESET_MENU_DELAY_MS)
        main.postDelayed(resetLeave, RESET_LEAVE_DELAY_MS)
        main.postDelayed(resetConfirm, RESET_CONFIRM_DELAY_MS)
        main.postDelayed(resetFavorites, RESET_FAVORITES_DELAY_MS)
    }

    private fun scheduleReset() {
        main.removeCallbacks(scheduledReset)
        if (active && resetEnabled) main.postDelayed(scheduledReset, RESET_INTERVAL_MS)
    }

    private fun cancelPendingWork() {
        main.removeCallbacks(restartHold)
        main.removeCallbacks(tap1)
        main.removeCallbacks(tap2)
        main.removeCallbacks(scheduledReset)
        main.removeCallbacks(resetMenu)
        main.removeCallbacks(resetLeave)
        main.removeCallbacks(resetConfirm)
        main.removeCallbacks(resetFavorites)
        main.removeCallbacks(resetResume)
        for (r in favoriteTapRunnables) main.removeCallbacks(r)
        favoriteTapRunnables.clear()
    }

    private fun releaseCurrentTouch() {
        val hadStroke = currentStroke != null
        currentStroke = null
        if (hadStroke && x >= 0 && y >= 0) {
            dispatchGesture(
                GestureDescription.Builder()
                    .addStroke(GestureDescription.StrokeDescription(strokePath(0), 0, 1, false))
                    .build(),
                null,
                main
            )
        }
    }

    private fun dispatchLookDownThenHold() {
        if (lookDownX < 0 || lookDownY < 0) {
            dispatchHold()
            return
        }
        val path = Path().apply {
            moveTo(lookDownX.toFloat(), lookDownY.toFloat())
            lineTo(lookDownX.toFloat(), lookDownY.toFloat() + LOOK_DOWN_DISTANCE)
        }
        val dispatched = dispatchGesture(
            GestureDescription.Builder()
                .addStroke(GestureDescription.StrokeDescription(path, 0, LOOK_DOWN_MS, false))
                .build(),
            object : GestureResultCallback() {
                override fun onCompleted(gestureDescription: GestureDescription) {
                    if (!active || resetting) return
                    dispatchHold()
                }

                override fun onCancelled(gestureDescription: GestureDescription) {
                    if (active && !resetting) {
                        Log.e(TAG, "Look Down gesture cancelled")
                        stopHold()
                    }
                }
            },
            main
        )
        if (!dispatched) {
            Log.e(TAG, "Look Down gesture rejected")
            stopHold()
        }
    }

    private fun dispatchTap(tapX: Int, tapY: Int, name: String) {
        if (tapX < 0 || tapY < 0) return
        val path = Path().apply {
            moveTo(tapX.toFloat(), tapY.toFloat())
        }
        val dispatched = dispatchGesture(
            GestureDescription.Builder()
                .addStroke(GestureDescription.StrokeDescription(path, 0, TAP_MS, false))
                .build(),
            object : GestureResultCallback() {
                override fun onCancelled(gestureDescription: GestureDescription) {
                    Log.e(TAG, "$name gesture cancelled")
                }
            },
            main
        )
        if (!dispatched) Log.e(TAG, "$name gesture rejected")
    }

    private fun startFavoriteTapsThenResume() {
        val favs = listOf(
            Pair(fav1X, fav1Y),
            Pair(fav2X, fav2Y),
            Pair(fav3X, fav3Y),
            Pair(fav4X, fav4Y),
            Pair(fav5X, fav5Y)
        ).filter { (fx, fy) -> fx >= 0 && fy >= 0 }

        favoriteTapRunnables.clear()
        if (favs.isEmpty()) {
            main.postDelayed(resetResume, POST_FAVORITES_RESUME_DELAY_MS)
            return
        }

        favs.forEachIndexed { index, (fx, fy) ->
            val favoriteNumber = index + 1
            val r = Runnable {
                if (active && resetting) {
                    dispatchTap(fx, fy, "Favorite Start $favoriteNumber")
                }
                if (favoriteNumber == favs.size && active && resetting) {
                    main.postDelayed(resetResume, POST_FAVORITES_RESUME_DELAY_MS)
                }
            }
            favoriteTapRunnables.add(r)
            main.postDelayed(r, index * FAVORITE_TAP_INTERVAL_MS)
        }
    }

    private fun resumeAfterReset() {
        if (!active || !resetting) return
        resetting = false
        updateSavedCoordinates()
        if (x < 0 || y < 0) {
            Log.e(TAG, "Cannot resume: coordinates not saved")
            stopHold()
            return
        }
        dispatchLookDownThenHold()
        scheduleReset()
    }

    private fun strokePath(index: Int) = Path().apply {
        val offset = if (index % 2 == 0) 0f else 1f
        moveTo(x + offset, y.toFloat())
        lineTo(x + 1f - offset, y.toFloat())
    }

    private fun updateSavedCoordinates() {
        val prefs = getSharedPreferences(PREFS, MODE_PRIVATE)
        x = prefs.getInt(KEY_X, -1)
        y = prefs.getInt(KEY_Y, -1)
        tap1X = prefs.getInt(KEY_TAP1_X, -1)
        tap1Y = prefs.getInt(KEY_TAP1_Y, -1)
        tap1Enabled = prefs.getBoolean(KEY_TAP1_ENABLED, false) && tap1X >= 0 && tap1Y >= 0
        tap2X = prefs.getInt(KEY_TAP2_X, -1)
        tap2Y = prefs.getInt(KEY_TAP2_Y, -1)
        tap2Enabled = prefs.getBoolean(KEY_TAP2_ENABLED, false) && tap2X >= 0 && tap2Y >= 0
        menuX = prefs.getInt(KEY_MENU_X, -1)
        menuY = prefs.getInt(KEY_MENU_Y, -1)
        leaveX = prefs.getInt(KEY_LEAVE_X, -1)
        leaveY = prefs.getInt(KEY_LEAVE_Y, -1)
        confirmX = prefs.getInt(KEY_CONFIRM_X, -1)
        confirmY = prefs.getInt(KEY_CONFIRM_Y, -1)
        lookDownX = prefs.getInt(KEY_LOOK_DOWN_X, -1)
        lookDownY = prefs.getInt(KEY_LOOK_DOWN_Y, -1)
        fav1X = prefs.getInt(KEY_FAV1_X, -1)
        fav1Y = prefs.getInt(KEY_FAV1_Y, -1)
        fav2X = prefs.getInt(KEY_FAV2_X, -1)
        fav2Y = prefs.getInt(KEY_FAV2_Y, -1)
        fav3X = prefs.getInt(KEY_FAV3_X, -1)
        fav3Y = prefs.getInt(KEY_FAV3_Y, -1)
        fav4X = prefs.getInt(KEY_FAV4_X, -1)
        fav4Y = prefs.getInt(KEY_FAV4_Y, -1)
        fav5X = prefs.getInt(KEY_FAV5_X, -1)
        fav5Y = prefs.getInt(KEY_FAV5_Y, -1)
        resetEnabled = prefs.getBoolean(KEY_RESET_ENABLED, false) &&
            menuX >= 0 && menuY >= 0 &&
            leaveX >= 0 && leaveY >= 0 &&
            confirmX >= 0 && confirmY >= 0
    }

    companion object {
        private const val TAG = "AutoHold"
        private const val RELEASE_MS = 3000L
        private const val TAP_MS = 250L
        private const val FIRST_TAP_DELAY_MS = 100L
        private const val SECOND_TAP_DELAY_MS = 300L
        private const val RESET_INTERVAL_MS = 15 * 60 * 1000L
        private const val RESET_MENU_DELAY_MS = 300L
        private const val RESET_LEAVE_DELAY_MS = RESET_MENU_DELAY_MS + 5 * 1000L
        private const val RESET_CONFIRM_DELAY_MS = RESET_LEAVE_DELAY_MS + 5 * 1000L
        private const val RESET_FAVORITES_DELAY_MS = RESET_CONFIRM_DELAY_MS + 30 * 1000L
        private const val POST_FAVORITES_RESUME_DELAY_MS = 60 * 1000L
        private const val LOOK_DOWN_MS = 500L
        private const val LOOK_DOWN_DISTANCE = 600f
        private const val FAVORITE_TAP_INTERVAL_MS = 15_000L
        private val STROKE_MS = (GestureDescription.getMaxGestureDuration() - 100L).coerceAtMost(59900L)

        private var instance: HoldAccessibilityService? = null

        fun toggle() {
            instance?.toggleHold()
        }

        fun start() {
            instance?.startHold()
        }

        fun isActive(): Boolean = instance?.active == true

        fun isAvailable(): Boolean = instance != null
    }
}
