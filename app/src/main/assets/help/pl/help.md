# Pomoc

Alarmstrong (wymawiaj „Al Armstrong”) steruje Twoim systemem alarmowym Alarmo w Home Assistant. Aplikacja pokazuje stan systemu i pozwala go uzbroić lub rozbroić. Telefon ostrzega Cię, gdy rozpocznie się opóźnienie wejścia lub włączy się alarm. W tym celu aplikacja łączy się bezpośrednio z Twoim Home Assistant i nie korzysta z żadnych innych serwerów.

[toc] Spis treści

## Konfiguracja

Potrzebujesz Home Assistant ze skonfigurowaną integracją Alarmo. Całą resztę ustawisz w ustawieniach, które otwiera koło zębate w prawym górnym rogu. Zmiany zaczynają obowiązywać dopiero po dotknięciu „Zapisz”.

### Połączenie z Home Assistant

![Karta Połączenie](settings_connection.webp)

- Adres URL Home Assistant: adres, który otwierasz też w przeglądarce, z http:// lub https:// oraz portem, jeśli jest potrzebny.
- Długotrwały token dostępu: utworzysz go w Home Assistant w swoim profilu, na karcie „Bezpieczeństwo”. Skopiuj go od razu, ponieważ Home Assistant pokazuje go tylko raz. Użytkownik nie potrzebuje do tego uprawnień administratora.
- „Sprawdź połączenie” sprawdza oba pola i podaje, ile paneli Alarmo znaleziono. Jeśli któreś z nich zostało zmienione, aplikacja sprawdza połączenie także po dotknięciu „Zapisz” i zapisuje dopiero wtedy, gdy ono działa.
- Szczegółowe objaśnienie pól znajdziesz pod symbolem (i) obok nich.

### Panele i motyw

![Karta Wygląd](settings_display.webp)

- Na karcie „Wygląd” wybierasz jasny lub ciemny motyw albo motyw zgodny z systemem.
- Poniżej znajdują się panele Alarmo. Panel to albo pojedyncza strefa, albo panel główny (master), który łączy wszystkie strefy. Zaznacz każdy panel, którym chcesz sterować.
- Aby zmienić kolejność, przeciągnij panel za uchwyt.
- Za pomocą ołówka możesz nadać panelowi własną nazwę i ikonę. Jego nazwa w Home Assistant się nie zmienia. Gdy w Home Assistant panele zostaną dodane, przemianowane lub usunięte, Alarmstrong sam uwzględni tę zmianę. Niezaznaczony panel pozostaje niezaznaczony.

## Korzystanie z aplikacji

### Przegląd

![Przegląd](main.webp)

- Każdy panel ma kafelek, którego kolor pokazuje stan. Zielony oznacza, że panel jest rozbrojony, a niebieski, że jest uzbrojony. Pomarańczowy sygnalizuje opóźnienie, a czerwony alarm.
- Za pomocą przycisków wybierasz jeden z trybów skonfigurowanych dla panelu w Alarmo.
- Gdy system jest uzbrojony, możesz od razu przełączyć go na inny tryb. Podczas odliczania lub alarmu dostępny jest tylko przycisk „Rozbrój”.
- Dotknij kafelka, aby otworzyć stronę szczegółów. Możesz też przesunąć palcem w bok lub dotknąć kropek na dole, które również pokazują kolorem stan każdego panelu.
- Jeśli wybierzesz tylko jeden panel, od razu zobaczysz jego stronę szczegółów.

### Strona szczegółów

![Strona szczegółów](detail.webp)

- Pod stanem znajdziesz czujniki panelu. Widzisz, czy są otwarte, czy zamknięte i w których trybach Alarmo je monitoruje.
- „Ostatnie zdarzenia” rozwija historię z ostatnich 7 dni. Jeśli Alarmo wie, kto obsługiwał system, wyświetla się także imię tej osoby.

### Czujniki w historii

„Ostatnie zdarzenia” pokazują, kiedy panel został uzbrojony lub rozbrojony i kiedy wystąpił alarm. Przy alarmie widać także czujnik, który go wywołał. Dodatkowo możesz włączyć szczegółową historię poszczególnych czujników. Zobaczysz wtedy na przykład także, kiedy drzwi zostały otwarte i zamknięte lub kiedy wykryto ruch. Domyślnie ta funkcja jest wyłączona. Włączasz ją dla każdego wybranego czujnika za pomocą etykiety w Home Assistant:

