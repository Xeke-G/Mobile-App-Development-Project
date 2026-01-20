package com.example.mtassignment12;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import android.annotation.SuppressLint;
import android.graphics.Color;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.OnStreetViewPanoramaReadyCallback;
import com.google.android.gms.maps.StreetViewPanorama;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.SupportStreetViewPanoramaFragment;
import com.google.android.gms.maps.model.BitmapDescriptorFactory;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.LatLngBounds;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.android.gms.maps.model.PolylineOptions;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.Query;
import com.google.firebase.database.ValueEventListener;
import com.google.maps.android.PolyUtil;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;

public class AllLocationsActivity extends AppCompatActivity implements OnMapReadyCallback {

    MyLocationPlaceMap myLocationsPlaces;
    private GoogleMap mMap;
    StreetViewPanorama mPanorama;
    SupportStreetViewPanoramaFragment streetViewPanoramaFragment;
    private SupportMapFragment mapFragment;
    double latitude;
    double longitude;
    String address;
    String me;
    String secondName;
    Boolean isClicked = false;
    Boolean downloaded = false;
    ArrayList<ArrayList<Object>> locationList = new ArrayList<ArrayList<Object>>();
    ArrayList<Date> selectedDateList = new ArrayList<>();
    ArrayList<Date> registeredDateList = new ArrayList<>();

    LatLng mostRecentSelectedLocation;
    LatLng mostRecentRegisteredLocation;


    String mostRecentSelectedLocationAddress;
    Double mostRecentSelectedLocationLatitude;
    Double mostRecentSelectedLocationLongitude;

    String mostRecentRegisteredLocationAddress;
    Double mostRecentRegisteredLocationLatitude;
    Double mostRecentRegisteredLocationLongitude;


    //SimpleDateFormat mostRecent = new SimpleDateFormat("dd/MM/yyyy 'at' hh:mm:ss a");

    //Date mostRecent = new Date("dd/MM/yyyy 'at' hh:mm:ss a");

    String date;



    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_all_locations);
        myLocationsPlaces = new MyLocationPlaceMap(getApplicationContext(), AllLocationsActivity.this);

///////////////////////    MAP   /////////////////////////////////////////////////////////////////////////////////////////////////
        mapFragment = (SupportMapFragment) getSupportFragmentManager()
                .findFragmentById(R.id.mapView);
        mapFragment.getMapAsync(this);

        mapFragment.getView().setVisibility(View.VISIBLE);

//////////////////     STREET VIEW   ////////////////////////////////////////////////////////////////////////////////////////////
        streetViewPanoramaFragment =
                (SupportStreetViewPanoramaFragment)
                        getSupportFragmentManager().findFragmentById(R.id.streetView);
        streetViewPanoramaFragment.getStreetViewPanoramaAsync(new OnStreetViewPanoramaReadyCallback() {
            @Override
            public void onStreetViewPanoramaReady(@NonNull StreetViewPanorama streetViewPanorama) {
                mPanorama = streetViewPanorama;
                LatLng current = new LatLng(latitude, longitude);
                streetViewPanorama.setPosition(current);
            }
        });
        streetViewPanoramaFragment.getView().setVisibility(View.INVISIBLE);
