package org.telegram.ui;

import android.content.Context;
import android.graphics.Color;
import android.text.InputType;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;

import org.telegram.messenger.TelegyouTheme;
import org.telegram.messenger.TelegyouVisualCustomization;
import org.telegram.ui.Components.TelegyouLocalAvatarDecoration;

/** Local-only presets inspired by Premium/collectible cosmetics. */
public class TelegyouVisualCustomizationFragment extends TelegyouPage {
    @Override
    protected String pageTitle() { return "Визуальная кастомизация"; }

    private interface ChoiceAction { void onChoice(int which); }

    private void choose(String title, String[] values, ChoiceAction action) {
        org.telegram.ui.ActionBar.AlertDialog.Builder b = new org.telegram.ui.ActionBar.AlertDialog.Builder(getParentActivity());
        b.setTitle(title);
        b.setItems(values, (dialog, which) -> action.onChoice(which));
        b.setNegativeButton("Отмена", null);
        showDialog(b.create());
    }

    private View row(Context c, String title, String subtitle, Runnable click) {
        boolean m3 = org.telegram.messenger.TelegyouExpressive.design();
        org.telegram.messenger.TelegyouExpressive.Palette pal = org.telegram.messenger.TelegyouExpressive.palette();
        LinearLayout tile = new LinearLayout(c);
        tile.setOrientation(LinearLayout.VERTICAL);
        tile.setPadding(TelegyouUi.dp(18), TelegyouUi.dp(16), TelegyouUi.dp(18), TelegyouUi.dp(16));
        if (m3) {
            android.graphics.drawable.GradientDrawable bg = new android.graphics.drawable.GradientDrawable();
            bg.setColor(pal.card);
            bg.setCornerRadius(TelegyouUi.dp(20));
            tile.setBackground(bg);
        } else {
            tile.setBackground(TelegyouUi.glass(20));
        }
        tile.addView(TelegyouUi.text(c, title, 16, m3 ? pal.onSurface : Color.WHITE, true));
        android.widget.TextView sub = TelegyouUi.text(c, subtitle, 13, m3 ? pal.onSurfaceVariant : 0xB3FFFFFF, false);
        LinearLayout.LayoutParams lp = TelegyouUi.matchWrap();
        lp.topMargin = TelegyouUi.dp(5);
        tile.addView(sub, lp);
        tile.setOnClickListener(v -> { TelegyouUi.tick(v); click.run(); });
        LinearLayout.LayoutParams outer = TelegyouUi.matchWrap();
        outer.leftMargin = TelegyouUi.dp(16);
        outer.rightMargin = TelegyouUi.dp(16);
        outer.topMargin = TelegyouUi.dp(10);
        tile.setLayoutParams(outer);
        return tile;
    }

    @Override
    protected void build(Context c, LinearLayout list) {
        list.addView(TelegyouUi.section(c, "Только на этом устройстве"));
        list.addView(TelegyouUi.note(c, "Локальные декоративные пресеты: они не меняют профиль Telegram, реальные NFT, подарки или настройки Premium и не отправляются другим пользователям."));
        list.addView(row(c, "Каталог подарков и NFT Telegram",
                TelegyouVisualGifts.enabled() ? TelegyouVisualGifts.title() : "Выбрать любой подарок или NFT локально",
                () -> presentFragment(new TelegyouVisualGiftsFragment())));
        list.addView(row(c, "Украшение аватара", "Локальная рамка для вашего профиля", () -> {
            int account = org.telegram.messenger.UserConfig.selectedAccount;
            String[] choices = TelegyouLocalAvatarDecoration.choices(TelegyouLocalAvatarDecoration.selected(account));
            org.telegram.ui.ActionBar.AlertDialog.Builder b = new org.telegram.ui.ActionBar.AlertDialog.Builder(getParentActivity());
            b.setTitle("Украшение аватара");
            b.setItems(choices, (d, which) -> {
                TelegyouLocalAvatarDecoration.select(account, which);
                if (getParentLayout() != null) getParentLayout().rebuildAllFragmentViews(false, false);
            });
            b.setNegativeButton("Отмена", null);
            showDialog(b.create());
        }));
        list.addView(row(c, "Значок возле ника", TelegyouVisualCustomization.NAME_STYLES[TelegyouVisualCustomization.nameStyle()], () -> {
            choose("Локальный стиль ника", TelegyouVisualCustomization.NAME_STYLES,
                    which -> {
                        TelegyouVisualCustomization.setNameStyle(which);
                        if (getParentLayout() != null) getParentLayout().rebuildAllFragmentViews(false, false);
                    });
        }));
        list.addView(row(c, "Свой emoji возле ника", TelegyouVisualCustomization.customEmoji().isEmpty()
                ? "Выбрать символ" : TelegyouVisualCustomization.customEmoji(), () -> {
            EditText input = new EditText(getParentActivity());
            input.setSingleLine(true);
            input.setInputType(InputType.TYPE_CLASS_TEXT);
            input.setHint("Например: ✨");
            input.setText(TelegyouVisualCustomization.customEmoji());
            org.telegram.ui.ActionBar.AlertDialog.Builder b = new org.telegram.ui.ActionBar.AlertDialog.Builder(getParentActivity());
            b.setTitle("Локальный emoji");
            b.setView(input);
            b.setPositiveButton("Сохранить", (d, which) -> {
                TelegyouVisualCustomization.setCustomEmoji(input.getText().toString());
                if (getParentLayout() != null) getParentLayout().rebuildAllFragmentViews(false, false);
            });
            b.setNegativeButton("Отмена", null);
            showDialog(b.create());
        }));
        String[] wallpaperChoices = new String[TelegyouVisualCustomization.WALLPAPERS.length + 1];
        wallpaperChoices[0] = "Тема Telegram";
        System.arraycopy(TelegyouVisualCustomization.WALLPAPERS, 0, wallpaperChoices, 1, TelegyouVisualCustomization.WALLPAPERS.length);
        int wallpaperSelection = TelegyouVisualCustomization.wallpaperStyle();
        String wallpaperLabel = wallpaperSelection < 0 ? wallpaperChoices[0] : wallpaperChoices[wallpaperSelection + 1];
        list.addView(row(c, "Локальный Premium-style фон чатов", wallpaperLabel, () -> {
            choose("Фон чатов · только у вас", wallpaperChoices, which -> {
                TelegyouVisualCustomization.setWallpaperStyle(which - 1);
                TelegyouVisualCustomization.applyLocalWallpaper();
            });
        }));
        list.addView(row(c, "Фон настроек Telegyou", TelegyouTheme.BG_NAMES[TelegyouTheme.bgIndex()], () -> {
            choose("Цветовая тема Telegyou", TelegyouTheme.BG_NAMES, which -> {
                TelegyouTheme.setBgIndex(which);
                org.telegram.ui.ActionBar.Theme.refreshThemeColors();
                if (getParentLayout() != null) getParentLayout().rebuildAllFragmentViews(false, false);
            });
        }));
    }
}
