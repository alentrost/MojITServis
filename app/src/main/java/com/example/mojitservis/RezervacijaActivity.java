package com.example.mojitservis;

import android.os.Bundle;
import android.text.TextUtils;
import android.util.Patterns;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.Calendar;
import java.util.Locale;

public class RezervacijaActivity extends AppCompatActivity
        implements DatePickerFragment.OnDateSelectedListener, TimePickerFragment.OnTimeSelectedListener {

    private static final String STATE_DATUM_IZBRAN = "state_datum_izbran";
    private static final String STATE_LETO = "state_leto";
    private static final String STATE_MESEC = "state_mesec";
    private static final String STATE_DAN = "state_dan";
    private static final String STATE_URA_IZBRANA = "state_ura_izbrana";
    private static final String STATE_URA = "state_ura";
    private static final String STATE_MINUTA = "state_minuta";
    private static final String STATE_KONTAKT = "state_kontakt";

    private EditText etIme;
    private EditText etEposta;
    private EditText etTelefon;
    private EditText etOpisTezave;
    private Spinner spVrstaPosega;
    private TextView tvDatum;
    private TextView tvUra;
    private RadioGroup rgNacinKontakta;

    private String izbranaNaprava;
    private String izbranaVrstaPosega;
    private String izbraniNacinKontakta = "";

    private boolean datumIzbran = false;
    private int izbranoLeto;
    private int izbraniMesec;
    private int izbraniDan;

    private boolean uraIzbrana = false;
    private int izbranaUra;
    private int izbranaMinuta;

    private boolean obnavljamStanje = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_rezervacija);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        poveziGradnike();
        nastaviNaslov();
        nastaviSpinner();
        nastaviIzbireTermina();
        nastaviNacinKontakta();

        if (savedInstanceState != null) {
            obnoviStanje(savedInstanceState);
        }

        Button btnPotrdi = findViewById(R.id.btnPotrdi);
        btnPotrdi.setOnClickListener(v -> preveriInPotrdiRezervacijo());
    }

    private void poveziGradnike() {
        ImageButton btnNazaj = findViewById(R.id.btnNazaj);
        btnNazaj.setOnClickListener(v -> finish());

        etIme = findViewById(R.id.etIme);
        etEposta = findViewById(R.id.etEposta);
        etTelefon = findViewById(R.id.etTelefon);
        etOpisTezave = findViewById(R.id.etOpisTezave);
        spVrstaPosega = findViewById(R.id.spVrstaPosega);
        tvDatum = findViewById(R.id.tvDatum);
        tvUra = findViewById(R.id.tvUra);
        rgNacinKontakta = findViewById(R.id.rgNacinKontakta);
    }

    private void nastaviNaslov() {
        izbranaNaprava = getIntent().getStringExtra(MainActivity.EXTRA_NAPRAVA);
        if (TextUtils.isEmpty(izbranaNaprava)) {
            izbranaNaprava = getString(R.string.naprava_racunalnik);
        }
        TextView tvNaslov = findViewById(R.id.tvNaslov);
        tvNaslov.setText(getString(R.string.rezervacija_naslov_format, izbranaNaprava));
    }

    private void nastaviSpinner() {
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(
                this,
                R.array.vrste_posega,
                android.R.layout.simple_spinner_item
        );
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spVrstaPosega.setAdapter(adapter);
        spVrstaPosega.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                izbranaVrstaPosega = parent.getItemAtPosition(position).toString();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                izbranaVrstaPosega = "";
            }
        });
    }

    private void nastaviIzbireTermina() {
        findViewById(R.id.layoutDatum).setOnClickListener(v -> {
            DatePickerFragment fragment = datumIzbran
                    ? DatePickerFragment.newInstance(izbranoLeto, izbraniMesec, izbraniDan)
                    : new DatePickerFragment();
            fragment.show(getSupportFragmentManager(), "datePicker");
        });

        findViewById(R.id.layoutUra).setOnClickListener(v -> {
            TimePickerFragment fragment = uraIzbrana
                    ? TimePickerFragment.newInstance(izbranaUra, izbranaMinuta)
                    : new TimePickerFragment();
            fragment.show(getSupportFragmentManager(), "timePicker");
        });
    }

    private void nastaviNacinKontakta() {
        rgNacinKontakta.setOnCheckedChangeListener((group, checkedId) -> {
            if (obnavljamStanje || checkedId == View.NO_ID) {
                return;
            }
            RadioButton izbraniGumb = findViewById(checkedId);
            if (izbraniGumb != null) {
                izbraniNacinKontakta = izbraniGumb.getText().toString();
                Toast.makeText(
                        this,
                        getString(R.string.toast_nacin_kontakta, izbraniNacinKontakta),
                        Toast.LENGTH_SHORT
                ).show();
            }
        });
    }

    @Override
    public void onDateSelected(int year, int month, int dayOfMonth) {
        datumIzbran = true;
        izbranoLeto = year;
        izbraniMesec = month;
        izbraniDan = dayOfMonth;
        posodobiPrikazDatuma();
    }

    @Override
    public void onTimeSelected(int hourOfDay, int minute) {
        uraIzbrana = true;
        izbranaUra = hourOfDay;
        izbranaMinuta = minute;
        posodobiPrikazUre();
    }

    private void posodobiPrikazDatuma() {
        tvDatum.setText(formatirajDatum());
        tvDatum.setTextColor(ContextCompat.getColor(this, R.color.text_primary));
    }

    private void posodobiPrikazUre() {
        tvUra.setText(formatirajUro());
        tvUra.setTextColor(ContextCompat.getColor(this, R.color.text_primary));
    }

    private String formatirajDatum() {
        return String.format(Locale.getDefault(), "%02d. %02d. %04d",
                izbraniDan, izbraniMesec + 1, izbranoLeto);
    }

    private String formatirajUro() {
        return String.format(Locale.getDefault(), "%02d:%02d", izbranaUra, izbranaMinuta);
    }

    private boolean jeDatumVPreteklosti() {
        Calendar izbraniDatum = Calendar.getInstance();
        izbraniDatum.set(izbranoLeto, izbraniMesec, izbraniDan, 0, 0, 0);
        izbraniDatum.set(Calendar.MILLISECOND, 0);

        Calendar danes = Calendar.getInstance();
        danes.set(Calendar.HOUR_OF_DAY, 0);
        danes.set(Calendar.MINUTE, 0);
        danes.set(Calendar.SECOND, 0);
        danes.set(Calendar.MILLISECOND, 0);

        return izbraniDatum.before(danes);
    }

    private void preveriInPotrdiRezervacijo() {
        String ime = etIme.getText().toString().trim();
        String eposta = etEposta.getText().toString().trim();
        String telefon = etTelefon.getText().toString().trim();
        String opis = etOpisTezave.getText().toString().trim();

        boolean veljavno = true;

        if (TextUtils.isEmpty(ime)) {
            etIme.setError(getString(R.string.napaka_prazno_ime));
            veljavno = false;
        } else {
            etIme.setError(null);
        }

        if (TextUtils.isEmpty(eposta)) {
            etEposta.setError(getString(R.string.napaka_prazna_eposta));
            veljavno = false;
        } else if (!Patterns.EMAIL_ADDRESS.matcher(eposta).matches()) {
            etEposta.setError(getString(R.string.napaka_neveljavna_eposta));
            veljavno = false;
        } else {
            etEposta.setError(null);
        }

        if (TextUtils.isEmpty(telefon)) {
            etTelefon.setError(getString(R.string.napaka_prazen_telefon));
            veljavno = false;
        } else {
            etTelefon.setError(null);
        }

        if (TextUtils.isEmpty(opis)) {
            etOpisTezave.setError(getString(R.string.napaka_prazen_opis));
            veljavno = false;
        } else {
            etOpisTezave.setError(null);
        }

        if (!veljavno) {
            return;
        }

        if (!datumIzbran) {
            Toast.makeText(this, R.string.napaka_manjka_datum, Toast.LENGTH_SHORT).show();
            return;
        }

        if (jeDatumVPreteklosti()) {
            Toast.makeText(this, R.string.napaka_datum_preteklost, Toast.LENGTH_SHORT).show();
            return;
        }

        if (!uraIzbrana) {
            Toast.makeText(this, R.string.napaka_manjka_ura, Toast.LENGTH_SHORT).show();
            return;
        }

        if (TextUtils.isEmpty(izbraniNacinKontakta)) {
            Toast.makeText(this, R.string.napaka_manjka_kontakt, Toast.LENGTH_SHORT).show();
            return;
        }

        prikaziPotrditveniDialog(ime);
    }

    private void prikaziPotrditveniDialog(String ime) {
        String povzetek = getString(
                R.string.dialog_povzetek_format,
                izbranaNaprava,
                izbranaVrstaPosega,
                ime,
                formatirajDatum(),
                formatirajUro(),
                izbraniNacinKontakta
        );

        new AlertDialog.Builder(this)
                .setTitle(R.string.dialog_naslov)
                .setMessage(povzetek)
                .setPositiveButton(R.string.dialog_potrdi, (dialog, which) ->
                        Toast.makeText(
                                this,
                                R.string.toast_rezervacija_uspesna,
                                Toast.LENGTH_LONG
                        ).show())
                .setNegativeButton(R.string.dialog_preklici, null)
                .show();
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putBoolean(STATE_DATUM_IZBRAN, datumIzbran);
        outState.putInt(STATE_LETO, izbranoLeto);
        outState.putInt(STATE_MESEC, izbraniMesec);
        outState.putInt(STATE_DAN, izbraniDan);
        outState.putBoolean(STATE_URA_IZBRANA, uraIzbrana);
        outState.putInt(STATE_URA, izbranaUra);
        outState.putInt(STATE_MINUTA, izbranaMinuta);
        outState.putString(STATE_KONTAKT, izbraniNacinKontakta);
    }

    private void obnoviStanje(Bundle savedInstanceState) {
        obnavljamStanje = true;
        datumIzbran = savedInstanceState.getBoolean(STATE_DATUM_IZBRAN, false);
        if (datumIzbran) {
            izbranoLeto = savedInstanceState.getInt(STATE_LETO);
            izbraniMesec = savedInstanceState.getInt(STATE_MESEC);
            izbraniDan = savedInstanceState.getInt(STATE_DAN);
            posodobiPrikazDatuma();
        }

        uraIzbrana = savedInstanceState.getBoolean(STATE_URA_IZBRANA, false);
        if (uraIzbrana) {
            izbranaUra = savedInstanceState.getInt(STATE_URA);
            izbranaMinuta = savedInstanceState.getInt(STATE_MINUTA);
            posodobiPrikazUre();
        }

        izbraniNacinKontakta = savedInstanceState.getString(STATE_KONTAKT, "");
        obnavljamStanje = false;
    }
}
