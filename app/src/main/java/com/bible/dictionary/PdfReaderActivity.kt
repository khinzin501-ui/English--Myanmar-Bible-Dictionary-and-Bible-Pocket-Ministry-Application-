package com.bible.dictionary

import android.graphics.Bitmap
import android.graphics.pdf.PdfRenderer
import android.os.Bundle
import android.os.ParcelFileDescriptor
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.appbar.MaterialToolbar
import java.io.File
import java.io.FileOutputStream

class PdfReaderActivity : AppCompatActivity() {
    companion object {
        const val EXTRA_ASSET_PATH = "extra_asset_path"
        const val EXTRA_TITLE = "extra_title"
    }

    private var renderer: PdfRenderer? = null
    private var descriptor: ParcelFileDescriptor? = null
    private var tempFile: File? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_pdf_reader)

        val title = intent.getStringExtra(EXTRA_TITLE).orEmpty()
        val toolbar = findViewById<MaterialToolbar>(R.id.toolbar)
        toolbar.title = title
        toolbar.setNavigationIcon(androidx.appcompat.R.drawable.abc_ic_ab_back_material)
        toolbar.setNavigationOnClickListener { finish() }

        val assetPath = intent.getStringExtra(EXTRA_ASSET_PATH) ?: return
        try {
            val cachedFile = File.createTempFile("opened_", ".pdf", cacheDir)
            tempFile = cachedFile
            assets.open(assetPath).use { input ->
                FileOutputStream(cachedFile).use { output ->
                    input.copyTo(output)
                }
            }
            descriptor = ParcelFileDescriptor.open(cachedFile, ParcelFileDescriptor.MODE_READ_ONLY)
            renderer = PdfRenderer(descriptor!!)

            val pageList = findViewById<RecyclerView>(R.id.pageList)
            pageList.layoutManager = LinearLayoutManager(this)
            pageList.adapter = PageAdapter(renderer!!)
        } catch (error: Exception) {
            Log.e("PdfReaderActivity", "Unable to open PDF asset: $assetPath", error)
            Toast.makeText(this, "$title — ဖွင့်၍မရပါ", Toast.LENGTH_LONG).show()
        }
    }

    override fun onDestroy() {
        renderer?.close()
        descriptor?.close()
        tempFile?.delete()
        super.onDestroy()
    }

    private class PageAdapter(private val renderer: PdfRenderer) :
        RecyclerView.Adapter<PageViewHolder>() {
        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PageViewHolder {
            val view = LayoutInflater.from(parent.context)
                .inflate(R.layout.item_pdf_page, parent, false)
            return PageViewHolder(view)
        }

        override fun onBindViewHolder(holder: PageViewHolder, position: Int) {
            holder.clear()
            renderer.openPage(position).use { page ->
                val maxWidth =
                    (holder.itemView.resources.displayMetrics.widthPixels -
                        (16 * holder.itemView.resources.displayMetrics.density).toInt())
                        .coerceAtLeast(1)
                val scale = maxWidth.toDouble() / page.width
                val width = maxWidth
                val height = (page.height * scale).toInt().coerceAtLeast(1)
                val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
                bitmap.eraseColor(0xFFFFFFFF.toInt())
                page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                holder.bind(bitmap)
            }
        }

        override fun onViewRecycled(holder: PageViewHolder) {
            holder.clear()
        }

        override fun getItemCount(): Int = renderer.pageCount
    }

    private class PageViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val image = itemView.findViewById<ImageView>(R.id.pageImage)

        fun bind(bitmap: Bitmap) {
            image.setImageBitmap(bitmap)
        }

        fun clear() {
            val bitmap = (image.drawable as? android.graphics.drawable.BitmapDrawable)?.bitmap
            image.setImageDrawable(null)
            bitmap?.takeIf { !it.isRecycled }?.recycle()
        }
    }
}
