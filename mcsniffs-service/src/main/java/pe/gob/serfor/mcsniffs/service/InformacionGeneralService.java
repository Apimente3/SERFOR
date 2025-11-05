package pe.gob.serfor.mcsniffs.service;

import pe.gob.serfor.mcsniffs.entity.*;
import pe.gob.serfor.mcsniffs.entity.Dto.ProcesoPostulacion.ProcesoPostulacionDto;
import pe.gob.serfor.mcsniffs.entity.Parametro.InformacionGeneralDto;

import java.util.List;

public interface InformacionGeneralService {
	//ResultClassEntity RegistrarInformacionGeneral(InformacionGeneralEntity informacionGeneralEntity) throws Exception;

	//ResultClassEntity ActualizarInformacionGeneral(InformacionGeneralEntity informacionGeneralEntity) throws Exception;

	//ResultClassEntity EliminarInformacionGeneral(InformacionGeneralEntity informacionGeneralEntity) throws Exception;

	//ResultClassEntity<InformacionGeneralDto> obtener(Integer idPlanManejo) throws Exception;

	ResultClassEntity<InformacionGeneralDto> guardar(InformacionGeneralDto dto) throws Exception;

	ResultClassEntity<InformacionGeneralDto> registrarInformacionGeneralAreaBosqueProd(InformacionGeneralDto dto) throws Exception;

	ResultClassEntity<InformacionGeneralDto> registrarInformacionGeneralAreaUMF(InformacionGeneralDto dto) throws Exception;

	ResultClassEntity<InformacionGeneralDto> registrarInformacionGeneralDuracion(InformacionGeneralDto dto) throws Exception;

	ResultClassEntity<InformacionGeneralDto> registrarInformacionGeneralComplementario(InformacionGeneralDto dto) throws Exception;

	ResultClassEntity<InformacionGeneralDto> registrarInformacionGeneralDatosArbolesSuperficie(InformacionGeneralDto dto) throws Exception;

	//ResultEntity obtenerInformacionPlanOperativo(InformacionGeneralDEMAEntity request);

	//ResultClassEntity actualizarInfGeneralResumido(List<InfGeneralEntity> list) throws Exception;

	List<InfGeneralEntity> listarInfGeneralResumido(InfGeneralEntity param) throws Exception;

	//ResultClassEntity<List<PlanManejoAppEntity>> ListaPlanManejoPorContratoObtener(Integer idContrato,String tipoPlanManejo,String tipoCensoForestal) throws Exception;

	ResultClassEntity<List<PlanManejoAppEntity>> ListaPlanManejoPorContratoObtenerBody(InformacionGeneralContratoTH data) throws Exception;

	
	ResultClassEntity listarInformacionGeneral(InformacionGeneralDtoInput dto) throws Exception;

	//ResultClassEntity<InformacionGeneralDto> registrarInformacionGeneral(InformacionGeneralDto dto) throws Exception;

	//ResultClassEntity obtenerDatosPO(Integer idPlanManejo) throws Exception;

	//ResultClassEntity obtenerDatosPGMF(Integer idPlanManejo) throws Exception;

	//ResultClassEntity listarInformacionGeneralPGMF(InformacionGeneralDtoInput obj) throws Exception;
}
