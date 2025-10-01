

# Diagrama Lógico de Base de Datos - Sistema Financiero con Microservicios


<div align="center">
<img src="./assets/diagram.png">
</div>

## Descripción General

Este diagrama representa la estructura lógica de bases de datos distribuidas en una arquitectura de microservicios para un sistema de gestión de productos financieros. El modelo está dividido en dos microservicios independientes que se comunican entre sí para proporcionar funcionalidad completa del sistema.

## Arquitectura de Microservicios

### Microservicio 1: Client Service
**Base de datos**: `client_service_db`
**Responsabilidad**: Gestión completa de información de clientes

### Microservicio 2: Financial Products Service
**Base de datos**: `financial_products_service_db`
**Responsabilidad**: Gestión de productos financieros y tipos de productos

## Entidades por Microservicio

### CLIENT SERVICE - Base de Datos `client_service_db`

#### Tabla: CLIENT

La tabla `CLIENT` almacena la información básica de los clientes y es la fuente de verdad para toda la información de clientes en el sistema.

**Campos:**
- `id` (BIGINT, PK): Identificador único interno del cliente
- `unique_code` (VARCHAR, UK): Código único del cliente (usado para comunicación entre microservicios)
- `first_name` (VARCHAR, NOT NULL): Nombre del cliente
- `last_name` (VARCHAR, NOT NULL): Apellido del cliente
- `document_type` (VARCHAR, ENUM): Tipo de documento de identidad
    - Valores posibles: CC (Cédula de Ciudadanía), CE (Cédula de Extranjería), PA (Pasaporte), TI (Tarjeta de Identidad)
- `document_number` (VARCHAR, UK): Número del documento de identidad (único en el sistema)
- `created_at` (DATETIME, NOT NULL): Fecha y hora de creación del registro
- `updated_at` (DATETIME): Fecha y hora de última actualización
- `active` (BOOLEAN, DEFAULT TRUE): Estado del cliente (activo/inactivo)

**APIs Expuestas:**
- `GET api/v1/clients/{encryptedCode}`: Obtener información del cliente

### FINANCIAL PRODUCTS SERVICE - Base de Datos `financial_products_service_db`

#### Tabla: TYPE_PRODUCT

La tabla `TYPE_PRODUCT` funciona como un catálogo maestro de tipos de productos financieros disponibles en el sistema.

**Campos:**
- `id` (BIGINT, PK): Identificador único del tipo de producto
- `unique_code` (VARCHAR, UK): Código único del tipo de producto
- `name` (VARCHAR, NOT NULL): Nombre del tipo de producto
- `description` (TEXT): Descripción detallada del tipo de producto
- `active` (BOOLEAN, DEFAULT TRUE): Estado del tipo de producto
- `created_at` (DATETIME, NOT NULL): Fecha y hora de creación
- `updated_at` (DATETIME): Fecha y hora de última actualización

#### Tabla: FINANCIAL_PRODUCT

La tabla `FINANCIAL_PRODUCT` representa los productos financieros específicos. No tiene relación directa por FK con CLIENT, sino que mantiene una referencia lógica a través del `client_unique_code`.

**Campos:**
- `id` (BIGINT, PK): Identificador único del producto financiero
- `client_unique_code` (VARCHAR): Referencia al código único del cliente (NO ES FK física)
- `unique_product_number` (VARCHAR, UK): Número único del producto
- `type_product_id` (BIGINT, FK): Referencia al tipo de producto (FK local)
- `name` (VARCHAR, NOT NULL): Nombre personalizado del producto
- `balance` (DECIMAL(15,2)): Balance actual del producto
- `currency` (VARCHAR, DEFAULT 'USD'): Moneda del producto
- `status` (VARCHAR, ENUM): Estado del producto
    - Valores posibles: ACTIVE, INACTIVE, SUSPENDED
- `opening_date` (DATE, NOT NULL): Fecha de apertura del producto
- `created_at` (DATETIME, NOT NULL): Fecha y hora de creación
- `updated_at` (DATETIME): Fecha y hora de última actualización

## Relaciones en Arquitectura de Microservicios

### Relación Distribuida: Client ↔ Financial Product

**Tipo**: Relación lógica distribuida (no física)
- **Comunicación**: A través de `client_unique_code`
- **Validación**: El Financial Products Service valida la existencia del cliente llamando al Client Service
- **Consistencia**: Eventual consistency entre microservicios
- **Patrón**: Database-per-service con comunicación vía APIs

