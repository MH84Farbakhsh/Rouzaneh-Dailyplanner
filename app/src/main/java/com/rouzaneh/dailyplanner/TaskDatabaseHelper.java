package com.rouzaneh.dailyplanner;


import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.SQLException;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

public class TaskDatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "daily_planner.db";
    private static final int DATABASE_VERSION = 1;

    private static final String TABLE_TASKS = "tasks";

    private static final String COLUMN_ID = "id";
    private static final String COLUMN_TITLE = "title";
    private static final String COLUMN_DESCRIPTION = "description";
    private static final String COLUMN_DATE = "task_date";
    private static final String COLUMN_TIME = "task_time";
    private static final String COLUMN_DONE = "is_done";

    private static final String CREATE_TASKS_TABLE =
            "CREATE TABLE " + TABLE_TASKS + " (" +
                    COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    COLUMN_TITLE + " TEXT NOT NULL, " +
                    COLUMN_DESCRIPTION + " TEXT NOT NULL DEFAULT '', " +
                    COLUMN_DATE + " TEXT NOT NULL, " +
                    COLUMN_TIME + " TEXT NOT NULL, " +
                    COLUMN_DONE + " INTEGER NOT NULL DEFAULT 0" +
                    ");";

    public TaskDatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(CREATE_TASKS_TABLE);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // در نسخهٔ نخست دیتابیس، ساختار جدول تغییر نکرده است.
        // هنگام افزودن نسخه‌های بعدی، مهاجرت دیتابیس در همین متد پیاده‌سازی می‌شود.
    }

    /**
     * فعالیت جدید را ذخیره می‌کند.
     *
     * @return شناسهٔ ردیف جدید؛ اگر ذخیره ناموفق باشد مقدار -1 برمی‌گردد.
     */
    public long insertTask(Task task) {
        if (!isTaskDataUsable(task)) {
            return -1;
        }

        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = toContentValues(task);

        try {
            return db.insertOrThrow(TABLE_TASKS, null, values);
        } catch (SQLException exception) {
            return -1;
        }
    }

    /**
     * اطلاعات یک فعالیت را با شناسه‌اش می‌خواند.
     *
     * @return فعالیت پیدا‌شده، یا null اگر چنین شناسه‌ای وجود نداشته باشد.
     */
    public Task getTaskById(long id) {
        SQLiteDatabase db = getReadableDatabase();

        try (Cursor cursor = db.query(
                TABLE_TASKS,
                null,
                COLUMN_ID + " = ?",
                new String[]{String.valueOf(id)},
                null,
                null,
                null
        )) {
            if (cursor.moveToFirst()) {
                return cursorToTask(cursor);
            }
            return null;
        }
    }

    /**
     * همهٔ فعالیت‌ها را می‌خواند و بر اساس تاریخ و سپس ساعت مرتب می‌کند.
     */
    public List<Task> getAllTasks() {
        List<Task> tasks = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();

        String orderBy = COLUMN_DATE + " ASC, " + COLUMN_TIME + " ASC, " + COLUMN_ID + " DESC";

        try (Cursor cursor = db.query(
                TABLE_TASKS,
                null,
                null,
                null,
                null,
                null,
                orderBy
        )) {
            while (cursor.moveToNext()) {
                tasks.add(cursorToTask(cursor));
            }
        }

        return tasks;
    }

    /**
     * اطلاعات فعالیت موجود را ویرایش می‌کند.
     *
     * @return true اگر حداقل یک ردیف تغییر کرده باشد.
     */
    public boolean updateTask(Task task) {
        if (task == null || task.getId() <= 0 || !isTaskDataUsable(task)) {
            return false;
        }

        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = toContentValues(task);

        try {
            int affectedRows = db.update(
                    TABLE_TASKS,
                    values,
                    COLUMN_ID + " = ?",
                    new String[]{String.valueOf(task.getId())}
            );
            return affectedRows > 0;
        } catch (SQLException exception) {
            return false;
        }
    }

    /**
     * فعالیت را با شناسه حذف می‌کند.
     *
     * @return true اگر حداقل یک ردیف حذف شده باشد.
     */
    public boolean deleteTask(long id) {
        if (id <= 0) {
            return false;
        }

        SQLiteDatabase db = getWritableDatabase();

        try {
            int affectedRows = db.delete(
                    TABLE_TASKS,
                    COLUMN_ID + " = ?",
                    new String[]{String.valueOf(id)}
            );
            return affectedRows > 0;
        } catch (SQLException exception) {
            return false;
        }
    }

    /**
     * وضعیت انجام‌شدن فعالیت را تغییر می‌دهد.
     *
     * @return true اگر وضعیت در دیتابیس تغییر کرده باشد.
     */
    public boolean updateTaskStatus(long id, boolean done) {
        if (id <= 0) {
            return false;
        }

        ContentValues values = new ContentValues();
        values.put(COLUMN_DONE, done ? 1 : 0);

        SQLiteDatabase db = getWritableDatabase();

        try {
            int affectedRows = db.update(
                    TABLE_TASKS,
                    values,
                    COLUMN_ID + " = ?",
                    new String[]{String.valueOf(id)}
            );
            return affectedRows > 0;
        } catch (SQLException exception) {
            return false;
        }
    }

    /**
     * تعداد فعالیت‌ها را برمی‌گرداند.
     */
    public int getTaskCount() {
        SQLiteDatabase db = getReadableDatabase();

        try (Cursor cursor = db.rawQuery(
                "SELECT COUNT(*) FROM " + TABLE_TASKS,
                null
        )) {
            if (cursor.moveToFirst()) {
                return cursor.getInt(0);
            }
            return 0;
        }
    }

    /**
     * تعداد فعالیت‌های انجام‌شده را برمی‌گرداند.
     */
    public int getCompletedTaskCount() {
        return getCountByStatus(true);
    }

    /**
     * تعداد فعالیت‌های انجام‌نشده را برمی‌گرداند.
     */
    public int getPendingTaskCount() {
        return getCountByStatus(false);
    }

    private int getCountByStatus(boolean done) {
        SQLiteDatabase db = getReadableDatabase();

        try (Cursor cursor = db.rawQuery(
                "SELECT COUNT(*) FROM " + TABLE_TASKS +
                        " WHERE " + COLUMN_DONE + " = ?",
                new String[]{done ? "1" : "0"}
        )) {
            if (cursor.moveToFirst()) {
                return cursor.getInt(0);
            }
            return 0;
        }
    }

    private ContentValues toContentValues(Task task) {
        ContentValues values = new ContentValues();
        values.put(COLUMN_TITLE, task.getTitle().trim());
        values.put(COLUMN_DESCRIPTION, task.getDescription().trim());
        values.put(COLUMN_DATE, task.getDate().trim());
        values.put(COLUMN_TIME, task.getTime().trim());
        values.put(COLUMN_DONE, task.isDone() ? 1 : 0);
        return values;
    }

    private Task cursorToTask(Cursor cursor) {
        long id = cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_ID));
        String title = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TITLE));
        String description = cursor.getString(
                cursor.getColumnIndexOrThrow(COLUMN_DESCRIPTION)
        );
        String date = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DATE));
        String time = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TIME));
        boolean done = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_DONE)) == 1;

        return new Task(id, title, description, date, time, done);
    }

    private boolean isTaskDataUsable(Task task) {
        return task != null
                && task.getTitle() != null
                && !task.getTitle().trim().isEmpty()
                && task.getDate() != null
                && !task.getDate().trim().isEmpty()
                && task.getTime() != null
                && !task.getTime().trim().isEmpty();
    }
}