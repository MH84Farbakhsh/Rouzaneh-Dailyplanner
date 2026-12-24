package com.rouzaneh.dailyplanner;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class DetailActivity extends AppCompatActivity {

    public static final String EXTRA_TASK_ID = "task_id";

    private TaskDatabaseHelper databaseHelper;

    private TextView textTitle;
    private TextView textDescription;
    private TextView textDate;
    private TextView textTime;
    private TextView textStatus;
    private CheckBox checkDone;

    private long taskId = -1;
    private Task currentTask;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail);

        databaseHelper = new TaskDatabaseHelper(this);

        textTitle = findViewById(R.id.textDetailTitle);
        textDescription = findViewById(R.id.textDetailDescription);
        textDate = findViewById(R.id.textDetailDate);
        textTime = findViewById(R.id.textDetailTime);
        textStatus = findViewById(R.id.textDetailStatus);
        checkDone = findViewById(R.id.checkDetailDone);

        Button buttonEdit = findViewById(R.id.buttonDetailEdit);
        Button buttonDelete = findViewById(R.id.buttonDetailDelete);

        taskId = getIntent().getLongExtra(EXTRA_TASK_ID, -1);

        if (taskId <= 0) {
            Toast.makeText(
                    this,
                    "شناسهٔ فعالیت معتبر نیست.",
                    Toast.LENGTH_LONG
            ).show();
            finish();
            return;
        }

        buttonEdit.setOnClickListener(view -> openEditScreen());
        buttonDelete.setOnClickListener(view -> confirmDelete());

        loadTask();
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (databaseHelper != null && taskId > 0) {
            loadTask();
        }
    }

    private void loadTask() {
        currentTask = databaseHelper.getTaskById(taskId);

        if (currentTask == null) {
            Toast.makeText(
                    this,
                    "این فعالیت دیگر وجود ندارد.",
                    Toast.LENGTH_LONG
            ).show();
            finish();
            return;
        }

        textTitle.setText(currentTask.getTitle());

        String description = currentTask.getDescription().trim();
        textDescription.setText(
                description.isEmpty()
                        ? "توضیحی ثبت نشده است."
                        : description
        );

        textDate.setText(PersianDisplay.jalaliDate(currentTask.getDate()));
        textTime.setText(PersianDisplay.persianTime(currentTask.getTime()));

        checkDone.setOnCheckedChangeListener(null);
        checkDone.setChecked(currentTask.isDone());

        updateStatusText();

        checkDone.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (currentTask != null && isChecked != currentTask.isDone()) {
                updateStatus(isChecked);
            }
        });
    }

    private void updateStatusText() {
        if (currentTask == null) {
            return;
        }

        if (currentTask.isDone()) {
            textStatus.setText("انجام‌شده");
            textStatus.setTextColor(getColor(R.color.success));
        } else {
            textStatus.setText("در انتظار انجام");
            textStatus.setTextColor(getColor(R.color.text_secondary));
        }
    }

    private void updateStatus(boolean isDone) {
        if (currentTask == null) {
            return;
        }

        boolean updated = databaseHelper.updateTaskStatus(taskId, isDone);

        if (updated) {
            currentTask.setDone(isDone);
            updateStatusText();

            Toast.makeText(
                    this,
                    isDone
                            ? "فعالیت انجام‌شده ثبت شد."
                            : "فعالیت به حالت انتظار برگشت.",
                    Toast.LENGTH_SHORT
            ).show();
        } else {
            Toast.makeText(
                    this,
                    "تغییر وضعیت ذخیره نشد.",
                    Toast.LENGTH_SHORT
            ).show();

            loadTask();
        }
    }

    private void openEditScreen() {
        if (currentTask == null) {
            return;
        }

        Intent intent = new Intent(this, AddEditActivity.class);
        intent.putExtra(AddEditActivity.EXTRA_TASK_ID, currentTask.getId());
        startActivity(intent);
    }

    private void confirmDelete() {
        if (currentTask == null) {
            return;
        }

        new AlertDialog.Builder(this)
                .setTitle("حذف فعالیت")
                .setMessage("فعالیت «" + currentTask.getTitle() + "» حذف شود؟")
                .setNegativeButton("انصراف", (dialog, which) -> dialog.dismiss())
                .setPositiveButton("حذف", (dialog, which) -> deleteTask())
                .show();
    }

    private void deleteTask() {
        boolean deleted = databaseHelper.deleteTask(taskId);

        if (deleted) {
            Toast.makeText(
                    this,
                    "فعالیت حذف شد.",
                    Toast.LENGTH_SHORT
            ).show();

            setResult(RESULT_OK);
            finish();
        } else {
            Toast.makeText(
                    this,
                    "حذف فعالیت انجام نشد.",
                    Toast.LENGTH_SHORT
            ).show();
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