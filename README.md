# CatchUp Platform - Documentación Técnica

## 1. Estructura del Proyecto

El proyecto está organizado siguiendo una arquitectura hexagonal (puertos y adaptadores) con DDD (Domain-Driven Design):

```
src/main/java/com/example/demo/
├── news/
│   ├── application/                 # Capa de Aplicación
│   │   ├── commandservices/        # Servicios de comandos (CQRS)
│   │   └── queryservices/          # Servicios de consultas (CQRS)
│   ├── domain/                     # Capa de Dominio
│   │   ├── model/
│   │   │   ├── aggregate/         # Agregados y entidades
│   │   │   ├── commands/          # Comandos
│   │   │   ├── queries/           # Consultas
│   │   │   └── valueobjects/      # Value Objects
│   ├── infrastructure/             # Capa de Infraestructura
│   │   └── persistence/
│   │       └── jpa/              # Persistencia JPA
│   └── interfaces/                # Capa de Interface
│       ├── rest/                  # REST Controllers
│       └── transform/             # Transformadores DTO
├── shared/                        # Código Compartido
│   ├── application/
│   │   └── result/               # Result wrapper
│   └── infrastructure/
│       ├── config/               # Configuraciones
│       └── persistence/
│           └── jpa/
│               └── strategy/     # Estrategias de nombrado
└── DemoApplication.java          # Punto de entrada
```

## 2. Dependencias Utilizadas

### 2.1. Core Dependencies

```xml
<!-- Spring Boot Starter Data JPA -->
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-data-jpa</artifactId>
</dependency>

<!-- Spring Boot Starter Validation -->
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-validation</artifactId>
</dependency>

<!-- Spring Boot Starter Web -->
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-webmvc</artifactId>
</dependency>
```

**Propósito:**
- `spring-boot-starter-data-jpa`: Persistencia con JPA/Hibernate
- `spring-boot-starter-validation`: Validación de beans con Jakarta Validation
- `spring-boot-starter-webmvc`: API REST con Spring MVC

### 2.2. Documentación API

```xml
<!-- OpenAPI/Swagger -->
<dependency>
    <groupId>org.springdoc</groupId>
    <artifactId>springdoc-openapi-starter-webmvc-ui</artifactId>
    <version>3.0.3</version>
</dependency>
```

**Propósito:** Generación automática de documentación OpenAPI 3.0 con interfaz Swagger UI.

- **URL:** http://localhost:8080/swagger-ui.html
- **API Docs:** http://localhost:8080/v3/api-docs

### 2.3. Utilidades

```xml
<!-- Pluralize -->
<dependency>
    <groupId>io.github.encryptorcode</groupId>
    <artifactId>pluralize</artifactId>
    <version>1.0.0</version>
</dependency>

<!-- Lombok -->
<dependency>
    <groupId>org.projectlombok</groupId>
    <artifactId>lombok</artifactId>
    <optional>true</optional>
</dependency>

<!-- Spring Boot DevTools -->
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-devtools</artifactId>
    <scope>runtime</scope>
    <optional>true</optional>
</dependency>
```

**Propósito:**
- `pluralize`: Pluralización de nombres de tablas en estrategia de nombrado
- `lombok`: Reducción de código boilerplate (getters, setters, constructores)
- `spring-boot-devtools`: Recarga automática en desarrollo

### 2.4. Base de Datos

```xml
<!-- MySQL Connector -->
<dependency>
    <groupId>com.mysql</groupId>
    <artifactId>mysql-connector-j</artifactId>
    <scope>runtime</scope>
</dependency>
```

**Propósito:** Driver JDBC para conexión con MySQL

## 3. Configuraciones

### 3.1. Application Properties (application.properties)

```properties
# Spring Application Name
spring.application.name=CatchUp Platform

# Spring DataSource Configuration
spring.datasource.url=jdbc:mysql://localhost:3306/catch-up-os?useSSL=false&serverTimezone=UTC&createDatabaseIfNotExist=true
spring.datasource.username=root
spring.datasource.password=admin
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver

# Spring Data JPA Configuration
spring.jpa.show-sql=false
spring.jpa.hibernate.ddl-auto=update
spring.jpa.open-in-view=false
spring.jpa.hibernate.naming.physical-strategy=com.example.demo.shared.infrastructure.persistence.jpa.strategy.SnakeCasePhysicalNamingStrategy

# i18n Configuration
spring.messages.basename=messages
spring.messages.encoding=UTF-8
spring.messages.fallback-to-system-locale=false
spring.messages.use-code-as-default-message=false

# Default Locale
spring.web.locale=en
spring.web.locale-resolver=accept_header

# Swagger Configuration
springdoc.api-docs.enabled=true
springdoc.swagger-ui.enabled=true
springdoc.swagger-ui.path=/swagger-ui.html
springdoc.swagger-ui.operations-sorter=method
springdoc.swagger-ui.try-it-out-enabled=true
springdoc.swagger-ui.display-request-duration=true
```

