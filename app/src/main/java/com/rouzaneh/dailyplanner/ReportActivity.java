package com.rouzaneh.dailyplanner;

import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.List;

public class ReportActivity extends AppCompatActivity {

    private TaskDatabaseHelper databaseHelper;

    private TextView textTotal;
    private TextView textCompleted;
    private TextView textPending;
    private TextView textRate;
    private TextView textEmpty;
    private LinearLayout reportTaskList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_report);

        databaseHelper = new TaskDatabaseHelper(this);

        textTotal = findViewById(R.id.textReportTotal);
        textCompleted = findViewById(R.id.textReportCompleted);
        textPending = findViewById(R.id.textReportPending);
        textRate = findViewById(R.id.textReportRate);
        textEmpty = findViewById(R.id.textReportEmpty);
        reportTaskList = findViewById(R.id.reportTaskList);

        Button buttonBack = findViewById(R.id.buttonReportBack);
        buttonBack.setOnClickListener(view -> {
            setResult(RESULT_OK);
            finish();
        });

        refreshReport();
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (databaseHelper != null) {
            refreshReport();
        }
    }

    private void refreshReport() {
        List<Task> tasks = new ArrayList<>(databaseHelper.getAllTasks());

        int total = tasks.size();
        int completed = 0;

        for (Task task : tasks) {
            if (task.isDone()) {
                completed++;
            }
        }

        int pending = total - completed;
        int completionRate = total == 0
                ? 0
                : Math.round((completed * 100f) / total);

        textTotal.setText(PersianDisplay.persianDigits(String.valueOf(total)));
        textCompleted.setText(
                PersianDisplay.persianDigits(String.valueOf(completed))
        );
        textPending.setText(
                PersianDisplay.persianDigits(String.valueOf(pending))
        );
        textRate.setText(
                "نرخ تکمیل: "
                        + PersianDisplay.persianDigits(
                        String.valueOf(completionRate)
                )
                        + "٪"
        );

        reportTaskList.removeAllViews();

        boolean hasTasks = !tasks.isEmpty();
        textEmpty.setVisibility(hasTasks ? View.GONE : View.VISIBLE);
        reportTaskList.setVisibility(hasTasks ? View.VISIBLE : View.GONE);

        for (Task task : tasks) {
            reportTaskList.addView(createTaskRow(task));
        }
    }

    private View createTaskRow(Task task) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.VERTICAL);
        row.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        row.setPadding(dp(14), dp(12), dp(14), dp(12));
        row.setBackgroundResource(R.drawable.bg_report_card);

        LinearLayout.LayoutParams rowParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        rowParams.bottomMargin = dp(9);
        row.setLayoutParams(rowParams);

        TextView title = new TextView(this);
        title.setText(task.getTitle());
        title.setTextColor(getColor(R.color.text_primary));
        title.setTextSize(15);
        title.setGravity(Gravity.RIGHT);
        title.setMaxLines(2);
        title.setTypeface(null, android.graphics.Typeface.BOLD);

        TextView dateTime = new TextView(this);
        dateTime.setText(
                "تاریخ: "
                        + PersianDisplay.jalaliDate(task.getDate())
                        + "  ·  ساعت: "
                        + PersianDisplay.persianTime(task.getTime())
        );
        dateTime.setTextColor(getColor(R.color.text_secondary));
        dateTime.setTextSize(12);
        dateTime.setGravity(Gravity.RIGHT);
        dateTime.setPadding(0, dp(5), 0, 0);

        TextView status = new TextView(this);
        status.setText(task.isDone() ? "انجام‌شده" : "در انتظار انجام");
        status.setTextColor(
                getColor(task.isDone() ? R.color.success : R.color.primary)
        );
        status.setTextSize(12);
        status.setGravity(Gravity.RIGHT);
        status.setPadding(0, dp(5), 0, 0);

        row.addView(title);
        row.addView(dateTime);
        row.addView(status);

        return row;
    }

    private int dp(int value) {
        return Math.round(
                value * getResources().getDisplayMetrics().density
        );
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