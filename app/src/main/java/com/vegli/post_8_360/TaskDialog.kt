package com.vegli.post_8_360

import android.app.DatePickerDialog
import android.content.Context
import android.view.LayoutInflater
import android.widget.EditText
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import com.vegli.post_8_360.model.Task
import java.text.SimpleDateFormat
import java.util.*

class TaskDialog(private val ctx: Context) {

    private val df = SimpleDateFormat("d/M/yyyy", Locale.getDefault())

    fun showAdd(onSave: (Task) -> Unit) {
        val view = LayoutInflater.from(ctx).inflate(R.layout.dialog_task, null)
        val edtTitle = view.findViewById<EditText>(R.id.edtTitle)
        val edtDesc = view.findViewById<EditText>(R.id.edtDescription)
        val txtDate = view.findViewById<TextView>(R.id.txtDeadline)

        txtDate.setOnClickListener { pickDate(txtDate) }
        view.findViewById<TextView>(R.id.btnSave).setOnClickListener { /* handled below */ }

        val dialog = AlertDialog.Builder(ctx)
            .setView(view)
            .create()

        view.findViewById<TextView>(R.id.btnCancel).setOnClickListener { dialog.dismiss() }
        view.findViewById<TextView>(R.id.btnSave).setOnClickListener {
            val title = edtTitle.text.toString().trim()
            if (title.isEmpty()) {
                edtTitle.error = "Judul diperlukan"
                return@setOnClickListener
            }
            val task = Task(title = title,
                description = edtDesc.text.toString().trim(),
                deadline = txtDate.text.toString().takeIf { it.isNotBlank() })
            dialog.dismiss()
            onSave(task)
        }

        dialog.show()
    }

    fun showEdit(existing: Task, onSave: (Task) -> Unit) {
        val view = LayoutInflater.from(ctx).inflate(R.layout.dialog_task, null)
        val edtTitle = view.findViewById<EditText>(R.id.edtTitle)
        val edtDesc = view.findViewById<EditText>(R.id.edtDescription)
        val txtDate = view.findViewById<TextView>(R.id.txtDeadline)

        edtTitle.setText(existing.title)
        edtDesc.setText(existing.description)
        txtDate.text = existing.deadline ?: ""

        txtDate.setOnClickListener { pickDate(txtDate) }

        val dialog = AlertDialog.Builder(ctx).setView(view).create()
        view.findViewById<TextView>(R.id.btnCancel).setOnClickListener { dialog.dismiss() }
        view.findViewById<TextView>(R.id.btnSave).setOnClickListener {
            val title = edtTitle.text.toString().trim()
            if (title.isEmpty()) {
                edtTitle.error = "Judul diperlukan"
                return@setOnClickListener
            }
            existing.title = title
            existing.description = edtDesc.text.toString().trim()
            existing.deadline = txtDate.text.toString().takeIf { it.isNotBlank() }
            dialog.dismiss()
            onSave(existing)
        }
        dialog.show()
    }

    private fun pickDate(target: TextView) {
        val cal = Calendar.getInstance()
        DatePickerDialog(
            ctx,
            { _, y, m, d ->
                val c = Calendar.getInstance()
                c.set(y, m, d)
                target.text = df.format(c.time)
            },
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH),
            cal.get(Calendar.DAY_OF_MONTH)
        ).show()
    }
}
