# Hjálp

Alarmstrong (borið fram „Al Armstrong“) stjórnar Alarmo-öryggiskerfinu þínu í Home Assistant. Appið sýnir þér stöðu kerfisins og með því geturðu sett kerfið á vörð eða tekið það af verði. Síminn lætur þig vita þegar inngangstöf hefst eða viðvörun fer í gang. Til þess tengist appið beint við Home Assistant og notar enga aðra þjóna.

[toc] Efnisyfirlit

## Uppsetning

Þú þarft Home Assistant þar sem Alarmo-samþættingin er uppsett. Allt annað gerirðu í stillingunum, sem þú opnar með tannhjólinu efst til hægri. Breytingar taka ekki gildi fyrr en þú ýtir á „Vista“.

### Tenging við Home Assistant

![Flipinn Tenging](settings_connection.webp)

- Vefslóð Home Assistant: slóðin sem þú opnar líka í vafranum, með http:// eða https:// og gátt ef þarf.
- Langlíft aðgangsteikn: Búðu það til í Home Assistant í prófílnum þínum undir „Öryggi“. Afritaðu það strax því að Home Assistant sýnir það aðeins einu sinni. Notandinn þarf ekki stjórnandaréttindi til þess.
- „Prófa tengingu“ athugar hvort tveggja og segir þér hve mörg Alarmo-stjórnborð fundust. Ef þú breyttir öðru hvoru athugar appið tenginguna líka þegar þú ýtir á „Vista“ og vistar ekki fyrr en hún virkar.
- Þú finnur nánari útskýringu á reitunum á bak við (i) við hliðina á þeim.

### Stjórnborð og þema

![Flipinn Birting](settings_display.webp)

- Á flipanum „Birting“ velurðu ljóst eða dökkt þema eða fylgir kerfinu.
- Þar fyrir neðan eru Alarmo-stjórnborðin. Stjórnborð er annaðhvort eitt svæði eða aðalstjórnborðið (master), sem sameinar öll svæði. Hakaðu við hvert stjórnborð sem þú vilt stjórna.
- Dragðu stjórnborð á handfanginu til að breyta röðinni.
- Með blýantinum geturðu gefið stjórnborði eigið heiti og tákn. Heitið í Home Assistant breytist ekki. Þegar stjórnborðum er bætt við, þau endurnefnd eða fjarlægð í Home Assistant uppfærist það sjálfkrafa í Alarmstrong. Stjórnborð sem þú hefur ekki hakað við helst þannig.

## Notkun appsins

### Yfirlitið

![Yfirlit](main.webp)

- Hvert stjórnborð er með spjald og liturinn á því sýnir stöðuna. Grænt þýðir að kerfið er ekki á verði og blátt að það er á verði, en appelsínugult táknar töf og rautt viðvörun.
- Notaðu hnappana til að velja einn af þeim hömum sem eru uppsettir fyrir stjórnborðið í Alarmo.
- Á meðan kerfið er á verði geturðu skipt beint í annan ham. Í niðurtalningu eða viðvörun er aðeins „Taka af verði“ í boði.
- Ýttu á spjaldið til að opna upplýsingasíðuna. Þú getur líka strokið til hliðar eða ýtt á punktana neðst, en þeir sýna einnig stöðu hvers stjórnborðs með lit.
- Ef þú valdir aðeins eitt stjórnborð sérðu upplýsingasíðu þess strax.

### Upplýsingasíðan

![Upplýsingasíða](detail.webp)

- Undir stöðunni finnurðu skynjara stjórnborðsins. Þar sérðu hvort þeir eru opnir eða lokaðir og í hvaða hömum Alarmo vaktar þá.
- „Nýlegir atburðir“ opnar feril síðustu 7 daga. Ef Alarmo veit hver stjórnaði kerfinu birtist nafnið líka.

### Skynjarar í ferlinum

„Nýlegir atburðir“ sýnir hvenær stjórnborð var sett á vörð eða tekið af verði og hvenær viðvörun fór í gang. Við viðvörun birtist líka skynjarinn sem setti hana af stað. Þú getur líka kveikt á ítarlegum ferli einstakra skynjara. Þá sérðu til dæmis einnig hvenær dyr voru opnaðar og þeim lokað eða hvenær hreyfing greindist. Sjálfgefið er slökkt á þessu. Þú kveikir á því fyrir hvern skynjara sem þú vilt með merki (Label) í Home Assistant:

