package pe.gob.serfor.mcsniffs.service.planmanejo;

import java.util.List;

import pe.gob.serfor.mcsniffs.entity.Evaluacion.EvaluacionDto;
import pe.gob.serfor.mcsniffs.entity.Evaluacion.ListarEvaluacionDto;
import pe.gob.serfor.mcsniffs.dto.planmanejo.GeometriaEspacialRequest;
import pe.gob.serfor.mcsniffs.dto.planmanejo.PlanManejoGeometriaAreaResponse;
import pe.gob.serfor.mcsniffs.dto.planmanejo.PlanManejoGeometriaRequest;
import pe.gob.serfor.mcsniffs.dto.planmanejo.PropiedadRequest;
import pe.gob.serfor.mcsniffs.dto.planmanejo.VerticeRequest;
import pe.gob.serfor.mcsniffs.entity.PlanManejoGeometriaEntity;
import pe.gob.serfor.mcsniffs.entity.ResultClassEntity;
import pe.gob.serfor.mcsniffs.entity.Dto.PlanManejo.PlanManejoGeometriaActualizarCatastroDto;
import pe.gob.serfor.mcsniffs.entity.Dto.PlanManejo.PlanManejoGeometriaTipoBosqueDto;

public interface PlanManejoGeometriaService {
    ResultClassEntity registrarPlanManejoGeometria( List<PlanManejoGeometriaEntity> items)  throws Exception ;
    ResultClassEntity eliminarPlanManejoGeometria( List<PlanManejoGeometriaEntity> items)  throws Exception ;
    ResultClassEntity listarPlanManejoGeometria (PlanManejoGeometriaEntity item);
    ResultClassEntity validarExistenciaPlanManejoGeometria(PlanManejoGeometriaEntity item);
    ResultClassEntity eliminarPlanManejoGeometriaArchivo (Integer idArchivo, Integer idUsuario);
    ResultClassEntity actualizarCatastroPlanManejoGeometria(PlanManejoGeometriaActualizarCatastroDto dto)  throws Exception ;
    ResultClassEntity listarTipoBosquePorBQoPC(PlanManejoGeometriaTipoBosqueDto dto)  throws Exception ;
    ResultClassEntity listarTipoBosquePorBQyPC(PlanManejoGeometriaTipoBosqueDto dto)  throws Exception ;
    ResultClassEntity listarTipoBosquePorBQParcelayCatOrden(PlanManejoGeometriaTipoBosqueDto dto)  throws Exception ;
    ResultClassEntity listarParcelaCortabyContrato(Integer idContrato, Integer idPlanManejo, Integer idPlanManejoPO)  throws Exception ;
    ResultClassEntity listarTipoBosqueByIdParcela(List<PlanManejoGeometriaEntity> items)  throws Exception ;
    ResultClassEntity listarFrenteCortaByIdParcela(List<PlanManejoGeometriaEntity> items)  throws Exception ;
    ResultClassEntity listarTipoBosquePorBQyCatOrden(PlanManejoGeometriaTipoBosqueDto dto)  throws Exception ;
    ResultClassEntity registrarPlanManejoGeometriaEspacial(PlanManejoGeometriaRequest dto);

    ResultClassEntity<List<PlanManejoGeometriaAreaResponse>> listarGeometriaPorArea(Integer idPlanManejo, String tipoGeometria) throws Exception;
    ResultClassEntity registrarGeometriaEspacial(List<PlanManejoGeometriaRequest> dto);
    ResultClassEntity listarGeometriaEspacial (GeometriaEspacialRequest item);
    ResultClassEntity actualizarVertices(List<VerticeRequest> dtos);
    ResultClassEntity encontrarVerticesPor(Integer idPlanManejo, String tipoGeometria);
    ResultClassEntity encontrarVertice(Integer id);
    ResultClassEntity encontrarGeometrias(GeometriaEspacialRequest item);

    ResultClassEntity intersectarGeometriaByIdParcela(List<PlanManejoGeometriaEntity> items)  throws Exception ;
    ResultClassEntity<?> encontrarGeometriasTH(Integer id, Boolean independiente);
    ResultClassEntity encontrarVerticesPorPropiedad(Integer idPlanManejo, String tipoGeometria, String clavePropiedad, String valoresPropiedad);
    ResultClassEntity actualizarPropiedades(List<PropiedadRequest> dtos);
    ResultClassEntity guardarZonificacionUMF(List<PropiedadRequest> dtos);
    ResultClassEntity encontrarZonificacionUMF(GeometriaEspacialRequest item);
}
