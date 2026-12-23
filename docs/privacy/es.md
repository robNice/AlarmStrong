# Política de privacidad

[العربية](ar.md) | [Dansk](da.md) | [Deutsch](de.md) | [Ελληνικά](el.md) | [English](../../PRIVACY.md) | **Español** | [Suomi](fi.md) | [Français](fr.md) | [Íslenska](is.md) | [Italiano](it.md) | [日本語](ja.md) | [한국어](ko.md) | [Norsk bokmål](nb.md) | [Nederlands](nl.md) | [Polski](pl.md) | [Português](pt.md) | [Português (Brasil)](pt-BR.md) | [Русский](ru.md) | [Svenska](sv.md) | [Türkçe](tr.md) | [Українська](uk.md)

## 1. General

Alarmstrong controla un sistema de alarma Alarmo en Home Assistant. El desarrollador no recopila, guarda ni trata datos personales de los usuarios.

## 2. Comunicación de red

La aplicación se comunica únicamente con el servidor de Home Assistant que ha configurado el usuario. Transmite lo necesario para controlar y vigilar el sistema de alarma: el token de acceso, los comandos, un código de alarma introducido y los estados y el historial de los paneles y sus sensores.

Con una dirección https:// esto va cifrado. Con una dirección http:// no; la aplicación avisa antes de usar una dirección así.

Si la vigilancia en segundo plano está activada, la aplicación mantiene abierta esta conexión mientras está cerrada.

## 3. Datos en el dispositivo

- dirección del servidor de Home Assistant
- token de acceso, cifrado con una clave del Android Keystore
- paneles elegidos con sus nombres e iconos, el último estado conocido de los paneles (para los widgets) y los ajustes de la aplicación

Los códigos de alarma nunca se guardan. El historial solo se carga para mostrarlo y no se guarda.

Una configuración exportada contiene la dirección, el token y los paneles, cifrados con la contraseña elegida por el usuario. El usuario decide dónde se guarda el archivo y quién lo recibe.

Si hay un reloj con Alarmstrong vinculado, el teléfono envía a ese reloj la dirección, el token, los paneles elegidos y los avisos en curso a través de los servicios de Google Play (Wear OS). Mientras el reloj no pueda acceder a Home Assistant por sí mismo, los estados, los comandos y un código de alarma introducido también pasan por esta vía a través del teléfono. El reloj guarda el token cifrado y nunca guarda códigos de alarma.

## 4. Permisos

- Red: conexión con Home Assistant
- Notificaciones, pantalla completa y vibración: aviso del retardo de entrada y de una alarma
- Servicio en primer plano, inicio tras el encendido, excepción de la optimización de batería: vigilancia en segundo plano

## 5. Terceros

La aplicación no contiene herramientas de análisis ni publicidad. El enlace a Ko-fi en los ajustes solo abre el navegador web tras una confirmación; allí se aplica la política de privacidad de Ko-fi.

## 6. Cambios

Esta política de privacidad puede actualizarse cuando cambien la aplicación o los requisitos legales.

## 7. Contacto

Preguntas sobre privacidad: alarmstrong@robnice.de
