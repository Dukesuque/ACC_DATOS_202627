package modelo;

import java.math.BigDecimal;

public class Detalle {
    private Integer pedidoId;
    private Integer productoId;
    private BigDecimal precioUnidad;
    private Integer cantidad;
    private Double descuento;

    public Detalle() {}

    public Detalle(Integer pedidoId, Integer productoId, BigDecimal precioUnidad, Integer cantidad, Double descuento) {
        this.pedidoId = pedidoId;
        this.productoId = productoId;
        this.precioUnidad = precioUnidad;
        this.cantidad = cantidad;
        this.descuento = descuento;
    }

    public Integer getPedidoId() { return pedidoId; }
    public void setPedidoId(Integer pedidoId) { this.pedidoId = pedidoId; }

    public Integer getProductoId() { return productoId; }
    public void setProductoId(Integer productoId) { this.productoId = productoId; }

    public BigDecimal getPrecioUnidad() { return precioUnidad; }
    public void setPrecioUnidad(BigDecimal precioUnidad) { this.precioUnidad = precioUnidad; }

    public Integer getCantidad() { return cantidad; }
    public void setCantidad(Integer cantidad) { this.cantidad = cantidad; }

    public Double getDescuento() { return descuento; }
    public void setDescuento(Double descuento) { this.descuento = descuento; }

    @Override
    public String toString() {
        return "Detalle{" +
                "pedidoId=" + pedidoId +
                ", productoId=" + productoId +
                ", precioUnidad=" + precioUnidad +
                ", cantidad=" + cantidad +
                ", descuento=" + descuento + "}";
    }
}
