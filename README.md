# RecetaYa - Microservicio de Recetas

Microservicio responsable de la emisión y administración de recetas médicas.

## Funcionalidades

- CRUD de recetas y detalles.
- Validación de datos y cantidades.
- Consulta de recetas por estado.
- Publicación de solicitudes de reserva mediante Amazon SQS.
- Registro en Eureka.

## Estados

PENDIENTE_RESERVA → RESERVADA → DISPENSADA

## Endpoints

| Método | Ruta |
|---|---|
| GET, POST | /recetas |
| GET, PUT, DELETE | /recetas/{id} |
| GET | /recetas/estado/{estado} |
| PUT | /interno/recetas/{id}/estado |

El endpoint interno permite actualizar el estado de una receta desde los componentes autorizados de la arquitectura y no se enruta mediante el Gateway.

## Integración SQS

El paquete integration contiene SqsConfig y ReservaSqsPublisher.

Variables utilizadas por la aplicación:

- SQS_ENABLED
- AWS_REGION
- SQS_QUEUE_URL

La publicación SQS permanece desactivada en las pruebas locales actuales. La configuración en AWS fue implementada y probada.

## Configuración

- Puerto: 8082.
- Base de datos local: H2.
- Perfil docker: MySQL, base de datos recetasdb.

## Compilación

```bash
bash mvnw clean package
docker build -t recetaya-recetas:ev3 .
```

Verificacion AWS
Se comprobo la publicacion real de eventos en Amazon SQS y la
actualizacion de una receta mediante AWS Lambda.

Estados observados:
PENDIENTE_RESERVA -> RESERVADA -> DISPENSADA.
