package com.mrbachorecz.noalcohol.e2e

import android.content.Context
import android.content.Intent
import androidx.core.content.edit
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.filters.LargeTest
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.By
import androidx.test.uiautomator.BySelector
import androidx.test.uiautomator.UiDevice
import androidx.test.uiautomator.UiObject2
import androidx.test.uiautomator.Until
import com.mrbachorecz.noalcohol.storage.APP_PREFS_NAME
import com.mrbachorecz.noalcohol.storage.readLastDrinkingDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.time.LocalDate
import java.time.chrono.IsoChronology
import java.time.format.DateTimeFormatterBuilder
import java.time.format.FormatStyle
import java.util.Locale

/**
 * Phone half of the phone ↔ watch end-to-end test (scripts/e2e-phone-wear.ps1).
 *
 * Onboards from a clean state, enters "daysAgo" days before today as the last-drink date,
 * and checks the big blue circle. Setting the date also pushes it to the paired watch,
 * which WearShowsSyncedDaysE2ETest (wear module) then checks.
 *
 * UI Automator is used instead of the Compose test APIs because the main screen runs an
 * endless snowfall animation in December and January, so Compose would never become idle.
 *
 * Instrumentation argument: daysAgo (default 10). Needs an English device locale.
 */
@RunWith(AndroidJUnit4::class)
@LargeTest
class PhoneSetLastDrinkDateE2ETest {

    private val instrumentation = InstrumentationRegistry.getInstrumentation()
    private val context: Context = instrumentation.targetContext
    private val device: UiDevice = UiDevice.getInstance(instrumentation)
    private val daysAgo: Int =
        InstrumentationRegistry.getArguments().getString("daysAgo")?.toInt() ?: 10

    @Before
    fun startFromCleanState() {
        context.getSharedPreferences(APP_PREFS_NAME, Context.MODE_PRIVATE)
            .edit(commit = true) { clear() }
        device.wakeUp()
        device.pressHome()
    }

    @Test
    fun settingLastDrinkDate_showsDaysInBlueCircle() {
        val lastDrink = LocalDate.now().minusDays(daysAgo.toLong())
        val unit = if (daysAgo == 1) "DAY" else "DAYS"

        launchApp()
        device.waitFor(By.text("Start Now")).click()

        // Material 3 date picker: switch to keyboard entry and type the date.
        device.waitFor(By.desc("Switch to text input mode")).click()
        device.waitFor(By.clazz("android.widget.EditText"))
            .setText(dateDigitsForCurrentLocale(lastDrink))
        device.waitFor(By.text("OK")).click()

        val circle = device.waitFor(
            By.desc("$daysAgo $unit. Long press to reset streak."),
            timeoutMs = 15_000
        )
        assertNotNull("Day count missing in circle", circle.findObject(By.text("$daysAgo")))
        assertNotNull("Unit missing in circle", circle.findObject(By.text(unit)))
        assertEquals(lastDrink.toString(), readLastDrinkingDate(context))
    }

    private fun launchApp() {
        val intent = requireNotNull(
            context.packageManager.getLaunchIntentForPackage(context.packageName)
        ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
        context.startActivity(intent)
    }

    /**
     * The picker's text field takes digits only, in the order of the locale's short date
     * pattern (e.g. MMddyyyy for en-US, ddMMyyyy for en-GB); it adds the separators itself.
     */
    private fun dateDigitsForCurrentLocale(date: LocalDate): String {
        val pattern = DateTimeFormatterBuilder.getLocalizedDateTimePattern(
            FormatStyle.SHORT, null, IsoChronology.INSTANCE, Locale.getDefault()
        )
        return pattern.filter { it in "dMy" }.toList().distinct().joinToString("") {
            when (it) {
                'd' -> "%02d".format(date.dayOfMonth)
                'M' -> "%02d".format(date.monthValue)
                else -> "%04d".format(date.year)
            }
        }
    }
}

private fun UiDevice.waitFor(selector: BySelector, timeoutMs: Long = 10_000): UiObject2 =
    wait(Until.findObject(selector), timeoutMs)
        ?: throw AssertionError("Timed out after ${timeoutMs}ms waiting for $selector")
