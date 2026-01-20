package com.example.mtassignment12;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.FragmentActivity;

import android.annotation.SuppressLint;
import android.os.Bundle;

import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.OnStreetViewPanoramaReadyCallback;
import com.google.android.gms.maps.StreetViewPanorama;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.SupportStreetViewPanoramaFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;
import com.example.mtassignment12.databinding.ActivityMapsBinding;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import java.util.ArrayList;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class MapsActivity extends AppCompatActivity implements OnMapReadyCallback {

    MyLocationPlaceMap myLocationsPlaces;
    private GoogleMap mMap;
//    private ActivityMapsBinding binding;
    double latitude;
    double longitude;
    boolean mapViewIsShowing = true;
    boolean blueClicked = false;
    String address;
    Marker currentMarker;

    boolean redMarker;
    StreetViewPanorama mPanorama;
    SupportStreetViewPanoramaFragment streetViewPanoramaFragment;
    private SupportMapFragment mapFragment;
    boolean showNearbyIsClicked = false;
    LatLng bluePosition;
    Double blueLat;
    Double blueLng;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

//        binding = ActivityMapsBinding.inflate(getLayoutInflater());
//        setContentView(binding.getRoot());
        setContentView(R.layout.activity_maps);

        setTitle("View Location Details");

        myLocationsPlaces = new MyLocationPlaceMap(getApplicationContext(), MapsActivity.this);

        // Obtain the SupportMapFragment and get notified when the map is ready to be used.
        mapFragment = (SupportMapFragment) getSupportFragmentManager()
                .findFragmentById(R.id.mapView);
        mapFragment.getMapAsync(this);

        mapFragment.getView().setVisibility(View.VISIBLE);

        Bundle extras = getIntent().getExtras();
        if (extras != null) {
            latitude = extras.getDouble("lat");
            longitude = extras.getDouble("lng");
            address = extras.getString("address");

            TextView textViewLatitude = findViewById(R.id.textViewLatitude);
            TextView textViewLongitude = findViewById(R.id.textViewLongitude);
            TextView textViewAddress = findViewById(R.id.textViewAddress);

            textViewLatitude.setText("Latitude: " + latitude);
            textViewLongitude.setText("Longitude: " + longitude);
            textViewAddress.setText("Address: " + address);

        }

        //Oncreate method for streetview stuff
        streetViewPanoramaFragment =
                (SupportStreetViewPanoramaFragment)
                        getSupportFragmentManager().findFragmentById(R.id.streetView);

        //streetViewPanoramaFragment.getStreetViewPanoramaAsync(this);

        streetViewPanoramaFragment.getStreetViewPanoramaAsync(new OnStreetViewPanoramaReadyCallback() {
            @Override
            public void onStreetViewPanoramaReady(@NonNull StreetViewPanorama streetViewPanorama) {
                mPanorama = streetViewPanorama;
                LatLng current = new LatLng(latitude, longitude);
                streetViewPanorama.setPosition(current);
            }
        });

        streetViewPanoramaFragment.getView().setVisibility(View.INVISIBLE);


    }


    @SuppressLint("PotentialBehaviorOverride")
    @Override
    public void onMapReady(GoogleMap googleMap) {





        mMap = googleMap;
        mMap.clear();

        LatLng current = new LatLng(latitude, longitude);
        currentMarker = mMap.addMarker(new MarkerOptions().position(current).title(address).snippet(address));

        mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(current,16));

        mMap.setOnMapLoadedCallback(new GoogleMap.OnMapLoadedCallback() {
            @Override
            public void onMapLoaded() {
                Log.d("Map View Showing Bool", ""+mapViewIsShowing);
                Log.d("Blue Clicked Bool", ""+blueClicked);
                if (showNearbyIsClicked) {
                    myLocationsPlaces.getNearbyPlaces(mMap, "AIzaSyAImoiQuYUxQD2AlxNfwzv1YoLnrwaNsaI");
                }
                if (mapViewIsShowing) {
                    mapFragment.getView().setVisibility(View.VISIBLE);
                    streetViewPanoramaFragment.getView().setVisibility(View.INVISIBLE);

                    Button buttonShowStreetView = findViewById(R.id.buttonShowStreetView);
                    buttonShowStreetView.setText("Show Street View");

                    mapViewIsShowing = true;
                } else if(!mapViewIsShowing && blueClicked) {
                    mPanorama.setPosition(bluePosition);

                    mapFragment.getView().setVisibility(View.INVISIBLE);
                    streetViewPanoramaFragment.getView().setVisibility(View.VISIBLE);

                    Button buttonShowStreetView = findViewById(R.id.buttonShowStreetView);
                    buttonShowStreetView.setText("Show Map View");
                } else {
                    mapFragment.getView().setVisibility(View.INVISIBLE);
                    streetViewPanoramaFragment.getView().setVisibility(View.VISIBLE);

                    Button buttonShowStreetView = findViewById(R.id.buttonShowStreetView);
                    buttonShowStreetView.setText("Show Map View");

                    mapViewIsShowing = false;
                }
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

                mapViewIsShowing = false;
                blueClicked = true;
                //bluePosition = marker.getPosition();
                blueLat = marker.getPosition().latitude;
                blueLng = marker.getPosition().longitude;

                Log.d("Map View Showing Bool", ""+mapViewIsShowing);
                Log.d("Blue Clicked Bool", ""+blueClicked);

            }
        });



        mMap.setOnMarkerClickListener(new GoogleMap.OnMarkerClickListener() {
            @Override
            public boolean onMarkerClick(@NonNull Marker marker) {
//              //if red marker ... normal
                if (marker.getId().equals(currentMarker.getId())) {
                    redMarker = true;
                    mapFragment.getView().setVisibility(View.INVISIBLE);
                    streetViewPanoramaFragment.getView().setVisibility(View.VISIBLE);

                    Button buttonShowStreetView = findViewById(R.id.buttonShowStreetView);
                    buttonShowStreetView.setText("Show Map View");
                    mapViewIsShowing = false;
                    return true;
                }
                else {
                    redMarker = false;
                    return false;
                }

            }
        });
    }


    public void showNearbyPlaces(View view) {
        myLocationsPlaces.getNearbyPlaces(mMap, "AIzaSyAImoiQuYUxQD2AlxNfwzv1YoLnrwaNsaI");
        if (!mapViewIsShowing) {
            mapFragment.getView().setVisibility(View.VISIBLE);
            streetViewPanoramaFragment.getView().setVisibility(View.INVISIBLE);
            Button buttonShowStreetView = findViewById(R.id.buttonShowStreetView);
            buttonShowStreetView.setText("Show Street View");
            mapViewIsShowing = true;
        }
        showNearbyIsClicked = true;
    }

    //public void blueInfoClick

    public void showStreetView(View view) {
        if (mapViewIsShowing) {


            //mPanorama = streetViewPanorama;
            LatLng current = new LatLng(latitude, longitude);
            mPanorama.setPosition(current);

            //streetViewPanorama.setPosition(current);


            mapFragment.getView().setVisibility(View.INVISIBLE);
            streetViewPanoramaFragment.getView().setVisibility(View.VISIBLE);

            Button buttonShowStreetView = findViewById(R.id.buttonShowStreetView);
            buttonShowStreetView.setText("Show Map View");

            mapViewIsShowing = false;
        }
        else {
            mapFragment.getView().setVisibility(View.VISIBLE);
            streetViewPanoramaFragment.getView().setVisibility(View.INVISIBLE);
            Button buttonShowStreetView = findViewById(R.id.buttonShowStreetView);
            buttonShowStreetView.setText("Show Street View");
            mapViewIsShowing = true;
        }
    }


    @Override
    protected void onSaveInstanceState(Bundle outState) {
        // Save the current state
        outState.putBoolean("nearby_clicked", showNearbyIsClicked);
        outState.putBoolean("mapViewIsShowing", mapViewIsShowing);
        outState.putBoolean("blueClicked", blueClicked);
        //outState.putString("bluePosition", bluePosition.toString());
        if (blueLat != null || blueLng != null) {
            outState.putDouble("blueLat", blueLat);
            outState.putDouble("blueLng", blueLng);
        }

        super.onSaveInstanceState(outState);
    }

    @Override
    protected void onRestoreInstanceState(Bundle savedInstanceState) {
        super.onRestoreInstanceState(savedInstanceState);
        // Restore the saved state
        showNearbyIsClicked = savedInstanceState.getBoolean("nearby_clicked");
        mapViewIsShowing = savedInstanceState.getBoolean("mapViewIsShowing");
        blueClicked = savedInstanceState.getBoolean("blueClicked");
        blueLat = savedInstanceState.getDouble("blueLat");
        blueLng = savedInstanceState.getDouble("blueLng");
        bluePosition = new LatLng(blueLat, blueLng);


        //this also works for blue position
//        String strBluePosition = savedInstanceState.getString("bluePosition");
//        Pattern pattern = Pattern.compile("\\((-?\\d+\\.\\d+),(-?\\d+\\.\\d+)\\)");
//        Matcher matcher = pattern.matcher(strBluePosition);
//        if (matcher.find()) {
//            double latitude = Double.parseDouble(matcher.group(1));
//            double longitude = Double.parseDouble(matcher.group(2));
//            bluePosition = new LatLng(latitude, longitude);
//        }


    }







}