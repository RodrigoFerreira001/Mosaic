package dev.catbit.mosaic.client.test.support

import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.core.content.FileProvider
import org.robolectric.Robolectric
import org.robolectric.Shadows.shadowOf
import org.robolectric.util.ReflectionHelpers

/** An activity on screen, as the host app would have. */
fun hostActivity(): ComponentActivity {
    // FileProvider remembers the directories of the app for the whole process, and Robolectric gives each test new ones.
    ReflectionHelpers.getStaticField<MutableMap<*, *>>(FileProvider::class.java, "sCache").clear()
    return Robolectric.buildActivity(ComponentActivity::class.java).setup().get()
}

/** Lets the main thread handle what was posted to it, such as an activity result. */
fun idleMainLooper() = shadowOf(Looper.getMainLooper()).idle()
