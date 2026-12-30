package com.example.smartnotes;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Typeface;
import android.view.View;
import android.widget.*;
import android.text.InputType;
import org.json.JSONArray;
import org.json.JSONObject;
import java.text.DateFormat;
import java.util.Date;

public class MainActivity extends Activity {
    private android.content.SharedPreferences prefs;
    private LinearLayout list;
    private EditText titleInput, bodyInput;
    private JSONArray notes;

    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        prefs = getSharedPreferences("notes", MODE_PRIVATE);
        loadNotes();
        showList();
    }

    private void loadNotes() {
        try { notes = new JSONArray(prefs.getString("items", "[]")); }
        catch (Exception e) { notes = new JSONArray(); }
    }

    private void saveNotes() {
        prefs.edit().putString("items", notes.toString()).apply();
    }

    private TextView text(String value, int size) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(size);
        t.setPadding(16, 12, 16, 12);
        return t;
    }

    private void showList() {
        ScrollView scroll = new ScrollView(this);
        list = new LinearLayout(this);
        list.setOrientation(LinearLayout.VERTICAL);
        list.setPadding(12, 12, 12, 12);
        scroll.addView(list);

        TextView heading = text("یادداشت‌های من", 24);
        heading.setTypeface(null, Typeface.BOLD);
        list.addView(heading);

        Button add = new Button(this);
        add.setText("یادداشت جدید");
        add.setOnClickListener(v -> showEditor(-1));
        list.addView(add);

        for (int i = 0; i < notes.length(); i++) {
            final int index = i;
            JSONObject n = notes.optJSONObject(i);
            if (n == null) continue;
            TextView item = text(n.optString("title", "بدون عنوان") + "\nآخرین بازدید: " +
                    format(n.optLong("opened", 0)), 18);
            item.setBackgroundColor(0xFFEFEFEF);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
            lp.setMargins(0, 10, 0, 0);
            list.addView(item, lp);
            item.setOnClickListener(v -> {
                JSONObject note = notes.optJSONObject(index);
                if (note != null) {
                    try {
                        note.put("opened", System.currentTimeMillis());
                        saveNotes();
                        showEditor(index);
                    } catch (Exception ignored) {}
                }
            });
        }
        setContentView(scroll);
    }

    private String format(long time) {
        if (time <= 0) return "هنوز باز نشده";
        return DateFormat.getDateTimeInstance().format(new Date(time));
    }

    private void showEditor(int index) {
        JSONObject old = index >= 0 ? notes.optJSONObject(index) : null;
        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(16, 16, 16, 16);

        Button back = new Button(this);
        back.setText("بازگشت");
        back.setOnClickListener(v -> showList());
        page.addView(back);

        titleInput = new EditText(this);
        titleInput.setHint("عنوان یادداشت");
        titleInput.setSingleLine(true);
        bodyInput = new EditText(this);
        bodyInput.setHint("متن یادداشت");
        bodyInput.setGravity(48);
        bodyInput.setMinLines(8);
        bodyInput.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE);

        if (old != null) {
            titleInput.setText(old.optString("title"));
            bodyInput.setText(old.optString("body"));
            page.addView(text("آخرین بازدید: " + format(old.optLong("opened")), 14));
        }
        page.addView(titleInput);
        page.addView(bodyInput);

        Button save = new Button(this);
        save.setText("ذخیره");
        save.setOnClickListener(v -> {
            try {
                JSONObject n = old == null ? new JSONObject() : old;
                n.put("title", titleInput.getText().toString());
                n.put("body", bodyInput.getText().toString());
                long now = System.currentTimeMillis();
                n.put("opened", now);
                if (old == null) notes.put(n);
                saveNotes();
                showList();
            } catch (Exception ignored) {}
        });
        page.addView(save);

        if (old != null) {
            Button delete = new Button(this);
            delete.setText("حذف یادداشت");
            delete.setOnClickListener(v -> {
                JSONArray fresh = new JSONArray();
                for (int i = 0; i < notes.length(); i++) if (i != index) fresh.put(notes.opt(i));
                notes = fresh;
                saveNotes();
                showList();
            });
            page.addView(delete);
        }
        setContentView(page);
    }
}
