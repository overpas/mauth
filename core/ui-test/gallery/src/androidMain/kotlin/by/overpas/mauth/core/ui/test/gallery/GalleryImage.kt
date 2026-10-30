package by.overpas.mauth.core.ui.test.gallery

import android.net.Uri
import org.junit.rules.ExternalResource

class GalleryImage(private val image: String) : ExternalResource() {

    private lateinit var uri: Uri

    override fun before() {
        uri = Gallery.add(image)
    }

    override fun after() {
        Gallery.remove(uri)
    }
}
