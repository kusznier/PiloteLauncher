# Pilote Launcher 1.5.1

[Polski](README.md) · [English](README.en.md) · Français

Écran d’accueil plein écran pour camping-car, testé sur Samsung SM-T710 avec LineageOS 21 (Android 14). L’APK nécessite Android 9 ou une version ultérieure. Le lanceur fonctionne sans accès root.

## Utilisation

- Sélectionnez Pilote comme écran d’accueil par défaut. Le [tableau de bord Xperience](https://github.com/kusznier/Pilote_camper_web_interface/tree/f3006538c55f90ef8aa1b933703304be6eefd0a7) s’ouvre au démarrage. Appuyez sur Retour pour accéder au menu. Choisissez **Réglages → Langue → Français**. Le choix reste enregistré pour le lanceur et les deux panneaux intégrés. Les autres applications gardent leurs propres réglages.
- **Démo hors ligne** utilise des données simulées. Les requêtes réseau sont bloquées dans cette WebView. La simulation se réinitialise à la fermeture.
- **Tableau de bord** affiche initialement des données de démonstration. Dans le panneau, touchez la roue dentée, choisissez **Wi-Fi du véhicule**, saisissez l’hôte Scheiber et touchez **Connexion réelle**. Vérifiez la mention SCHEIBER OK et la fraîcheur des données. Déverrouillez manuellement les commandes pour agir sur les appareils. Conservez un autre moyen de commande pour les équipements critiques et utilisez un réseau de confiance.
- **Applications** lance les applications installées. Le navigateur est Jelly de LineageOS. Pour restaurer le lanceur précédent, ouvrez **Réglages → Écran d’accueil par défaut**.
- **Réglages → Adresse du panneau web** permet de choisir une autre page au démarrage. Utilisez HTTPS ou HTTP sur un réseau local de confiance. JavaScript et le stockage DOM sont actifs. Choisissez une page en lecture seule. En cas d’échec de la requête GET principale, les délais sont de 5, 10, 20, 40 puis 60 secondes. Touchez ☰ pour revenir ou maintenez le bouton pour le déplacer. Supprimer l’adresse ne supprime pas les cookies.
- L’icône Wi-Fi indique la connexion locale. L’accès Internet et la connexion Scheiber sont indépendants.

## Veille et matériel

Sur alimentation externe ou avec une liaison de données USB active, un écran noir apparaît environ six secondes avant la veille Android. Touchez deux fois pour le fermer. Cette option se désactive dans les réglages. Elle maintient Android actif et consomme davantage que la veille matérielle. Après une veille matérielle, utilisez Accueil ou Marche. Les mises à jour visuelles sont suspendues pendant l’écran noir. La liaison WebSocket et le contrôle de fraîcheur restent actifs. Sur SM-T710, le service Magisk facultatif lit le numéro de processus dans pilote-eco pour adapter les fréquences CPU. L’APK n’installe pas ce service et ne modifie ni la charge, ni le verrouillage, ni la barre des tâches.

Le format 1024 × 600 a été vérifié dans Chromium sur ordinateur. L’APK est incompatible avec Android 4.4.2. Essayez demo-fr.html dans un navigateur compatible. Le panneau communique par WebSocket. Il ne remplace pas l’interface USB, MCU ou CAN du constructeur. Conservez le matériel d’origine tant que son rôle reste à vérifier.

## Compilation

Prévoyez Python 3, JDK, zip, Android Platform 36 et Build Tools 37. ANDROID_JAR désigne android.jar et ANDROID_BUILD_TOOLS le dossier des outils. KEYFILE et PASSFILE désignent le magasin de clés et le fichier de mot de passe, hors dépôt. Utilisez le même mot de passe pour la clé et le magasin. Conservez la clé pour les mises à jour et gardez ces fichiers privés.

Lancez `bash build.sh` avec éventuellement le chemin du fichier index.html attendu en premier argument. Le script vérifie le SHA-256, génère Pilote.apk et crée les versions pour navigateur dans build/browser. Installez avec `adb install --no-streaming --no-incremental -r Pilote.apk`.
