package pe.gob.serfor.mcsniffs.dto.guia;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class GuiaResponse {

    private Integer parentGuiaId;
    private Integer guiaId;
    private String localKey;
    private String titularRuc;
    private String titularNombre;
    private String emisorRuc;
    private String emisorNombre;
    private String fechaExpedicion;
    private String fechaVencimiento;
    private String numero;
    private String registroNumero;
    private String documentoTipo;
    private String destinatarioNombre;
    private String estado;
    private String estadoAccion;
    private String deQa;
    private String fecha_expedicion;
    private String nombreTitular;
    private String recursoNumero;
    private String resolucionNumero;

}

