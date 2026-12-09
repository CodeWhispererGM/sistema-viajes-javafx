package sistemaviajes;

import java.math.BigDecimal;

public class transportista {
    private int id;
    private String nombre;
    private BigDecimal tarifaKm;

    public transportista() {
    }

    public transportista(int id, String nombre, BigDecimal tarifaKm) {
        this.id = id;
        this.nombre = nombre;
        this.tarifaKm = tarifaKm;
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

    public BigDecimal getTarifaKm() {
        return tarifaKm;
    }

    public void setTarifaKm(BigDecimal tarifaKm) {
        this.tarifaKm = tarifaKm;
    }

    @Override
    public String toString() {
        return nombre + " (L " + tarifaKm + "/km)";
    }
}