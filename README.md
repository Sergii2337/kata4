# Kata 4 - Creación de un servicio web con Javalin

## Objetivo

En esta práctica se construye un servicio web pequeño con Javalin que gestiona salas. Permite ver todas las salas, buscar una por su id y crear una nueva. Las respuestas son JSON.

La idea principal es separar la lógica de la entrada HTTP: el manejador de Javalin lee la petición, llama a un caso de uso y prepara la respuesta. Los casos de uso no saben que existe HTTP ni JSON.

## Vídeo explicativo

PENDIENTE: enlace al vídeo (máximo 7 minutos)

## Dependencias y versión de JDK

- JDK 27
- Maven, que gestiona la compilación y descarga las dependencias a través del pom.xml
- IntelliJ IDEA Community
- Javalin 7.2.4, para el servidor y las rutas
- slf4j-simple 2.0.20, para que Javalin pueda escribir sus mensajes en la consola
- Gson 2.14.0, para leer y escribir el JSON
- JUnit 6.1.3, solo para las pruebas

## Cómo compilar y ejecutar

1. Abrir la carpeta del proyecto en IntelliJ IDEA.
2. Esperar a que IntelliJ cargue el proyecto Maven y descargue las dependencias.
3. Abrir src/main/java/software/ulpgc/Main.java.
4. Ejecutar con Shift + F10 o con el botón verde que aparece junto al método main.

Cuando en la consola aparece "Listening on http://localhost:8080/", el servicio está listo. Se para con el botón rojo de IntelliJ.

El puerto está en la constante PORT de Main. Si el 8080 está ocupado, se cambia ahí.

## Rutas

El servicio escucha en el puerto 8080.

| Método y ruta | Qué hace | Datos que espera | Respuesta correcta | Errores |
| --- | --- | --- | --- | --- |
| GET /rooms | Devuelve todas las salas | Ninguno | 200 con la lista | Ninguno previsto |
| GET /rooms/{id} | Devuelve una sala | El id, en la ruta | 200 con la sala | 404 si no existe |
| POST /rooms | Crea una sala | Un JSON con name, en el cuerpo | 201 con la sala creada | 400 si falta el nombre o el JSON no es válido |

Todas estas respuestas llevan el tipo application/json. Los errores tienen siempre la misma forma: un objeto con el campo error.

Las salas se guardan en memoria, así que se pierden al parar el servicio. Al arrancar siempre hay dos de ejemplo: Pallet Town y Cerulean City.

## Ejemplos de peticiones y respuestas

Los comandos están escritos para Git Bash y se ejecutan con el servicio arrancado. La opción -i muestra también el estado HTTP y las cabeceras. Los id los genera el servicio y son distintos cada vez que arranca.

### Ver todas las salas

```bash
curl -i http://localhost:8080/rooms
```

Estado 200:

```json
[{"id":"a56bf206-6528-444f-bf2d-bd69b5637e88","name":"Pallet Town"},{"id":"fbfb3a95-ec09-49d4-9476-e90eed622bc4","name":"Cerulean City"}]
```

### Crear una sala

```bash
curl -i -X POST http://localhost:8080/rooms -H "Content-Type: application/json" -d '{"name":"Lavender Town"}'
```

Estado 201:

```json
{"id":"af83ff2c-a695-4980-89fd-133a6e2d45ef","name":"Lavender Town"}
```

### Buscar una sala por su id

Hay que cambiar ID por el id que ha devuelto la petición anterior.

```bash
curl -i http://localhost:8080/rooms/ID
```

Estado 200:

```json
{"id":"af83ff2c-a695-4980-89fd-133a6e2d45ef","name":"Lavender Town"}
```

### Buscar una sala que no existe

```bash
curl -i http://localhost:8080/rooms/99
```

Estado 404:

```json
{"error":"There is no room with id 99"}
```

### Crear una sala con el nombre vacío

```bash
curl -i -X POST http://localhost:8080/rooms -H "Content-Type: application/json" -d '{"name":""}'
```

Estado 400:

```json
{"error":"Room name is required"}
```

### Enviar algo que no es JSON

```bash
curl -i -X POST http://localhost:8080/rooms -H "Content-Type: application/json" -d 'hello'
```

Estado 400:

```json
{"error":"The body must be a JSON object with the room name"}
```

## Estructura

```
kata4/
├── pom.xml
├── README.md
├── .gitignore
└── src/
    ├── main/java/software/ulpgc/
    │   ├── domain/
    │   │   └── Room.java
    │   ├── application/
    │   │   ├── exception/
    │   │   │   ├── InvalidRoomNameException.java
    │   │   │   └── RoomNotFoundException.java
    │   │   ├── port/
    │   │   │   ├── in/
    │   │   │   │   ├── CreateRoom.java
    │   │   │   │   ├── FindRoom.java
    │   │   │   │   └── ListRooms.java
    │   │   │   └── out/
    │   │   │       └── RoomRepository.java
    │   │   └── usecase/
    │   │       ├── CreateRoomUseCase.java
    │   │       ├── FindRoomUseCase.java
    │   │       └── ListRoomsUseCase.java
    │   ├── infrastructure/adapter/
    │   │   ├── in/web/
    │   │   │   ├── RoomWebService.java
    │   │   │   ├── CreateRoomRequest.java
    │   │   │   ├── ErrorResponse.java
    │   │   │   └── InvalidJsonException.java
    │   │   └── out/memory/
    │   │       └── InMemoryRoomRepository.java
    │   └── Main.java
    └── test/java/software/ulpgc/application/usecase/
        └── RoomUseCasesTest.java
```

