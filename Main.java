package pl.pilote.panel;
import android.app.*;
import android.content.*;
import android.graphics.*;
import android.graphics.drawable.*;
import android.net.*;
import android.os.*;
import android.provider.Settings;
import android.view.*;
import android.webkit.*;
import android.widget.*;

public class Main extends Activity {
  static final int BG = 0xff0a151d, CARD = 0xff192c38, TEAL = 0xff79e6c5, WHITE = 0xfff3fafb,
                   MUTED = 0xffa4bdc8;
  FrameLayout root;
  WebView web;
  TextView status;
  String url;
  boolean bundled;
  SharedPreferences prefs;
  Handler timer = new Handler(Looper.getMainLooper());
  boolean failed, front;
  int attempts;
  int d(int n) {
    return Math.round(n * getResources().getDisplayMetrics().density);
  }
  GradientDrawable box(int color, int r) {
    GradientDrawable b = new GradientDrawable();
    b.setColor(color);
    b.setCornerRadius(d(r));
    return b;
  }
  TextView text(String s, int size, int color) {
    TextView v = new TextView(this);
    v.setText(s);
    v.setTextSize(size);
    v.setTextColor(color);
    v.setGravity(Gravity.CENTER);
    return v;
  }
  TextView button(String s, boolean main, Runnable action) {
    TextView v =
        text(s, main ? 24 : (getResources().getConfiguration().screenWidthDp < 690 ? 15 : 19),
            main ? BG : WHITE);
    v.setTypeface(Typeface.create("sans-serif-medium", 0));
    v.setBackground(new RippleDrawable(
        android.content.res.ColorStateList.valueOf(0x4479e6c5), box(main ? TEAL : CARD, 16), null));
    v.setPadding(d(12), 0, d(12), 0);
    v.setMinHeight(d(56));
    v.setOnClickListener(x -> action.run());
    return v;
  }
  void row(LinearLayout l, View v, int h, int gap) {
    LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, h < 0 ? h : d(h));
    p.topMargin = d(gap);
    l.addView(v, p);
  }
  void full() {
    getWindow().getDecorView().setSystemUiVisibility(5894);
  }
  public void onCreate(Bundle b) {
    super.onCreate(b);
    getWindow().setNavigationBarColor(BG);
    root = new FrameLayout(this);
    root.setBackgroundColor(BG);
    setContentView(root);
    prefs = getSharedPreferences("pilot", 0);
    url = prefs.getString("url", "");
    IntentFilter signals = new IntentFilter(Intent.ACTION_BATTERY_CHANGED);
    signals.addAction(USB_STATE);
    if (Build.VERSION.SDK_INT >= 33)
      registerReceiver(power, signals, Context.RECEIVER_NOT_EXPORTED);
    else
      registerReceiver(power, signals);
    home();
  }
  void home() {
    if (url.isEmpty())
      openPanel(false);
    else
      open();
  }
  void clear() {
    notifySaver(false);
    idle.removeCallbacks(darken);
    shade = null;
    timer.removeCallbacksAndMessages(null);
    root.removeAllViews();
    if (web != null) {
      web.stopLoading();
      web.destroy();
      web = null;
    }
    status = null;
    failed = false;
  }
  @Override
  public void onConfigurationChanged(android.content.res.Configuration config) {
    super.onConfigurationChanged(config);
    if (web == null)
      root.post(() -> {
        if (web == null && !isDestroyed())
          menu();
      });
  }
  void menu() {
    clear();
    full();
    ScrollView scroll = new ScrollView(this);
    scroll.setFillViewport(true);
    root.addView(scroll);
    LinearLayout outer = new LinearLayout(this);
    outer.setGravity(Gravity.CENTER);
    outer.setPadding(d(22), d(22), d(22), d(22));
    scroll.addView(outer);
    LinearLayout l = new LinearLayout(this);
    l.setOrientation(1);
    outer.addView(l, new LinearLayout.LayoutParams(-1, -2));
    ImageView icon = new ImageView(this);
    icon.setImageDrawable(getApplicationInfo().loadIcon(getPackageManager()));
    int height = getResources().getConfiguration().screenHeightDp;
    int tile = Math.max(56, Math.min(205, (height - 385) / (url.isEmpty() ? 3 : 4)));
    row(l, icon, Math.min(100, tile), 0);
    TextView brand = text("P I L O T E", 15, TEAL);
    brand.setLetterSpacing(.15f);
    row(l, brand, -2, 14);
    TextClock time = new TextClock(this);
    time.setTextSize(68);
    time.setTextColor(WHITE);
    time.setGravity(17);
    time.setTypeface(Typeface.create("sans-serif-light", 0));
    time.setFormat24Hour("HH:mm");
    time.setFormat12Hour("HH:mm");
    row(l, time, -2, 2);
    status = text("", 15, MUTED);
    row(l, status, -2, 2);
    refresh();
    row(l,
        button(
            tr("Panel kampera", "Camper panel", "Tableau de bord"), true, () -> openPanel(false)),
        tile, 18);
    row(l,
        button(tr("Demo  ·  bez połączenia", "Offline demo", "Démo hors ligne"), false,
            () -> openPanel(true)),
        tile, 10);
    if (!url.isEmpty())
      row(l, button(tr("Panel WWW", "Web panel", "Panneau web"), false, this::open), tile, 10);
    LinearLayout pair = new LinearLayout(this);
    row(l, pair, tile, 12);
    pair.addView(
        button(tr("Przeglądarka", "Browser", "Navigateur"), false,
            ()
                -> launch(new Intent(Intent.ACTION_MAIN)
                        .addCategory(Intent.CATEGORY_LAUNCHER)
                        .setClassName("org.lineageos.jelly", "org.lineageos.jelly.MainActivity")
                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))),
        new LinearLayout.LayoutParams(0, -1, 1));
    pair.addView(new Space(this), d(12), 1);
    pair.addView(button(tr("Aplikacje", "Apps", "Applications"), false, this::apps),
        new LinearLayout.LayoutParams(0, -1, 1));
    pair.addView(new Space(this), d(12), 1);
    pair.addView(button(tr("Ustawienia", "Settings", "Réglages"), false, this::settings),
        new LinearLayout.LayoutParams(0, -1, 1));
    row(l,
        text(url.isEmpty()
                ? tr("Opcjonalny adres WWW dodasz w ustawieniach.",
                      "Add a web address in Settings.",
                      "Ajoutez une adresse web dans les réglages.")
                : tr("Panel  ·  ", "Panel  ·  ", "Panneau  ·  ") + Uri.parse(url).getHost(),
            14, MUTED),
        -2, 18);
  }
  void refresh() {
    if (status == null)
      return;
    ConnectivityManager cm = getSystemService(ConnectivityManager.class);
    NetworkCapabilities n = cm.getNetworkCapabilities(cm.getActiveNetwork());
    String state = n == null ? tr("Brak sieci", "Offline", "Hors ligne")
        : n.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) ? "Wi-Fi"
        : n.hasTransport(NetworkCapabilities.TRANSPORT_VPN)  ? "VPN"
                                                             : tr("Sieć", "Network", "Réseau");
    status.setText(state + tr("    •    Bateria ", "    •    Battery ", "    •    Batterie ")
        + getSystemService(BatteryManager.class).getIntProperty(4) + "%");
    timer.removeCallbacks(tick);
    timer.postDelayed(tick, 5000);
  }
  Runnable tick = this::refresh;
  void launch(Intent i) {
    try {
      startActivity(i);
    } catch (Exception e) {
      Toast
          .makeText(this,
              tr("Nie można otworzyć aplikacji", "Unable to open app", "Ouverture impossible"), 0)
          .show();
    }
  }
  void apps() {
    android.content.pm.LauncherApps manager =
        getSystemService(android.content.pm.LauncherApps.class);
    android.os.UserHandle user = android.os.Process.myUserHandle();
    java.util.List<android.content.pm.LauncherActivityInfo> entries =
        new java.util.ArrayList<>(manager.getActivityList(null, user));
    entries.removeIf(a -> getPackageName().equals(a.getComponentName().getPackageName()));
    java.text.Collator order = java.text.Collator.getInstance();
    entries.sort((a, b) -> order.compare(a.getLabel().toString(), b.getLabel().toString()));
    Dialog sheet = new Dialog(this, android.R.style.Theme_Material_NoActionBar_Fullscreen);
    LinearLayout list = new LinearLayout(this);
    list.setOrientation(LinearLayout.VERTICAL);
    list.setBackgroundColor(BG);
    list.setPadding(d(18), d(8), d(18), d(14));
    row(list, text(tr("Aplikacje", "Apps", "Applications"), 25, WHITE), 60, 0);
    GridLayout grid = new GridLayout(this);
    int cols = Math.max(2, Math.min(5, getResources().getConfiguration().screenWidthDp / 170));
    grid.setColumnCount(cols);
    for (android.content.pm.LauncherActivityInfo info : entries) {
      ComponentName target = info.getComponentName();
      TextView v = button(info.getLabel().toString(), false, () -> {
        sheet.dismiss();
        launch(Intent.makeMainActivity(target).addFlags(
            Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED));
      });
      Drawable icon = info.getBadgedIcon(0);
      if (icon != null) {
        icon.setBounds(0, 0, d(46), d(46));
        v.setCompoundDrawables(null, icon, null, null);
      }
      v.setCompoundDrawablePadding(d(8));
      v.setTextSize(16);
      v.setMaxLines(2);
      v.setPadding(d(4), d(12), d(4), d(10));
      GridLayout.LayoutParams lp = new GridLayout.LayoutParams();
      lp.width = 0;
      lp.height = d(120);
      lp.columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f);
      lp.setMargins(d(5), d(5), d(5), d(5));
      grid.addView(v, lp);
    }
    ScrollView scroll = new ScrollView(this);
    scroll.addView(grid);
    list.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));
    row(list, button(tr("Wróć do menu", "Back to menu", "Retour au menu"), true, sheet::dismiss),
        56, 10);
    sheet.setContentView(list);
    sheet.show();
  }
  String lang() {
    return prefs.getString("lang", "pl");
  }
  String tr(String pl, String en, String fr) {
    switch (lang()) {
      case "fr":
        return fr;
      case "en":
        return en;
      default:
        return pl;
    }
  }
  void language() {
    String[] codes = {"pl", "en", "fr"};
    new AlertDialog.Builder(this)
        .setTitle(tr("Język", "Language", "Langue"))
        .setSingleChoiceItems(new String[] {"Polski", "English", "Français"},
            java.util.Arrays.asList(codes).indexOf(lang()),
            (dialog, which) -> {
              prefs.edit().putString("lang", codes[which]).apply();
              dialog.dismiss();
              menu();
              settings();
            })
        .show();
  }
  void settings() {
    Dialog sheet = new Dialog(this, android.R.style.Theme_Material_NoActionBar_Fullscreen);
    ScrollView scroll = new ScrollView(this);
    scroll.setFillViewport(true);
    scroll.setBackgroundColor(BG);
    LinearLayout list = new LinearLayout(this);
    list.setOrientation(LinearLayout.VERTICAL);
    list.setPadding(d(22), d(12), d(22), d(22));
    scroll.addView(list);
    row(list, text(tr("Ustawienia Pilote", "Pilote settings", "Réglages de Pilote"), 26, WHITE), 64,
        0);
    String[] labels = {
        tr("Język", "Language", "Langue") + "  ·  " + lang().toUpperCase(java.util.Locale.ROOT),
        tr("Adres panelu WWW", "Web panel address", "Adresse du panneau web"),
        tr("Domyślny ekran główny", "Default home app", "Écran d’accueil par défaut"),
        tr("Sieć Wi-Fi", "Wi-Fi network", "Réseau Wi-Fi"),
        tr("Ustawienia Androida", "Android settings", "Paramètres Android"),
        tr("Informacje o aplikacji", "App info", "Infos sur l’application"),
        tr("Wybudzanie 2× na zasilaniu  ·  ", "Double tap when plugged in  ·  ",
            "Double toucher sur secteur  ·  ")
            + (prefs.getBoolean("saver", true) ? tr("wł.", "On", "Activé")
                                               : tr("wył.", "Off", "Désactivé")),
        tr("Wróć do menu", "Back to menu", "Retour au menu")};
    Runnable[] actions = {this::language, this::edit,
        ()
            -> launch(new Intent(Settings.ACTION_HOME_SETTINGS)),
        ()
            -> launch(new Intent(Settings.ACTION_WIFI_SETTINGS)),
        ()
            -> launch(new Intent(Settings.ACTION_SETTINGS)),
        ()
            -> launch(new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                Uri.parse("package:" + getPackageName()))),
        this::toggleSaver, () -> {}};
    for (int i = 0; i < labels.length; i++) {
      Runnable action = actions[i];
      LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, d(58), 1);
      lp.topMargin = d(10);
      list.addView(button(labels[i], i == labels.length - 1, () -> {
        sheet.dismiss();
        action.run();
      }), lp);
    }
    sheet.setContentView(scroll);
    sheet.show();
  }
  void toggleSaver() {
    prefs.edit().putBoolean("saver", !prefs.getBoolean("saver", true)).apply();
    settings();
  }
  void edit() {
    EditText input = new EditText(this);
    input.setSingleLine();
    input.setInputType(17);
    input.setHint("http://192.168.1.10:8080/");
    input.setText(url);
    input.setSelectAllOnFocus(true);
    AlertDialog a = new AlertDialog.Builder(this)
                        .setTitle(tr("Adres panelu kampera", "Camper panel address",
                            "Adresse du tableau de bord"))
                        .setMessage(tr("Podaj pełny adres z http:// lub https://. Używaj HTTP "
                                + "tylko w zaufanej sieci lokalnej.",
                            "Enter the full http:// or https:// address. Use HTTP only on a "
                                + "trusted local network.",
                            "Saisissez l’adresse complète avec http:// ou https://. Réservez HTTP "
                                + "à un réseau local de confiance."))
                        .setView(input)
                        .setPositiveButton(
                            tr("Zapisz i otwórz", "Save and open", "Enregistrer et ouvrir"), null)
                        .setNegativeButton(tr("Anuluj", "Cancel", "Annuler"), null)
                        .setNeutralButton(tr("Usuń adres", "Remove address", "Supprimer l’adresse"),
                            (q, i) -> save(""))
                        .show();
    a.getButton(-1).setOnClickListener(v -> {
      String s = input.getText().toString().trim();
      try {
        java.net.URI u = new java.net.URI(s);
        if (u.getHost() == null || u.getUserInfo() != null || u.getPort() > 65535
            || !("https".equalsIgnoreCase(u.getScheme())
                || "http".equalsIgnoreCase(u.getScheme())))
          throw new Exception();
      } catch (Exception e) {
        input.setError(tr("Sprawdź adres i protokół", "Check address and protocol",
            "Vérifiez l’adresse et le protocole"));
        return;
      }
      a.dismiss();
      save(s);
    });
  }
  void save(String s) {
    prefs.edit().putString("url", s).apply();
    url = s;
    home();
  }
  void open() {
    showPage(null);
  }
  void openPanel(boolean demo) {
    showPage(demo ? "demo" : "panel");
  }
  void showPage(String asset) {
    clear();
    bundled = asset != null;
    boolean demo = "demo".equals(asset);
    full();
    attempts = 0;
    web = new WebView(this);
    web.setBackgroundColor(BG);
    root.addView(web);
    WebSettings s = web.getSettings();
    s.setBlockNetworkLoads(demo);
    s.setJavaScriptEnabled(true);
    s.setDomStorageEnabled(true);
    s.setAllowFileAccess(false);
    s.setAllowContentAccess(false);
    s.setMediaPlaybackRequiresUserGesture(true);
    web.setWebChromeClient(new WebChromeClient());
    web.setWebViewClient(new WebViewClient() {
      public boolean shouldOverrideUrlLoading(WebView w, WebResourceRequest r) {
        String p = r.getUrl().getScheme();
        return bundled || !"http".equals(p) && !"https".equals(p);
      }
      public void onReceivedError(WebView w, WebResourceRequest r, WebResourceError e) {
        if (!bundled && w == web && r.isForMainFrame() && "GET".equals(r.getMethod()))
          offline();
      }
      public void onPageFinished(WebView w, String u) {
        if (w == web && bundled) {
          wifi();
          arm();
        }
        if (w == web && !failed)
          attempts = 0;
      }
    });
    TextView key = button("☰", false, this::menu);
    key.setContentDescription(tr("Menu Pilote", "Pilote menu", "Menu Pilote"));
    key.setAlpha(.84f);
    FrameLayout.LayoutParams p =
        new FrameLayout.LayoutParams(d(52), d(56), Gravity.END | Gravity.BOTTOM);
    p.setMargins(0, 0, d(12), d(12));
    if (!bundled)
      root.addView(key, p);
    key.setOnLongClickListener(v -> {
      p.gravity = Gravity.END
          | ((p.gravity & Gravity.VERTICAL_GRAVITY_MASK) == Gravity.BOTTOM ? Gravity.TOP
                                                                           : Gravity.BOTTOM);
      p.topMargin = d(12);
      v.setLayoutParams(p);
      return true;
    });
    if (!bundled) {
      web.loadUrl(url);
      return;
    }
    try (java.io.InputStream in = getAssets().open(asset + "-" + lang() + ".html");
        java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream()) {
      byte[] buf = new byte[16384];
      int count;
      while ((count = in.read(buf)) != -1) out.write(buf, 0, count);
      String base = demo ? "https://demo.pilote.invalid/" : "http://panel.pilote.invalid/";
      web.loadDataWithBaseURL(base, out.toString("UTF-8"), "text/html", "UTF-8", null);
    } catch (java.io.IOException e) {
      menu();
      Toast
          .makeText(this,
              tr("Nie można wczytać panelu", "Panel failed to load",
                  "Chargement du panneau impossible"),
              Toast.LENGTH_LONG)
          .show();
    }
  }
  void offline() {
    if (failed)
      return;
    failed = true;
    web.setVisibility(View.INVISIBLE);
    int seconds = Math.min(60, 5 << Math.min(4, attempts++));
    TextView retry = button(tr("Panel niedostępny  ·  Ponów teraz\nNastępna próba za ",
                                "Panel unavailable  ·  Retry now\nNext attempt in ",
                                "Panneau indisponible  ·  Réessayer\nNouvel essai dans ")
            + seconds + " s",
        false, this::reload);
    root.addView(retry, new FrameLayout.LayoutParams(-2, -2, 17));
    timer.postDelayed(() -> {
      if (front && failed)
        reload();
    }, seconds * 1000L);
  }
  void reload() {
    if (web == null || !failed)
      return;
    timer.removeCallbacksAndMessages(null);
    root.removeViewAt(2);
    web.setVisibility(View.VISIBLE);
    failed = false;
    web.loadUrl(url);
  }
  protected void onNewIntent(Intent i) {
    super.onNewIntent(i);
    if (shade != null) {
      reveal();
      return;
    }
    if (!front && web == null)
      menu();
    else if (web == null)
      home();
    else if (bundled)
      menu();
    else if (failed)
      reload();
    else if (!url.equals(web.getUrl()))
      web.loadUrl(url);
    full();
  }
  protected void onResume() {
    super.onResume();
    front = true;
    wifi();
    arm();
    full();
    refresh();
    if (web != null) {
      web.onResume();
      if (failed)
        reload();
    }
  }
  protected void onPause() {
    front = false;
    if (shade != null)
      reveal();
    idle.removeCallbacks(darken);
    timer.removeCallbacks(wifiTick);
    if (web != null)
      web.onPause();
    super.onPause();
  }
  public void onWindowFocusChanged(boolean f) {
    super.onWindowFocusChanged(f);
    if (f) {
      full();
      arm();
    }
  }
  public void onBackPressed() {
    if (shade != null) {
      reveal();
      return;
    }
    if (web != null) {
      if (!bundled && !failed && web.canGoBack() && !url.equals(web.getUrl()))
        web.goBack();
      else
        menu();
    } else if (!url.isEmpty())
      open();
    else
      moveTaskToBack(true);
  }
  // Hardware sleep remains under Android control. Only cover the plugged-in panel.
  final Handler idle = new Handler(Looper.getMainLooper());
  View shade;
  static final String USB_STATE = "android.hardware.usb.action.USB_STATE";
  boolean powered, plugged, usbConnected;
  final BroadcastReceiver power = new BroadcastReceiver() {
    public void onReceive(Context c, Intent i) {
      boolean wasPowered = powered;
      if (USB_STATE.equals(i.getAction()))
        usbConnected = i.getBooleanExtra("connected", false);
      else if (Intent.ACTION_BATTERY_CHANGED.equals(i.getAction()))
        plugged = i.getIntExtra(BatteryManager.EXTRA_PLUGGED, 0) != 0;
      powered = plugged || usbConnected;
      if (!powered)
        reveal();
      else if (!wasPowered)
        arm();
    }
  };
  final Runnable darken = () -> {
    if (!front || !hasWindowFocus() || !powered || web == null || !bundled || shade != null)
      return;
    shade = new View(this);
    shade.setBackgroundColor(Color.BLACK);
    shade.setKeepScreenOn(true);
    shade.setContentDescription(
        tr("Wygaszacz Pilote", "Pilote screen saver", "Économiseur Pilote"));
    GestureDetector taps = new GestureDetector(this, new GestureDetector.SimpleOnGestureListener() {
      public boolean onDown(MotionEvent e) {
        return true;
      }
      public boolean onDoubleTapEvent(MotionEvent e) {
        if (e.getActionMasked() == MotionEvent.ACTION_UP)
          reveal();
        return true;
      }
    });
    shade.setOnTouchListener((v, e) -> {
      taps.onTouchEvent(e);
      return true;
    });
    notifySaver(true);
    root.addView(shade, new FrameLayout.LayoutParams(-1, -1));
  };
  // Optional external profile monitor. No root calls or privileged commands in the app.
  void notifySaver(boolean on) {
    java.io.File flag = new java.io.File(getCacheDir(), "pilote-eco");
    if (on) {
      try (java.io.FileWriter out = new java.io.FileWriter(flag)) {
        out.write(android.os.Process.myPid() + "\n");
      } catch (java.io.IOException e) {
        android.util.Log.w("Pilote", "Profile unavailable", e);
      }
    } else if (flag.exists() && !flag.delete())
      android.util.Log.w("Pilote", "Cannot clear profile");
    if (web != null && bundled) {
      web.evaluateJavascript("if(window.piloteSaver)window.piloteSaver(" + on + ")", null);
      if (on)
        timer.removeCallbacks(wifiTick);
      else if (front)
        wifi();
    }
  }
  void arm() {
    idle.removeCallbacks(darken);
    if (front && powered && bundled && web != null && shade == null
        && prefs.getBoolean("saver", true)) {
      int ms =
          Settings.System.getInt(getContentResolver(), Settings.System.SCREEN_OFF_TIMEOUT, 60000);
      idle.postDelayed(darken, Math.max(5000, ms - 6000));
    }
  }
  void reveal() {
    if (shade != null) {
      root.removeView(shade);
      shade = null;
      notifySaver(false);
    }
    arm();
  }
  public void onUserInteraction() {
    super.onUserInteraction();
    if (shade == null)
      arm();
  }
  void wifi() {
    if (!bundled || web == null || !front || shade != null)
      return;
    ConnectivityManager cm = getSystemService(ConnectivityManager.class);
    boolean up = false;
    for (Network n : cm.getAllNetworks()) {
      NetworkCapabilities caps = cm.getNetworkCapabilities(n);
      if (caps != null && caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)
          && caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_NOT_VPN)) {
        up = true;
        break;
      }
    }
    web.evaluateJavascript("(function(){var w=document.getElementById('wifi');if(!w)return;"
            + "w.style.color='" + (up ? "#47e3c2" : "#ff976f") + "';"
            + "w.setAttribute('aria-label','"
            + (up ? tr("Wi-Fi połączone", "Wi-Fi connected", "Wi-Fi connecté")
                  : tr("Brak Wi-Fi", "No Wi-Fi", "Wi-Fi déconnecté"))
            + "');"
            + "document.getElementById('wifi-off').style.display='" + (up ? "none" : "block")
            + "';})()",
        null);
    timer.removeCallbacks(wifiTick);
    timer.postDelayed(wifiTick, 4000);
  }
  final Runnable wifiTick = this::wifi;
  protected void onDestroy() {
    unregisterReceiver(power);
    clear();
    super.onDestroy();
  }
}
