package com.mrbachorecz.noalcohol.e2e

import android.content.Context
import android.content.Intent
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.filters.LargeTest
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.By
import androidx.test.uiautomator.BySelector
import androidx.test.uiautomator.UiDevice
import androidx.test.uiautomator.UiObject2
import androidx.test.uiautomator.Until
import com.mrbachorecz.noalcohol.storage.readLastDrinkingDate
import org.junit.Assume.assumeTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.time.LocalDate

/**
 * Watch half of the phone ↔ watch end-to-end test (scripts/e2e-phone-wear.ps1).
 *
 * Runs after PhoneSetLastDrinkDateE2ETest has set the date on the paired phone. Waits until
 * the date has arrived over the Wearable Data Layer, then checks the watch's blue circle.
 *
 * Instrumentation argument: daysAgo (required; the test is skipped without it, because it
 * means nothing unless the phone half has just run).
 */
@RunWith(AndroidJUnit4::class)
@LargeTest
class WearShowsSyncedDaysE2ETest {

    private val instrumentation = InstrumentationRegistry.getInstrumentation()
    private val context: Context = instrumentation.targetContext
    private val device: UiDevice = UiDevice.getInstance(instrumentation)

    @Test
    fun daysSetOnPhone_areShownInBlueCircle() {
        val daysArg = InstrumentationRegistry.getArguments().getString("daysAgo")
        assumeTrue("Run through scripts/e2e-phone-wear.ps1 (needs -e daysAgo)", daysArg != null)
        val daysAgo = daysArg!!.toInt()
        val expectedDate = LocalDate.now().minusDays(daysAgo.toLong()).toString()
        val unit = if (daysAgo == 1) "DAY" else "DAYS"

        device.wakeUp()
        // Opening the app also asks the phone to push its date again.
        launchApp()

        waitUntil(
            timeoutMs = 60_000,
            failureMessage = {
                "Date never arrived from the phone: watch has '${readLastDrinkingDate(context)}', " +
                    "expected '$expectedDate'. Are the emulators paired?"
            }
        ) { readLastDrinkingDate(context) == expectedDate }

        // Reopen so the screen shows the synced date.
        launchApp()
        device.waitFor(By.text("$daysAgo"))
        device.waitFor(By.text(unit))
    }

    private fun launchApp() {
        val intent = requireNotNull(
            context.packageManager.getLaunchIntentForPackage(context.packageName)
        ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
        context.startActivity(intent)
    }

    private fun waitUntil(
        timeoutMs: Long,
        failureMessage: () -> String,
        condition: () -> Boolean
    ) {
        val deadline = System.currentTimeMillis() + timeoutMs
        while (!condition()) {
            if (System.currentTimeMillis() > deadline) throw AssertionError(failureMessage())
            Thread.sleep(500)
        }
    }
}

private fun UiDevice.waitFor(selector: BySelector, timeoutMs: Long = 10_000): UiObject2 =
    wait(Until.findObject(selector), timeoutMs)
        ?: throw AssertionError("Timed out after ${timeoutMs}ms waiting for $selector")
