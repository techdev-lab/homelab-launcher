package com.gathin.tvhome;

import android.content.Context;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.CheckedTextView;

/** The rows of the launcher's list dialogs, drawn as settings tiles. The tick shows only on a checked choice row. */
final class DialogRows {
    static ArrayAdapter<CharSequence> of(Context context, CharSequence[] labels, boolean choice) {
        boolean rtl = context.getResources().getBoolean(R.bool.rtl_app_grid);   // supportsRtl is off: mirrored by hand
        return new ArrayAdapter<CharSequence>(context, R.layout.dialog_row, labels) {
            @Override
            public View getView(int position, View recycled, ViewGroup parent) {
                CheckedTextView row = (CheckedTextView) super.getView(position, recycled, parent);
                int tick = choice ? R.drawable.dialog_tick : 0;
                row.setGravity(Gravity.CENTER_VERTICAL | (rtl ? Gravity.RIGHT : Gravity.LEFT));
                row.setCompoundDrawablesWithIntrinsicBounds(rtl ? tick : 0, 0, rtl ? 0 : tick, 0);
                return row;
            }
        };
    }

    private DialogRows() {
    }
}
