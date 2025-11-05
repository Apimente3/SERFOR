package pe.gob.serfor.mcsniffs.service.impl;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.Month;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import pe.gob.serfor.mcsniffs.entity.*;
import pe.gob.serfor.mcsniffs.entity.Dto.Aprovechamiento.EvaluacionResultadoAprovechamientoDto;
import pe.gob.serfor.mcsniffs.entity.Dto.Aprovechamiento.EvaluacionResultadoDetalleAprovechamientoDto;
import pe.gob.serfor.mcsniffs.entity.Dto.Aprovechamiento.EvaluacionResultadoInformeDto;
import pe.gob.serfor.mcsniffs.entity.Dto.PlanGeneralManejoForestal.PGMFEnvioCorreo;
import pe.gob.serfor.mcsniffs.entity.Parametro.EvaluacionResultadoCauDto;
import pe.gob.serfor.mcsniffs.entity.Parametro.EvaluacionResultadoDetalleDto;
import pe.gob.serfor.mcsniffs.entity.Parametro.EvaluacionResultadoInforme;
import pe.gob.serfor.mcsniffs.entity.Parametro.InformacionGeneralDto;
import pe.gob.serfor.mcsniffs.repository.EvaluacionResultadoCauRepository;
import pe.gob.serfor.mcsniffs.repository.EvaluacionResultadoRepository;
import pe.gob.serfor.mcsniffs.repository.TituloHabilitantePersonaRepository;
import pe.gob.serfor.mcsniffs.service.EmailService;
import pe.gob.serfor.mcsniffs.service.EvaluacionResultadoService;
import pe.gob.serfor.mcsniffs.service.InformacionGeneralService;
import pe.gob.serfor.mcsniffs.service.PlanManejoService;
import pe.gob.serfor.mcsniffs.service.util.DocUtil;
import java.nio.file.Files;
import java.nio.file.Paths;

@Service("EvaluacionResultadoService")
public class EvaluacionResultadoServiceImpl implements EvaluacionResultadoService {
	private static final Logger log = LogManager.getLogger(EvaluacionResultadoServiceImpl.class);
	@Autowired
	private EvaluacionResultadoRepository repository;

	@Autowired
	private EvaluacionResultadoCauRepository evaluacionResultadoCauRepository;

	@Autowired
	private InformacionGeneralService informacionGeneralService;

	@Autowired
	private EmailService emailService;

	@Autowired
	private PlanManejoService planManejoService;

	@Autowired
	private TituloHabilitantePersonaRepository tituloHabilitantePersonaRepository;

	/**
	 * @autor: Rafael Azaña [16/10-2021]
	 * @modificado:
	 * @descripción: {CRUD DEL RESULTADO DE LA EVALUACIÓN}
	 * @param:PotencialProduccionForestalDto
	 */

	@Override
	public ResultClassEntity<List<EvaluacionResultadoDetalleDto>> ListarEvaluacionResultado(Integer idPlanManejo,
			String codResultado, String subCodResultado) throws Exception {

		ResultClassEntity<List<EvaluacionResultadoDetalleDto>> result = new ResultClassEntity<>();

		List<EvaluacionResultadoDetalleDto> lista = repository.ListarEvaluacionResultado(idPlanManejo, codResultado,
				subCodResultado);

		EvaluacionResultadoCauDto d = new EvaluacionResultadoCauDto();

		if (lista != null && !lista.isEmpty()) {
			for (EvaluacionResultadoDetalleDto e : lista) {
				d = new EvaluacionResultadoCauDto();
				d.setIdEvaluacionResultado(e.getIdEvalResultado());
				e.setListaEvaluacionResultadoCauDtos(evaluacionResultadoCauRepository.ListarEvaluacionResultadoCau(d));
			}
		}

		result.setData(lista);
		result.setSuccess(true);
		result.setMessage("Lista Resultado de la Evaluación");

		return result;
	}

