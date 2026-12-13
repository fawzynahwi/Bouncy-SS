package dev.bouncyshot;

import android.content.Context;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

/** One tile of the style grid: a line icon over a short name, outlined in red when selected. */
final class StyleTile extends LinearLayout {
    private static final int ACCENT = 0xFFEB0013;
    private static final int CARD = 0xFF222226;
    private static final int TEXT = 0xFFF2F2F3;
    private static final int SUBTEXT = 0xFF9A9AA0;

    final int style;
    private final StyleIconDrawable icon;
    private final TextView label;
    private final GradientDrawable bg = new GradientDrawable();
    private final float density;

    StyleTile(Context c, int style, String name, int iconType) {
        super(c);
        this.style = style;
        density = c.getResources().getDisplayMetrics().density;
        setOrientation(VERTICAL);
        setGravity(Gravity.CENTER);
        setClickable(true);
        setContentDescription(name);

        icon = new StyleIconDrawable(iconType);
        ImageView iv = new ImageView(c);
        iv.setImageDrawable(icon);
        int s = Math.round(36 * density);
        addView(iv, new LayoutParams(s, s));

        label = new TextView(c);
        label.setText(name);
        label.setTextSize(12);
        label.setGravity(Gravity.CENTER);
        label.setPadding(0, Math.round(8 * density), 0, 0);
        addView(label, new LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT));

        bg.setCornerRadius(16 * density);
        setBackground(bg);
        setSelectedStyle(false);
    }

    void setSelectedStyle(boolean selected) {
        bg.setColor(selected ? 0xFF2A1013 : CARD);
        bg.setStroke(Math.round((selected ? 2f : 1f) * density), selected ? ACCENT : 0x22FFFFFF);
        icon.setColor(selected ? ACCENT : TEXT);
        label.setTextColor(selected ? TEXT : SUBTEXT);
        label.setTypeface(null, selected ? Typeface.BOLD : Typeface.NORMAL);
        setSelected(selected);
    }
}
