package com.example.todoappp;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.ImageButton;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;


public class TaskAdapter extends RecyclerView.Adapter<TaskAdapter.TaskViewHolder>  {

    ArrayList<Task> taskList;
    OnTaskDeleteListener deleteListener;
    OnTaskCheckListener checkListener;
    public TaskAdapter(ArrayList<Task> taskList,
                       OnTaskDeleteListener deleteListener,
                       OnTaskCheckListener checkListener) {
        this.taskList = taskList;
        this.deleteListener = deleteListener;
        this.checkListener = checkListener;
    }

    @NonNull
    @Override
    public TaskViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_task, parent, false);
        return new TaskViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TaskViewHolder holder, int position) {
        Task task = taskList.get(position);

        holder.tvTask.setText(task.getTitle());
        holder.checkBox.setOnCheckedChangeListener(null);
        holder.checkBox.setChecked(task.isCompleted());
        holder.checkBox.setOnCheckedChangeListener((buttonView, isChecked) -> {
            checkListener.onCheck(holder.getAdapterPosition(), isChecked);
        });

        holder.btnDelete.setOnClickListener(v -> {
            deleteListener.onDelete(holder.getAdapterPosition());
        });
    }

    @Override
    public int getItemCount() {
        return taskList.size();
    }
    static class TaskViewHolder extends RecyclerView.ViewHolder {
        TextView tvTask;
        CheckBox checkBox;
        ImageButton btnDelete;

        public TaskViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTask = itemView.findViewById(R.id.tvTask);
            checkBox = itemView.findViewById(R.id.checkBox);
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }
    }
}

