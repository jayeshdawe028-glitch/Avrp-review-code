package com.multirium.mobile.gui.chat;

import static com.multirium.mobile.gui.main_menu.utils.SettingMenuUtil.getValueSetting;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Context;
import android.text.Spanned;
import android.util.Log;
import android.util.TypedValue;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.TextView;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.joom.paranoid.Obfuscate;
import com.multirium.mobile.R;
import com.multirium.mobile.core.Samp;
import com.multirium.mobile.gui.keyboard.SAMPKeyboard;
import com.multirium.mobile.gui.main_menu.obj.SettingCategory;
import com.multirium.mobile.gui.util.Utils;
import com.multirium.mobile.databinding.ChatBinding;

import org.jetbrains.annotations.NotNull;

import java.io.UnsupportedEncodingException;
import java.util.ArrayList;
import java.util.List;

import kotlin.Unit;

@Obfuscate
public class Chat {
    private final Activity activity;
    public boolean isShow;
    native void nativeInit();
    public native void nativeSendChatMessage(byte str[]);
    public ChatBinding binding;
    ChatAdapter chatadapter;
    ArrayList<Spanned> chat_lines = new ArrayList<Spanned>();
    public ViewGroup viewGroup = null;

    SAMPKeyboard sampKeyboard = null;
    boolean bShowKeyboard = false;

