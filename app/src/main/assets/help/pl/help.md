# Pomoc

Alarmstrong (wymawiaj „Al Armstrong”) steruje Twoim systemem alarmowym Alarmo w Home Assistant: pokazuje jego stan, uzbraja go i rozbraja oraz ostrzega o opóźnieniu wejścia i alarmie. Aplikacja łączy się bezpośrednio z Twoim Home Assistant, bez żadnego innego serwera po drodze.

[toc] Spis treści

## Konfiguracja

Potrzebujesz Home Assistant ze skonfigurowaną integracją Alarmo. Całą resztę ustawisz w ustawieniach, które otwiera koło zębate w prawym górnym rogu. Zmiany zaczynają obowiązywać dopiero po dotknięciu „Zapisz”.

### Połączenie z Home Assistant

![Karta Połączenie](settings_connection.webp)

- Adres URL Home Assistant: adres, który otwierasz też w przeglądarce, z http:// lub https:// oraz portem, jeśli jest potrzebny.
- Długotrwały token dostępu: utworzysz go w Home Assistant w swoim profilu, na karcie „Bezpieczeństwo”. Home Assistant pokazuje go tylko raz, więc skopiuj go od razu.
- „Sprawdź połączenie” sprawdza oba pola i podaje, ile paneli Alarmo znaleziono.
- Symbol (i) obok pól otwiera ich szczegółowe objaśnienie.

### Panele i motyw

![Karta Wygląd](settings_display.webp)

- Na karcie „Wygląd” wybierasz jasny lub ciemny motyw albo motyw zgodny z systemem.
- Poniżej znajdują się panele Alarmo. Panel to albo pojedyncza strefa, albo panel główny (master), który łączy wszystkie strefy. Zaznacz każdy panel, którym chcesz sterować.
- Aby zmienić kolejność, przeciągnij panel za uchwyt.
- Ołówek pozwala nadać panelowi własną nazwę i ikonę. Jego nazwa w Home Assistant się nie zmienia. Gdy w Home Assistant panele zostaną dodane, przemianowane lub usunięte, Alarmstrong sam się dostosuje. Niezaznaczony panel pozostaje niezaznaczony.

## Korzystanie z aplikacji

### Przegląd

![Przegląd](main.webp)

- Każdy panel ma kafelek ze swoim stanem: zielony oznacza rozbrojony, niebieski uzbrojony, pomarańczowy opóźnienie, a czerwony alarm.
- Przyciskami wybierasz tryb. Dostępne są tryby skonfigurowane dla panelu w Alarmo.
- Gdy system jest uzbrojony, możesz od razu przełączyć go na inny tryb. Podczas odliczania lub alarmu dostępny jest tylko przycisk „Rozbrój”.
- Dotknij kafelka, aby otworzyć stronę szczegółów. Możesz też przesunąć palcem w bok lub dotknąć kropek na dole; pokazują one stan każdego panelu w jego kolorze.
- Jeśli wybierzesz tylko jeden panel, od razu zobaczysz jego stronę szczegółów.

### Strona szczegółów

![Strona szczegółów](detail.webp)

- Pod stanem znajdują się czujniki panelu: czy są otwarte, czy zamknięte i w których trybach Alarmo je monitoruje.
- „Ostatnie zdarzenia” rozwija historię z ostatnich 7 dni, z imieniem danej osoby, jeśli Alarmo je zna.

### Wpisywanie kodu

![Klawiatura](code.webp)

To, czy kod jest potrzebny, ustawia się w Alarmo, osobno dla uzbrajania, rozbrajania i zmiany trybu. Alarmstrong pyta o kod tylko wtedy, gdy wymaga go Alarmo, i nigdy go nie zapisuje.

### Otwarte czujniki

![Informacja o otwartych czujnikach](open_sensors.webp)

Jeśli otwarte okno lub drzwi uniemożliwiają uzbrojenie, aplikacja wymienia te czujniki. Zamknij je i spróbuj ponownie albo dotknij „Uzbrój mimo to”. Otwarte czujniki nie będą wtedy monitorowane. Alarmo sprawdza czujniki ponownie po upływie opóźnienia wyjścia, więc komunikat może pojawić się dopiero wtedy. Wyświetla się tylko na urządzeniu, z którego uzbrojono alarm.

### Panel główny i strefy

Gdy alarm zostanie wyzwolony w strefie, zostaje wyzwolony także na panelu głównym Alarmo. Jeśli rozbroisz tylko strefę, panel główny pozostanie w stanie alarmu, dopóki inna strefa jest uzbrojona. Alarmstrong zapyta wtedy, czy rozbroić również panel główny. Na karcie „Zachowanie” możesz ustawić, aby działo się to automatycznie. Rozbrojenie panelu głównego zawsze rozbraja wszystkie strefy.

## Opóźnienie wejścia i alarm

![Alarm na pełnym ekranie](alarm.webp)

