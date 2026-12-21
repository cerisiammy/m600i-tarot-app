# m600i-tarot-app — Tarot pour M600i

MIDlet hors ligne, MIDP 2.0 et CLDC 1.1. Les 78 cartes reprennent les noms et l’ordre du tarot de Marseille. Les textes originaux proposent des pistes de réflexion. Les 78 illustrations historiques Rider-Waite-Smith incluent une scène par carte numérotée. La Justice et La Force conservent leurs identifiants de Marseille dans le journal. Leurs numéros imprimés suivent le jeu illustré. Les légendes originales sont en anglais, les noms et lectures de l’application en français.

## Contenu du dépôt

La version 0.10.2 cible le Sony Ericsson M600i (UIQ 3, 240 × 320). Le dépôt contient les sources Java ME dans `src`, les tests PC dans `tests` et le générateur des archives dans `pack`. Les médias et les outils tiers ne sont pas distribués. **Le clone seul ne produit pas de JAR installable.**

### Préparer une compilation locale

Sous Windows, placer le JDK 8 dans `tools/jdk8u514-b01` et les fichiers suivants dans `tools` à la racine du dépôt.

- `cldcapi11-2.0.4.jar` et `midpapi20-2.0.4.jar` de MicroEmulator
- `proguard-base-6.2.2.jar` pour la pré-vérification
- Pour l’émulation facultative, `tools/KEmulator/kemnnx64/KEmulator.jar` et ses dépendances

Utiliser des ressources personnelles ou autorisées. Les deux éditions sont générées ensemble. Préparer les éléments suivants avant la compilation.

- `icon.png` à la racine et un dossier `music` vide ou contenant les MP3 supplémentaires
- Dans `art`, les illustrations `0.png` à `29.png`, les symboles `s22.png` à `s25.png` et les dos `back0.png` à `back3.png` de 64 × 80 pixels
- Dans `art`, la texture `moon.bin` de 10 000 octets et les sons `bell.wav`, `bubbles.wav`, `drop.wav`, `sparkle.wav`
- Dans `art`, une piste de fond sous les deux noms `wasteland.mp3` et `wasteland.wav` dans les formats correspondants. Remplacer son libellé dans `pack/Pack.java` si nécessaire.

Les tests d’intégrité portent sur les ressources de la version de développement. Adapter les vérifications liées à la taille et au format lors du remplacement des médias. Les résultats historiques concernent le projet complet sur PC.

## Retrouver Tarot sur le téléphone

