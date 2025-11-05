package pe.gob.serfor.mcsniffs.entity;

import java.io.Serializable;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

import lombok.Getter;
import lombok.Setter;
import pe.gob.serfor.mcsniffs.entity.Parametro.ProteccionBosqueDetalleDto;


@Getter
@Setter
public class ProteccionBosqueEntity extends AuditoriaEntity implements Serializable {
    private Integer idProBosque;
    private Integer idPlanManejo;
    private String codPlanGeneral;
    private String subCodPlanGeneral;
    private String descripcion;


    private List<ProteccionBosqueDetalleEntity> listProteccionBosque;

    private List<ProteccionBosqueDetalleDto> listProteccionAnalisis;

    private List<ProteccionBosqueDetalleEntity> listProteccionGestion;

}
