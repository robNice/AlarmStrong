# Politique de confidentialité

[العربية](ar.md) | [Dansk](da.md) | [Deutsch](de.md) | [Ελληνικά](el.md) | [English](../../PRIVACY.md) | [Español](es.md) | [Suomi](fi.md) | **Français** | [Íslenska](is.md) | [Italiano](it.md) | [日本語](ja.md) | [한국어](ko.md) | [Norsk bokmål](nb.md) | [Nederlands](nl.md) | [Polski](pl.md) | [Português](pt.md) | [Português (Brasil)](pt-BR.md) | [Русский](ru.md) | [Svenska](sv.md) | [Türkçe](tr.md) | [Українська](uk.md)

## 1. Généralités

Alarmstrong commande un système d'alarme Alarmo dans Home Assistant. Le développeur ne collecte, n'enregistre ni ne traite aucune donnée personnelle des utilisateurs.

## 2. Communication réseau

L'application communique uniquement avec le serveur Home Assistant défini par l'utilisateur. Elle transmet ce qui est nécessaire pour commander et surveiller le système d'alarme : le jeton d'accès, les commandes, un code d'alarme saisi, ainsi que les états et l'historique des panneaux et de leurs capteurs.

Avec une adresse https://, ces données sont chiffrées. Avec une adresse http://, elles ne le sont pas ; l'application avertit avant qu'une telle adresse soit utilisée.

Si la surveillance en arrière-plan est activée, l'application garde cette connexion ouverte même lorsqu'elle est fermée.

## 3. Données sur l'appareil

- adresse du serveur Home Assistant
- jeton d'accès, chiffré avec une clé de l'Android Keystore
- panneaux choisis avec leurs noms et icônes, dernier état connu des panneaux (pour les widgets) et paramètres de l'application

Les codes d'alarme ne sont jamais enregistrés. L'historique est chargé uniquement pour l'affichage et n'est pas enregistré.

Une configuration exportée contient l'adresse, le jeton et les panneaux, chiffrés avec le mot de passe choisi par l'utilisateur. L'utilisateur décide où le fichier est stocké et qui le reçoit.

Si une montre avec Alarmstrong est associée, le téléphone envoie l'adresse, le jeton, les panneaux choisis et les avertissements en cours à cette montre par l'intermédiaire des services Google Play (Wear OS). Tant que la montre ne peut pas joindre Home Assistant elle-même, les états, les commandes et un code d'alarme saisi passent aussi par cette voie via le téléphone. La montre enregistre le jeton sous forme chiffrée et n'enregistre jamais les codes d'alarme.

## 4. Autorisations

- Réseau : connexion à Home Assistant
- Notifications, affichage en plein écran et vibration : avertissement en cas de délai d'entrée et d'alarme
- Service de premier plan, démarrage après la mise en marche, exception à l'optimisation de la batterie : surveillance en arrière-plan

## 5. Tiers

L'application ne contient ni outil d'analyse ni publicité. Le lien vers Ko-fi dans les paramètres n'ouvre le navigateur web qu'après confirmation ; la politique de confidentialité de Ko-fi s'y applique.

## 6. Modifications

Cette politique de confidentialité peut être mise à jour si l'application ou les exigences légales changent.

## 7. Contact

Questions sur la confidentialité : alarmstrong@robnice.de
