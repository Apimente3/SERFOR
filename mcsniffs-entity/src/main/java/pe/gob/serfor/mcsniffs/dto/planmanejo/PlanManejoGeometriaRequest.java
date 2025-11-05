package pe.gob.serfor.mcsniffs.dto.planmanejo;

import java.util.List;

import lombok.Data;
import pe.gob.serfor.mcsniffs.dto.espacial.GeometriaRequest;

@Data
public class PlanManejoGeometriaRequest {
    Integer idPlanManejoGeometria;
    Integer idPlanManejo;
    String tipoGeometria;
    String codigoGeometria;
    String codigoSeccion;
    String codigoSubSeccion;
    Integer idUsuario;
    List<DocumentoDetalleRequest> documentos;
	List<GeometriaRequest> geometrias;
}
