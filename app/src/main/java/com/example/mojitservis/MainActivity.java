package com.example.mojitservis;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity {

    public static final String EXTRA_NAPRAVA = "com.example.mojitservis.EXTRA_NAPRAVA";

    @Override
    protected void onCreate(Bundle savedInstanceState) {3
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        nastaviIzbireNaprav();
    }

    private void nastaviIzbireNaprav() {
        View.OnClickListener racunalnikListener = v -> odpriRezervacijo(getString(R.string.naprava_racunalnik));
        View.OnClickListener telefonListener = v -> odpriRezervacijo(getString(R.string.naprava_telefon));
        View.OnClickListener tiskalnikListener = v -> odpriRezervacijo(getString(R.string.naprava_tiskalnik));

        findViewById(R.id.cardRacunalnik).setOnClickListener(racunalnikListener);
        findViewById(R.id.btnRacunalnik).setOnClickListener(racunalnikListener);

        findViewById(R.id.cardTelefon).setOnClickListener(telefonListener);
        findViewById(R.id.btnTelefon).setOnClickListener(telefonListener);

        findViewById(R.id.cardTiskalnik).setOnClickListener(tiskalnikListener);
        findViewById(R.id.btnTiskalnik).setOnClickListener(tiskalnikListener);
    }

    private void odpriRezervacijo(String naprava) {
        Intent intent = new Intent(this, RezervacijaActivity.class);
        intent.putExtra(EXTRA_NAPRAVA, naprava);
        startActivity(intent);
    }
}
