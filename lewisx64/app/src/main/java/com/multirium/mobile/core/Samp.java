package com.multirium.mobile.core;

import android.media.AudioAttributes;
import android.media.SoundPool;
import android.os.Bundle;
import android.util.Log;
import android.view.KeyEvent;
import android.view.View;
import android.widget.FrameLayout;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.crashlytics.FirebaseCrashlytics;
import com.joom.paranoid.Obfuscate;
import com.multirium.mobile.GUIManager;
import com.multirium.mobile.gui.chat.Chat;
import com.multirium.mobile.R;
import com.multirium.mobile.gui.hud.HudManager;
import com.multirium.mobile.gui.speedometr.Speedometr;
import com.multirium.mobile.gui.web_ui.WebUIManager;
import com.multirium.mobile.launcher.MainScreen;


import org.json.JSONObject;

import java.io.UnsupportedEncodingException;

import kotlin.jvm.internal.Intrinsics;

@Obfuscate
public class Samp extends GTASA implements HeightProvider.HeightListener {
    public static final Companion Companion = new Companion();
    private static final String TAG = "MULTIRIUM";
    private static Samp instance;
    private FrameLayout mBackUILayout = null;
    private FrameLayout mMainMenuRoot = null;
    private HeightProvider mHeightProvider;
    public static AppCompatActivity activity;
    public HudManager mHudManager;
    public Speedometr mSpeedometr;
    public Chat mChat;
    private WebUIManager webUIManager;
    public static SoundPool soundPool;
    public MainScreen mMainScreen;
    public static Samp getInstance() {
        return instance;
    }
    public static final AppCompatActivity getActivity() {
        return Companion.getActivity();
    }

    private void showLoadingScreen() {
        runOnUiThread(new Runnable() {
            @Override
            public void run() {
                JSONObject data = new JSONObject();
                try {
                    data.put("o", 2);
                } catch (Exception e) {
                    e.printStackTrace();
                }

                GUIManager.receiveUIpacket(1, data);
            }
        });
    }
    private void updateLoadingScreen() {
        runOnUiThread(new Runnable() {
            @Override
            public void run() {
                JSONObject data = new JSONObject();
                try {
                    data.put("loading", "ИДЁТ ЗАГРУЗКА ИГРЫ...");
                } catch (Exception e) {
                    e.printStackTrace();
                }
                GUIManager.receiveUIpacket(1, data);
            }
        });
    }
    public void SetInterfaceWebUI(String url) {
        runOnUiThread(() -> {
            webUIManager.SetInterfaceWebUI(url);
        });
    }

    private void hideLoadingScreen()
    {
        runOnUiThread(new Runnable() {
            @Override
            public void run() {
                mMainScreen.show();
                JSONObject data = new JSONObject();
                try {
                    data.put("o", 1);
                } catch (Exception e) {
                    e.printStackTrace();
                }

                GUIManager.receiveUIpacket(1, data);
            }
        });
    }

    public void setPauseState(boolean pause) {
        runOnUiThread(new Runnable() {
            @Override
            public void run() {
                FrameLayout mAndroidUI = findViewById(R.id.ui_layout);
                runOnUiThread(() -> mAndroidUI.setVisibility(pause ? View.GONE:View.VISIBLE));
            }
        });
    }
    public FrameLayout getBackUILayout() {
        return this.mBackUILayout;
    }
    public void exitGame(){
        FirebaseCrashlytics.getInstance().setCrashlyticsCollectionEnabled(false);

        finishAndRemoveTask();
        System.exit(0);
    }

    private native void onInputEnd(byte[] str);
    public void OnInputEnd(String str)
    {
        byte[] toReturn = null;
        try
        {
            toReturn = str.getBytes("windows-1251");
        }
        catch(UnsupportedEncodingException e)
        {

        }

        try {
            onInputEnd(toReturn);
        }
        catch (UnsatisfiedLinkError e5) {
            Log.e(TAG, e5.getMessage());
        }
    }


    @Override
    public void onCreate(Bundle savedInstanceState) {
        Log.i(TAG, "**** onCreate");
        Companion companion = Companion;
        companion.setActivity(this);
        super.onCreate(savedInstanceState);
        instance = this;

        soundPool = new SoundPool.Builder()
                .setMaxStreams(8)
                .setAudioAttributes(
                        new AudioAttributes.Builder()
                                .setUsage(AudioAttributes.USAGE_GAME)
                                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                                .build()
                )
                .build();

        mBackUILayout = findViewById(R.id.ui_layout);
        mMainMenuRoot = findViewById(R.id.main_fl_root);
        webUIManager = new WebUIManager(this);

        mChat = new Chat(this);


        mHudManager = new HudManager(this);
        mSpeedometr = new Speedometr(this);
        mMainScreen = new MainScreen(this);

        GUIManager.setup(this, mBackUILayout, mMainMenuRoot);

        showLoadingScreen();
        updateLoadingScreen();
        try {
            initializeSAMP();
        } catch (UnsatisfiedLinkError e5) {
            Log.e(TAG, e5.getMessage());
        }

    }
    private native void initializeSAMP();

    @Override
    public void onStart() {
        Log.i(TAG, "**** onStart");
        super.onStart();
    }

    @Override
    public void onRestart() {
        Log.i(TAG, "**** onRestart");
        super.onRestart();
    }

    @Override
    public void onResume() {
        Log.i(TAG, "**** onResume");
        super.onResume();
        //mHeightProvider.init(view);
    }

    public native void onEventBackPressed();

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        onEventBackPressed();
    }

    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        if(keyCode == KeyEvent.KEYCODE_BACK)
        {
            onEventBackPressed();
        }
        return super.onKeyDown(keyCode, event);
    }

    @Override
    public void onPause() {
        Log.i(TAG, "**** onPause");
        super.onPause();
    }

    @Override
    public void onStop() {
        Log.i(TAG, "**** onStop");
        super.onStop();
    }

    @Override
    public void onDestroy() {
        Log.i(TAG, "**** onDestroy");
        Companion.nativeDisconnect();
        super.onDestroy();
    }
    @Override
    public void onHeightChanged(int orientation, int height) {
        //mKeyboard.onHeightChanged(height);
        //mDialog.onHeightChanged(height);
    }
    public static final class Companion {

        public static final Companion INSTANCE = new Companion();

        private Companion() {}
        public final native void nativeDisconnect();

        public final AppCompatActivity getActivity() {
            AppCompatActivity appCompatActivity = activity;
            if (appCompatActivity != null) {
                return appCompatActivity;
            }
            Intrinsics.throwUninitializedPropertyAccessException("activity");
            return null;
        }

        public final void setActivity(AppCompatActivity appCompatActivity) {
            Intrinsics.checkNotNullParameter(appCompatActivity, "<set-?>");
            activity = appCompatActivity;
        }
    }
}
