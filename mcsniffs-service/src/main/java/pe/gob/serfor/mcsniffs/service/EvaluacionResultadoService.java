package pe.gob.serfor.mcsniffs.service;

import java.util.List;

import pe.gob.serfor.mcsniffs.entity.EvaluacionResultadoEntity;
import pe.gob.serfor.mcsniffs.entity.PlanManejoEntity;
import pe.gob.serfor.mcsniffs.entity.ResultArchivoEntity;
import pe.gob.serfor.mcsniffs.entity.ResultClassEntity;
import pe.gob.serfor.mcsniffs.entity.Dto.Aprovechamiento.EvaluacionResultadoAprovechamientoDto;
import pe.gob.serfor.mcsniffs.entity.Dto.Aprovechamiento.EvaluacionResultadoDetalleAprovechamientoDto;
import pe.gob.serfor.mcsniffs.entity.Dto.Aprovechamiento.EvaluacionResultadoInformeDto;
import pe.gob.serfor.mcsniffs.entity.Parametro.EvaluacionResultadoDetalleDto;
import pe.gob.serfor.mcsniffs.entity.Parametro.EvaluacionResultadoInforme;


public interface EvaluacionResultadoService {

    /**
     * @autor: Rafael Azaña [16/10-2021]
     * @modificado:
     * @descripción: {CRUD DEL RESULTADO DE LA EVALUACION}
     * @param:EvaluacionResultadoDetalleDto
     */

    ResultClassEntity<List<EvaluacionResultadoDetalleDto>> ListarEvaluacionResultado(Integer idPlanManejo, String codResultado ,String subCodResultado ) throws Exception;
    ResultClassEntity RegistrarEvaluacionResultado(List<EvaluacionResultadoEntity> list) throws Exception;
    ResultClassEntity registrarReformulacionEvaluacionResultado(List<EvaluacionResultadoEntity> list) throws Exception;
   
   
    ResultClassEntity EliminarEvaluacionResultado(EvaluacionResultadoDetalleDto evaluacionResultadoDetalleDto) throws Exception;
    ResultClassEntity evaluacionesultadoNotificar(PlanManejoEntity param) throws Exception;
    ResultArchivoEntity evaluacionPlantillaInforme(EvaluacionResultadoInforme param) throws Exception;
    ResultArchivoEntity evaluacionPlantillaResolucion(EvaluacionResultadoInforme param) throws Exception;

    ResultClassEntity registrarEvaluacionResultadoAprov(EvaluacionResultadoAprovechamientoDto request) throws Exception;
    ResultClassEntity<List<EvaluacionResultadoDetalleAprovechamientoDto>> listarEvaluacionResultadoAprov(Integer idPlanManejo, String tipoDocumento ) throws Exception;

    ResultArchivoEntity plantillaInformeEvaluacionAprovechamiento(EvaluacionResultadoInformeDto param) throws Exception;
}
