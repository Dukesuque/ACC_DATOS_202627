package models;

import java.io.Serializable;

public class Actor implements Serializable {

	private static final long serialVersionUID = 1L;

	private int id;
	private String nombre;
	private String apellidos;

	// constructor

	public Actor(int id, String nombre, String apellidos) {
		this.id = id;
		this.nombre = nombre;
		this.apellidos = apellidos;
	}

	// getter and setters

	public int getId() {
		return id;
	}

	public void setId(int id) {
		this.id = id;
	}

	public String getNombre() {
		return nombre;
	}

	public void setNombre(String nombre) {
		this.nombre = nombre;
	}

	public String getApellidos() {
		return apellidos;
	}

	public void setApellidos(String apellidos) {
		this.apellidos = apellidos;
	}

	// toString

	@Override
	public String toString() {
		return "ID: " + id + " | Nombre: " + nombre + " " + apellidos;
	}
}
