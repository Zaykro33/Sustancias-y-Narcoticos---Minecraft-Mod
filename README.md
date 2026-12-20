# Ficción: sabores y cultivos

Primera versión jugable de un mod **Fabric para Minecraft 1.20.1**. Todo el contenido y los efectos son ficticios y solo existen dentro del juego.

## Contenido

- Tres vapers reutilizables: sandía, frutos del bosque y limón. Cada sabor da un efecto breve distinto y tiene enfriamiento.
- Semillas místicas, una maceta de cultivo con cuatro etapas visuales y cosecha de dos setas tras aproximadamente un minuto de juego.
- Mesa de cigarrillos con menú propio: introduce una seta mística, espera 5 segundos y recoge un cigarrillo de seta.
- Mesa de mezclas con menú propio: combina una baya efervescente y polvos de mezcla; en 5 segundos produce polvo efervescente.
- Un comerciante errante puede vender bayas, semillas y polvos de mezcla por esmeraldas, para que la cadena también tenga una vía de obtención en supervivencia.
- El cigarrillo de seta se usa con animación; da náuseas y mucha velocidad temporal. El polvo efervescente causa una sobrecarga cromática visible y añade daño de ataque temporal.
- Modelos voxel 3D y texturas pixel-art originales para objetos, maceta y mesas. Las interfaces muestran el progreso animado.

## Cómo probarlo

1. Instala **Minecraft 1.20.1**, **Fabric Loader 0.15.11 o posterior** y **Fabric API 0.92.2+1.20.1**.
2. Para probar rápido, busca los objetos de **Ficción** en el inventario creativo; en supervivencia, busca al comerciante errante para comprar semillas e ingredientes.
3. Usa semillas místicas sobre la maceta. Cuando la seta esté madura, vuelve a interactuar para cosecharla.
4. Abre la mesa de cigarrillos y coloca una seta en la entrada. En la mesa de mezclas coloca bayas en la entrada y polvos en el aditivo. Al completarse el indicador, recoge el producto de la salida.
5. Haz clic derecho para usar los vapers o consumir los productos procesados.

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

Este repositorio no traía proyecto de mod, versión ni loader. Por eso la primera versión se ha creado desde cero con Fabric, Minecraft 1.20.1, mappings Yarn y objetivo de bytecode Java 17. Cambiar esa base en el futuro requerirá migrar el código y revisar compatibilidad de recursos.
