package com.naval.autohold

import android.app.Activity
import android.os.Bundle
import android.text.InputType
import android.view.Gravity
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.Switch
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val prefs = getSharedPreferences(PREFS, MODE_PRIVATE)
        val xInput = numberInput("X", prefs.getInt(KEY_X, -1))
        val yInput = numberInput("Y", prefs.getInt(KEY_Y, -1))
        val tap1XInput = numberInput("X", prefs.getInt(KEY_TAP1_X, -1))
        val tap1YInput = numberInput("Y", prefs.getInt(KEY_TAP1_Y, -1))
        val tap1Enabled = enabledSwitch(prefs.getBoolean(KEY_TAP1_ENABLED, false))
        val tap2XInput = numberInput("X", prefs.getInt(KEY_TAP2_X, -1))
        val tap2YInput = numberInput("Y", prefs.getInt(KEY_TAP2_Y, -1))
        val tap2Enabled = enabledSwitch(prefs.getBoolean(KEY_TAP2_ENABLED, false))
        val lookDownXInput = numberInput("X", prefs.getInt(KEY_LOOK_DOWN_X, -1))
        val lookDownYInput = numberInput("Y", prefs.getInt(KEY_LOOK_DOWN_Y, -1))
        val fav1XInput = numberInput("X", prefs.getInt(KEY_FAV1_X, -1))
        val fav1YInput = numberInput("Y", prefs.getInt(KEY_FAV1_Y, -1))
        val fav2XInput = numberInput("X", prefs.getInt(KEY_FAV2_X, -1))
        val fav2YInput = numberInput("Y", prefs.getInt(KEY_FAV2_Y, -1))
        val fav3XInput = numberInput("X", prefs.getInt(KEY_FAV3_X, -1))
        val fav3YInput = numberInput("Y", prefs.getInt(KEY_FAV3_Y, -1))
        val fav4XInput = numberInput("X", prefs.getInt(KEY_FAV4_X, -1))
        val fav4YInput = numberInput("Y", prefs.getInt(KEY_FAV4_Y, -1))
        val fav5XInput = numberInput("X", prefs.getInt(KEY_FAV5_X, -1))
        val fav5YInput = numberInput("Y", prefs.getInt(KEY_FAV5_Y, -1))
        val resetEnabled = enabledSwitch(prefs.getBoolean(KEY_RESET_ENABLED, false))
        val menuXInput = numberInput("X", prefs.getInt(KEY_MENU_X, -1))
        val menuYInput = numberInput("Y", prefs.getInt(KEY_MENU_Y, -1))
        val leaveXInput = numberInput("X", prefs.getInt(KEY_LEAVE_X, -1))
        val leaveYInput = numberInput("Y", prefs.getInt(KEY_LEAVE_Y, -1))
        val confirmXInput = numberInput("X", prefs.getInt(KEY_CONFIRM_X, -1))
        val confirmYInput = numberInput("Y", prefs.getInt(KEY_CONFIRM_Y, -1))
        val save = Button(this).apply {
            text = "SAVE"
            setOnClickListener {
                val x = xInput.text.toString().toIntOrNull()
                val y = yInput.text.toString().toIntOrNull()
                val tap1X = tap1XInput.text.toString().toIntOrNull()
                val tap1Y = tap1YInput.text.toString().toIntOrNull()
                val tap2X = tap2XInput.text.toString().toIntOrNull()
                val tap2Y = tap2YInput.text.toString().toIntOrNull()
                val menuX = menuXInput.text.toString().toIntOrNull()
                val menuY = menuYInput.text.toString().toIntOrNull()
                val leaveX = leaveXInput.text.toString().toIntOrNull()
                val leaveY = leaveYInput.text.toString().toIntOrNull()
                val confirmX = confirmXInput.text.toString().toIntOrNull()
                val confirmY = confirmYInput.text.toString().toIntOrNull()
                val lookDownX = lookDownXInput.text.toString().toIntOrNull()
                val lookDownY = lookDownYInput.text.toString().toIntOrNull()
                val fav1X = fav1XInput.text.toString().toIntOrNull()
                val fav1Y = fav1YInput.text.toString().toIntOrNull()
                val fav2X = fav2XInput.text.toString().toIntOrNull()
                val fav2Y = fav2YInput.text.toString().toIntOrNull()
                val fav3X = fav3XInput.text.toString().toIntOrNull()
                val fav3Y = fav3YInput.text.toString().toIntOrNull()
                val fav4X = fav4XInput.text.toString().toIntOrNull()
                val fav4Y = fav4YInput.text.toString().toIntOrNull()
                val fav5X = fav5XInput.text.toString().toIntOrNull()
                val fav5Y = fav5YInput.text.toString().toIntOrNull()
                if (x == null || y == null || x < 0 || y < 0) {
                    Toast.makeText(this@MainActivity, "Invalid hold coordinates", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }
                if (tap1Enabled.isChecked && !validCoordinates(tap1X, tap1Y)) {
                    Toast.makeText(this@MainActivity, "Invalid Tap 1 coordinates", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }
                if (tap2Enabled.isChecked && !validCoordinates(tap2X, tap2Y)) {
                    Toast.makeText(this@MainActivity, "Invalid Tap 2 coordinates", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }
                if (resetEnabled.isChecked && !validCoordinates(menuX, menuY)) {
                    Toast.makeText(this@MainActivity, "Invalid Menu coordinates", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }
                if (resetEnabled.isChecked && !validCoordinates(leaveX, leaveY)) {
                    Toast.makeText(this@MainActivity, "Invalid Leave coordinates", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }
                if (resetEnabled.isChecked && !validCoordinates(confirmX, confirmY)) {
                    Toast.makeText(this@MainActivity, "Invalid Confirm coordinates", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }
                if ((lookDownX != null || lookDownY != null) && !validCoordinates(lookDownX, lookDownY)) {
                    Toast.makeText(this@MainActivity, "Invalid LOOK DOWN coordinates", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }
                
                val editor = prefs.edit()
                    .putInt(KEY_X, x)
                    .putInt(KEY_Y, y)
                    .putBoolean(KEY_TAP1_ENABLED, tap1Enabled.isChecked)
                    .putBoolean(KEY_TAP2_ENABLED, tap2Enabled.isChecked)
                    .putBoolean(KEY_RESET_ENABLED, resetEnabled.isChecked)
                if (validCoordinates(tap1X, tap1Y)) {
                    editor.putInt(KEY_TAP1_X, tap1X!!).putInt(KEY_TAP1_Y, tap1Y!!)
                }
                if (validCoordinates(tap2X, tap2Y)) {
                    editor.putInt(KEY_TAP2_X, tap2X!!).putInt(KEY_TAP2_Y, tap2Y!!)
                }
                if (validCoordinates(menuX, menuY)) {
                    editor.putInt(KEY_MENU_X, menuX!!).putInt(KEY_MENU_Y, menuY!!)
                }
                if (validCoordinates(leaveX, leaveY)) {
                    editor.putInt(KEY_LEAVE_X, leaveX!!).putInt(KEY_LEAVE_Y, leaveY!!)
                }
                if (validCoordinates(confirmX, confirmY)) {
                    editor.putInt(KEY_CONFIRM_X, confirmX!!).putInt(KEY_CONFIRM_Y, confirmY!!)
                }
                if (validCoordinates(lookDownX, lookDownY)) {
                    editor.putInt(KEY_LOOK_DOWN_X, lookDownX!!).putInt(KEY_LOOK_DOWN_Y, lookDownY!!)
                } else {
                    editor.putInt(KEY_LOOK_DOWN_X, -1).putInt(KEY_LOOK_DOWN_Y, -1)
                }
                if (validCoordinates(fav1X, fav1Y)) {
                    editor.putInt(KEY_FAV1_X, fav1X!!).putInt(KEY_FAV1_Y, fav1Y!!)
                } else {
                    editor.putInt(KEY_FAV1_X, -1).putInt(KEY_FAV1_Y, -1)
                }
                if (validCoordinates(fav2X, fav2Y)) {
                    editor.putInt(KEY_FAV2_X, fav2X!!).putInt(KEY_FAV2_Y, fav2Y!!)
                } else {
                    editor.putInt(KEY_FAV2_X, -1).putInt(KEY_FAV2_Y, -1)
                }
                if (validCoordinates(fav3X, fav3Y)) {
                    editor.putInt(KEY_FAV3_X, fav3X!!).putInt(KEY_FAV3_Y, fav3Y!!)
                } else {
                    editor.putInt(KEY_FAV3_X, -1).putInt(KEY_FAV3_Y, -1)
                }
                if (validCoordinates(fav4X, fav4Y)) {
                    editor.putInt(KEY_FAV4_X, fav4X!!).putInt(KEY_FAV4_Y, fav4Y!!)
                } else {
                    editor.putInt(KEY_FAV4_X, -1).putInt(KEY_FAV4_Y, -1)
                }
                if (validCoordinates(fav5X, fav5Y)) {
                    editor.putInt(KEY_FAV5_X, fav5X!!).putInt(KEY_FAV5_Y, fav5Y!!)
                } else {
                    editor.putInt(KEY_FAV5_X, -1).putInt(KEY_FAV5_Y, -1)
                }
                editor.apply()
                Toast.makeText(this@MainActivity, "Saved", Toast.LENGTH_SHORT).show()
            }
        }

        setContentView(ScrollView(this).apply {
            addView(LinearLayout(this@MainActivity).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER
                setPadding(8, 8, 8, 8)
                addView(coordinateRow("HOLD", xInput, yInput, null))
                addView(coordinateRow("LOOK DOWN", lookDownXInput, lookDownYInput, null))
                addView(coordinateRow("FAV 1", fav1XInput, fav1YInput, null))
                addView(coordinateRow("FAV 2", fav2XInput, fav2YInput, null))
                addView(coordinateRow("FAV 3", fav3XInput, fav3YInput, null))
                addView(coordinateRow("FAV 4", fav4XInput, fav4YInput, null))
                addView(coordinateRow("FAV 5", fav5XInput, fav5YInput, null))
                addView(coordinateRow("TAP 1", tap1XInput, tap1YInput, tap1Enabled))
                addView(coordinateRow("TAP 2", tap2XInput, tap2YInput, tap2Enabled))
                addView(switchRow("RESET", resetEnabled))
                addView(coordinateRow("MENU", menuXInput, menuYInput, null))
                addView(coordinateRow("LEAVE", leaveXInput, leaveYInput, null))
                addView(coordinateRow("CONFIRM", confirmXInput, confirmYInput, null))
                addView(save)
            })
        })
    }

    private fun coordinateRow(label: String, x: EditText, y: EditText, enabled: Switch?) =
        LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            addView(TextView(this@MainActivity).apply {
                text = label
                layoutParams = LinearLayout.LayoutParams(120, LinearLayout.LayoutParams.WRAP_CONTENT)
            })
            addView(x)
            addView(y)
            if (enabled != null) addView(enabled)
        }

    private fun switchRow(label: String, enabled: Switch) =
        LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            addView(TextView(this@MainActivity).apply {
                text = label
                layoutParams = LinearLayout.LayoutParams(120, LinearLayout.LayoutParams.WRAP_CONTENT)
            })
            addView(enabled)
        }

    private fun numberInput(hintText: String, value: Int) = EditText(this).apply {
        hint = hintText
        inputType = InputType.TYPE_CLASS_NUMBER
        setSingleLine(true)
        if (value >= 0) setText(value.toString())
        layoutParams = LinearLayout.LayoutParams(120, LinearLayout.LayoutParams.WRAP_CONTENT).apply {
            marginEnd = 8
        }
    }

    private fun enabledSwitch(value: Boolean) = Switch(this).apply {
        text = "ON"
        isChecked = value
    }

    private fun validCoordinates(x: Int?, y: Int?) = x != null && y != null && x >= 0 && y >= 0

}