- Otwórz w Home Assistant „Ustawienia > Obszary, etykiety i strefy” i utwórz etykietę o nazwie dokładnie „Alarmstrong History”.
- Otwórz czujnik i dodaj etykietę w jego ustawieniach. Musi być przypisana do samej encji, ponieważ etykieta na urządzeniu się nie liczy.
- Aplikacja od razu uwzględnia zmianę i pokazuje czujnik na wszystkich telefonach, które korzystają z tego Home Assistant. Jeśli usuniesz etykietę, czujnik znowu zniknie z historii.
- Jeśli czujnik skonfigurowano w YAML bez „unique_id”, Home Assistant nie może nadać mu etykiety. W takim przypadku najpierw dodaj „unique_id”.
- Sam Home Assistant nadal zapisuje dane wszystkich czujników, niezależnie od tego, co pokazuje aplikacja. Jeśli tego nie chcesz, wyklucz je z zapisywania w Home Assistant.

### Wpisywanie kodu

![Klawiatura](code.webp)

W Alarmo decydujesz, czy kod jest potrzebny do uzbrajania, rozbrajania lub zmiany trybu. Alarmstrong pyta o kod tylko wtedy, gdy wymaga go Alarmo. Kod nie jest zapisywany.

### Otwarte czujniki

![Informacja o otwartych czujnikach](open_sensors.webp)

Jeśli otwarte okno lub drzwi uniemożliwiają uzbrojenie, aplikacja pokazuje, których czujników to dotyczy. Możesz je zamknąć i spróbować ponownie albo dotknąć „Uzbrój mimo to”. W tym drugim przypadku otwarte czujniki nie są monitorowane. Ponieważ Alarmo sprawdza czujniki ponownie po upływie opóźnienia wyjścia, komunikat może pojawić się dopiero wtedy. Wyświetla się tylko na urządzeniu, z którego uzbrojono alarm.

### Panel główny i strefy

Gdy alarm zostanie wyzwolony w strefie, zawsze zostaje wyzwolony także na panelu głównym Alarmo. Jeśli rozbroisz potem tylko tę strefę, panel główny pozostanie w stanie alarmu, dopóki inna strefa jest jeszcze uzbrojona. Alarmstrong pyta w takim przypadku, czy chcesz rozbroić również panel główny. Dzięki ustawieniu na karcie „Zachowanie” może się to odbywać automatycznie. Gdy rozbrajasz panel główny, rozbrajane są razem z nim wszystkie strefy.

## Opóźnienie wejścia i alarm

![Alarm na pełnym ekranie](alarm.webp)

- Gdy ktoś wejdzie do domu, a system jest uzbrojony, rozpoczyna się opóźnienie wejścia. Telefon odtwarza wtedy dźwięk ostrzegawczy, wibruje i pokazuje odliczanie.
- Gdy włączy się alarm, telefon dzwoni osobnym dźwiękiem. Jeśli chcesz, alarm pojawia się także na ekranie blokady. Możesz włączyć to również dla opóźnienia wejścia wraz z odliczaniem.
- Dźwięk możesz wyłączyć na telefonie. Alarm w domu trwa jednak dalej, dopóki nie rozbroisz systemu.

### Dźwięki i zachowanie

![Karta Zachowanie](settings_behavior.webp)

- Dla ostrzeżenia i dla alarmu możesz wybrać i przetestować osobny dźwięk.
- „Także w trybie cichym” odtwarza dźwięk z głośnością budzika. W trybie „Nie przeszkadzać” muszą być do tego dozwolone alarmy budzika.
- „Pokazuj na ekranie blokady” włącza ekran podczas opóźnienia wejścia lub gdy włączy się alarm. Możesz to ustawić oddzielnie dla każdego z tych przypadków.

### Monitorowanie w tle

