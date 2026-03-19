package com.example.lobstergame;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.view.MotionEvent;
import android.view.View;

import java.util.ArrayList;
import java.util.Random;

public class GameView extends View {
    private Lobster lobster;
    private ArrayList<Obstacle> obstacles;
    private GameState gameState;
    private float score;
    private float highScore;
    private Paint paint;
    private Random random;
    private long lastTime;
    private float gravity = 0.5f;
    private float jumpStrength = -10f;
    private float obstacleSpeed = 5f;
    private float obstacleSpawnRate = 1500; // ms

    public enum GameState {
        READY, PLAYING, GAME_OVER
    }

    public GameView(Context context) {
        super(context);
        lobster = new Lobster();
        obstacles = new ArrayList<>();
        gameState = GameState.READY;
        paint = new Paint();
        random = new Random();
        lastTime = System.currentTimeMillis();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        
        // Draw background (ocean blue gradient)
        int[] backgroundColors = {Color.BLUE, Color.BLUE, Color.CYAN};
        for (int i = 0; i < canvas.getHeight(); i++) {
            float ratio = (float) i / canvas.getHeight();
            if (ratio < 0.33f) {
                paint.setColor(Color.BLUE);
            } else if (ratio < 0.66f) {
                paint.setColor(Color.DKGRAY);
            } else {
                paint.setColor(Color.CYAN);
            }
            canvas.drawLine(0, i, canvas.getWidth(), i, paint);
        }

        // Draw bubbles
        paint.setColor(Color.argb(100, 255, 255, 255));
        for (int i = 0; i < 20; i++) {
            float x = (System.currentTimeMillis() / 10 + i * 50) % canvas.getWidth();
            float y = canvas.getHeight() - (System.currentTimeMillis() / 20 + i * 30) % canvas.getHeight();
            canvas.drawCircle(x, y, 3 + i % 3, paint);
        }

        // Draw lobster
        lobster.draw(canvas, paint);

        // Draw obstacles
        paint.setColor(Color.GREEN);
        for (Obstacle obstacle : obstacles) {
            obstacle.draw(canvas, paint);
        }

        // Draw UI
        paint.setTextSize(50);
        paint.setColor(Color.WHITE);
        paint.setTextAlign(Paint.Align.LEFT);
        canvas.drawString("Score: " + (int) score, 50, 100);

        if (gameState == GameState.READY) {
            paint.setTextSize(60);
            paint.setTextAlign(Paint.Align.CENTER);
            canvas.drawString("Tap to Start", canvas.getWidth() / 2, canvas.getHeight() / 2);
            paint.setTextSize(30);
            canvas.drawString("Avoid the seaweed!", canvas.getWidth() / 2, canvas.getHeight() / 2 + 60);
        } else if (gameState == GameState.GAME_OVER) {
            paint.setTextSize(60);
            paint.setTextAlign(Paint.Align.CENTER);
            canvas.drawString("Game Over", canvas.getWidth() / 2, canvas.getHeight() / 2);
            paint.setTextSize(40);
            canvas.drawString("Score: " + (int) score, canvas.getWidth() / 2, canvas.getHeight() / 2 + 60);
            canvas.drawString("Tap to Restart", canvas.getWidth() / 2, canvas.getHeight() / 2 + 120);
        }
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (event.getAction() == MotionEvent.ACTION_DOWN) {
            switch (gameState) {
                case READY:
                    gameState = GameState.PLAYING;
                    score = 0;
                    obstacles.clear();
                    lobster.reset();
                    break;
                case PLAYING:
                    lobster.flap(jumpStrength);
                    break;
                case GAME_OVER:
                    gameState = GameState.READY;
                    score = 0;
                    obstacles.clear();
                    lobster.reset();
                    break;
            }
            return true;
        }
        return super.onTouchEvent(event);
    }

