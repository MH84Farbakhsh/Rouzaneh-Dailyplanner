package com.rouzaneh.dailyplanner;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity implements TaskAdapter.Listener {

    private static final int REQUEST_ADD_EDIT = 1001;
    private static final int REQUEST_REPORT = 1002;

    private TaskDatabaseHelper databaseHelper;
    private TaskAdapter taskAdapter;

    private RecyclerView recyclerTasks;
    private TextView textEmpty;
    private Spinner spinnerFilter;
    private Button buttonTheme;

    private final List<Task> allTasks = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        ThemeManager.applySavedTheme(this);

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        databaseHelper = new TaskDatabaseHelper(this);

        recyclerTasks = findViewById(R.id.recyclerTasks);
        textEmpty = findViewById(R.id.textEmpty);
        spinnerFilter = findViewById(R.id.spinnerFilter);
        buttonTheme = findViewById(R.id.buttonTheme);

        Button buttonAddTask = findViewById(R.id.buttonAddTask);
        Button buttonReport = findViewById(R.id.buttonReport);

        taskAdapter = new TaskAdapter(this);
        recyclerTasks.setLayoutManager(new LinearLayoutManager(this));
        recyclerTasks.setAdapter(taskAdapter);

        buttonAddTask.setOnClickListener(view -> openAddTaskScreen());
        buttonReport.setOnClickListener(view -> openReportScreen());
        buttonTheme.setOnClickListener(view -> toggleTheme());

        updateThemeButton();

        spinnerFilter.setOnItemSelectedListener(
                new AdapterView.OnItemSelectedListener() {
                    @Override
                    public void onItemSelected(
                            AdapterView<?> parent,
                            View view,
                            int position,
                            long id
                    ) {
                        applyFilter(position);
                    }

                    @Override
                    public void onNothingSelected(AdapterView<?> parent) {
                        applyFilter(0);
                    }
                }
        );

        loadTasks();
    }

    private void toggleTheme() {
        ThemeManager.toggleTheme(this);
    }

    private void updateThemeButton() {
        if (buttonTheme == null) {
            return;
        }

        boolean darkMode = ThemeManager.isDarkMode(this);

        buttonTheme.setText(darkMode ? "☀ روشن" : "☾ تاریک");
        buttonTheme.setContentDescription(
                darkMode ? "تغییر به تم روشن" : "تغییر به تم تاریک"
        );
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (databaseHelper != null) {
            loadTasks();
        }

        updateThemeButton();
    }

    private void openAddTaskScreen() {
        Intent intent = new Intent(this, AddEditActivity.class);
        startActivityForResult(intent, REQUEST_ADD_EDIT);
    }

    private void openReportScreen() {
        Intent intent = new Intent(this, ReportActivity.class);
        startActivityForResult(intent, REQUEST_REPORT);
    }

    private void loadTasks() {
        if (databaseHelper == null || taskAdapter == null) {
            return;
        }

        allTasks.clear();
        allTasks.addAll(databaseHelper.getAllTasks());

        int selectedFilter = 0;
        if (spinnerFilter != null && spinnerFilter.getSelectedItemPosition() >= 0) {
            selectedFilter = spinnerFilter.getSelectedItemPosition();
        }

        applyFilter(selectedFilter);
    }

    /**
     * ترتیب فیلترها باید با task_filters در strings.xml برابر باشد:
     * 0: همهٔ فعالیت‌ها
     * 1: در انتظار
     * 2: انجام‌شده
     */
    private void applyFilter(int filterPosition) {
        if (taskAdapter == null || textEmpty == null || recyclerTasks == null) {
            return;
        }

        List<Task> filteredTasks = new ArrayList<>();

        for (Task task : allTasks) {
            if (filterPosition == 1 && task.isDone()) {
                continue;
            }

            if (filterPosition == 2 && !task.isDone()) {
                continue;
            }

            filteredTasks.add(task);
        }

        taskAdapter.setTasks(filteredTasks);

        boolean listIsEmpty = filteredTasks.isEmpty();
        textEmpty.setVisibility(listIsEmpty ? View.VISIBLE : View.GONE);
        recyclerTasks.setVisibility(listIsEmpty ? View.GONE : View.VISIBLE);
    }

    @Override
    public void onTaskClicked(Task task) {
        Intent intent = new Intent(this, DetailActivity.class);
        intent.putExtra(DetailActivity.EXTRA_TASK_ID, task.getId());
        startActivity(intent);
    }

    @Override
    public void onTaskStatusChanged(Task task, boolean isDone) {
        boolean updated = databaseHelper.updateTaskStatus(task.getId(), isDone);

        if (updated) {
            task.setDone(isDone);
            loadTasks();

            Toast.makeText(
                    this,
                    isDone
                            ? "وضعیت فعالیت به انجام‌شده تغییر کرد."
                            : "وضعیت فعالیت به در انتظار تغییر کرد.",
                    Toast.LENGTH_SHORT
            ).show();
        } else {
            Toast.makeText(
                    this,
                    "تغییر وضعیت ذخیره نشد.",
                    Toast.LENGTH_SHORT
            ).show();
            loadTasks();
        }
    }

    @Override
    public void onDeleteClicked(Task task) {
        new AlertDialog.Builder(this)
                .setTitle("حذف فعالیت")
                .setMessage("فعالیت «" + task.getTitle() + "» حذف شود؟")
                .setNegativeButton("انصراف", (dialog, which) -> dialog.dismiss())
                .setPositiveButton("حذف", (dialog, which) -> deleteTask(task))
                .show();
    }

    private void deleteTask(Task task) {
        boolean deleted = databaseHelper.deleteTask(task.getId());

        if (deleted) {
            Toast.makeText(this, "فعالیت حذف شد.", Toast.LENGTH_SHORT).show();
            loadTasks();
        } else {
            Toast.makeText(this, "حذف فعالیت انجام نشد.", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onActivityResult(
            int requestCode,
            int resultCode,
            @Nullable Intent data
    ) {
        super.onActivityResult(requestCode, resultCode, data);

        if ((requestCode == REQUEST_ADD_EDIT || requestCode == REQUEST_REPORT)
                && resultCode == RESULT_OK) {
            loadTasks();
        }
    }

    @Override
    protected void onDestroy() {
        if (databaseHelper != null) {
            databaseHelper.close();
            databaseHelper = null;
        }

        super.onDestroy();
    }
}