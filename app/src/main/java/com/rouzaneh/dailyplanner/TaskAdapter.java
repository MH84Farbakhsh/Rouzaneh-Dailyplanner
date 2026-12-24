package com.rouzaneh.dailyplanner;

import android.graphics.Paint;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class TaskAdapter extends RecyclerView.Adapter<TaskAdapter.TaskViewHolder> {

    public interface Listener {
        void onTaskClicked(Task task);

        void onTaskStatusChanged(Task task, boolean isDone);

        void onDeleteClicked(Task task);
    }

    private final List<Task> tasks = new ArrayList<>();
    private final Listener listener;

    public TaskAdapter(Listener listener) {
        this.listener = listener;
    }

    public void setTasks(List<Task> newTasks) {
        tasks.clear();

        if (newTasks != null) {
            tasks.addAll(newTasks);
        }

        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public TaskViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent,
            int viewType
    ) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_task, parent, false);

        return new TaskViewHolder(view);
    }

    @Override
    public void onBindViewHolder(
            @NonNull TaskViewHolder holder,
            int position
    ) {
        Task task = tasks.get(position);

        holder.textTitle.setText(task.getTitle());

        String displayedDate = PersianDisplay.jalaliDate(task.getDate());
        String displayedTime = PersianDisplay.persianTime(task.getTime());

        holder.textDateTime.setText(
                "تاریخ: " + displayedDate + "  |  ساعت: " + displayedTime
        );

        holder.checkDone.setOnCheckedChangeListener(null);
        holder.checkDone.setChecked(task.isDone());

        if (task.isDone()) {
            holder.textStatus.setText("انجام‌شده");
            holder.textStatus.setTextColor(
                    holder.itemView.getContext().getColor(R.color.success)
            );
            holder.textTitle.setPaintFlags(
                    holder.textTitle.getPaintFlags()
                            | Paint.STRIKE_THRU_TEXT_FLAG
            );
        } else {
            holder.textStatus.setText("در انتظار انجام");
            holder.textStatus.setTextColor(
                    holder.itemView.getContext().getColor(R.color.text_secondary)
            );
            holder.textTitle.setPaintFlags(
                    holder.textTitle.getPaintFlags()
                            & ~Paint.STRIKE_THRU_TEXT_FLAG
            );
        }

        holder.checkDone.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (listener != null && isChecked != task.isDone()) {
                listener.onTaskStatusChanged(task, isChecked);
            }
        });

        holder.itemView.setOnClickListener(view -> {
            if (listener != null) {
                listener.onTaskClicked(task);
            }
        });

        holder.buttonDelete.setOnClickListener(view -> {
            if (listener != null) {
                listener.onDeleteClicked(task);
            }
        });
    }

    @Override
    public int getItemCount() {
        return tasks.size();
    }

    static class TaskViewHolder extends RecyclerView.ViewHolder {

        final CheckBox checkDone;
        final TextView textTitle;
        final TextView textDateTime;
        final TextView textStatus;
        final ImageButton buttonDelete;

        TaskViewHolder(@NonNull View itemView) {
            super(itemView);

            checkDone = itemView.findViewById(R.id.checkTaskDone);
            textTitle = itemView.findViewById(R.id.textTaskTitle);
            textDateTime = itemView.findViewById(R.id.textTaskDateTime);
            textStatus = itemView.findViewById(R.id.textTaskStatus);
            buttonDelete = itemView.findViewById(R.id.buttonDeleteTask);
        }
    }
}