### Relación Local: Type Product → Financial Product (1:N)

**Tipo**: Relación física dentro del mismo microservicio
- **Cardinalidad**: Un tipo de producto puede ser usado por múltiples productos financieros
- **Clave foránea**: `type_product_id` en `FINANCIAL_PRODUCT` referencia a `id` en `TYPE_PRODUCT`
- **Integridad**: Garantizada por la base de datos local

## Comunicación Entre Microservicios

### Flujos de Validación


1**Consulta de Información Completa**:
   ```
   API Gateway → Client Service (información del cliente)
   API Gateway → Financial Products Service (productos del cliente)
   Agregación en Backend for Frontend
   ```

## Consideraciones de Microservicios

### Independencia de Datos
- Cada microservicio tiene su propia base de datos
- No hay foreign keys físicas entre microservicios
- Cada servicio puede usar diferente tecnología de base de datos

### Disponibilidad y Tolerancia a Fallos
- Cada servicio puede fallar independientemente
- Implementación de Circuit Breaker para llamadas entre servicios

### Seguridad
- Autenticación OAuth2.0 en BFF, los microservicios no se exponen

## Ventajas de esta Arquitectura

### Escalabilidad
- Cada microservicio puede escalar independientemente
- Client Service puede ser optimizado para lectura
- Financial Products Service puede ser optimizado para transacciones

### Mantenibilidad
- Equipos independientes pueden trabajar en cada servicio
- Despliegues independientes
- Tecnologías diferentes por servicio si es necesario

### Resiliencia
- Fallo de un servicio no afecta completamente al sistema
- Degradación gradual de funcionalidad


## APIs y Contratos de Servicio

### Client Service APIs
```
GET    /api/v1/clients/{encryptedCode}
```

### Financial Products Service APIs
```
GET    /api/v1/financial-products/{clientUniqueCode}
POST    /api/v1/financial-products/
```

### BFF
```
GET    /api/v1/bff/clients/{clientCode}
```

## ARQUITECTURA DE MICROSERVICIOS

# Arquitectura Hexagonal - Estructura y Flujos de Datos

## Estructura Detallada por Capas

### 1. DOMAIN (Núcleo del Hexágono)

**Ubicación**: `domain/`

**Responsabilidades**:
- Contener la lógica de negocio pura
- Definir las reglas de dominio
- Ser independiente de tecnologías externas

#### 1.1 Model - Aggregates
**Ubicación**: `domain/model/aggregates/`

```java
// Agregados raíz que encapsulan la lógica de negocio principal
public class EntityAggregate {
    // Lógica de dominio pura
    // Invariantes del negocio
    // Métodos que implementan reglas de dominio
    // Sin dependencias externas
}
```

**Características**:
- **Agregado Raíz**: Entidad principal del contexto de dominio
- **Invariantes**: Mantiene la consistencia interna
- **Lógica de Negocio**: Métodos que implementan reglas específicas del dominio
- **Pureza**: Sin dependencias de frameworks o tecnologías externas

#### 1.2 Model - Value Objects
**Ubicación**: `domain/model/valueobjects/`

```java
// Objetos de valor inmutables
public enum DomainValueObject {
    VALUE_1("Description 1"),
    VALUE_2("Description 2");
    
    // Comportamiento específico del valor
    // Validaciones de dominio
}
```

**Características**:
- **Inmutabilidad**: Una vez creado, no cambia
- **Sin identidad**: Se compara por valor, no por referencia
- **Encapsulación**: Contiene lógica relacionada con conceptos de dominio

#### 1.3 Exceptions
**Ubicación**: `domain/exception/`

**Propósito**: Excepciones específicas del dominio que representan violaciones de reglas de negocio.

### 2. APPLICATION (Casos de Uso)

**Ubicación**: `application/`

**Responsabilidades**:
- Orquestar casos de uso
- Coordinar entre dominio e infraestructura
- Implementar lógica de aplicación (no de dominio)

#### 2.1 Port - In (Puertos de Entrada)
**Ubicación**: `application/port/in/`

```java
// Puerto de entrada que define el contrato del caso de uso
public interface EntityUseCase {
    EntityResponse executeOperation(EntityRequest request);
}
```

**Características**:
- **Contratos de entrada**: Definen qué puede hacer la aplicación
- **Driving Ports**: Son "conducidos" por actores externos
- **Interfaces**: Abstracciones que no dependen de tecnología
- **Casos de uso**: Representan intenciones del usuario/sistema

