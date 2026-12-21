# Historique des versions

Numérotation `MAJEUR.MINEUR.CORRECTIF` : la version affichée en bas de page est définie par `APP_VERSION` dans `index.html`.

## 1.22.4 — 21 décembre 2026
- Alertes GSM : toucher l'alerte ouvre la météo du lieu dans l'appli Android (APK 1.6.0, lien `ourmeteo://open`) ; bouton « Navigateur » pour l'ouvrir dans le navigateur.
- APK 1.6.0 : ouvre les liens `ourmeteo://open?lat=…&lon=…&n=…`.

## 1.22.3 — 21 décembre 2026
- GSM en portrait : ⚙, ? et ↻ passent en haut à droite, à côté du titre ; la recherche et ◎ restent en dessous.

## 1.22.2 — 21 décembre 2026
- Alertes GSM : case « test » au lancement manuel du workflow, qui envoie une fausse alerte orange.

## 1.22.1 — 21 décembre 2026
- Prévisions à 7 jours : liseré orange au survol (et sur le jour sélectionné).

## 1.22.0 — 21 décembre 2026
- Alertes météo sur GSM via ntfy (comme « Le monde aujourd'hui ») : section dans ⚙ avec bouton « Activer les alertes ». GitHub Actions (`alertes.yml`, chaque heure) calcule les alertes du lieu de `alertes.json` avec `tools/alertes.py` et envoie les nouvelles ou celles qui montent de niveau. Touchée, la notification ouvre la météo du lieu (`?lat=…&lon=…&n=…`).

## 1.21.7 — 21 décembre 2026
- Carte Windy : suppression de notre liste des couches, qui faisait doublon avec le menu de Windy.

## 1.21.6 — 21 décembre 2026
- Carte Windy : la liste des couches passe dans un bandeau au-dessus de la carte, elle ne recouvre plus aucun bouton de Windy.

## 1.21.5 — 21 décembre 2026
- Carte Windy : la liste des couches prend le style et l'effet 3D au survol des autres boutons de la carte.

## 1.21.4 — 21 décembre 2026
- Carte Windy : la liste des couches ne recouvre plus les boutons de zoom de Windy.

## 1.21.3 — 21 décembre 2026
- Correctif : l'effet 3D au survol des onglets ne rogne plus l'icône (marge intérieure de la barre d'onglets).

## 1.21.2 — 21 décembre 2026
- Bouton « Carte » : liseré orange au survol, comme les autres boutons.

## 1.21.1 — 21 décembre 2026
- Carte : léger effet 3D au survol de tous les boutons (calques, Windy, zoom, lecture, choix du radar) ; le zoom n'a plus de fond orange au survol.

## 1.21.0 — 21 décembre 2026
- Nouveau bouton ↻ à droite de « ? » : rafraîchit la page.

## 1.20.4 — 21 décembre 2026
- Bouton « Carte » : plus de fond orange, léger effet 3D au survol.

## 1.20.3 — 21 décembre 2026
- Prévisions 7 jours : plus de fond orange sur le jour survolé ou touché, seulement l'effet 3D.

## 1.20.2 — 21 décembre 2026
- Bouton « © Windy » : pastille orange quand il est actif, au lieu de colorer tout le bouton.

## 1.20.1 — 21 décembre 2026
- Boutons position, ⚙ et ? : la pastille orange n'apparaît que lorsqu'ils sont actifs (position GPS affichée, menu ou aide ouverts).

## 1.20.0 — 21 décembre 2026
- Prévisions 7 jours : léger effet 3D (carte qui se soulève et s'incline) au survol d'un jour.

## 1.19.1 — 21 décembre 2026
- Boutons icônes (calques de la carte, position, ⚙, ?) : une pastille orange sur le pourtour remplace la coloration complète du bouton.

## 1.19.0 — 20 décembre 2026
- Nouveau bouton « ? » à droite de l'engrenage : il ouvre l'aide (auparavant dans le menu ⚙).

## 1.18.2 — 20 décembre 2026
- Bandeau mondial : l'icône des inondations n'a plus de goutte, seulement des vagues.

## 1.18.1 — 20 décembre 2026
- Bandeau mondial : un globe qui tourne remplace le titre « Dans le monde » (le texte reste dans l'info-bulle).

## 1.18.0 — 20 décembre 2026
- Bandeau « Dans le monde » : les sécheresses et feux de forêt en alerte verte s'affichent aussi s'ils portent un code international GLIDE (ex. sécheresse aux Fidji), avec le pays lu dans ce code.
- Correction : les inondations et toutes les alertes orange et rouges de GDACS manquaient dans le bandeau (une requête par niveau ou par type désormais).
- Évènements touchant plusieurs pays : jusqu'à 3 pays affichés, puis « +n ».

## 1.17.1 — 15 décembre 2026
- Le titre « Prochaines 48 heures » devient « Graphiques des prochaines 48 heures ».

## 1.17.0 — 15 décembre 2026
- Radar pluie : liste déroulante pour choisir la source — « Radar (2 h passées) » (ancien radar RainViewer, par défaut) ou « Pluie prévue (48 h) ».

## 1.16.0 — 15 décembre 2026
- Radar pluie : la lecture ▶ part de l'image radar actuelle puis montre l'évolution de la pluie prévue heure par heure (48 h) au lieu des 2 dernières heures.

## 1.15.4 — 13 décembre 2026
- Bandeau « Dans le monde » plus rapide : sources interrogées en parallèle, délai maximum de 6 s par source, dernier bandeau affiché immédiatement au démarrage.

## 1.15.3 — 13 décembre 2026
- Indicateur de chargement dans le bandeau « Dans le monde » en attendant les évènements.

## 1.15.2 — 10 décembre 2026
- Bouton « Carte » un peu plus petit, en haut à droite au-dessus des mesures.

## 1.15.1 — 10 décembre 2026
- Bouton « Carte » agrandi et placé sur la ligne du nom du lieu.

## 1.15.0 — 10 décembre 2026
- La carte s'ouvre par défaut sur le radar pluie.

## 1.14.0 — 10 décembre 2026
- Bouton « Carte » à côté des coordonnées pour descendre directement à la carte.
- Icône de l'application sur fond noir (APK 1.5.3 et icônes web).

## 1.13.2 — 6 décembre 2026
- Thème « Cours d'eau » placé après « Zones brûlées ».

## 1.13.1 — 6 décembre 2026
- Bloc « Niveau / Tsunami » retiré : crues et tsunamis dans les pastilles d'alerte, cours d'eau dans le thème « Cours d'eau » de la carte.

## 1.13.0 — 6 décembre 2026
- Thème « Cours d'eau » en Wallonie : stations du SPW (hydrometrie.wallonie.be) avec débit mesuré, couleur selon les crues de retour 2/5/20 ans d'après les maxima annuels ; toucher une station l'affiche dans le bloc « Niveau ».

## 1.12.1 — 6 décembre 2026
- Carte des cours d'eau déplacée dans « Carte », comme nouveau thème « Cours d'eau ».

## 1.12.0 — 6 décembre 2026
- Niveau : carte des cours d'eau alentour (±20 km), couleur selon le niveau maximal prévu sur 7 jours pour les plus grandes rivières (autres en gris), infobulle de débit au survol, toucher un point l'affiche dans le bloc. Historique des débits gardé dans le navigateur (limite de l'API gratuite).

## 1.11.3 — 6 décembre 2026
- Niveau : débit de la rivière principale à moins de 7 km (maille GloFAS au plus fort débit), et nom pris au même endroit, pour que nom et chiffres correspondent.

## 1.11.2 — 6 décembre 2026
- Nom de la rivière : la grande rivière du secteur en priorité (ex. Meuse plutôt qu'Ourthe à Liège) ; Overpass abandonné (saturé).

## 1.11.1 — 6 décembre 2026
- Nom de la rivière : repli sur Nominatim quand Overpass ne répond pas.
- Bandeau « Dans le monde » : rechargé au retour sur l'app s'il date de plus de 10 minutes.

## 1.11.0 — 6 décembre 2026
- Bloc rivière / tsunami rétabli : titre « Niveau · nom de la rivière » (OpenStreetMap) au lieu de « Crues · rivière la plus proche ».

## 1.10.1 — 6 décembre 2026
- Bloc « Crues / Tsunami » retiré : crues et tsunamis ne sont plus signalés que par les pastilles d'alerte.

## 1.10.0 — 5 décembre 2026
- Bandeau « Dans le monde » : inondations de tous niveaux (y compris vertes), séismes GDACS en alerte orange/rouge et autres séismes M6+ des 3 derniers jours (USGS), sans doublons ; nouvelle icône séisme.

## 1.9.0 — 5 décembre 2026
- Nouveau bloc « Crues · rivière la plus proche » (débit GloFAS, niveau, courbe 10 jours + prévision 7 jours) et « Tsunami » (dernier séisme avec message tsunami, USGS).
- Pastilles d'alerte « Crue » (seuils de retour 2 / 5 / 20 ans) et « Tsunami possible » (à moins de 3 000 km, dernières 24 h).
- Bandeau « Dans le monde » : tsunamis possibles en tête.

## 1.8.2 — 5 décembre 2026
- Carte, zones brûlées : couverture mondiale (GWIS) au lieu de l'Europe seule, et légende sous la carte.

## 1.8.1 — 5 décembre 2026
- Carte : l'onglet feux montre désormais les zones brûlées des 30 derniers jours (EFFIS / Copernicus) au lieu de tous les points chauds satellite (qui incluaient torchères et usines).

## 1.8.0 — 5 décembre 2026
- Carte : nouvel onglet « Feux actifs » (🔥) avec les points chauds détectés par satellite hier et aujourd'hui (NASA FIRMS / GIBS, sans clé).

## 1.7.3 — 5 décembre 2026
- Bandeau « Dans le monde » : le point de couleur est remplacé par une icône pour chaque type d'évènement (inondations, feux, neige, volcan…) ; le niveau d'alerte reste dans l'info-bulle.

## 1.7.2 — 5 décembre 2026
- Bandeau « Dans le monde » : icône de tornade aussi devant les cyclones tropicaux.

## 1.7.1 — 5 décembre 2026
- Bandeau « Dans le monde » : petite icône devant les tornades, les sécheresses (soleil) et les tempêtes (vent) ; les tornades sont libellées « Tornade ».

## 1.7.0 — 1er décembre 2026
- Détail d'un jour : rangée d'icônes montrant l'évolution du temps (nuit, matin, après-midi, soir) avec la température.

## 1.6.6 — 30 novembre 2026
- Graphique 48 h : info-bulle au survol (ou au toucher) avec le détail de l'heure (temps, température, pluie, vent, humidité, nuages, UV…).

## 1.6.5 — 30 novembre 2026
- Soleil : arc redevenu un vrai demi-cercle ; « Coucher » aligné à droite sur mobile (paysage compris).

## 1.6.4 — 30 novembre 2026
- Carte : frontières des pays plus visibles (pointillés au-dessus des couleurs, Natural Earth).

## 1.6.3 — 30 novembre 2026
- Bandeau : affiche « Aucun évènement majeur en cours » au lieu de disparaître quand rien n'est en cours.

## 1.6.2 — 30 novembre 2026
- Carte : texte d'explication remplacé par une infobulle courte sur le bouton ▶.

## 1.6.1 — 30 novembre 2026
- Bandeau : défilement depuis le bord droit, mise à jour toutes les 30 min appliquée en fin de passage (heure de mise à jour au survol de « Dans le monde »).

## 1.6.0 — 30 novembre 2026
- Bandeau défilant des évènements météo majeurs dans le monde (GDACS, repli NASA EONET), désactivable dans ⚙.

## 1.5.3 — 29 novembre 2026
- Pollens : ceux de saison en premier (triés), les autres dans un volet « Hors saison ».

## 1.5.2 — 29 novembre 2026
- Qualité de l'air et pollens : explication de chaque indice (volet « Que signifient ces valeurs ? », info-bulles, aide).

## 1.5.1 — 29 novembre 2026
- Aide : une seule barre de défilement, plus fine.

## 1.5.0 — 29 novembre 2026
- Phase de la Lune (éclairement, prochaine pleine/nouvelle lune) et phase par jour.
- Option ⚙ : alertes d'évènements spatiaux (aurores via indice Kp NOAA, étoiles filantes, éclipses).

## 1.4.3 — 29 novembre 2026
- Onglet « © Windy ».
- Boutons sur la carte translucides (zoom, choix de couche Windy, attribution).

## 1.4.2 — 29 novembre 2026
- Radar pluie : barre de défilement de l'heure, aussi pendant la lecture.
- Texte d'explication sous la carte plus petit.

## 1.4.1 — 29 novembre 2026
- Carte : onglets en icônes (température, vent, pluie, nuages, radar), Windy à droite.

## 1.4.0 — 29 novembre 2026
- Carte : onglet « Windy » (carte animée Windy.com, sans clé) avec choix de la couche.

## 1.3.1 — 29 novembre 2026
- Ligne Position / coordonnées plus petite et discrète.

## 1.3.0 — 29 novembre 2026
- Version anglaise : choix FR / EN dans ⚙ (mémorisé).
- Aide déplacée dans ⚙.
- Webcams sur deux colonnes en mobile.

## 1.2.0 — 29 novembre 2026
- Webcams dans un volet rétractable, flèche verte s'il y a des webcams, rouge sinon.

## 1.1.0 — 29 novembre 2026
- Thèmes regroupés derrière un engrenage ⚙.
- Mobile : localiser à côté de la recherche, alertes à droite de l'icône météo, en-tête aligné.
- Aide en ligne (bouton « ? »).
- Webcams publiques à proximité (Windy, clé gratuite dans ⚙).
- App Android (APK) avec widget redimensionnable, compatible écran externe Razr.
- Numéro de version et copyright.

## 1.0.0
- Première version : prévisions Open-Meteo, carte et radar, qualité de l'air, pollens, alertes calculées.