Aby ostrzeżenia i alarmy docierały także przy zamkniętej aplikacji, Alarmstrong utrzymuje połączenie z Home Assistant. Android pokazuje w tym celu ciche, stałe powiadomienie. Aby żadne ostrzeżenie nie dotarło za późno, zezwól na powiadomienia i wyłącz optymalizację baterii dla Alarmstrong. Telefon musi mieć dostęp do Home Assistant także wtedy, gdy jesteś poza domem.

Nie polegaj, proszę, wyłącznie na telefonie. Jeśli nie ma on zasięgu sieci, ma rozładowaną baterię lub jest wyłączony, nie otrzymasz ostrzeżenia. Aplikacja nie zastępuje więc syreny.

## Udostępnianie konfiguracji

![Karta Udostępnianie](settings_share.webp)

- „Eksportuj” zapisuje adres, token i panele w pliku, który jest zaszyfrowany wybranym przez Ciebie hasłem.
- „Importuj” wczytuje plik na innym urządzeniu. Potem dotknij „Zapisz”.
- Przekazuj plik i hasło tylko osobom, które mogą sterować Twoim systemem alarmowym. Plik nie zawiera Twoich kodów alarmu.

## Widżet

- Dzięki widżetowi możesz sterować panelem bezpośrednio z ekranu głównego. Jeśli Twój telefon obsługuje widżety na ekranie blokady, możesz używać go także tam. Na telefonach Samsung nie jest to możliwe. Dla każdego panelu dodajesz osobny widżet i możesz ustawić jego motyw, kolor tekstu oraz kolor i krycie karty.
- Aby go dodać, przytrzymaj puste miejsce na ekranie głównym, wybierz „Widżety”, a następnie Alarmstrong.
- Jeśli kod nie jest potrzebny, a telefon jest zablokowany, musisz go odblokować, zanim rozbroisz panel lub zmienisz tryb za pomocą widżetu. Uzbrajanie działa także przy zablokowanym telefonie.
- Jeśli otwarte czujniki uniemożliwiają uzbrojenie, widżet pokazuje komunikat. Dotknij go, aby zobaczyć, których czujników to dotyczy. Możesz tam również uzbroić panel mimo to.
- Dopóki monitorowanie w tle jest włączone, widżet jest zawsze aktualny. W przeciwnym razie pokazuje, z kiedy pochodzi stan, a dotknięcie go odświeża.

<!-- Watch app: not on Google Play yet
## Zegarek

![Alarmstrong na zegarku](watch.webp)

- Alarmstrong jest też dostępny na zegarki z Wear OS. Na zegarku nie musisz niczego konfigurować, ponieważ przejmuje on połączenie i panele z telefonu.
- Zegarek pokazuje stan systemu i pozwala go uzbroić lub rozbroić. Jeśli potrzebny jest kod, wpisujesz go na zegarku. Przesuń palcem w bok, aby zmienić panel.
- Jeśli zegarek nie może sam połączyć się z Home Assistant, korzysta z połączenia telefonu i pokazuje „Przez telefon”.
- Zegarek wibruje podczas opóźnienia wejścia i gdy włączy się alarm. Ponieważ te ostrzeżenia pochodzą z telefonu, musi być na nim włączone monitorowanie w tle. Jeśli wyciszysz jedno z tych urządzeń, drugie również ucichnie.
-->

## Gdy coś nie działa

- Brak połączenia: sprawdź adres i token za pomocą „Sprawdź połączenie”. Jeśli działa to tylko w domu, adres jest nieosiągalny z zewnątrz.
- Nie znaleziono panelu: integracja Alarmo musi być zainstalowana w Home Assistant i mieć skonfigurowany co najmniej jeden tryb.
- Ostrzeżenia docierają późno lub wcale: na karcie „Zachowanie” sprawdź monitorowanie w tle, powiadomienia i optymalizację baterii. Niektórzy producenci dodają w ustawieniach Androida własne funkcje oszczędzania energii.
- „Alarmo nie zezwala na to działanie”: kod nie uprawnia do tego działania albo tryb nie jest skonfigurowany dla panelu.

## Prywatność

Alarmstrong nie zbiera danych i nie zawiera reklam. Twój token jest przechowywany na Twoim urządzeniu w postaci zaszyfrowanej. Aplikacja nie zapisuje kodów alarmu. Pełny tekst znajdziesz pod przyciskiem „Polityka prywatności” na dole ustawień.
