package pe.gob.serfor.mcsniffs.dto.guia;

import lombok.Getter;
import lombok.Setter;

import java.util.Date;


@Getter
@Setter
public class GuiaRequest {

    private String ruc;
    private String gtf;
    private String registroNumero;
    private String fechaInicio;
    private String fechaFin;
    private String tipoGtf;
    private Integer idPlan;
    private Integer idEstablecimiento;

}


