package pe.gob.serfor.mcsniffs.dto.integracion;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

/*
    PlanManejo.T_MVC_PLANMANEJO
    PlanManejo.T_MVD_EVALUACION_RESULTADO
    PlanManejo.T_MVD_EVALUACION_RESULTADO_DETALLE
*/
@Getter
@Setter
public class ResolucionResponse {

    private int idPlanManejoResolucion;
    private int idPlanManejo;
    private String documento;
    private String tipoDocumento;
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date fechaResolucion;
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date fechaInicio;
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date fechaFin;
    private String descripcion;
    private String estado;
    private int idUsuarioRegistro;
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date fechaRegistro;
    private String idUsuarioModificacion;
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date fechaModificacion;
}
