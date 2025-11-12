package com.example.appsqlite.views

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.room.Room
import com.example.appsqlite.adapter.TaskAdapter
import com.example.appsqlite.databinding.ActivityMainBinding
import com.example.appsqlite.db.Task
import com.example.appsqlite.db.TaskDao
import com.example.appsqlite.db.TaskDatabase

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private lateinit var dao: TaskDao
    private lateinit var adapter: TaskAdapter
    private var taskList = ArrayList<Task>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val db = Room.databaseBuilder(
            applicationContext,
            TaskDatabase::class.java,
            "Task_DB"
        ).allowMainThreadQueries().build()

        dao = db.getTaskDao()

        setupRecyclerView()
        setupSearchBar()

        binding.addTaskBtn.setOnClickListener {
            val intent = Intent(this@MainActivity, AddTaskActivity::class.java)
            startActivity(intent)
        }
    }

    override fun onResume() {
        super.onResume()
        loadTasks()
    }

    private fun setupRecyclerView() {
        binding.recyclerView.layoutManager = LinearLayoutManager(this)
        adapter = TaskAdapter(taskList, object : TaskAdapter.TaskClickListener {
            override fun onTaskClick(task: Task) {
                // Optional: Show task details or nothing
            }

            override fun onTaskLongClick(task: Task) {
                // Optional: Keep for additional functionality
            }

            override fun onTaskStatusChanged(task: Task, isCompleted: Boolean) {
                val updatedTask = Task(
                    task.id,
                    task.title,
                    task.description,
                    task.dueDate,
                    isCompleted
                )
                dao.updateTask(updatedTask)
                loadTasks()
            }

            override fun onEditClick(task: Task) {
                openEditActivity(task)
            }

            override fun onDeleteClick(task: Task) {
                showDeleteDialog(task)
            }
        })
        binding.recyclerView.adapter = adapter
    }

    private fun setupSearchBar() {
        binding.searchEditText.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                val query = s.toString()
                searchTasks(query)

                // Show/hide clear button
                binding.btnClearSearch.visibility = if (query.isNotEmpty()) View.VISIBLE else View.GONE
            }

            override fun afterTextChanged(s: Editable?) {}
        })

        binding.btnClearSearch.setOnClickListener {
            binding.searchEditText.text.clear()
        }
    }

    private fun loadTasks() {
        taskList.clear()
        val query = binding.searchEditText.text.toString()

        if (query.isEmpty()) {
            taskList.addAll(dao.getAllTasks())
        } else {
            taskList.addAll(dao.searchTasks(query))
        }

        adapter.notifyDataSetChanged()
        updateUI()
    }

    private fun searchTasks(query: String) {
        taskList.clear()
        if (query.isEmpty()) {
            taskList.addAll(dao.getAllTasks())
        } else {
            taskList.addAll(dao.searchTasks(query))
        }
        adapter.notifyDataSetChanged()
        updateUI()
    }

    private fun updateUI() {
        // Update task count
        val totalTasks = dao.getAllTasks().size
        binding.tvTaskCount.text = "$totalTasks ${if (totalTasks == 1) "task" else "tasks"}"

        // Show/hide empty state
        if (taskList.isEmpty()) {
            binding.emptyStateLayout.visibility = View.VISIBLE
            binding.recyclerView.visibility = View.GONE
        } else {
            binding.emptyStateLayout.visibility = View.GONE
            binding.recyclerView.visibility = View.VISIBLE
        }
    }

    private fun openEditActivity(task: Task) {
        val intent = Intent(this@MainActivity, AddTaskActivity::class.java)
        intent.putExtra("TASK_ID", task.id)
        intent.putExtra("TASK_TITLE", task.title)
        intent.putExtra("TASK_DESC", task.description)
        intent.putExtra("TASK_DATE", task.dueDate)
        intent.putExtra("TASK_STATUS", task.isCompleted)
        startActivity(intent)
    }

    private fun showDeleteDialog(task: Task) {
        val builder = AlertDialog.Builder(this)
        builder.setTitle("Delete Task")
        builder.setMessage("Are you sure you want to delete \"${task.title}\"?")
        builder.setPositiveButton("Delete") { dialog, which ->
            dao.deleteTask(task)
            loadTasks()
        }
        builder.setNegativeButton("Cancel") { dialog, which ->
            dialog.dismiss()
        }
        val dialog = builder.create()
        dialog.show()

        // Customize button colors
        dialog.getButton(AlertDialog.BUTTON_POSITIVE)?.setTextColor(resources.getColor(android.R.color.holo_red_dark))
    }
}