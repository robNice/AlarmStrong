# Ayuda

Alarmstrong (se pronuncia «Al Armstrong») controla tu sistema de alarma Alarmo en Home Assistant: ver su estado, armarlo, desarmarlo y recibir avisos de un retardo de entrada o de una alarma. La aplicación habla directamente con tu Home Assistant, sin ningún otro servidor de por medio.

[toc] Contenido

## Configuración

Necesitas un Home Assistant con la integración Alarmo configurada. Todo lo demás se hace en los ajustes, que abres con el engranaje de arriba a la derecha. Los cambios solo se aplican cuando tocas «Guardar».

### Conexión con Home Assistant

![Pestaña Conexión](settings_connection.webp)

- URL de Home Assistant: la dirección que también abres en el navegador web, con http:// o https:// y el puerto, si hace falta.
- Token de acceso de larga duración: créalo en Home Assistant, en tu perfil, en «Seguridad». Home Assistant lo muestra una sola vez, así que cópialo enseguida.
- «Probar conexión» comprueba ambos y te dice cuántos paneles de Alarmo se han encontrado.
- La (i) junto a los campos los explica en detalle.

### Paneles y tema

![Pestaña Apariencia](settings_display.webp)

- En la pestaña «Apariencia» eliges un tema claro u oscuro, o sigues el del sistema.
- Debajo están los paneles de Alarmo. Un panel es o bien un área concreta o bien el panel maestro, que reúne todas las áreas. Marca todos los paneles que quieras controlar.
- Arrastra un panel por su tirador para cambiar el orden.
- El lápiz da a un panel un nombre y un icono propios. Su nombre en Home Assistant no cambia. Cuando se añaden, renombran o eliminan paneles en Home Assistant, Alarmstrong se adapta por sí solo. Un panel que no has marcado sigue sin marcar.

## Uso de la aplicación

### El resumen

![Resumen](main.webp)

- Cada panel tiene una tarjeta con su estado: verde significa desarmado; azul, armado; naranja, un retardo, y rojo, una alarma.
- Con los botones eliges el modo. Se ofrecen los modos configurados para el panel en Alarmo.
- Con el sistema armado, puedes cambiar directamente a otro modo. Durante una cuenta atrás o una alarma solo aparece «Desarmar».
- Toca la tarjeta para abrir la página de detalles. También puedes deslizar hacia los lados o tocar los puntos de abajo, que muestran el estado de cada panel en su color.
- Si has elegido un solo panel, ves directamente su página de detalles.

### La página de detalles

![Página de detalles](detail.webp)

- Debajo del estado están los sensores del panel: si están abiertos o cerrados y en qué modos los vigila Alarmo.
- «Eventos recientes» despliega el historial de los últimos 7 días, con el nombre de la persona si Alarmo lo conoce.

### Introducir un código

![Teclado numérico](code.webp)

Si hace falta un código se define en Alarmo, por separado para armar, desarmar y cambiar de modo. Alarmstrong solo lo pide cuando Alarmo lo exige y nunca lo guarda.

### Sensores abiertos

![Aviso de sensores abiertos](open_sensors.webp)

Si una ventana o una puerta abierta impide armar, la aplicación indica los sensores. Ciérralos e inténtalo de nuevo, o toca «Armar igualmente». En ese caso, los sensores abiertos no se vigilan. Alarmo vuelve a comprobar los sensores al final del retardo de salida, así que el mensaje también puede aparecer solo entonces. Aparece únicamente en el dispositivo desde el que has armado.

### Panel maestro y áreas

Cuando se dispara un área, también se dispara el panel maestro de Alarmo. Si solo desarmas el área, el panel maestro sigue disparado mientras haya otra área armada. Alarmstrong pregunta entonces si quieres desarmar también el panel maestro. En la pestaña «Comportamiento» puedes hacer que ocurra automáticamente. Desarmar el panel maestro siempre desarma todas las áreas.

## Retardo de entrada y alarma

![Alarma a pantalla completa](alarm.webp)

- Si alguien entra sin desarmar, empieza el retardo de entrada. El teléfono avisa con un sonido, vibración y una cuenta atrás.
- Cuando se dispara la alarma, el teléfono suena con su propio sonido y, si quieres, muestra la alarma sobre la pantalla de bloqueo.
- Puedes detener el sonido en el teléfono. El sistema de alarma de casa sigue hasta que lo desarmes.

