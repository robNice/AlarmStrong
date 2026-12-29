# Ohje

Alarmstrong (lausutaan ”Al Armstrong”) ohjaa Alarmo-hälytysjärjestelmääsi Home Assistantissa. Sovellus näyttää järjestelmän tilan, ja voit sillä virittää järjestelmän tai poistaa virityksen. Puhelimesi varoittaa sinua, kun sisääntuloviive käynnistyy tai hälytys laukeaa. Tätä varten sovellus on suoraan yhteydessä Home Assistantiisi eikä käytä muita palvelimia.

[toc] Sisältö

## Käyttöönotto

Tarvitset Home Assistantin, jossa Alarmo-integraatio on määritetty. Kaikki muu tehdään asetuksissa, jotka avaat oikean yläkulman rataskuvakkeesta. Muutokset tulevat voimaan vasta, kun napautat ”Tallenna”.

### Yhteys Home Assistantiin

![Yhteys-välilehti](settings_connection.webp)

- Home Assistantin URL-osoite: osoite, jonka avaat myös verkkoselaimessa, mukaan http:// tai https:// ja tarvittaessa portti.
- Pitkäaikainen käyttötunnus: luo se Home Assistantissa profiilisi kohdassa ”Turvallisuus”. Kopioi se heti, koska Home Assistant näyttää sen vain kerran. Käyttäjä ei tarvitse siihen järjestelmänvalvojan oikeuksia.
- ”Testaa yhteys” tarkistaa molemmat ja kertoo, montako Alarmo-paneelia löytyi. Jos muutit jompaakumpaa, sovellus tarkistaa yhteyden myös, kun napautat ”Tallenna”, ja tallentaa vasta, kun yhteys toimii.
- Kenttien vieressä olevasta (i)-kuvakkeesta löydät niille tarkemman selityksen.

### Paneelit ja teema

![Näyttö-välilehti](settings_display.webp)

- Välilehdellä ”Näyttö” valitset vaalean tai tumman teeman tai järjestelmän mukaisen teeman.
- Alempana ovat Alarmo-paneelit. Paneeli on joko yksittäinen alue tai pääpaneeli (master), joka yhdistää kaikki alueet. Valitse jokainen paneeli, jota haluat ohjata.
- Muuta järjestystä vetämällä paneelia kahvasta.
- Kynäkuvakkeesta voit antaa paneelille oman nimen ja kuvakkeen. Sen nimi Home Assistantissa ei muutu. Kun Home Assistantissa lisätään, nimetään uudelleen tai poistetaan paneeleja, Alarmstrong ottaa muutoksen huomioon itsestään. Paneeli, jota et ole valinnut, pysyy valitsematta.

## Sovelluksen käyttö

### Yleiskuva

![Yleiskuva](main.webp)

- Jokaisella paneelilla on kortti, jonka väri kertoo tilan. Vihreä tarkoittaa, että viritys on pois päältä, ja sininen, että paneeli on viritetty. Oranssi on viiveen ja punainen hälytyksen merkki.
- Painikkeilla valitset jonkin niistä tiloista, jotka paneelille on määritetty Alarmossa.
- Kun järjestelmä on viritetty, voit vaihtaa suoraan toiseen tilaan. Ajanlaskun tai hälytyksen aikana käytettävissä on vain ”Poista viritys”.
- Avaa tietosivu napauttamalla korttia. Voit myös pyyhkäistä sivulle tai napauttaa alareunan pisteitä, joiden väri kertoo myös kunkin paneelin tilan.
- Jos valitsit vain yhden paneelin, näet sen tietosivun heti.

### Tietosivu

![Tietosivu](detail.webp)

- Tilan alta löydät paneelin anturit. Näet, ovatko ne auki vai kiinni ja missä tiloissa Alarmo valvoo niitä.
- ”Viimeisimmät tapahtumat” avaa viimeisten 7 päivän historian. Jos Alarmo tietää, kuka järjestelmää on käyttänyt, myös henkilön nimi näytetään.

### Anturit historiassa

