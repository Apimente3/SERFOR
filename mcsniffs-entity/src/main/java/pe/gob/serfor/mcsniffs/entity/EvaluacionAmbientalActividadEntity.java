package pe.gob.serfor.mcsniffs.entity;

import java.io.Serializable;

import lombok.Data;

@Data
public class EvaluacionAmbientalActividadEntity extends AuditoriaEntity implements Serializable {
    private Integer idEvalActividad;
    private String subCodTipoActividad;
    private String codTipoActividad;
    private String tipoActividad;
    private String tipoNombreActividad;
    private String nombreActividad;

    private String medidasControl;
    private String medidasMonitoreo;
    private String frecuencia;
    private String acciones;
    private String responsable;
    private Integer idPlanManejo;
    private Boolean flagCargaFile;
    
}
