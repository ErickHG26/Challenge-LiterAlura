package com.alura.LiterAlura.principal;

import com.alura.LiterAlura.model.*;
import com.alura.LiterAlura.repository.AutorRepository;
import com.alura.LiterAlura.repository.LibroRepository;
import com.alura.LiterAlura.service.ConsumoAPI;
import com.alura.LiterAlura.service.ConvierteDatos;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.Scanner;

@Component
public class Principal implements CommandLineRunner {

    private static final String URL_BASE = "https://gutendex.com/books/?search=";
    private final Scanner teclado = new Scanner(System.in);
    private final ConsumoAPI consumoAPI = new ConsumoAPI();
    private final ConvierteDatos conversor = new ConvierteDatos();

    @Autowired
    private LibroRepository libroRepository;

    @Autowired
    private AutorRepository autorRepository;

    @Override
    public void run(String... args) throws Exception {
        muestraElMenu();
    }

    public void muestraElMenu() {
        var opcion = -1;
        while (opcion != 0) {
            var menu = """
                    
                    **************************************
                    Elija la opción a través de su número:
                    
                    1 - Buscar libro por título
                    2 - Listar libros registrados
                    3 - Listar autores registrados
                    4 - Listar autores vivos en un año
                    5 - Listar libros por idioma
                    6 - Top 10 libros más descargados
                    
                    
                    0 - Salir
                    **************************************
                    """;

            System.out.println(menu);
            opcion = teclado.nextInt();
            teclado.nextLine();

            switch (opcion) {
                case 1 -> buscarLibroPorTitulo();
                case 2 -> listarLibrosRegistrados();
                case 3 -> listarAutoresRegistrados();
                case 4 -> listarAutoresVivos();
                case 5 -> listarLibrosPorIdioma();
                case 6 -> top10MasDescargados();
                case 0 -> System.out.println("¡Hasta luego!");
                default -> System.out.println("Opción inválida");
            }
        }
    }

    private void buscarLibroPorTitulo() {
        System.out.println("Escribe el nombre del libro que deseas buscar:");
        var titulo = teclado.nextLine().trim();

        // Primero buscamos en BD para evitar duplicados
        Optional<Libro> libroEnBD = libroRepository.findByTituloContainsIgnoreCase(titulo);
        if (libroEnBD.isPresent()) {
            System.out.println("Libro ya registrado:");
            System.out.println(libroEnBD.get());
            return;
        }

        // Consumimos API
        var json = consumoAPI.obtenerDatos(URL_BASE + titulo.replace(" ", "+"));
        var datos = conversor.obtenerDatos(json, Datos.class);

        if (datos.resultados().isEmpty()) {
            System.out.println("Libro no encontrado en Gutendex.");
            return;
        }

        DatosLibro datosLibro = datos.resultados().get(0);
        Autor autor = null;

        if (!datosLibro.autores().isEmpty()) {
            DatosAutor datosAutor = datosLibro.autores().get(0);
            autor = autorRepository.findByNombreContainsIgnoreCase(datosAutor.nombre())
                    .orElseGet(() -> {
                        Autor nuevoAutor = new Autor(
                                datosAutor.nombre(),
                                datosAutor.nacimiento(),
                                datosAutor.fallecimiento()
                        );
                        return autorRepository.save(nuevoAutor);
                    });
        }

        Libro libro = new Libro(
                datosLibro.titulo(),
                datosLibro.idiomas().isEmpty() ? "Desconocido" : datosLibro.idiomas().get(0),
                datosLibro.descargas(),
                autor
        );

        libroRepository.save(libro);
        System.out.println("Libro guardado exitosamente:");
        System.out.println(libro);
    }

    private void listarLibrosRegistrados() {
        List<Libro> libros = libroRepository.findAll();
        if (libros.isEmpty()) {
            System.out.println("No hay libros registrados aún.");
        } else {
            libros.forEach(System.out::println);
        }
    }

    private void listarAutoresRegistrados() {
        List<Autor> autores = autorRepository.findAll();
        if (autores.isEmpty()) {
            System.out.println("No hay autores registrados.");
        } else {
            autores.forEach(System.out::println);
        }
    }

    private void listarAutoresVivos() {
        System.out.println("Escribe el año vivo del autor que desea buscar:");
        var year = teclado.nextInt();
        teclado.nextLine();

        List<Autor> autores = autorRepository.autoresVivosEnYear(year);
        if (autores.isEmpty()) {
            System.out.println("No hay autores vivos en el año " + year);
        } else {
            autores.forEach(System.out::println);
        }
    }

    private void listarLibrosPorIdioma() {
        System.out.println("Escribe el idioma (ej: en, es, fr, pt):");
        var idioma = teclado.nextLine().trim().toLowerCase();

        List<Libro> libros = libroRepository.findByIdioma(idioma);
        if (libros.isEmpty()) {
            System.out.println("No hay libros en el idioma '" + idioma + "'");
        } else {
            libros.forEach(System.out::println);
        }
    }

    private void top10MasDescargados() {
        List<Libro> top10 = libroRepository.findTop10ByOrderByNumeroDescargasDesc();
        if (top10.isEmpty()) {
            System.out.println("No hay libros registrados para mostrar top.");
        } else {
            System.out.println("Top 10 libros más descargados:");
            top10.forEach(l -> System.out.println(
                    l.getTitulo() + " - Descargas: " + l.getNumeroDescargas() +
                            " - Autor: " + (l.getAutor() != null ? l.getAutor().getNombre() : "Anónimo")
            ));
        }
    }
}
