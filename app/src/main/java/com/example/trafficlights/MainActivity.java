package com.example.trafficlights;

import android.content.res.ColorStateList;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.content.ContextCompat;
import androidx.core.view.ViewCompat;

public class MainActivity extends AppCompatActivity {

    // ---------- элементы экрана ----------
    private ConstraintLayout myConstraintLayout;
    private TextView myTextView;
    private TextView timerTextView;
    private Button buttonRed;
    private Button buttonYellow;
    private Button buttonGreen;
    private Button buttonAuto;

    // ---------- авторежим ----------
    private Button[] lightButtons;
    private final int[] phaseNames = {R.string.red, R.string.yellow, R.string.green};
    private final int[] phaseColors = {R.color.redColor, R.color.yellowColor, R.color.greenColor};
    private final ColorStateList[] savedTints = new ColorStateList[3];
    private CountDownTimer timer;
    private boolean autoMode = false;
    private int phaseIndex = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        myConstraintLayout = findViewById(R.id.root_layout);
        myTextView = findViewById(R.id.textView);
        timerTextView = findViewById(R.id.textViewTimer);
        buttonRed = findViewById(R.id.button_red);
        buttonYellow = findViewById(R.id.button_yellow);
        buttonGreen = findViewById(R.id.button_green);
        buttonAuto = findViewById(R.id.button_auto);

        lightButtons = new Button[]{buttonRed, buttonYellow, buttonGreen};

        buttonYellow.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                myTextView.setText(R.string.yellow);
                myConstraintLayout.setBackgroundColor(
                        ContextCompat.getColor(MainActivity.this, R.color.yellowColor));
            }
        });


        buttonAuto.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (autoMode) {
                    stopAutoMode();
                } else {
                    startAutoMode();
                }
            }
        });
    }


    public void onRedButtonClick(View view) {
        myTextView.setText(R.string.red);
        myConstraintLayout.setBackgroundColor(ContextCompat.getColor(this, R.color.redColor));
    }

    public void onGreenButtonClick(View view) {
        myTextView.setText(R.string.green);
        myConstraintLayout.setBackgroundColor(ContextCompat.getColor(this, R.color.greenColor));
    }

    // ---------- Авторежим ----------


    private void startAutoMode() {
        autoMode = true;
        phaseIndex = 0;   // начинаем с красного

        // запоминаем обычный цвет кнопок и блокируем их
        for (int i = 0; i < lightButtons.length; i++) {
            savedTints[i] = ViewCompat.getBackgroundTintList(lightButtons[i]);
            lightButtons[i].setEnabled(false);
        }

        buttonAuto.setText(R.string.stop);
        myConstraintLayout.setBackgroundColor(ContextCompat.getColor(this, R.color.grayColor));
        startPhase();
    }


    private void stopAutoMode() {
        autoMode = false;

        if (timer != null) {
            timer.cancel();
            timer = null;
        }


        for (int i = 0; i < lightButtons.length; i++) {
            ViewCompat.setBackgroundTintList(lightButtons[i], savedTints[i]);
            lightButtons[i].setEnabled(true);
        }

        buttonAuto.setText(R.string.auto);
        timerTextView.setText(R.string.timer_idle);


        myTextView.setText(phaseNames[phaseIndex]);
        myConstraintLayout.setBackgroundColor(ContextCompat.getColor(this, phaseColors[phaseIndex]));
    }


    private void startPhase() {
        showPhase();

        long phaseMillis = getResources().getInteger(R.integer.phase_seconds) * 1000L;
        long tickMillis = getResources().getInteger(R.integer.tick_millis);

        timer = new CountDownTimer(phaseMillis, tickMillis) {
            @Override
            public void onTick(long millisUntilFinished) {
                int secondsLeft = (int) Math.ceil(millisUntilFinished / 1000.0);
                timerTextView.setText(getString(R.string.timer_left, secondsLeft));
            }

            @Override
            public void onFinish() {
                // время вышло: следующий цвет (красный -> жёлтый -> зелёный -> красный) и заново
                phaseIndex = (phaseIndex + 1) % phaseNames.length;
                startPhase();
            }
        }.start();
    }


    private void showPhase() {
        myTextView.setText(phaseNames[phaseIndex]);

        for (int i = 0; i < lightButtons.length; i++) {
            int colorRes = (i == phaseIndex) ? phaseColors[i] : R.color.lightOffColor;
            ViewCompat.setBackgroundTintList(
                    lightButtons[i],
                    ColorStateList.valueOf(ContextCompat.getColor(this, colorRes)));
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (timer != null) {
            timer.cancel();   // чтобы таймер не работал после закрытия экрана
        }
    }
}
