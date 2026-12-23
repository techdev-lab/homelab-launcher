package com.gathin.tvhome;

import android.graphics.Bitmap;
import android.graphics.BitmapShader;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.LinearGradient;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.drawable.Drawable;

/**
 * A picture behind a strip card: centre-cropped to the card, rounded, darker at the bottom for the text. It has no
 * size of its own, so the picture never makes the row taller than its text cards.
 */
final class CardPicture extends Drawable {
    private final Bitmap picture;
    private final float radius;
    private final Paint image = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
    private final Paint shade = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF area = new RectF();

    CardPicture(Bitmap picture, float radius) {
        this.picture = picture;
        this.radius = radius;
    }

    @Override
    protected void onBoundsChange(android.graphics.Rect b) {
        area.set(b);
        float scale = Math.max(area.width() / picture.getWidth(), area.height() / picture.getHeight());
        Matrix m = new Matrix();
        m.setScale(scale, scale);
        m.postTranslate(area.left + (area.width() - picture.getWidth() * scale) / 2,
                area.top + (area.height() - picture.getHeight() * scale) / 2);
        BitmapShader s = new BitmapShader(picture, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP);
        s.setLocalMatrix(m);
        image.setShader(s);
        shade.setShader(new LinearGradient(0, area.top + area.height() * 0.3f, 0, area.bottom,
                0x00000000, 0xE6000000, Shader.TileMode.CLAMP));
    }

    @Override
    public void draw(Canvas canvas) {
        canvas.drawRoundRect(area, radius, radius, image);
        canvas.drawRoundRect(area, radius, radius, shade);
    }

    @Override
    public void setAlpha(int alpha) {
        image.setAlpha(alpha);
    }

    @Override
    public void setColorFilter(ColorFilter filter) {
        image.setColorFilter(filter);
    }

    @Override
    public int getOpacity() {
        return PixelFormat.TRANSLUCENT;
    }
}