”Viimeisimmät tapahtumat” näyttää, milloin paneeli viritettiin tai kytkettiin pois ja milloin tuli hälytys. Hälytyksen kohdalla näkyy myös anturi, joka laukaisi sen. Voit lisäksi ottaa käyttöön yksittäisten anturien tarkan historian. Silloin näet esimerkiksi myös, milloin ovi avattiin ja suljettiin tai milloin havaittiin liikettä. Oletuksena tämä ei ole käytössä. Otat sen käyttöön jokaiselle haluamallesi anturille tunnisteella (Label) Home Assistantissa:

- Avaa Home Assistantissa ”Asetukset” ja sieltä alueiden, tunnisteiden (Labels) ja vyöhykkeiden sivu. Luo tunniste, jonka nimi on täsmälleen ”Alarmstrong History”.
- Avaa anturi ja lisää tunniste sen asetuksissa. Tunnisteen on oltava itse entiteetillä, koska laitteelle annettua tunnistetta ei huomioida.
- Sovellus ottaa muutoksen heti käyttöön ja näyttää anturin kaikissa puhelimissa, jotka käyttävät tätä Home Assistantia. Jos poistat tunnisteen, anturi katoaa taas historiasta.
- Jos anturi on määritetty YAML-tiedostossa ilman ”unique_id”-arvoa, Home Assistant ei voi antaa sille tunnistetta. Lisää silloin ensin ”unique_id”.
- Home Assistant itse tallentaa edelleen kaikkien antureiden tiedot riippumatta siitä, mitä sovellus näyttää. Jos et halua sitä, jätä ne pois tallennuksesta Home Assistantissa.

### Koodin syöttäminen

![Näppäimistö](code.webp)

Alarmossa päätät, tarvitaanko koodi virittämiseen, virityksen poistamiseen tai tilan vaihtamiseen. Alarmstrong kysyy koodia vain, kun Alarmo vaatii sen. Koodia ei tallenneta.

### Avoimet anturit

![Ilmoitus avoimista antureista](open_sensors.webp)

Jos avoin ikkuna tai ovi estää virittämisen, sovellus näyttää, mistä antureista on kyse. Voit sulkea ne ja yrittää uudelleen tai napauttaa ”Viritä silti”. Jälkimmäisessä tapauksessa avoimia antureita ei valvota. Koska Alarmo tarkistaa anturit uudelleen poistumisviiveen lopussa, ilmoitus voi tulla vasta silloin. Se näkyy vain laitteessa, jolla viritit.

### Pääpaneeli ja alueet

Kun alueen hälytys laukeaa, myös Alarmon pääpaneelin hälytys laukeaa aina. Jos poistat sen jälkeen vain alueen virityksen, pääpaneeli jää hälytystilaan niin kauan kuin jokin toinen alue on yhä viritetty. Tällöin Alarmstrong kysyy, haluatko poistaa myös pääpaneelin virityksen. Välilehden ”Toiminta” asetuksella voit antaa tämän tapahtua automaattisesti. Kun poistat pääpaneelin virityksen, samalla poistuu kaikkien alueiden viritys.

## Sisääntuloviive ja hälytys

![Hälytys koko näytöllä](alarm.webp)

- Jos joku tulee taloon järjestelmän ollessa viritettynä, sisääntuloviive käynnistyy. Puhelimesi soittaa silloin varoitusäänen, värisee ja näyttää ajanlaskun.
- Kun hälytys laukeaa, puhelin soi erillisellä äänellä. Halutessasi hälytys näkyy myös lukitusnäytön päällä. Voit ottaa tämän käyttöön myös sisääntuloviiveelle ja sen ajanlaskulle.
- Voit sammuttaa äänen puhelimesta. Hälytys kotona jatkuu silti, kunnes poistat järjestelmän virityksen.

### Äänet ja toiminta

![Toiminta-välilehti](settings_behavior.webp)

- Voit valita ja testata varoitukselle ja hälytykselle omat äänet.
- ”Myös äänettömässä tilassa” toistaa äänen herätysten äänenvoimakkuudella. ”Älä häiritse” -tilassa herätysten on oltava sallittuja, jotta tämä toimii.
- ”Näytä lukitusnäytön päällä” käynnistää näytön sisääntuloviiveen aikana tai kun hälytys laukeaa. Voit asettaa tämän kummallekin tapaukselle erikseen.

### Valvonta taustalla

