package com.app.balap;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
public class GameView extends View {
    private Paint paint;
    private Random random;
    private Thread gameThread;
    private volatile boolean running = false;
    private int steer = 0;
    private float playerX;
    private float roadW;
    private float roadX;
    private float carW;
    private float carH;
    private float speed = 12;
    private int score = 0;
    private boolean gameOver = false;
    private List<RectF> enemies = new ArrayList<>();
    private List<Integer> enemyColors = new ArrayList<>();
    private float lineY = 0;
    public GameView(Context context) { super(context); init(); }
    public GameView(Context context, AttributeSet attrs) { super(context, attrs); init(); }
    private void init() { paint = new Paint(); paint.setAntiAlias(true); random = new Random(); }
    public void setSteer(int s) { steer = s; }
    public void restart() { score = 0; speed = 12; gameOver = false; enemies.clear(); enemyColors.clear(); lineY = 0; playerX = roadX + roadW / 2 - carW / 2; startThread(); }
    public void pauseGame() { running = false; }
    public void resumeGame() { if (!gameOver) startThread(); }
    private void startThread() { if (running) return; running = true; gameThread = new Thread(() -> { while (running) { update(); postInvalidate(); try { Thread.sleep(16); } catch (InterruptedException e) { break; } } }); gameThread.start(); }
    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) { super.onSizeChanged(w, h, oldw, oldh); roadW = w * 0.7f; roadX = (w - roadW) / 2; carW = roadW / 4; carH = carW * 2; playerX = roadX + roadW / 2 - carW / 2; }
    private void update() {
        if (gameOver) return;
        playerX += steer * 14;
        if (playerX < roadX) playerX = roadX;
        if (playerX > roadX + roadW - carW) playerX = roadX + roadW - carW;
        lineY += speed;
        if (lineY > 120) lineY = 0;
        if (speed < 30) speed += 0.005f;
        score++;
        if (random.nextFloat() < 0.03f && enemies.size() < 5) {
            float ex = roadX + random.nextFloat() * (roadW - carW);
            enemies.add(new RectF(ex, -carH, ex + carW, 0));
            int[] colors = {Color.RED, Color.YELLOW, Color.MAGENTA, Color.CYAN, Color.WHITE};
            enemyColors.add(colors[random.nextInt(colors.length)]);
        }
        for (int i = enemies.size() - 1; i >= 0; i--) {
            RectF e = enemies.get(i);
            e.offset(0, speed * 0.7f);
            if (e.top > getHeight()) { enemies.remove(i); enemyColors.remove(i); }
        }
        RectF player = new RectF(playerX, getHeight() - carH - 40, playerX + carW, getHeight() - 40);
        for (RectF e : enemies) { if (RectF.intersects(player, e)) { gameOver = true; running = false; break; } }
    }
    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        int w = getWidth();
        int h = getHeight();
        paint.setColor(Color.GREEN);
        canvas.drawRect(0, 0, w, h, paint);
        paint.setColor(Color.DKGRAY);
        canvas.drawRect(roadX, 0, roadX + roadW, h, paint);
        paint.setColor(Color.YELLOW);
        paint.setStrokeWidth(8);
        canvas.drawLine(roadX + 8, 0, roadX + 8, h, paint);
        canvas.drawLine(roadX + roadW - 8, 0, roadX + roadW - 8, h, paint);
        paint.setColor(Color.WHITE);
        paint.setStrokeWidth(10);
        for (float y = lineY - 120; y < h; y += 120) { canvas.drawLine(w / 2f, y, w / 2f, y + 60, paint); }
        for (int i = 0; i < enemies.size(); i++) { paint.setColor(enemyColors.get(i)); canvas.drawRoundRect(enemies.get(i), 20, 20, paint); }
        paint.setColor(Color.BLUE);
        canvas.drawRoundRect(new RectF(playerX, h - carH - 40, playerX + carW, h - 40), 20, 20, paint);
        paint.setColor(Color.WHITE);
        paint.setTextSize(48);
        canvas.drawText("Skor: " + score, 30, 70, paint);
        if (gameOver) {
            paint.setTextSize(80);
            paint.setTextAlign(Paint.Align.CENTER);
            canvas.drawText("GAME OVER", w / 2f, h / 2f, paint);
            paint.setTextSize(48);
            canvas.drawText("Skor akhir: " + score, w / 2f, h / 2f + 80, paint);
            paint.setTextAlign(Paint.Align.LEFT);
        }
    }
}
