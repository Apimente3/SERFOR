package pe.gob.serfor.mcsniffs.entity.Dto.GuiaTransporteForestal;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class GuiaTransporteForestalEspecieDto {
    private Integer idGuiaTransporteForestalEspecie;
    private Integer idGuiaTransporteForestal;
    private Integer idEspecie;
    private Integer idUsuarioRegistro;
    private String nombreCientifico;
    private String nombreComun;
    private Double volumen;
    private Double valorEstadoNatural;
    private Double monto;
    private Double descuento;
    private Double montoFinal;
    private String codigoGuidGTF;
    private String categoria;
}
