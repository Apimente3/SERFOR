package pe.gob.serfor.mcsniffs.repository;

import java.util.List;

import javax.sql.DataSource;

import org.locationtech.jts.geom.Geometry;

import pe.gob.serfor.mcsniffs.dto.planmanejo.PlanManejoGeometriaAreaResponse;
import pe.gob.serfor.mcsniffs.dto.planmanejo.PlanManejoGeometriaRequest;
import pe.gob.serfor.mcsniffs.entity.DMLEntity;
import pe.gob.serfor.mcsniffs.entity.Evaluacion.EvaluacionDto;
import pe.gob.serfor.mcsniffs.entity.PlanManejoGeometriaEntity;
import pe.gob.serfor.mcsniffs.entity.ResultClassEntity;
import pe.gob.serfor.mcsniffs.entity.TipoBosqueEntity;
import pe.gob.serfor.mcsniffs.entity.Dto.PlanManejo.BloqueQuinquenalDto;
import pe.gob.serfor.mcsniffs.entity.Dto.PlanManejo.FrenteCortaDto;
import pe.gob.serfor.mcsniffs.entity.Dto.PlanManejo.ParcelaCortaDto;
import pe.gob.serfor.mcsniffs.entity.Dto.PlanManejo.PlanManejoGeometriaActualizarCatastroDto;
import pe.gob.serfor.mcsniffs.entity.Dto.PlanManejo.PlanManejoGeometriaParcelaCortaDto;
import pe.gob.serfor.mcsniffs.entity.Dto.TipoBosque.TipoBosqueDto;
import pe.gob.serfor.mcsniffs.entity.Parametro.ParcelaCorteDto;
import pe.gob.serfor.mcsniffs.entity.titulohabilitante.AreaEntity;

public interface PlanManejoGeometriaRepository {
    Integer registrarPlanManejoGeometria(PlanManejoGeometriaEntity item) throws Exception;
    Boolean eliminarPlanManejoGeometria(PlanManejoGeometriaEntity item) throws Exception;
    ResultClassEntity listarPlanManejoGeometria (PlanManejoGeometriaEntity item);
    ResultClassEntity validarExistenciaPlanManejoGeometria (PlanManejoGeometriaEntity item);
    List<PlanManejoGeometriaEntity> obtenerAreaGeometria (PlanManejoGeometriaEntity item);
    ResultClassEntity eliminarPlanManejoGeometriaArchivo(Integer idArchivo, Integer idUsuario);
    ResultClassEntity actualizarCatastroPlanManejoGeometria(PlanManejoGeometriaActualizarCatastroDto item) throws Exception;
    List<Geometry> buscarGeometrias(Integer idPlanManejo, String codigoSeccion, String codigoSubSeccion) throws Exception;

    List<BloqueQuinquenalDto> listarNodoPrincipal(Integer idPlanManejo, String codigoSeccion, String codigoSubSeccion, String codigoTipoGeometria) throws Exception;
    List<ParcelaCorteDto> listarParcelaCorta(Integer idPlanManejo, String codigoSeccion, String codigoSubSeccion, Integer idPlanManejoGeometria) throws Exception;
    List<TipoBosqueEntity> listarTipoBosque(Integer idPlanManejo, String codigoSeccion, String codigoSubSeccion, Integer idPlanManejoGeometria) throws Exception;
    List<TipoBosqueEntity> listarCatOrdenamiento(Integer idPlanManejo, String codigoSeccion, String codigoSubSeccion, Integer idPlanManejoGeometria, Integer idPlanManejoGeometriaBloque) throws Exception;
    
    List<PlanManejoGeometriaParcelaCortaDto> listarParcelaCortabyContrato(Integer idContrato,Integer idPlanManejo) throws Exception;
    Integer registrarPlanManejoGeometriaParcela(ParcelaCortaDto item) throws Exception;
    List<FrenteCortaDto> listarFrenteCorta(Integer idPlanManejo, Integer idPlanManejoGeometria) throws Exception;

    List<PlanManejoGeometriaParcelaCortaDto> listarParcelaPO(Integer idPlanManejoPO, String tipoGeometria) throws Exception;

    Boolean eliminarPlanManejoGeometriaParcela(ParcelaCortaDto item) throws Exception;

    List<PlanManejoGeometriaAreaResponse> listarGeometriaPorArea(Integer idPlanManejo, String tipoGeometria) throws Exception;
    
    boolean validarExistenciaTipoGeometria(Integer idPlanManejo, String tipoGeometria) throws Exception;;

}
