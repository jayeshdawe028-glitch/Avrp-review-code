package com.multirium.mobile.gui.hud;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.text.Html;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.widget.ImageView;

import com.joom.paranoid.Obfuscate;
import com.multirium.mobile.R;
import com.multirium.mobile.common.EasyAnimation;
import com.multirium.mobile.core.Samp;
import com.multirium.mobile.databinding.HudBinding;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Locale;
import java.util.Timer;

@Obfuscate
public class HudManager {
    private Activity activity;
    public boolean isShow;
    native void HudInit();
    private final HudBinding binding;
    boolean d = false;
    public DecimalFormat formatter;
    private int current_real_money;
    private int current_visual_money;
    Thread thread_update_money;
    boolean shop_action = false;
    Timer money_timer;
    private boolean isHudSetPos = false;

    public ImageView hud_passenger_btn;
    native void alt();
    native void N();
    native void onWeaponChanged();

    private static final int BUTTON_MENU = 0;
    private static final int BUTTON_QUEST = 1;
    private static final int BUTTON_DROP = 2;
    private static final int BUTTON_PASSENGER = 3;

    native void SetRadarBgPos(float x1, float y1, float x2, float y2);
    native void SetRadarPos(float x1, float y1, float size);
    private ArrayList<ImageView> hud_wanted;
    public ViewGroup viewGroup = null;

    private int lastHealth = -1;
    private int lastArmour = -1;

    private String playerName = "BERG RUSSIA";
    private int playerId = 0;

    native void nativeSendClick(int id);

    native void nativeClick(int id);

    private String formatPlayerName(String rawName) {
        if (rawName == null || rawName.isEmpty()) {
            return "BERG RUSSIA";
        }
        String formatted = rawName.replace('_', ' ');
        formatted = formatted.toUpperCase(Locale.getDefault());
        return formatted;
    }

    private void loadPlayerNameFromSettings() {
        try {
            File file = new File("/storage/emulated/0/Android/data/com.multirium.mobile/files/Samp/settings.ini");

            if (file.exists()) {
                BufferedReader reader = new BufferedReader(new FileReader(file));
                String line;
                String rawName = null;

                while ((line = reader.readLine()) != null) {
                    if (line.trim().startsWith("name")) {
                        String[] parts = line.split("=");
                        if (parts.length >= 2) {
                            rawName = parts[1].trim();
                            Log.d("HudManager", "Loaded raw player name from settings: " + rawName);
                            break;
                        }
                    }
                }
                reader.close();

                if (rawName == null || rawName.equals("BERG RUSSIA")) {
                    reader = new BufferedReader(new FileReader(file));
                    boolean inClientSection = false;

                    while ((line = reader.readLine()) != null) {
                        line = line.trim();

                        if (line.startsWith("[") && line.endsWith("]")) {
                            inClientSection = line.equalsIgnoreCase("[client]");
                            continue;
                        }

                        if (inClientSection && line.startsWith("name")) {
                            String[] parts = line.split("=");
                            if (parts.length >= 2) {
                                rawName = parts[1].trim();
                                Log.d("HudManager", "Loaded raw player name from [client] section: " + rawName);
                                break;
                            }
                        }
                    }
                    reader.close();
                }

                if (rawName != null && !rawName.isEmpty()) {
                    playerName = formatPlayerName(rawName);
                    Log.d("HudManager", "Formatted player name: " + playerName);
                }
            }
        } catch (IOException e) {
            Log.e("HudManager", "Error reading Samp settings: " + e.getMessage());
        }
    }

