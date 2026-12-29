# Ayuda

Alarmstrong (se pronuncia «Al Armstrong») controla tu sistema de alarma Alarmo en Home Assistant. La aplicación te muestra el estado del sistema y te permite armarlo o desarmarlo. El teléfono te avisa cuando empieza un retardo de entrada o se dispara una alarma. Para ello, la aplicación se conecta directamente con tu Home Assistant y no utiliza ningún otro servidor.

[toc] Contenido

## Configuración

Necesitas un Home Assistant con la integración Alarmo configurada. Todo lo demás se hace en los ajustes, que abres con el engranaje de arriba a la derecha. Los cambios solo se aplican cuando tocas «Guardar».

### Conexión con Home Assistant

![Pestaña Conexión](settings_connection.webp)

- URL de Home Assistant: la dirección que también abres en el navegador web, con http:// o https:// y el puerto, si hace falta.
- Token de acceso de larga duración: créalo en Home Assistant, en tu perfil, en «Seguridad». Cópialo enseguida, porque Home Assistant lo muestra una sola vez. El usuario no necesita permisos de administrador para ello.
- «Probar conexión» comprueba ambos y te dice cuántos paneles de Alarmo se han encontrado. Si has cambiado alguno de los dos, la aplicación también comprueba la conexión cuando tocas «Guardar» y solo guarda si funciona.
- Encontrarás una explicación detallada de los campos en la (i) que hay junto a ellos.

### Paneles y tema

![Pestaña Apariencia](settings_display.webp)

- En la pestaña «Apariencia» eliges un tema claro u oscuro, o sigues el del sistema.
- Debajo están los paneles de Alarmo. Un panel es o bien un área concreta o bien el panel maestro, que reúne todas las áreas. Marca todos los paneles que quieras controlar.
- Arrastra un panel por su tirador para cambiar el orden.
- Con el lápiz puedes dar a un panel un nombre y un icono propios. Su nombre en Home Assistant no cambia. Cuando se añaden, renombran o eliminan paneles en Home Assistant, Alarmstrong aplica el cambio por sí solo. Un panel que no has marcado sigue sin marcar.

## Uso de la aplicación

### El resumen

![Resumen](main.webp)

- Cada panel tiene una tarjeta cuyo color indica el estado. El verde significa desarmado y el azul, armado, mientras que el naranja indica un retardo y el rojo, una alarma.
- Con los botones eliges uno de los modos que están configurados para el panel en Alarmo.
- Con el sistema armado, puedes cambiar directamente a otro modo. Durante una cuenta atrás o una alarma solo aparece «Desarmar».
- Toca la tarjeta para abrir la página de detalles. También puedes deslizar hacia los lados o tocar los puntos de abajo, que además muestran con su color el estado de cada panel.
- Si has elegido un solo panel, ves directamente su página de detalles.

### La página de detalles

![Página de detalles](detail.webp)

- Debajo del estado encontrarás los sensores del panel. Ahí puedes ver si están abiertos o cerrados y en qué modos los vigila Alarmo.
- «Eventos recientes» despliega el historial de los últimos 7 días. Si Alarmo sabe quién ha manejado el sistema, también se muestra su nombre.

### Sensores en el historial

«Eventos recientes» muestra cuándo se armó o desarmó un panel y cuándo saltó una alarma. En el caso de una alarma, también aparece el sensor que la activó. También puedes activar el historial detallado de sensores concretos. Entonces verás además, por ejemplo, cuándo se abrió y se cerró una puerta o cuándo se detectó movimiento. De forma predeterminada está desactivado. Lo activas para cada sensor que quieras con una etiqueta en Home Assistant:

- Abre en Home Assistant «Ajustes > Áreas, etiquetas y zonas» y crea una etiqueta que se llame exactamente «Alarmstrong History».
- Abre el sensor y añade la etiqueta en sus ajustes. Tiene que estar en la propia entidad, porque una etiqueta en el dispositivo no cuenta.
- La aplicación aplica el cambio enseguida y muestra el sensor en todos los móviles que usan este Home Assistant. Si quitas la etiqueta, el sensor vuelve a desaparecer del historial.
- Si un sensor se configuró en YAML sin «unique_id», Home Assistant no puede asignarle una etiqueta. En ese caso, añade primero un «unique_id».
- Home Assistant sigue registrando todos los sensores, muestre lo que muestre la aplicación. Si no quieres que lo haga, exclúyelos del registro en Home Assistant.

### Introducir un código

![Teclado numérico](code.webp)

En Alarmo decides si hace falta un código para armar, para desarmar o para cambiar de modo. Alarmstrong solo lo pide cuando Alarmo lo exige. El código no se guarda.

### Sensores abiertos

![Aviso de sensores abiertos](open_sensors.webp)

Si una ventana o una puerta abierta impide armar, la aplicación te muestra qué sensores están afectados. Puedes cerrarlos e intentarlo de nuevo, o tocar «Armar igualmente». En ese caso, los sensores abiertos no se vigilan. Como Alarmo vuelve a comprobar los sensores al final del retardo de salida, es posible que el mensaje no aparezca hasta entonces. Solo aparece en el dispositivo desde el que has armado.

### Panel maestro y áreas

