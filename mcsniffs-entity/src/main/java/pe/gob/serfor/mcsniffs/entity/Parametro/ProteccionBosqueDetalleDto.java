package pe.gob.serfor.mcsniffs.entity.Parametro;

import lombok.Getter;
import lombok.Setter;
import pe.gob.serfor.mcsniffs.entity.AuditoriaEntity;
import pe.gob.serfor.mcsniffs.entity.Dto.ProteccionBosque.ProteccionBosqueImpactoDto;
import pe.gob.serfor.mcsniffs.entity.ProteccionBosqueDetalleActividadEntity;

import java.io.Serializable;
import java.util.List;
@Getter
@Setter
public class ProteccionBosqueDetalleDto extends AuditoriaEntity implements Serializable {
    /*CABECERA*/
    private Integer idProBosque;
    private Integer idPlanManejo;
    private String codPlanGeneral;
    private String subCodPlanGeneral;
    private String descripcion;

    /*DETALLE*/
    private Integer idProBosqueDet;
    private String codPlanGeneralDet;
    private String subCodPlanGeneralDet;
    private String tipoMarcacion;
    private Boolean nuAccion;
    private String implementacion;
    private String factorAmbiental;
    private String impacto;
    private Boolean nuCenso;
    private Boolean nuDemarcacionLineal;
    private Boolean nuConstruccionCampamento;
    private Boolean nuConstruccionCamino;
    private Boolean nuTala;
    private Boolean nuArrastre;
    private Boolean nuOtra;
    private String descOtra;
    private Integer tipoPrograma;
    private String actividad;
    private String mitigacionAmbiental;
    private String impactoGestion;
    private Integer idProBosqueActividad;

    private List<ProteccionBosqueDetalleActividadEntity> listProteccionBosqueActividad;
    private List<ProteccionBosqueImpactoDto> listImpacto;
}
