package org.telegram.ui;

import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.NotificationCenter;
import org.telegram.messenger.TelegyouExpressive;
import org.telegram.messenger.TelegyouLang;
import org.telegram.messenger.UserConfig;
import org.telegram.tgnet.tl.TL_stars;
import org.telegram.ui.ActionBar.AlertDialog;
import org.telegram.ui.Stars.StarsController;

import java.util.ArrayList;
import java.util.Locale;

/** Choose any existing Telegram gift or NFT for local-only profile decoration. */
public class TelegyouVisualGiftsFragment extends TelegyouPage implements NotificationCenter.NotificationCenterDelegate {
    private LinearLayout rows;
    private String currentQuery = "";
    private final ArrayList<View> itemViews = new ArrayList<>();

    @Override
    protected String pageTitle() {
        return TelegyouLang.t("Каталог подарков и NFT");
    }

    @Override
    public boolean onFragmentCreate() {
        boolean created = super.onFragmentCreate();
        NotificationCenter.getInstance(UserConfig.selectedAccount).addObserver(this, NotificationCenter.starGiftsLoaded);
        return created;
    }

    @Override
    public void onFragmentDestroy() {
        NotificationCenter.getInstance(UserConfig.selectedAccount).removeObserver(this, NotificationCenter.starGiftsLoaded);
        super.onFragmentDestroy();
    }

    @Override
    public void didReceivedNotification(int id, int account, Object... args) {
        if (id == NotificationCenter.starGiftsLoaded && rows != null && account == UserConfig.selectedAccount) {
            AndroidUtilities.runOnUIThread(() -> {
                Context context = getParentActivity();
                if (context != null && rows != null) populate(context);
            });
        }
    }

