package com.example.moneymanager.ui;

import android.app.DatePickerDialog;
import android.app.Dialog;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;

import java.util.Calendar;

public class DatePickerFragment extends DialogFragment {

    private static final String ARG_MILLIS = "arg_millis";

    public static DatePickerFragment newInstance(long initialMillis) {
        DatePickerFragment f = new DatePickerFragment();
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
        return new DatePickerDialog(requireActivity(),
                (DatePickerDialog.OnDateSetListener) requireActivity(),
                c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH));
    }
}