package com.bible.dictionary

import android.content.Context
import android.content.Intent
import android.graphics.drawable.BitmapDrawable
import android.graphics.pdf.PdfRenderer
import android.os.ParcelFileDescriptor
import android.widget.ImageView
import androidx.recyclerview.widget.RecyclerView
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.contrib.RecyclerViewActions
import androidx.test.espresso.matcher.ViewMatchers.withId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File

@RunWith(AndroidJUnit4::class)
class PdfReaderScrollingTest {
    @Test
    fun canScrollToAndRenderTheLastPage() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val pdfFile = File(context.cacheDir, "scroll-test.pdf")
        context.assets.open("pdfs/Deuteronomy.pdf").use { input ->
            pdfFile.outputStream().use { output -> input.copyTo(output) }
        }
        val pageCount = ParcelFileDescriptor.open(
            pdfFile,
            ParcelFileDescriptor.MODE_READ_ONLY
        ).use { descriptor ->
            PdfRenderer(descriptor).use { it.pageCount }
        }
        assertTrue("Fixture PDF must have multiple pages", pageCount > 1)

        val intent = Intent(context, PdfReaderActivity::class.java)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            .putExtra(PdfReaderActivity.EXTRA_ASSET_PATH, "pdfs/Deuteronomy.pdf")
            .putExtra(PdfReaderActivity.EXTRA_TITLE, "Deuteronomy")

        ActivityScenario.launch<PdfReaderActivity>(intent).use {
            onView(withId(R.id.pageList))
                .perform(RecyclerViewActions.scrollToPosition<RecyclerView.ViewHolder>(pageCount - 1))
            onView(withId(R.id.pageList)).check { view, noViewFound ->
                assertNull(noViewFound)
                val pages = view as RecyclerView
                assertEquals(pageCount, pages.adapter?.itemCount)
                assertTrue("Page list must be vertically scrollable", pages.computeVerticalScrollOffset() > 0)

                val lastPage = pages.findViewHolderForAdapterPosition(pageCount - 1)
                assertNotNull("The final PDF page must be attached after scrolling", lastPage)
                val image = lastPage!!.itemView.findViewById<ImageView>(R.id.pageImage)
                val bitmap = (image.drawable as? BitmapDrawable)?.bitmap
                assertNotNull("The final PDF page must be rendered", bitmap)
                val renderedBitmap = bitmap ?: throw AssertionError("Final PDF page has no bitmap")
                assertTrue(renderedBitmap.width > 0 && renderedBitmap.height > 0)
            }
        }

        pdfFile.delete()
    }
}
