package pe.gob.serfor.mcsniffs.repository;

import java.util.List;

import pe.gob.serfor.mcsniffs.entity.ResultClassEntity;
import pe.gob.serfor.mcsniffs.entity.SolicitudOpinionEntity;
import pe.gob.serfor.mcsniffs.entity.Dto.SolicitudOpinion.SolicitudOpinionDto;

public interface SolicitudOpinionRepository {

    ResultClassEntity ListarSolicitudOpinion(SolicitudOpinionDto param);

    ResultClassEntity RegistrarSolicitudOpinion(SolicitudOpinionDto param);

    ResultClassEntity ActualizarSolicitudOpinion(SolicitudOpinionDto param);

    ResultClassEntity ActualizarSolicitudOpinionArchivo(SolicitudOpinionDto param);

    ResultClassEntity EliminarSolicitudOpinionArchivo(SolicitudOpinionDto param);

    ResultClassEntity ObtenerSolicitudOpinion(SolicitudOpinionDto param);

    /**
     * @autor: Rafael Azaña [28/10-2021]
     * @modificado:
     * @descripción: {CRUD DE LA SOLICITUD OPINION}
     * @param:SolicitudOpinionEntity
     */

    ResultClassEntity RegistrarSolicitudOpinionEvaluacion(List<SolicitudOpinionEntity> list) throws Exception;
    List<SolicitudOpinionEntity> ListarSolicitudOpinionEvaluacion(Integer idPlanManejo, String codSolicitud,String subCodSolicitud,String tipoDocumentoGestion,String numDocumentoGestion,String estadoSolicitud) throws Exception;
    ResultClassEntity EliminarSolicitudOpinionEvaluacion(SolicitudOpinionEntity solicitudOpinionEntity) throws Exception;
    ResultClassEntity eliminarSolicitudOpinion(SolicitudOpinionDto param);

    ResultClassEntity RegistrarSolicitudOpinionEvaluacionProcesoOferta(List<SolicitudOpinionEntity> list) throws Exception;
    List<SolicitudOpinionEntity> ListarSolicitudOpinionEvaluacionProcesoOferta(Integer idPlanManejo, String codSolicitud,String subCodSolicitud,String tipoDocumentoGestion,String numDocumentoGestion,String estadoSolicitud) throws Exception;

    ResultClassEntity RegistrarSolicitudOpinionProcesoOferta(List<SolicitudOpinionEntity> list) throws Exception;
    List<SolicitudOpinionEntity> ListarSolicitudOpinionProcesoOferta(Integer idPlanManejo, String codSolicitud,String subCodSolicitud,String tipoDocumentoGestion,String numDocumentoGestion,String estadoSolicitud) throws Exception;
    ResultClassEntity EliminarSolicitudOpinionProcesoOferta(SolicitudOpinionEntity solicitudOpinionEntity) throws Exception;

}
