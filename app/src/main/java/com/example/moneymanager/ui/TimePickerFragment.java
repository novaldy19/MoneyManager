package com.example.moneymanager.ui;

import android.app.Dialog;
import android.app.TimePickerDialog;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;

import java.util.Calendar;

public class TimePickerFragment extends DialogFragment {

    private static final String ARG_MILLIS = "arg_millis";

    public static TimePickerFragment newInstance(long initialMillis) {
        TimePickerFragment f = new TimePickerFragment();
        Bundle args = new Bundle();
        args.putLong(ARG_MILLIS, initialMillis);
        f.setArguments(args);
        return f;
    }

    @NonNull
    @Override
    public Dialog onCreateDialog(@Nullable Bundle savedInstanceState) {
        Calendar c = Calendar.getInstance();
        c.setTimeInMillis(requireArguments().getLong(ARG_MILLIS, System.currentTimeMillis()));
        return new TimePickerDialog(requireActivity(),
                (TimePickerDialog.OnTimeSetListener) requireActivity(),
                c.get(Calendar.HOUR_OF_DAY), c.get(Calendar.MINUTE), true);
    }
}