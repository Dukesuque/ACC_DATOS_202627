package models;

import java.io.Serializable;

public class Pelicula implements Serializable {

	private String titulo;
	private String anio;
	private String calidad;
	private String formato;

	// constructor

	public Pelicula(String titulo, String anio, String calidad, String formato) {
		this.titulo = titulo;
		this.anio = anio;
		this.calidad = calidad;
		this.formato = formato;
	}

	// getter and setters

	public String getTitulo() {
		return titulo;
	}

	public void setTitulo(String titulo) {
		this.titulo = titulo;
	}

	public String getAnio() {
		return anio;
	}

	public void setAnio(String anio) {
		this.anio = anio;
	}

	public String getCalidad() {
		return calidad;
	}

	public void setCalidad(String calidad) {
		this.calidad = calidad;
	}

	public String getFormato() {
		return formato;
	}

	public void setFormato(String formato) {
		this.formato = formato;
	}

	// toString

	@Override
	public String toString() {
		return "Titulo: " + titulo + "\n"
			 + "Año: " + anio + "\n"
			 + "Calidad: " + calidad + "\n"
			 + "Formato: " + formato + "\n";
	}
}
