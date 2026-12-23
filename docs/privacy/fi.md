# Tietosuojaseloste

[العربية](ar.md) | [Dansk](da.md) | [Deutsch](de.md) | [Ελληνικά](el.md) | [English](../../PRIVACY.md) | [Español](es.md) | **Suomi** | [Français](fr.md) | [Íslenska](is.md) | [Italiano](it.md) | [日本語](ja.md) | [한국어](ko.md) | [Norsk bokmål](nb.md) | [Nederlands](nl.md) | [Polski](pl.md) | [Português](pt.md) | [Português (Brasil)](pt-BR.md) | [Русский](ru.md) | [Svenska](sv.md) | [Türkçe](tr.md) | [Українська](uk.md)

## 1. Yleistä

Alarmstrong ohjaa Alarmo-hälytysjärjestelmää Home Assistantissa. Kehittäjä ei kerää, tallenna eikä käsittele käyttäjien henkilötietoja.

## 2. Verkkoliikenne

Sovellus on yhteydessä vain käyttäjän määrittämään Home Assistant -palvelimeen. Se siirtää hälytysjärjestelmän ohjaamiseen ja valvontaan tarvittavat tiedot: käyttötunnuksen, komennot, syötetyn hälytyskoodin sekä paneelien ja niiden antureiden tilat ja historian.

https://-osoitetta käytettäessä yhteys on salattu. http://-osoitetta käytettäessä se ei ole salattu; sovellus varoittaa ennen tällaisen osoitteen käyttöä.

Jos taustavalvonta on käytössä, sovellus pitää tämän yhteyden auki myös silloin, kun sovellus on suljettu.

## 3. Laitteessa olevat tiedot

- Home Assistant -palvelimen osoite
- käyttötunnus, salattu Android Keystoren avaimella
- valitut paneelit nimineen ja kuvakkeineen, paneelien viimeksi tiedetty tila (widgetejä varten) sekä sovelluksen asetukset

Hälytyskoodeja ei koskaan tallenneta. Historia ladataan vain näytettäväksi, eikä sitä tallenneta.

Viedyt määritykset sisältävät osoitteen, tunnuksen ja paneelit salattuina käyttäjän valitsemalla salasanalla. Käyttäjä päättää, minne tiedosto tallennetaan ja kuka sen saa.

Jos laitepariksi on liitetty kello, jossa on Alarmstrong, puhelin lähettää osoitteen, tunnuksen, valitut paneelit ja käynnissä olevat varoitukset kelloon Google Play Palveluiden (Wear OS) kautta. Kun kello ei itse saa yhteyttä Home Assistantiin, myös tilat, komennot ja syötetty hälytyskoodi kulkevat tätä kautta puhelimen välityksellä. Kello tallentaa tunnuksen salattuna eikä koskaan tallenna hälytyskoodeja.

## 4. Käyttöoikeudet

- Verkko: yhteys Home Assistantiin
- Ilmoitukset, koko näytön näkymä ja värinä: varoitus sisääntuloviiveestä ja hälytyksestä
- Etualan palvelu, käynnistys laitteen käynnistyttyä, poikkeus akun optimoinnista: valvonta taustalla

## 5. Kolmannet osapuolet

Sovellus ei sisällä analytiikkaa eikä mainoksia. Asetuksissa oleva Ko-fi-linkki avaa verkkoselaimen vasta vahvistuksen jälkeen; siellä sovelletaan Ko-fin tietosuojaselostetta.

## 6. Muutokset

Tätä tietosuojaselostetta voidaan päivittää, kun sovellus tai lainsäädännön vaatimukset muuttuvat.

## 7. Yhteystiedot

Tietosuojaa koskevat kysymykset: alarmstrong@robnice.de
