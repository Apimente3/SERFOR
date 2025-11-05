package pe.gob.serfor.mcsniffs.dto.integracion;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

/*
    PlanManejo.T_MVC_INFORMACIONGENERAL
*/

@Getter
@Setter
public class RegenteResponse
{
    private int idInfGeneral;
    private int idPlanManejo;
    private String idPersonaIngForestal;
    private String apellidos;
    private String nombres;
    private String numeroLicencia;
    private String estado;
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date fechaRegistro;
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date fechaFin;
    private int idUsuarioRegistro;
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date datum;
    private int idUsuarioModificacion;
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date fechaModificacion;

}
