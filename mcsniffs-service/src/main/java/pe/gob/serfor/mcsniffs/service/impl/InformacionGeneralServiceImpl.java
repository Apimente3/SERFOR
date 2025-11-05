package pe.gob.serfor.mcsniffs.service.impl;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import pe.gob.serfor.mcsniffs.entity.*;
import pe.gob.serfor.mcsniffs.entity.Parametro.InformacionGeneralDto;
import pe.gob.serfor.mcsniffs.repository.InformacionGeneralDemaRepository;
import pe.gob.serfor.mcsniffs.repository.InformacionGeneralRepository;
import pe.gob.serfor.mcsniffs.repository.PlanManejoArchivoRepository;
import pe.gob.serfor.mcsniffs.service.InformacionGeneralService;

import java.util.List;

/**
 * @autor: Harry Coa [18-07-2021]
 * @modificado:
 * @descripción: {Clase de servicio relacionada a la entidad de la base de datos
 *               mcsniffs}
 *
 */
@Service("InformacionGeneralService")
public class InformacionGeneralServiceImpl implements InformacionGeneralService {
	private static final Logger log = LogManager.getLogger(InformacionGeneralServiceImpl.class);

	@Autowired
	private InformacionGeneralRepository infoGeneralRepo;

	@Autowired
	InformacionGeneralDemaRepository repository;

	@Autowired
	private PlanManejoArchivoRepository planManejoArchivoRepository;
	/*
	@Override
	public ResultClassEntity RegistrarInformacionGeneral(InformacionGeneralEntity informacionGeneralEntity)
			throws Exception {
		return infoGeneralRepo.RegistrarInformacionGeneral(informacionGeneralEntity);
	}*/
	/*
	@Override
	public ResultClassEntity ActualizarInformacionGeneral(InformacionGeneralEntity informacionGeneralEntity)
			throws Exception {
		return infoGeneralRepo.ActualizarInformacionGeneral(informacionGeneralEntity);
	}*/
	/*
	@Override
	public ResultClassEntity EliminarInformacionGeneral(InformacionGeneralEntity informacionGeneralEntity)
			throws Exception {
		return null;
	}*/
	/*
	@Override
	public ResultClassEntity<InformacionGeneralDto> obtener(Integer idPlanManejo) throws Exception {
		return infoGeneralRepo.obtener(idPlanManejo);
	}*/

	@Override
	public ResultClassEntity<InformacionGeneralDto> guardar(InformacionGeneralDto dto) throws Exception {
		return infoGeneralRepo.guardar(dto);
	}
	@Override
	public ResultClassEntity<InformacionGeneralDto> registrarInformacionGeneralAreaBosqueProd(InformacionGeneralDto dto) throws Exception {
		return infoGeneralRepo.registrarInformacionGeneralAreaBosqueProd(dto);
	}

	@Override
	public ResultClassEntity<InformacionGeneralDto> registrarInformacionGeneralAreaUMF(InformacionGeneralDto dto) throws Exception {
		return infoGeneralRepo.registrarInformacionGeneralAreaUMF(dto);
	}

	@Override
	public ResultClassEntity<InformacionGeneralDto> registrarInformacionGeneralDatosArbolesSuperficie(InformacionGeneralDto dto) throws Exception {
		return infoGeneralRepo.registrarInformacionGeneralDatosArbolesSuperficie(dto);
	}
	@Override
	public ResultClassEntity<InformacionGeneralDto> registrarInformacionGeneralDuracion(InformacionGeneralDto dto) throws Exception {
		return infoGeneralRepo.registrarInformacionGeneralDuracion(dto);
	}
	@Override
	public ResultClassEntity<InformacionGeneralDto> registrarInformacionGeneralComplementario(InformacionGeneralDto dto) throws Exception {
		return infoGeneralRepo.registrarInformacionGeneralComplementario(dto);
	}
	/*
	@Override
	public ResultEntity obtenerInformacionPlanOperativo(InformacionGeneralDEMAEntity request) {

		return infoGeneralRepo.obtenerInformacionPlanOperativo(request);
	}*/
	/*
	@Override
	public ResultClassEntity actualizarInfGeneralResumido(List<InfGeneralEntity> list) throws Exception {

		return infoGeneralRepo.actualizarInfGeneralResumido(list);
	}*/

