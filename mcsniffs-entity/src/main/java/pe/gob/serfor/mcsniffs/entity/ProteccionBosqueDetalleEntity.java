package pe.gob.serfor.mcsniffs.entity;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.util.List;

@Getter
@Setter
public class ProteccionBosqueDetalleEntity extends AuditoriaEntity implements Serializable {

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

    private List<ProteccionBosqueDetalleActividadEntity> listProteccionBosqueActividad;


}
