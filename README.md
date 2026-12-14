# Pilote Launcher 1.5.1

Polski · [English](README.en.md) · [Français](README.fr.md)

Z panelu wybierz **Wstecz → Ustawienia → Język**. Wybór Polski, English albo Français jest zapisywany lokalnie i obejmuje launcher, panel oraz demo. Aplikacje zewnętrzne zachowują własny język.

APK wymaga Androida 9 lub nowszego. Ekrany 1024 × 600 sprawdzono w Chromium na komputerze. Na Androidzie 4.4.2 można wypróbować demo-pl.html w zgodnej przeglądarce. Pliki HTML po budowie znajdziesz w build/browser. Panel korzysta z WebSocket. Nie zastępuje sprzętowego interfejsu USB, MCU ani CAN. Pozostaw oryginalny tablet podłączony do czasu potwierdzenia jego roli.

Pełnoekranowy ekran główny Androida dla panelu WWW w kamperze. Testowany na Samsungu SM-T710 z LineageOS 21 (Android 14). Nie wymaga roota. Skrót przeglądarki otwiera Jelly z LineageOS.

## Start i wybudzanie

Domyślnie po uruchomieniu otwiera się wbudowany panel kampera. Własny adres WWW ma pierwszeństwo, dopóki go nie usuniesz. Ikona obok zegara oznacza połączenie Wi-Fi, niezależnie od internetu i stanu sterownika.

Na zasilaniu zewnętrznym lub przy aktywnym połączeniu danych USB wbudowany panel i demo włączają czarny wygaszacz 6 sekund przed systemowym limitem bezczynności. Stuknij dwukrotnie, aby go zamknąć. Ustawienie **Wybudzanie 2× na zasilaniu** wyłącza lub włącza ten tryb. Urządzenie pozostaje aktywne, co zwiększa pobór energii względem uśpienia. Po uśpieniu sprzętowym użyj Home lub Power. Launcher nie zmienia systemowej blokady ekranu ani ustawień ładowania.

## Aplikacje i wydajność

Z panelu wybierz **Wstecz → Aplikacje**. Lista korzysta z LauncherApps i uruchamia aktywności bez pośrednictwa paska Trebuchet. Na testowanym ROM-ie dotknięcie ikon w tym pasku powodowało błąd TaskbarUIController. Pasek wyłączono osobno na tablecie.

Pod czarnym wygaszaczem panel odkłada odświeżanie widoku do wybudzenia. Obsługa WebSocket, ALIVE i sprawdzanie wieku danych działają dalej. Launcher zapisuje identyfikator swojego procesu w prywatnym pliku cache/pilote-eco podczas wygaszania. Usuwa go po wybudzeniu lub opuszczeniu aplikacji. Opcjonalna, zewnętrzna usługa Magiska na SM-T710 odczytuje ten sygnał i zmienia profil CPU. Samo APK nie instaluje usługi ani nie uzyskuje roota.

## Obsługa

1. **Demo · bez połączenia** uruchamia wbudowany [Xperience 2.0](https://github.com/kusznier/Pilote_camper_web_interface/tree/f3006538c55f90ef8aa1b933703304be6eefd0a7) z przykładowymi danymi. W tej wersji panelu połączenie ze sterownikiem jest wycięte, a WebView blokuje sieć. Zmiany symulacji resetują się po wyjściu.
2. **Panel kampera** otwiera oryginalny HTML. Początkowo także wyświetla dane DEMO. Do pracy z urządzeniem wybierz w panelu Settings → Camper Wi-Fi, wpisz adres sterownika i użyj Connect. Potwierdź stan ONLINE i aktualność danych. Sterowanie wymaga osobnego odblokowania. Nie używaj aplikacji jako jedynego sposobu obsługi urządzeń.
3. **Home** lub **Wstecz** zamyka wbudowany panel i wraca do launchera. Gdy włączysz automatyczne łączenie w panelu, dotyczy ono otwierania tego panelu.
4. **Ustawienia → Adres panelu WWW** pozwala skonfigurować dodatkową stronę HTTP lub HTTPS otwieraną przy starcie. Używaj zaufanych stron. WebView włącza JavaScript i pamięć DOM. HTTP przesyła dane bez szyfrowania. W tej przeglądarce przycisk ☰ otwiera menu. Przytrzymanie przesuwa go między rogami. Usunięcie adresu nie czyści ciasteczek.
5. Poprzedni launcher przywrócisz przez **Ustawienia → Domyślny ekran główny → Trebuchet**.

Dla dodatkowej strony WWW po błędzie sieci podczas ładowania głównej strony GET aplikacja ponawia otwarcie adresu startowego po 5, 10, 20, 40 i dalej co 60 sekund. Adres startowy powinien tylko wyświetlać panel. Aplikacja nie blokuje dostępu do Androida.

## Budowanie

Skrypt panel.py wymaga Python 3. Pobiera wskazaną wersję HTML i sprawdza SHA-256. Możesz również podać lokalną ścieżkę do tego pliku jako argument build.sh. Wymagane są JDK, Android SDK Platform 36, Build Tools 37 oraz zip. Ustaw ANDROID_JAR na ścieżkę do android.jar i ANDROID_BUILD_TOOLS na katalog zawierający aapt2, apksigner, zipalign i d8. KEYFILE i PASSFILE muszą wskazywać na własny magazyn klucza i plik z hasłem poza repozytorium. Użyj tego samego hasła do klucza i magazynu.

```sh
bash build.sh
adb install --no-streaming --no-incremental -r Pilote.apk
```

Android przyjmie aktualizację tylko z tym samym podpisem. Zachowaj swój klucz. Nie publikuj go w repozytorium.