	@Override
	public ResultClassEntity RegistrarEvaluacionResultado(List<EvaluacionResultadoEntity> list) throws Exception {
		ResultClassEntity result = new ResultClassEntity();
		List<EvaluacionResultadoEntity> list_ = new ArrayList<>();
		try {
			for (EvaluacionResultadoEntity p : list) {
				EvaluacionResultadoEntity item = repository.registrarEvaluacionResultado(p);
				List<EvaluacionResultadoDetalleEntity> listDet = new ArrayList<>();
				for (EvaluacionResultadoDetalleEntity param : p.getListEvaluacionResultado()) {
					EvaluacionResultadoDetalleEntity itemDetalle = repository.registrarEvaluacionResultadoDetalle(param,
							item.getIdEvalResultado());
					listDet.add(itemDetalle);

					if(param.getCodResultado().equals("EPLMOBSG")){
						PGMFEnvioCorreo request = new PGMFEnvioCorreo();
						request.setIdPlanManejo(p.getIdPlanManejo());
						request.setTipoPlan(p.getCodResultado());
						request.setIdUsuario(p.getIdUsuario());
						planManejoService.actualizarPlanManejoEstado(request);
					}
				}

				if (p.getListaEvaluacionResultadoCauDto() != null && !p.getListaEvaluacionResultadoCauDto().isEmpty()) {
					for (EvaluacionResultadoCauDto e : p.getListaEvaluacionResultadoCauDto()) {
						e.setIdEvaluacionResultado(item.getIdEvalResultado());
						evaluacionResultadoCauRepository.registrarEvaluacionResultadoCau(e);
					}
				}

				item.setListEvaluacionResultado(listDet);
				list_.add(item);



			}
			result.setData(list_);
			result.setSuccess(true);
			result.setMessage("Se envió información del resultado de la evaluación.");
			return result;
		} catch (Exception e) {
			log.error("EvaluacionResultadoRepository - registrarEvaluacionResultado" + "Ocurrió un error :"
					+ e.getMessage());
			result.setSuccess(false);
			result.setMessage("Ocurrió un error.");
			return result;
		}
	}
	@Override
	public ResultClassEntity registrarReformulacionEvaluacionResultado(List<EvaluacionResultadoEntity> list) throws Exception {
		ResultClassEntity result = new ResultClassEntity();
		List<EvaluacionResultadoEntity> list_ = new ArrayList<>();
		try {
			for (EvaluacionResultadoEntity p : list) {
				EvaluacionResultadoEntity item = repository.registrarReformulacionEvaluacionResultado(p);
				List<EvaluacionResultadoDetalleEntity> listDet = new ArrayList<>();
				for (EvaluacionResultadoDetalleEntity param : p.getListEvaluacionResultado()) {
					EvaluacionResultadoDetalleEntity itemDetalle = repository.registrarEvaluacionResultadoDetalle(param,
							item.getIdEvalResultado());
					listDet.add(itemDetalle);
				}

				if (p.getListaEvaluacionResultadoCauDto() != null && !p.getListaEvaluacionResultadoCauDto().isEmpty()) {
					for (EvaluacionResultadoCauDto e : p.getListaEvaluacionResultadoCauDto()) {
						e.setIdEvaluacionResultado(item.getIdEvalResultado());
						evaluacionResultadoCauRepository.registrarEvaluacionResultadoCau(e);
					}
				}

				item.setListEvaluacionResultado(listDet);
				list_.add(item);
			}
			result.setData(list_);
			result.setSuccess(true);
			result.setMessage("Se envió información del resultado de la evaluación.");
			return result;
		} catch (Exception e) {
			log.error("EvaluacionResultadoRepository - registrarReformulacionEvaluacionResultado" + "Ocurrió un error :"
					+ e.getMessage());
			result.setSuccess(false);
			result.setMessage("Ocurrió un error.");
			return result;
		}
	}
	
	@Override
	public ResultClassEntity EliminarEvaluacionResultado(EvaluacionResultadoDetalleDto param) throws Exception {
		return repository.EliminarEvaluacionResultado(param);
	}

	@Override
	public ResultClassEntity registrarEvaluacionResultadoAprov(EvaluacionResultadoAprovechamientoDto request)
			throws Exception {
		ResultClassEntity result = new ResultClassEntity();
		try {

			ResultClassEntity resultadoEvaluacion = repository.obtenerIdEvaluacionResultado(request.getIdPlanManejo());
			
			if(resultadoEvaluacion.getCodigo() != null)
				request.setIdEvaluacionResultado(resultadoEvaluacion.getCodigo());
			EvaluacionResultadoAprovechamientoDto item = repository.registrarEvaluacionResultadoAprov(request);
			if(request.getDetalle().size() > 0){
				for (EvaluacionResultadoDetalleAprovechamientoDto param : request.getDetalle()) {
					param.setIdEvaluacionResultado(item.getIdEvaluacionResultado());
					repository.registrarEvaluacionResultadoDetalleAprov(param);
				}
			}
			result.setData(item);
			result.setSuccess(true);
			result.setMessage("Se registró correctamente.");
			return result;
		} catch (Exception e) {
			log.error("EvaluacionResultadoRepository - registrarEvaluacionResultadoAprov" + "Ocurrió un error :"
					+ e.getMessage());
			result.setSuccess(false);
			result.setMessage("Ocurrió un error.");
			return result;
		}
	}

	@Override
	public ResultClassEntity<List<EvaluacionResultadoDetalleAprovechamientoDto>> listarEvaluacionResultadoAprov(Integer idPlanManejo,
			String tipoDocumento) throws Exception {

		ResultClassEntity<List<EvaluacionResultadoDetalleAprovechamientoDto>> result = new ResultClassEntity<>();

		List<EvaluacionResultadoDetalleAprovechamientoDto> lista = repository.listarEvaluacionResultadoAprov(idPlanManejo, tipoDocumento);

		result.setData(lista);
		result.setSuccess(true);
		return result;
	}


