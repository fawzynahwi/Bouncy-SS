package dev.bouncyshot;

import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.drawable.Drawable;

/** Line icons for the animation styles, drawn on a 24 x 24 unit canvas. */
public final class StyleIconDrawable extends Drawable {
    public static final int LIQUID = 0, GENIE = 1, DROPLET = 2, POLAROID = 3, SPRING = 4;

    private final int type;
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path path = new Path();

    public StyleIconDrawable(int type) {
        this.type = type;
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(1.8f);
        paint.setStrokeCap(Paint.Cap.ROUND);
        paint.setStrokeJoin(Paint.Join.ROUND);
        paint.setColor(0xFFF2F2F3);
    }

    public void setColor(int color) {
        paint.setColor(color);
        invalidateSelf();
    }

    @Override
    public void draw(Canvas c) {
        Rect b = getBounds();
        if (b.width() <= 0 || b.height() <= 0) return;
        c.save();
        c.translate(b.left, b.top);
        c.scale(b.width() / 24f, b.height() / 24f);
        path.reset();
        switch (type) {
            case LIQUID: // two waves
                path.moveTo(3f, 9f);
                path.cubicTo(6f, 5f, 9f, 5f, 12f, 9f);
                path.cubicTo(15f, 13f, 18f, 13f, 21f, 9f);
                path.moveTo(3f, 16f);
                path.cubicTo(6f, 12f, 9f, 12f, 12f, 16f);
                path.cubicTo(15f, 20f, 18f, 20f, 21f, 16f);
                c.drawPath(path, paint);
                break;
            case GENIE: // a funnel that pinches into a neck
                path.moveTo(4.5f, 3.5f);
                path.lineTo(19.5f, 3.5f);
                path.moveTo(4.5f, 3.5f);
                path.cubicTo(4.5f, 11f, 10.8f, 12f, 10.8f, 20.5f);
                path.lineTo(13.2f, 20.5f);
                path.cubicTo(13.2f, 12f, 19.5f, 11f, 19.5f, 3.5f);
                c.drawPath(path, paint);
                break;
            case DROPLET:
                path.moveTo(12f, 2.5f);
                path.cubicTo(10f, 7f, 5.5f, 10.2f, 5.5f, 15f);
                path.arcTo(new RectF(5.5f, 8.5f, 18.5f, 21.5f), 180f, -180f, false);
                path.cubicTo(18.5f, 10.2f, 14f, 7f, 12f, 2.5f);
                path.close();
                c.drawPath(path, paint);
                break;
            case POLAROID: // a tilted instant photo
                c.rotate(-8f, 12f, 12f);
                c.drawRoundRect(new RectF(5.5f, 3f, 18.5f, 21f), 2f, 2f, paint);
                c.drawRoundRect(new RectF(8f, 5.5f, 16f, 14f), 1f, 1f, paint);
                break;
            case SPRING: // a coil standing on the floor
                path.moveTo(12f, 2.5f);
                path.lineTo(12f, 5f);
                path.lineTo(17f, 7f);
                path.lineTo(7f, 10f);
                path.lineTo(17f, 13f);
                path.lineTo(7f, 16f);
                path.lineTo(12f, 18f);
                path.lineTo(12f, 20f);
                path.moveTo(5f, 21.5f);
                path.lineTo(19f, 21.5f);
                c.drawPath(path, paint);
                break;
            default:
                break;
        }
        c.restore();
    }

    @Override public void setAlpha(int alpha) { paint.setAlpha(alpha); }
    @Override public void setColorFilter(ColorFilter cf) { paint.setColorFilter(cf); }
    @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
}
