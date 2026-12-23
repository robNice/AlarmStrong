# Persónuverndarstefna

[العربية](ar.md) | [Dansk](da.md) | [Deutsch](de.md) | [Ελληνικά](el.md) | [English](../../PRIVACY.md) | [Español](es.md) | [Suomi](fi.md) | [Français](fr.md) | **Íslenska** | [Italiano](it.md) | [日本語](ja.md) | [한국어](ko.md) | [Norsk bokmål](nb.md) | [Nederlands](nl.md) | [Polski](pl.md) | [Português](pt.md) | [Português (Brasil)](pt-BR.md) | [Русский](ru.md) | [Svenska](sv.md) | [Türkçe](tr.md) | [Українська](uk.md)

## 1. Almennt

Alarmstrong stjórnar Alarmo-öryggiskerfi í Home Assistant. Höfundurinn safnar ekki, geymir ekki og vinnur ekki með persónuupplýsingar um notendur.

## 2. Netsamskipti

Appið hefur aðeins samskipti við þann Home Assistant-þjón sem notandinn hefur stillt. Það sendir það sem þarf til að stjórna og vakta öryggiskerfið: aðgangsteiknið, skipanir, innsleginn öryggiskóða og stöðu og feril stjórnborðanna og skynjara þeirra.

Með https://-slóð er þetta dulkóðað. Með http://-slóð er það ekki dulkóðað; appið varar við áður en slík slóð er notuð.

Ef kveikt er á vöktun í bakgrunni heldur appið þessari tengingu opinni þótt því sé lokað.

## 3. Gögn á tækinu

- slóð Home Assistant-þjónsins
- aðgangsteikn, dulkóðað með lykli úr Android Keystore
- valin stjórnborð með heitum og táknum, síðasta þekkta staða stjórnborðanna (fyrir græjurnar) og stillingar appsins

Öryggiskóðar eru aldrei geymdir. Ferillinn er aðeins sóttur til birtingar og ekki geymdur.

Útflutt uppsetning inniheldur slóðina, teiknið og stjórnborðin, dulkóðuð með lykilorðinu sem notandinn valdi. Notandinn ákveður hvar skráin er geymd og hver fær hana.

Ef úr með Alarmstrong er parað sendir síminn slóðina, teiknið, valin stjórnborð og yfirstandandi viðvaranir í úrið í gegnum þjónustu Google Play (Wear OS). Þegar úrið nær ekki sjálft sambandi við Home Assistant fara staða, skipanir og innsleginn öryggiskóði líka þessa leið í gegnum símann. Úrið geymir teiknið dulkóðað og geymir aldrei öryggiskóða.

## 4. Heimildir

- Net: tenging við Home Assistant
- Tilkynningar, birting á öllum skjánum og titringur: áminning við inngangstöf og viðvörun
- Forgrunnsþjónusta, ræsing eftir að kveikt er á tækinu, undanþága frá rafhlöðusparnaði: vöktun í bakgrunni

## 5. Þriðju aðilar

Appið inniheldur engin greiningartól og engar auglýsingar. Tengillinn á Ko-fi í stillingunum opnar vafrann aðeins eftir staðfestingu; þar gildir persónuverndarstefna Ko-fi.

## 6. Breytingar

Þessi persónuverndarstefna kann að verða uppfærð þegar appið eða lagakröfur breytast.

## 7. Samband

Spurningar um persónuvernd: alarmstrong@robnice.de