#### 2.2 Port - Out (Puertos de Salida)
**Ubicación**: `application/port/out/`

```java
// Puerto de salida para operaciones externas
public interface EntityRepository {
    Optional<Entity> findById(Long id);
    Entity save(Entity entity);
    void delete(Long id);
}

public interface ExternalServicePort {
    ExternalResponse callExternalService(ExternalRequest request);
}
```

**Características**:
- **Contratos de salida**: Definen qué necesita la aplicación del exterior
- **Driven Ports**: Son "conducidos" por la aplicación
- **Abstracciones**: No especifican tecnología de implementación
- **Múltiples tipos**: Persistencia, servicios externos, mensajería, etc.

### 3. SERVICE (Servicios de Aplicación)

**Ubicación**: `service/`

```java
// Implementa casos de uso y coordina el flujo
@Service
@Transactional
public class EntityService implements EntityUseCase {
    private final EntityRepository repository;
    private final ExternalServicePort externalService;
    
    public EntityResponse executeOperation(EntityRequest request) {
        // 1. Validar entrada
        // 2. Recuperar entidad del dominio
        // 3. Aplicar lógica de negocio
        // 4. Coordinar con servicios externos si necesario
        // 5. Persistir cambios
        // 6. Retornar respuesta
    }
}
```

**Características**:
- **Implementación de casos de uso**: Conecta puertos de entrada y salida
- **Orquestación**: Coordina el flujo entre capas
- **Transaccional**: Maneja transacciones y aspectos transversales
- **Sin lógica de dominio**: Solo coordinación y orquestación

### 4. INFRASTRUCTURE (Adaptadores)

**Ubicación**: `infrastructure/`

**Responsabilidades**:
- Implementar puertos con tecnologías específicas
- Manejar detalles técnicos
- Traducir entre el dominio y el mundo exterior

#### 4.1 Adapter - In - Web (Adaptadores de Entrada)

**Ubicación**: `infrastructure/adapter/in/web/`

##### 4.1.1 DTO (Data Transfer Objects)
```java
// Objetos para transferencia de datos HTTP
public class EntityDto {
    // Estructura específica para API
    // Validaciones de entrada (@Valid, @NotNull, etc.)
    // Formato específico del protocolo de comunicación
}
```

##### 4.1.2 Controllers
```java
// Adaptador que expone API REST
@RestController
@RequestMapping("/api/v1/entities")
public class EntityController {
    private final EntityUseCase entityUseCase;
    
    @PostMapping
    public ResponseEntity<EntityDto> createEntity(@Valid @RequestBody EntityDto dto) {
        // 1. Convierte DTO a request del caso de uso
        // 2. Ejecuta caso de uso
        // 3. Convierte response a DTO
        // 4. Retorna respuesta HTTP apropiada
    }
}
```

##### 4.1.3 Exception Handler
```java
// Maneja excepciones y las traduce a respuestas HTTP
@ControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(DomainException.class)
    public ResponseEntity<ErrorDto> handleDomainException(DomainException ex) {
        // Convierte excepciones de dominio en respuestas HTTP apropiadas
    }
}
```

#### 4.2 Adapter - Out - Persistence (Adaptadores de Salida)

**Ubicación**: `infrastructure/adapter/out/persistence/`

##### 4.2.1 Entity
```java
// Entidad para persistencia (JPA, MongoDB, etc.)
@Entity
@Table(name = "entities")
public class EntityJpaEntity {
    // Mapeo específico de la tecnología de persistencia
    // Anotaciones de la tecnología (@Id, @Column, etc.)
    // Estructura optimizada para almacenamiento
}
```

##### 4.2.2 Repository
```java
// Repositorio específico de la tecnología
@Repository
public interface EntityJpaRepository extends JpaRepository<EntityJpaEntity, Long> {
    Optional<EntityJpaEntity> findByUniqueCode(String uniqueCode);
    List<EntityJpaEntity> findByStatus(String status);
}
```

##### 4.2.3 Adapter
```java
// Adaptador que implementa el puerto de salida
@Component
public class EntityRepositoryAdapter implements EntityRepository {
    private final EntityJpaRepository jpaRepository;
    private final EntityMapper mapper;
    
    @Override
    public Optional<Entity> findById(Long id) {
        // 1. Llama al repositorio tecnológico
        // 2. Mapea de entidad de persistencia a dominio
        // 3. Retorna objeto de dominio
    }
}
```