    @Override
    protected void build(Context context, LinearLayout list) {
        boolean m3 = TelegyouExpressive.design();
        TelegyouExpressive.Palette pal = TelegyouExpressive.palette();

        TextView note = TelegyouUi.note(context,
                "Украшение хранится и отображается только на вашем устройстве. Реальные подарки и профиль Telegram не изменяются, Premium не нужен.");
        TelegyouKit.add(list, note, 8);

        if (TelegyouVisualGifts.enabled()) {
            TextView current = row(context, "Активно: " + TelegyouVisualGifts.title() + " · нажмите, чтобы убрать");
            current.setTextColor(m3 ? pal.primary : 0xFFFFD57A);
            current.setOnClickListener(v -> {
                TelegyouUi.tick(v);
                TelegyouVisualGifts.clear();
                rebuild();
            });
            TelegyouKit.add(list, current, 8);
        }

        // M3 search bar for quick filtering across gifts & NFTs
        LinearLayout searchWrap = new LinearLayout(context);
        searchWrap.setOrientation(LinearLayout.HORIZONTAL);
        searchWrap.setGravity(Gravity.CENTER_VERTICAL);
        searchWrap.setPadding(AndroidUtilities.dp(14), AndroidUtilities.dp(4), AndroidUtilities.dp(14), AndroidUtilities.dp(4));
        if (m3) {
            GradientDrawable bg = new GradientDrawable();
            bg.setColor(pal.surfaceContainerHigh);
            bg.setCornerRadius(AndroidUtilities.dp(24));
            searchWrap.setBackground(bg);
        } else {
            searchWrap.setBackground(TelegyouUi.glass(20));
        }
        TelegyouUi.Icon icon = new TelegyouUi.Icon(context, TelegyouExpressive.SVG_SEARCH, m3 ? pal.primary : 0xCCFFFFFF);
        searchWrap.addView(icon, new LinearLayout.LayoutParams(AndroidUtilities.dp(20), AndroidUtilities.dp(20)));
        EditText search = new EditText(context);
        search.setSingleLine(true);
        search.setTextSize(15);
        search.setTextColor(m3 ? pal.onSurface : Color.WHITE);
        search.setHintTextColor(m3 ? pal.onSurfaceVariant : 0x99FFFFFF);
        search.setHint(TelegyouLang.t("Поиск подарка или NFT"));
        search.setText(currentQuery);
        search.setPadding(AndroidUtilities.dp(10), AndroidUtilities.dp(10), AndroidUtilities.dp(8), AndroidUtilities.dp(10));
        search.setBackground(null);
        searchWrap.addView(search, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        LinearLayout.LayoutParams slp = TelegyouUi.matchWrap();
        slp.leftMargin = AndroidUtilities.dp(16);
        slp.rightMargin = AndroidUtilities.dp(16);
        slp.bottomMargin = AndroidUtilities.dp(8);
        list.addView(searchWrap, slp);

        search.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) { }
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                currentQuery = s == null ? "" : s.toString();
                applyFilter();
            }
            @Override public void afterTextChanged(Editable s) { }
        });

        TextView refresh = row(context, "Обновить список подарков");
        refresh.setOnClickListener(v -> {
            TelegyouUi.tick(v);
            StarsController.getInstance(UserConfig.selectedAccount).loadStarGifts();
            populate(context);
        });
        TelegyouKit.add(list, refresh, 8);

        rows = new LinearLayout(context);
        rows.setOrientation(LinearLayout.VERTICAL);
        TelegyouKit.add(list, rows, 4);

        StarsController.getInstance(UserConfig.selectedAccount).loadStarGifts();
        populate(context);
    }

    private TextView row(Context c, String text) {
        boolean m3 = TelegyouExpressive.design();
        TelegyouExpressive.Palette pal = TelegyouExpressive.palette();
        TextView view = new TextView(c);
        view.setText(text);
        view.setTextColor(m3 ? pal.onSurface : Color.WHITE);
        view.setTextSize(15);
        view.setGravity(Gravity.CENTER_VERTICAL);
        view.setPadding(AndroidUtilities.dp(16), AndroidUtilities.dp(14), AndroidUtilities.dp(16), AndroidUtilities.dp(14));
        if (m3) {
            GradientDrawable gd = new GradientDrawable();
            gd.setColor(pal.card);
            gd.setCornerRadius(AndroidUtilities.dp(18));
            view.setBackground(gd);
        } else {
            view.setBackground(TelegyouUi.glass(18));
        }
        return view;
    }

    private void applyFilter() {
        String q = currentQuery == null ? "" : currentQuery.trim().toLowerCase(Locale.ROOT);
        for (int i = 0; i < itemViews.size(); i++) {
            View v = itemViews.get(i);
            Object tag = v.getTag();
            String hay = tag instanceof String ? (String) tag : "";
            v.setVisibility(q.isEmpty() || hay.contains(q) ? View.VISIBLE : View.GONE);
        }
    }

    private void populate(Context c) {
        if (rows == null) {
            return;
        }
        boolean m3 = TelegyouExpressive.design();
        TelegyouExpressive.Palette pal = TelegyouExpressive.palette();
        rows.removeAllViews();
        itemViews.clear();
        StarsController sc = StarsController.getInstance(UserConfig.selectedAccount);

        long selfId = UserConfig.getInstance(UserConfig.selectedAccount).getClientUserId();
        StarsController.GiftsList ownedGifts = sc.getProfileGiftsList(selfId);
        int ownedCount = 0;
        if (ownedGifts != null && ownedGifts.gifts != null) {
            for (TL_stars.SavedStarGift saved : ownedGifts.gifts) {
                if (saved != null && saved.gift instanceof TL_stars.TL_starGiftUnique) {
                    final TL_stars.TL_starGiftUnique nft = (TL_stars.TL_starGiftUnique) saved.gift;
                    final String title = (nft.title == null || nft.title.length() == 0 ? "NFT" : nft.title)
                            + (nft.slug != null && nft.slug.length() > 0 ? " · NFT " + nft.slug : " · NFT");
                    addGiftRow(c, title);
                    ownedCount++;
                }
            }
        }

        ArrayList<TL_stars.StarGift> gifts = sc.sortedGifts;
        int count = gifts != null ? Math.min(gifts.size(), 120) : 0;
        for (int i = 0; i < count; i++) {
            final TL_stars.StarGift gift = gifts.get(i);
            if (gift == null) {
                continue;
            }
            final String title = (gift.title == null || gift.title.length() == 0 ? "Подарок #" + gift.id : gift.title)
                    + (gift.slug != null && gift.slug.length() > 0 ? " · NFT" : "");
            addGiftRow(c, title);
        }

        if (count == 0 && ownedCount == 0) {
            LinearLayout loading = new LinearLayout(c);
            loading.setOrientation(LinearLayout.VERTICAL);
            loading.setGravity(Gravity.CENTER_HORIZONTAL);
            loading.setPadding(TelegyouUi.dp(16), TelegyouUi.dp(22), TelegyouUi.dp(16), TelegyouUi.dp(22));
            TelegyouM3LoadingView morph = new TelegyouM3LoadingView(c);
            loading.addView(morph, new LinearLayout.LayoutParams(AndroidUtilities.dp(52), AndroidUtilities.dp(52)));
            TextView empty = TelegyouUi.text(c, "Каталог загружается из Telegram. Если список не появился, нажмите «Обновить список подарков».",
                    14, m3 ? pal.onSurfaceVariant : 0xB3FFFFFF, false);
            empty.setGravity(Gravity.CENTER);
            LinearLayout.LayoutParams labelLp = TelegyouUi.matchWrap();
            labelLp.topMargin = AndroidUtilities.dp(10);
            loading.addView(empty, labelLp);
            rows.addView(loading, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        }
        applyFilter();
    }

    private void addGiftRow(Context c, final String title) {
        TextView item = row(c, title);
        item.setTag(title.toLowerCase(Locale.ROOT));
        item.setOnClickListener(v -> {
            TelegyouUi.tick(v);
            configure(c, title);
        });
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = AndroidUtilities.dp(6);
        rows.addView(item, lp);
        itemViews.add(item);
    }

    private void configure(Context c, final String title) {
        EditText description = new EditText(c);
        description.setSingleLine(true);
        description.setTextSize(16);
        description.setHint(TelegyouLang.t("Подпись рядом с украшением (необязательно)"));
        description.setText(TelegyouVisualGifts.title().equals(title) ? TelegyouVisualGifts.description() : "");
        AlertDialog.Builder builder = new AlertDialog.Builder(getParentActivity());
        builder.setTitle(title);
        builder.setMessage("Укажите подпись, которая будет видна рядом с украшением только на вашем устройстве.");
        builder.setView(description);
        builder.setNegativeButton(TelegyouLang.t("Отмена"), null);
        builder.setPositiveButton(TelegyouLang.t("Далее"), (dialog, which) -> choosePlacement(c, title, description.getText().toString()));
        showDialog(builder.create());
    }

    private void choosePlacement(Context c, final String title, final String description) {
        final String[] options = {"Возле ника", "Вокруг аватарки", "Возле ника и вокруг аватарки"};
        final String[] keys = {"name", "avatar", "both"};
        AlertDialog.Builder builder = new AlertDialog.Builder(getParentActivity());
        builder.setTitle("Где показать украшение?");
        builder.setItems(options, (dialog, which) -> {
            TelegyouVisualGifts.save(title, description, keys[which]);
            if (getParentLayout() != null) {
                getParentLayout().rebuildAllFragmentViews(false, false);
            }
            rebuild();
        });
        builder.setNegativeButton(TelegyouLang.t("Отмена"), null);
        showDialog(builder.create());
    }
}