### Sonidos y comportamiento

![Pestaña Comportamiento](settings_behavior.webp)

- El aviso y la alarma tienen cada uno su propio sonido, que puedes elegir y probar.
- «También en modo silencio» reproduce el sonido con el volumen de alarma (despertador). En «No molestar», las alarmas deben estar permitidas para ello.
- «Mostrar sobre la pantalla de bloqueo» enciende la pantalla cuando se dispara la alarma.

### Vigilar en segundo plano

Para que los avisos y las alarmas lleguen con la aplicación cerrada, Alarmstrong mantiene abierta la conexión con Home Assistant. Android muestra para ello una notificación silenciosa y permanente. Permite las notificaciones y desactiva la optimización de batería para Alarmstrong; de lo contrario, un aviso puede llegar demasiado tarde. Tu teléfono tiene que poder acceder a Home Assistant, también cuando estás fuera.

No confíes solo en el teléfono: sin red, con la batería agotada o apagado, no llega ningún aviso. La aplicación no sustituye a una sirena.

## Compartir la configuración

![Pestaña Compartir](settings_share.webp)

- «Exportar» guarda la dirección, el token y los paneles en un archivo, cifrado con una contraseña que tú eliges.
- «Importar» lee el archivo en otro dispositivo. Después, toca «Guardar».
- Da el archivo y la contraseña solo a quienes puedan controlar tu sistema de alarma. Los códigos de alarma nunca se incluyen.

## Widget

- Como widget, un panel también se puede controlar desde la pantalla de inicio y, en los teléfonos que permiten widgets allí, desde la pantalla de bloqueo. Añade un widget para cada panel que quieras. Al añadirlo eliges también su tema, el color y la opacidad de la tarjeta y el color del texto. Los teléfonos Samsung no lo ofrecen en la pantalla de bloqueo.
- Para añadirlo, mantén pulsado un hueco libre de la pantalla de inicio, elige «Widgets» y después Alarmstrong.
- Si no hace falta código y el teléfono está bloqueado, el widget pide desbloquearlo antes de desarmar o cambiar de modo. Armar funciona al instante.
- Si hay sensores abiertos que impiden armar, el widget lo indica. Toca el mensaje para verlos y, si quieres, armar igualmente.
- Con la vigilancia en segundo plano activada, el widget está siempre al día. Sin ella, muestra cuándo se conoció el estado por última vez y se actualiza con un toque.

<!-- Watch app: not on Google Play yet
## Reloj

![Alarmstrong en el reloj](watch.webp)

- Alarmstrong también está disponible para relojes con Wear OS. En el reloj no hay nada que configurar: la conexión y los paneles vienen del teléfono.
- Ves el estado, armas y desarmas, con código si hace falta. Desliza hacia los lados para cambiar de panel.
- Si el reloj no puede acceder a Home Assistant por sí mismo, todo pasa por el teléfono. Entonces muestra «Vía teléfono».
- El retardo de entrada y la alarma vibran en tu muñeca. Estos avisos vienen del teléfono, así que la vigilancia en segundo plano tiene que estar activada allí. Al silenciar en el reloj o en el teléfono se detienen ambos.
-->

## Si algo no funciona

- Sin conexión: comprueba la dirección y el token con «Probar conexión». Si solo funciona en casa, la dirección no es accesible desde el exterior.
- No se encuentra ningún panel: Alarmo tiene que estar instalado en Home Assistant y tener al menos un modo configurado.
- Los avisos llegan tarde o no llegan: en la pestaña «Comportamiento», revisa la vigilancia en segundo plano, las notificaciones y la optimización de batería. Algunos fabricantes tienen funciones adicionales de ahorro de energía en los ajustes de Android.
- «Alarmo no permite esta acción»: el código no es válido para esta acción o el modo no está configurado para el panel.

## Privacidad

Alarmstrong no recopila datos ni contiene publicidad. El token se guarda cifrado en tu dispositivo y los códigos de alarma nunca se guardan. Abre la política completa con «Política de privacidad», al final de los ajustes.
