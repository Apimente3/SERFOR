package pe.gob.serfor.mcsniffs.repository;

import pe.gob.serfor.mcsniffs.entity.Dto.Contrato.ContratoDto;
import pe.gob.serfor.mcsniffs.entity.Dto.PlanManejo.PlanManejoObtenerContrato;
import pe.gob.serfor.mcsniffs.entity.PlanGeneralManejoForestalEntity;
import pe.gob.serfor.mcsniffs.entity.PlanManejoContratoEntity;
import pe.gob.serfor.mcsniffs.entity.ResultClassEntity;

public interface PlanManejoContratoRepository {
    ResultClassEntity obtenerPlanManejoContrato(PlanManejoContratoEntity planManejoContratoEntity) throws Exception;
    ResultClassEntity obtenerPlanManejoAprobadoContrato(PlanManejoContratoEntity planManejoContratoEntity) throws Exception;
    ResultClassEntity validarNroPlanOperativo(PlanManejoObtenerContrato planManejoContratoEntity) throws Exception;
    ResultClassEntity RegistrarPlanManejoContrato(PlanManejoContratoEntity planManejoContratoEntity) throws Exception;
    ResultClassEntity actualizarPlanManejoAprobadoContrato(PlanManejoContratoEntity planManejoContratoEntity) throws Exception;
    ResultClassEntity registrarPlanManejoAprobadoContrato(PlanManejoContratoEntity planManejoContratoEntity) throws Exception;
    ResultClassEntity EliminarPlanManejoContrato(PlanManejoContratoEntity planManejoContratoEntity) throws Exception;
    ResultClassEntity listarPorFiltroPlanManejoContrato(ContratoDto request) throws Exception;
    ResultClassEntity obtenerContratoPlanManejoPorFiltro(PlanGeneralManejoForestalEntity planmanejo) throws Exception;

}
