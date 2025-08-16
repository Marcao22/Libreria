package com.example.demo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.web.bind.annotation.*;
import org.springframework.stereotype.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.client.RestTemplate;

import jakarta.persistence.*;
import java.util.*;

// 🚀 Clase principal
@SpringBootApplication
public class DemoApplication {
	public static void main(String[] args) {
		SpringApplication.run(DemoApplication.class, args);
	}
}

// 📌 Entidad Libro
@Entity
class Libro {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	private String titulo;
	private String autor;
	private String idioma;
	private Integer numeroDescargas;

	public Libro() {}

	public Libro(String titulo, String autor, String idioma, Integer numeroDescargas) {
		this.titulo = titulo;
		this.autor = autor;
		this.idioma = idioma;
		this.numeroDescargas = numeroDescargas;
	}

	public Long getId() { return id; }
	public String getTitulo() { return titulo; }
	public void setTitulo(String titulo) { this.titulo = titulo; }
	public String getAutor() { return autor; }
	public void setAutor(String autor) { this.autor = autor; }
	public String getIdioma() { return idioma; }
	public void setIdioma(String idioma) { this.idioma = idioma; }
	public Integer getNumeroDescargas() { return numeroDescargas; }
	public void setNumeroDescargas(Integer numeroDescargas) { this.numeroDescargas = numeroDescargas; }
}

// 📌 Repositorio
interface LibroRepository extends JpaRepository<Libro, Long> {
	List<Libro> findByIdioma(String idioma);
}

// 📌 Servicio
@Service
class LibroService {

	@Autowired
	private LibroRepository libroRepository;

	private final RestTemplate restTemplate = new RestTemplate();
	private static final String BASE_URL = "https://gutendex.com/books/?search=";

	public Libro buscarYGuardarLibroPorTitulo(String titulo) {
		String url = BASE_URL + titulo.replace(" ", "%20");

		Map response = restTemplate.getForObject(url, Map.class);

		if (response == null || ((List<?>) response.get("results")).isEmpty()) {
			throw new RuntimeException("No se encontraron libros con ese título.");
		}

		Map primerResultado = (Map) ((List<?>) response.get("results")).get(0);

		String tituloLibro = (String) primerResultado.get("title");

		List<Map<String, Object>> autores = (List<Map<String, Object>>) primerResultado.get("authors");
		String autor = autores.isEmpty() ? "Desconocido" : (String) autores.get(0).get("name");

		List<String> idiomas = (List<String>) primerResultado.get("languages");
		String idioma = idiomas.isEmpty() ? "N/A" : idiomas.get(0);

		Integer descargas = (Integer) primerResultado.get("download_count");

		Libro libro = new Libro(tituloLibro, autor, idioma, descargas);
		return libroRepository.save(libro);
	}

	public List<Libro> listarTodos() {
		return libroRepository.findAll();
	}

	public List<Libro> listarPorIdioma(String idioma) {
		return libroRepository.findByIdioma(idioma);
	}
}

// 📌 Controlador
@RestController
@RequestMapping("/libros")
class LibroController {

	@Autowired
	private LibroService libroService;

	@PostMapping("/buscar")
	public Libro buscarPorTitulo(@RequestParam String titulo) {
		return libroService.buscarYGuardarLibroPorTitulo(titulo);
	}

	@GetMapping
	public List<Libro> listarTodos() {
		return libroService.listarTodos();
	}

	@GetMapping("/idioma/{idioma}")
	public List<Libro> listarPorIdioma(@PathVariable String idioma) {
		return libroService.listarPorIdioma(idioma);
	}
}
