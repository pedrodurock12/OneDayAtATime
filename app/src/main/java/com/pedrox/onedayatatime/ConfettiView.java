package com.pedrox.onedayatatime;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.util.AttributeSet;
import android.view.View;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class ConfettiView extends View {

    private static class Particle {
        float x, y, speedY;
        int color;
    }

    private final List<Particle> particles = new ArrayList<>();
    private final Paint paint = new Paint();
    private final Random random = new Random();

    public ConfettiView(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    public void startConfetti() {
        particles.clear();

        int width = getWidth();
        if (width == 0) width = 1000;

        for (int i = 0; i < 150; i++) {
            Particle p = new Particle();
            p.x = random.nextInt(width);
            p.y = 0;
            p.speedY = 5 + random.nextInt(12);

            int[] colors = {
                    Color.RED, Color.YELLOW, Color.GREEN,
                    Color.BLUE, Color.MAGENTA, Color.CYAN
            };

            p.color = colors[random.nextInt(colors.length)];
            particles.add(p);
        }

        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        for (Particle p : particles) {
            paint.setColor(p.color);
            canvas.drawCircle(p.x, p.y, 8, paint);
            p.y += p.speedY;
        }

        if (!particles.isEmpty()) {
            invalidate();
        }
    }
}
