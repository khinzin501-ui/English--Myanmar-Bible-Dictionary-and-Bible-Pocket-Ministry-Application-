package com.bible.dictionary

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.doOnTextChanged
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class MainActivity : AppCompatActivity() {
    private lateinit var adapter: BookAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val books = findPdfAssets("pdfs")
            .sortedWith(compareBy(String.CASE_INSENSITIVE_ORDER) { it.removeSuffix(".pdf") })

        val list = findViewById<RecyclerView>(R.id.bookList)
        val empty = findViewById<TextView>(R.id.emptyView)
        adapter = BookAdapter(books) { fileName ->
            startActivity(
                Intent(this, PdfReaderActivity::class.java)
                    .putExtra(PdfReaderActivity.EXTRA_ASSET_PATH, "pdfs/$fileName")
                    .putExtra(PdfReaderActivity.EXTRA_TITLE, fileName.removeSuffix(".pdf"))
            )
        }
        list.layoutManager = LinearLayoutManager(this)
        list.adapter = adapter
        val noBooksFound = adapter.itemCount == 0
        list.visibility = if (noBooksFound) View.GONE else View.VISIBLE
        empty.visibility = if (noBooksFound) View.VISIBLE else View.GONE

        findViewById<com.google.android.material.textfield.TextInputEditText>(R.id.searchInput)
            .doOnTextChanged { text, _, _, _ ->
                adapter.filter(text?.toString().orEmpty())
                val isEmpty = adapter.itemCount == 0
                list.visibility = if (isEmpty) View.GONE else View.VISIBLE
                empty.visibility = if (isEmpty) View.VISIBLE else View.GONE
            }
    }

    private fun findPdfAssets(directory: String): List<String> {
        val found = mutableListOf<String>()
        assets.list(directory).orEmpty().forEach { entry ->
            val relativePath = "$directory/$entry"
            val nested = assets.list(relativePath).orEmpty()
            if (nested.isEmpty()) {
                if (entry.endsWith(".pdf", ignoreCase = true)) {
                    found.add(relativePath.removePrefix("pdfs/"))
                }
            } else {
                found.addAll(findPdfAssets(relativePath))
            }
        }
        return found.distinct()
    }

    private class BookAdapter(
        private val allBooks: List<String>,
        private val onClick: (String) -> Unit
    ) : RecyclerView.Adapter<BookViewHolder>() {
        private var books = allBooks

        fun filter(query: String) {
            val needle = query.trim()
            books = if (needle.isEmpty()) {
                allBooks
            } else {
                allBooks.filter {
                    it.removeSuffix(".pdf").contains(needle, ignoreCase = true)
                }
            }
            notifyDataSetChanged()
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BookViewHolder {
            val view = LayoutInflater.from(parent.context)
                .inflate(R.layout.item_book, parent, false)
            return BookViewHolder(view, onClick)
        }

        override fun onBindViewHolder(holder: BookViewHolder, position: Int) =
            holder.bind(books[position])

        override fun getItemCount(): Int = books.size
    }

    private class BookViewHolder(
        itemView: View,
        private val onClick: (String) -> Unit
    ) : RecyclerView.ViewHolder(itemView) {
        private val title = itemView.findViewById<TextView>(R.id.bookTitle)
        private var fileName: String? = null

        init {
            itemView.setOnClickListener { fileName?.let(onClick) }
        }

        fun bind(name: String) {
            fileName = name
            title.text = name.removeSuffix(".pdf")
        }
    }
}