- Gdy ktoś wchodzi bez rozbrojenia, rozpoczyna się opóźnienie wejścia. Telefon ostrzega dźwiękiem, wibracją i odliczaniem.
- Gdy włączy się alarm, telefon dzwoni z własnym dźwiękiem i, jeśli chcesz, pokazuje alarm na ekranie blokady.
- Dźwięk możesz wyłączyć na telefonie. System alarmowy w domu działa dalej, dopóki go nie rozbroisz.

### Dźwięki i zachowanie

![Karta Zachowanie](settings_behavior.webp)

- Ostrzeżenie i alarm mają osobne dźwięki, które możesz wybrać i przetestować.
- „Także w trybie cichym” odtwarza dźwięk z głośnością budzika. W trybie „Nie przeszkadzać” muszą być do tego dozwolone alarmy budzika.
- „Pokazuj na ekranie blokady” włącza ekran, gdy włączy się alarm.

### Monitorowanie w tle

Aby ostrzeżenia i alarmy docierały także przy zamkniętej aplikacji, Alarmstrong utrzymuje połączenie z Home Assistant. Android pokazuje w tym celu ciche, stałe powiadomienie. Zezwól na powiadomienia i wyłącz optymalizację baterii dla Alarmstrong, w przeciwnym razie ostrzeżenie może dotrzeć za późno. Telefon musi mieć dostęp do Home Assistant, także poza domem.

Nie polegaj wyłącznie na telefonie: bez sieci, przy rozładowanej baterii lub gdy jest wyłączony, żadne ostrzeżenie nie dotrze. Aplikacja nie zastępuje syreny.

## Udostępnianie konfiguracji

![Karta Udostępnianie](settings_share.webp)

- „Eksportuj” zapisuje adres, token i panele w pliku zaszyfrowanym wybranym przez Ciebie hasłem.
- „Importuj” wczytuje plik na innym urządzeniu. Potem dotknij „Zapisz”.
- Przekazuj plik i hasło tylko osobom, które mogą sterować Twoim systemem alarmowym. Plik nigdy nie zawiera kodów alarmu.

## Widżet

- Jako widżetem panelem można sterować także z ekranu głównego, a na telefonach, które oferują tam widżety, również z ekranu blokady. Dodaj widżet dla każdego wybranego panelu. Przy dodawaniu wybierasz też jego motyw, kolor i krycie karty oraz kolor tekstu. Telefony Samsung nie oferują go na ekranie blokady.
- Aby go dodać, przytrzymaj puste miejsce na ekranie głównym, wybierz „Widżety”, a następnie Alarmstrong.
- Jeśli kod nie jest potrzebny, a telefon jest zablokowany, trzeba go odblokować, zanim widżet rozbroi panel lub zmieni tryb. Uzbrajanie działa od razu.
- Jeśli otwarte czujniki uniemożliwiają uzbrojenie, widżet to zgłasza. Dotknij komunikatu, aby je zobaczyć i w razie potrzeby uzbroić mimo to.
- Przy włączonym monitorowaniu w tle widżet jest zawsze aktualny. Bez niego pokazuje, kiedy stan był ostatnio znany, i można go odświeżyć dotknięciem.

<!-- Watch app: not on Google Play yet
## Zegarek

![Alarmstrong na zegarku](watch.webp)

- Alarmstrong jest też dostępny na zegarki z Wear OS. Na zegarku niczego nie trzeba konfigurować: połączenie i panele pochodzą z telefonu.
- Widzisz stan, uzbrajasz i rozbrajasz, w razie potrzeby z kodem. Przesuń palcem w bok, aby zmienić panel.
- Jeśli zegarek nie może sam połączyć się z Home Assistant, wszystko odbywa się za pośrednictwem telefonu. Zegarek pokazuje wtedy „Przez telefon”.
- Opóźnienie wejścia i alarm są sygnalizowane wibracją na nadgarstku. Te ostrzeżenia pochodzą z telefonu, więc musi być na nim włączone monitorowanie w tle. Wyciszenie na zegarku lub telefonie wyłącza sygnał na obu urządzeniach.
-->

## Gdy coś nie działa

- Brak połączenia: sprawdź adres i token za pomocą „Sprawdź połączenie”. Jeśli działa to tylko w domu, adres jest nieosiągalny z zewnątrz.
- Nie znaleziono panelu: integracja Alarmo musi być zainstalowana w Home Assistant i mieć skonfigurowany co najmniej jeden tryb.
- Ostrzeżenia docierają późno lub wcale: na karcie „Zachowanie” sprawdź monitorowanie w tle, powiadomienia i optymalizację baterii. Niektórzy producenci dodają w ustawieniach Androida własne funkcje oszczędzania energii.
- „Alarmo nie zezwala na to działanie”: kod nie uprawnia do tego działania albo tryb nie jest skonfigurowany dla panelu.

## Prywatność

Alarmstrong nie zbiera danych i nie zawiera reklam. Token jest przechowywany na Twoim urządzeniu w postaci zaszyfrowanej, a kody alarmu nigdy nie są zapisywane. Pełny tekst otworzysz przyciskiem „Polityka prywatności” na dole ustawień.
