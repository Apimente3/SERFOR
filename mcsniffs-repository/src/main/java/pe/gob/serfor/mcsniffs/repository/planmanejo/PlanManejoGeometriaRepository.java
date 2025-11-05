package pe.gob.serfor.mcsniffs.repository.planmanejo;

import java.util.List;

import javax.sql.DataSource;

import pe.gob.serfor.mcsniffs.dto.planmanejo.GeometriaEspacialRequest;
import pe.gob.serfor.mcsniffs.entity.DMLEntity;
import pe.gob.serfor.mcsniffs.entity.TipoBosqueEntity;
import pe.gob.serfor.mcsniffs.entity.Dto.PlanManejo.OrdenamientoDto;
import pe.gob.serfor.mcsniffs.entity.Dto.PlanManejo.PlanManejoGeometriaParcelaCortaDto;
import pe.gob.serfor.mcsniffs.entity.espacial.GeometriaEntity;
import pe.gob.serfor.mcsniffs.entity.planmanejo.DocumentoDetalleEntity;
import pe.gob.serfor.mcsniffs.entity.planmanejo.PlanManejoGeometriaEntity;
import pe.gob.serfor.mcsniffs.entity.titulohabilitante.TituloHabilitanteAreaEntity;

public interface PlanManejoGeometriaRepository {
    DMLEntity registrarGeometria(DataSource ds, PlanManejoGeometriaEntity item, GeometriaEntity itemGeometria) throws Exception;
    DMLEntity registrarDocumentoDetalle(DataSource ds,PlanManejoGeometriaEntity item, DocumentoDetalleEntity itemDetalle) throws Exception;
    List<PlanManejoGeometriaEntity> listarGeometriaEspacial(DataSource ds, GeometriaEspacialRequest item) throws Exception;
    List<PlanManejoGeometriaParcelaCortaDto> listarParcelaCortabyContrato(DataSource ds,Integer idContrato, Integer idPlanManejo) throws Exception;
    List<TipoBosqueEntity> listarTipoBosque(DataSource ds, Integer idPlanManejo, String codigoSeccion, String codigoSubSeccion, Integer idPlanManejoGeometria) throws Exception;
    DMLEntity actualizarVertice(DataSource ds, GeometriaEntity item) throws Exception;
    GeometriaEntity encontrarVertice(DataSource ds, Integer id) throws Exception;
    List<GeometriaEntity> encontrarVerticesPor(DataSource ds, Integer idPlanManejo, String tipoGeometria) throws Exception;
    List<OrdenamientoDto> listarGeometriaPorIdyTipoGeometria(DataSource ds,Integer idPlanManejo,Integer idPlanManejoGeometria,String tipoGeometria) throws Exception;
    List<TituloHabilitanteAreaEntity> encontrarGeometriasTH(DataSource ds, Integer id) throws Exception;
    List<GeometriaEntity> encontrarVerticesPorPropiedad(DataSource ds, Integer idPlanManejo, String tipoGeometria, String clavePropiedad, String valoresPropiedad)
			throws Exception;
    List<PlanManejoGeometriaEntity> encontrarGeometrias(DataSource ds, GeometriaEspacialRequest item) throws Exception;
    List<PlanManejoGeometriaEntity> encontrarGeometriasOrdenamiento(DataSource ds, GeometriaEspacialRequest item) throws Exception;
    List<PlanManejoGeometriaEntity> encontrarGeometriasOrdenamientoPadre(DataSource ds, GeometriaEspacialRequest item) throws Exception;
    DMLEntity actualizarPropiedad(DataSource ds, GeometriaEntity item) throws Exception;
    DMLEntity guardarZonificacionUMF(DataSource ds, GeometriaEntity item) throws Exception;
    List<GeometriaEntity> encontrarZonificacionUMF(DataSource ds, GeometriaEspacialRequest item) throws Exception;
}
