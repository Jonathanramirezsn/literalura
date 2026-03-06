package com.aluracursos.literalura.principal;

import com.aluracursos.literalura.model.Autor;
import com.aluracursos.literalura.model.Libro;
import com.aluracursos.literalura.repository.AutorRepository;
import com.aluracursos.literalura.repository.LibroRepository;
import com.aluracursos.literalura.service.ConsumoAPI;
import com.aluracursos.literalura.service.ConvierteDatos;
import com.aluracursos.literalura.service.Datos;
import com.aluracursos.literalura.service.DatosAutor;
import com.aluracursos.literalura.service.DatosRespuesta;

import java.util.List;
import java.util.Optional;
import java.util.Scanner;

public class Principal {

    private Scanner teclado = new Scanner(System.in);
    private ConsumoAPI consumoAPI = new ConsumoAPI();
    private ConvierteDatos conversor = new ConvierteDatos();

    private final String URL_BASE = "https://gutendex.com/books/?search=";

    private LibroRepository libroRepository;
    private AutorRepository autorRepository;

    public Principal(LibroRepository libroRepository, AutorRepository autorRepository) {
        this.libroRepository = libroRepository;
        this.autorRepository = autorRepository;
    }

    public void muestraElMenu() {
        var opcion = -1;

        while (opcion != 0) {
            var menu = """
                    
                    1 - Buscar libro por título
                    2 - Listar libros registrados
                    3 - Listar autores registrados
                    4 - Listar autores vivos en un determinado año
                    5 - Listar libros por idioma
                    
                    0 - Salir
                    """;

            System.out.println(menu);
            opcion = teclado.nextInt();
            teclado.nextLine();

            switch (opcion) {
                case 1:
                    buscarLibroPorTitulo();
                    break;
                case 2:
                    listarLibrosRegistrados();
                    break;
                case 3:
                    listarAutoresRegistrados();
                    break;
                case 4:
                    listarAutoresVivosPorAno();
                    break;
                case 5:
                    listarLibrosPorIdioma();
                    break;
                case 0:
                    System.out.println("Cerrando la aplicación...");
                    break;
                default:
                    System.out.println("Opción inválida");
            }
        }
    }

    private void buscarLibroPorTitulo() {
        System.out.println("Escribe el nombre del libro que deseas buscar:");
        var tituloLibro = teclado.nextLine();

        var json = consumoAPI.obtenerDatos(URL_BASE + tituloLibro.replace(" ", "%20"));
        DatosRespuesta datosRespuesta = conversor.obtenerDatos(json, DatosRespuesta.class);

        Optional<Datos> libroBuscado = datosRespuesta.resultados().stream().findFirst();

        if (libroBuscado.isPresent()) {
            Datos datosLibro = libroBuscado.get();

            DatosAutor datosAutor = datosLibro.autores().get(0);

            Autor autor = new Autor(
                    datosAutor.nombre(),
                    datosAutor.anoNacimiento(),
                    datosAutor.anoMuerte()
            );

            autorRepository.save(autor);

            Libro libro = new Libro(
                    datosLibro.titulo(),
                    datosLibro.idiomas().get(0),
                    datosLibro.numeroDescargas(),
                    autor
            );

            libroRepository.save(libro);

            System.out.println("Libro guardado:");
            System.out.println(libro);
        } else {
            System.out.println("Libro no encontrado");
        }
    }

    private void listarLibrosRegistrados() {
        List<Libro> libros = libroRepository.findAll();

        if (libros.isEmpty()) {
            System.out.println("No hay libros registrados.");
            return;
        }

        libros.forEach(libro -> System.out.println(libro));
    }

    private void listarAutoresRegistrados() {
        List<Autor> autores = autorRepository.findAll();
        autores.forEach(System.out::println);
    }

    private void listarAutoresVivosPorAno() {
        System.out.println("Escribe el año vivo de autor(es) que deseas buscar:");
        var ano = teclado.nextInt();
        teclado.nextLine();

        List<Autor> autores = autorRepository.findAll().stream()
                .filter(a -> a.getAnoNacimiento() != null && a.getAnoNacimiento() <= ano)
                .filter(a -> a.getAnoMuerte() == null || a.getAnoMuerte() >= ano)
                .toList();

        autores.forEach(System.out::println);
    }

    private void listarLibrosPorIdioma() {
        System.out.println("""
                Escribe el idioma para buscar los libros:
                es - español
                en - inglés
                fr - francés
                pt - portugués
                """);

        var idioma = teclado.nextLine();

        List<Libro> libros = libroRepository.findAll().stream()
                .filter(l -> l.getIdioma().equalsIgnoreCase(idioma))
                .toList();

        libros.forEach(System.out::println);
    }
}