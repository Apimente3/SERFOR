package pe.gob.serfor.mcsniffs.dto.integracion;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;


/*
    PlanManejo.T_MAD_INVENTARIOCENSOFORESTAL_DETALLE
    PlanManejo.T_MAC_INVENTARIOCENSO_FORESTAL
    PlanManejo.T_MVC_PLANMANEJO
    PlanManejo.T_MVC_PLANMANEJO_TITULOHABILITANTE
    TituloHabilitante.T_MVC_TITULOHABILITANTE
    PlanManejo.T_MVD_EVALUACION_RESULTADO
    PlanManejo.T_MVD_EVALUACION_RESULTADO_DETALLE
    PlanManejo.T_MVD_PLANMANEJO_GEOMETRIA
*/

@Getter
@Setter
public class EspecieResponse {
    private String idEspeciePlan;
    private int idPlanManejo;
    private String numeroTituloHabilitante;
    private String numeroPmf;
    private int zafra;
    private String parcelaCorta;
    private String productoTipo;
    private int idCientifico;
    private int idComun;
    private String nombreCientifico;
    private String nombreComun;
    private int volumen;
    private int movilizado;
    private int arboles;
    private int dmc;
    private int bdOrigen;
    private String tablaOrigen;
    private int idTablaOrigen;
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date fechaCarga;
    private String parentTablaOrigen;
    private int idParentTablaOrigen;
    private String estado;
    private int idContrato;

}