Cuando un área dispara una alarma, siempre se dispara también el panel maestro de Alarmo. Si después desarmas solo el área, el panel maestro sigue disparado mientras haya otra área armada. En ese caso, Alarmstrong te pregunta si quieres desarmar también el panel maestro. Con un ajuste de la pestaña «Comportamiento» puedes hacer que ocurra automáticamente. Al desarmar el panel maestro se desarman también todas las áreas.

## Retardo de entrada y alarma

![Alarma a pantalla completa](alarm.webp)

- Si alguien entra en casa mientras el sistema está armado, empieza el retardo de entrada. El teléfono reproduce entonces un sonido de aviso, vibra y muestra una cuenta atrás.
- Cuando se dispara la alarma, el teléfono suena con un sonido distinto. Si quieres, la alarma se muestra también sobre la pantalla de bloqueo. Puedes activar lo mismo para el retardo de entrada y su cuenta atrás.
- Puedes detener el sonido en el teléfono. Aun así, la alarma de casa continúa hasta que desarmes el sistema.

### Sonidos y comportamiento

![Pestaña Comportamiento](settings_behavior.webp)

- Puedes elegir y probar un sonido distinto para el aviso y para la alarma.
- «También en modo silencio» reproduce el sonido con el volumen de alarma (despertador). En «No molestar», las alarmas deben estar permitidas para ello.
- «Mostrar sobre la pantalla de bloqueo» enciende la pantalla durante el retardo de entrada o cuando se dispara la alarma. Puedes ajustarlo por separado para cada caso.

### Vigilar en segundo plano

Para que los avisos y las alarmas lleguen con la aplicación cerrada, Alarmstrong mantiene abierta la conexión con Home Assistant. Android muestra para ello una notificación silenciosa y permanente. Para que ningún aviso llegue demasiado tarde, permite las notificaciones y desactiva la optimización de batería para Alarmstrong. Además, tu teléfono tiene que poder acceder a Home Assistant cuando estás fuera de casa.

Por favor, no confíes solo en el teléfono. Si no tiene red, se ha quedado sin batería o está apagado, no recibirás ningún aviso. Por eso, la aplicación no sustituye a una sirena.

## Compartir la configuración

![Pestaña Compartir](settings_share.webp)

- «Exportar» guarda la dirección, el token y los paneles en un archivo que se cifra con una contraseña que tú eliges.
- «Importar» lee el archivo en otro dispositivo. Después, toca «Guardar».
- Da el archivo y la contraseña solo a quienes puedan controlar tu sistema de alarma. Tus códigos de alarma no se incluyen en el archivo.

## Widget

- Con un widget puedes controlar un panel directamente desde la pantalla de inicio. Si tu teléfono admite widgets en la pantalla de bloqueo, también puedes usarlo allí. En los teléfonos Samsung esto no es posible. Se añade un widget distinto para cada panel, y en cada uno puedes ajustar el tema, el color del texto y el color y la opacidad de la tarjeta.
- Para añadirlo, mantén pulsado un hueco libre de la pantalla de inicio, elige «Widgets» y después Alarmstrong.
- Si no hace falta código y el teléfono está bloqueado, tienes que desbloquearlo antes de poder desarmar o cambiar de modo con el widget. Armar también funciona con el teléfono bloqueado.
- Si hay sensores abiertos que impiden armar, el widget muestra un mensaje. Tócalo para ver qué sensores están afectados. Desde ahí también puedes armar igualmente.
- Mientras la vigilancia en segundo plano esté activada, el widget está siempre al día. Si no lo está, muestra de cuándo es el estado y puedes tocarlo para actualizarlo.

<!-- Watch app: not on Google Play yet
## Reloj

![Alarmstrong en el reloj](watch.webp)

- Alarmstrong también está disponible para relojes con Wear OS. No tienes que configurar nada en el reloj, porque toma la conexión y los paneles del teléfono.
- El reloj muestra el estado del sistema y te permite armarlo o desarmarlo. Si hace falta un código, lo introduces en el reloj. Desliza hacia los lados para cambiar de panel.
- Si el reloj no puede acceder a Home Assistant por sí mismo, utiliza la conexión del teléfono y muestra «Vía teléfono».
- El reloj vibra durante un retardo de entrada y cuando se dispara la alarma. Como estos avisos vienen del teléfono, la vigilancia en segundo plano tiene que estar activada allí. Si silencias uno de los dos dispositivos, el otro también deja de avisar.
-->

## Si algo no funciona

- Sin conexión: comprueba la dirección y el token con «Probar conexión». Si solo funciona en casa, la dirección no es accesible desde el exterior.
- No se encuentra ningún panel: Alarmo tiene que estar instalado en Home Assistant y tener al menos un modo configurado.
- Los avisos llegan tarde o no llegan: en la pestaña «Comportamiento», revisa la vigilancia en segundo plano, las notificaciones y la optimización de batería. Algunos fabricantes tienen funciones adicionales de ahorro de energía en los ajustes de Android.
- «Alarmo no permite esta acción»: el código no es válido para esta acción o el modo no está configurado para el panel.

## Privacidad

Alarmstrong no recopila datos ni contiene publicidad. Tu token se guarda cifrado en tu dispositivo. La aplicación no guarda los códigos de alarma. Encontrarás la política completa en «Política de privacidad», al final de los ajustes.