- Opnaðu stillingarnar í Home Assistant og þar síðuna fyrir svæði og merki (Labels). Búðu til merki sem heitir nákvæmlega „Alarmstrong History“.
- Opnaðu skynjarann og bættu merkinu við í stillingum hans. Það verður að vera á einingunni sjálfri (Entity) því að merki á tækinu gildir ekki.
- Appið tekur breytinguna strax upp og sýnir skynjarann í öllum símum sem nota þetta Home Assistant. Ef þú fjarlægir merkið hverfur skynjarinn aftur úr ferlinum.
- Ef skynjari var settur upp í YAML án „unique_id“ getur Home Assistant ekki gefið honum merki. Bættu þá fyrst við „unique_id“.
- Home Assistant skráir sjálft áfram alla skynjara, sama hvað appið sýnir. Ef þú vilt það ekki skaltu undanskilja þá frá skráningu í Home Assistant.

### Kóði sleginn inn

![Talnaborð](code.webp)

Í Alarmo ákveður þú hvort kóða þarf til að setja á vörð, taka af verði eða skipta um ham. Alarmstrong biður aðeins um hann þegar Alarmo krefst þess. Kóðinn er ekki geymdur.

### Opnir skynjarar

![Tilkynning um opna skynjara](open_sensors.webp)

Ef opinn gluggi eða opnar dyr koma í veg fyrir að hægt sé að setja kerfið á vörð sýnir appið þér hvaða skynjara er um að ræða. Þú getur lokað þeim og reynt aftur eða ýtt á „Setja samt á vörð“. Þá eru opnu skynjararnir ekki vaktaðir. Þar sem Alarmo athugar skynjarana aftur í lok útgangstafarinnar getur verið að skilaboðin birtist ekki fyrr en þá. Þau birtast aðeins í tækinu sem þú notaðir til að setja kerfið á vörð.

### Aðalstjórnborð og svæði

Þegar viðvörun fer í gang á svæði fer hún alltaf líka í gang á aðalstjórnborði Alarmo. Ef þú tekur síðan aðeins svæðið af verði er viðvörunin áfram í gangi á aðalstjórnborðinu á meðan annað svæði er enn á verði. Þá spyr Alarmstrong hvort þú viljir líka taka aðalstjórnborðið af verði. Með stillingu á flipanum „Hegðun“ geturðu látið gera þetta sjálfkrafa. Þegar þú tekur aðalstjórnborðið af verði fara öll svæði af verði um leið.

## Inngangstöf og viðvörun

![Viðvörun á öllum skjánum](alarm.webp)

- Ef einhver kemur inn í húsið á meðan kerfið er á verði hefst inngangstöfin. Síminn spilar þá áminningarhljóð, titrar og sýnir niðurtalningu.
- Þegar viðvörunin fer í gang hringir síminn með sérstöku hljóði. Ef þú vilt birtist viðvörunin líka yfir lásskjánum. Þú getur einnig kveikt á þessu fyrir inngangstöfina og niðurtalningu hennar.
- Þú getur slökkt á hljóðinu í símanum. Viðvörunin heima heldur samt áfram þar til þú tekur kerfið af verði.

### Hljóð og hegðun

![Flipinn Hegðun](settings_behavior.webp)

- Þú getur valið og prófað sérstakt hljóð fyrir áminninguna og annað fyrir viðvörunina.
- „Líka í hljóðlausri stillingu“ spilar hljóðið á hljóðstyrk vekjarans. Í „Ekki trufla“ þurfa vekjarar að vera leyfðir til að þetta virki.
- „Sýna yfir lásskjánum“ kveikir á skjánum meðan á inngangstöf stendur eða þegar viðvörun fer í gang. Þú getur stillt þetta sérstaklega fyrir hvort tilvik.

### Vöktun í bakgrunni

