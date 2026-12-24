package com.rouzaneh.dailyplanner;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class AddEditActivity extends AppCompatActivity {

    public static final String EXTRA_TASK_ID = "task_id";

    private EditText editTaskTitle;
    private EditText editTaskDescription;
    private Button buttonChooseDate;
    private Button buttonChooseTime;
    private TextView textFormTitle;
    private TextView textValidationError;

    private TaskDatabaseHelper databaseHelper;

    private long taskId = -1;
    private boolean editMode = false;

    private int selectedYear;
    private int selectedMonth;
    private int selectedDay;
    private int selectedHour;
    private int selectedMinute;

    private final SimpleDateFormat storageDateFormat =
            new SimpleDateFormat("yyyy-MM-dd", Locale.US);

    private final SimpleDateFormat storageTimeFormat =
            new SimpleDateFormat("HH:mm", Locale.US);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_edit);

        databaseHelper = new TaskDatabaseHelper(this);

        editTaskTitle = findViewById(R.id.editTaskTitle);
        editTaskDescription = findViewById(R.id.editTaskDescription);
        buttonChooseDate = findViewById(R.id.buttonChooseDate);
        buttonChooseTime = findViewById(R.id.buttonChooseTime);
        textFormTitle = findViewById(R.id.textFormTitle);
        textValidationError = findViewById(R.id.textValidationError);

        Button buttonSaveTask = findViewById(R.id.buttonSaveTask);
        Button buttonCancel = findViewById(R.id.buttonCancel);

        storageDateFormat.setLenient(false);
        storageTimeFormat.setLenient(false);

        initializeDateAndTime();

        taskId = getIntent().getLongExtra(EXTRA_TASK_ID, -1);
        editMode = taskId > 0;

        if (editMode) {
            loadTaskForEditing();
        } else {
            textFormTitle.setText("افزودن فعالیت");
            buttonSaveTask.setText("ذخیره فعالیت");
        }

        buttonChooseDate.setOnClickListener(view -> showDatePicker());
        buttonChooseTime.setOnClickListener(view -> showTimePicker());
        buttonSaveTask.setOnClickListener(view -> saveTask());

        buttonCancel.setOnClickListener(view -> {
            setResult(RESULT_CANCELED);
            finish();
        });

        updateDateButtonText();
        updateTimeButtonText();
    }

    private void initializeDateAndTime() {
        Calendar now = Calendar.getInstance();
        now.add(Calendar.MINUTE, 5);

        selectedYear = now.get(Calendar.YEAR);
        selectedMonth = now.get(Calendar.MONTH);
        selectedDay = now.get(Calendar.DAY_OF_MONTH);
        selectedHour = now.get(Calendar.HOUR_OF_DAY);
        selectedMinute = now.get(Calendar.MINUTE);
    }

    private void loadTaskForEditing() {
        Task task = databaseHelper.getTaskById(taskId);

        if (task == null) {
            Toast.makeText(
                    this,
                    "فعالیت پیدا نشد.",
                    Toast.LENGTH_LONG
            ).show();
            setResult(RESULT_CANCELED);
            finish();
            return;
        }

        textFormTitle.setText("ویرایش فعالیت");
        editTaskTitle.setText(task.getTitle());
        editTaskDescription.setText(task.getDescription());

        Calendar taskDateTime = parseTaskDateTime(task.getDate(), task.getTime());

        if (taskDateTime == null) {
            showValidationError("تاریخ یا ساعت ذخیره‌شدهٔ فعالیت معتبر نیست.");
            return;
        }

        selectedYear = taskDateTime.get(Calendar.YEAR);
        selectedMonth = taskDateTime.get(Calendar.MONTH);
        selectedDay = taskDateTime.get(Calendar.DAY_OF_MONTH);
        selectedHour = taskDateTime.get(Calendar.HOUR_OF_DAY);
        selectedMinute = taskDateTime.get(Calendar.MINUTE);

        updateDateButtonText();
        updateTimeButtonText();
    }

    private void showDatePicker() {
        DatePickerDialog dialog = new DatePickerDialog(
                this,
                (datePicker, year, month, dayOfMonth) -> {
                    selectedYear = year;
                    selectedMonth = month;
                    selectedDay = dayOfMonth;

                    clearValidationError();
                    updateDateButtonText();
                    updateTimeButtonText();
                },
                selectedYear,
                selectedMonth,
                selectedDay
        );

        Calendar today = Calendar.getInstance();
        today.set(Calendar.HOUR_OF_DAY, 0);
        today.set(Calendar.MINUTE, 0);
        today.set(Calendar.SECOND, 0);
        today.set(Calendar.MILLISECOND, 0);

        dialog.getDatePicker().setMinDate(today.getTimeInMillis());
        dialog.show();
    }

    private void showTimePicker() {
        TimePickerDialog dialog = new TimePickerDialog(
                this,
                (timePicker, hourOfDay, minute) -> {
                    selectedHour = hourOfDay;
                    selectedMinute = minute;

                    clearValidationError();
                    updateTimeButtonText();
                },
                selectedHour,
                selectedMinute,
                true
        );

        dialog.show();
    }

    private void updateDateButtonText() {
        String storedGregorianDate = String.format(
                Locale.US,
                "%04d-%02d-%02d",
                selectedYear,
                selectedMonth + 1,
                selectedDay
        );

        buttonChooseDate.setText(
                "تاریخ انتخاب‌شده: "
                        + PersianDisplay.jalaliDate(storedGregorianDate)
        );
    }

    private void updateTimeButtonText() {
        String storedTime = String.format(
                Locale.US,
                "%02d:%02d",
                selectedHour,
                selectedMinute
        );

        buttonChooseTime.setText(
                "ساعت انتخاب‌شده: "
                        + PersianDisplay.persianTime(storedTime)
        );
    }

    private void saveTask() {
        String title = editTaskTitle.getText().toString().trim();
        String description = editTaskDescription.getText().toString().trim();

        if (title.isEmpty()) {
            editTaskTitle.setError("عنوان فعالیت را وارد کن.");
            editTaskTitle.requestFocus();
            return;
        }

        if (!isSelectedDateTimeInFuture()) {
            showValidationError(
                    "تاریخ و ساعت فعالیت نمی‌تواند در گذشته باشد. " +
                            "لطفاً زمان فعلی یا آینده را انتخاب کن."
            );
            return;
        }

        String date = String.format(
                Locale.US,
                "%04d-%02d-%02d",
                selectedYear,
                selectedMonth + 1,
                selectedDay
        );

        String time = String.format(
                Locale.US,
                "%02d:%02d",
                selectedHour,
                selectedMinute
        );

        if (editMode) {
            Task existingTask = databaseHelper.getTaskById(taskId);

            if (existingTask == null) {
                showValidationError("فعالیت برای ویرایش پیدا نشد.");
                return;
            }

            Task updatedTask = new Task(
                    taskId,
                    title,
                    description,
                    date,
                    time,
                    existingTask.isDone()
            );

            if (!databaseHelper.updateTask(updatedTask)) {
                showValidationError("ذخیرهٔ تغییرات انجام نشد.");
                return;
            }

            Toast.makeText(
                    this,
                    "فعالیت ویرایش شد.",
                    Toast.LENGTH_SHORT
            ).show();

        } else {
            Task newTask = new Task(
                    title,
                    description,
                    date,
                    time,
                    false
            );

            long newId = databaseHelper.insertTask(newTask);

            if (newId <= 0) {
                showValidationError("ذخیرهٔ فعالیت انجام نشد.");
                return;
            }

            Toast.makeText(
                    this,
                    "فعالیت ذخیره شد.",
                    Toast.LENGTH_SHORT
            ).show();
        }

        setResult(RESULT_OK);
        finish();
    }

    private boolean isSelectedDateTimeInFuture() {
        Calendar selected = Calendar.getInstance();
        selected.set(
                selectedYear,
                selectedMonth,
                selectedDay,
                selectedHour,
                selectedMinute,
                0
        );
        selected.set(Calendar.MILLISECOND, 0);

        Calendar now = Calendar.getInstance();
        now.set(Calendar.SECOND, 0);
        now.set(Calendar.MILLISECOND, 0);

        return !selected.before(now);
    }

    private Calendar parseTaskDateTime(String date, String time) {
        if (date == null || time == null) {
            return null;
        }

        try {
            Date parsedDate = storageDateFormat.parse(date);
            Date parsedTime = storageTimeFormat.parse(time);

            if (parsedDate == null || parsedTime == null) {
                return null;
            }

            Calendar dateCalendar = Calendar.getInstance();
            dateCalendar.setTime(parsedDate);

            Calendar timeCalendar = Calendar.getInstance();
            timeCalendar.setTime(parsedTime);

            Calendar result = Calendar.getInstance();
            result.set(
                    dateCalendar.get(Calendar.YEAR),
                    dateCalendar.get(Calendar.MONTH),
                    dateCalendar.get(Calendar.DAY_OF_MONTH),
                    timeCalendar.get(Calendar.HOUR_OF_DAY),
                    timeCalendar.get(Calendar.MINUTE),
                    0
            );
            result.set(Calendar.MILLISECOND, 0);

            return result;

        } catch (ParseException exception) {
            return null;
        }
    }

    private void showValidationError(String message) {
        textValidationError.setText(message);
        textValidationError.setVisibility(TextView.VISIBLE);
    }

    private void clearValidationError() {
        textValidationError.setText("");
        textValidationError.setVisibility(TextView.GONE);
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