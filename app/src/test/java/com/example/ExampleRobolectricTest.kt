package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.GestureAction
import com.example.data.GestureBinding
import com.example.data.GestureTrigger
import com.example.data.HomeLayoutMode
import com.example.data.Icon3DStyle
import com.example.data.LauncherPreferencesRepository
import com.example.data.QuickFunctionType
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @Test
    fun `read string from context matches Puro Launcher`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("Puro Launcher", appName)
    }

    @Test
    fun `preferences repository persists hidden apps, gestures, and 3d styles`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repo = LauncherPreferencesRepository(context)

        repo.setAppHidden("com.distraction.social", true)
        repo.setIcon3DStyle(Icon3DStyle.SCULPTED_EMBOSS)
        repo.setLayoutMode(HomeLayoutMode.GRID_3D)
        repo.saveGesture(
            GestureBinding(
                trigger = GestureTrigger.DOUBLE_TAP,
                action = GestureAction.OPEN_HIDDEN_APPS
            )
        )

        val prefs = repo.preferencesFlow.first()
        assertTrue("com.distraction.social" in prefs.hiddenPackages)
        assertEquals(Icon3DStyle.SCULPTED_EMBOSS, prefs.icon3DStyle)
        assertEquals(HomeLayoutMode.GRID_3D, prefs.layoutMode)
        assertEquals(
            GestureAction.OPEN_HIDDEN_APPS,
            prefs.gestures[GestureTrigger.DOUBLE_TAP]?.action
        )
        assertTrue(prefs.favorites.any { it.functionType == QuickFunctionType.TORCH })
    }
}