Après installation ou mise à jour, vérifier le menu principal puis Outils, dossier indiqué dans le [manuel du M600i](https://manualzz.com/doc/64267077/sony-ericsson-m600i-user-manual). Si UIQ propose le déplacement de l’icône, sélectionner Tarot et utiliser la commande de déplacement vers la racine du menu ou le dossier Applications existant. Ne pas créer de doublon. Autre possibilité, sélectionner un raccourci du menu Activité et utiliser Plus pour le modifier. Le JAR déclare son icône mais le classement dépend du téléphone.

### Diagnostic du menu UIQ

La version 0.9.0 a été retrouvée dans Menu principal → Outils sur M600i. Le placement à la racine reste souhaité et dépend de UIQ. Dans Activité, sélectionner un raccourci avec la molette puis Plus → Remplacer et chercher Tarot, selon le [guide Sony Ericsson](https://fc.darty.com/notices/SIC/XKY170MS.pdf#page=4).

Compiler avec probe\build.cmd puis installer dist\Repere.jar. Cette MIDlet indépendante sans icône personnalisée utilise un compteur séparé. Noter le dossier proposé et la mémoire choisie. Quitter Repere M600, puis le rouvrir depuis Menu principal → Outils. Si le compteur augmente, le lancement depuis le menu fonctionne pour ce témoin. Si les deux applications sont introuvables, examiner le classement UIQ et la méthode d’installation. Le classement physique reste à vérifier.

## Installation

En mode téléphone normal, envoyer Tarot.jar par Bluetooth puis ouvrir la pièce jointe dans la messagerie. Le paquet est non signé. Si un descripteur est demandé, placer Tarot.jad et le JAR dans le même dossier sans les renommer et ouvrir le JAD.

La version Tarot-Lite.jar avec son JAD propose les mêmes tirages et les effets sonores sans musique de fond. Les deux éditions ont la même identité MIDP et la même version. En choisir une seule, ne pas désinstaller l’ancienne si des données sont à garder. UIQ peut refuser le remplacement à version égale. Vérifier la présence de l’icône dans le menu principal, sinon la déplacer dans le dossier Applications si UIQ le permet.

## Utilisation

Dans Nouveau tirage, choisir une, trois ou cinq cartes, la croix, la croix celtique à dix cartes, la lecture sentimentale ou professionnelle ou la réponse oui/non. Les lectures sont symboliques. Le oui/non combine sens et thème de la carte. Plus → Thèmes permet de limiter le jeu aux 22 majeurs, de désactiver les cartes inversées et de choisir indépendamment une palette et un dos Art nouveau. Les menus natifs gardent les couleurs UIQ.

Après la lune et le mélange, glisser sur les dos puis relâcher sur la carte choisie ou utiliser les touches 1 à 7, ou les flèches et la validation. Répéter pour chaque position. Un tirage interrompu avant le dernier choix ne remplace pas le précédent. Le mode économie coupe le son, la pause lunaire et les animations. Il conserve le choix des cartes.

- Toucher la carte ou choisir Lire pour ouvrir le panneau. Le texte défile verticalement. Retour ramène à la carte.
- À plusieurs cartes, tirer la languette droite vers le centre ou presser # pour choisir une lecture. Les flèches ou un glissement horizontal parcourent la synthèse, les lignes, les diagonales des croix et le détail. Vue d’ensemble montre les positions numérotées. Toucher une position pour lire sa carte. Les axes renvoient à ces numéros.
- L’étoile à cinq branches, la commande Favori +/- ou la touche * ajoutent ou retirent la carte des favoris. Bibliothèque permet aussi de retourner chacune des 78 cartes.
- Notes permet de conserver 768 caractères par tirage. Vider le champ pour effacer une note. Journal et notes ouvre les anciens tirages, marqués d’un astérisque pour ceux annotés. Les cartes archivées restent fixes. Remplacer une carte au clavier depuis une lecture active garde l’original et crée une nouvelle entrée. Les statistiques comptent toutes les entrées, y compris les remplacements.
- Aujourd’hui conserve une carte par jour local. Le message est indépendant de cette carte. Date, heure et lieu de naissance servent à sélectionner un texte reproductible pour la journée, avec prénom facultatif. Ce choix ne constitue pas un calcul astrologique. Profil de naissance permet aussi d’effacer les données du profil.
- Calendrier lunaire donne une estimation de la phase à midi local, par mois, avec huit icônes. Le calcul utilise un cycle moyen de 29,53059 jours depuis la [nouvelle lune du 6 janvier 2000 à 18 h 14 UTC](https://eclipse.gsfc.nasa.gov/phase/phases1901.html). Une transition peut différer de la phase astronomique observée.

Le journal TarotLog1 et les préférences TarotPrefs1 utilisent RMS, schéma 1, sans chiffrement. Le dernier tirage antérieur est importé avec la date de migration si le journal est vide. En cas d’erreur d’écriture, le tirage peut rester uniquement en mémoire. Les notes et le profil sont privés au MIDlet. Éviter les renseignements sensibles. Le journal est chargé en mémoire à l’ouverture. Les très longs historiques sont à surveiller sur le téléphone.

### Pause lunaire

Après le choix du format et à chaque appui sur Nouveau tirage, la lune reste fixe et change de phase pendant six secondes. Maintenir le stylet sur la lune prolonge la pause. Après les six secondes, relâcher pour découvrir les cartes. Retour annule la pause sans écraser le dernier tirage. Dernier tirage et le remplacement au clavier restent immédiats.

Moon.java utilise les 10 000 niveaux de gris de art/moon.bin (100 × 100 pixels, un octet par pixel, ligne par ligne). La texture provient de la lune de l’aperçu. Le rendu LCDUI adapte les textes et la position aux dimensions disponibles et vise 12 images par seconde.

### Volumes et sons

Plus → Sons permet de régler Musique (60 % au départ) et Effets (40 %) de 0 à 100 % par pas de 5 %. Zéro coupe la piste concernée. Choisir Scintillement, Bulles, Goutte ou Carillon. Écouter essaie le son puis Enregistrer mémorise les deux niveaux, le son et la superposition dans TarotAudio, schéma 1. Retour annule les changements. Sans superposition, la musique a priorité et une préécoute peut la faire redémarrer à la sortie des réglages. La case est cochée initialement si Java annonce le mixage. Si deux sons ne passent pas ensemble, la décocher. Les étoiles restent indépendantes du son.

### Boutons au stylet

Nouveau tirage relance le même format et revient à la première carte. La touche 0, espace ou + remplace uniquement la carte affichée par une autre, avec un nouveau sens aléatoire. Les deux actions enregistrent immédiatement le résultat. Gauche et droite changent de carte. Haut, bas ou un glissement vertical font défiler le texte.

La touche 0 / espace / + déclenche Retirer par défaut. Si le M600i transmet un autre code, choisir Associer une touche et presser deux fois cette même touche. Le code est conservé séparément dans TarotKey1. Une touche de navigation associée perd sa fonction habituelle dans la lecture.

### Musique de fond

Le lecteur essaie « Empty Dream » (Wasteland, PokéRogue) en WAV PCM mono 16 kHz puis en MP3 si l’ouverture du WAV échoue. Il demande la lecture en boucle au lancement et applique le niveau choisi si VolumeControl est disponible. Il se ferme à la pause et à la sortie. À la reprise, la piste redémarre du début. Le WAV local dans art a été produit avec le transcodeur Windows et convert-music.ps1. La compilation réutilise directement les deux fichiers.

Musique → Diagnostic affiche le format, la position, le volume si disponible et les erreurs. Actualiser relit ces valeurs. Essayer MP3 force le second format, Relancer WAV recommence les essais et Couper désactive la musique jusqu’à la prochaine relance ou validation des réglages.

## Compilation et tests Windows

Depuis la racine du dépôt, lancer `./build.cmd` puis `./tests.cmd` dans PowerShell. Les scripts réutilisent les outils de M600i Lab dans tools. Le test Java SE reste hors du JAR.

Version 0.1.0 testée sur PC avec le JDK 8. Compilation et pré-vérification ProGuard réussies. Les trois classes sont en version 45.3 avec StackMap. Le test sur le JAR a validé 10 000 tirages de chaque format sans doublon, les deux sens pour chaque carte dans chaque format, 78 noms et 156 textes distincts, le rejet de données invalides et la cohérence manifeste/JAD, URL et taille comprises.

Sur le M600i, vérifier les accents, le défilement en 240 × 320, la roulette, les commandes et le stylet. Faire un tirage de cinq cartes, noter l’ordre et les sens, quitter puis rouvrir Dernier tirage pour vérifier la persistance RMS.

## Ajouter de la musique

Déposer les MP3 fournis dans le dossier music à côté de build.cmd puis recompiler. Le nom de fichier sans extension sert de titre. Dans Musique, la première ligne ouvre la liste des titres. La deuxième ouvre le choix du mode. Les MP3 ajoutés sont lus en blocs et n’ont pas de copie WAV de secours. La version légère reste sans musique. Le téléphone ne parcourt pas le dossier du PC ni la carte M2.

### Commandes de la version 0.9.0

- Plus → Paramètres regroupe sons, raccourci et effacement complet du journal. Journal → Effacer cible un seul tirage. Confirmer supprime aussi les notes concernées. Retour annule. Le profil et les favoris sont conservés.
- Plus → Statistiques affiche un bilan et les tirages avec miniatures. Sélectionner une ligne ouvre son détail.
- Plus → Thèmes conserve palettes, dos décoratifs et cadres. Les faces utilisent les couleurs originales du jeu.
- Bibliothèque présente les deux sens dans la lecture. Le numéro en tête indique la lecture sélectionnée et le pied de page indique les pages de texte. Haut et bas défilent ou changent de page. La molette doit transmettre ces événements à Java ME. Seules les notes utilisent l’éditeur système.
- Lune affiche les phases estimées à partir de midi le premier jour du mois, par pas de 24 heures. Toucher les côtés du titre change de mois, toucher son centre revient au mois courant.

## Illustrations et commandes 0.10.0

- Dans la bibliothèque, toucher À l’endroit ou À l’envers sous la carte ou dans le titre de la lecture pour retourner la carte et changer le texte. La touche # fait la même chose. Retour se trouve en bas à gauche sur la fiche. Le sens des tirages enregistrés reste inchangé.
- Dans Lune, sélectionner un jour pour lire la signification symbolique de sa phase.
- Les images proviennent du jeu de Pamela Colman Smith et Arthur Edward Waite de 1909, via [sixseeds/tarot-api](https://github.com/sixseeds/tarot-api/tree/71825eed74683305b139a669b23ca5dc12f76857). Pour préparer les ressources avec PowerShell sur Windows, créer le dossier art et lancer ./prepare-cards.ps1 -Source suivi du chemin du répertoire cards de ce dépôt. Les 78 faces en PNG indexé de hauteur 254 et les 78 aperçus de hauteur 116 sont nécessaires. Les autres ressources locales restent requises.

## Profil de naissance

Les quatre champs du profil utilisent le thème actif. Le clavier tactile propose majuscules, accents et espace. Pour la date et l’heure, saisir les chiffres dans l’ordre. Le pavé ajoute les séparateurs. Valider conserve le champ dans le brouillon. Retour annule la saisie en cours. Enregistrer sur la page du profil sauvegarde le brouillon sur le téléphone. Quitter cette page sans enregistrer abandonne le brouillon.

## Historique

- 0.10.2 — Les titres sur deux lignes disposent de toute la hauteur de leur case. Le calendrier distingue la lune sélectionnée et le volet des lectures laisse une marge au décor. Les listes affichent la page et le total. La vue d’ensemble conserve la position avec les noms longs. Corrections des accords, des coupures de ponctuation, du retour des raccourcis et des favoris. Les notes utilisent le clavier plein écran du profil. Toucher Éà puis 123 pour les symboles et NL pour une nouvelle ligne. Les flèches déplacent le curseur. Retour annule la saisie.
- 0.10.1 — Éditeur plein écran pour le prénom, la date, l’heure et le lieu. Tests PC réussis avec les huit palettes, accents, année bissextile, heure incorrecte, annulation et saisie tactile. KEmulator Lite à 240 × 320 a affiché les claviers du prénom, de la date et de l’heure en sépia. Le clavier physique du M600i reste à vérifier.


- 0.10.0 — Chargement avec progression avant le menu, préparation de la carte avant affichage, rafraîchissement lors du retour au premier plan. Illustrations individuelles, dos préservés, retrait de la couleur de fond personnalisée. Retour déplacé, sens interactif dans la bibliothèque et textes pour les huit phases.
  - Compilation et pré-vérification des deux éditions. Tests PC réussis sur les 156 fichiers des faces et aperçus, les deux sens, le retour tactile, les lectures et la persistance. KEmulator Lite à 240 × 320 a affiché le Cinq de Deniers dans les deux sens, le texte associé et la phase gibbeuse croissante. Les transitions entre applications, la position de l’icône et le démarrage audio sont à vérifier sur M600i.


- 0.9.0 — Écrans thématiques, retour tactile, médaillons des cartes numérotées, sélection des lectures, titres et paragraphes, statistiques illustrées et gestion du journal. Calendrier optimisé par réutilisation des icônes et suppression des calculs trigonométriques.
  - Compilation et pré-vérification des deux éditions. Tests PC réussis sur les 156 lectures, 30 000 tirages et remplacements, gestes simulés, suppression unitaire et complète sur données fictives, conservation du profil et des favoris, cohérence JAR/JAD et audio simulé. KEmulator Lite à 240 × 320 a permis de contrôler le changement de mois, Aujourd’hui, le profil, les miniatures, la navigation et les deux sens du Cinq de Deniers. Le contrôle final des ajustements graphiques a été automatisé. Reste à vérifier sur M600i le lanceur, le temps d’ouverture de Lune, la molette, l’audio et les barres réservées par UIQ.


- 0.8.0 — L’accueil est demandé avant le démarrage audio. Les images temporaires sont libérées à la fin du tirage. Sélection au stylet ou au clavier parmi sept dos en éventail. Clarifier ajoute une carte distincte par position au tirage courant et conserve son interprétation dans le journal. Éclairage permet de la relire. Dans Plus → Thèmes, choisir Lierre, Astres, Losanges ou Sans cadre et activer Lecture grimoire pour feuilleter les interprétations sur parchemin avec les flèches ou par glissement.
  - Tests PC des deux éditions avec simulation des gestes, de la pagination, des clarifications, de la persistance RMS et de l’audio. KEmulator à 240 × 320 sur Lite pour le cadre Astres, la lune, la sélection par glissement et la réouverture du même éclairage. Les numéros de sélection ont été alignés sous les cartes pour éviter les chevauchements. Vitesse, mémoire et audio sur M600i à confirmer.
- 0.7.0 — Grille des huit tirages et listes paginées aux couleurs du thème. Carte agrandie, frises de lierre dans les marges, étoile à cinq pointes et bouton unique Nouveau tirage. Les 156 lectures proposent des pistes supplémentaires. Retour ferme le panneau avant de remonter vers la carte et la grille. Plus → Quitter → Où retrouver Tarot ? indique le dossier par défaut. Les illustrations, les mesures du texte, la texture lunaire et les icônes du calendrier sont réutilisées. Le délai demandé entre les images du mélange passe de 55 à 42 ms. La pause de réflexion dure toujours six secondes.

  Compilation et pré-vérification réussies pour les deux éditions. Tests PC réussis sur 30 000 tirages et remplacements, 156 orientations et lectures, les 64 associations de couleurs et de dos par édition, les raccourcis et les simulations audio. Sur le texte du Mat, 157 mesures au premier rendu puis aucune sur 20 défilements simulés. Aucun nouveau décodage PNG sur 20 réaffichages. Dans KEmulator, édition légère à 240 × 320, contrôle du tirage à une carte, de la bordure, de la lecture du Roi d’Épées et du retour jusqu’à l’accueil. Les mesures de temps sur le téléphone, son bouton physique et le classement de l’icône restent à vérifier.

- 0.6.4 — Plus → Thèmes affiche le menu et le dos côte à côte. Les flèches Palette et Dos actualisent l’aperçu. Les huit palettes se combinent avec huit dos. Iris et volutes, Girolles et mousse, Lierre et abeille et Étoiles et rosace sont dessinés par Ornament.java. Enregistrer applique les choix et Retour les abandonne. Pour un tirage multiple, ouvrir Vue d’ensemble. Toucher une carte pour la lire, toucher un trait ou glisser entre deux cartes pour sélectionner un axe, puis choisir Lire. Les flèches horizontales parcourent les axes et la synthèse, les verticales parcourent les cartes. Fermer ramène au plan. Tests PC des gestes, des axes et du retour pour les six formats à plusieurs cartes. À confirmer sur M600i.

- 0.6.3 — Plus → Thèmes → Couleurs propose huit palettes avec échantillons, indépendantes du dos des cartes. Crème et sépia par défaut à la première installation. Les choix déjà enregistrés restent actifs. Les écrans dessinés utilisent la palette, les formulaires natifs gardent les couleurs du système. La commande Retour utilise Command.BACK et les écrans graphiques reconnaissent aussi le code Sony Ericsson -11. Depuis Options, Retour ouvre l’accueil. Les tests PC couvrent la persistance des huit palettes et le signal -11 sur la lune, la sélection et la lecture. Le bouton physique sous la molette reste à vérifier sur M600i.

- 0.6.2 — Accueil et options dessinés en plein écran. Plus ou # change de page. Haut et bas parcourent les commandes, gauche et droite changent de colonne, 5 ou validation ouvre la sélection. Quitter se trouve sous Plus. Tests PC réussis pour les deux éditions. Affichage des deux pages et navigation tactile Plus et Accueil vérifiés dans KEmulator à 240 × 320. Les écrans secondaires conservent leurs composants natifs. À vérifier sur M600i.

- 0.6.1 — Ajout de Choral Chambers, Crystal Cave (Restored), Liz on Top of the World et The Prelude. Les originaux WebM Opus sont conservés dans originals. Conversion Windows en MP3 mono 44,1 kHz à 96 kbit/s. Le mode par défaut répète le titre. Enchaîner tous les titres revient au premier après le dernier. Changer de mode relance le titre. Le mode est enregistré après les favoris dans les préférences RMS, avec lecture compatible des anciens enregistrements. Tests PC de fin de piste simulée et de lecture intégrale des ressources. Lecture réelle à confirmer sur le M600i.

- 0.6.0 — Huit formats et carte du jour, quatre thèmes et dos, sélection animée, lectures par axes, favoris, notes, historique, statistiques, calendrier, profil, économie et édition légère. Compilation et pré-vérification réussies. Les tests PC couvrent 9 000 mélanges par édition, les 30 000 tirages et remplacements précédents, les 156 lectures, l’étoile, le panneau, la sélection, la persistance simulée, le profil, les dates et les descripteurs. Une compilation isolée a validé l’ajout d’un second MP3 de test. Rendu, mémoire, RMS et lecture audio sur M600i à vérifier.

- 0.5.0 — Volumes séparés, choix du son tactile, préécoute et mixage facultatif. Compilation, pré-vérification et tests PC réussis, dont simulation RMS et changement de volume avec basculement WAV/MP3. Vérifier le son et le classement de l’icône sur le M600i.

- 0.4.3 — Le script compile pack/Pack.java sur PC pour répartir les deux pistes en blocs de 16 Kio à la racine du JAR. Le premier bloc contient aussi la longueur sur quatre octets. Track.java expose un flux continu et permet le retour au début. Tests PC réussis sur deux lectures intégrales identiques aux originaux, le franchissement de bloc, la reprise et les simulations audio. Le compteur d’octets de Musique mesure la lecture du flux, pas le son émis. Essai sur téléphone en attente.

- 0.4.2 — Si le lecteur WAV signale ERROR après le démarrage, le fil audio ferme le WAV et lance le MP3 en boucle depuis le début. Une erreur de lecture du MP3 termine les essais et reste visible dans Musique. Les tests simulés couvrent aussi une erreur pendant le démarrage, les événements obsolètes et l’arrêt. Compilation, pré-vérification et tests PC réussis. Son à confirmer sur le téléphone.

- 0.4.1 — Démarrage WAV, repli MP3 et diagnostic. Compilation et tests PC réussis, dont simulation de cinq types audio, de la boucle, du refus de tous les formats et de la fermeture. WAV du JAR contrôlé à cinq positions sur 123 secondes. Lecture sur M600i à vérifier.

- 0.4.0 — Musique en boucle. Compilation, pré-vérification, tests PC et comparaison SHA-256 du MP3 intégré avec l’original réussis. La boucle a été simulée sur PC. Sur M600i, vérifier l’installation du JAR de 2 807 270 octets, le retour au début après environ 2 min 03, le scintillement simultané et la mise en pause.

- 0.3.2 — Six étoiles blanches et dorées se dispersent autour du point de contact pendant 420 ms sur les écrans de lecture et de lune. Le menu natif conserve le son seul. Compilation, pré-vérification et tests PC réussis, y compris le début et la fin de l’effet et un appui au bord de l’écran. Rendu et synchronisation sonore à vérifier sur le M600i.

- 0.3.1 — Scintillement au toucher et au clavier. Compilation, pré-vérification, contrôle du WAV dans le JAR et tests simulés des déclenchements réussis. Vérifier sur le M600i le son, la latence et les appuis rapprochés.

- 0.3.0 — Pause lunaire avant le tirage complet. Compilation et pré-vérification réussies. Tests PC réussis sur les 72 étapes du cycle à trois hauteurs simulées, la durée de six secondes, le maintien, le relâchement, un appui extérieur, l’annulation et les tests existants. Sur M600i, vérifier la fluidité, la lisibilité, le maintien du stylet au-delà de six secondes, le retour après interruption et la sauvegarde du tirage.

Tests PC de la version 0.2.2 avec `tests.cmd` réussis. Le JAR a passé les contrôles de tirage et remplacement (30 000), du JAD et des ressources. Les quatre classes contiennent des attributs StackMap. Le test Touch recompile Reading avec des doublures LCDUI et vérifie les demandes de rotation et la sélection du texte pour les 156 cas, six gestes, le raccourci 0 / espace / +, la répétition et une touche personnalisée. Ce test ne rend pas les pixels et ne vérifie pas RMS. Aucun essai de cette version sur émulateur ou téléphone.

- 0.2.2 — Raccourci 0 / espace / + pour remplacer la carte affichée. Les événements de répétition sont ignorés.

- 0.2.1 — Deux boutons fixes au stylet et association d’une touche au choix. Compilation, pré-vérification, tests du paquet et six gestes simulés sur PC réussis. Vérification sur téléphone en attente.

- 0.2.0 — Illustrations, rotation, raccourci et remplacement individuel. Tests PC sur 30 000 tirages et remplacements, contrôle des dimensions des 34 PNG et du JAD. Sur téléphone, vérifier Alt, la mémorisation de la touche, les deux orientations, le défilement et la conservation des autres cartes après relance.

- 0.1.1 — Icône lunaire transparente de 48 × 48 pixels. Compilation, pré-vérification et tests PC réussis, y compris la présence de icon.png dans le JAR et la cohérence des déclarations du JAD et du manifeste. Affichage à vérifier sur le téléphone.
- 0.1.0 — Première version avec trois formats, lecture carte par carte et sauvegarde du dernier tirage.




