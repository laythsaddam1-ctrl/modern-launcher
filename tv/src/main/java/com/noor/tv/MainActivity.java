package com.noor.tv;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.*;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.icu.util.IslamicCalendar;
import android.os.*;
import android.provider.Settings;
import android.view.*;
import android.widget.*;

import java.text.SimpleDateFormat;
import java.util.*;

public class MainActivity extends Activity {
    private static final String[] CITIES = {"بغداد", "البصرة", "الموصل", "أربيل", "النجف", "كربلاء", "الأنبار (الرمادي)", "كركوك", "الناصرية", "العمارة", "الديوانية", "الحلة", "الكوت", "السماوة", "بعقوبة", "تكريت", "دهوك", "السليمانية", "مكة المكرمة", "المدينة المنورة"};
    private static final double[][] COORDS = {{33.31, 44.37}, {30.51, 47.78}, {36.34, 43.13}, {36.19, 44.01}, {32.00, 44.33}, {32.62, 44.02}, {33.43, 43.30}, {35.47, 44.39}, {31.05, 46.26}, {31.84, 47.14}, {31.99, 44.93}, {32.48, 44.43}, {32.51, 45.82}, {31.31, 45.28}, {33.75, 44.64}, {34.61, 43.68}, {36.87, 42.99}, {35.56, 45.44}, {21.42, 39.83}, {24.47, 39.61}};
    private static final String[] PRAYERS = {"الفجر", "الشروق", "الظهر", "العصر", "المغرب", "العشاء"};
    private static final String[] HIJRI = {"محرم", "صفر", "ربيع الأول", "ربيع الآخر", "جمادى الأولى", "جمادى الآخرة", "رجب", "شعبان", "رمضان", "شوال", "ذو القعدة", "ذو الحجة"};
    private static final String[] HADITH = {
        "«أحبُّ الأعمال إلى الله أدومُها وإن قلَّ» — متفق عليه",
        "«الكلمة الطيبة صدقة» — متفق عليه",
        "«تبسُّمك في وجه أخيك لك صدقة» — رواه الترمذي",
        "«الطُّهور شطر الإيمان» — رواه مسلم",
        "«من لا يشكر الناس لا يشكر الله» — رواه الترمذي"};
    private static final String[] DUAS = {
        "﴿رَبَّنَا آتِنَا فِي الدُّنْيَا حَسَنَةً وَفِي الْآخِرَةِ حَسَنَةً وَقِنَا عَذَابَ النَّارِ﴾",
        "﴿رَبِّ اشْرَحْ لِي صَدْرِي ۝ وَيَسِّرْ لِي أَمْرِي﴾",
        "اللهم إنك عفوٌّ تحب العفو فاعفُ عني",
        "يا مقلِّب القلوب ثبِّت قلبي على دينك",
        "اللهم إني أسألك الهدى والتقى والعفاف والغنى"};
    private static final int GOLD = 0xFFF2C76B, CARD = 0x55000000;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private final TextView[] prayerViews = new TextView[6];
    private SharedPreferences prefs;
    private SkyView sky, quietSky;
    private TextView clock, date, countdown, hadith, quietClock, quietDate, quietPrayer, quietDua;
    private AnalogClock quietAnalog;
    private LinearLayout quietPanel;
    private LinearLayout apps, main;
    private FrameLayout root, quiet;
    private Button quietButton;
    private long sleepAt;

