package app.glassui.nativeapp;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RadialGradient;
import android.graphics.RectF;
import android.graphics.Shader;
import android.service.wallpaper.WallpaperService;
import android.view.SurfaceHolder;

/** A low-power static live wallpaper which follows the tint selected in GlassUI. */
public class GlassWallpaperService extends WallpaperService {
    @Override public Engine onCreateEngine() {
        return new GlassEngine();
    }

    private final class GlassEngine extends Engine implements android.content.SharedPreferences.OnSharedPreferenceChangeListener {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final android.content.SharedPreferences prefs = getSharedPreferences("glassui_native", MODE_PRIVATE);
        private int width;
        private int height;
        private int accent = Color.rgb(247, 178, 178);
        private int glassOpacity = 38;
        private boolean visible;

        GlassEngine() {
            accent = prefs.getInt("accent", accent);
            glassOpacity = prefs.getInt("glassOpacity", glassOpacity);
            prefs.registerOnSharedPreferenceChangeListener(this);
            setTouchEventsEnabled(false);
        }

        @Override public void onSurfaceChanged(SurfaceHolder holder, int format, int w, int h) {
            super.onSurfaceChanged(holder, format, w, h);
            width = w;
            height = h;
            drawWallpaper();
        }

        @Override public void onVisibilityChanged(boolean isVisible) {
            visible = isVisible;
            if (visible) drawWallpaper();
        }

        @Override public void onSharedPreferenceChanged(android.content.SharedPreferences sharedPreferences, String key) {
            if ("accent".equals(key) || "glassOpacity".equals(key)) {
                accent = sharedPreferences.getInt("accent", accent);
                glassOpacity = sharedPreferences.getInt("glassOpacity", glassOpacity);
                if (visible) drawWallpaper();
            }
        }

        private void drawWallpaper() {
            SurfaceHolder holder = getSurfaceHolder();
            Canvas canvas = null;
            try {
                canvas = holder.lockCanvas();
                if (canvas == null) return;
                width = canvas.getWidth();
                height = canvas.getHeight();
                canvas.drawColor(Color.rgb(18, 16, 25));

                paint.setShader(new android.graphics.LinearGradient(0, 0, width, height,
                        new int[]{Color.rgb(22, 16, 28), Color.rgb(11, 22, 36), Color.rgb(14, 17, 27)},
                        null, Shader.TileMode.CLAMP));
                canvas.drawRect(0, 0, width, height, paint);
                paint.setShader(null);

                drawGlow(canvas, width * .22f, height * .18f, Math.max(width, height) * .58f, withAlpha(accent, 140));
                drawGlow(canvas, width * .90f, height * .58f, Math.max(width, height) * .62f, 0x664b9cc8);
                drawGlow(canvas, width * .28f, height * .98f, Math.max(width, height) * .48f, 0x445b4a85);

                // Thin translucent arcs suggest layered glass without covering launcher icons.
                paint.setShader(null);
                paint.setStyle(Paint.Style.STROKE);
                paint.setStrokeWidth(Math.max(1f, width * .002f));
                paint.setColor((Math.min(85, 22 + glassOpacity) << 24) | 0x00FFFFFF);
                RectF arc = new RectF(-width * .2f, height * .25f, width * 1.2f, height * 1.1f);
                canvas.drawArc(arc, 205, 120, false, paint);
                paint.setColor((Math.min(68, 12 + glassOpacity / 2) << 24) | 0x00FFFFFF);
                paint.setStrokeWidth(Math.max(1f, width * .004f));
                canvas.drawArc(new RectF(width * .18f, -height * .16f, width * 1.16f, height * .55f), 25, 115, false, paint);
                paint.setStyle(Paint.Style.FILL);
            } catch (RuntimeException ignored) {
                // The wallpaper surface can disappear while Android is switching screens.
            } finally {
                if (canvas != null) {
                    try {
                        holder.unlockCanvasAndPost(canvas);
                    } catch (RuntimeException ignored) {
                        // The system may already have removed this wallpaper surface.
                    }
                }
            }
        }

        private void drawGlow(Canvas canvas, float x, float y, float radius, int color) {
            paint.setStyle(Paint.Style.FILL);
            paint.setShader(new RadialGradient(x, y, radius,
                    new int[]{color, (color & 0x00FFFFFF) | 0x22000000, Color.TRANSPARENT},
                    new float[]{0f, .58f, 1f}, Shader.TileMode.CLAMP));
            canvas.drawCircle(x, y, radius, paint);
            paint.setShader(null);
        }

        private int withAlpha(int color, int alpha) {
            return (color & 0x00FFFFFF) | (Math.min(255, alpha) << 24);
        }

        @Override public void onDestroy() {
            prefs.unregisterOnSharedPreferenceChangeListener(this);
            super.onDestroy();
        }
    }
}
