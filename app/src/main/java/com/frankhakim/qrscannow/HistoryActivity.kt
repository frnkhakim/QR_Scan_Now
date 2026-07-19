package com.frankhakim.qrscannow

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.appcompat.app.AlertDialog
import androidx.core.net.toUri
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.textfield.TextInputEditText
import kotlinx.coroutines.launch

class HistoryActivity : AppCompatActivity() {

    private lateinit var recycler: RecyclerView
    private lateinit var adapter: HistoryAdapter
    private lateinit var edtSearch: TextInputEditText
    private var scans = mutableListOf<ScanEntity>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_history)

        // Toolbar with back navigation
        val toolbar = findViewById<MaterialToolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        toolbar.setNavigationOnClickListener { finish() }

        recycler = findViewById(R.id.recyclerHistory)
        edtSearch = findViewById(R.id.edtSearch)
        recycler.layoutManager = LinearLayoutManager(this)

        adapter = HistoryAdapter(mutableListOf()) { item ->
            if (item.text.startsWith("http")) {
                AlertDialog.Builder(this)
                    .setTitle("Open Link")
                    .setMessage(item.text)
                    .setPositiveButton("Open") { _, _ ->
                        startActivity(Intent(Intent.ACTION_VIEW, item.text.toUri()))
                    }
                    .setNegativeButton("Dismiss", null)
                    .show()
            }
        }
        recycler.adapter = adapter

        val swipeHandler = object : ItemTouchHelper.SimpleCallback(
            0, ItemTouchHelper.LEFT
        ) {
            override fun onMove(
                recyclerView: RecyclerView,
                viewHolder: RecyclerView.ViewHolder,
                target: RecyclerView.ViewHolder
            ) = false

            override fun onSwiped(
                viewHolder: RecyclerView.ViewHolder,
                direction: Int
            ) {
                val position = viewHolder.adapterPosition
                val item = adapter.getItem(position)

                lifecycleScope.launch {
                    DatabaseProvider
                        .getDatabase(this@HistoryActivity)
                        .scanDao()
                        .delete(item)

                    scans = scans.filter { it.id != item.id }.toMutableList()
                    adapter.update(scans.toMutableList())

                    Toast.makeText(
                        this@HistoryActivity,
                        getString(R.string.scan_deleted),
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }

        ItemTouchHelper(swipeHandler).attachToRecyclerView(recycler)

        edtSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun afterTextChanged(s: Editable?) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                val query = s.toString().lowercase()
                val filtered = scans.filter { it.text.lowercase().contains(query) }
                adapter.update(filtered.toMutableList())
            }
        })

        lifecycleScope.launch {
            scans = DatabaseProvider
                .getDatabase(this@HistoryActivity)
                .scanDao()
                .getAll()
                .toMutableList()

            adapter.update(scans.toMutableList())
        }
    }
}
