# Ohje

Alarmstrong (lausutaan ”Al Armstrong”) ohjaa Alarmo-hälytysjärjestelmääsi Home Assistantissa: näet sen tilan, voit virittää sen ja poistaa virityksen ja saat varoituksen sisääntuloviiveestä tai hälytyksestä. Sovellus on suoraan yhteydessä Home Assistantiisi ilman muita palvelimia välissä.

[toc] Sisältö

## Käyttöönotto

Tarvitset Home Assistantin, jossa Alarmo-integraatio on määritetty. Kaikki muu tehdään asetuksissa, jotka avaat oikean yläkulman rataskuvakkeesta. Muutokset tulevat voimaan vasta, kun napautat ”Tallenna”.

### Yhteys Home Assistantiin

![Yhteys-välilehti](settings_connection.webp)

- Home Assistantin URL-osoite: osoite, jonka avaat myös verkkoselaimessa, mukaan http:// tai https:// ja tarvittaessa portti.
- Pitkäaikainen käyttötunnus: luo se Home Assistantissa profiilisi kohdassa ”Turvallisuus”. Home Assistant näyttää sen vain kerran, joten kopioi se heti.
- ”Testaa yhteys” tarkistaa molemmat ja kertoo, montako Alarmo-paneelia löytyi.
- Kenttien vieressä oleva (i) kertoo niistä tarkemmin.

### Paneelit ja teema

![Näyttö-välilehti](settings_display.webp)

- Välilehdellä ”Näyttö” valitset vaalean tai tumman teeman tai järjestelmän mukaisen teeman.
- Alempana ovat Alarmo-paneelit. Paneeli on joko yksittäinen alue tai pääpaneeli (master), joka yhdistää kaikki alueet. Valitse jokainen paneeli, jota haluat ohjata.
- Muuta järjestystä vetämällä paneelia kahvasta.
- Kynäkuvakkeesta annat paneelille oman nimen ja kuvakkeen. Sen nimi Home Assistantissa ei muutu. Kun Home Assistantissa lisätään, nimetään uudelleen tai poistetaan paneeleja, Alarmstrong mukautuu itsestään. Paneeli, jota et ole valinnut, pysyy valitsematta.

## Sovelluksen käyttö

### Yleiskuva

![Yleiskuva](main.webp)

- Jokaisella paneelilla on kortti, joka näyttää sen tilan: vihreä tarkoittaa pois päältä, sininen viritetty, oranssi viivettä ja punainen hälytystä.
- Painikkeilla valitset tilan. Tarjolla ovat ne tilat, jotka paneelille on määritetty Alarmossa.
- Kun järjestelmä on viritetty, voit vaihtaa suoraan toiseen tilaan. Ajanlaskun tai hälytyksen aikana käytettävissä on vain ”Poista viritys”.
- Avaa tietosivu napauttamalla korttia. Voit myös pyyhkäistä sivulle tai napauttaa alareunan pisteitä; niiden väri kertoo kunkin paneelin tilan.
- Jos valitsit vain yhden paneelin, näet sen tietosivun heti.

### Tietosivu

![Tietosivu](detail.webp)

- Tilan alla ovat paneelin anturit: ovatko ne auki vai kiinni ja missä tiloissa Alarmo valvoo niitä.
- ”Viimeisimmät tapahtumat” avaa viimeisten 7 päivän historian ja näyttää henkilön nimen, jos Alarmo tietää sen.

### Koodin syöttäminen

![Näppäimistö](code.webp)

Koodin tarve määritetään Alarmossa erikseen virittämiselle, virityksen poistamiselle ja tilan vaihtamiselle. Alarmstrong kysyy koodia vain, kun Alarmo vaatii sen, eikä koskaan tallenna sitä.

### Avoimet anturit

![Ilmoitus avoimista antureista](open_sensors.webp)

Jos avoin ikkuna tai ovi estää virittämisen, sovellus näyttää, mistä antureista on kyse. Sulje ne ja yritä uudelleen tai napauta ”Viritä silti”. Avoimia antureita ei silloin valvota. Alarmo tarkistaa anturit uudelleen poistumisviiveen lopussa, joten ilmoitus voi tulla myös vasta silloin. Se näkyy vain laitteessa, jolla viritit.

### Pääpaneeli ja alueet

Kun alueen hälytys laukeaa, myös Alarmon pääpaneelin hälytys laukeaa. Jos poistat vain alueen virityksen, pääpaneeli jää hälytystilaan niin kauan kuin jokin toinen alue on yhä viritetty. Alarmstrong kysyy silloin, poistetaanko myös pääpaneelin viritys. Välilehdellä ”Toiminta” voit asettaa tämän tapahtumaan automaattisesti. Pääpaneelin virityksen poistaminen poistaa aina kaikkien alueiden virityksen.

## Sisääntuloviive ja hälytys

![Hälytys koko näytöllä](alarm.webp)

