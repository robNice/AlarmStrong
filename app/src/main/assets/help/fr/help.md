# Aide

Alarmstrong (prononcé « Al Armstrong ») commande votre système d'alarme Alarmo dans Home Assistant : voir son état, l'armer, le désarmer et être averti d'un délai d'entrée ou d'une alarme. L'application communique directement avec votre Home Assistant, sans passer par un autre serveur.

[toc] Sommaire

## Configuration

Il vous faut un Home Assistant avec l'intégration Alarmo configurée. Tout le reste se fait dans les paramètres, que vous ouvrez avec la roue dentée en haut à droite. Les modifications ne s'appliquent que lorsque vous appuyez sur « Enregistrer ».

### Connexion à Home Assistant

![Onglet Connexion](settings_connection.webp)

- URL de Home Assistant : l'adresse que vous ouvrez aussi dans le navigateur web, avec http:// ou https:// et le port, si nécessaire.
- Jeton d'accès longue durée : créez-le dans Home Assistant, dans votre profil, sous « Sécurité ». Home Assistant ne l'affiche qu'une seule fois, copiez-le donc aussitôt.
- « Tester la connexion » vérifie les deux et vous indique combien de panneaux Alarmo ont été trouvés.
- Le (i) à côté des champs les explique en détail.

### Panneaux et thème

![Onglet Affichage](settings_display.webp)

- Dans l'onglet « Affichage », vous choisissez un thème clair ou sombre, ou suivez celui du système.
- Les panneaux Alarmo se trouvent en dessous. Un panneau est soit une zone individuelle, soit le maître, qui regroupe toutes les zones. Cochez chaque panneau que vous souhaitez commander.
- Faites glisser un panneau par sa poignée pour changer l'ordre.
- Le crayon permet de donner à un panneau son propre nom et une icône. Son nom dans Home Assistant ne change pas. Quand des panneaux sont ajoutés, renommés ou supprimés dans Home Assistant, Alarmstrong s'adapte tout seul. Un panneau que vous n'avez pas coché le reste.

## Utilisation

### La vue d'ensemble