Jotta varoitukset ja hälytykset tulevat perille sovelluksen ollessa suljettuna, Alarmstrong pitää yhteyden Home Assistantiin auki. Android näyttää tästä äänettömän, pysyvän ilmoituksen. Salli ilmoitukset ja poista akun optimointi käytöstä Alarmstrongilta, jotta mikään varoitus ei tule liian myöhään. Puhelimen on lisäksi saatava yhteys Home Assistantiin myös silloin, kun et ole kotona.

Älä luota pelkkään puhelimeen. Jos sillä ei ole verkkoyhteyttä, sen akku on tyhjä tai se on sammutettu, et saa varoitusta. Sovellus ei siksi korvaa sireeniä.

## Määritysten jakaminen

![Jaa-välilehti](settings_share.webp)

- ”Vie” tallentaa osoitteen, tunnuksen ja paneelit tiedostoon, joka on salattu valitsemallasi salasanalla.
- ”Tuo” lukee tiedoston toisessa laitteessa. Napauta sen jälkeen ”Tallenna”.
- Anna tiedosto ja salasana vain henkilöille, jotka saavat ohjata hälytysjärjestelmääsi. Hälytyskoodisi eivät sisälly tiedostoon.

## Widget

- Widgetillä voit ohjata paneelia suoraan aloitusnäytöltä. Jos puhelimesi tukee widgetejä lukitusnäytöllä, voit käyttää sitä myös siellä. Samsung-puhelimissa tämä ei ole mahdollista. Jokaiselle paneelille lisätään oma widget, jolle voit asettaa teeman, tekstin värin sekä kortin värin ja peittävyyden.
- Lisää widget painamalla pitkään aloitusnäytön tyhjää kohtaa, valitsemalla ”Widgetit” ja sitten Alarmstrong.
- Jos koodia ei tarvita ja puhelin on lukittu, sinun on avattava lukitus, ennen kuin voit poistaa virityksen tai vaihtaa tilaa widgetillä. Virittäminen onnistuu myös puhelimen ollessa lukittuna.
- Jos avoimet anturit estävät virittämisen, widget näyttää viestin. Napauta sitä, niin näet, mistä antureista on kyse. Siellä voit myös virittää silti.
- Kun valvonta taustalla on päällä, widget on aina ajan tasalla. Muuten se näyttää, kuinka vanha tilatieto on, ja voit päivittää sen napauttamalla.

<!-- Watch app: not on Google Play yet
## Kello

![Alarmstrong kellossa](watch.webp)

- Alarmstrong on saatavilla myös Wear OS -kelloille. Kellossa sinun ei tarvitse määrittää mitään, koska se saa yhteyden ja paneelit puhelimesta.
- Kello näyttää järjestelmän tilan, ja voit sillä virittää järjestelmän tai poistaa virityksen. Jos koodi tarvitaan, syötät sen kellossa. Vaihda paneelia pyyhkäisemällä sivulle.
- Jos kello ei itse saa yhteyttä Home Assistantiin, se käyttää puhelimen yhteyttä ja näyttää tekstin ”Puhelimen kautta”.
- Kello värisee sisääntuloviiveen aikana ja hälytyksen lauetessa. Koska nämä varoitukset tulevat puhelimesta, taustavalvonnan on oltava siellä käytössä. Jos mykistät toisen laitteista, myös toinen hiljenee.
-->

## Jos jokin ei toimi

- Ei yhteyttä: tarkista osoite ja tunnus painikkeella ”Testaa yhteys”. Jos yhteys toimii vain kotona, osoitteeseen ei pääse ulkoverkosta.
- Paneelia ei löytynyt: Alarmon on oltava asennettuna Home Assistantiin ja vähintään yhden tilan määritettynä.
- Varoitukset tulevat myöhässä tai eivät lainkaan: tarkista välilehdeltä ”Toiminta” taustavalvonta, ilmoitukset ja akun optimointi. Joillakin valmistajilla on lisäksi omia virransäästötoimintoja Androidin asetuksissa.
- ”Alarmo ei salli tätä toimintoa”: koodi ei kelpaa tähän toimintoon tai tilaa ei ole määritetty paneelille.

## Tietosuoja

Alarmstrong ei kerää tietoja eikä sisällä mainoksia. Tunnuksesi tallennetaan salattuna laitteeseesi. Sovellus ei tallenna hälytyskoodeja. Löydät koko selosteen asetusten alareunasta kohdasta ”Tietosuojaseloste”.
