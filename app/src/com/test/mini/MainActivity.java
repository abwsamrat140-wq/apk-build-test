package com.test.mini;

import android.app.Activity;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ListView;

import java.util.ArrayList;

public class MainActivity extends Activity {

    private EditText editText;
    private Button addButton;
    private ListView listView;
    private ArrayAdapter<String> adapter;
    private ArrayList<String> notes;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        notes = new ArrayList<>();

        // Root layout
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT));

        // EditText for note input
        editText = new EditText(this);
        editText.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        editText.setHint("اكتب ملاحظة هنا");
        root.addView(editText);

        // Button to add note
        addButton = new Button(this);
        addButton.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        addButton.setText("إضافة");
        root.addView(addButton);

        // ListView to display notes
        listView = new ListView(this);
        LinearLayout.LayoutParams listParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                0);
        listParams.weight = 1; // take remaining space
        listView.setLayoutParams(listParams);
        root.addView(listView);

        // Adapter for ListView
        adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_list_item_1,
                notes);
        listView.setAdapter(adapter);

        // Button click listener
        addButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String note = editText.getText().toString().trim();
                if (!TextUtils.isEmpty(note)) {
                    notes.add(note);
                    adapter.notifyDataSetChanged();
                    editText.setText("");
                }
            }
        });

        setContentView(root);
    }
}
