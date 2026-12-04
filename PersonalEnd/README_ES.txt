PERSONALEND - BURRILANDIASMP
============================

Qué hace
--------
- Cuando un jugador entra por un portal del End desde el Overworld, va a un mundo End exclusivo suyo.
- Cada mundo se guarda por UUID del jugador y conserva sus construcciones y progreso.
- El jugador regresa al punto del Overworld desde el que entró usando el portal de salida del End.
- El End original (world_the_end / el mundo End que ya usa tu servidor) no se modifica.
- Los portales del Nether no se redirigen.

IMPORTANTE
----------
Este proyecto es el CÓDIGO FUENTE, no un .jar ya compilado.
No lo subas directamente a la carpeta plugins. Primero hay que compilarlo.
Está preparado para Paper API 26.3 y Java 25. Haz una copia de seguridad
completa del servidor antes de probarlo.

Cómo compilar
-------------
1. En un PC instala JDK 25 y Gradle 9 o superior.
2. Abre una terminal dentro de esta carpeta.
3. Ejecuta:
       gradle build
4. El plugin compilado aparecerá en:
       build/libs/PersonalEnd-1.0.0.jar

También puedes subir el proyecto a un repositorio privado de GitHub y usar
el flujo de GitHub Actions incluido en .github/workflows/build.yml para
generar el .jar en la pestaña Actions.

Cómo instalar
-------------
1. Apaga el servidor.
2. Haz una copia de seguridad completa, especialmente de los mundos.
3. Sube PersonalEnd-1.0.0.jar a la carpeta plugins.
4. Inicia el servidor y revisa la consola.
5. Prueba primero con una cuenta de prueba, no con tu mundo principal.

Notas importantes
-----------------
- Cada jugador tendrá un End persistente distinto. Los amigos que entren por
  un portal también serán enviados a SU propio End, no al End del dueño del portal.
- La Stronghold sigue estando en el Overworld compartido; el plugin separa el
  End al entrar, no crea Strongholds nuevas.
- El Dragón se gestiona mediante el sistema vanilla de combate del End. Debe
  probarse en una copia del servidor para verificar el comportamiento exacto
  de generación de la dimensión en la compilación de Paper que uses.
- No borres las carpetas personalend_<UUID>: contienen el progreso individual.
- Si un jugador no puede regresar por el portal, no borres su mundo; revisa
  primero la consola y la configuración del plugin.
