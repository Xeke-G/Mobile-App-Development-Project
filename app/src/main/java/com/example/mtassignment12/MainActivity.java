package com.example.mtassignment12;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.content.Intent;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import com.google.firebase.database.ChildEventListener;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.Query;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.Date;
import java.util.Queue;
import java.text.SimpleDateFormat;

public class MainActivity extends AppCompatActivity {

    MyLocationPlaceMap myLocationPlaceMap;
    ArrayList<MyLocationPlace> myLocations = new ArrayList<>();
    MyLocationPlace myLocation;
    ArrayList<String> names = new ArrayList<>();
    String text;
    boolean test = false;

    String me;
    String she;
    String he;
    double latitude;
    double longitute;
    String address;
    MyLocationPlace lastLocation;
    double lastLatitude;
    double lastLongitude;
    String lastAddress;

    MyDbHelper db = new MyDbHelper(this, "MobileTech", null, 1);
    ArrayList<String> itemList = new ArrayList<>();
    SimpleDateFormat formatter = new SimpleDateFormat("dd/MM/yyyy 'at' hh:mm:ss a");
    String date;




    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        setTitle("Location Tracker");

        myLocationPlaceMap = new MyLocationPlaceMap(getApplicationContext(),MainActivity.this);
        myLocationPlaceMap.requestPermissions();
        myLocationPlaceMap.getLatLngAddress(myLocations);

        Button buttonWhereAmI = findViewById(R.id.buttonWhereAmI);
        Button buttonWhereIsShe = findViewById(R.id.buttonWhereIsShe);
        Button buttonWhereIsHe = findViewById(R.id.buttonWhereIsHe);

        names = db.getAllNames();
        Log.d("a", names.get(0));
        Log.d("a", names.get(1));
        Log.d("a", names.get(2));


        for (String name: names) {
            if(name.contains("true")){
                text = "Where Am I (" + name.replace(",true", "") + ")?";
                buttonWhereAmI.setText(text);
                me = name.replace(",true", "");
            }
            else if(name.contains("false") && !test) {
                text = "Where Is " + name.replace(",false", "") + "?";
                buttonWhereIsShe.setText(text);
                she = name.replace(",false", "");
                test = true;
            }
            else {
                text = "Where Is " + name.replace(",false", "") + "?";
                buttonWhereIsHe.setText(text);
                he = name.replace(",false", "");
                test = false;
            }
        }


        Log.d("reference name for crash", me);
        downloadLastLocation(me);
        Log.d("Test", "Hello");

    }

    public void openMapsActivity(View view) {
        myLocationPlaceMap.getLatLngAddress(myLocations);

        if(myLocations.size() > 0) {
            myLocation = myLocations.get(0);
            myLocations.clear();

            latitude = myLocation.getLatitude();
            longitute = myLocation.getLongitude();
            address = myLocation.getAddress();



            MyLocationPlace currentLocation = new MyLocationPlace(latitude, longitute, address);
            Log.d("s", currentLocation.getAddress());
            //Log.d("s", lastAddress);
            if(!address.equals(lastAddress) && latitude!=lastLatitude && longitute!=lastLongitude) {
                uploadClassInstanceToRealtimeDB(me, currentLocation);
                Log.d("Uploaded", "Uploaded");

            }

            Intent intent = new Intent(this, MapsActivity.class);
            intent.putExtra("lat", latitude);
            intent.putExtra("lng", longitute);
            intent.putExtra("address", address);
            startActivity(intent);
        }
    }

    public void openAllLocationsActivityShe(View view){
        Intent intent = new Intent(this, AllLocationsActivity.class);
        intent.putExtra("me", me);
        intent.putExtra("secondName", she);
        startActivity(intent);
    }

    public void openAllLocationsActivityHe(View view){
        Intent intent = new Intent(this, AllLocationsActivity.class);
        intent.putExtra("me", me);
        intent.putExtra("secondName", he);
        startActivity(intent);
    }

    public void uploadClassInstanceToRealtimeDB(String ref, MyLocationPlace myLocationPlace) {

        if(myLocationPlace==null)
            return;

        DatabaseReference dbRef = FirebaseDatabase.getInstance().getReference(ref);
        //key = "UC";
        String key = dbRef.push().getKey(); //to generate a random key
        dbRef.child(key).child("latitude").setValue(myLocationPlace.getLatitude());
        dbRef.child(key).child("longitude").setValue(myLocationPlace.getLongitude());
        dbRef.child(key).child("address").setValue(myLocationPlace.getAddress());
        dbRef.child(key).child("date").setValue(formatter.format(new Date()));


    }



    public void downloadLastLocation(String ref) {
        Log.d("sgfgfgf", "bruh");
        DatabaseReference dbRef = FirebaseDatabase.getInstance().getReference().child(ref);
        Query lastQuery = dbRef.orderByKey().limitToLast(1);
        lastQuery.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                for (DataSnapshot child : snapshot.getChildren()) {
                    lastAddress = child.child("address").getValue().toString();
                    lastLatitude = child.child("latitude").getValue(Double.class);
                    lastLongitude = child.child("longitude").getValue(Double.class);
                    Log.d("address", child.child("address").getValue().toString());
                    Log.d("latitude", child.child("latitude").getValue().toString());
                    Log.d("longitude", child.child("longitude").getValue().toString());

                }
                //lastAddress = snapshot.child("address").getValue().toString();
                //Log.d("Test", lastAddress);

            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {

            }
        });
    }
}