    public void update() {
        if (gameState != GameState.PLAYING) return;

        // Update lobster
        lobster.update(gravity);

        // Check collision with bounds
        if (lobster.y <= 0 || lobster.y >= getHeight() - lobster.radius) {
            gameState = GameState.GAME_OVER;
        }

        // Spawn obstacles
        long currentTime = System.currentTimeMillis();
        if (currentTime - lastTime > obstacleSpawnRate) {
            int minGap = 150;
            int maxGap = 250;
            int gap = random.nextInt(maxGap - minGap + 1) + minGap;
            int topHeight = random.nextInt(getHeight() - gap - 100) + 50;
            
            obstacles.add(new Obstacle(getWidth(), topHeight, gap));
            lastTime = currentTime;
        }

        // Update obstacles
        for (int i = obstacles.size() - 1; i >= 0; i--) {
            Obstacle obstacle = obstacles.get(i);
            obstacle.update(obstacleSpeed);

            // Check collision
            if (lobster.intersects(obstacle)) {
                gameState = GameState.GAME_OVER;
            }

            // Remove off-screen obstacles and add score
            if (obstacle.x + obstacle.width < 0) {
                obstacles.remove(i);
                score++;
            }
        }

        // Add score for staying alive
        score += 0.1f;
    }

    private class Lobster {
        float x, y, radius;
        float velocity;

        public Lobster() {
            reset();
        }

        public void reset() {
            x = getWidth() / 3;
            y = getHeight() / 2;
            radius = 25;
            velocity = 0;
        }

        public void flap(float strength) {
            velocity = strength;
        }

        public void update(float gravity) {
            velocity += gravity;
            y += velocity;
        }

        public void draw(Canvas canvas, Paint paint) {
            // Draw lobster body
            paint.setColor(Color.RED);
            canvas.drawCircle(x, y, radius, paint);
            
            // Draw tail
            paint.setColor(Color.RED);
            float tailX = x - radius * 0.8f;
            float tailY = y;
            float tailSize = radius * 0.8f;
            canvas.drawRect(tailX - tailSize/2, tailY - tailSize/4, tailX + tailSize/2, tailY + tailSize/4, paint);
            
            // Draw antennae
            paint.setColor(Color.RED);
            canvas.drawLine(x, y - radius, x - 20, y - radius - 20, paint);
            canvas.drawLine(x, y - radius, x + 20, y - radius - 20, paint);
            
            // Draw eyes
            paint.setColor(Color.WHITE);
            canvas.drawCircle(x - 8, y - 5, 5, paint);
            canvas.drawCircle(x + 8, y - 5, 5, paint);
            paint.setColor(Color.BLACK);
            canvas.drawCircle(x - 8, y - 5, 2, paint);
            canvas.drawCircle(x + 8, y - 5, 2, paint);
            
            // Draw claws
            paint.setColor(Color.RED);
            canvas.drawArc(new RectF(x - 15, y - 15, x + 15, y + 15), 225, 45, false, paint);
            canvas.drawArc(new RectF(x - 15, y - 15, x + 15, y + 15), 135, 45, false, paint);
        }

        public boolean intersects(Obstacle obstacle) {
            // Simple circle-rectangle collision
            float closestX = Math.max(obstacle.left, Math.min(x, obstacle.left + obstacle.width));
            float closestY = Math.max(obstacle.top, Math.min(y, obstacle.top + obstacle.height));
            
            float dx = x - closestX;
            float dy = y - closestY;
            
            return (dx * dx + dy * dy) < (radius * radius);
        }
    }

    private class Obstacle {
        float x, top, bottom, width, left, right, topHeight, bottomY;
        int gap;

        public Obstacle(float x, float topHeight, int gap) {
            this.x = x;
            this.topHeight = topHeight;
            this.gap = gap;
            this.width = 60;
            this.left = x;
            this.right = x + width;
            this.top = 0;
            this.bottomY = topHeight + gap;
            this.bottom = getHeight();
        }

        public void update(float speed) {
            x -= speed;
            left = x;
            right = x + width;
        }

        public void draw(Canvas canvas, Paint paint) {
            // Draw top seaweed
            paint.setColor(Color.rgb(0, 128, 0));
            canvas.drawRect(left, top, right, topHeight, paint);
            
            // Draw bottom seaweed
            canvas.drawRect(left, bottomY, right, bottom, paint);
            
            // Add some seaweed details
            paint.setColor(Color.rgb(0, 100, 0));
            for (int i = 0; i < 5; i++) {
                float height = 20 + i * 10;
                canvas.drawRect(left + 5 + i * 10, topHeight - height, left + 15 + i * 10, topHeight, paint);
                canvas.drawRect(left + 10 + i * 10, bottomY, left + 20 + i * 10, bottomY + height, paint);
            }
        }
    }
}
