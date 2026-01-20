package com.example.mtassignment12;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import org.w3c.dom.Text;

import java.util.ArrayList;

public class StartActivity extends AppCompatActivity {

    MyDbHelper db = new MyDbHelper(this, "MobileTech", null, 1);

    RadioGroup radioGroup;

    String selectedName;
    ArrayList<String> names = new ArrayList<>();
    String text;
    String oldName1;
    String oldName2;
    String oldName3;
    String newName1;
    String newName2;
    String newName3;
    Boolean saveClicked = false;
    Boolean tv1RedText = false;
    Boolean tv2RedText = false;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_start);
        radioGroup = findViewById(R.id.radioGroup);

        //db.deleteAllNames();
        if (savedInstanceState != null) {
            saveClicked = savedInstanceState.getBoolean("saveClicked");
            selectedName = savedInstanceState.getString("selectedName");
        }
//        tv1RedText = savedInstanceState.getBoolean("tv1RedText");
//        tv2RedText = savedInstanceState.getBoolean("tv2RedText");


        EditText et1 = findViewById(R.id.eTName1);
        EditText et2 = findViewById(R.id.eTName2);
        EditText et3 = findViewById(R.id.eTName3);

        Log.d("et1 text", et1.getText().toString());
        Log.d("et2 text", et2.getText().toString());
        Log.d("et3 text", et3.getText().toString());


        if (db != null) {
            if (!db.getAllNames().isEmpty()) {
                names = db.getAllNames();

                if (names.get(0).contains("true")) {
                    text = names.get(0).replace(",true", "");
                    et1.setText(text);
                    oldName1 = text;
                } else {
                    text = names.get(0).replace(",false", "");
                    et1.setText(text);
                    oldName1 = text;
                }

                if (names.get(1).contains("true")) {
                    text = names.get(1).replace(",true", "");
                    et2.setText(text);
                    oldName2 = text;
                } else {
                    text = names.get(1).replace(",false", "");
                    et2.setText(text);
                    oldName2 = text;
                }

                if (names.get(2).contains("true")) {
                    text = names.get(2).replace(",true", "");
                    et3.setText(text);
                    oldName3 = text;
                } else {
                    text = names.get(2).replace(",false", "");
                    et3.setText(text);
                    oldName3 = text;
                }
            }
        }

        if (saveClicked) {

            Log.d("Stoopid", "Stoopid");
            saveUsernames(null);
        }

        radioGroup.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(RadioGroup radioGroup, int checkedId) {

                RadioButton selectedRadioButton = findViewById(checkedId);
                selectedName = selectedRadioButton.getText().toString();


            }
        });
    }


    public void saveUsernames(View view) {

        Log.d("Save Clicked", saveClicked + "");

        TextView textView1 = findViewById(R.id.textView1);
        EditText et1 = findViewById(R.id.eTName1);
        EditText et2 = findViewById(R.id.eTName2);
        EditText et3 = findViewById(R.id.eTName3);


        Log.d("et1 text", et1.getText().toString());
        Log.d("et2 text", et2.getText().toString());
        Log.d("et3 text", et3.getText().toString());


        TextView textView2 = findViewById(R.id.textView2);
        radioGroup = findViewById(R.id.radioGroup);
        RadioButton radioButton1 = findViewById(R.id.radioButton1);
        RadioButton radioButton2 = findViewById(R.id.radioButton2);
        RadioButton radioButton3 = findViewById(R.id.radioButton3);
        Button button = findViewById(R.id.startButton);

        if (et1.getText().toString().isEmpty() || et2.getText().toString().isEmpty() || et3.getText().toString().isEmpty()) {
            textView1.setTextColor(Color.RED);
            textView1.setTypeface(null, Typeface.BOLD);
        } else {

            textView1.setTextColor(Color.BLACK);
            textView1.setTypeface(null, Typeface.NORMAL);

            newName1 = et1.getText().toString().replace(",true", "");
            newName2 = et2.getText().toString().replace(",true", "");
            newName3 = et3.getText().toString().replace(",true", "");

            if (!newName1.equals(oldName1) || !newName2.equals(oldName2) || !newName3.equals(oldName3))
                db.deleteAllNames();


            if (db.getAllNames().isEmpty()) {
                db.insertName(et1.getText().toString(), "false");
                db.insertName(et2.getText().toString(), "false");
                db.insertName(et3.getText().toString(), "false");
            }


            names = db.getAllNames();


            for (int i = 0; i < radioGroup.getChildCount(); i++) {
                RadioButton rb = (RadioButton) radioGroup.getChildAt(i);
                if (names.get(i).contains("true")) {
                    rb.setText(names.get(i).replace(",true", ""));
                    rb.setChecked(true); //triggeres every time and should only trigger when first starting
                } else
                    rb.setText(names.get(i).replace(",false", ""));
            }

            textView2.setVisibility(View.VISIBLE);
            radioGroup.setVisibility(View.VISIBLE);
            button.setVisibility(View.VISIBLE);


        }

        saveClicked = true;
        Log.d("Save finished", "Save Finished");
        Log.d("Save Clicked", saveClicked + "");

    }

    public void start(View view) {
        TextView textView1 = findViewById(R.id.textView1);
        TextView textView2 = findViewById(R.id.textView2);

        EditText et1 = findViewById(R.id.eTName1);
        EditText et2 = findViewById(R.id.eTName2);
        EditText et3 = findViewById(R.id.eTName3);

        if (et1.getText().toString().isEmpty() || et2.getText().toString().isEmpty() || et3.getText().toString().isEmpty()) {
            textView1.setTextColor(Color.RED);
            textView1.setTypeface(null, Typeface.BOLD);
            textView1.setTextSize(25);

        } else if (selectedName == null) {
            textView2.setTextColor(Color.RED);
            textView2.setTypeface(null, Typeface.BOLD);
        } else {

            radioGroup = findViewById(R.id.radioGroup);

            ArrayList<Long> ids = db.getAllIds();

            for (int i = 0; i < radioGroup.getChildCount(); i++) {
                RadioButton rb = (RadioButton) radioGroup.getChildAt(i);
                if (rb.getText().toString().equals(selectedName))
                    db.updateName(ids.get(i), rb.getText().toString(), "true");

                else
                    db.updateName(ids.get(i), rb.getText().toString(), "false");


            }

//        names = db.getAllNames();
//        Log.d("a", names.get(0));
//        Log.d("a", names.get(1));
//        Log.d("a", names.get(2));


            Intent intent = new Intent(this, MainActivity.class);
            intent.putExtra("names", names);
            intent.putExtra("selectedName", selectedName);
            startActivity(intent);
        }
    }


    @Override
    protected void onSaveInstanceState(Bundle outState) {
        // Save the current state
        outState.putBoolean("saveClicked", saveClicked);
        outState.putString("selectedName", selectedName);
//        outState.putBoolean("tv1RedText", tv1RedText);
//        outState.putBoolean("tv2RedText", tv2RedText);

        super.onSaveInstanceState(outState);
    }

//    @Override
//    protected void onRestoreInstanceState(Bundle savedInstanceState) {
//        super.onRestoreInstanceState(savedInstanceState);
//        // Restore the saved state
//
//
//
//    }


}