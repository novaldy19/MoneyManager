package com.example.moneymanager.ui;

import android.content.Context;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import com.example.moneymanager.R;

public final class DialogUtils {

    private DialogUtils() {
    }

    public static void confirm(Context context, int titleRes, String message, int positiveRes,
                               final Runnable onConfirm) {
        new MaterialAlertDialogBuilder(context)
                .setTitle(titleRes)
                .setMessage(message)
                .setNegativeButton(R.string.btn_cancel, null)
                .setPositiveButton(positiveRes, (dialog, which) -> onConfirm.run())
                .show();
    }
}