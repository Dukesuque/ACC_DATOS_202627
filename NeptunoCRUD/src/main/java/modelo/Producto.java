package modelo;

import java.io.Serializable;
import java.math.BigDecimal;

public class Producto implements Serializable {
    private static final long serialVersionUID = 1L;
    private Integer id;
    private String producto;
    private Integer proveedorId;
    private Integer categoriaId;
    private String cantidadPorUnidad;
    private BigDecimal precioUnidad;
    private Integer unidadesExistencia;
    private Integer unidadesPedido;
    private Integer nivelNuevoPedido;
    private boolean suspendido;

    public Producto() {}

    public Producto(Integer id, String producto, Integer proveedorId, Integer categoriaId, String cantidadPorUnidad, BigDecimal precioUnidad, Integer unidadesExistencia, Integer unidadesPedido, Integer nivelNuevoPedido, boolean suspendido) {
        this.id = id;
        this.producto = producto;
        this.proveedorId = proveedorId;
        this.categoriaId = categoriaId;
        this.cantidadPorUnidad = cantidadPorUnidad;
        this.precioUnidad = precioUnidad;
        this.unidadesExistencia = unidadesExistencia;
        this.unidadesPedido = unidadesPedido;
        this.nivelNuevoPedido = nivelNuevoPedido;
        this.suspendido = suspendido;
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getProducto() { return producto; }
    public void setProducto(String producto) { this.producto = producto; }

    public Integer getProveedorId() { return proveedorId; }
    public void setProveedorId(Integer proveedorId) { this.proveedorId = proveedorId; }

    public Integer getCategoriaId() { return categoriaId; }
    public void setCategoriaId(Integer categoriaId) { this.categoriaId = categoriaId; }

    public String getCantidadPorUnidad() { return cantidadPorUnidad; }
    public void setCantidadPorUnidad(String cantidadPorUnidad) { this.cantidadPorUnidad = cantidadPorUnidad; }

    public BigDecimal getPrecioUnidad() { return precioUnidad; }
    public void setPrecioUnidad(BigDecimal precioUnidad) { this.precioUnidad = precioUnidad; }

    public Integer getUnidadesExistencia() { return unidadesExistencia; }
    public void setUnidadesExistencia(Integer unidadesExistencia) { this.unidadesExistencia = unidadesExistencia; }

    public Integer getUnidadesPedido() { return unidadesPedido; }
    public void setUnidadesPedido(Integer unidadesPedido) { this.unidadesPedido = unidadesPedido; }

    public Integer getNivelNuevoPedido() { return nivelNuevoPedido; }
    public void setNivelNuevoPedido(Integer nivelNuevoPedido) { this.nivelNuevoPedido = nivelNuevoPedido; }

    public boolean isSuspendido() { return suspendido; }
    public void setSuspendido(boolean suspendido) { this.suspendido = suspendido; }

    @Override
    public String toString() {
        return "Producto{" +
                "id=" + id +
                ", producto=" + producto +
                ", proveedorId=" + proveedorId +
                ", categoriaId=" + categoriaId +
                ", cantidadPorUnidad=" + cantidadPorUnidad +
                ", precioUnidad=" + precioUnidad +
                ", unidadesExistencia=" + unidadesExistencia +
                ", unidadesPedido=" + unidadesPedido +
                ", nivelNuevoPedido=" + nivelNuevoPedido +
                ", suspendido=" + suspendido + "}";
    }
}