////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////

        Bundle extras = getIntent().getExtras();
        if (extras != null) {
            me = extras.getString("me");
            secondName = extras.getString("secondName");
            Log.d("Got Name", me);
            Log.d("Got name", secondName);
        }
        Log.d("Created", "Created");
    }



    @SuppressLint("PotentialBehaviorOverride")
    @Override
    public void onMapReady(GoogleMap googleMap) {
        mMap = googleMap;
        mMap.clear();
        Log.d("Created", "on map ready triggered");

        downloadLocations(me, secondName);
        Log.d("Downloaded me", "Downloaded me");





//        Log.d("downloaded: ", downloaded.toString());
//        if (downloaded) {
//            Log.d("Before load Triggered", "Before load Triggered");
//
//            Log.d("After load Triggered", "After load Triggered");
//        }
//        Log.d("Im going crazy", "dsdasd");


        mMap.setOnMapLoadedCallback(new GoogleMap.OnMapLoadedCallback() {
            @Override
            public void onMapLoaded() {
                //if (isClicked) {loadLocationsOnMap();}

            }
        });


        mMap.setInfoWindowAdapter(new GoogleMap.InfoWindowAdapter() {
            @Nullable
            @Override
            public View getInfoContents(@NonNull Marker marker) {
                View infoWindow = getLayoutInflater().inflate(R.layout.custom_info_window, null);
                TextView title = infoWindow.findViewById(R.id.textViewTitle);
                TextView snippet = infoWindow.findViewById(R.id.textViewSnippet);
                ImageView image = infoWindow.findViewById(R.id.imageView);
                if (marker.getTitle() != null && marker.getSnippet() != null) {
                    title.setText(marker.getTitle());
                    snippet.setText(marker.getSnippet());
                } else {
                    title.setText("No info available");
                    snippet.setText("No info available");
                }
                image.setImageDrawable(getResources().getDrawable(R.mipmap.ic_bluemarker, getTheme()));
                return infoWindow;
            }

            @Nullable
            @Override
            public View getInfoWindow(@NonNull Marker marker) {
                return null;
            }
        });

        mMap.setOnInfoWindowClickListener(new GoogleMap.OnInfoWindowClickListener() {
            @Override
            public void onInfoWindowClick(@NonNull Marker marker) {
                mPanorama.setPosition(marker.getPosition());
                streetViewPanoramaFragment.getView().setVisibility(View.VISIBLE);
                mapFragment.getView().setVisibility(View.INVISIBLE);
            }
        });



//        mMap.setOnMarkerClickListener(new GoogleMap.OnMarkerClickListener() {
//            @Override
//            public boolean onMarkerClick(@NonNull Marker marker) {
////              //if red marker ... normal
//                if (marker.getId().equals(currentMarker.getId())) {
//                    redMarker = true;
//                    mapFragment.getView().setVisibility(View.INVISIBLE);
//                    streetViewPanoramaFragment.getView().setVisibility(View.VISIBLE);
//
//                    Button buttonShowStreetView = findViewById(R.id.buttonShowStreetView);
//                    buttonShowStreetView.setText("Show Map View");
//                    toggle = true;
//                    return true;
//                }
//                else {
//                    redMarker = false;
//                    return false;
//                }
//
//            }
//        });
    }




    public void loadLocationsOnMap() throws ParseException {
        Log.d("Created", "load location started");

        if (locationList.isEmpty()) {
            Log.d("Location List is empty", "Location List is empty");
        } else {

            Log.d("location list is not empty", "location list is not empty");
            LatLngBounds.Builder builder = new LatLngBounds.Builder();

            for (ArrayList locations : locationList) {
                String locationAddress = locations.get(0).toString();
                Double locationLatitude = new Double(locations.get(1).toString());
                Double locationLongitude = new Double(locations.get(2).toString());
                String locationDate = locations.get(3).toString();
                @SuppressLint("SimpleDateFormat")
                    Date dates = new SimpleDateFormat("dd/MM/yyyy 'at' hh:mm:ss a").parse(locations.get(3).toString());
                String locationOwner = locations.get(4).toString();

                String mostRecentSelectedDate = Collections.max(selectedDateList).toString();
                String mostRecentRegisteredDate = Collections.max(registeredDateList).toString();


                Log.d("Date Testing", ""+(dates.compareTo(dates)));
                Log.d("Date Testingssssssssssssssssss", ""+Collections.max(selectedDateList));
                Log.d("locationAddress", locationAddress);
                Log.d("locationlatitude", "" + locationLatitude);
                Log.d("locationLongitude", "" + locationLongitude);
                Log.d("locationDate", "" + locationDate);
                Log.d("locationOwner", "" + locationOwner);


                LatLng current = new LatLng(locationLatitude, locationLongitude);

                if (locationOwner.equals(me)) {
                    mMap.addMarker(new MarkerOptions()
                            .position(current)
                            .title(me)
                            .snippet("When: "+dates + "\n" + locationAddress)
                            .icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_AZURE)));


                    if(mostRecentSelectedDate.equals(dates.toString())) {
                        mostRecentSelectedLocationAddress = locationAddress;
                        mostRecentSelectedLocationLatitude = locationLatitude;
                        mostRecentSelectedLocationLongitude = locationLongitude;
                    }

                } else if (locationOwner.equals(secondName)) {
                    mMap.addMarker(new MarkerOptions()
                            .position(current)
                            .title(secondName)
                            .snippet("When: " + dates + "\n" + locationAddress));

                    if(mostRecentRegisteredDate.equals(dates.toString())) {
                        mostRecentRegisteredLocationAddress = locationAddress;
                        mostRecentRegisteredLocationLatitude = locationLatitude;
                        mostRecentRegisteredLocationLongitude = locationLongitude;
                    }
                }


                builder.include(current);

            }
            mostRecentSelectedLocation = new LatLng(mostRecentSelectedLocationLatitude, mostRecentSelectedLocationLongitude);
            mostRecentRegisteredLocation = new LatLng(mostRecentRegisteredLocationLatitude,mostRecentRegisteredLocationLongitude);

            drawRoute(mostRecentSelectedLocation, mostRecentRegisteredLocation);



            isClicked = true;

            LatLngBounds bounds = builder.build();

            mMap.moveCamera(CameraUpdateFactory.newLatLngBounds(bounds, 100));
        }

    }





    public void distanceTimeTVClick(View view) {
        streetViewPanoramaFragment.getView().setVisibility(View.INVISIBLE);
        mapFragment.getView().setVisibility(View.VISIBLE);
    }






    public void downloadLocations(String selectedName, String registeredName) {
        Log.d("Created", "Started download");
        //Log.d("Created", me);


        DatabaseReference dbRef = FirebaseDatabase.getInstance().getReference();
        Query query = dbRef.orderByKey();
        dbRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @SuppressLint("SimpleDateFormat")
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                Log.d("Created", "1");

                for (DataSnapshot child: snapshot.child(selectedName).getChildren()){
                    Log.d("Created", "2");

                    ArrayList location = new ArrayList();
                    address = child.child("address").getValue().toString();
                    latitude = child.child("latitude").getValue(Double.class);
                    longitude = child.child("longitude").getValue(Double.class);
                    date = child.child("date").getValue().toString();

                    location.add(address);
                    location.add(latitude);
                    location.add(longitude);
                    location.add(date);
                    location.add(selectedName);
                    locationList.add(location);

                    @SuppressLint("SimpleDateFormat")
                        Date recentDate = null;
                    try {
                        recentDate = new SimpleDateFormat("dd/MM/yyyy 'at' hh:mm:ss a").parse(child.child("date").getValue().toString());
                    } catch (ParseException e) {
                        throw new RuntimeException(e);
                    }
                    selectedDateList.add(recentDate);


//                    if(mostRecent == null)
//                        mostRecent = testDate;
//                    else {
//                        assert testDate != null;
//                        if (testDate.compareTo(mostRecent) == 1) {
//                            mostRecent = testDate;
//                            Log.d("Most Recent Date: ", mostRecent+"");
//                        }
//                    }
                    //if date is never than most recent, date = most recent



                    //Log.d("stuff", child.getKey());
                }
                for (DataSnapshot child: snapshot.child(registeredName).getChildren()){
                    Log.d("Created", "4");

                    ArrayList location = new ArrayList();
                    address = child.child("address").getValue().toString();
                    latitude = child.child("latitude").getValue(Double.class);
                    longitude = child.child("longitude").getValue(Double.class);
                    date = child.child("date").getValue().toString();


                    location.add(address);
                    location.add(latitude);
                    location.add(longitude);
                    location.add(date);

                    location.add(registeredName);
                    locationList.add(location);

                    @SuppressLint("SimpleDateFormat")
                    Date recentDate = null;
                    try {
                        recentDate = new SimpleDateFormat("dd/MM/yyyy 'at' hh:mm:ss a").parse(child.child("date").getValue().toString());
                    } catch (ParseException e) {
                        throw new RuntimeException(e);
                    }
                    registeredDateList.add(recentDate);

                    //Log.d("stuff", child.getKey());
                }
                for (int i = 0; i < locationList.size(); i++)
                    Log.d("There is this many", ""+i);

//                for (ArrayList locations: locationList) {
//                    Log.d("Created", "3");
//
//                    Log.d("locations - address", locations.get(0).toString());
//                    Log.d("locations - latitude", locations.get(1).toString());
//                    Log.d("locations - longitude", locations.get(2).toString());
//
//                }
                try {
                    loadLocationsOnMap();
                } catch (ParseException e) {
                    throw new RuntimeException(e);
                }

//                Log.d("downloaded before: ", downloaded.toString());
//
//                downloaded = true;
//                Log.d("downloaded After: ", downloaded.toString());

            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {

            }
        });
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        // Save the current state
        outState.putBoolean("button_clicked", isClicked);
        super.onSaveInstanceState(outState);
    }

    @Override
    protected void onRestoreInstanceState(Bundle savedInstanceState) {
        super.onRestoreInstanceState(savedInstanceState);
        // Restore the saved state
        isClicked = savedInstanceState.getBoolean("button_clicked");
    }


    public void drawRoute(LatLng origin, LatLng destination) {
        String url = "https://maps.googleapis.com/maps/api/directions/json?origin="
                + origin.latitude + "," + origin.longitude + "&destination="
                + destination.latitude + "," + destination.longitude
                + "&mode=driving&key=AIzaSyAImoiQuYUxQD2AlxNfwzv1YoLnrwaNsaI";

        JsonObjectRequest jsonObjectRequest = new JsonObjectRequest(Request.Method.GET, url, null,
                new Response.Listener<JSONObject>() {
                    @Override
                    public void onResponse(JSONObject response) {
                        // Parse the JSON response and draw the route on the map
                        PolylineOptions polylineOptions = new PolylineOptions();
                        polylineOptions.color(Color.RED);


                        JSONArray routes = null;
                        try {
                            routes = response.getJSONArray("routes");
                        } catch (JSONException e) {
                            throw new RuntimeException(e);
                        }
                        for (int i = 0; i < routes.length(); i++) {
                            try {
                                JSONObject route = routes.getJSONObject(i);
                                JSONObject overviewPolyline = route.getJSONObject("overview_polyline");
                                String points = overviewPolyline.getString("points");
                                List<LatLng> path = PolyUtil.decode(points);
                                polylineOptions.addAll(path);

                                String distance = route.getJSONArray("legs")
                                        .getJSONObject(0)
                                        .getJSONObject("distance")
                                        .getString("text");

                                String duration = route.getJSONArray("legs")
                                        .getJSONObject(0)
                                        .getJSONObject("duration")
                                        .getString("text");

                                TextView distanceTV = findViewById(R.id.distanceTV);
                                TextView timeTV = findViewById(R.id.timeTV);

                                distanceTV.setText("Distance: " + distance + "\n");
                                timeTV.setText("Driving Time: " + duration);


                            } catch (JSONException e) {
                                throw new RuntimeException(e);
                            }
                        }
                        mMap.addPolyline(polylineOptions);
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        // Handle the error
                    }
                });
        RequestQueue requestQueue = Volley.newRequestQueue(getApplicationContext());
        requestQueue.add(jsonObjectRequest);
    }
}