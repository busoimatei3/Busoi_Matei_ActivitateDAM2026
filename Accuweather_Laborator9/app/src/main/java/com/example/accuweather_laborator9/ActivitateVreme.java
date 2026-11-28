package com.example.accuweather_laborator9;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.lang.reflect.Executable;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

public class ActivitateVreme extends AppCompatActivity {
    private Spinner spinnerZile;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_activitate_vreme);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        spinnerZile = findViewById(R.id.spinnerZile);
        String[] optiuni = {"1 zi", "5 zile"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_dropdown_item, optiuni);
        spinnerZile.setAdapter(adapter);
    }

    public void cautaOras(View view) {
        String selectie = spinnerZile.getSelectedItem().toString();
        String perioada = selectie.equals("5 zile") ? "5day" : "1day";
        EditText et1=findViewById(R.id.etOras);
        String oras=et1.getText().toString().trim();
        TextView tv1=findViewById(R.id.textView1);
        Executor executor= Executors.newSingleThreadExecutor();
        Handler handler=new Handler(Looper.getMainLooper());
        executor.execute(new Runnable() {
            @Override
            public void run() {
                try {
                    String apiKey = "";
                    String orasEncodat = java.net.URLEncoder.encode(oras, "UTF-8");
                    String link = "https://dataservice.accuweather.com/locations/v1/cities/search?apikey="
                            + apiKey + "&q=" + orasEncodat;
                    URL url=new URL(link);
                    HttpURLConnection conn=(HttpURLConnection) url.openConnection();
                    BufferedReader br=new BufferedReader(new InputStreamReader(conn.getInputStream()));
                    StringBuilder builder=new StringBuilder("");
                    String linie;
                    while ((linie = br.readLine()) != null) {
                        builder.append(linie);
                    }
                    br.close();
                    JSONArray vector=new JSONArray(builder.toString());
                    JSONObject object=vector.getJSONObject(0);
                    String cheie=object.getString("Key");
                    String linkVreme = "https://dataservice.accuweather.com/forecasts/v1/daily/"
                            + perioada + "/" + cheie + "?apikey=" + apiKey + "&metric=true";

                    URL urlVreme = new URL(linkVreme);
                    HttpURLConnection connVreme = (HttpURLConnection) urlVreme.openConnection();
                    BufferedReader brVreme = new BufferedReader(new InputStreamReader(connVreme.getInputStream()));
                    StringBuilder builderVreme = new StringBuilder();
                    while ((linie = brVreme.readLine()) != null) {
                        builderVreme.append(linie);
                    }
                    brVreme.close();

                    JSONObject root = new JSONObject(builderVreme.toString());
                    JSONArray dailyForecasts = root.getJSONArray("DailyForecasts");

                    StringBuilder textFinal = new StringBuilder();
                    textFinal.append("Cod oraș: ").append(cheie).append("\n\n");

                    for (int i = 0; i < dailyForecasts.length(); i++) {
                        JSONObject ziObj = dailyForecasts.getJSONObject(i);
                        String data = ziObj.getString("Date").substring(0, 10); // Extrage doar YYYY-MM-DD

                        JSONObject temperature = ziObj.getJSONObject("Temperature");
                        double tempMin = temperature.getJSONObject("Minimum").getDouble("Value");
                        double tempMax = temperature.getJSONObject("Maximum").getDouble("Value");
                        String unitate = temperature.getJSONObject("Maximum").getString("Unit");

                        textFinal.append("Data: ").append(data).append("\n")
                                .append("Min: ").append(tempMin).append(" °").append(unitate)
                                .append(" | Max: ").append(tempMax).append(" °").append(unitate)
                                .append("\n\n");
                    }

                    handler.post(new Runnable() {
                        @Override
                        public void run() {
                            tv1.setText(textFinal.toString());
                        }
                    });
                } catch (Exception e) {
                    e.printStackTrace();
                    handler.post(() -> tv1.setText("Eroare: " + e.toString()));
                }
            }
        });
    }
}