- Jos joku tulee sisään poistamatta viritystä, sisääntuloviive käynnistyy. Puhelin varoittaa äänellä, värinällä ja ajanlaskulla.
- Kun hälytys laukeaa, puhelin soi omalla äänellään ja näyttää halutessasi hälytyksen lukitusnäytön päällä.
- Voit sammuttaa äänen puhelimesta. Hälytysjärjestelmä kotona jatkaa hälyttämistä, kunnes poistat virityksen.

### Äänet ja toiminta

![Toiminta-välilehti](settings_behavior.webp)

- Varoituksella ja hälytyksellä on kummallakin oma ääni, jonka voit valita ja testata.
- ”Myös äänettömässä tilassa” toistaa äänen herätysten äänenvoimakkuudella. ”Älä häiritse” -tilassa herätysten on oltava sallittuja, jotta tämä toimii.
- ”Näytä lukitusnäytön päällä” käynnistää näytön, kun hälytys laukeaa.

### Valvonta taustalla

Jotta varoitukset ja hälytykset tulevat perille sovelluksen ollessa suljettuna, Alarmstrong pitää yhteyden Home Assistantiin auki. Android näyttää tästä äänettömän, pysyvän ilmoituksen. Salli ilmoitukset ja poista akun optimointi käytöstä Alarmstrongilta, muuten varoitus voi tulla liian myöhään. Puhelimen on saatava yhteys Home Assistantiin myös silloin, kun et ole kotona.

Älä luota pelkkään puhelimeen: ilman verkkoa, akun ollessa tyhjä tai puhelimen ollessa sammutettuna varoitus ei tule perille. Sovellus ei korvaa sireeniä.

## Määritysten jakaminen

![Jaa-välilehti](settings_share.webp)

- ”Vie” tallentaa osoitteen, tunnuksen ja paneelit tiedostoon, joka salataan valitsemallasi salasanalla.
- ”Tuo” lukee tiedoston toisessa laitteessa. Napauta sen jälkeen ”Tallenna”.
- Anna tiedosto ja salasana vain henkilöille, jotka saavat ohjata hälytysjärjestelmääsi. Hälytyskoodit eivät koskaan ole mukana.

## Widget

- Widgetinä paneelia voi ohjata myös aloitusnäytöltä ja lukitusnäytöltä, jos puhelin tarjoaa siellä widgetejä. Lisää oma widget jokaiselle haluamallesi paneelille. Lisätessäsi valitset myös sen teeman, kortin värin ja peittävyyden sekä tekstin värin. Samsung-puhelimet eivät tarjoa sitä lukitusnäytöllä.
- Lisää widget painamalla pitkään aloitusnäytön tyhjää kohtaa, valitsemalla ”Widgetit” ja sitten Alarmstrong.
- Jos koodia ei tarvita ja puhelin on lukittu, widget pyytää avaamaan lukituksen ennen virityksen poistamista tai tilan vaihtamista. Virittäminen onnistuu heti.
- Jos avoimet anturit estävät virittämisen, widget kertoo siitä. Napauta viestiä, niin näet ne ja voit halutessasi virittää silti.
- Kun valvonta taustalla on päällä, widget on aina ajan tasalla. Ilman sitä se näyttää, milloin tila on viimeksi tiedetty, ja päivittyy napautuksella.

<!-- Watch app: not on Google Play yet
## Kello

![Alarmstrong kellossa](watch.webp)

- Alarmstrong on saatavilla myös Wear OS -kelloille. Kellossa ei tarvitse määrittää mitään: yhteys ja paneelit tulevat puhelimesta.
- Näet tilan ja voit virittää ja poistaa virityksen, tarvittaessa koodilla. Vaihda paneelia pyyhkäisemällä sivulle.
- Jos kello ei itse saa yhteyttä Home Assistantiin, kaikki kulkee puhelimen kautta. Silloin kellossa lukee ”Puhelimen kautta”.
- Sisääntuloviive ja hälytys tuntuvat värinänä ranteessa. Nämä varoitukset tulevat puhelimesta, joten taustavalvonnan on oltava siellä käytössä. Kun mykistät kellon tai puhelimen, molemmat hiljenevät.
-->

## Jos jokin ei toimi

- Ei yhteyttä: tarkista osoite ja tunnus painikkeella ”Testaa yhteys”. Jos yhteys toimii vain kotona, osoitteeseen ei pääse ulkoverkosta.
- Paneelia ei löytynyt: Alarmon on oltava asennettuna Home Assistantiin ja vähintään yhden tilan määritettynä.
- Varoitukset tulevat myöhässä tai eivät lainkaan: tarkista välilehdeltä ”Toiminta” taustavalvonta, ilmoitukset ja akun optimointi. Joillakin valmistajilla on lisäksi omia virransäästötoimintoja Androidin asetuksissa.
- ”Alarmo ei salli tätä toimintoa”: koodi ei kelpaa tähän toimintoon tai tilaa ei ole määritetty paneelille.

## Tietosuoja

Alarmstrong ei kerää tietoja eikä sisällä mainoksia. Tunnus tallennetaan salattuna laitteeseesi, eikä hälytyskoodeja koskaan tallenneta. Avaa koko seloste asetusten alareunasta kohdasta ”Tietosuojaseloste”.
