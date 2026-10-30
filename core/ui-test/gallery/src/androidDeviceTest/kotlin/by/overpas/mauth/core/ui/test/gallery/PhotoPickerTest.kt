package by.overpas.mauth.core.ui.test.gallery

import android.graphics.BitmapFactory
import android.net.Uri
import androidx.test.core.app.ActivityScenario
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import java.util.concurrent.CompletableFuture
import java.util.concurrent.TimeUnit

private const val PICK_TIMEOUT_SECONDS = 10L

internal class PhotoPickerTest {

    @get:Rule
    val galleryImage = GalleryImage("grid.png")

    @Test
    fun pickedImageIsTheSuppliedImage() {
        val sut = PhotoPicker

        val pickedImageSize = ActivityScenario.launch(PickImageActivity::class.java).use { scenario ->
            val result = CompletableFuture<Uri?>()
            scenario.onActivity { activity -> activity.pickedImage.thenAccept(result::complete) }
            sut.pickNewestImage()
            val pickedImage = checkNotNull(result.get(PICK_TIMEOUT_SECONDS, TimeUnit.SECONDS)) {
                "The picker returned no image"
            }
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            InstrumentationRegistry.getInstrumentation().targetContext.contentResolver
                .openInputStream(pickedImage)
                .use { BitmapFactory.decodeStream(it, null, bounds) }
            "${bounds.outWidth}x${bounds.outHeight}"
        }

        assertEquals("900x1200", pickedImageSize)
    }
}
