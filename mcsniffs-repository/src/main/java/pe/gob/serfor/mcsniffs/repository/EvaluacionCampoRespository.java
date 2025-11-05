package pe.gob.serfor.mcsniffs.repository;

import java.util.List;

import pe.gob.serfor.mcsniffs.entity.ResultClassEntity;
import pe.gob.serfor.mcsniffs.entity.ResultEntity;
import pe.gob.serfor.mcsniffs.entity.EvalucionCampo.EvaluacionCampoEntity;
import pe.gob.serfor.mcsniffs.entity.EvalucionCampo.InfraccionEntity;
import pe.gob.serfor.mcsniffs.entity.EvalucionCampo.EvaluacionCampoArchivoEntity;
import pe.gob.serfor.mcsniffs.entity.EvalucionCampo.EvaluacionCampoDetalleEntity;
import pe.gob.serfor.mcsniffs.entity.EvalucionCampo.EvaluacionCampoEntidad;
import pe.gob.serfor.mcsniffs.entity.EvalucionCampo.EvaluacionCampoInfraccionEntity;
import pe.gob.serfor.mcsniffs.entity.EvalucionCampo.EvaluacionCampoNotificar;
import pe.gob.serfor.mcsniffs.entity.Dto.EvaluacionCampoInfraccion.EvaluacionCampoDto;
public interface EvaluacionCampoRespository {

    ResultClassEntity registroEvaluacionCampo( EvaluacionCampoEntity request);
    ResultClassEntity NotificacionEvaluacionCampo(EvaluacionCampoEntity p);
    ResultClassEntity obtenerEvaluacionCampo( EvaluacionCampoEntity request) ;
    ResultClassEntity obtenerEvaluacionOcular( EvaluacionCampoEntity request) ;
    ResultClassEntity registroEvaluacionCampoArchivo( EvaluacionCampoArchivoEntity request);
    ResultClassEntity eliminarEvaluacionCampoArchivo( EvaluacionCampoArchivoEntity request);
    ResultClassEntity obtenerEvaluacionCampoArchivo( EvaluacionCampoArchivoEntity request);
    ResultClassEntity listarEvaluacionCampo(EvaluacionCampoDto request)  ;
    ResultClassEntity listarPorSeccionEvaluacionCampoArchivo(EvaluacionCampoArchivoEntity p);
    ResultClassEntity listarEvaluacionCampoArchivoInspeccion(EvaluacionCampoArchivoEntity p);
    ResultClassEntity registroEvaluacionCampoEntidad(List<EvaluacionCampoEntidad>list);

    ResultClassEntity filtrarEvaluacion(EvaluacionCampoDto request)  ;

    ResultClassEntity obtenerEvaluacionCampoNotificar( EvaluacionCampoEntity request) ;

    ResultClassEntity eliminarEvaluacionCampoNotificar(EvaluacionCampoNotificar request) ;
}
