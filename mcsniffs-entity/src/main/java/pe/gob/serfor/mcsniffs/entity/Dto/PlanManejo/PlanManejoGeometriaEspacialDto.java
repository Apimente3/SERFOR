package pe.gob.serfor.mcsniffs.entity.Dto.PlanManejo;

import java.util.Map;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PlanManejoGeometriaEspacialDto {
    Integer idPlanManejoGeometria;
    Integer idPlanManejo;
    Integer idArchivo;
    Double superficie;
    String tipoGeometria;
    String codigoGeometria;
    String codigoSeccion;
    String codigoSubSeccion;
    String descripcion;
    String observacion;
    Boolean conforme;
    String detalle;
    String asunto;
    String acapite;
    String idsCatastro;
    Integer idPlanManejoGeometriaPadre;
    Integer idUsuario;
    String nombreCapa;
    String colorCapa;
    private Map<String, Object> geoJson;
}
