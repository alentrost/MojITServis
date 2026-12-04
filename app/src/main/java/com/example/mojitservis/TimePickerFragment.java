package com.example.mojitservis;

import android.app.Dialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.widget.TimePicker;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;

import java.util.Calendar;

public class TimePickerFragment extends DialogFragment implements TimePickerDialog.OnTimeSetListener {

    private static final String ARG_HOUR = "hour";
    private static final String ARG_MINUTE = "minute";

    public interface OnTimeSelectedListener {
        void onTimeSelected(int hourOfDay, int minute);
    }

    public static TimePickerFragment newInstance(int hour, int minute) {
        TimePickerFragment fragment = new TimePickerFragment();
        Bundle args = new Bundle();
        args.putInt(ARG_HOUR, hour);
        args.putInt(ARG_MINUTE, minute);
        fragment.setArguments(args);
        return fragment;
    }

    @NonNull
    @Override
    public Dialog onCreateDialog(@Nullable Bundle savedInstanceState) {
        Calendar c = Calendar.getInstance();
        int hour = c.get(Calendar.HOUR_OF_DAY);
        int minute = c.get(Calendar.MINUTE);

        Bundle args = getArguments();
        if (args != null && args.containsKey(ARG_HOUR)) {
            hour = args.getInt(ARG_HOUR);
            minute = args.getInt(ARG_MINUTE);
        }

        return new TimePickerDialog(requireContext(), this, hour, minute, true);
    }

    @Override
    public void onTimeSet(TimePicker view, int hourOfDay, int minute) {
        if (getActivity() instanceof OnTimeSelectedListener) {
            ((OnTimeSelectedListener) getActivity()).onTimeSelected(hourOfDay, minute);
        }
    }
}