### Clases

- Room: record con el id y el nombre de una sala.
- CreateRoom, FindRoom y ListRooms: interfaces con las tres operaciones que ofrece la aplicación. Son los puertos de entrada.
- CreateRoomUseCase, FindRoomUseCase y ListRoomsUseCase: implementan esas operaciones. CreateRoomUseCase comprueba el nombre y genera el id.
- InvalidRoomNameException y RoomNotFoundException: los dos errores previstos de los casos de uso, un nombre que no vale y una sala que no existe.
- RoomRepository: interfaz con lo que los casos de uso necesitan para guardar y buscar salas. Es el puerto de salida.
- InMemoryRoomRepository: implementa RoomRepository guardando las salas en un mapa. Es el adaptador de salida.
- RoomWebService: arranca Javalin, registra las rutas y contiene los manejadores. Es el adaptador de entrada.
- CreateRoomRequest: record con la forma del JSON que se recibe al crear una sala.
- ErrorResponse: record con la forma del JSON de error.
- InvalidJsonException: el error de un cuerpo que no se puede leer como JSON.
- Main: crea las piezas, las conecta, añade las salas de ejemplo y arranca el servicio.

### Decisiones de diseño

- Los manejadores no deciden nada sobre las salas: leen la petición, llaman al caso de uso y ponen el estado HTTP.
- Cada error previsto tiene su propia excepción y RoomWebService decide en un solo sitio su estado HTTP: RoomNotFoundException es un 404, e InvalidRoomNameException e InvalidJsonException son un 400. Con las excepciones generales de Java, un fallo interno del programa podría salir como un 400 o un 404 sin serlo.
- Javalin y Gson solo aparecen en RoomWebService. El dominio y los casos de uso son Java puro.
- Los casos de uso dependen de RoomRepository y no del mapa. Para guardar las salas en una base de datos bastaría con otra implementación.
- Javalin puede atender varias peticiones a la vez, por eso los métodos de InMemoryRoomRepository son synchronized.
- Los mensajes, los errores y los comentarios están en inglés, igual que los nombres del código.

## Verificación

### Pruebas automatizadas

RoomUseCasesTest prueba los casos de uso sin arrancar el servidor. Se ejecuta con el botón verde que aparece junto al nombre de la clase, o con mvn test.

| Prueba | Qué demuestra |
| --- | --- |
| createdRoomCanBeFoundById | Una sala creada se puede buscar por su id |
| roomsAreListedInCreationOrder | La lista contiene las salas creadas, en orden |
| listIsEmptyWhenThereAreNoRooms | Sin salas, la lista está vacía |
| roomWithoutNameIsRejectedAndNotSaved | Un nombre nulo, vacío o en blanco se rechaza y la sala no se guarda |
| unknownIdIsNotFound | Un id desconocido da el error previsto |

### Pruebas con curl

Con el servicio arrancado se ejecutaron las peticiones del apartado de ejemplos, con los estados y las respuestas que se muestran. Después de crear la sala, GET /rooms devuelve también la nueva. Las peticiones rechazadas no añaden ninguna sala.

## Flujo Git y GitHub

- master: versión final que funciona.
- develop: rama donde se trabaja. Solo se pasa a master cuando todo funciona.
- repetition-1, repetition-2, repetition-3: una rama por repetición, creada al terminarla, con el estado del código en ese momento.

Los commits de cada repetición empiezan por su número (por ejemplo, "Repetition 1: ...").

## Repeticiones de la kata

Cada repetición mantiene el dominio, las tres operaciones y la separación de responsabilidades.

- Repetición 1 (30/12/2026): servicio de salas con las rutas GET /rooms, GET /rooms/{id} y POST /rooms.
- Repetición 2 (31/12/2026): mismas rutas y misma estructura, con el código escrito de nuevo. La variación está en la validación del nombre: en la repetición 1 había un mensaje para el nombre nulo y otro para el nombre vacío, y en esta hay uno solo, "Room name is required".
- Repetición 3 (01/01/2027): mismas rutas. Se conservan el dominio, los casos de uso y el almacén de la repetición 2, y se vuelve a escribir la parte web con Javalin. La variación está en los datos de ejemplo, que ahora son lugares de Pokémon: Pallet Town y Cerulean City.

## Uso de IA

He usado Claude (Anthropic) como apoyo en esta repetición. Esto es lo que ha hecho la IA:

- Escribió la clase Main, las pruebas y este README.
- Me recomendó usar excepciones propias para distinguirlas con mayor facilidad.
- Revisó el código y lo probó con curl.