### 3.2. Configuración de Internacionalización

**I18nConfig.java:**

```java
@Configuration
public class I18nConfig {
    @Bean
    public LocaleResolver localeResolver() {
        AcceptHeaderLocaleResolver resolver = new AcceptHeaderLocaleResolver();
        resolver.setDefaultLocale(Locale.ENGLISH);
        resolver.setSupportedLocales(List.of(
                Locale.ENGLISH,
                new Locale("es")
        ));
        return resolver;
    }
}
```

**MessageConfig.java:**

```java
@Configuration
public class MessageConfig {
    @Bean
    public MessageSource messageSource() {
        ReloadableResourceBundleMessageSource messageSource = new ReloadableResourceBundleMessageSource();
        messageSource.setBasename("classpath:messages");
        messageSource.setDefaultEncoding("UTF-8");
        messageSource.setDefaultLocale(Locale.ENGLISH);
        messageSource.setUseCodeAsDefaultMessage(false);
        messageSource.setFallbackToSystemLocale(false);
        return messageSource;
    }
}
```

**WebConfig.java:**

```java
@Configuration
public class WebConfig implements WebMvcConfigurer {
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        LocaleChangeInterceptor interceptor = new LocaleChangeInterceptor();
        interceptor.setParamName("lang");
        registry.addInterceptor(interceptor);
    }
}
```

### 3.3. Archivos de Mensajes

**messages.properties (default - inglés):**

```properties
# General
errors.found=Validation error found

# Favorite Source Errors
favorite.source.error.newsApiKey.notBlank=News API Key cannot be blank
favorite.source.error.newsApiKey.size=News API Key must not exceed 256 characters
favorite.source.error.newsApiKey.pattern=News API Key contains invalid characters
favorite.source.error.sourceId.notBlank=Source ID cannot be blank
favorite.source.error.sourceId.size=Source ID must not exceed 256 characters
favorite.source.error.sourceId.pattern=Source ID contains invalid characters
favorite.source.error.duplicate=This favorite source already exists
favorite.source.error.id.invalid=Invalid ID format
favorite.source.error.general=An unexpected error occurred
favorite.source.error.not.found=Favorite source not found

# Success Messages
favorite.source.created.success=Favorite source created successfully

# Validation Errors
validation.error.general=Validation error
validation.error.field=Field validation error
```

**messages_es.properties (español):**

```properties
# General
errors.found=Se encontraron errores de validación

# Favorite Source Errors
favorite.source.error.newsApiKey.notBlank=La clave de API de noticias no puede estar vacía
favorite.source.error.newsApiKey.size=La clave de API de noticias no debe exceder los 256 caracteres
favorite.source.error.newsApiKey.pattern=La clave de API de noticias contiene caracteres inválidos
favorite.source.error.sourceId.notBlank=El ID de la fuente no puede estar vacío
favorite.source.error.sourceId.size=El ID de la fuente no debe exceder los 256 caracteres
favorite.source.error.sourceId.pattern=El ID de la fuente contiene caracteres inválidos
favorite.source.error.duplicate=Esta fuente favorita ya existe
favorite.source.error.id.invalid=Formato de ID inválido
favorite.source.error.general=Ocurrió un error inesperado
favorite.source.error.not.found=Fuente favorita no encontrada

# Success Messages
favorite.source.created.success=Fuente favorita creada exitosamente

# Validation Errors
validation.error.general=Error de validación
validation.error.field=Error de validación de campo
```

### 3.4. OpenAPI/Swagger Configuration

**OpenApiConfig.java:**

```java
@Configuration
public class OpenApiConfig {
    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("CatchUp Platform API")
                        .version("1.0")
                        .description("API para gestionar fuentes de noticias favoritas")
                        .contact(new Contact()
                                .name("CatchUp Team")
                                .email("support@catchup.com"))
                        .license(new License()
                                .name("Apache 2.0")
                                .url("http://springdoc.org")));
    }
}
```

### 3.5. Estrategia de Nombrado para JPA

**SnakeCasePhysicalNamingStrategy.java:**

```java
public class SnakeCasePhysicalNamingStrategy implements PhysicalNamingStrategy {
    // Convierte nombres a snake_case y pluraliza nombres de tablas
    // Ejemplo: "favoriteSource" -> "favorite_sources"
}
```

## 4. Endpoints de la API

### 4.1. Crear Fuente Favorita