	@Override
	public List<InfGeneralEntity> listarInfGeneralResumido(InfGeneralEntity param) throws Exception {
		return infoGeneralRepo.listarInfGeneralResumido(param);
	}
	/*
	@Override
	public ResultClassEntity<List<PlanManejoAppEntity>> ListaPlanManejoPorContratoObtener(Integer idContrato,String tipoPlanManejo,String tipoCensoForestal) throws Exception {
		ResultClassEntity<List<PlanManejoAppEntity>> result = new ResultClassEntity<>();
		result.setData(infoGeneralRepo.ListaPlanManejoPorContratoObtener(idContrato,tipoPlanManejo,tipoCensoForestal));
		result.setSuccess(true);
		result.setMessage("Lista de plan de manejo por contrato");
		return result;
	}*/

	@Override
	public ResultClassEntity<List<PlanManejoAppEntity>> ListaPlanManejoPorContratoObtenerBody(InformacionGeneralContratoTH data) throws Exception {
		ResultClassEntity<List<PlanManejoAppEntity>> result = new ResultClassEntity<>();
		result.setData(infoGeneralRepo.ListaPlanManejoPorContratoObtenerBody(data));
		result.setSuccess(true);
		result.setMessage("Lista de plan de manejo por contrato App-Movil");
		return result;
	}


	@Override
    public ResultClassEntity listarInformacionGeneral(InformacionGeneralDtoInput obj) throws Exception {
		ResultClassEntity result = null;
        result = infoGeneralRepo.listarInformacionGeneral(obj);

		if (result.getSuccess()) {
			List<InformacionGeneralDto> informacionGeneralDto = (List<InformacionGeneralDto>) result.getData();

			if (informacionGeneralDto!= null && !informacionGeneralDto.isEmpty()) {

				for (InformacionGeneralDto e : informacionGeneralDto) {

					List<InformacionGeneralDetalle> itemsDetalle = this.repository
							.listarInformacionGeneralDetallePMFI(e.getIdInformacionGeneral());
					e.setLstUmf(itemsDetalle);

					PlanManejoArchivoInput input = new PlanManejoArchivoInput();
					input.setIdPlanManejo(e.getIdPlanManejo());
					ResultClassEntity<PlanManejoArchivo> resultPlanManejoArchivo = planManejoArchivoRepository.listarPlanManejoArchivo(input);
					e.setListaArchivos((List<PlanManejoArchivo>)resultPlanManejoArchivo.getData());
    
				}
			}
			result.setData(informacionGeneralDto);
		}

		return  result;
    }
	/*
	@Override
    public ResultClassEntity listarInformacionGeneralPGMF(InformacionGeneralDtoInput obj) throws Exception {
		ResultClassEntity result = null;
		InformacionGeneralPgmfDTO dto = new InformacionGeneralPgmfDTO();

        result = infoGeneralRepo.listarInformacionGeneral(obj);

		//ResultClassEntity datosPGMF = infoGeneralRepo.obtenerDatosPGMF(obj.getIdPlanManejo());

		
		if (result.getSuccess()) {
			List<InformacionGeneralDto> informacionGeneralDto = (List<InformacionGeneralDto>) result.getData();

			if (informacionGeneralDto!= null && !informacionGeneralDto.isEmpty()) {
				for (InformacionGeneralDto e : informacionGeneralDto) {
					PlanManejoArchivoInput input = new PlanManejoArchivoInput();
					input.setIdPlanManejo(e.getIdPlanManejo());
					ResultClassEntity<PlanManejoArchivo> resultPlanManejoArchivo = planManejoArchivoRepository.listarPlanManejoArchivo(input);
					e.setListaArchivos((List<PlanManejoArchivo>)resultPlanManejoArchivo.getData());
    
				}
				dto.setLista(informacionGeneralDto);




			}
			
		}
		
		//dto.setDatosPGMF((PlanManejoGeometriaDatosDto) datosPGMF.getData());
		result.setData(dto);
		
		return  result;
    }*/
	/*
	@Override
	public ResultClassEntity<InformacionGeneralDto> registrarInformacionGeneral(InformacionGeneralDto dto) throws Exception {
		return infoGeneralRepo.registrarInformacionGeneral(dto);
	}*/
	/*
	@Override
    public ResultClassEntity obtenerDatosPO(Integer idPlanManejo) throws Exception {
		ResultClassEntity result = null;
        result = infoGeneralRepo.obtenerDatosPO(idPlanManejo);
		return  result;
    }*/

	/*
	@Override
    public ResultClassEntity obtenerDatosPGMF(Integer idPlanManejo) throws Exception {
		ResultClassEntity result = null;
        result = infoGeneralRepo.obtenerDatosPGMF(idPlanManejo);
		return  result;
    }*/
	


}
