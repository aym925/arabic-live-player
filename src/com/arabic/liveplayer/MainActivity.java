package com.arabic.liveplayer;

import android.app.Activity;
import android.media.MediaPlayer;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.MediaController;
import android.widget.TextView;
import android.widget.Toast;
import android.graphics.Color;
import android.graphics.Typeface;

public class MainActivity extends Activity {
    private EditText urlInput;
    private Button playBtn;
    private Button stopBtn;
    private android.widget.VideoView videoView;
    private TextView statusText;
    private MediaController mediaController;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN,
                WindowManager.LayoutParams.FLAG_FULLSCREEN);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.parseColor("#F5F5F5"));
        root.setPadding(24, 24, 24, 24);
        root.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);

        TextView title = new TextView(this);
        title.setText("البث المباشر العربي");
        title.setTextSize(30);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setTextColor(Color.parseColor("#1A237E"));
        title.setGravity(android.view.Gravity.CENTER);
        title.setPadding(0, 0, 0, 24);
        root.addView(title);

        urlInput = new EditText(this);
        urlInput.setHint("أدخل رابط البث هنا");
        urlInput.setTextSize(18);
        urlInput.setPadding(18, 18, 18, 18);
        urlInput.setBackgroundResource(android.R.drawable.edit_text);
        urlInput.setTextColor(Color.BLACK);
        urlInput.setHintTextColor(Color.GRAY);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.setMargins(0, 0, 0, 16);
        root.addView(urlInput, lp);

        LinearLayout btnRow = new LinearLayout(this);
        btnRow.setOrientation(LinearLayout.HORIZONTAL);

        playBtn = new Button(this);
        playBtn.setText("تشغيل البث");
        playBtn.setTextSize(18);
        playBtn.setTextColor(Color.WHITE);
        playBtn.setBackgroundColor(Color.parseColor("#1A237E"));
        playBtn.setPadding(24, 16, 24, 16);
        LinearLayout.LayoutParams playLp = new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        playLp.setMargins(0, 0, 8, 0);
        btnRow.addView(playBtn, playLp);

        stopBtn = new Button(this);
        stopBtn.setText("إيقاف");
        stopBtn.setTextSize(18);
        stopBtn.setTextColor(Color.WHITE);
        stopBtn.setBackgroundColor(Color.parseColor("#FF6F00"));
        stopBtn.setPadding(24, 16, 24, 16);
        LinearLayout.LayoutParams stopLp = new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        stopLp.setMargins(8, 0, 0, 0);
        btnRow.addView(stopBtn, stopLp);

        root.addView(btnRow);

        statusText = new TextView(this);
        statusText.setText("جاهز للتشغيل");
        statusText.setTextSize(16);
        statusText.setTextColor(Color.parseColor("#666666"));
        statusText.setGravity(android.view.Gravity.CENTER);
        statusText.setPadding(0, 16, 0, 16);
        root.addView(statusText);

        FrameLayout videoContainer = new FrameLayout(this);
        videoContainer.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                0, 1f));
        videoContainer.setBackgroundColor(Color.BLACK);

        videoView = new android.widget.VideoView(this);
        videoView.setLayoutParams(new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT));
        videoContainer.addView(videoView);

        root.addView(videoContainer);

        setContentView(root);

        mediaController = new MediaController(this);
        mediaController.setAnchorView(videoView);
        videoView.setMediaController(mediaController);

        playBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String url = urlInput.getText().toString().trim();
                if (url.isEmpty()) {
                    Toast.makeText(MainActivity.this, "الرجاء إدخال رابط البث", Toast.LENGTH_SHORT).show();
                    return;
                }
                statusText.setText("جاري التحميل...");
                playBtn.setEnabled(false);
                playBtn.setBackgroundColor(Color.parseColor("#90CAF9"));

                videoView.setVideoURI(Uri.parse(url));
                videoView.requestFocus();
                videoView.start();
            }
        });

        stopBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                videoView.stopPlayback();
                statusText.setText("تم الإيقاف");
                playBtn.setEnabled(true);
                playBtn.setBackgroundColor(Color.parseColor("#1A237E"));
            }
        });

        videoView.setOnPreparedListener(new MediaPlayer.OnPreparedListener() {
            @Override
            public void onPrepared(MediaPlayer mp) {
                statusText.setText("البث يعمل الآن");
                playBtn.setEnabled(true);
                playBtn.setBackgroundColor(Color.parseColor("#1A237E"));
                mediaController.show(0);
            }
        });

        videoView.setOnErrorListener(new MediaPlayer.OnErrorListener() {
            @Override
            public boolean onError(MediaPlayer mp, int what, int extra) {
                statusText.setText("خطأ في تشغيل البث");
                playBtn.setEnabled(true);
                playBtn.setBackgroundColor(Color.parseColor("#1A237E"));
                Toast.makeText(MainActivity.this, "فشل في تشغيل الرابط", Toast.LENGTH_LONG).show();
                return true;
            }
        });

        videoView.setOnCompletionListener(new MediaPlayer.OnCompletionListener() {
            @Override
            public void onCompletion(MediaPlayer mp) {
                statusText.setText("انتهى البث");
                playBtn.setEnabled(true);
                playBtn.setBackgroundColor(Color.parseColor("#1A237E"));
            }
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (videoView != null) {
            videoView.stopPlayback();
        }
    }
}