package com.example.appsqlite.adapter

import android.graphics.Paint
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.appsqlite.databinding.TaskItemBinding
import com.example.appsqlite.db.Task

class TaskAdapter(
    private val taskList: List<Task>,
    private val listener: TaskClickListener
) : RecyclerView.Adapter<TaskAdapter.TaskViewHolder>() {

    interface TaskClickListener {
        fun onTaskClick(task: Task)
        fun onTaskLongClick(task: Task)
        fun onTaskStatusChanged(task: Task, isCompleted: Boolean)
        fun onEditClick(task: Task)
        fun onDeleteClick(task: Task)
    }

    inner class TaskViewHolder(val binding: TaskItemBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TaskViewHolder {
        val binding = TaskItemBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return TaskViewHolder(binding)
    }

    override fun onBindViewHolder(holder: TaskViewHolder, position: Int) {
        val task = taskList[position]

        holder.binding.tvTaskTitle.text = task.title
        holder.binding.tvTaskDescription.text = task.description
        holder.binding.tvTaskDate.text = task.dueDate
        holder.binding.checkboxTask.isChecked = task.isCompleted

        if (task.isCompleted) {
            holder.binding.tvTaskTitle.paintFlags =
                holder.binding.tvTaskTitle.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
            holder.binding.tvTaskTitle.alpha = 0.6f
            holder.binding.tvTaskDescription.alpha = 0.6f
        } else {
            holder.binding.tvTaskTitle.paintFlags =
                holder.binding.tvTaskTitle.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()
            holder.binding.tvTaskTitle.alpha = 1f
            holder.binding.tvTaskDescription.alpha = 1f
        }


        holder.binding.checkboxTask.setOnClickListener {
            listener.onTaskStatusChanged(task, holder.binding.checkboxTask.isChecked)
        }


        holder.binding.btnEditTask.setOnClickListener {
            listener.onEditClick(task)
        }

        holder.binding.btnDeleteTask.setOnClickListener {
            listener.onDeleteClick(task)
        }


        holder.binding.root.setOnClickListener {
            listener.onTaskClick(task)
        }

        holder.binding.root.setOnLongClickListener {
            listener.onTaskLongClick(task)
            true
        }
    }

    override fun getItemCount(): Int {
        return taskList.size
    }
}