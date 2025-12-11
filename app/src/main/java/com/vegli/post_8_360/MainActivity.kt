package com.vegli.post_8_360

import android.annotation.SuppressLint
import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.snackbar.Snackbar
import com.google.firebase.FirebaseApp
import com.google.firebase.firestore.ListenerRegistration
import com.vegli.post_8_360.databinding.ActivityMainBinding
import com.vegli.post_8_360.model.Task

class MainActivity : AppCompatActivity(), TaskAdapter.Listener {

    private lateinit var binding: ActivityMainBinding
    private lateinit var adapter: TaskAdapter
    private var listenerReg: ListenerRegistration? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        FirebaseApp.initializeApp(this)

        // PERBAIKAN DI SINI
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.rootView)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        adapter = TaskAdapter(mutableListOf(), this)
        binding.rvTasks.layoutManager = LinearLayoutManager(this)
        binding.rvTasks.adapter = adapter

        binding.btnAdd.setOnClickListener {
            TaskDialog(this).showAdd { task ->
                FirebaseHelper.addTask(task) { ok, err ->
                    runOnUiThread {
                        if (ok) showCustomSnackbar("Tugas ditambahkan")
                        else Toast.makeText(this, "Save failed: $err", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }

        listenTasks()
    }

    private fun listenTasks() {
        listenerReg = FirebaseHelper.listenTasks { list ->
            runOnUiThread {
                if (list.isEmpty()) {
                    binding.layoutEmpty.visibility = View.VISIBLE
                    binding.rvTasks.visibility = View.GONE
                } else {
                    binding.layoutEmpty.visibility = View.GONE
                    binding.rvTasks.visibility = View.VISIBLE
                    adapter.setItems(list)
                }
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        listenerReg?.remove()
    }

    override fun onEdit(task: Task) {
        TaskDialog(this).showEdit(task) { updated ->
            FirebaseHelper.updateTask(updated) { ok, err ->
                runOnUiThread {
                    if (ok) showCustomSnackbar("Tugas diperbarui")
                    else Toast.makeText(this, "Update failed: $err", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    override fun onDelete(taskId: String) {
        FirebaseHelper.deleteTask(taskId) { ok, err ->
            runOnUiThread {
                if (ok) showCustomSnackbar("Tugas dihapus")
                else Toast.makeText(this, "Delete failed: $err", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onToggleDone(task: Task) {
        FirebaseHelper.updateTask(task) { ok, err ->
            if (!ok) runOnUiThread {
                Toast.makeText(this, "Update failed: $err", Toast.LENGTH_SHORT).show()
            }
        }
    }

    @SuppressLint("InflateParams", "RestrictedApi")
    private fun showCustomSnackbar(message: String) {

        val snackbar = Snackbar.make(findViewById(R.id.rootView), "", Snackbar.LENGTH_SHORT)

        val layout = snackbar.view as Snackbar.SnackbarLayout
        layout.setBackgroundColor(Color.TRANSPARENT)
        layout.setPadding(0, 0, 0, 0)

        val customView = LayoutInflater.from(this)
            .inflate(R.layout.snackbar_custom, null)

        val txt = customView.findViewById<TextView>(R.id.txtMessage)
        txt.text = message

        layout.addView(customView, 0)

        snackbar.show()
    }
}
