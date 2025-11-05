package pe.gob.serfor.mcsniffs.dto.libroCTP;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class EstablecimientoResponse {
    Integer idEstablecimiento;
    Integer idEstablecimientoOrigen;
    String razonSocial;
    String direccion;
    String ubigeo;
    String idTipo;
    String ruc;
    Integer numero;
}
