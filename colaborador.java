package sistemaviajes;

import java.math.BigDecimal;

public class colaborador {
    private int id;
    private String nombre;
    private int sucursalId;
    private BigDecimal distanciaKm;

    public colaborador() {
    }

    public colaborador(int id, String nombre, int sucursalId, BigDecimal distanciaKm) {
        this.id = id;
        this.nombre = nombre;
        this.sucursalId = sucursalId;
        this.distanciaKm = distanciaKm;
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

    public int getSucursalId() {
        return sucursalId;
    }

    public void setSucursalId(int sucursalId) {
        this.sucursalId = sucursalId;
    }

    public BigDecimal getDistanciaKm() {
        return distanciaKm;
    }

    public void setDistanciaKm(BigDecimal distanciaKm) {
        this.distanciaKm = distanciaKm;
    }

    @Override
    public String toString() {
        return nombre + " (" + distanciaKm + " km)";
    }
}