package com.example.lobstergame;

import android.os.Bundle;
import android.view.WindowManager;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {
    private GameView gameView;
    private Thread gameThread;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        // Fullscreen mode
        requestWindowFeature(android.view.Window.FEATURE_NO_TITLE);
        getWindow().setFlags(
            android.view.WindowManager.LayoutParams.FLAG_FULLSCREEN,
            android.view.WindowManager.LayoutParams.FLAG_FULLSCREEN
        );
        setContentView(R.layout.main);
        
        gameView = new GameView(this);
        setContentView(gameView);
        
        // Keep screen on
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
    }

    @Override
    protected void onResume() {
        super.onResume();
        
        gameThread = new Thread() {
            @Override
            public void run() {
                while (!isInterrupted()) {
                    long startTime = System.currentTimeMillis();
                    
                    runOnUiThread(gameView::update);
                    
                    long frameTime = System.currentTimeMillis() - startTime;
                    try {
                        sleep(Math.max(16, 33 - frameTime)); // Target ~30 FPS
                    } catch (InterruptedException e) {
                        break;
                    }
                }
            }
        };
        gameThread.start();
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (gameThread != null) {
            gameThread.interrupt();
        }
    }
}
