# Aide

Avec Alarmstrong (prononcé « Al Armstrong »), vous commandez votre système d'alarme Alarmo dans Home Assistant. L'application vous montre l'état du système et vous permet de l'armer ou de le désarmer. Votre téléphone vous avertit quand un délai d'entrée démarre ou qu'une alarme se déclenche. Pour cela, l'application se connecte directement à votre Home Assistant et n'utilise aucun autre serveur.

[toc] Sommaire

## Configuration

Il vous faut un Home Assistant avec l'intégration Alarmo configurée. Tout le reste se fait dans les paramètres, que vous ouvrez avec la roue dentée en haut à droite. Les modifications ne s'appliquent que lorsque vous appuyez sur « Enregistrer ».

### Connexion à Home Assistant

![Onglet Connexion](settings_connection.webp)

- URL de Home Assistant : l'adresse que vous ouvrez aussi dans le navigateur web, avec http:// ou https:// et le port, si nécessaire.
- Jeton d'accès longue durée : créez-le dans Home Assistant, dans votre profil, sous « Sécurité ». Copiez-le aussitôt, car Home Assistant ne l'affiche qu'une seule fois. L'utilisateur n'a pas besoin de droits d'administrateur pour cela.
- « Tester la connexion » vérifie les deux et vous indique combien de panneaux Alarmo ont été trouvés. Si vous avez modifié l'un des deux, l'application vérifie aussi la connexion lorsque vous appuyez sur « Enregistrer » et n'enregistre que si elle fonctionne.
- Vous trouverez une explication détaillée des champs en appuyant sur le (i) situé à côté.

### Panneaux et thème

![Onglet Affichage](settings_display.webp)

- Dans l'onglet « Affichage », vous choisissez un thème clair ou sombre, ou suivez celui du système.
- Les panneaux Alarmo se trouvent en dessous. Un panneau est soit une zone individuelle, soit le maître, qui regroupe toutes les zones. Cochez chaque panneau que vous souhaitez commander.
- Faites glisser un panneau par sa poignée pour changer l'ordre.
- Avec le crayon, vous pouvez donner à un panneau son propre nom et une icône. Son nom dans Home Assistant ne change pas. Quand des panneaux sont ajoutés, renommés ou supprimés dans Home Assistant, Alarmstrong reprend ces changements automatiquement. Un panneau que vous n'avez pas coché le reste.

## Utilisation

### La vue d'ensemble

