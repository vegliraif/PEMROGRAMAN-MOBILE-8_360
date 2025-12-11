package com.vegli.post_8_360

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.vegli.post_8_360.model.Task

class TaskAdapter(
    private var items: MutableList<Task> = mutableListOf(),
    private val listener: Listener
) : RecyclerView.Adapter<TaskAdapter.VH>() {

    interface Listener {
        fun onEdit(task: Task)
        fun onDelete(taskId: String)
        fun onToggleDone(task: Task)
    }

    fun setItems(newItems: List<Task>) {
        items = newItems.toMutableList()
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val v = LayoutInflater.from(parent.context).inflate(R.layout.task_item, parent, false)
        return VH(v)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val t = items[position]
        holder.bind(t)
    }

    override fun getItemCount(): Int = items.size

    inner class VH(view: View) : RecyclerView.ViewHolder(view) {
        private val card = view.findViewById<View>(R.id.cardTask)
        private val chk: CheckBox = view.findViewById(R.id.checkTask)
        private val tvTitle: TextView = view.findViewById(R.id.txtTitle)
        private val tvDesc: TextView = view.findViewById(R.id.txtDescription)
        private val tvDate: TextView = view.findViewById(R.id.txtDeadline)
        private val btnDelete: ImageView = view.findViewById(R.id.btnDelete)

        fun bind(task: Task) {

            chk.isChecked = task.isDone
            tvTitle.text = task.title
            tvDesc.text = task.description ?: ""
            tvDate.text = task.deadline ?: ""

            if (task.isDone) {
                card.setBackgroundResource(R.drawable.bg_task_done)
                tvTitle.setTextColor(Color.GRAY)
                tvDesc.setTextColor(Color.GRAY)
                tvTitle.alpha = 0.6f
                tvDesc.alpha = 0.6f
                tvDate.setTextColor(Color.BLACK)
                tvDate.alpha = 0.6f

            } else {
                card.setBackgroundResource(R.drawable.bg_task_normal)
                tvTitle.setTextColor(Color.WHITE)
                tvDesc.setTextColor(Color.parseColor("#DDDDDD"))
                tvTitle.alpha = 1f
                tvDesc.alpha = 1f
                tvDate.setTextColor(Color.BLACK)
                tvDate.alpha = 1f
            }

            chk.setOnCheckedChangeListener(null)
            chk.setOnCheckedChangeListener { _, isChecked ->
                task.isDone = isChecked
                listener.onToggleDone(task)
            }

            itemView.setOnClickListener { listener.onEdit(task) }
            btnDelete.setOnClickListener { listener.onDelete(task.id) }
        }
    }
}
