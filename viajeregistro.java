package sistemaviajes;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class viajeregistro {
    private int id;
    private String horaRegistro;
    private String sucursal;
    private String transportista;
    private int cantidadColaboradores;
    private BigDecimal totalKm;
    private BigDecimal totalPagar;
    private String usuario;
    private String estado;
    private String motivoAnulacion;

    public viajeregistro(int id, String horaRegistro, String sucursal, String transportista,
                         int cantidadColaboradores, BigDecimal totalKm, BigDecimal totalPagar,
                         String usuario, String estado, String motivoAnulacion) {
        this.id = id;
        this.horaRegistro = horaRegistro;
        this.sucursal = sucursal;
        this.transportista = transportista;
        this.cantidadColaboradores = cantidadColaboradores;
        this.totalKm = totalKm != null ? totalKm.setScale(2, RoundingMode.HALF_UP) : BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        this.totalPagar = totalPagar != null ? totalPagar.setScale(2, RoundingMode.HALF_UP) : BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        this.usuario = usuario;
        this.estado = estado != null ? estado : "ACTIVO";
        this.motivoAnulacion = motivoAnulacion;
    }

    public int getId() { return id; }
    public String getHoraRegistro() { return horaRegistro; }
    public String getSucursal() { return sucursal; }
    public String getTransportista() { return transportista; }
    public int getCantidadColaboradores() { return cantidadColaboradores; }
    public BigDecimal getTotalKm() { return totalKm; }
    public BigDecimal getTotalPagar() { return totalPagar; }
    public String getUsuario() { return usuario; }
    public String getEstado() { return estado; }
    public String getMotivoAnulacion() { return motivoAnulacion; }

    public String getKmFormateado() {
        return totalKm.toPlainString() + " km";
    }

    public String getTotalFormateado() {
        return "L " + totalPagar.toPlainString();
    }
}