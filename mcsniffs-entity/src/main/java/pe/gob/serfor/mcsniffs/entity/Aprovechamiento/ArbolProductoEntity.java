package pe.gob.serfor.mcsniffs.entity.Aprovechamiento;

import java.util.List;
import java.util.ArrayList;

import lombok.Data;
import pe.gob.serfor.mcsniffs.entity.AuditoriaEntity;
import pe.gob.serfor.mcsniffs.entity.planmanejo.PlanManejoEntity;

@Data
public class ArbolProductoEntity extends AuditoriaEntity {
    private Integer id;
    PlanManejoEntity planManejo;
    private String tipoProducto;
    private String codigoMetodoCarga;
    private Integer idArchivo;
    private String nombreArchivo;
    private String observacion;
    ArbolProductoDetalleEntity detalle;
    List<ArbolProductoDetalleEntity> detalles;

    public ArbolProductoEntity() {
        this.planManejo = new PlanManejoEntity();
        this.detalle = new ArbolProductoDetalleEntity();
        this.detalles = new ArrayList<>();
    }
}
