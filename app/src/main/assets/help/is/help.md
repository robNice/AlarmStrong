# Hjálp

Alarmstrong (borið fram „Al Armstrong“) stjórnar Alarmo-öryggiskerfinu þínu í Home Assistant: Sjáðu stöðuna, settu kerfið á vörð, taktu það af verði og fáðu að vita af inngangstöf eða viðvörun. Appið talar beint við Home Assistant, án annarra þjóna á milli.

[toc] Efnisyfirlit

## Uppsetning

Þú þarft Home Assistant þar sem Alarmo-samþættingin er uppsett. Allt annað gerirðu í stillingunum, sem þú opnar með tannhjólinu efst til hægri. Breytingar taka ekki gildi fyrr en þú ýtir á „Vista“.

### Tenging við Home Assistant

![Flipinn Tenging](settings_connection.webp)

- Vefslóð Home Assistant: slóðin sem þú opnar líka í vafranum, með http:// eða https:// og gátt ef þarf.
- Langlíft aðgangsteikn: Búðu það til í Home Assistant í prófílnum þínum undir „Öryggi“. Home Assistant sýnir það aðeins einu sinni, svo að þú skalt afrita það strax.
- „Prófa tengingu“ athugar hvort tveggja og segir þér hve mörg Alarmo-stjórnborð fundust.
- (i) við hliðina á reitunum útskýrir þá nánar.

### Stjórnborð og þema

![Flipinn Birting](settings_display.webp)

- Á flipanum „Birting“ velurðu ljóst eða dökkt þema eða fylgir kerfinu.
- Þar fyrir neðan eru Alarmo-stjórnborðin. Stjórnborð er annaðhvort eitt svæði eða aðalstjórnborðið (master), sem sameinar öll svæði. Hakaðu við hvert stjórnborð sem þú vilt stjórna.
- Dragðu stjórnborð á handfanginu til að breyta röðinni.
- Með blýantinum gefurðu stjórnborði eigið heiti og tákn. Heitið í Home Assistant breytist ekki. Þegar stjórnborðum er bætt við, þau endurnefnd eða fjarlægð í Home Assistant fylgir Alarmstrong því sjálfkrafa. Stjórnborð sem þú hefur ekki hakað við helst þannig.

## Notkun appsins

### Yfirlitið

![Yfirlit](main.webp)

- Hvert stjórnborð er með spjald sem sýnir stöðuna: Grænt þýðir ekki á verði, blátt á verði, appelsínugult töf og rautt viðvörun.
- Með hnöppunum velurðu ham. Í boði eru þeir hamir sem eru uppsettir fyrir stjórnborðið í Alarmo.
- Á meðan kerfið er á verði geturðu skipt beint í annan ham. Í niðurtalningu eða viðvörun er aðeins „Taka af verði“ í boði.
- Ýttu á spjaldið til að opna upplýsingasíðuna. Þú getur líka strokið til hliðar eða ýtt á punktana neðst; liturinn sýnir stöðu hvers stjórnborðs.
- Ef þú valdir aðeins eitt stjórnborð sérðu upplýsingasíðu þess strax.

### Upplýsingasíðan

![Upplýsingasíða](detail.webp)

- Undir stöðunni eru skynjarar stjórnborðsins: hvort þeir eru opnir eða lokaðir og í hvaða hömum Alarmo vaktar þá.
- „Nýlegir atburðir“ opnar feril síðustu 7 daga, með nafni viðkomandi ef Alarmo þekkir það.

### Kóði sleginn inn

![Talnaborð](code.webp)

Þú stillir í Alarmo hvort kóða þarf, sérstaklega fyrir að setja á vörð, taka af verði og skipta um ham. Alarmstrong biður aðeins um hann þegar Alarmo krefst þess og geymir hann aldrei.

### Opnir skynjarar

![Tilkynning um opna skynjara](open_sensors.webp)

Ef opinn gluggi eða opnar dyr koma í veg fyrir að hægt sé að setja kerfið á vörð sýnir appið hvaða skynjarar það eru. Lokaðu þeim og reyndu aftur eða ýttu á „Setja samt á vörð“. Opnir skynjarar eru þá ekki vaktaðir. Alarmo athugar skynjarana aftur í lok útgangstafarinnar, svo skilaboðin geta líka birst fyrst þá. Þau birtast aðeins í tækinu sem þú notaðir til að setja kerfið á vörð.

### Aðalstjórnborð og svæði

Þegar viðvörun fer í gang á svæði fer hún líka í gang á aðalstjórnborði Alarmo. Ef þú tekur aðeins svæðið af verði er viðvörunin áfram í gangi á aðalstjórnborðinu á meðan annað svæði er enn á verði. Alarmstrong spyr þá hvort einnig eigi að taka aðalstjórnborðið af verði. Á flipanum „Hegðun“ geturðu látið gera þetta sjálfkrafa. Þegar aðalstjórnborðið er tekið af verði fara alltaf öll svæði af verði.

## Inngangstöf og viðvörun

![Viðvörun á öllum skjánum](alarm.webp)