    public Chat(Activity activity) {
        this.activity = activity;

        binding = ChatBinding.inflate(LayoutInflater.from(activity));
        viewGroup = binding.getRoot();
        Samp.getInstance().getBackUILayout().addView(viewGroup, -1, -1);
        nativeInit();

        LinearLayoutManager layoutManager = new LinearLayoutManager(activity);
        layoutManager.setStackFromEnd(true);
        binding.chatRecycler.setLayoutManager(layoutManager);
        chatadapter = new ChatAdapter(activity, chat_lines);
        binding.chatRecycler.setAdapter(chatadapter);
        binding.chatRecycler.setClickable(true);
        binding.chatRecycler.setFocusable(true);

        binding.hideChat.setOnClickListener(view -> {
            if (binding.chatBox.getVisibility() == View.GONE) {
                showChat();
            } else {
                hideChat();
            }
        });
        chatadapter.onClick = this::ChatClick;

        binding.chatInputLayout.setVisibility(View.GONE);
        binding.chatInput.setShowSoftInputOnFocus(false);



        binding.chatInput.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEND) {
                try {
                    nativeSendChatMessage(binding.chatInput.getText().toString().getBytes("windows-1251"));
                } catch (UnsupportedEncodingException e) {
                    e.printStackTrace();
                }
                toggleKeyboard(false);
                return true;
            }
            return false;
        });

        isShow = false;

        initKeyboard();
    }



    private void initKeyboard() {
        sampKeyboard = new SAMPKeyboard(null);

        ViewGroup keyboardView = sampKeyboard.getBinding().getRoot();
        @SuppressLint("ResourceType") ViewGroup rootContent = activity.findViewById(16908290);

        float maxElevation = 0f;
        for (int i = 0; i < rootContent.getChildCount(); i++) {
            float e = rootContent.getChildAt(i).getElevation();
            if (e > maxElevation) maxElevation = e;
        }
        keyboardView.setElevation(maxElevation + 1.0f);

        if (rootContent.indexOfChild(keyboardView) == -1) {
            rootContent.addView(keyboardView, new ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
            ));
        }

        sampKeyboard.onClickEnter = new kotlin.jvm.functions.Function0<Unit>() {
            @Override
            public Unit invoke() {
                String text = sampKeyboard.getBinding().keyboardInput.getText().toString();
                sampKeyboard.clear();
                toggleKeyboard(false);

                try {
                    nativeSendChatMessage(text.getBytes("windows-1251"));
                } catch (UnsupportedEncodingException e) {
                    e.printStackTrace();
                }
                return null;
            }
        };
    }

    public void hideChat() {
        activity.runOnUiThread(() -> {
            Utils.HideLayout(binding.chatBox, true);
            binding.hideChat.setScaleY(-1);
        });
    }

    public void showChat() {
        activity.runOnUiThread(() -> {
            Utils.ShowLayout(binding.chatBox, true);
            binding.hideChat.setScaleY(1);
        });
    }

    public void ToggleChat(boolean toggle) {
        activity.runOnUiThread(() -> {
            if (toggle) {
                binding.chatRecycler.setVisibility(View.VISIBLE);
            } else {
                binding.chatRecycler.setVisibility(View.GONE);
            }
        });
    }

    public void AddChatMessage(String msg, int textcolor) {
        activity.runOnUiThread(() -> {
            String color = String.format("%X", textcolor, msg.hashCode());
            String temp = color.substring(0, 6);
            chatadapter.addItem("{" + temp + "}" + msg);
        });
    }

    public void ToggleChatInput(boolean toggle) {
        activity.runOnUiThread(() -> {
            if (toggle) {
                binding.chatInputLayout.setVisibility(View.VISIBLE);
            } else {
                binding.chatInputLayout.setVisibility(View.GONE);
                binding.chatInput.getText().clear();
            }
        });
    }
    void toggleKeyboard(boolean toggle) {
        int type_keyboard = getValueSetting(SettingCategory.PERSONALIZATION, "Выбор клавиатуры");

        switch (type_keyboard) {
            case 1: {
                sampKeyboard.setUIVisible(toggle);
                break;
            }

            case 2:
                binding.chatInput.requestFocus();

                InputMethodManager imm = (InputMethodManager) activity.getSystemService(Context.INPUT_METHOD_SERVICE);
                ToggleChatInput(toggle);
                if(toggle) {
                    imm.showSoftInput(binding.chatInput, InputMethodManager.SHOW_IMPLICIT);
                }
                else {
                    imm.hideSoftInputFromWindow(binding.chatInput.getWindowToken(), 0);
                }
                break;
            default: {
                Log.d("Multirium.chat", "Error type keyboard");
            }
        }
    }
    public void ChatClick() {
        activity.runOnUiThread(() -> {
            toggleKeyboard(binding.chatInputLayout.getVisibility() != View.VISIBLE);
        });
    }
    public class ChatAdapter extends RecyclerView.Adapter<ChatAdapter.ViewHolder> {

        private final LayoutInflater inflater;
        private final List<Spanned> chat_lines;

        public Runnable onClick;
        ChatAdapter(Context context, List<Spanned> chat_lines) {
            this.chat_lines = chat_lines;
            this.inflater = LayoutInflater.from(context);
        }

        @NotNull
        @Override
        public ChatAdapter.ViewHolder onCreateViewHolder(@NotNull ViewGroup parent, int viewType) {
            View view = inflater.inflate(R.layout.chatline, parent, false);
            //view.setOnClickListener(view1 -> {
           //     ChatClick();
           // });
            return new ChatAdapter.ViewHolder(view);
        }

        @Override
        public void onBindViewHolder(ChatAdapter.ViewHolder holder, int position) {
            holder.chat_line_text.setText(chat_lines.get(position));
            holder.chat_line_shadow.setText(chat_lines.get(position).toString());

            holder.chat_line_shadow.setTextSize(TypedValue.COMPLEX_UNIT_PX, 27);
            holder.chat_line_text.setTextSize(TypedValue.COMPLEX_UNIT_PX, 27);
        }

        @Override
        public int getItemCount() {
            return chat_lines.size();
        }

        public List getItems() {
            return chat_lines;
        }

        public class ViewHolder extends RecyclerView.ViewHolder {
            final TextView chat_line_text;
            final TextView chat_line_shadow;

            ViewHolder(View view) {
                super(view);
                chat_line_text = view.findViewById(R.id.chat_line_text);
                chat_line_shadow = view.findViewById(R.id.chat_line_shadow);

                view.setOnClickListener(v -> {
                    if (onClick != null) {
                        onClick.run();
                    }
                });
            }
        }

        public void addItem(String item) {
            if (this.chat_lines.size() > 40) {
                this.chat_lines.remove(0);
                notifyItemRemoved(0);
            }
            this.chat_lines.add(Utils.transfromColors(" " + item + " "));
            notifyItemInserted(this.chat_lines.size() - 1);

            if (binding.chatRecycler.getScrollState() == RecyclerView.SCROLL_STATE_IDLE) {
                binding.chatRecycler.smoothScrollToPosition(this.chat_lines.size() - 1);
            }
        }
    }
}