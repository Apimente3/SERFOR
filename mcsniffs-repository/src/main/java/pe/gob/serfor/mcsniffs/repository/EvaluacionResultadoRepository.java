package pe.gob.serfor.mcsniffs.repository;

import org.springframework.web.multipart.MultipartFile;

import pe.gob.serfor.mcsniffs.entity.EvaluacionResultadoDetalleEntity;
import pe.gob.serfor.mcsniffs.entity.EvaluacionResultadoEntity;
import pe.gob.serfor.mcsniffs.entity.Parametro.EvaluacionResultadoDetalleDto;
import pe.gob.serfor.mcsniffs.entity.PlanificacionBosque.PGMF.PotencialProdRecursoForestal.PotencialProduccionForestalDto;
import pe.gob.serfor.mcsniffs.entity.PlanificacionBosque.PGMF.PotencialProdRecursoForestal.PotencialProduccionForestalEntity;
import pe.gob.serfor.mcsniffs.entity.ResultClassEntity;
import pe.gob.serfor.mcsniffs.entity.Dto.Aprovechamiento.EvaluacionResultadoAprovechamientoDto;
import pe.gob.serfor.mcsniffs.entity.Dto.Aprovechamiento.EvaluacionResultadoDetalleAprovechamientoDto;

import java.util.List;

public interface EvaluacionResultadoRepository {


    /**
     * @autor: Rafael Azaña [27/10-2021]
     * @modificado:
     * @descripción: {CRUD DEL RESULTADO DE LA EVALUACION}
     * @param:EvaluacionResultadoDetalleDto
     */

    List<EvaluacionResultadoDetalleDto> ListarEvaluacionResultado(Integer idPlanManejo, String codResultado ,String subCodResultado ) throws Exception;
    EvaluacionResultadoEntity registrarEvaluacionResultado(EvaluacionResultadoEntity item) throws Exception;
    EvaluacionResultadoEntity registrarReformulacionEvaluacionResultado(EvaluacionResultadoEntity item) throws Exception;
    
    EvaluacionResultadoDetalleEntity registrarEvaluacionResultadoDetalle(EvaluacionResultadoDetalleEntity param,Integer idEvalResultado) throws Exception;
    ResultClassEntity EliminarEvaluacionResultado(EvaluacionResultadoDetalleDto evaluacionResultadoDetalleDto) throws Exception;

    EvaluacionResultadoAprovechamientoDto registrarEvaluacionResultadoAprov(EvaluacionResultadoAprovechamientoDto item) throws Exception;
    EvaluacionResultadoDetalleAprovechamientoDto registrarEvaluacionResultadoDetalleAprov(EvaluacionResultadoDetalleAprovechamientoDto param) throws Exception;
    List<EvaluacionResultadoDetalleAprovechamientoDto> listarEvaluacionResultadoAprov(Integer idPlanManejo, String tipoDocumento) throws Exception;
    ResultClassEntity obtenerIdEvaluacionResultado(Integer idPlanManejo) throws Exception;

}