- Ef einhver kemur inn án þess að taka kerfið af verði hefst inngangstöfin. Síminn lætur vita með hljóði, titringi og niðurtalningu.
- Þegar viðvörunin fer í gang hringir síminn með sínu eigin hljóði og sýnir viðvörunina yfir lásskjánum ef þú vilt.
- Þú getur slökkt á hljóðinu í símanum. Öryggiskerfið heima heldur áfram þar til þú tekur það af verði.

### Hljóð og hegðun

![Flipinn Hegðun](settings_behavior.webp)

- Áminning og viðvörun hafa hvor sitt hljóð sem þú getur valið og prófað.
- „Líka í hljóðlausri stillingu“ spilar hljóðið á hljóðstyrk vekjarans. Í „Ekki trufla“ þurfa vekjarar að vera leyfðir til að þetta virki.
- „Sýna yfir lásskjánum“ kveikir á skjánum þegar viðvörun fer í gang.

### Vöktun í bakgrunni

Til að áminningar og viðvaranir berist þegar appið er lokað heldur Alarmstrong tengingunni við Home Assistant opinni. Android sýnir hljóðláta, varanlega tilkynningu um það. Leyfðu tilkynningar og slökktu á rafhlöðusparnaði fyrir Alarmstrong, annars gæti áminning borist of seint. Síminn þarf að ná sambandi við Home Assistant, líka þegar þú ert að heiman.

Ekki treysta eingöngu á símann: Án nettengingar, með tóma rafhlöðu eða þegar slökkt er á honum berst engin viðvörun. Appið kemur ekki í stað sírenu.

## Uppsetningu deilt

![Flipinn Deila](settings_share.webp)

- „Flytja út“ vistar slóðina, teiknið og stjórnborðin í skrá, dulkóðaðri með lykilorði að eigin vali.
- „Flytja inn“ les skrána á öðru tæki. Ýttu á „Vista“ á eftir.
- Láttu aðeins þá fá skrána og lykilorðið sem mega stjórna öryggiskerfinu þínu. Öryggiskóðar fylgja aldrei með.

## Græja

- Sem græju má líka stjórna stjórnborði af heimaskjánum og, í símum sem bjóða upp á græjur þar, af lásskjánum. Bættu við einni græju fyrir hvert stjórnborð sem þú vilt. Þegar þú bætir henni við velurðu líka þema hennar, lit og ógagnsæi spjaldsins og lit textans. Samsung-símar bjóða ekki upp á hana á lásskjánum.
- Til að bæta við græju heldurðu fingri á auðum stað á heimaskjánum, velur „Græjur“ og síðan Alarmstrong.
- Ef ekki þarf kóða og síminn er læstur þarf að aflæsa honum áður en græjan tekur af verði eða skiptir um ham. Að setja á vörð virkar strax.
- Ef opnir skynjarar koma í veg fyrir að hægt sé að setja á vörð lætur græjan vita. Ýttu á skilaboðin til að sjá þá og setja samt á vörð ef þú vilt.
- Þegar kveikt er á vöktun í bakgrunni er græjan alltaf uppfærð. Án hennar sýnir hún hvenær staðan var síðast þekkt og uppfærist þegar ýtt er á hana.

<!-- Watch app: not on Google Play yet
## Úr

![Alarmstrong á úrinu](watch.webp)

- Alarmstrong er líka til fyrir úr með Wear OS. Ekkert þarf að setja upp á úrinu: Tengingin og stjórnborðin koma úr símanum.
- Þú sérð stöðuna, setur á vörð og tekur af verði, með kóða ef þarf. Strjúktu til hliðar til að skipta um stjórnborð.
- Ef úrið nær ekki sjálft sambandi við Home Assistant fer allt í gegnum símann. Þá sýnir það „Í gegnum símann“.
- Úrið titrar á úlnliðnum við inngangstöf og viðvörun. Þessi boð koma úr símanum og því þarf að vera kveikt á vöktun í bakgrunni þar. Þegar þú slekkur á hljóðinu í úrinu eða símanum þagna bæði tækin.
-->

## Ef eitthvað virkar ekki

- Engin tenging: Athugaðu slóðina og teiknið með „Prófa tengingu“. Ef þetta virkar aðeins heima er slóðin ekki aðgengileg utan frá.
- Ekkert stjórnborð fannst: Alarmo þarf að vera uppsett í Home Assistant með að minnsta kosti einum ham.
- Áminningar berast seint eða alls ekki: Athugaðu vöktun í bakgrunni, tilkynningar og rafhlöðusparnað á flipanum „Hegðun“. Sumir framleiðendur eru með fleiri orkusparnaðareiginleika í stillingum Android.
- „Alarmo leyfir ekki þessa aðgerð“: Kóðinn gildir ekki fyrir þessa aðgerð eða hamurinn er ekki uppsettur fyrir stjórnborðið.

## Persónuvernd

Alarmstrong safnar engum gögnum og inniheldur engar auglýsingar. Teiknið er geymt dulkóðað á tækinu þínu og öryggiskóðar eru aldrei geymdir. Opnaðu stefnuna í heild með „Persónuverndarstefna“ neðst í stillingunum.