    private String getCurrentDateTime() {
        SimpleDateFormat sdf = new SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault());
        return sdf.format(Calendar.getInstance().getTime());
    }

    private void animateButtonPress(ImageView button) {
        button.animate()
                .scaleX(0.8f)
                .scaleY(0.8f)
                .setDuration(100)
                .withEndAction(() -> {
                    button.animate()
                            .scaleX(1.0f)
                            .scaleY(1.0f)
                            .setDuration(100)
                            .start();
                })
                .start();

        button.animate()
                .alpha(0.5f)
                .setDuration(100)
                .withEndAction(() -> {
                    button.animate()
                            .alpha(1.0f)
                            .setDuration(100)
                            .start();
                })
                .start();
    }


    @SuppressLint("ClickableViewAccessibility")
    public HudManager(Activity activity) {
        this.activity = activity;

        binding = HudBinding.inflate(LayoutInflater.from(activity));
        viewGroup = binding.getRoot();
        Samp.getInstance().getBackUILayout().addView(viewGroup, -1, -1);
        HudInit();

        loadPlayerNameFromSettings();

        if (binding.idAndNick != null) {
            binding.idAndNick.setText("ID " + playerId + " : " + playerName);
        }
        if (binding.dateTime != null) {
            binding.dateTime.setText(getCurrentDateTime());
        }

        EasyAnimation.INSTANCE.setOnClickListenerWithAnim(binding.menuBtn, () -> {
            nativeSendClick(BUTTON_MENU);
            return null;
        });

        EasyAnimation.INSTANCE.setOnClickListenerWithAnim(binding.shopBtn, () -> {
            nativeSendClick(BUTTON_QUEST);
            return null;
        });

        EasyAnimation.INSTANCE.setOnClickListenerWithAnim(binding.icPresent, () -> {
            nativeSendClick(BUTTON_DROP);
            return null;
        });


        formatter = new DecimalFormat();
        DecimalFormatSymbols symbols = DecimalFormatSymbols.getInstance();
        symbols.setGroupingSeparator('.');
        formatter.setDecimalFormatSymbols(symbols);

        hud_wanted = new ArrayList<>();
        hud_wanted.add(binding.star1);
        hud_wanted.add(binding.star2);
        hud_wanted.add(binding.star3);
        hud_wanted.add(binding.star4);
        hud_wanted.add(binding.star5);
        hud_wanted.add(binding.star6);
        for (int i = 0; i < hud_wanted.size(); i++) {
            hud_wanted.get(i).setVisibility(View.GONE);
        }

        isShow = false;
        viewVisible(viewGroup, View.GONE);
    }

    public void ShowVehButtonG() {
        if (hud_passenger_btn != null) {
            activity.runOnUiThread(() -> {
                hud_passenger_btn.setVisibility(View.VISIBLE);
                hud_passenger_btn.startAnimation(
                        android.view.animation.AnimationUtils.loadAnimation(activity, R.anim.button_show_alpha));
                Log.d("HudManager", "ShowVehButtonG: Passenger button shown");
            });
        }
    }

    public void HideVehButtonG() {
        if (hud_passenger_btn != null) {
            activity.runOnUiThread(() ->
                    hud_passenger_btn.setVisibility(View.GONE));
            Log.d("HudManager", "HideVehButtonG: Passenger button hidden");
        }
    }

    private native void nativeVoiceStart();
    private native void nativeVoiceStop();

    private boolean isRecording = false;

    public void updatePlayerInfo(String str, int i) {
        this.playerName = formatPlayerName(str);
        this.playerId = i;

        activity.runOnUiThread(() -> {
            if (binding.idAndNick != null) {
                binding.idAndNick.setText("ID " + i + " : " + playerName);
            }
            if (binding.dateTime != null) {
                binding.dateTime.setText(getCurrentDateTime());
            }
        });
    }

    private void setupButtonWithAnimation(ImageView button, int buttonId) {
        button.setOnClickListener(v -> {
            animateButtonPress(button);
            nativeClick(buttonId);
        });
    }

    native void nativeBoolShowHud(boolean toggle);

    public void toggleAll(boolean toggle, boolean isChat) {
        isShow = toggle;
        nativeBoolShowHud(isShow);
        activity.runOnUiThread(() -> {
            System.out.println("\n[toggle] HUD: " + toggle);
            if (toggle) {
                viewVisible(viewGroup, View.VISIBLE);
                binding.radarDisk.getViewTreeObserver().addOnGlobalLayoutListener(new ViewTreeObserver.OnGlobalLayoutListener() {
                    @Override
                    public void onGlobalLayout() {
                        binding.radarDisk.getViewTreeObserver().removeOnGlobalLayoutListener(this);
                        if (!isHudSetPos) {
                            SetRadarBgPos(binding.radarDisk.getX(), binding.radarDisk.getY(),
                                    binding.radarDisk.getWidth(), binding.radarDisk.getHeight());

                            int screenwidth = binding.getRoot().getWidth();
                            int screenheight = binding.getRoot().getHeight();

                            float real_prcX = ((binding.radarDisk.getX() + (binding.radarDisk.getWidth() / 2)) / screenwidth) * 100;
                            float real_prcY = ((binding.radarDisk.getY() + (binding.radarDisk.getHeight() / 2.2f)) / screenheight) * 100;

                            float gtaX = (640 * (real_prcX / 100f));
                            float gtaY = (480 * (real_prcY / 100f));

                            float size = 36.0f;

                            SetRadarPos(gtaX, gtaY, size);

                            activity.runOnUiThread(() -> {
                                binding.radarDisk.setVisibility(View.INVISIBLE);
                            });
                            isHudSetPos = true;
                        }
                    }
                });
            } else {
                viewVisible(viewGroup, View.GONE);
            }
        });
    }

    public void UpdateHudInfo(int health, int armour) {
        activity.runOnUiThread(() -> {
            if (lastHealth != health) {
                float healthProgress = Math.max(0.0f, Math.min(1.0f, health / 100.0f));
                if (binding.radarHpProgress != null) {
                    binding.radarHpProgress.setProgress(healthProgress);
                }
                lastHealth = health;
            }

            if (lastArmour != armour) {
                float armorProgress = Math.max(0.0f, Math.min(1.0f, armour / 100.0f));
                if (binding.radarArmorProgress != null) {
                    binding.radarArmorProgress.setProgress(armorProgress);
                }
                lastArmour = armour;
            }
        });
    }

    public void UpdateAmmo(int weaponid, int ammo, int ammoclip) {
        activity.runOnUiThread(() -> {
            if (weaponid == 0 || weaponid == 1) {
                binding.radarCartridgesBg.setVisibility(View.GONE);
                binding.radarCartridgesCount.setVisibility(View.GONE);
                binding.radarCartridgesIc.setVisibility(View.GONE);
                binding.radarWeapon.setImageResource(R.drawable.weapon_0);
                return;
            }

            binding.radarCartridgesBg.setVisibility(View.VISIBLE);
            binding.radarCartridgesCount.setVisibility(View.VISIBLE);
            binding.radarCartridgesIc.setVisibility(View.VISIBLE);

            int id = activity.getResources().getIdentifier(String.format("weapon_%d", weaponid), "drawable", activity.getPackageName());
            if (id != 0) {
                binding.radarWeapon.setImageResource(id);
            } else {
                binding.radarWeapon.setImageResource(R.drawable.weapon_0);
            }

            if (weaponid > 15 && weaponid < 44 && weaponid != 21) {
                if (ammo >= ammoclip) {
                    String ss = String.format("%d<font color='#B0B0B0'> / %d</font>", ammoclip, ammo - ammoclip);
                    binding.radarCartridgesCount.setText(Html.fromHtml(ss));
                } else {
                    binding.radarCartridgesCount.setText(String.valueOf(ammo));
                }
            } else {
                binding.radarCartridgesCount.setText("∞ / -");
            }
        });
    }

    public void setMoneyImmediate(int money) {
        current_real_money = money;
        current_visual_money = money;
        activity.runOnUiThread(() -> {
            if (binding.moneyCount != null && formatter != null) {
                binding.moneyCount.setText(String.format("%s", formatter.format(money)));
            }
        });
    }

    public void updateMoney(int money) {
        int old_money = current_real_money;

        if (old_money == 0 || Math.abs(money - old_money) > 100000) {
            setMoneyImmediate(money);
            return;
        }

        current_real_money = money;
        Thread moneyThread = new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    if (current_real_money > current_visual_money) {
                        int diff = current_real_money - current_visual_money;
                        int step = Math.max(1, diff / 30);
                        while (current_visual_money < current_real_money) {
                            Thread.sleep(5);
                            current_visual_money += step;
                            if (current_visual_money > current_real_money) {
                                current_visual_money = current_real_money;
                            }
                            activity.runOnUiThread(() -> {
                                if (binding.moneyCount != null && formatter != null) {
                                    binding.moneyCount.setText(String.format("%s", formatter.format(current_visual_money)));
                                }
                            });
                        }
                    } else if (current_real_money < current_visual_money) {
                        int diff = current_visual_money - current_real_money;
                        int step = Math.max(1, diff / 30);
                        while (current_visual_money > current_real_money) {
                            Thread.sleep(5);
                            current_visual_money -= step;
                            if (current_visual_money < current_real_money) {
                                current_visual_money = current_real_money;
                            }
                            activity.runOnUiThread(() -> {
                                if (binding.moneyCount != null && formatter != null) {
                                    binding.moneyCount.setText(String.format("%s", formatter.format(current_visual_money)));
                                }
                            });
                        }
                    }

                    current_visual_money = current_real_money;
                    activity.runOnUiThread(() -> {
                        if (binding.moneyCount != null && formatter != null) {
                            binding.moneyCount.setText(String.format("%s", formatter.format(current_visual_money)));
                        }
                    });
                } catch (InterruptedException e) {
                    current_visual_money = current_real_money;
                    activity.runOnUiThread(() -> {
                        if (binding.moneyCount != null && formatter != null) {
                            binding.moneyCount.setText(String.format("%s", formatter.format(current_visual_money)));
                        }
                    });
                }
            }
        });
        if (thread_update_money != null && thread_update_money.isAlive()) {
            thread_update_money.interrupt();
        }

        thread_update_money = moneyThread;
        thread_update_money.start();
    }

    public void UpdateWanted(int wantedLVL) {
        Log.i("HUD::updateWanted", "Called method");
        activity.runOnUiThread(() -> {
            for (int i = 0; i < hud_wanted.size(); i++) {
                if (i < wantedLVL) {
                    hud_wanted.get(i).setVisibility(View.VISIBLE);
                } else {
                    hud_wanted.get(i).setVisibility(View.GONE);
                }
            }
        });
    }

    public void toggleGps(boolean toggle) {
        activity.runOnUiThread(() -> {
            if (toggle) {
                binding.gpsContainer.setVisibility(View.VISIBLE);
            } else {
                binding.gpsContainer.setVisibility(View.GONE);
            }
        });
    }

    public void toggleLogo(boolean toggle) {
        activity.runOnUiThread(() -> {
            if (toggle) {
                if (binding.gameLogo != null) {
                    binding.gameLogo.setVisibility(View.VISIBLE);
                }
                if (binding.idAndNick != null) {
                    binding.idAndNick.setVisibility(View.VISIBLE);
                }
                if (binding.dateTime != null) {
                    binding.dateTime.setVisibility(View.VISIBLE);
                }
            } else {
                if (binding.gameLogo != null) {
                    binding.gameLogo.setVisibility(View.GONE);
                }
                if (binding.idAndNick != null) {
                    binding.idAndNick.setVisibility(View.GONE);
                }
                if (binding.dateTime != null) {
                    binding.dateTime.setVisibility(View.GONE);
                }
            }
        });
    }

    public void viewVisible(ViewGroup viewGroup, int view) {
        if (viewGroup != null) {
            viewGroup.setAlpha(view == View.VISIBLE ? 1.0f : 0.0f);
            viewGroup.setVisibility(view);
        }
    }
}