![Vue d'ensemble](main.webp)

- Chaque panneau a une carte avec son état : vert signifie désarmé, bleu armé, orange un délai et rouge une alarme.
- Les boutons permettent de choisir le mode. Les modes proposés sont ceux configurés dans Alarmo pour le panneau.
- Quand le système est armé, vous pouvez passer directement à un autre mode. Pendant un compte à rebours ou une alarme, il n'y a que « Désarmer ».
- Appuyez sur la carte pour ouvrir la page de détail. Vous pouvez aussi balayer vers le côté ou appuyer sur les points en bas ; ils montrent l'état de chaque panneau dans sa couleur.
- Si vous n'avez choisi qu'un seul panneau, vous voyez directement sa page de détail.

### La page de détail

![Page de détail](detail.webp)

- Sous l'état se trouvent les capteurs du panneau : s'ils sont ouverts ou fermés, et dans quels modes Alarmo les surveille.
- « Événements récents » déplie l'historique des 7 derniers jours, avec le nom de la personne si Alarmo le connaît.

### Saisir un code

![Clavier](code.webp)

C'est dans Alarmo que vous définissez si un code est nécessaire, séparément pour armer, désarmer et changer de mode. Alarmstrong ne le demande que si Alarmo l'exige, et ne l'enregistre jamais.

### Capteurs ouverts

![Message sur les capteurs ouverts](open_sensors.webp)

Si une fenêtre ou une porte ouverte empêche l'armement, l'application indique les capteurs concernés. Fermez-les et réessayez, ou appuyez sur « Armer quand même ». Les capteurs ouverts ne sont alors pas surveillés. Alarmo vérifie de nouveau les capteurs à la fin du délai de sortie ; le message peut donc aussi n'apparaître qu'à ce moment-là. Il s'affiche uniquement sur l'appareil depuis lequel vous avez armé.

### Maître et zones

Quand une zone se déclenche, le maître d'Alarmo se déclenche aussi. Si vous ne désarmez que la zone, le maître reste déclenché tant qu'une autre zone est encore armée. Alarmstrong vous demande alors s'il faut désarmer aussi le maître. Dans l'onglet « Comportement », vous pouvez automatiser cela. Désarmer le maître désarme toujours toutes les zones.

## Délai d'entrée et alarme

![Alarme en plein écran](alarm.webp)

- Si quelqu'un entre sans désarmer, le délai d'entrée démarre. Le téléphone avertit par un son, une vibration et un compte à rebours.
- Quand l'alarme se déclenche, le téléphone sonne avec son propre son et, si vous le souhaitez, affiche l'alarme sur l'écran de verrouillage.
- Vous pouvez couper le son sur le téléphone. Le système d'alarme à la maison continue jusqu'à ce que vous désarmiez.

### Sons et comportement

![Onglet Comportement](settings_behavior.webp)

- L'avertissement et l'alarme ont chacun leur propre son, que vous pouvez choisir et tester.
- « Même en mode silencieux » joue le son au volume des alarmes. En mode « Ne pas déranger », les alarmes doivent être autorisées pour cela.
- « Afficher sur l'écran de verrouillage » allume l'écran quand l'alarme se déclenche.

### Surveiller en arrière-plan

Pour que les avertissements et les alarmes arrivent même quand l'application est fermée, Alarmstrong garde la connexion à Home Assistant ouverte. Android affiche pour cela une notification silencieuse et permanente. Autorisez les notifications et désactivez l'optimisation de la batterie pour Alarmstrong, sinon un avertissement peut arriver trop tard. Votre téléphone doit pouvoir joindre Home Assistant, même en déplacement.

Ne comptez pas uniquement sur le téléphone : sans réseau, avec une batterie vide ou un appareil éteint, aucun avertissement n'arrive. L'application ne remplace pas une sirène.

## Partager la configuration

![Onglet Partage](settings_share.webp)

- « Exporter » enregistre l'adresse, le jeton et les panneaux dans un fichier, chiffré avec un mot de passe de votre choix.
- « Importer » lit le fichier sur un autre appareil. Appuyez ensuite sur « Enregistrer ».
- Ne donnez le fichier et le mot de passe qu'à des personnes autorisées à commander votre système d'alarme. Les codes d'alarme n'y figurent jamais.

## Widget

- Sous forme de widget, un panneau se commande aussi depuis l'écran d'accueil et, sur les téléphones qui y proposent des widgets, depuis l'écran de verrouillage. Ajoutez un widget pour chaque panneau souhaité. En l'ajoutant, vous choisissez aussi son thème, la couleur et l'opacité de la carte ainsi que la couleur du texte. Les téléphones Samsung ne le proposent pas sur l'écran de verrouillage.
- Pour l'ajouter, appuyez longuement sur un emplacement libre de l'écran d'accueil, choisissez « Widgets », puis Alarmstrong.
- Si aucun code n'est nécessaire et que le téléphone est verrouillé, le widget demande de le déverrouiller avant de désarmer ou de changer de mode. L'armement est immédiat.
- Si des capteurs ouverts empêchent l'armement, le widget le signale. Touchez le message pour les voir et, si vous le souhaitez, armer quand même.
- Avec la surveillance en arrière-plan, le widget est toujours à jour. Sans elle, il indique quand l'état a été connu pour la dernière fois et s'actualise d'une simple pression.

<!-- Watch app: not on Google Play yet
## Montre

![Alarmstrong sur la montre](watch.webp)

- Alarmstrong existe aussi pour les montres Wear OS. Il n'y a rien à configurer sur la montre : la connexion et les panneaux viennent du téléphone.
- Vous voyez l'état, vous armez et désarmez, avec un code si nécessaire. Balayez vers le côté pour changer de panneau.
- Si la montre ne peut pas joindre Home Assistant elle-même, tout passe par le téléphone. Elle affiche alors « Via le téléphone ».
- Le délai d'entrée et l'alarme font vibrer votre poignet. Ces avertissements viennent du téléphone ; la surveillance en arrière-plan doit donc y être activée. Couper le son sur la montre ou sur le téléphone arrête les deux.
-->

## Si quelque chose ne fonctionne pas

- Pas de connexion : vérifiez l'adresse et le jeton avec « Tester la connexion ». Si cela ne fonctionne qu'à la maison, l'adresse n'est pas accessible de l'extérieur.
- Aucun panneau trouvé : Alarmo doit être installé dans Home Assistant avec au moins un mode configuré.
- Les avertissements arrivent en retard ou pas du tout : dans l'onglet « Comportement », vérifiez la surveillance en arrière-plan, les notifications et l'optimisation de la batterie. Certains fabricants ajoutent d'autres fonctions d'économie d'énergie dans les paramètres Android.
- « Alarmo n'autorise pas cette action » : le code n'est pas valable pour cette action, ou le mode n'est pas configuré pour le panneau.

## Confidentialité

Alarmstrong ne collecte aucune donnée et ne contient aucune publicité. Le jeton est enregistré chiffré sur votre appareil, et les codes d'alarme ne sont jamais enregistrés. Pour lire le texte complet, ouvrez « Politique de confidentialité » en bas des paramètres.
