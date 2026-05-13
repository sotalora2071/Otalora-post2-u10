# Productos Service — Mejoras con SonarQube (Post-Contenido 2 Unidad 10)

![CI](https://github.com/sotalora2071/Otalora-post2-u10/actions/workflows/ci.yml/badge.svg)

Continuación del **[Post-Contenido 1](https://github.com/sotalora2071/Otalora-post1-u10)**. Este laboratorio aplica las correcciones a los hallazgos identificados en el análisis inicial de SonarQube, re-ejecuta el análisis para verificar la mejora, y automatiza la integración continua con GitHub Actions.

## Objetivos cumplidos

- ✅ Corregir el **Bug crítico** (`orElse(null)` → `orElseThrow(...)`)
- ✅ Corregir **3+ Code Smells** (field injection, parámetros no usados, `equals("")`, complejidad ciclomática)
- ✅ Mejorar la **cobertura de pruebas** de 36.9% a **88.2%**
- ✅ Configurar **GitHub Actions** para ejecutar build + tests + JaCoCo en cada push

## Tecnologías

- Java 21
- Spring Boot 3.5.0 (Web, Data JPA, Lombok)
- H2 Database
- JUnit 5 + Mockito
- JaCoCo 0.8.12
- SonarQube Community (Docker)
- GitHub Actions

## Estructura del proyecto
src/
├── main/java/com/universidad/productosservice/
│   ├── ProductosServiceApplication.java
│   ├── domain/Producto.java
│   ├── repository/ProductoRepository.java
│   └── service/ProductoService.java        ← REFACTORIZADO
└── test/java/com/universidad/productosservice/
├── domain/ProductoTest.java            ← NUEVO (7 tests)
└── service/ProductoServiceTest.java    ← AMPLIADO (15 tests)
.github/workflows/ci.yml                     ← Pipeline CI
sonar-project.properties
pom.xml
docs/
├── sonar-dashboard-after.png
├── sonar-activity-comparison.png
└── sonar-issue-remaining.png

## Tabla comparativa: antes vs después

| Métrica | Post-1 (inicial) | Post-2 (final) | Mejora |
|---|---|---|---|
| **Bugs (Reliability)** | 1 — Rating **C** | **0** — Rating **A** | ✅ −1 bug |
| **Vulnerabilidades (Security)** | 0 — Rating A | 0 — Rating A | = |
| **Code Smells (Maintainability)** | 3 — Rating A | **1** — Rating **A** | ✅ −2 smells |
| **Security Hotspots** | 0 — Rating A | 0 — Rating A | = |
| **Cobertura (Coverage)** | 36.9% | **88.2%** | 🚀 **+51.3 puntos** |
| **Duplicaciones** | 0.0% | 0.0% | = |
| **Líneas de código** | 162 | 166 | +4 |
| **Pruebas unitarias** | 4 | **23** | 🚀 +19 tests |
| **Quality Gate (Overall)** | Passed | **Passed** | ✅ |

## Correcciones aplicadas

### 1. Bug crítico — `orElse(null)` → `orElseThrow(...)`

```java
// ANTES (Bug: retorna null, causa NullPointerException en quien llama)
public Producto buscar(Long id) {
    return repo.findById(id).orElse(null);
}

// DESPUÉS (corrección: lanza excepción descriptiva)
public Producto buscar(Long id) {
    return productoRepository.findById(id)
            .orElseThrow(() -> new NoSuchElementException("Producto no encontrado: " + id));
}
```

### 2. Inyección por constructor (en lugar de `@Autowired` en campo)

```java
// ANTES (Code Smell: dificulta pruebas y oculta dependencias)
@Autowired
private ProductoRepository repo;

// DESPUÉS (inyección por constructor — campo final, dependencias explícitas)
private final ProductoRepository productoRepository;

public ProductoService(ProductoRepository productoRepository) {
    this.productoRepository = productoRepository;
}
```

### 3. `isBlank()` en lugar de `equals("")`

```java
// ANTES (no cubre cadenas con solo espacios)
if (n == null || n.equals("")) { ... }

// DESPUÉS (cubre null, "", "   ")
if (nombre == null || nombre.isBlank()) { ... }
```

### 4. Eliminación de parámetros no utilizados

```java
// ANTES (6 parámetros, 3 sin usar)
public Producto procesarProducto(String n, Double p, Integer s,
                                 String cat, boolean activo, String proveedor) { ... }

// DESPUÉS (solo los parámetros realmente usados)
public Producto procesarProducto(String nombre, Double precio, Integer stock) { ... }
```

### 5. Extracción de método para reducir complejidad ciclomática

El método `procesarProducto()` se simplificó a orquestación, delegando las validaciones a un método privado `validarDatos()`, reduciendo la complejidad del método principal.

## Cobertura JaCoCo — 88.2%

Se agregaron **19 tests adicionales** al `ProductoServiceTest` y se creó `ProductoTest` para cubrir el método `getEstado()` de la entidad con sus 7 ramas:

| Clase de test | Cantidad | Cobertura |
|---|---|---|
| `ProductoServiceTest` (Mockito) | 15 tests | Servicio completo |
| `ProductoTest` (JUnit) | 7 tests | Entidad: 7 ramas de `getEstado()` |
| `ProductosServiceApplicationTests` | 1 test | Context loading |
| **Total** | **23 tests** | **88.2% del proyecto** |

## Pipeline CI con GitHub Actions

El workflow `.github/workflows/ci.yml` se ejecuta automáticamente en cada `push` y cada `pull_request` a `main`. Incluye:

- Checkout del código (con `fetch-depth: 0` para historial completo)
- Setup de JDK 21 (Temurin) con cache de Maven
- `./mvnw clean verify` (compilación + 23 tests + reporte JaCoCo)
- Subida del reporte JaCoCo como artefacto descargable

> **Nota sobre SonarQube en CI:** El análisis SonarQube **no se ejecuta** en el pipeline porque el servidor SonarQube corre localmente en Docker (`http://localhost:9000`) y no es accesible desde los runners de GitHub. Como indica el PDF del laboratorio en la nota del Paso 5, para integrar SonarQube en CI se recomienda usar **SonarQube Cloud (sonarcloud.io)**, gratuito para proyectos públicos. El análisis se ejecuta localmente con `./mvnw sonar:sonar -Dsonar.token=TU_TOKEN`.

## Cómo reproducir el análisis

### 1. Levantar SonarQube con Docker

```bash
docker run -d \
  --name sonarqube \
  -p 9000:9000 \
  -e SONAR_ES_BOOTSTRAP_CHECKS_DISABLE=true \
  sonarqube:community
```

### 2. Ejecutar build + tests + análisis

```bash
./mvnw clean verify sonar:sonar -Dsonar.token=TU_TOKEN
```

### 3. Ver dashboard

http://localhost:9000/dashboard?id=com.universidad%3Aproductos-service

## Capturas del dashboard

### Estado final (Overall Code) — Quality Gate Passed ✅
![Dashboard después](docs/sonar-dashboard-after.png)

### Historial de análisis — curva de mejora
![Activity Comparison](docs/sonar-activity-comparison.png)

La gráfica muestra cómo los issues subieron temporalmente (de 3 a 4 al introducir el código de tests), y luego cayeron drásticamente a **1 single issue** tras aplicar todas las correcciones en el código de producción.

### Único code smell remanente (sugerencia en tests)
![Issue Remaining](docs/sonar-issue-remaining.png)

El único hallazgo que queda está en `ProductoTest.java` (línea 17): SonarQube sugiere consolidar los 7 tests de `getEstado()` en un único test parametrizado con `@ParameterizedTest`. Es una mejora de estilo en el código de pruebas, no en el código de producción, y no afecta el rating Maintainability **A** del proyecto.

## Nota sobre el Quality Gate "New Code: Failed"

El dashboard muestra `Quality Gate Failed` en la pestaña **New Code** porque SonarQube detecta 1 issue en el código introducido recientemente. Esto es **el comportamiento esperado** del Quality Gate: bloquear código nuevo que no cumpla los estándares. En la pestaña **Overall Code** (estado global del proyecto), el Quality Gate **pasa correctamente** con 0 bugs, 0 vulnerabilidades, rating A en todos los ejes y cobertura 88.2%.

## Autor

Sebastian Otalora — Ingeniería de Sistemas — UDES 2026