![Vue d'ensemble](main.webp)

- Chaque panneau a une carte dont la couleur indique l'état. Le vert signifie désarmé et le bleu armé, tandis que l'orange correspond à un délai et le rouge à une alarme.
- Les boutons vous permettent de choisir l'un des modes configurés dans Alarmo pour le panneau.
- Quand le système est armé, vous pouvez passer directement à un autre mode. Pendant un compte à rebours ou une alarme, il n'y a que « Désarmer ».
- Appuyez sur la carte pour ouvrir la page de détail. Vous pouvez aussi balayer vers le côté ou appuyer sur les points en bas, qui indiquent eux aussi l'état de chaque panneau par leur couleur.
- Si vous n'avez choisi qu'un seul panneau, vous voyez directement sa page de détail.

### La page de détail

![Page de détail](detail.webp)

- Sous l'état se trouvent les capteurs du panneau. Vous y voyez s'ils sont ouverts ou fermés et dans quels modes Alarmo les surveille.
- « Événements récents » déplie l'historique des 7 derniers jours. Si Alarmo sait qui a commandé le système, le nom de la personne est également affiché.

### Capteurs dans l'historique

« Événements récents » indique quand un panneau a été armé ou désarmé et quand une alarme s'est déclenchée. En cas d'alarme, le capteur qui l'a déclenchée est également affiché. Vous pouvez aussi activer l'historique détaillé de certains capteurs. Vous voyez alors également, par exemple, quand une porte a été ouverte et fermée ou quand un mouvement a été détecté. Cette fonction est désactivée par défaut. Vous l'activez pour chaque capteur souhaité à l'aide d'une étiquette dans Home Assistant :

- Dans Home Assistant, ouvrez « Paramètres > Pièces, étiquettes et zones » et créez une étiquette portant exactement le nom « Alarmstrong History ».
- Ouvrez le capteur et ajoutez l'étiquette dans ses paramètres. Elle doit être attribuée à l'entité elle-même, car une étiquette sur l'appareil n'est pas prise en compte.
- L'application applique aussitôt la modification et affiche le capteur sur tous les téléphones qui utilisent ce Home Assistant. Si vous retirez l'étiquette, le capteur disparaît de l'historique.
- Si un capteur a été configuré en YAML sans « unique_id », Home Assistant ne peut pas lui attribuer d'étiquette. Dans ce cas, ajoutez d'abord un « unique_id ».
- Home Assistant continue lui-même d'enregistrer tous les capteurs, quoi qu'affiche l'application. Si vous ne le souhaitez pas, excluez-les de l'enregistrement dans Home Assistant.

### Saisir un code

![Clavier](code.webp)

C'est dans Alarmo que vous définissez si un code est nécessaire pour armer, pour désarmer ou pour changer de mode. Alarmstrong ne le demande que si Alarmo l'exige. Le code n'est pas enregistré.

### Capteurs ouverts

![Message sur les capteurs ouverts](open_sensors.webp)

Si une fenêtre ou une porte ouverte empêche l'armement, l'application vous montre quels capteurs sont concernés. Vous pouvez les fermer et réessayer, ou appuyer sur « Armer quand même ». Dans ce cas, les capteurs ouverts ne sont pas surveillés. Comme Alarmo vérifie de nouveau les capteurs à la fin du délai de sortie, il se peut que le message n'apparaisse qu'à ce moment-là. Il s'affiche uniquement sur l'appareil depuis lequel vous avez armé.

### Maître et zones

Quand une zone déclenche une alarme, le maître d'Alarmo est toujours déclenché lui aussi. Si vous ne désarmez ensuite que la zone, le maître reste déclenché tant qu'une autre zone est encore armée. Dans ce cas, Alarmstrong vous demande si vous voulez aussi désarmer le maître. Un réglage de l'onglet « Comportement » permet de le faire automatiquement. Quand vous désarmez le maître, toutes les zones sont désarmées en même temps.

## Délai d'entrée et alarme

![Alarme en plein écran](alarm.webp)

- Si quelqu'un entre dans la maison alors que le système est armé, le délai d'entrée démarre. Votre téléphone émet alors un son d'avertissement, vibre et affiche un compte à rebours.
- Quand l'alarme se déclenche, le téléphone sonne avec un son distinct. Si vous le souhaitez, l'alarme s'affiche aussi sur l'écran de verrouillage. Vous pouvez également activer cet affichage pour le délai d'entrée et son compte à rebours.
- Vous pouvez couper le son sur le téléphone. L'alarme à la maison continue malgré tout jusqu'à ce que vous désarmiez le système.

### Sons et comportement

![Onglet Comportement](settings_behavior.webp)

- Vous pouvez choisir et tester un son différent pour l'avertissement et pour l'alarme.
- « Même en mode silencieux » joue le son au volume des alarmes. En mode « Ne pas déranger », les alarmes doivent être autorisées pour cela.
- « Afficher sur l'écran de verrouillage » allume l'écran pendant le délai d'entrée ou quand l'alarme se déclenche. Vous pouvez régler cela séparément pour chacun des deux cas.

### Surveiller en arrière-plan

Pour que les avertissements et les alarmes arrivent même quand l'application est fermée, Alarmstrong garde la connexion à Home Assistant ouverte. Android affiche pour cela une notification silencieuse et permanente. Pour qu'aucun avertissement n'arrive trop tard, autorisez les notifications et désactivez l'optimisation de la batterie pour Alarmstrong. Votre téléphone doit aussi pouvoir joindre Home Assistant quand vous n'êtes pas chez vous.

Ne comptez pas uniquement sur le téléphone. S'il n'a pas de réseau, si sa batterie est vide ou s'il est éteint, vous ne recevrez aucun avertissement. L'application ne remplace donc pas une sirène.

## Partager la configuration

![Onglet Partage](settings_share.webp)

- « Exporter » enregistre l'adresse, le jeton et les panneaux dans un fichier chiffré avec un mot de passe de votre choix.
- « Importer » lit le fichier sur un autre appareil. Appuyez ensuite sur « Enregistrer ».
- Ne donnez le fichier et le mot de passe qu'à des personnes autorisées à commander votre système d'alarme. Vos codes d'alarme ne figurent pas dans le fichier.

## Widget

- Avec un widget, vous pouvez commander un panneau directement depuis l'écran d'accueil. Si votre téléphone prend en charge les widgets sur l'écran de verrouillage, vous pouvez aussi l'utiliser à cet endroit. Ce n'est pas possible sur les téléphones Samsung. Vous ajoutez un widget distinct pour chaque panneau et pouvez en régler le thème, la couleur du texte ainsi que la couleur et l'opacité de la carte.
- Pour l'ajouter, appuyez longuement sur un emplacement libre de l'écran d'accueil, choisissez « Widgets », puis Alarmstrong.
- Si aucun code n'est nécessaire et que le téléphone est verrouillé, vous devez le déverrouiller avant de pouvoir désarmer ou changer de mode avec le widget. L'armement fonctionne aussi quand le téléphone est verrouillé.
- Si des capteurs ouverts empêchent l'armement, le widget affiche un message. Appuyez dessus pour voir quels capteurs sont concernés. De là, vous pouvez aussi armer quand même.
- Tant que la surveillance en arrière-plan est activée, le widget est toujours à jour. Sinon, il indique de quand date l'état affiché, et vous pouvez l'actualiser en appuyant dessus.

<!-- Watch app: not on Google Play yet
## Montre

![Alarmstrong sur la montre](watch.webp)

- Alarmstrong existe aussi pour les montres Wear OS. Vous n'avez rien à configurer sur la montre, car elle reprend la connexion et les panneaux du téléphone.
- La montre affiche l'état du système et vous permet de l'armer ou de le désarmer. Si un code est nécessaire, vous le saisissez sur la montre. Balayez vers le côté pour changer de panneau.
- Si la montre ne peut pas joindre Home Assistant elle-même, elle utilise la connexion du téléphone et affiche « Via le téléphone ».
- La montre vibre pendant un délai d'entrée et quand l'alarme se déclenche. Comme ces avertissements viennent du téléphone, la surveillance en arrière-plan doit y être activée. Si vous coupez le son sur l'un des deux appareils, l'autre se tait aussi.
-->

## Si quelque chose ne fonctionne pas

- Pas de connexion : vérifiez l'adresse et le jeton avec « Tester la connexion ». Si cela ne fonctionne qu'à la maison, l'adresse n'est pas accessible de l'extérieur.
- Aucun panneau trouvé : Alarmo doit être installé dans Home Assistant avec au moins un mode configuré.
- Les avertissements arrivent en retard ou pas du tout : dans l'onglet « Comportement », vérifiez la surveillance en arrière-plan, les notifications et l'optimisation de la batterie. Certains fabricants ajoutent d'autres fonctions d'économie d'énergie dans les paramètres Android.
- « Alarmo n'autorise pas cette action » : le code n'est pas valable pour cette action, ou le mode n'est pas configuré pour le panneau.

## Confidentialité

Alarmstrong ne collecte aucune donnée et ne contient aucune publicité. Votre jeton est enregistré chiffré sur votre appareil. L'application n'enregistre pas les codes d'alarme. Vous trouverez le texte complet sous « Politique de confidentialité », en bas des paramètres.