Til að áminningar og viðvaranir berist þegar appið er lokað heldur Alarmstrong tengingunni við Home Assistant opinni. Android sýnir hljóðláta, varanlega tilkynningu um það. Til að engin áminning berist of seint skaltu leyfa tilkynningar og slökkva á rafhlöðusparnaði fyrir Alarmstrong. Síminn þarf líka að ná sambandi við Home Assistant þegar þú ert að heiman.

Ekki treysta eingöngu á símann. Ef hann er ekki nettengdur, rafhlaðan er tóm eða slökkt er á honum færðu enga viðvörun. Appið kemur því ekki í stað sírenu.

## Uppsetningu deilt

![Flipinn Deila](settings_share.webp)

- „Flytja út“ vistar slóðina, teiknið og stjórnborðin í skrá sem er dulkóðuð með lykilorði að eigin vali.
- „Flytja inn“ les skrána á öðru tæki. Ýttu á „Vista“ á eftir.
- Láttu aðeins þá fá skrána og lykilorðið sem mega stjórna öryggiskerfinu þínu. Öryggiskóðarnir þínir eru ekki í skránni.

## Græja

- Með græju geturðu stjórnað stjórnborði beint af heimaskjánum. Ef síminn þinn styður græjur á lásskjánum geturðu líka notað hana þar. Það er ekki hægt í Samsung-símum. Þú bætir við sérstakri græju fyrir hvert stjórnborð og getur valið þema hennar, lit textans og lit og ógagnsæi spjaldsins.
- Til að bæta við græju heldurðu fingri á auðum stað á heimaskjánum, velur „Græjur“ og síðan Alarmstrong.
- Ef ekki þarf kóða og síminn er læstur þarftu að aflæsa honum áður en þú getur tekið af verði eða skipt um ham með græjunni. Hægt er að setja á vörð þótt síminn sé læstur.
- Ef opnir skynjarar koma í veg fyrir að hægt sé að setja á vörð sýnir græjan skilaboð. Ýttu á þau til að sjá hvaða skynjara er um að ræða. Þaðan geturðu líka sett samt á vörð.
- Á meðan kveikt er á vöktun í bakgrunni er græjan alltaf uppfærð. Annars sýnir hún hversu gömul staðan er og þú getur ýtt á hana til að uppfæra.

<!-- Watch app: not on Google Play yet
## Úr

![Alarmstrong á úrinu](watch.webp)

- Alarmstrong er líka til fyrir úr með Wear OS. Þú þarft ekki að setja neitt upp á úrinu því að það fær tenginguna og stjórnborðin úr símanum.
- Úrið sýnir stöðu kerfisins og með því geturðu sett kerfið á vörð eða tekið það af verði. Ef kóða þarf slærðu hann inn á úrinu. Strjúktu til hliðar til að skipta um stjórnborð.
- Ef úrið nær ekki sjálft sambandi við Home Assistant notar það tengingu símans og sýnir „Í gegnum símann“.
- Úrið titrar meðan á inngangstöf stendur og þegar viðvörun fer í gang. Þar sem þessi boð koma úr símanum þarf að vera kveikt á vöktun í bakgrunni þar. Ef þú slekkur á hljóðinu í öðru tækinu þagnar hitt líka.
-->

## Ef eitthvað virkar ekki

- Engin tenging: Athugaðu slóðina og teiknið með „Prófa tengingu“. Ef þetta virkar aðeins heima er slóðin ekki aðgengileg utan frá.
- Ekkert stjórnborð fannst: Alarmo þarf að vera uppsett í Home Assistant með að minnsta kosti einum ham.
- Áminningar berast seint eða alls ekki: Athugaðu vöktun í bakgrunni, tilkynningar og rafhlöðusparnað á flipanum „Hegðun“. Sumir framleiðendur eru með fleiri orkusparnaðareiginleika í stillingum Android.
- „Alarmo leyfir ekki þessa aðgerð“: Kóðinn gildir ekki fyrir þessa aðgerð eða hamurinn er ekki uppsettur fyrir stjórnborðið.

## Persónuvernd

Alarmstrong safnar engum gögnum og inniheldur engar auglýsingar. Teiknið þitt er geymt dulkóðað á tækinu þínu. Appið geymir ekki öryggiskóða. Þú finnur stefnuna í heild undir „Persónuverndarstefna“ neðst í stillingunum.