    private final Runnable tick = new Runnable() {
        @Override public void run() {
            refresh();
            handler.postDelayed(this, 1000);
        }
    };

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        prefs = getSharedPreferences("noor", MODE_PRIVATE);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        build();
    }

    @Override protected void onResume() {
        super.onResume();
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_FULLSCREEN
                | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY);
        loadApps();
        handler.removeCallbacks(tick);
        tick.run();
    }

    @Override protected void onPause() {
        super.onPause();
        handler.removeCallbacks(tick);
    }

    @Override protected void onNewIntent(Intent i) {
        super.onNewIntent(i);
        closeQuiet();
    }

    @Override public void onBackPressed() {
        closeQuiet(); // a home screen never exits
    }

    private int dp(int v) { return Math.round(v * getResources().getDisplayMetrics().density); }

    private TextView text(int sp, int color) {
        TextView t = new TextView(this);
        t.setTextSize(sp);
        t.setTextColor(color);
        return t;
    }

    private TextView centered(int sp, int color) {
        TextView t = text(sp, color);
        t.setGravity(Gravity.CENTER);
        t.setShadowLayer(dp(4), 0, dp(1), 0xCC000000);
        t.setPadding(0, dp(6), 0, 0);
        quietPanel.addView(t, new LinearLayout.LayoutParams(-1, -2));
        return t;
    }

    private GradientDrawable shape(int fill, int stroke) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(fill);
        g.setCornerRadius(dp(12));
        g.setStroke(dp(2), stroke);
        return g;
    }

    private void focusable(View v) {
        v.setFocusable(true);
        v.setClickable(true);
        v.setBackground(shape(CARD, Color.TRANSPARENT));
        v.setOnFocusChangeListener((view, on) -> {
            view.setBackground(shape(on ? 0x99000000 : CARD, on ? GOLD : Color.TRANSPARENT));
            view.animate().scaleX(on ? 1.08f : 1f).scaleY(on ? 1.08f : 1f).setDuration(120).start();
        });
    }

    private Button button(String label, Runnable action) {
        Button b = new Button(this);
        b.setText(label);
        b.setTextColor(Color.WHITE);
        b.setTextSize(14);
        b.setAllCaps(false);
        b.setStateListAnimator(null);
        focusable(b);
        b.setOnClickListener(v -> action.run());
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-2, dp(44));
        lp.setMargins(dp(6), 0, dp(6), 0);
        b.setLayoutParams(lp);
        b.setPadding(dp(16), 0, dp(16), 0);
        return b;
    }

    private LinearLayout row() {
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.HORIZONTAL);
        l.setGravity(Gravity.CENTER_VERTICAL);
        l.setClipChildren(false);
        l.setClipToPadding(false);
        return l;
    }

    private void build() {
        root = new FrameLayout(this);
        root.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        sky = new SkyView(this);
        root.addView(sky);

        main = new LinearLayout(this);
        main.setOrientation(LinearLayout.VERTICAL);
        main.setPadding(dp(40), dp(20), dp(40), dp(20));
        main.setClipChildren(false);
        root.addView(main);

        LinearLayout top = row();
        LinearLayout when = new LinearLayout(this);
        when.setOrientation(LinearLayout.VERTICAL);
        clock = text(52, Color.WHITE);
        date = text(15, 0xDDFFFFFF);
        when.addView(clock);
        when.addView(date);
        top.addView(when, new LinearLayout.LayoutParams(0, -2, 1));
        quietButton = button("لحظة هدوء", this::openQuiet);
        top.addView(quietButton);
        top.addView(button("إعدادات نور", this::openOptions));
        top.addView(button("إعدادات التلفاز", () -> open(new Intent(Settings.ACTION_SETTINGS))));
        top.addView(button("الواجهة الأصلية", this::openOriginalHome));
        main.addView(top);

        countdown = text(18, GOLD);
        countdown.setPadding(0, dp(12), 0, dp(8));
        main.addView(countdown);

        LinearLayout prayers = row();
        for (int i = 0; i < 6; i++) {
            prayerViews[i] = text(16, Color.WHITE);
            prayerViews[i].setGravity(Gravity.CENTER);
            prayerViews[i].setPadding(0, dp(8), 0, dp(8));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, -2, 1);
            lp.setMargins(dp(4), 0, dp(4), 0);
            prayers.addView(prayerViews[i], lp);
        }
        main.addView(prayers);

        hadith = text(20, Color.WHITE);
        hadith.setGravity(Gravity.CENTER);
        main.addView(hadith, new LinearLayout.LayoutParams(-1, 0, 1));

        HorizontalScrollView scroll = new HorizontalScrollView(this);
        scroll.setClipChildren(false);
        scroll.setHorizontalScrollBarEnabled(false);
        apps = row();
        apps.setPadding(dp(8), dp(10), dp(8), dp(10));
        scroll.addView(apps);
        main.addView(scroll);

        quiet = new FrameLayout(this);
        quietSky = new SkyView(this);
        quiet.addView(quietSky);
        quietPanel = new LinearLayout(this);
        quietPanel.setOrientation(LinearLayout.VERTICAL);
        quietPanel.setGravity(Gravity.CENTER);
        quietPanel.setPadding(dp(40), dp(16), dp(40), dp(16));
        quietAnalog = new AnalogClock(this);
        quietPanel.addView(quietAnalog, new LinearLayout.LayoutParams(dp(220), dp(220)));
        quietClock = centered(34, Color.WHITE);
        quietDate = centered(17, 0xEEFFFFFF);
        quietPrayer = centered(20, GOLD);
        quietDua = centered(22, Color.WHITE);
        quiet.addView(quietPanel);
        quiet.setFocusable(true);
        quiet.setClickable(true);
        quiet.setOnClickListener(v -> closeQuiet());
        quiet.setVisibility(View.GONE);
        root.addView(quiet);
        setContentView(root);
    }

    private void refresh() {
        int city = prefs.getInt("city", 0);
        TimeZone zone = TimeZone.getTimeZone(city >= 18 ? "Asia/Riyadh" : "Asia/Baghdad");
        Calendar now = new GregorianCalendar(zone, Locale.US);
        Locale ar = new Locale("ar", "IQ");

        SimpleDateFormat time = new SimpleDateFormat("h:mm", Locale.US);
        time.setTimeZone(zone);
        SimpleDateFormat day = new SimpleDateFormat("EEEE d MMMM yyyy", ar);
        day.setTimeZone(zone);
        String clockText = time.format(now.getTime());

        android.icu.util.TimeZone icuZone = android.icu.util.TimeZone.getTimeZone(zone.getID());
        IslamicCalendar h = new IslamicCalendar(icuZone);
        h.setCalculationType(IslamicCalendar.CalculationType.ISLAMIC_UMALQURA);
        h.setTimeInMillis(now.getTimeInMillis() + prefs.getInt("hijri", 0) * 86400000L);
        int hm = h.get(android.icu.util.Calendar.MONTH);
        int hd = h.get(android.icu.util.Calendar.DAY_OF_MONTH);

        clock.setText(clockText);
        String dateText = day.format(now.getTime()) + "  •  " + hd + " " + HIJRI[hm] + " "
                + h.get(android.icu.util.Calendar.YEAR) + " هـ  •  " + CITIES[city];
        if (now.get(Calendar.YEAR) < 2025) dateText += "\nتاريخ التلفاز غلط، صححه من الإعدادات حتى تنضبط المواقيت";
        date.setText(dateText);

        double tz = zone.getOffset(now.getTimeInMillis()) / 3600000.0;
        int[] t = Prayer.times(now.get(Calendar.YEAR), now.get(Calendar.MONTH) + 1,
                now.get(Calendar.DAY_OF_MONTH), COORDS[city][0], COORDS[city][1], tz, prefs.getInt("method", 0));
        int minute = now.get(Calendar.HOUR_OF_DAY) * 60 + now.get(Calendar.MINUTE);
        int next = -1;
        for (int i = 0; i < 6; i++) if (i != 1 && t[i] > minute) { next = i; break; }
        int shown = next < 0 ? 0 : next;
        int left = next < 0 ? t[0] + 1440 - minute : t[next] - minute;
        countdown.setText("صلاة " + PRAYERS[shown] + " بعد " + (left >= 60 ? (left / 60) + " ساعة و " : "") + (left % 60) + " دقيقة");

        for (int i = 0; i < 6; i++) {
            int h12 = (t[i] / 60) % 12;
            prayerViews[i].setText(PRAYERS[i] + "\n" + String.format(Locale.US, "%d:%02d", h12 == 0 ? 12 : h12, t[i] % 60));
            prayerViews[i].setBackground(shape(i == shown ? 0xCC8A6A2A : CARD, i == shown ? GOLD : Color.TRANSPARENT));
        }

        boolean eid = (hm == 9 && hd <= 3) || (hm == 11 && hd >= 10 && hd <= 13);
        hadith.setText(eid ? "عيدكم مبارك" : HADITH[(now.get(Calendar.MINUTE) / 5) % HADITH.length]);

        int phase = minute < t[0] || minute >= t[5] ? SkyView.NIGHT
                : minute < t[1] ? SkyView.DAWN : minute < t[4] - 45 ? SkyView.DAY : SkyView.DUSK;
        sky.set(phase, hm == 8);
        quietSky.set(phase, hm == 8);

        boolean asleep = sleepAt > 0 && SystemClock.elapsedRealtime() >= sleepAt;
        quietClock.setText(clockText);
        quietDate.setText(day.format(now.getTime()) + "\n" + hd + " " + HIJRI[hm] + " "
                + h.get(android.icu.util.Calendar.YEAR) + " هـ");
        int at = t[shown];
        int at12 = (at / 60) % 12;
        quietPrayer.setText("الصلاة التالية: " + PRAYERS[shown] + " " + String.format(Locale.US, "%d:%02d", at12 == 0 ? 12 : at12, at % 60)
                + "  •  " + countdown.getText().toString().substring(countdown.getText().toString().indexOf("بعد")));
        quietDua.setText(DUAS[now.get(Calendar.MINUTE) % DUAS.length]);
        quietAnalog.set(now.get(Calendar.HOUR), now.get(Calendar.MINUTE), now.get(Calendar.SECOND));
        quietPanel.setVisibility(asleep ? View.INVISIBLE : View.VISIBLE);
        quietSky.setVisibility(asleep ? View.INVISIBLE : View.VISIBLE);
        quiet.setBackgroundColor(Color.BLACK);
        if (asleep) getWindow().clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
    }

    private static final String[] YOUTUBE = {"com.google.android.youtube.tv", "com.google.android.youtube"};

    private Map<String, ResolveInfo> installed() {
        PackageManager pm = getPackageManager();
        Map<String, ResolveInfo> found = new LinkedHashMap<>();
        for (String category : new String[]{Intent.CATEGORY_LEANBACK_LAUNCHER, Intent.CATEGORY_LAUNCHER}) {
            Intent i = new Intent(Intent.ACTION_MAIN).addCategory(category);
            for (ResolveInfo r : pm.queryIntentActivities(i, 0)) {
                String pkg = r.activityInfo.packageName;
                if (!pkg.equals(getPackageName()) && !found.containsKey(pkg)) found.put(pkg, r);
            }
        }
        return found;
    }

    /** Until the user chooses, preinstalled system apps are hidden, except the useful ones. */
    private Set<String> hidden(Map<String, ResolveInfo> found) {
        Set<String> saved = prefs.getStringSet("hidden", null);
        if (saved != null) return new HashSet<>(saved);
        Set<String> result = new HashSet<>();
        for (Map.Entry<String, ResolveInfo> e : found.entrySet()) {
            String pkg = e.getKey().toLowerCase(Locale.US);
            boolean system = (e.getValue().activityInfo.applicationInfo.flags & ApplicationInfo.FLAG_SYSTEM) != 0;
            boolean useful = pkg.contains("youtube") || pkg.contains("vending") || pkg.contains("netflix")
                    || pkg.contains("file") || pkg.contains("explorer") || pkg.contains("media") || pkg.contains("browser");
            if (system && !useful) result.add(e.getKey());
        }
        return result;
    }

    private void loadApps() {
        PackageManager pm = getPackageManager();
        Map<String, ResolveInfo> found = installed();
        Set<String> hidden = hidden(found);
        View focused = apps.getFocusedChild();
        int index = focused == null ? 0 : apps.indexOfChild(focused);
        apps.removeAllViews();

        String youtube = null;
        for (String pkg : YOUTUBE) if (found.containsKey(pkg)) { youtube = pkg; break; }
        if (youtube != null) apps.addView(youtubeCard(found.get(youtube)));

        for (Map.Entry<String, ResolveInfo> e : found.entrySet()) {
            if (e.getKey().equals(youtube) || hidden.contains(e.getKey())) continue;
            ResolveInfo r = e.getValue();
            LinearLayout card = card(150);
            Drawable banner = r.activityInfo.loadBanner(pm);
            ImageView image = new ImageView(this);
            if (banner != null) {
                image.setImageDrawable(banner);
                image.setScaleType(ImageView.ScaleType.FIT_CENTER);
                card.addView(image, new LinearLayout.LayoutParams(dp(138), dp(78)));
            } else {
                image.setImageDrawable(r.loadIcon(pm));
                card.addView(image, new LinearLayout.LayoutParams(dp(46), dp(46)));
                card.addView(label(r.loadLabel(pm), 13));
            }
            card.setContentDescription(r.loadLabel(pm));
            card.setOnClickListener(v -> open(launch(r)));
            card.setOnLongClickListener(v -> { confirmHide(e.getKey(), r.loadLabel(pm)); return true; });
            apps.addView(card);
        }
        if (apps.getChildCount() > 0) apps.getChildAt(Math.max(0, Math.min(index, apps.getChildCount() - 1))).requestFocus();
    }

    private Intent launch(ResolveInfo r) {
        return new Intent(Intent.ACTION_MAIN)
                .setClassName(r.activityInfo.packageName, r.activityInfo.name)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
    }

    private LinearLayout card(int width) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setGravity(Gravity.CENTER);
        focusable(card);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(dp(width), dp(92));
        lp.setMargins(dp(8), 0, dp(8), 0);
        card.setLayoutParams(lp);
        return card;
    }

    private TextView label(CharSequence value, int sp) {
        TextView t = text(sp, Color.WHITE);
        t.setText(value);
        t.setSingleLine(true);
        t.setGravity(Gravity.CENTER);
        t.setPadding(dp(8), dp(4), dp(8), 0);
        return t;
    }

    /** Large red shortcut, always first. */
    private View youtubeCard(ResolveInfo r) {
        LinearLayout card = card(190);
        GradientDrawable red = shape(0xFFCC0000, Color.TRANSPARENT);
        card.setBackground(red);
        card.setOnFocusChangeListener((view, on) -> {
            view.setBackground(shape(0xFFCC0000, on ? GOLD : Color.TRANSPARENT));
            view.animate().scaleX(on ? 1.08f : 1f).scaleY(on ? 1.08f : 1f).setDuration(120).start();
        });
        card.addView(label("▶  YouTube", 24));
        card.setOnClickListener(v -> open(launch(r)));
        return card;
    }

    private void confirmHide(String pkg, CharSequence name) {
        new AlertDialog.Builder(this).setTitle("إخفاء " + name + "؟")
                .setPositiveButton("إخفاء", (d, w) -> {
                    Set<String> set = hidden(installed());
                    set.add(pkg);
                    prefs.edit().putStringSet("hidden", set).apply();
                    loadApps();
                })
                .setNegativeButton("إلغاء", null).show();
    }

    private void chooseApps() {
        Map<String, ResolveInfo> found = installed();
        Set<String> hidden = hidden(found);
        List<String> packages = new ArrayList<>(found.keySet());
        CharSequence[] names = new CharSequence[packages.size()];
        boolean[] visible = new boolean[packages.size()];
        for (int i = 0; i < packages.size(); i++) {
            names[i] = found.get(packages.get(i)).loadLabel(getPackageManager());
            visible[i] = !hidden.contains(packages.get(i));
        }
        new AlertDialog.Builder(this).setTitle("التطبيقات الظاهرة")
                .setMultiChoiceItems(names, visible, (d, i, on) -> visible[i] = on)
                .setPositiveButton("حفظ", (d, w) -> {
                    Set<String> set = new HashSet<>();
                    for (int i = 0; i < packages.size(); i++) if (!visible[i]) set.add(packages.get(i));
                    prefs.edit().putStringSet("hidden", set).apply();
                    loadApps();
                })
                .setNegativeButton("إلغاء", null).show();
    }

    private void open(Intent i) {
        try {
            startActivity(i);
        } catch (ActivityNotFoundException | SecurityException e) {
            Toast.makeText(this, "ما كدرت أفتحه", Toast.LENGTH_SHORT).show();
        }
    }

    private void openOriginalHome() {
        Intent home = new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME);
        for (ResolveInfo r : getPackageManager().queryIntentActivities(home, 0)) {
            String pkg = r.activityInfo.packageName;
            if (pkg.equals(getPackageName()) || pkg.equals("com.android.settings") || pkg.contains("projectivy")) continue;
            open(new Intent(home).setClassName(pkg, r.activityInfo.name).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
            return;
        }
        Toast.makeText(this, "ما لكيت الواجهة الأصلية", Toast.LENGTH_SHORT).show();
    }

    private void openOptions() {
        String[] items = {"المدينة", "طريقة حساب المواقيت", "تعديل التاريخ الهجري", "إظهار وإخفاء التطبيقات"};
        new AlertDialog.Builder(this).setItems(items, (d, which) -> {
            if (which == 0) choose("المدينة", CITIES, "city", 0);
            else if (which == 1) choose("طريقة الحساب", Prayer.METHOD_NAMES, "method", 0);
            else if (which == 3) chooseApps();
            else choose("التاريخ الهجري", new String[]{"ناقص يوم", "بدون تعديل", "زائد يوم"}, "hijri", -1);
        }).show();
    }

    private void choose(String title, String[] options, String key, int base) {
        new AlertDialog.Builder(this).setTitle(title)
                .setSingleChoiceItems(options, prefs.getInt(key, 0) - base, (d, which) -> {
                    prefs.edit().putInt(key, which + base).apply();
                    d.dismiss();
                    refresh();
                }).show();
    }

    private void openQuiet() {
        String[] items = {"بدون مؤقت", "تعتيم بعد ٣٠ دقيقة", "تعتيم بعد ساعة"};
        int[] minutes = {0, 30, 60};
        new AlertDialog.Builder(this).setTitle("لحظة هدوء").setItems(items, (d, which) -> {
            sleepAt = minutes[which] == 0 ? 0 : SystemClock.elapsedRealtime() + minutes[which] * 60000L;
            main.setVisibility(View.GONE);
            quiet.setVisibility(View.VISIBLE);
            quiet.requestFocus();
            refresh();
        }).show();
    }

    private void closeQuiet() {
        if (quiet.getVisibility() != View.VISIBLE) return;
        sleepAt = 0;
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        quiet.setVisibility(View.GONE);
        main.setVisibility(View.VISIBLE);
        quietButton.requestFocus();
    }
}
