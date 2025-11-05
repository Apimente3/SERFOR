package pe.gob.serfor.mcsniffs.service.titulohabilitante;

import java.util.List;

import pe.gob.serfor.mcsniffs.dto.planmanejo.PropiedadRequest;
import pe.gob.serfor.mcsniffs.dto.planmanejo.VerticeRequest;
import pe.gob.serfor.mcsniffs.dto.titulohabilitante.TituloHabilitanteAreaDTO;
import pe.gob.serfor.mcsniffs.entity.ResultClassEntity;
import pe.gob.serfor.mcsniffs.entity.Dto.Contrato.ContratoArchivoDto;

public interface TituloHabilitanteService {
	ResultClassEntity guardarGeometria(TituloHabilitanteAreaDTO dto,String token);

	ResultClassEntity<?> encontrarDetalleGeometrias(Integer id);

	ResultClassEntity<ContratoArchivoDto> listarGeometria(String idsContrato);

	ResultClassEntity<?> encontrarGeometrias(int[] ids, Boolean independiente);

	ResultClassEntity actualizarVertices(List<VerticeRequest> dtos);

	ResultClassEntity encontrarVerticesPor(Integer idPlanManejo, String tipoGeometria);

	ResultClassEntity encontrarVertice(Integer id);
	ResultClassEntity encontrarVerticesPorPlanManejo(Integer id, String tipoGeometria);

	ResultClassEntity<?> obtenerTHparaGeoforestal(int idPlanManejo);
	ResultClassEntity actualizarPropiedades(List<PropiedadRequest> dtos);
}
