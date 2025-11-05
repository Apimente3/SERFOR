package pe.gob.serfor.mcsniffs.entity.Parametro;

import java.io.Serializable;
import java.util.List;

import lombok.Data;
import lombok.Getter;
import lombok.Setter;
import pe.gob.serfor.mcsniffs.entity.ActividadSilviculturalDetalleEntity;
import pe.gob.serfor.mcsniffs.entity.AuditoriaEntity;
import lombok.Setter;

@Data
@Getter
@Setter
public class ActividadSilviculturalDto extends AuditoriaEntity implements Serializable {
    private Integer idPlanManejo;
    private Integer idActividadSilvicultural; 
    private String codigoTipo;
    private String actividad;
    private String monitoreo;
    private String anexo;
    private String descripcion;
    private String observacion;

    private String codActividad;

    private List<ActividadSilviculturalDetalleEntity> detalle;
    private List<ActividadSilviculturalDetalleDto> listaDetalle;
 
    
}