	@Override
	public ResultClassEntity evaluacionesultadoNotificar(PlanManejoEntity param) throws Exception {

		EmailEntity emailModel = new EmailEntity();
		TituloHabilitantePersonaInput titular = new TituloHabilitantePersonaInput();
		titular.setIdPlanManejo(param.getIdPlanManejo());
		ResultClassEntity response = tituloHabilitantePersonaRepository.listarTituloHabilitantePersona(titular);
		List<TituloHabilitantePersona> lista = new ArrayList<>();
		if (response.getData() != null) {
			lista = (List<TituloHabilitantePersona>) response.getData();
		}
		String correo = "";
		String titularName = "";
		String nombre = "", paterno = "", materno = "";
		if (!lista.isEmpty()) {
			for (TituloHabilitantePersona persona : lista) {
				correo = persona.getEmail();
				if (persona.getTipoPersona().equals("TPERNATU")) {
					nombre = persona.getNombres() != null ? persona.getNombres() : "";
					paterno = persona.getApellidoPaterno() != null ? persona.getApellidoPaterno() : "";
					materno = persona.getApellidoMaterno() != null ? persona.getApellidoMaterno() : "";
					titularName = nombre + " " + paterno + " " + materno;
				} else {
					titularName = persona.getRazonSocial() != null ? persona.getRazonSocial() : "";
				}
			}
		}

		String bodyContent = "<html><head>"
				+ "<meta http-equiv=Content-Type content='text/html; charset=windows-1252'>"
				+ "<meta name=Generator content='Microsoft Word 15 (filtered)'>"
				+ "</head>"
				+ "<body lang=ES-PE style='word-wrap:break-word'>"
				+ "<div class=WordSection1>"
				+ "<p>Estimado <strong>" + titularName + "</strong> :</p>"
				+ "<br>"
				+ "<p>Se le envía datos de su resolución</p>"
				+ "<br><br><br>"
				+ "<p class=MsoNormal><b><i><span lang=ES>Atte. MCSniffs</span></i></b><i></i></p>"
				+ "</div></body></html>";

		EmailEntity body = new EmailEntity();

		EvaluacionResultadoInforme paramArchivo = new EvaluacionResultadoInforme();
		paramArchivo.setLugar(param.getLugar());
		paramArchivo.setNombre(param.getNombre());
		paramArchivo.setNroResolucion(param.getNroResolucion());
		paramArchivo.setNroInformeTecnico(param.getNroInformeTecnico());
		paramArchivo.setFechaResolucion(param.getFechaResolucion());
		ResultArchivoEntity responseArchivo = evaluacionPlantillaResolucion(paramArchivo);

		body.setAdjunto(
				Files.write(Paths.get("PlantillaResolucionResumen.docx"), responseArchivo.getArchivo()).toFile());

		body.setContent(bodyContent);
		String[] mails = new String[1];

		mails[0] = correo;
		body.setEmail(mails);
		body.setSubject("MC-SNIFFS RESOLUCIÓN");
		if (emailService.sendEmailWithFile(body) == true) {
			log.info("ResultadoPPController - sendEmailWithFile", "Email enviado");
		} else {
			log.error("ResultadoPPController - sendEmailWithFile", "Email no enviado");
		}

		ResultClassEntity r = new ResultClassEntity();
		r.setSuccess(true);
		r.setMessage("Se notificó correctamente");

		return r;

	}

	@Override
	public ResultArchivoEntity evaluacionPlantillaResolucion(EvaluacionResultadoInforme param) throws Exception {

		XWPFDocument doc = getDoc("PlantillaResolucionResumen.docx");

		LocalDate currentdate = LocalDate.now();

		int currentDay = currentdate.getDayOfMonth();
		Month currentMonth = currentdate.getMonth();
		int currentYear = currentdate.getYear();
		String nombre = currentMonth.getDisplayName(TextStyle.FULL, new Locale("es", "ES"));

		String lugarFecha = param.getLugar() + ", " + currentDay + " de " + nombre + " de " + currentYear;
		DocUtil.setearEvaluacionInforme(param.getNombre(), "txtNomb", doc);
		DocUtil.setearEvaluacionInforme(lugarFecha, "txtLugarFecha", doc);
		DocUtil.setearEvaluacionInforme(param.getNroResolucion() != null ? param.getNroResolucion() : "",
				"nroResolucion", doc);
		DocUtil.setearEvaluacionInforme(String.valueOf(currentYear), "nroAnio", doc);
		DocUtil.setearEvaluacionInforme(param.getFechaResolucion() != null ? param.getFechaResolucion() : "",
				"fechaResolucion", doc);
		DocUtil.setearEvaluacionInforme(param.getNroInformeTecnico() != null ? param.getNroInformeTecnico() : "",
				"nroInformeTecnico", doc);

		ByteArrayOutputStream b = new ByteArrayOutputStream();
		doc.write(b);
		doc.close();

		ResultArchivoEntity word = new ResultArchivoEntity();
		word.setNombeArchivo("PlantillaResolucionResumen.docx");
		word.setTipoDocumento("COMPILADO");
		word.setArchivo(b.toByteArray());
		return word;
	}

