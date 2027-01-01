# Animal Mouse Cursor · 0.8.1

Gatito de escritorio para Windows 10 y 11 con JavaFX y JNA. Conserva el puntero de Windows.

![Gato en movimiento](docs/gatito.gif)

La vista previa se generó con el dibujo Java de la versión 0.8.1. Las pausas están abreviadas para mostrar el paseo, la carrera, el salto, las caricias y el despertar.

## Ejecución

Con JDK 25 y Maven, abre una terminal en la raíz y ejecuta `mvn clean javafx:run`.
En IntelliJ recarga el proyecto Maven después de actualizarlo y selecciona JDK 25 para Maven.

Minimiza el panel para dejar el gato visible. Ajusta el tamaño entre 32 y 128 px.
La aplicación recuerda el tamaño en las preferencias del usuario.
Desmarca «Mostrar el gato» para ocultarlo. Pulsa «Salir» para terminar.

## Prueba manual en Windows

1. Cambia a otra aplicación y mueve el puntero. El gato debe caminar y correr para alcanzarte.
2. Pulsa los botones izquierdo y derecho. Ambos activan la patita. Comprueba que puedes pulsar y arrastrar elementos debajo del gato sin perder el foco.
3. Deja el ratón quieto. A los 5 s se sienta, a los 15 s se tumba y a los 30 s duerme con el perfil Curioso. Al moverlo se estira.
4. Prueba los bordes de la pantalla y los cambios de monitor. Comprueba que el tamaño se conserva al volver a abrir.

La detección consulta el estado de ambos botones en cada fotograma. Puede perder pulsaciones muy breves.
El seguimiento global y el paso de clics necesitan validación en Windows. La demo web demo.html conserva el prototipo 0.1.

## Prueba de movimiento sin interfaz

Tras `mvn test-compile`, ejecuta en Windows
`java -ea -cp "target/classes;target/test-classes" com.animalcursor.MotionCheck`.

## Sonido y personalidad · 0.4

El panel permite activar el audio, ajustar el volumen (35 % inicial) y probar el maullido.
El volumen y el silencio se conservan entre sesiones. Ocultar el gato detiene el sonido.
Los clics producen un toque como máximo cada 1,5 s. Al tumbarse emite un maullido soñoliento. Ronronea en bucle mientras duerme y al despertar elige al azar entre dos maullidos.
Silenciar o esconder al gato detiene el ronroneo. Vuelve a sonar al activar el audio si sigue dormido.

| Perfil | Velocidad | Duerme tras | Probabilidad de trino alegre en un toque |
|---|---|---|---|
| Tranquilo | 80 % | 20 s | 0 % |
| Curioso (inicial) | 100 % | 30 s | 15 % |
| Juguetón | 125 % | 45 s | 45 % |

El trino puede sonar como máximo una vez cada 12 s. El perfil se conserva entre sesiones.
Para probar el bucle, selecciona Tranquilo y deja el ratón quieto durante 40 s. Mueve el ratón para comprobar que cesa el ronroneo.
Los seis WAV se reproducen localmente mediante Java Sound. Si el dispositivo no admite el audio, el gato sigue funcionando.

Para comprobar los eventos y los WAV tras compilar, ejecuta en Windows
`java -ea -cp "target/classes;target/test-classes" com.animalcursor.SoundCheck`.

## Animaciones de la versión 0.5

Mientras está de pie y quieto el gato parpadea y balancea la cola. En cada pausa puede dar un salto breve antes de sentarse. La probabilidad es del 5 % en Tranquilo, 30 % en Curioso y 80 % en Juguetón. Entre los 7,3 y los 11,5 segundos de inactividad comienza a limpiarse la cara con una pata. Estas acciones automáticas mantienen los tiempos de descanso.

Pulsa «Saltar» o «Asearse» y deja quieto el ratón para ver la animación completa. Moverlo o hacer clic interrumpe la acción. En el borde superior de la pantalla se limita la altura del salto.

Prueba adicional tras compilar en Windows con `java -ea -cp "target/classes;target/test-classes" com.animalcursor.ActionCheck`.

## Pelajes y ronroneo de la versión 0.6

Elige una miniatura para aplicar el pelaje al instante. Naranja, azul ruso, británico crema, atigrado plata y esmoquin usan la misma silueta y animaciones. Se guarda la selección al cerrar.

Pulsa «Probar ronroneo» con el gato visible y el sonido activado. La prueba dura 9 segundos y se puede detener antes. Si el gato sigue dormido, su ronroneo normal continúa. El botón indica si la salida de audio del ronroneo no está disponible.

La grabación está ecualizada para altavoces pequeños. El reproductor envía el audio PCM en bloques a Java Sound y vuelve al inicio del WAV sin depender de la repetición de Clip. El control de volumen afecta al ronroneo y a los demás efectos.

## Panel e interacciones de la versión 0.7

- **Mi gato** permite cambiar el pelaje, la personalidad y el tamaño y activar las huellas. Se desvanecen en 0,7 s.
- **Jugar** permite lanzar un ovillo, dar pescado, acariciar, saltar y asearse. Para acariciar sin botones, mueve el puntero varias veces de lado a lado por la cabeza del gato cuando esté quieto. Un clic fuera del panel interrumpe el juego.
- **Descanso** contiene los controles de sonido y el rincón para dormir. Pulsa «Elegir rincón» y sitúa el puntero en el lugar deseado antes de que pasen tres segundos. Tras 15 s sin actividad el gato irá allí. Pulsa «Quitar» para que vuelva a descansar junto al puntero.

Si la bandeja de Windows está disponible, cerrar o minimizar el panel lo oculta. Haz doble clic en el icono del gato junto al reloj para recuperarlo. El menú contextual permite abrir el panel, mostrar u ocultar el gato, cambiar el sonido y salir. Si Windows no admite la bandeja, minimizar conserva el panel en la barra de tareas y cerrar termina la aplicación.

Para probar la lógica adicional después de compilar en Windows, ejecuta `java -ea -cp "target/classes;target/test-classes" com.animalcursor.PlayCheck`.

## Animación de la versión 0.8

El mismo gato se dibuja en cada postura con Java2D y se presenta en JavaFX. El pelaje, la cara y las proporciones son comunes a las acciones. La zancada depende de la distancia recorrida, el tamaño y el ritmo. Los giros pasan por una vista frontal. La cola, la respiración, los párpados y las orejas tienen sus propios movimientos.

Para probarlo, cambia de dirección durante una carrera, pulsa «Saltar», acaricia al gato y deja que se duerma. Durante las caricias cierra los ojos y ronronea. Mueve el puntero al despertar para ver el estiramiento y el bostezo.

Tras compilar, ejecuta en Windows `java -ea -cp "target/classes;target/test-classes" com.animalcursor.RigCheck` para comprobar el dibujo y los ciclos de marcha.

## Dibujo y voz de la versión 0.8.1

El gato recupera las ilustraciones de la versión 0.7 en reposo, al dormir, saltar, asearse, comer y levantar la patita. Al caminar y correr se dibujan las patas y el cuerpo de forma articulada usando la cara y la cola originales. El ritmo de la zancada depende del desplazamiento.

En «Descanso», pulsa «Probar maullido» para escuchar una de las dos nuevas vocalizaciones generadas. Las caricias tienen un tercer sonido más suave y conservan el ronroneo.
