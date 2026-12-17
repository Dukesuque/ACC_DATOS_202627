package models;

import java.io.Serializable;

public class Pelicula implements Serializable {

	private static final long serialVersionUID = 1L;

	private int id;
	private String titulo;
	private String descripcion;
	private Integer anio;              // puede ser null
	private int idioma;
	private int duracionAlquiler;
	private double tarifaAlquiler;
	private Integer duracion;          // puede ser null
	private double costeReposicion;
	private String clasificacion;      // G, PG, PG-13, R, NC-17 (puede ser null)

	// constructor

	public Pelicula(int id, String titulo, String descripcion, Integer anio, int idioma,
			int duracionAlquiler, double tarifaAlquiler, Integer duracion,
			double costeReposicion, String clasificacion) {
		this.id = id;
		this.titulo = titulo;
		this.descripcion = descripcion;
		this.anio = anio;
		this.idioma = idioma;
		this.duracionAlquiler = duracionAlquiler;
		this.tarifaAlquiler = tarifaAlquiler;
		this.duracion = duracion;
		this.costeReposicion = costeReposicion;
		this.clasificacion = clasificacion;
	}

	// getter and setters

	public int getId() {
		return id;
	}

	public void setId(int id) {
		this.id = id;
	}

	public String getTitulo() {
		return titulo;
	}

	public void setTitulo(String titulo) {
		this.titulo = titulo;
	}

	public String getDescripcion() {
		return descripcion;
	}

	public void setDescripcion(String descripcion) {
		this.descripcion = descripcion;
	}

	public Integer getAnio() {
		return anio;
	}

	public void setAnio(Integer anio) {
		this.anio = anio;
	}

	public int getIdioma() {
		return idioma;
	}

	public void setIdioma(int idioma) {
		this.idioma = idioma;
	}

	public int getDuracionAlquiler() {
		return duracionAlquiler;
	}

	public void setDuracionAlquiler(int duracionAlquiler) {
		this.duracionAlquiler = duracionAlquiler;
	}

	public double getTarifaAlquiler() {
		return tarifaAlquiler;
	}

	public void setTarifaAlquiler(double tarifaAlquiler) {
		this.tarifaAlquiler = tarifaAlquiler;
	}

	public Integer getDuracion() {
		return duracion;
	}

	public void setDuracion(Integer duracion) {
		this.duracion = duracion;
	}

	public double getCosteReposicion() {
		return costeReposicion;
	}

	public void setCosteReposicion(double costeReposicion) {
		this.costeReposicion = costeReposicion;
	}

	public String getClasificacion() {
		return clasificacion;
	}

	public void setClasificacion(String clasificacion) {
		this.clasificacion = clasificacion;
	}

	// toString

	@Override
	public String toString() {
		return "ID: " + id + " | Titulo: " + titulo + " | Anio: " + anio;
	}
}