	@Override
	public ResultArchivoEntity evaluacionPlantillaInforme(EvaluacionResultadoInforme param) throws Exception {

		XWPFDocument doc = getDoc("PlantillaInformeEvaluacionPropuestas.docx");

		LocalDate currentdate = LocalDate.now();

		int currentDay = currentdate.getDayOfMonth();
		Month currentMonth = currentdate.getMonth();
		int currentYear = currentdate.getYear();
		String nombre = currentMonth.getDisplayName(TextStyle.FULL, new Locale("es", "ES"));

		String lugarFecha = param.getLugar() + ", " + currentDay + " de " + nombre + " de " + currentYear;
		DocUtil.setearEvaluacionInforme(param.getNombre(), "txtNomb", doc);
		DocUtil.setearEvaluacionInforme(lugarFecha, "txtLugarFecha", doc);

		ByteArrayOutputStream b = new ByteArrayOutputStream();
		doc.write(b);
		doc.close();

		ResultArchivoEntity word = new ResultArchivoEntity();
		word.setNombeArchivo("PlantillaInformeEvaluacionPropuestas.docx");
		word.setTipoDocumento("COMPILADO");
		word.setArchivo(b.toByteArray());
		return word;
	}

	@Override
	public ResultArchivoEntity plantillaInformeEvaluacionAprovechamiento(EvaluacionResultadoInformeDto param) throws Exception {

		XWPFDocument doc = getDoc("plantillaInformeEvaluacionAprovechamiento.docx");

		LocalDate currentdate = LocalDate.now();

		int currentDay = currentdate.getDayOfMonth();
		Month currentMonth = currentdate.getMonth();
		int currentYear = currentdate.getYear();
		String nombre = currentMonth.getDisplayName(TextStyle.FULL, new Locale("es", "ES"));

		String lugarFecha = param.getLugar() + ", " + currentDay + " de " + nombre + " de " + currentYear;
		DocUtil.setearEvaluacionInforme("'dirigido", "txtNombreDirigido", doc);
		DocUtil.setearEvaluacionInforme(param.getNombreElaborador(), "txtNombreElaborador", doc);
		DocUtil.setearEvaluacionInforme(param.getIdPlanManejo() != null ? ""+param.getIdPlanManejo() : "" , "txtIdPlanManejo", doc);
		DocUtil.setearEvaluacionInforme(param.getCodigoProceso() != null ? param.getCodigoProceso() : "", "txtCodigoProceso", doc);
		DocUtil.setearEvaluacionInforme(lugarFecha, "txtLugarFecha", doc);
		DocUtil.setearEvaluacionInforme(param.getNumeroInforme() != null ? param.getNumeroInforme() : "",
				"txtNumeroInforme", doc);
		DocUtil.setearEvaluacionInforme(String.valueOf(param.getFechaInforme()), "txtFechaInforme", doc);
		DocUtil.setearEvaluacionInforme(param.getAsunto() != null ? param.getAsunto() : "",
				"txtAsunto", doc);
		DocUtil.setearEvaluacionInforme(param.getDetalle() != null ? param.getDetalle() : "",
				"txtDetalle", doc);
		DocUtil.setearEvaluacionInforme(param.getDescripcion() != null ? param.getDescripcion() : "",
				"txtDescripcion", doc);
		DocUtil.setearEvaluacionInforme(String.valueOf(param.getFechaInicio()), "txtFechaInicio", doc);
		DocUtil.setearEvaluacionInforme(String.valueOf(param.getFechaFin()), "txtFechaFin", doc);
		ByteArrayOutputStream b = new ByteArrayOutputStream();
		doc.write(b);
		doc.close();

		ResultArchivoEntity word = new ResultArchivoEntity();
		word.setNombeArchivo("plantillaInformeEvaluacionAprovechamiento.docx");
		word.setTipoDocumento("COMPILADO");
		word.setArchivo(b.toByteArray());
		return word;
	}

	private XWPFDocument getDoc(String nameFile) throws NullPointerException, IOException {
		InputStream file = getClass().getClassLoader().getResourceAsStream(nameFile);
		return new XWPFDocument(file);
	}

}