##### 4.2.4 Mapper
```java
// Mapea entre entidades de dominio y persistencia
@Component
public class EntityMapper {
    public Entity toDomain(EntityJpaEntity entity) {
        // Conversión de persistencia a dominio
    }
    
    public EntityJpaEntity toJpaEntity(Entity domain) {
        // Conversión de dominio a persistencia
    }
}
```

## Flujos de Datos en la Arquitectura

### Flujo de Entrada (Request Flow)
```
External Actor → Adapter In → Application Service → Domain → Port Out → Adapter Out
     ↓              ↓              ↓                 ↓           ↓           ↓
HTTP Request → Controller → Use Case Impl → Aggregate → Repository → DB/External
   (DTO)        (DTO→Req)    (Orchestration)  (Business)   (Port)    (Tech)
```

### Flujo de Salida (Response Flow)
```
Adapter Out → Port Out → Domain → Application Service → Adapter In → External Actor
     ↓          ↓         ↓            ↓                    ↓             ↓
DB/External → Repository → Aggregate → Use Case Impl → Controller → HTTP Response
   (Tech)      (Port)     (Business)   (Orchestration)   (Req→DTO)     (DTO)
```

### Ejemplo Detallado: Operación CRUD Completa

#### 1. Crear Entidad (POST)
```
1. HTTP POST /api/v1/entities
   └── Body: EntityDto

2. EntityController.createEntity(EntityDto)
   ├── Valida DTO (@Valid)
   ├── Convierte DTO → CreateEntityRequest
   └── Llama entityUseCase.createEntity(request)

3. EntityService.createEntity(CreateEntityRequest)
   ├── Valida reglas de negocio
   ├── Crea Entity (dominio) con factory method
   ├── Aplica invariantes del agregado
   └── Llama repository.save(entity)

4. EntityRepositoryAdapter.save(Entity)
   ├── Convierte Entity → EntityJpaEntity
   ├── Llama jpaRepository.save(jpaEntity)
   └── Convierte EntityJpaEntity → Entity

5. Response: EntityDto con datos creados
```

#### 2. Consultar Entidad (GET)
```
1. HTTP GET /api/v1/entities/{id}

2. EntityController.getEntity(Long id)
   ├── Valida parámetros
   └── Llama entityUseCase.getEntity(id)

3. EntityService.getEntity(Long id)
   ├── Llama repository.findById(id)
   ├── Valida que existe
   ├── Aplica reglas de dominio si necesario
   └── Retorna GetEntityResponse

4. EntityRepositoryAdapter.findById(Long id)
   ├── Llama jpaRepository.findById(id)
   ├── Mapea EntityJpaEntity → Entity
   └── Retorna Optional<Entity>

5. Response: EntityDto con datos encontrados
```

### Flujo de Manejo de Errores

```
Domain Exception → Service Layer → Controller → Exception Handler → HTTP Error Response
     ↓                  ↓              ↓              ↓                    ↓
Business Rule     Catches &       Propagates    Translates to        4xx/5xx Status
Violation         Re-throws       Exception     HTTP Format          + Error DTO
```

### Flujo de Validación

```
1. DTO Validation (Adapter In)
   ├── @Valid annotations
   ├── Bean Validation
   └── Format/Structure validation

2. Business Validation (Domain)
   ├── Invariants in aggregates
   ├── Domain rules
   └── Cross-entity validations

3. Technical Validation (Adapter Out)
   ├── Database constraints
   ├── External service validation
   └── Infrastructure-specific checks
```

### Comunicación Entre Capas

#### Dependencias (Siempre hacia el centro)
```
Infrastructure → Application → Domain
     ↑               ↑           ↑
Implements      Orchestrates   Contains
Ports           Use Cases      Business Logic
```

#### Datos Flow (Transformaciones)
```
HTTP DTO ↔ Use Case Request/Response ↔ Domain Objects ↔ Persistence Entities
    ↑              ↑                      ↑                    ↑
Adapter In    Application Service     Domain Layer      Adapter Out
(External)    (Coordination)          (Business)        (Technical)
```

Esta estructura y estos flujos proporcionan una separación clara de responsabilidades, manteniendo el dominio protegido y permitiendo que cada capa evolucione independientemente según sus necesidades específicas.


## EJECUCIÓN

Primero abrimos terminal en la raíz del proyecto

empaquetamos todos los módulos:
1. mvn clean package -DskipTests

levantamos los contenedores:
2. docker compose up --build





