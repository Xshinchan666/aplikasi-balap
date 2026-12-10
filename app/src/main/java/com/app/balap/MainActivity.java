package com.app.balap;
import android.app.Activity;
import android.os.Bundle;
import android.widget.Button;
public class MainActivity extends Activity {
    private GameView gameView;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        gameView = findViewById(R.id.gameView);
        Button leftBtn = findViewById(R.id.leftBtn);
        Button rightBtn = findViewById(R.id.rightBtn);
        Button restartBtn = findViewById(R.id.restartBtn);
        leftBtn.setOnTouchListener((v, e) -> {
            if (e.getAction() == android.view.MotionEvent.ACTION_DOWN) gameView.setSteer(-1);
            if (e.getAction() == android.view.MotionEvent.ACTION_UP) gameView.setSteer(0);
            return true;
        });
        rightBtn.setOnTouchListener((v, e) -> {
            if (e.getAction() == android.view.MotionEvent.ACTION_DOWN) gameView.setSteer(1);
            if (e.getAction() == android.view.MotionEvent.ACTION_UP) gameView.setSteer(0);
            return true;
        });
        restartBtn.setOnClickListener(v -> gameView.restart());
    }
    @Override
    protected void onPause() { super.onPause(); gameView.pauseGame(); }
    @Override
    protected void onResume() { super.onResume(); gameView.resumeGame(); }
}
