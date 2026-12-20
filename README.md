# Ficción: sabores y cultivos

Mod **Fabric para Minecraft 1.20.1**. Todo el contenido y los efectos son ficticios y solo existen dentro del juego.

## Contenido y mecánicas

- Tres vapers reutilizables: sandía, frutos del bosque y limón. Cada carga da un efecto breve distinto; cada dispositivo tiene 80 usos y muestra su desgaste en la barra de durabilidad.
- Para recargar un vaper, sostén una **Recarga de vaper** en una mano y el dispositivo gastado en la otra, y úsala. Las recargas se pueden conseguir con el comerciante errante por 3 esmeraldas o desde el inventario creativo.
- Las semillas místicas crecen en una maceta con cuatro etapas visuales. Apunta a una planta para ver el porcentaje exacto; cada uso de polvo de hueso añade un 25 % de crecimiento. La cosecha produce dos setas.
- La mesa de cigarrillos procesa una seta mística en 5 segundos. Consumir el cigarrillo da 45 segundos de velocidad III y 28 segundos de un efecto visual cromático propio, en lugar de las náuseas vanilla.
- La mesa de mezclas combina una baya efervescente y polvos de mezcla en 5 segundos. El polvo efervescente aplica durante 30 segundos una sobrecarga de colores cálidos muy saturados y añade 4 puntos de daño de ataque.
- Las dos mesas tienen menús rediseñados con slots, flujo de entrada/proceso/salida e indicadores de progreso más detallados. Los bloques muestran sus modelos voxel 3D en el mundo.
- Un comerciante errante puede vender semillas, bayas, polvos de mezcla y recargas; en una oferta poco frecuente también vende vapers nuevos para sustituir los gastados.

## Cómo probarlo

1. Instala **Minecraft 1.20.1**, **Fabric Loader 0.15.11 o posterior** y **Fabric API 0.92.2+1.20.1**.
2. Para probar rápido, busca los objetos de **Ficción** en el inventario creativo; en supervivencia, busca al comerciante errante para comprar ingredientes, recargas y, de vez en cuando, vapers nuevos.
3. Coloca la maceta, planta semillas místicas y apunta a la planta para consultar el progreso. Usa polvo de hueso para acelerar el crecimiento y vuelve a interactuar cuando esté madura para cosechar.
4. Abre la mesa de cigarrillos y coloca una seta en la entrada. En la mesa de mezclas coloca bayas en la entrada y polvos en el aditivo. Cuando el indicador llegue al final, recoge el producto de la salida.
5. Haz clic derecho para usar los vapers o consumir los productos procesados. Para recargar, sostén el refill y el vaper gastado en manos distintas.

## Construir desde el código

Requiere **Java 17 o posterior**. No hace falta instalar Gradle: el repositorio incluye Gradle Wrapper.

Linux/macOS:

```bash
./gradlew build
./gradlew runClient
```

Windows:

```bat
gradlew.bat build
gradlew.bat runClient
```

El JAR queda en `build/libs/ficcion-0.1.0.jar`. Para usarlo en un perfil normal, copia ese archivo a la carpeta `mods` junto a Fabric API.

## Base técnica

Fabric, Minecraft 1.20.1, mappings Yarn y bytecode Java 17. Cambiar esa base en el futuro requerirá migrar el código y revisar compatibilidad de recursos.
