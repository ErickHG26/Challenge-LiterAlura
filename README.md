# LiterAlura - Challenge ONE Alura + Oracle

Aplicación de consola en **Java + Spring Boot** especificamente utilice IntelliJ IDEA 2025.3.1 que consume la API de Gutendex (Proyecto Gutenberg) para buscar, registrar y consultar libros y autores. Guarda la información en una base de datos PostgreSQL y ofrece un menú interactivo con varias consultas.

Proyecto desarrollado como parte del **Challenge LiterAlura** de Alura Latam + Oracle Next Education.

## Características principales

- Búsqueda de libros por título (consume API Gutendex en tiempo real).
- Registro automático de libros y autores en PostgreSQL (evita duplicados).
- Listado de libros registrados.
- Listado de autores registrados.
- Autores vivos en un año específico.
- Libros por idioma (ej: es, en, fr, pt).
- Top 10 libros más descargados.
- Interfaz de consola simple y amigable.

## Tecnologías utilizadas

- **Java 17** (o superior)
- **Spring Boot 3.x / 4.x** (según tu versión)
- **Spring Data JPA** + **Hibernate**
- **PostgreSQL**
- **Jackson** para parseo de JSON
- **API Gutendex** (https://gutendex.com/)
- Maven

## Requisitos previos

1. Java 17+ instalado
2. Maven instalado
3. PostgreSQL instalado y corriendo (puedes usar Docker, pgAdmin, etc.)

ESTRUCTURA DEL PROYECTO

literalura/
├── src/
│   ├── main/
│   │   ├── java/com/alura/literalura/
│   │   │   ├── model/          → Entidades (Libro, Autor) y records para JSON
│   │   │   ├── repository/     → Interfaces JPA (LibroRepository, AutorRepository)
│   │   │   ├── service/        → ConsumoAPI y ConvierteDatos
│   │   │   ├── principal/      → Principal (menú y lógica principal)
│   │   │   └── LiterAluraApplication.java
│   │   └── resources/
│   │       └── application.properties
├── pom.xml
└── README.md

Saludos.