```
POST /api/v1/favorite-sources
Headers: Accept-Language: en|es
Body: {
    "newsApiKey": "string",
    "sourceId": "string"
}
```

### 4.2. Obtener por ID

```
GET /api/v1/favorite-sources/{id}
Headers: Accept-Language: en|es
```

### 4.3. Buscar por NewsApiKey y SourceId

```
GET /api/v1/favorite-sources/search?newsApiKey={key}&sourceId={id}
Headers: Accept-Language: en|es
```

### 4.4. Listar por NewsApiKey

```
GET /api/v1/favorite-sources/by-key?newsApiKey={key}
Headers: Accept-Language: en|es
```

## 5. Estructura de Datos

### 5.1. Value Objects

- **NewsApiKey:** API Key de noticias (validada con regex `^[A-Za-z0-9._:-]+$`)
- **SourceId:** ID de la fuente (validada con regex `^[A-Za-z0-9._:-]+$`)

### 5.2. Agregado

**FavoriteSource:** Entidad principal con campos:

- `id`: Long (autogenerado)
- `newsApiKey`: NewsApiKey
- `sourceId`: SourceId
- `createdAt`: Instant
- `updatedAt`: Instant

### 5.3. Restricciones

- **Único:** (newsApiKey, sourceId) - `uk_favorite_source_news_api_key_source_id`
- **Longitud máxima:** 256 caracteres para ambos campos

## 6. Respuestas de la API

### 6.1. Éxito (201 Created)

```json
{
    "message": "Favorite source created successfully",
    "data": {
        "id": 1,
        "newsApiKey": "abc123",
        "sourceId": "source123",
        "createdAt": "2024-01-01T00:00:00Z",
        "updatedAt": "2024-01-01T00:00:00Z"
    }
}
```

### 6.2. Error de Validación (400 Bad Request)

```json
{
    "message": "Validation error",
    "errors": [
        {
            "field": "newsApiKey",
            "message": "News API Key cannot be blank"
        }
    ]
}
```

### 6.3. Duplicado (409 Conflict)

```json
{
    "error": "favorite.source.error.duplicate",
    "message": "This favorite source already exists"
}
```

### 6.4. No Encontrado (404 Not Found)

```json
{
    "error": "favorite.source.error.not.found",
    "message": "Favorite source not found"
}
```

## 7. Características del Proyecto

### 7.1. Patrones y Principios

- **DDD (Domain-Driven Design):** Separación clara de capas
- **CQRS:** Separación de comandos y consultas
- **Arquitectura Hexagonal:** Puertos y adaptadores
- **Value Objects:** Encapsulamiento de validaciones
- **Aggregates:** Entidades raíz con consistencia transaccional

### 7.2. Características Técnicas

- **i18n:** Soporte multi-idioma (Español/Inglés)
- **OpenAPI 3.0:** Documentación interactiva
- **JPA/Hibernate:** Persistencia con estrategia de nombrado snake_case
- **Validación:** Validación en capa de dominio y web
- **Manejo de Errores:** Global Exception Handler con mensajes internacionalizados
- **Auditoría:** Campos `createdAt` y `updatedAt` automáticos

### 7.3. Base de Datos

- **MySQL:** Base de datos relacional
- **Tabla:** `favorite_sources` (pluralizado automáticamente)
- **Columnas:** `id`, `news_api_key`, `source_id`, `created_at`, `updated_at`

## 8. Pruebas y Ejemplos

### 8.1. Crear Fuente en Inglés

```bash
curl -X POST http://localhost:8080/api/v1/favorite-sources \
  -H "Accept-Language: en" \
  -H "Content-Type: application/json" \
  -d '{"newsApiKey":"test_key","sourceId":"test_source"}'
```

### 8.2. Crear Fuente en Español

```bash
curl -X POST http://localhost:8080/api/v1/favorite-sources \
  -H "Accept-Language: es" \
  -H "Content-Type: application/json" \
  -d '{"newsApiKey":"test_key","sourceId":"test_source"}'
```

### 8.3. Buscar Fuente

```bash
curl http://localhost:8080/api/v1/favorite-sources/search?newsApiKey=test_key&sourceId=test_source \
  -H "Accept-Language: en"
```

## 9. Tecnologías Utilizadas

- Java 26 (LTS)
- Spring Boot 4.1.0
- Spring Data JPA
- Spring Web MVC
- Spring Validation
- Hibernate (ORM)
- MySQL (Base de Datos)
- Lombok (Boilerplate reduction)
- OpenAPI 3.0 / Swagger (Documentación)
- Maven (Gestión de dependencias)

---

**Fecha de Documentación:** Junio 2026
**Versión:** 1.0.0
**Estado:** Estable