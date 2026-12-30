# Animal Mouse Cursor · 0.3.0

Gatito de escritorio para Windows 10 y 11 con JavaFX y JNA. Conserva el puntero de Windows.

## Ejecución

Con JDK 25 y Maven, abre una terminal en la raíz y ejecuta `mvn clean javafx:run`.
En IntelliJ recarga el proyecto Maven después de actualizarlo y selecciona JDK 25 para Maven.

Minimiza el panel para dejar el gato visible. Ajusta el tamaño entre 32 y 128 px.
La aplicación recuerda el tamaño en las preferencias del usuario.
Desmarca «Mostrar el gato» para ocultarlo. Cierra el panel o pulsa «Salir» para terminar.

## Prueba manual en Windows

1. Cambia a otra aplicación y mueve el puntero. El gato debe caminar y correr para alcanzarte.
2. Pulsa los botones izquierdo y derecho. Ambos activan la patita. Comprueba que puedes pulsar y arrastrar elementos debajo del gato sin perder el foco.
3. Deja el ratón quieto. A los 5 s se sienta, a los 15 s se tumba y a los 30 s duerme. Al moverlo se estira.
4. Prueba los bordes de la pantalla y los cambios de monitor. Comprueba que el tamaño se conserva al volver a abrir.

La detección consulta el estado de ambos botones en cada fotograma. Puede perder pulsaciones muy breves.
El seguimiento global y el paso de clics necesitan validación en Windows. La demo web demo.html conserva el prototipo 0.1.

## Prueba de movimiento sin interfaz

Tras `mvn test-compile`, ejecuta en Windows
`java -ea -cp "target/classes;target/test-classes" com.animalcursor.MotionCheck`.

## Sonido · 0.3

El panel permite activar el audio, ajustar el volumen (35 % inicial) y probar el maullido.
El volumen y el silencio se conservan entre sesiones. Ocultar el gato detiene el sonido.
Los clics producen un toque como máximo cada 1,5 s. Al dormirse ronronea una vez y al despertar maúlla.
Los tres WAV se reproducen localmente mediante Java Sound. Si el dispositivo no admite el audio, el gato sigue funcionando.

Para comprobar los eventos y los WAV tras compilar, ejecuta en Windows
`java -ea -cp "target/classes;target/test-classes" com.animalcursor.SoundCheck`.
