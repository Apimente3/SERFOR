package pe.gob.serfor.mcsniffs.dto.integracion;

import lombok.Getter;
import lombok.Setter;

import java.util.Date;

@Getter
@Setter
public class FiltroGuias {

    private Integer idGuia;
    private Integer idPlanManejo;
    private Integer idEstablecimiento;
    private Date fechaInicio;
    private Date fechaFin;


}
