package pe.gob.serfor.mcsniffs.repository;

import java.util.List;

import pe.gob.serfor.mcsniffs.entity.*;
import pe.gob.serfor.mcsniffs.entity.Dto.PlanManejo.PlanManejoDivAdminDto;
import pe.gob.serfor.mcsniffs.entity.Parametro.InformacionGeneralDto;

public interface InformacionGeneralRepository {
	//ResultClassEntity RegistrarInformacionGeneral(InformacionGeneralEntity informacionGeneralEntity) throws Exception;

	//ResultClassEntity ActualizarInformacionGeneral(InformacionGeneralEntity informacionGeneralEntity) throws Exception;

	//ResultClassEntity EliminarInformacionGeneral(InformacionGeneralEntity informacionGeneralEntity) throws Exception;

	//ResultClassEntity<InformacionGeneralDto> obtener(Integer idPlanManejo) throws Exception;

	ResultClassEntity<InformacionGeneralDto> guardar(InformacionGeneralDto dto) throws Exception;

	ResultClassEntity<InformacionGeneralDto> registrarInformacionGeneralAreaBosqueProd(InformacionGeneralDto dto) throws Exception;

	ResultClassEntity<InformacionGeneralDto> registrarInformacionGeneralAreaUMF(InformacionGeneralDto dto) throws Exception;

	ResultClassEntity<InformacionGeneralDto> registrarInformacionGeneralDatosArbolesSuperficie(InformacionGeneralDto dto) throws Exception;

	ResultClassEntity<InformacionGeneralDto> registrarInformacionGeneralDuracion(InformacionGeneralDto dto) throws Exception;

	ResultClassEntity<InformacionGeneralDto> registrarInformacionGeneralComplementario(InformacionGeneralDto dto) throws Exception;

	 ResultClassEntity actualizarInformacionGeneralDetalle(InformacionGeneralDetalle obj) throws Exception;

	//ResultEntity obtenerInformacionPlanOperativo(InformacionGeneralDEMAEntity request);

	//ResultClassEntity actualizarInfGeneralResumido(List<InfGeneralEntity> list) throws Exception;

	List<InfGeneralEntity>listarInfGeneralResumido(InfGeneralEntity param) throws Exception;

	//List<PlanManejoAppEntity> ListaPlanManejoPorContratoObtener(Integer idContrato,String tipoPlanManejo,String tipoCensoForestal) throws Exception;

	List<PlanManejoAppEntity> ListaPlanManejoPorContratoObtenerBody(InformacionGeneralContratoTH data) throws Exception;

	ResultClassEntity listarInformacionGeneral(InformacionGeneralDtoInput obj); 


	//ResultClassEntity<InformacionGeneralDto> registrarInformacionGeneral(InformacionGeneralDto dto) throws Exception;
	
	//ResultClassEntity obtenerDatosPO(Integer idPlanManejo);

	//ResultClassEntity obtenerDatosPGMF(Integer idPlanManejo);
	List<PlanManejoDivAdminDto> obtenerDatosPGMFDivAdmin(Integer idPlanManejo);

	//RegenteEntity obtenerRegente(Integer idPlanManejo);

}
