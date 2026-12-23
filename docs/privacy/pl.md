# Polityka prywatności

[العربية](ar.md) | [Dansk](da.md) | [Deutsch](de.md) | [Ελληνικά](el.md) | [English](../../PRIVACY.md) | [Español](es.md) | [Suomi](fi.md) | [Français](fr.md) | [Íslenska](is.md) | [Italiano](it.md) | [日本語](ja.md) | [한국어](ko.md) | [Norsk bokmål](nb.md) | [Nederlands](nl.md) | **Polski** | [Português](pt.md) | [Português (Brasil)](pt-BR.md) | [Русский](ru.md) | [Svenska](sv.md) | [Türkçe](tr.md) | [Українська](uk.md)

## 1. Informacje ogólne

Alarmstrong steruje systemem alarmowym Alarmo w Home Assistant. Twórca aplikacji nie zbiera, nie przechowuje ani nie przetwarza żadnych danych osobowych użytkowników.

## 2. Komunikacja sieciowa

Aplikacja komunikuje się wyłącznie z serwerem Home Assistant ustawionym przez użytkownika. Przesyła to, co jest potrzebne do sterowania systemem alarmowym i jego monitorowania: token dostępu, polecenia, wpisany kod alarmu oraz stany i historię paneli i ich czujników.

Przy adresie z https:// dane te są szyfrowane. Przy adresie z http:// nie są; aplikacja ostrzega przed użyciem takiego adresu.

Jeśli włączone jest monitorowanie w tle, aplikacja utrzymuje to połączenie także wtedy, gdy jest zamknięta.

## 3. Dane na urządzeniu

- adres serwera Home Assistant
- token dostępu, zaszyfrowany kluczem z Android Keystore
- wybrane panele z nazwami i ikonami, ostatni znany stan paneli (dla widżetów) oraz ustawienia aplikacji

Kody alarmu nigdy nie są zapisywane. Historia jest wczytywana tylko do wyświetlenia i nie jest zapisywana.

Wyeksportowana konfiguracja zawiera adres, token i panele, zaszyfrowane hasłem wybranym przez użytkownika. Użytkownik decyduje, gdzie plik jest przechowywany i kto go otrzyma.

Jeśli sparowany jest zegarek z Alarmstrong, telefon przesyła do niego adres, token, wybrane panele i trwające ostrzeżenia przez Usługi Google Play (Wear OS). Gdy zegarek nie może sam połączyć się z Home Assistant, tą samą drogą przez telefon przesyłane są także stany, polecenia i wpisany kod alarmu. Zegarek przechowuje token w postaci zaszyfrowanej, a kodów alarmu nigdy nie zapisuje.

## 4. Uprawnienia

- Sieć: połączenie z Home Assistant
- Powiadomienia, wyświetlanie na pełnym ekranie i wibracja: ostrzeganie o opóźnieniu wejścia i alarmie
- Usługa na pierwszym planie, uruchamianie po włączeniu urządzenia, wyjątek od optymalizacji baterii: monitorowanie w tle

## 5. Podmioty trzecie

Aplikacja nie zawiera narzędzi analitycznych ani reklam. Link do Ko-fi w ustawieniach otwiera przeglądarkę dopiero po potwierdzeniu; obowiązuje tam polityka prywatności Ko-fi.

## 6. Zmiany

Niniejsza polityka prywatności może zostać zaktualizowana, gdy zmieni się aplikacja lub wymogi prawne.

## 7. Kontakt

Pytania dotyczące prywatności: alarmstrong@robnice.de
