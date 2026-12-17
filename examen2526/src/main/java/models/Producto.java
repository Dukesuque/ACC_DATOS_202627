package models;

import java.io.Serializable;
import java.math.BigDecimal;

public class Producto implements Serializable {

    private static final long serialVersionUID = 1L;

    private int id;
    private String nombre;
    private Integer idProveedor;
    private Integer idCategoria;
    private String cantidadPorUnidad;
    private BigDecimal precioUnidad;
    private Integer unidadesEnExistencia;
    private Integer unidadesEnPedido;
    private Integer nivelDeReposicion;
    private boolean descatalogado;

    public Producto() {
    }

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

    public Integer getIdProveedor() {
        return idProveedor;
    }

    public void setIdProveedor(Integer idProveedor) {
        this.idProveedor = idProveedor;
    }

    public Integer getIdCategoria() {
        return idCategoria;
    }

    public void setIdCategoria(Integer idCategoria) {
        this.idCategoria = idCategoria;
    }

    public String getCantidadPorUnidad() {
        return cantidadPorUnidad;
    }

    public void setCantidadPorUnidad(String cantidadPorUnidad) {
        this.cantidadPorUnidad = cantidadPorUnidad;
    }

    public BigDecimal getPrecioUnidad() {
        return precioUnidad;
    }

    public void setPrecioUnidad(BigDecimal precioUnidad) {
        this.precioUnidad = precioUnidad;
    }

    public Integer getUnidadesEnExistencia() {
        return unidadesEnExistencia;
    }

    public void setUnidadesEnExistencia(Integer unidadesEnExistencia) {
        this.unidadesEnExistencia = unidadesEnExistencia;
    }

    public Integer getUnidadesEnPedido() {
        return unidadesEnPedido;
    }

    public void setUnidadesEnPedido(Integer unidadesEnPedido) {
        this.unidadesEnPedido = unidadesEnPedido;
    }

    public Integer getNivelDeReposicion() {
        return nivelDeReposicion;
    }

    public void setNivelDeReposicion(Integer nivelDeReposicion) {
        this.nivelDeReposicion = nivelDeReposicion;
    }

    public boolean isDescatalogado() {
        return descatalogado;
    }

    public void setDescatalogado(boolean descatalogado) {
        this.descatalogado = descatalogado;
    }

    @Override
    public String toString() {
        return id + " | " + nombre + " | " + precioUnidad;
    }
}