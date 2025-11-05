package pe.gob.serfor.mcsniffs.entity;

import java.io.Serializable;

import lombok.Data;

@Data
public class EvaluacionAmbientalEntity extends AuditoriaEntity implements Serializable {
    private Integer idEvaluacionAmbiental;
    private Integer idEvalAprovechamiento;
    private Integer idEvalActividad;
    private Integer idPlanManejo;
    private String valorEvaluacion;
    private String descripcion;
    private String medidasMitigacion;
    private String adjunto;

    private String codTipoEvaluacionAmbiental;
    private String codTipoEvaluacionAmbientalDet;
    private String subCodTipoEvaluacionAmbiental;
    private String nombreAprovechamiento;
    private String nombreActividad;
    private String caracterizacionImpacto;
    private String medidasMonitoreo;

    private String medidaControl;
    private String auxiliar;
    private String responsableSecundario;
    private Boolean flagCargaFile;
}
