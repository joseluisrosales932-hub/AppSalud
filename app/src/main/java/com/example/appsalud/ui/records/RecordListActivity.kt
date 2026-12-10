package com.example.appsalud.ui.records

import android.content.Intent
import android.os.Bundle
import android.view.View
import com.example.appsalud.util.NetworkBaseActivity
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.appsalud.R
import com.example.appsalud.data.RecordRepository
import com.example.appsalud.databinding.ActivityRecordListBinding
import com.example.appsalud.ui.form.AddRecordActivity
import com.example.appsalud.ui.form.EditRecordActivity
import com.example.appsalud.util.applySystemBarInsets
import com.google.android.material.snackbar.Snackbar
import com.google.firebase.firestore.ListenerRegistration

/** Pantalla "ALL": lista de registros. Toca para editar, desliza para eliminar. */
class RecordListActivity : NetworkBaseActivity() {

    private lateinit var binding: ActivityRecordListBinding
    private lateinit var repository: RecordRepository
    private var registration: ListenerRegistration? = null

    private val adapter = RecordAdapter { record ->
        startActivity(EditRecordActivity.newIntent(this, record))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRecordListBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.root.applySystemBarInsets()

        repository = RecordRepository(applicationContext)

        binding.toolbar.setNavigationOnClickListener { finish() }

        binding.recyclerView.layoutManager = LinearLayoutManager(this)
        binding.recyclerView.adapter = adapter
        ItemTouchHelper(SwipeToDeleteCallback(this) { position -> deleteAt(position) })
            .attachToRecyclerView(binding.recyclerView)

        binding.fabAdd.setOnClickListener {
            startActivity(Intent(this, AddRecordActivity::class.java))
        }
    }

    override fun onStart() {
        super.onStart()
        registration = repository.listen { snapshot ->
            adapter.submitList(snapshot.records)
            binding.tvEmpty.visibility = if (snapshot.records.isEmpty()) View.VISIBLE else View.GONE
        }
    }

    override fun onStop() {
        registration?.remove()
        registration = null
        super.onStop()
    }

    private fun deleteAt(position: Int) {
        val record = adapter.currentList.getOrNull(position) ?: return
        repository.delete(record.id)

        Snackbar.make(binding.root, R.string.record_deleted, Snackbar.LENGTH_LONG)
            .setAnchorView(binding.fabAdd)
            .setAction(R.string.undo) { repository.restore(record) }
            .show()
    }
}
