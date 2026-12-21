# Tarot 0.10.2 — Rapport UIQ 3.0

## Configuration

Émulateur tactile générique du SDK UIQ 3, 240 × 320. Les volumes de Tarot sont à zéro. L’installation existante a été conservée, avec sauvegarde de son JAR puis remplacement local de l’archive dans le SDK arrêté. Cette procédure ne teste pas l’installateur Symbian.

## Tests PC

Compilation Java ME et pré-vérification ProGuard réussies. Les avertissements de compilation concernent la cible Java ancienne et les collections de test. La suite tests.cmd se termine avec le code 0. Elle contrôle notamment les 30 000 tirages et remplacements, les 156 illustrations, les textes des 78 cartes, les gestes, la ponctuation, la limite de 768 caractères et la bascule de sens dans la bibliothèque. Les deux éditions passent chacune 9 000 mélanges et 64 combinaisons de préférences RMS. Les lecteurs multimédias des tests PC sont simulés.

## Deux passages automatisés dans la machine Java UIQ

Le MIDlet de test temporaire utilise les mêmes ressources que la version complète. Les tirages de test et les préférences sont isolés dans AuditLog102 et AuditPrefs102. Le pilote appelle les méthodes de sélection et de rendu sur un canevas de 240 × 320 en mode économie, sans attendre l’animation lunaire. Le code de diagnostic est absent des JAR de distribution.

| Vérification | Résultat observé |
|---|---|
| Une, trois et cinq cartes, croix, croix celtique, sentimental, professionnel, oui ou non, carte du jour | 9 tirages valides à chaque passe |
| Lectures multiples | 19 lignes et diagonales parcourues. Comparaison des textes affichés avec le chemin demandé |
| Bibliothèque | Les 78 cartes ont chargé une image et les deux sens ont fourni le code et le texte attendus |
| Palettes | Les 8 palettes ont servi au rendu des choix de tirage, du calendrier, des statistiques, du journal, de la bibliothèque, du clavier et des thèmes |
| Clarification | Un texte long a défilé vers le bas puis est revenu en haut avec les commandes Java ME |
| Note | Saisie puis enregistrement et relecture depuis RMS |
| Profil | Affichage du message quotidien avec des valeurs fictives |
| Suppression | Ouverture et annulation des deux confirmations. Aucun effacement demandé |
| Son | Valeurs 0 / 0 dans les deux bilans. Aucun arrêt USER 13 pendant les essais silencieux |

Ces contrôles de rendu ne constituent pas une inspection visuelle individuelle de chaque combinaison. Les textes sont comparés aux données de l’application, sans expertise éditoriale de toutes les interprétations.

## Contrôle visuel au stylet virtuel sur le JAR complet

- Accueil et choix des tirages visibles en plein écran. Croix celtique, Sentimental et Professionnel passent sur deux lignes sans superposition. Le schéma est masqué pour ces titres.
- Dernier tirage retrouvé après redémarrage. La Force à l’envers est centrée. Le volet ne recouvre plus la branche de droite.
- Éditeur de notes en crème et sépia. Retour et Enregistrer sont intégralement visibles. Passage aux accents puis aux chiffres, saisie de 1, compteur à 1/768 et retour à la carte sans sauvegarde.
- Décembre 2026 tient entre les flèches. L’icône du 21 est visible sur fond clair. Compteur 5/7 et ouverture de la lecture symbolique sous Phase estimée.
- Les six réglages sonores et Retour tiennent sur un écran. Musique et effets indiquent chacun 0 %. Retour depuis les volumes et depuis le raccourci clavier ramène aux paramètres.
- Les deux tirages préexistants apparaissent dans Statistiques, avec trois miniatures pour le premier et une pour le second. Le journal de test séparé n’a pas remplacé ces données.

## Distribution et limites

JAR complet de 16 233 762 octets, empreinte SHA-256 DC37DE5D07E678CB77EEFA8567A06B2850DD87F5F7D14A9A59C4B8BC02B885BF. Copie identique vérifiée dans UIQ. JAR léger de 2 499 608 octets testé sur PC uniquement. Les sons restent inclus dans la version complète. Les volumes n’ont été neutralisés que dans le SDK et les tests.

À confirmer sur le téléphone physique, notamment les polices, la molette, le clavier et la mémoire disponible. Aucun essai de musique ni d’effets sur UIQ. La cause de USER 13 avec son reste à établir.
