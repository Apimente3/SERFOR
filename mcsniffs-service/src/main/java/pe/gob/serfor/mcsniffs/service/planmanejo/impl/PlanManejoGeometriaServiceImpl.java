package pe.gob.serfor.mcsniffs.service.planmanejo.impl;

import java.io.ByteArrayOutputStream;
import java.util.*;
import java.util.stream.Collectors;

import org.apache.logging.log4j.LogManager;
import org.geotools.data.DataUtilities;
import org.geotools.feature.simple.SimpleFeatureBuilder;
import org.geotools.geojson.feature.FeatureJSON;
import org.geotools.geojson.geom.GeometryJSON;
import org.geotools.geometry.jts.Geometries;
import org.geotools.geometry.jts.WKTWriter2;
import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.Geometry;
import org.locationtech.jts.geom.GeometryFactory;
import org.locationtech.jts.geom.Point;
import org.opengis.feature.simple.SimpleFeature;
import org.opengis.feature.simple.SimpleFeatureType;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.TransactionStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.DefaultTransactionDefinition;

import com.fasterxml.jackson.databind.ObjectMapper;

import pe.gob.serfor.mcsniffs.dto.planmanejo.GeometriaEspacialRequest;
import pe.gob.serfor.mcsniffs.dto.planmanejo.PlanManejoGeometriaAreaResponse;
import pe.gob.serfor.mcsniffs.dto.planmanejo.PlanManejoGeometriaRequest;
import pe.gob.serfor.mcsniffs.dto.planmanejo.PlanManejoGeometriaResponse;
import pe.gob.serfor.mcsniffs.dto.planmanejo.PropiedadRequest;
import pe.gob.serfor.mcsniffs.dto.planmanejo.TituloHabilitanteArea2Response;
import pe.gob.serfor.mcsniffs.dto.planmanejo.VerticeRequest;
import pe.gob.serfor.mcsniffs.dto.planmanejo.VerticeResponse;
import pe.gob.serfor.mcsniffs.entity.BaseEntity;
import pe.gob.serfor.mcsniffs.entity.PlanManejoGeometriaEntity;
import pe.gob.serfor.mcsniffs.entity.ResultClassEntity;
import pe.gob.serfor.mcsniffs.entity.TipoBosqueEntity;
import pe.gob.serfor.mcsniffs.entity.Dto.MaestraExterna.DepartamentoDto;
import pe.gob.serfor.mcsniffs.entity.Dto.MaestraExterna.DistritoDto;
import pe.gob.serfor.mcsniffs.entity.Dto.MaestraExterna.ProvinciaDto;
import pe.gob.serfor.mcsniffs.entity.Dto.PlanManejo.BloqueQuinquenalDto;
import pe.gob.serfor.mcsniffs.entity.Dto.PlanManejo.FrenteCortaDto;
import pe.gob.serfor.mcsniffs.entity.Dto.PlanManejo.FrenteCortaResponse;
import pe.gob.serfor.mcsniffs.entity.Dto.PlanManejo.OrdenamientoDto;
import pe.gob.serfor.mcsniffs.entity.Dto.PlanManejo.OrdenamientoResponse;
import pe.gob.serfor.mcsniffs.entity.Dto.PlanManejo.PlanManejoGeometriaActualizarCatastroDto;
import pe.gob.serfor.mcsniffs.entity.Dto.PlanManejo.PlanManejoGeometriaDivisionAdmResponse;
import pe.gob.serfor.mcsniffs.entity.Dto.PlanManejo.PlanManejoGeometriaEspacialDto;
import pe.gob.serfor.mcsniffs.entity.Dto.PlanManejo.PlanManejoGeometriaParcelaCortaDto;
import pe.gob.serfor.mcsniffs.entity.Dto.PlanManejo.PlanManejoGeometriaParcelaCortaResponse;
import pe.gob.serfor.mcsniffs.entity.Dto.PlanManejo.PlanManejoGeometriaTipoBosqueDto;
import pe.gob.serfor.mcsniffs.entity.Dto.PlanManejo.TipoBosquesResponse;
import pe.gob.serfor.mcsniffs.entity.Parametro.ParcelaCorteDto;
import pe.gob.serfor.mcsniffs.entity.espacial.GeometriaEntity;
import pe.gob.serfor.mcsniffs.entity.planmanejo.DocumentoDetalleEntity;
import pe.gob.serfor.mcsniffs.entity.tipo.PropertyMap;
import pe.gob.serfor.mcsniffs.entity.titulohabilitante.TituloHabilitanteAreaEntity;
import pe.gob.serfor.mcsniffs.entity.util.spatial.Projector;
import pe.gob.serfor.mcsniffs.repository.PlanManejoGeometriaRepository;
import pe.gob.serfor.mcsniffs.service.impl.BaseService;
import pe.gob.serfor.mcsniffs.service.planmanejo.PlanManejoGeometriaService;

@Service("servicePlanManejoGeometria")
public class PlanManejoGeometriaServiceImpl extends BaseService implements PlanManejoGeometriaService {

	private static final org.apache.logging.log4j.Logger log = LogManager
			.getLogger(PlanManejoGeometriaServiceImpl.class);

	@Autowired
	private PlanManejoGeometriaRepository repository;

	@Autowired
	private pe.gob.serfor.mcsniffs.repository.planmanejo.PlanManejoGeometriaRepository repositorio;

	/**
	 * @autor: Abner Valdez [15-12-2021]
	 * @modificado:
	 * @descripción: {Registrar la geometria}
	 * @param:List<PlanManejoGeometriaEntity>
	 * @throws Exception
	 */
	@Override
	@Transactional(rollbackFor = Exception.class)
	public ResultClassEntity registrarPlanManejoGeometria(List<PlanManejoGeometriaEntity> items) throws Exception {
		ResultClassEntity result = new ResultClassEntity<>();
		try {
			for (PlanManejoGeometriaEntity item : items) {
				if (item.getGeometry_wkt() == null && item.getGeometriaJson() != null) {
					GeometryJSON geoJson = new GeometryJSON();
					Geometry geometria = geoJson.read(item.getGeometriaJson());
					// geometria.setSRID(item.getSrid());
					WKTWriter2 writer = new WKTWriter2();
					item.setGeometry_wkt(writer.write(geometria));
				}
				repository.registrarPlanManejoGeometria(item);
			}
			result.setMessage("Se registraron correctamente.");
			result.setSuccess(true);
			return result;

		} catch (Exception e) {
			result.setSuccess(false);
			result.setMessage("Ocurrió un error");
			return result;
		}
	}

	/**
	 * @autor: Abner Valdez [15-12-2021]
	 * @modificado:
	 * @descripción: {Eliminar Plan Manejo geometria}
	 * @param:List<PlanManejoGeometriaEntity>
	 * @throws Exception
	 */
	@Override
	@Transactional(rollbackFor = Exception.class)
	public ResultClassEntity eliminarPlanManejoGeometria(List<PlanManejoGeometriaEntity> items) throws Exception {
		ResultClassEntity result = new ResultClassEntity<>();
		try {
			for (PlanManejoGeometriaEntity item : items) {
				repository.eliminarPlanManejoGeometria(item);
			}
			result.setMessage("Se eliminaron correctamente.");
			result.setSuccess(true);
			return result;

		} catch (Exception e) {
			result.setSuccess(false);
			result.setMessage("Ocurrió un error");
			return result;
		}
	}

	/**
	 * @autor: Abner Valdez [15-12-2021]
	 * @modificado:
	 * @descripción: {Lista las geometrias activas}
	 * @param:PlanManejoGeometriaEntity
	 */
	@Override
	public ResultClassEntity listarPlanManejoGeometria(PlanManejoGeometriaEntity item) {
		return repository.listarPlanManejoGeometria(item);
	}

	@Override
	public ResultClassEntity validarExistenciaPlanManejoGeometria(PlanManejoGeometriaEntity item) {
		return repository.validarExistenciaPlanManejoGeometria(item);
	}

	/**
	 * @autor: Abner Valdez [17-12-2021]
	 * @modificado:
	 * @descripción: {Eliminar PlanManejoGeometria archivo y/o capa}
	 * @param:idArchivo, idUsuario
	 */
	@Override
	public ResultClassEntity eliminarPlanManejoGeometriaArchivo(Integer idArchivo, Integer idUsuario) {
		return repository.eliminarPlanManejoGeometriaArchivo(idArchivo, idUsuario);
	}

	/**
	 * @autor: Abner Valdez [15-12-2021]
	 * @modificado:
	 * @descripción: {Registrar la geometria}
	 * @param:List<PlanManejoGeometriaEntity>
	 * @throws Exception
	 */
	@Override
	@Transactional(rollbackFor = Exception.class)
	public ResultClassEntity actualizarCatastroPlanManejoGeometria(PlanManejoGeometriaActualizarCatastroDto dto)
			throws Exception {
		return repository.actualizarCatastroPlanManejoGeometria(dto);
	}

	/**
	 * @autor: Abner Valdez [29-03-2023]
	 * @modificado:
	 * @descripción: {Obtener tipos de bosque }
	 * @param:List<PlanManejoGeometriaDivisionAdmResponse>
	 * @throws Exception
	 */
	@Override
	public ResultClassEntity listarTipoBosquePorBQoPC(PlanManejoGeometriaTipoBosqueDto dto) throws Exception {
		ResultClassEntity resultado = new ResultClassEntity();
		List<PlanManejoGeometriaDivisionAdmResponse> listaDivisionAdminintrativa = new ArrayList<>();
		;
		List<BloqueQuinquenalDto> itemsBQ = repository.listarNodoPrincipal(dto.getIdPlanManejo(),
				dto.getCodigoSeccion(), dto.getCodigoSubSeccion(), dto.getCodigoTipoGeometria());
		for (BloqueQuinquenalDto itemBQ : itemsBQ) {
			PlanManejoGeometriaDivisionAdmResponse itemDivisionAdmin = new PlanManejoGeometriaDivisionAdmResponse();
			itemDivisionAdmin.setNombre(itemBQ.getDescripcion());
			List<TipoBosqueEntity> itemsTB = repository.listarTipoBosque(dto.getIdPlanManejo(), dto.getCodigoSeccion(),
					dto.getCodigoSubSeccion(), itemBQ.getId());
			itemDivisionAdmin.setTipoBosque(itemsTB);
			listaDivisionAdminintrativa.add(itemDivisionAdmin);
		}
		resultado.setSuccess(true);
		resultado.setData(listaDivisionAdminintrativa);
		return resultado;
	}

	/**
	 * @autor: Abner Valdez [28-09-2023]
	 * @modificado:
	 * @descripción: {Obtener tipos de bosque }
	 * @param:List<PlanManejoGeometriaDivisionAdmResponse>
	 * @throws Exception
	 */
	@Override
	public ResultClassEntity listarTipoBosquePorBQyCatOrden(PlanManejoGeometriaTipoBosqueDto dto) throws Exception {
		ResultClassEntity resultado = new ResultClassEntity();
		List<PlanManejoGeometriaDivisionAdmResponse> listaDivisionAdminintrativa = new ArrayList<>();
		GeometriaEspacialRequest request = new GeometriaEspacialRequest();
		request.setIdPlanManejo(dto.getIdPlanManejo());
		request.setTipoGeometria(dto.getCodigoTipoGeometria());
		List<pe.gob.serfor.mcsniffs.entity.planmanejo.PlanManejoGeometriaEntity> itemsBloque = repositorio
				.encontrarGeometrias(dataSource, request);
		request.setTipoGeometria("TGTIPBOSQ");
		List<pe.gob.serfor.mcsniffs.entity.planmanejo.PlanManejoGeometriaEntity> itemsBosque = repositorio
				.encontrarGeometrias(dataSource, request);
		String typeGeoModule = Objects.equals(dto.getCodigoSeccion(), "PMFI") ? "TPZONUMF" : "TPORD";
		request.setTipoGeometria(typeGeoModule);
		List<pe.gob.serfor.mcsniffs.entity.planmanejo.PlanManejoGeometriaEntity> itemsOrdenamiento = repositorio
				.encontrarGeometriasOrdenamiento(dataSource, request);
		var i = 0;
		for (pe.gob.serfor.mcsniffs.entity.planmanejo.PlanManejoGeometriaEntity itemBloque : itemsBloque) {
			i++;
			PlanManejoGeometriaDivisionAdmResponse itemDivisionAdmin = new PlanManejoGeometriaDivisionAdmResponse();
			itemDivisionAdmin.setNombre(itemBloque.getNombreCapa());
			List<TipoBosqueEntity> listaBosque = new ArrayList<>();
			for (pe.gob.serfor.mcsniffs.entity.planmanejo.PlanManejoGeometriaEntity itemBosque : itemsBosque) {

				if (itemBosque.getNombreCapa().equals("Río")) {

				} else {
					Geometry bosqueIntersectado = itemBloque.getGeometria().getGeometria().buffer(0)
							.intersection(itemBosque.getGeometria().getGeometria().buffer(0));
					if (bosqueIntersectado.isEmpty() == false) {
						var k = 0;
						for (pe.gob.serfor.mcsniffs.entity.planmanejo.PlanManejoGeometriaEntity itemOrden : itemsOrdenamiento) {
							k++;
							Geometry ordenamientoIntersectado = itemOrden.getGeometria().getGeometria().buffer(0)
									.intersection(bosqueIntersectado);
							if (ordenamientoIntersectado.isEmpty() == true) {
							}
							if (ordenamientoIntersectado.isEmpty() == false) {
								TipoBosqueEntity bosque = new TipoBosqueEntity();
								bosque.setArea(ordenamientoIntersectado.getArea());
								bosque.setDescripcion(itemBosque.getNombreCapa());
								listaBosque.add(bosque);
							}
						}
					}
					itemDivisionAdmin.setTipoBosque(listaBosque);
				}
			}
			listaDivisionAdminintrativa.add(itemDivisionAdmin);
		}
		resultado.setSuccess(true);
		resultado.setData(listaDivisionAdminintrativa);
		return resultado;
	}

	/**
	 * @autor: Abner Valdez [19-10-2023]
	 * @modificado:
	 * @descripción: {Obtener tipos de bosque pr bloque,parcela y categoria de
	 *               ordenamiento }
	 * @param:List<PlanManejoGeometriaDivisionAdmResponse>
	 * @throws Exception
	 */
	@Override
	public ResultClassEntity listarTipoBosquePorBQParcelayCatOrden(PlanManejoGeometriaTipoBosqueDto dto)
			throws Exception {
		ResultClassEntity resultado = new ResultClassEntity();
		List<PlanManejoGeometriaDivisionAdmResponse> listaDivisionAdminintrativa = new ArrayList<>();
		GeometriaEspacialRequest request = new GeometriaEspacialRequest();
		request.setIdPlanManejo(dto.getIdPlanManejo());
		request.setTipoGeometria(dto.getCodigoTipoGeometria());
		List<pe.gob.serfor.mcsniffs.entity.planmanejo.PlanManejoGeometriaEntity> itemsBloque = repositorio
				.encontrarGeometrias(dataSource, request);
		request.setTipoGeometria("TPPARC");
		List<pe.gob.serfor.mcsniffs.entity.planmanejo.PlanManejoGeometriaEntity> itemsParcela = repositorio
				.encontrarGeometrias(dataSource, request);
		request.setTipoGeometria("TGTIPBOSQ");
		List<pe.gob.serfor.mcsniffs.entity.planmanejo.PlanManejoGeometriaEntity> itemsBosque = repositorio
				.encontrarGeometrias(dataSource, request);
		request.setTipoGeometria("TPORD");
		List<pe.gob.serfor.mcsniffs.entity.planmanejo.PlanManejoGeometriaEntity> itemsOrdenamiento = repositorio
				.encontrarGeometriasOrdenamiento(dataSource, request);

		for (pe.gob.serfor.mcsniffs.entity.planmanejo.PlanManejoGeometriaEntity itemBloque : itemsBloque) {

			PlanManejoGeometriaDivisionAdmResponse itemDivisionAdmin = new PlanManejoGeometriaDivisionAdmResponse();
			itemDivisionAdmin.setNombre(itemBloque.getNombreCapa());
			List<ParcelaCorteDto> itemsParcelaResponse = new ArrayList<>();

			for (pe.gob.serfor.mcsniffs.entity.planmanejo.PlanManejoGeometriaEntity itemPC : itemsParcela) {
				ParcelaCorteDto itemParcela = new ParcelaCorteDto();
				itemParcela.setDescripcion(itemPC.getNombreCapa());
				List<TipoBosqueEntity> listaBosque = new ArrayList<>();
				Geometry parcelaIntersectado = itemBloque.getGeometria().getGeometria().buffer(0)
						.intersection(itemPC.getGeometria().getGeometria().buffer(0));
				if (parcelaIntersectado.isEmpty() == false) {
					for (pe.gob.serfor.mcsniffs.entity.planmanejo.PlanManejoGeometriaEntity itemBosque : itemsBosque) {
						if (itemBosque.getNombreCapa().equals("Río")) {

						} else {
							Geometry bosqueIntersectado = itemBosque.getGeometria().getGeometria().buffer(0)
									.intersection(parcelaIntersectado);
							if (bosqueIntersectado.isEmpty() == false) {
								for (pe.gob.serfor.mcsniffs.entity.planmanejo.PlanManejoGeometriaEntity itemOrden : itemsOrdenamiento) {
									Geometry ordenamientoIntersectado = itemOrden.getGeometria().getGeometria().buffer(0)
											.intersection(bosqueIntersectado);
									if (ordenamientoIntersectado.isEmpty() == true) {
									}
									if (ordenamientoIntersectado.isEmpty() == false
											&& ordenamientoIntersectado.getArea() / 10000 > 0) {
										TipoBosqueEntity bosque = new TipoBosqueEntity();
										bosque.setArea(ordenamientoIntersectado.getArea());
										bosque.setDescripcion(itemBosque.getNombreCapa());
										listaBosque.add(bosque);
									}
								}
							}
							itemParcela.setTipoBosques(listaBosque);
						}

					}
					if (itemParcela.getTipoBosques().size() > 0) {
						itemsParcelaResponse.add(itemParcela);
					}
				}
			}
			itemDivisionAdmin.setParcela(itemsParcelaResponse);

			listaDivisionAdminintrativa.add(itemDivisionAdmin);
		}
		resultado.setSuccess(true);
		resultado.setData(listaDivisionAdminintrativa);
		return resultado;
	}

	/**
	 * @autor: Abner Valdez [29-03-2023]
	 * @modificado:
	 * @descripción: {Obtener tipos de bosque por Parcela de Corta }
	 * @param:List<PlanManejoGeometriaDivisionAdmResponse>
	 * @throws Exception
	 */
	@Override
	public ResultClassEntity listarTipoBosquePorBQyPC(PlanManejoGeometriaTipoBosqueDto dto) throws Exception {
		ResultClassEntity resultado = new ResultClassEntity();
		List<PlanManejoGeometriaDivisionAdmResponse> listaDivisionAdminintrativa = new ArrayList<>();
		List<BloqueQuinquenalDto> items = repository.listarNodoPrincipal(dto.getIdPlanManejo(), dto.getCodigoSeccion(),
				dto.getCodigoSubSeccion(), dto.getCodigoTipoGeometria());
		for (BloqueQuinquenalDto item : items) {
			PlanManejoGeometriaDivisionAdmResponse itemDivisionAdmin = new PlanManejoGeometriaDivisionAdmResponse();
			itemDivisionAdmin.setNombre(item.getDescripcion());
			List<ParcelaCorteDto> itemsPC = repository.listarParcelaCorta(dto.getIdPlanManejo(), dto.getCodigoSeccion(),
					dto.getCodigoSubSeccion(), item.getId());
			List<ParcelaCorteDto> itemsParcelaResponse = new ArrayList<>();
			for (ParcelaCorteDto itemPC : itemsPC) {
				ParcelaCorteDto itemParcela = new ParcelaCorteDto();
				itemParcela.setDescripcion(itemPC.getDescripcion());
				List<TipoBosqueEntity> itemsTB = repository.listarTipoBosque(dto.getIdPlanManejo(),
						dto.getCodigoSeccion(), dto.getCodigoSubSeccion(), itemPC.getId());
				itemParcela.setTipoBosques(itemsTB);
				itemsParcelaResponse.add(itemParcela);
			}
			itemDivisionAdmin.setParcela(itemsParcelaResponse);
			listaDivisionAdminintrativa.add(itemDivisionAdmin);
		}
		resultado.setSuccess(true);
		resultado.setData(listaDivisionAdminintrativa);
		return resultado;
	}

	@Override
	public ResultClassEntity listarParcelaCortabyContrato(Integer idContrato, Integer idPlanManejo,
			Integer idPlanManejoPO) throws Exception {
		ResultClassEntity resultado = new ResultClassEntity();
		/* Lista de parcelas que retorna al cliente */
		List<PlanManejoGeometriaParcelaCortaResponse> listaParcelaCortaFinal = new ArrayList<>();
		/* Lista de parcelas que retorna de la BD */
		List<PlanManejoGeometriaParcelaCortaResponse> listaParcelaCortaMapper = new ArrayList<>();
		/* Lista previa de todas parcelas del contrato */
		List<PlanManejoGeometriaParcelaCortaDto> listaParcelaCorta = new ArrayList<>();
		/* Lista previa de las parcela del Plan Operativo registrado */
		List<PlanManejoGeometriaParcelaCortaDto> listaParcelaPO = new ArrayList<>();

		listaParcelaCorta = repositorio.listarParcelaCortabyContrato(this.dataSource, idContrato, idPlanManejo);

		if (idPlanManejoPO > 0) {
			listaParcelaPO = repository.listarParcelaPO(idPlanManejoPO, null);
			for (PlanManejoGeometriaParcelaCortaDto itemParcela : listaParcelaCorta) {
				PlanManejoGeometriaParcelaCortaResponse itemResponse = new PlanManejoGeometriaParcelaCortaResponse();
				itemResponse.setIdPlanManejoGeometria(itemParcela.getIdPlanManejoGeometria());
				itemResponse.setIdPlanManejo(itemParcela.getIdPlanManejo());
				itemResponse.setNombreCapa(itemParcela.getNombreCapa());
				itemResponse.setBloqueQuinquenal(itemParcela.getBloqueQuinquenal());
				itemResponse.setParcelaCorta(itemParcela.getParcelaCorta());
				itemResponse.setSeleccionado(itemParcela.getSeleccionado());
				itemResponse.setArea(itemParcela.getGeometria().getArea());
				int sridMapa = PlanManejoGeometriaServiceImpl.SRIDMAPA;
				if (itemParcela.getGeometria() != null) {
					List<GeometriaEntity> itemsGeometria = new ArrayList<>();
					itemsGeometria.add(itemParcela.getGeometria());
					PropertyMap<String, Object> propiedades = itemParcela.getGeometria().getPropiedades();
					Set<String> propiedadesClaves = null;
					if (propiedades != null)
						propiedadesClaves = itemParcela.getGeometria().getPropiedades().keySet();
					int sridBd = itemParcela.getGeometria().getGeometria().getSRID();
					Map<String, Object> data = this.crearFeatureCollection(itemsGeometria, propiedadesClaves, sridBd,
							sridMapa);
					itemResponse.setGeoJson(data);
				}
				for (PlanManejoGeometriaParcelaCortaDto itemParcelaPO : listaParcelaPO) {
					if (itemParcelaPO.getIdPlanManejoGeometriaPadre().toString()
							.equals(itemResponse.getIdPlanManejoGeometria().toString())) {
						itemResponse.setIdPlanManejoGeometria(itemParcelaPO.getIdPlanManejoGeometria());
						itemResponse.setIdPlanManejo(itemParcelaPO.getIdPlanManejo());
						itemResponse.setIdPlanManejoPadre(itemParcelaPO.getIdPlanManejoPadre());
						itemResponse.setIdPlanManejoGeometriaPadre(itemParcelaPO.getIdPlanManejoGeometriaPadre());
					}
					itemResponse.setNroAnio(itemParcelaPO.getNroAnio());
				}
				listaParcelaCortaMapper.add(itemResponse);
			}

			for (PlanManejoGeometriaParcelaCortaResponse item : listaParcelaCortaMapper) {
				if (item.getIdPlanManejoGeometriaPadre() == null && item.getIdPlanManejoPadre() == null
						&& item.getSeleccionado() == null) {
					listaParcelaCortaFinal.add(item);
				} else if (item.getIdPlanManejoGeometriaPadre() != null && item.getIdPlanManejoPadre() != null
						&& item.getSeleccionado() != null) {
					listaParcelaCortaFinal.add(item);
				}
			}
		} else {

			for (PlanManejoGeometriaParcelaCortaDto itemParcela : listaParcelaCorta) {
				PlanManejoGeometriaParcelaCortaResponse itemResponse = new PlanManejoGeometriaParcelaCortaResponse();
				itemResponse.setIdPlanManejoGeometria(itemParcela.getIdPlanManejoGeometria());
				itemResponse.setIdPlanManejo(itemParcela.getIdPlanManejo());
				itemResponse.setNombreCapa(itemParcela.getNombreCapa());
				itemResponse.setBloqueQuinquenal(itemParcela.getBloqueQuinquenal());
				itemResponse.setParcelaCorta(itemParcela.getParcelaCorta());
				itemResponse.setSeleccionado(itemParcela.getSeleccionado());
				itemResponse.setArea(itemParcela.getGeometria().getArea());
				int sridMapa = PlanManejoGeometriaServiceImpl.SRIDMAPA;
				if (itemParcela.getGeometria() != null) {
					List<GeometriaEntity> itemsGeometria = new ArrayList<>();
					itemsGeometria.add(itemParcela.getGeometria());
					PropertyMap<String, Object> propiedades = itemParcela.getGeometria().getPropiedades();
					Set<String> propiedadesClaves = null;
					if (propiedades != null)
						propiedadesClaves = itemParcela.getGeometria().getPropiedades().keySet();
					int sridBd = itemParcela.getGeometria().getGeometria().getSRID();
					Map<String, Object> data = this.crearFeatureCollection(itemsGeometria, propiedadesClaves, sridBd,
							sridMapa);
					itemResponse.setGeoJson(data);
				}
				listaParcelaCortaFinal.add(itemResponse);
			}
			listaParcelaCortaFinal = listaParcelaCortaFinal.stream().filter(c -> c.getSeleccionado() == null)
					.collect(Collectors.toList());
		}

		for (PlanManejoGeometriaParcelaCortaResponse item : listaParcelaCortaFinal) {
			List<FrenteCortaDto> itemsFC = repository.listarFrenteCorta(idPlanManejo, item.getIdPlanManejoGeometria());
			item.setTieneFrenteCorta(itemsFC.size() > 0 ? true : false);
		}
		resultado.setSuccess(true);
		resultado.setData(listaParcelaCortaFinal);
		return resultado;
	}

	@Override
	public ResultClassEntity listarTipoBosqueByIdParcela(List<PlanManejoGeometriaEntity> request) throws Exception {
		ResultClassEntity resultado = new ResultClassEntity();
		List<TipoBosquesResponse> listaTipoBosque = new ArrayList<>();
		List<PlanManejoGeometriaEntity> items = new ArrayList<>();
		items = request;
		for (PlanManejoGeometriaEntity item : items) {
			List<TipoBosqueEntity> itemsTB = repositorio.listarTipoBosque(this.dataSource, item.getIdPlanManejo(), null,
					null, item.getIdPlanManejoGeometria());
			for (TipoBosqueEntity itemTB : itemsTB) {
				TipoBosquesResponse newItem = new TipoBosquesResponse();
				newItem.setId(itemTB.getId());
				newItem.setArea(itemTB.getArea());
				newItem.setDescripcion(itemTB.getDescripcion());
				int sridMapa = PlanManejoGeometriaServiceImpl.SRIDMAPA;
				if (itemTB.getGeometria() != null) {
					List<GeometriaEntity> itemsGeometria = new ArrayList<>();
					itemsGeometria.add(itemTB.getGeometria());
					PropertyMap<String, Object> propiedades = itemTB.getGeometria().getPropiedades();
					Set<String> propiedadesClaves = null;
					if (propiedades != null)
						propiedadesClaves = itemTB.getGeometria().getPropiedades().keySet();
					int sridBd = itemTB.getGeometria().getGeometria().getSRID();
					Map<String, Object> data = this.crearFeatureCollection(itemsGeometria, propiedadesClaves, sridBd,
							sridMapa);
					newItem.setGeoJson(data);
				}
				if (itemTB.getGeometriaIntersectada() != null) {
					List<GeometriaEntity> itemsGeometria = new ArrayList<>();
					itemsGeometria.add(itemTB.getGeometriaIntersectada());
					PropertyMap<String, Object> propiedades = itemTB.getGeometriaIntersectada().getPropiedades();
					Set<String> propiedadesClaves = null;
					if (propiedades != null)
						propiedadesClaves = itemTB.getGeometriaIntersectada().getPropiedades().keySet();
					int sridBd = itemTB.getGeometriaIntersectada().getGeometria().getSRID();
					Map<String, Object> data = this.crearFeatureCollection(itemsGeometria, propiedadesClaves, sridBd,
							sridMapa);
					newItem.setGeoJsonIntersectado(data);
				}
				listaTipoBosque.add(newItem);
			}
		}
		List<TipoBosquesResponse> listaSinDuplicidad = listaTipoBosque.stream().distinct().collect(Collectors.toList());
		resultado.setData(listaSinDuplicidad);
		resultado.setSuccess(true);
		return resultado;
	}

	@Override
	public ResultClassEntity listarFrenteCortaByIdParcela(List<PlanManejoGeometriaEntity> request) throws Exception {
		ResultClassEntity resultado = new ResultClassEntity();
		List<FrenteCortaResponse> listaFrenteCorta = new ArrayList<>();
		List<PlanManejoGeometriaEntity> items = new ArrayList<>();
		items = request;
		for (PlanManejoGeometriaEntity item : items) {
			List<FrenteCortaDto> itemsFC = repository.listarFrenteCorta(item.getIdPlanManejo(),
					item.getIdPlanManejoGeometria());
			for (FrenteCortaDto itemFC : itemsFC) {
				FrenteCortaResponse newItem = new FrenteCortaResponse();
				newItem.setId(itemFC.getId());
				newItem.setDescripcion(itemFC.getDescripcion());
				// newItem.setGeometria(itemFC.getGeometria());
				newItem.setArea(itemFC.getArea());
				List<TipoBosquesResponse> tipoBosquesBD = new ArrayList<>();
				List<TipoBosqueEntity> itemsTB = repository.listarTipoBosque(item.getIdPlanManejo(), null, null,
						itemFC.getId());
				for (TipoBosqueEntity itemTB : itemsTB) {
					TipoBosquesResponse newItemTB = new TipoBosquesResponse();
					newItemTB.setId(itemTB.getId());
					newItemTB.setArea(itemTB.getArea());
					newItemTB.setDescripcion(itemTB.getDescripcion());
					int sridMapa = PlanManejoGeometriaServiceImpl.SRIDMAPA;
					if (itemTB.getGeometria() != null) {
						List<GeometriaEntity> itemsGeometria = new ArrayList<>();
						itemsGeometria.add(itemTB.getGeometria());
						PropertyMap<String, Object> propiedades = itemTB.getGeometria().getPropiedades();
						Set<String> propiedadesClaves = null;
						if (propiedades != null)
							propiedadesClaves = itemTB.getGeometria().getPropiedades().keySet();
						int sridBd = itemTB.getGeometria().getGeometria().getSRID();
						Map<String, Object> data = this.crearFeatureCollection(itemsGeometria, propiedadesClaves,
								sridBd, sridMapa);
						newItemTB.setGeoJson(data);
					}
					if (itemTB.getGeometriaIntersectada() != null) {
						List<GeometriaEntity> itemsGeometria = new ArrayList<>();
						itemsGeometria.add(itemTB.getGeometriaIntersectada());
						PropertyMap<String, Object> propiedades = itemTB.getGeometriaIntersectada().getPropiedades();
						Set<String> propiedadesClaves = null;
						if (propiedades != null)
							propiedadesClaves = itemTB.getGeometriaIntersectada().getPropiedades().keySet();
						int sridBd = itemTB.getGeometriaIntersectada().getGeometria().getSRID();
						Map<String, Object> data = this.crearFeatureCollection(itemsGeometria, propiedadesClaves,
								sridBd, sridMapa);
						newItemTB.setGeoJsonIntersectado(data);
					}

					tipoBosquesBD.add(newItemTB);
				}
				newItem.setTipoBosques(tipoBosquesBD);
				listaFrenteCorta.add(newItem);
			}
		}
		resultado.setData(listaFrenteCorta);
		resultado.setSuccess(true);
		return resultado;
	}

	@Override
	public ResultClassEntity intersectarGeometriaByIdParcela(List<PlanManejoGeometriaEntity> request) throws Exception {
		ResultClassEntity resultado = new ResultClassEntity();
		List<PlanManejoGeometriaEntity> items = new ArrayList<>();
		items = request;
		List<OrdenamientoResponse> listaOrdenBD = new ArrayList<>();
		for (PlanManejoGeometriaEntity item : items) {
			List<OrdenamientoDto> itemsOrden = repositorio.listarGeometriaPorIdyTipoGeometria(this.dataSource,
					item.getIdPlanManejo(), item.getIdPlanManejoGeometria(), item.getTipoGeometria());
			for (OrdenamientoDto itemOrden : itemsOrden) {
				OrdenamientoResponse itemFront = new OrdenamientoResponse();
				itemFront.setIdPlanManejoGeometria(itemOrden.getIdPlanManejoGeometria());
				itemFront.setArea(itemOrden.getArea());
				itemFront.setNombreCapa(itemOrden.getNombreCapa());
				itemFront.setColorCapa(itemOrden.getColorCapa());
				int sridMapa = PlanManejoGeometriaServiceImpl.SRIDMAPA;
				if (itemOrden.getGeometria() != null) {
					List<GeometriaEntity> itemsGeometria = new ArrayList<>();
					itemsGeometria.add(itemOrden.getGeometria());
					PropertyMap<String, Object> propiedades = itemOrden.getGeometria().getPropiedades();
					Set<String> propiedadesClaves = null;
					if (propiedades != null)
						propiedadesClaves = itemOrden.getGeometria().getPropiedades().keySet();
					int sridBd = itemOrden.getGeometria().getGeometria().getSRID();
					Map<String, Object> data = this.crearFeatureCollection(itemsGeometria, propiedadesClaves, sridBd,
							sridMapa);
					itemFront.setGeoJson(data);
				}
				if (itemOrden.getGeometriaIntersectada() != null) {
					List<GeometriaEntity> itemsGeometria = new ArrayList<>();
					itemsGeometria.add(itemOrden.getGeometriaIntersectada());
					PropertyMap<String, Object> propiedades = itemOrden.getGeometriaIntersectada().getPropiedades();
					Set<String> propiedadesClaves = null;
					if (propiedades != null)
						propiedadesClaves = itemOrden.getGeometriaIntersectada().getPropiedades().keySet();
					int sridBd = itemOrden.getGeometriaIntersectada().getGeometria().getSRID();
					Map<String, Object> data = this.crearFeatureCollection(itemsGeometria, propiedadesClaves, sridBd,
							sridMapa);
					itemFront.setGeoJsonIntersectado(data);
				}

				listaOrdenBD.add(itemFront);
			}
		}
		resultado.setData(listaOrdenBD);
		resultado.setSuccess(true);
		return resultado;
	}

	@Override
	public ResultClassEntity registrarPlanManejoGeometriaEspacial(PlanManejoGeometriaRequest dto) {
		ResultClassEntity resultado = new ResultClassEntity();
		TransactionDefinition definition = null;
		TransactionStatus status = null;
		try {
			definition = new DefaultTransactionDefinition();
			status = this.transactionManager.getTransaction(definition);
			pe.gob.serfor.mcsniffs.entity.planmanejo.PlanManejoGeometriaEntity item = BaseEntity.<pe.gob.serfor.mcsniffs.entity.planmanejo.PlanManejoGeometriaEntity>fromObject(
					dto);
			if (dto.getIdPlanManejo() > 0) {
				if (item.getGeometrias() != null && item.getGeometrias().isEmpty() == false) {
					int srid = dto.getGeometrias().get(0).getSrid();
					for (GeometriaEntity t : item.getGeometrias()) {
						Geometries tipo = Geometries.get(t.getGeometria());
						if (tipo == Geometries.MULTIPOLYGON || tipo == Geometries.MULTILINESTRING)
							if (t.getGeometria().getNumGeometries() == 1) {
								t.setGeometria(t.getGeometria().getGeometryN(0));
							}
						t.getGeometria().setSRID(srid);
						t.setIdUsuario(item.getIdUsuario());
						repositorio.registrarGeometria(dataSource, item, t);
					}
				}
				if (item.getDocumentos() != null && item.getDocumentos().isEmpty() == false) {
					for (DocumentoDetalleEntity t : item.getDocumentos()) {
						t.setIdUsuario(item.getIdUsuario());
						repositorio.registrarDocumentoDetalle(dataSource, item, t);
					}
				}
			}
			this.transactionManager.commit(status);
			resultado.setSuccess(true);
			resultado.setData(dto);
			resultado.setMessage("Se ha registrado correctamente");
		} catch (Exception ex) {
			log.error(ex);
			resultado.setSuccess(false);
			resultado.setMessage("Error al registrar plan manejo geometria.");
			if (this.transactionManager != null) {
				if (status != null)
					this.transactionManager.rollback(status);
			}
		}
		return resultado;
	}

	@Override
	public ResultClassEntity<List<PlanManejoGeometriaAreaResponse>> listarGeometriaPorArea(Integer idPlanManejo,
			String tipoGeometria) throws Exception {

		List<PlanManejoGeometriaAreaResponse> lista = repository.listarGeometriaPorArea(idPlanManejo, tipoGeometria);
		ResultClassEntity result = new ResultClassEntity();
		result.setData(lista);
		result.setSuccess(true);
		result.setMessage(!lista.isEmpty() ? "Información encontrada" : "No se encontró información");
		return result;
	}

	@Override
	public ResultClassEntity registrarGeometriaEspacial(List<PlanManejoGeometriaRequest> dtos) {
		ResultClassEntity resultado = new ResultClassEntity();
		TransactionDefinition definition = null;
		TransactionStatus status = null;
		try {
			definition = new DefaultTransactionDefinition();
			status = this.transactionManager.getTransaction(definition);
			int srid = dtos.get(0).getGeometrias().get(0).getSrid();
			pe.gob.serfor.mcsniffs.entity.planmanejo.PlanManejoGeometriaEntity[] items = BaseEntity.<pe.gob.serfor.mcsniffs.entity.planmanejo.PlanManejoGeometriaEntity>fromList(
					dtos);
			for (pe.gob.serfor.mcsniffs.entity.planmanejo.PlanManejoGeometriaEntity item : items) {
				if (item.getIdPlanManejo() > 0) {
					if (item.getGeometrias() != null && item.getGeometrias().isEmpty() == false) {
						for (GeometriaEntity t : item.getGeometrias()) {
							Geometries tipo = Geometries.get(t.getGeometria());
							if (tipo == Geometries.MULTIPOLYGON || tipo == Geometries.MULTILINESTRING
									|| tipo == Geometries.MULTIPOINT)
								if (t.getGeometria().getNumGeometries() == 1) {
									t.setGeometria(t.getGeometria().getGeometryN(0));
								}
							t.getGeometria().setSRID(srid);
							t.setIdUsuario(item.getIdUsuario());
							repositorio.registrarGeometria(dataSource, item, t);
						}
					}
				}
			}

			this.transactionManager.commit(status);
			resultado.setSuccess(true);
			resultado.setData(dtos);
			resultado.setMessage("Se ha registrado correctamente");
		} catch (Exception ex) {
			log.error(ex);
			resultado.setSuccess(false);
			resultado.setMessage("Error al registrar plan manejo geometria.");
			if (this.transactionManager != null) {
				if (status != null)
					this.transactionManager.rollback(status);
			}
		}
		return resultado;
	}

	/**
	 * @autor: Abner Valdez [01-08-2023]
	 * @modificado:
	 * @descripción: {Lista las geometrias estandarizadas}
	 * @param:GeometriaRequest
	 */
	@Override
	public ResultClassEntity listarGeometriaEspacial(GeometriaEspacialRequest item) {
		ResultClassEntity resultado = new ResultClassEntity();
		try {

			List<pe.gob.serfor.mcsniffs.entity.planmanejo.PlanManejoGeometriaEntity> items = repositorio
					.listarGeometriaEspacial(dataSource, item);
			List<PlanManejoGeometriaEspacialDto> dtos = new ArrayList<>();
			if (items.isEmpty() == false) {
				for (pe.gob.serfor.mcsniffs.entity.planmanejo.PlanManejoGeometriaEntity itemBD : items) {
					PlanManejoGeometriaEspacialDto dto = new PlanManejoGeometriaEspacialDto();
					dto.setIdPlanManejoGeometria(itemBD.getIdPlanManejoGeometria());
					dto.setIdPlanManejoGeometriaPadre(itemBD.getIdPlanManejoGeometriaPadre());
					dto.setIdPlanManejo(itemBD.getIdPlanManejo());
					dto.setIdArchivo(itemBD.getIdArchivo());
					dto.setTipoGeometria(itemBD.getTipoGeometria());
					dto.setCodigoGeometria(itemBD.getCodigoGeometria());
					dto.setCodigoSeccion(itemBD.getCodigoSeccion());
					dto.setCodigoSubSeccion(itemBD.getCodigoSubSeccion());
					dto.setNombreCapa(itemBD.getNombreCapa());
					dto.setColorCapa(itemBD.getColorCapa());
					dto.setSuperficie(itemBD.getSuperficie());
					int sridMapa = PlanManejoGeometriaServiceImpl.SRIDMAPA;
					if (itemBD.getGeometria() != null) {
						PropertyMap<String, Object> propiedades = itemBD.getGeometria().getPropiedades();
						Set<String> propiedadesClaves = null;
						if (propiedades != null)
							propiedadesClaves = itemBD.getGeometria().getPropiedades().keySet();
						int sridBd = itemBD.getGeometria().getGeometria().getSRID();
						List<GeometriaEntity> itemsGeometria = new ArrayList<>();
						itemsGeometria.add(itemBD.getGeometria());
						Map<String, Object> data = this.crearFeatureCollection(itemsGeometria, propiedadesClaves,
								sridBd, sridMapa);
						dto.setGeoJson(data);
					}
					dto.setDescripcion(itemBD.getDescripcion());
					dto.setObservacion(itemBD.getObservacion());
					dto.setConforme(itemBD.getConforme());
					dto.setDetalle(itemBD.getDetalle());
					dto.setAsunto(itemBD.getAsunto());
					dto.setAcapite(itemBD.getAcapite());
					dtos.add(dto);
				}
			}
			resultado.setSuccess(true);
			resultado.setData(dtos);
			resultado.setMessage("Se ha obtenido correctamente el area");
		} catch (Exception e) {
			log.error(e);
			resultado.setSuccess(false);
			resultado.setMessage("Error al listar plan manejo geometria.");
		}
		return resultado;
	}

	/**
	 * @autor: Joguer Tacas Misaico [2023-09-01]
	 * @modificado:
	 * @descripción: {Lista las geometrias estandarizadas}
	 * @param:GeometriaRequest
	 */
	@Override
	public ResultClassEntity<?> encontrarGeometrias(GeometriaEspacialRequest item) {
		ResultClassEntity resultado = new ResultClassEntity<>();
		try {
			int sridMapa = PlanManejoGeometriaServiceImpl.SRIDMAPA;
			int sridBd = PlanManejoGeometriaServiceImpl.SRIDBD;
			List<pe.gob.serfor.mcsniffs.entity.planmanejo.PlanManejoGeometriaEntity> items = repositorio
					.encontrarGeometrias(dataSource, item);
			Map<String, Object> dtos = new HashMap<>();
			if (items.isEmpty() == false) {
				Map<String, List<pe.gob.serfor.mcsniffs.entity.planmanejo.PlanManejoGeometriaEntity>> grupos = items
						.stream().collect(Collectors.groupingBy(t -> t.getTipoGeometria()));
				dtos.put("id", items.get(0).getIdPlanManejo());
				for (Map.Entry<String, List<pe.gob.serfor.mcsniffs.entity.planmanejo.PlanManejoGeometriaEntity>> grupo : grupos
						.entrySet()) {

					PlanManejoGeometriaResponse dto = new PlanManejoGeometriaResponse();
					dto.getCabecera().setDescripcion(grupo.getValue().get(0).getDescripcion());
					dto.getCabecera().setObservacion(grupo.getValue().get(0).getObservacion());
					dto.getCabecera().setConforme(grupo.getValue().get(0).getConforme());
					dto.getCabecera().setDetalle(grupo.getValue().get(0).getDetalle());
					dto.getCabecera().setAsunto(grupo.getValue().get(0).getAsunto());
					dto.getCabecera().setAcapite(grupo.getValue().get(0).getAcapite());
					dto.getCabecera().setColorCapa(grupo.getValue().get(0).getColorCapa());
					dto.getCabecera().setNombreCapa(grupo.getValue().get(0).getNombreCapa());
					dto.getCabecera().setIdArchivo(grupo.getValue().get(0).getIdArchivo());
					dto.getCabecera().setTipoCapa(grupo.getKey());
					dto.getCabecera().setSridOriginal(grupo.getValue().get(0).getGeometria().getSridOriginal());
					dto.getCabecera().setSrid(sridBd);
					dto.getCabecera().setAreaTotal(
							grupo.getValue().stream().map(t -> t.getSuperficie()).reduce(0D, (a, b) -> a + b));

					List<GeometriaEntity> itemsGeometria = grupo.getValue().stream()
							.filter(t -> t.getGeometria() != null).map(t -> t.getGeometria())
							.collect(Collectors.toList());
					for (GeometriaEntity t : itemsGeometria) {
						PlanManejoGeometriaResponse.Detalle dtoDetalle = new PlanManejoGeometriaResponse.Detalle();
						dtoDetalle.setId(t.getId());
						dtoDetalle.setArea(t.getArea());
						dtoDetalle.setLongitud(t.getLongitud());
						dtoDetalle.setProperties(t.getPropiedades());
						dtoDetalle.setGeometry(t.getGeometria());
						dtoDetalle.setSrid(t.getGeometria().getSRID());
						dtoDetalle.setSridOriginal(t.getSridOriginal());
						dtoDetalle.setColor(t.getColor());
						dtoDetalle.setNombre(t.getNombre());
						dtoDetalle.setDetalle(t.getDetalle());
						dto.getFeatures().add(dtoDetalle);
					}
					PropertyMap<String, Object> propiedades = itemsGeometria.get(0).getPropiedades();
					Set<String> propiedadesClaves = null;
					if (propiedades != null)
						propiedadesClaves = propiedades.keySet();
					Object geoJson = this.crearGeoJson(itemsGeometria, propiedadesClaves, sridMapa);
					dto.setGeojson(geoJson);
					dtos.put(grupo.getKey(), dto);
				}
				resultado.setSuccess(true);
				resultado.setData(dtos);
				resultado.setMessage("Se ha obtenido correctamente la data");
			} else {
				resultado.setSuccess(false);
				resultado.setMessage("No existen geometrías cargadas");
			}

		} catch (Exception e) {
			log.error(e);
			resultado.setSuccess(false);
			resultado.setMessage("Error al listar plan manejo geometria.");
		}
		return resultado;
	}

	/**
	 * @autor: Joguer Tacas Misaico / 2023-08-25
	 * @modificado:
	 * @descripción: {Actualizar vértices}
	 * @param:idPlanManejo
	 * @param:tipoGeometria
	 */
	@Override
	public ResultClassEntity actualizarVertices(List<VerticeRequest> dtos) {
		ResultClassEntity resultado = new ResultClassEntity();
		TransactionDefinition definition = null;
		TransactionStatus status = null;
		ObjectMapper om = new ObjectMapper();
		try {
			definition = new DefaultTransactionDefinition();
			status = this.transactionManager.getTransaction(definition);
			GeometriaEntity[] items = new GeometriaEntity[dtos.size()];
			int i = 0;
			for (VerticeRequest dto : dtos) {
				// String text = Arrays.deepToString(dto.getVertices().toArray(new
				// Object[dto.getVertices().size()]));
				items[i] = new GeometriaEntity();
				items[i].setId(dto.getId());
				items[i].setIdUsuario(dto.getIdUsuario());
				items[i].setVertices(dto.getVertices());
				items[i].setTipo(dto.getTipo());
				i++;
			}
			for (GeometriaEntity item : items) {
				this.repositorio.actualizarVertice(dataSource, item);
			}
			this.transactionManager.commit(status);
			resultado.setSuccess(true);
			// resultado.setData(dtos);
			resultado.setMessage("Se ha registrado correctamente los vértices");
		} catch (Exception ex) {
			log.error(ex);
			resultado.setSuccess(false);
			resultado.setMessage("Error al registrar plan manejo geometria.");
			if (this.transactionManager != null) {
				if (status != null)
					this.transactionManager.rollback(status);
			}
		}
		return resultado;
	}

	/**
	 * @autor: Joguer Tacas Misaico / 2023-08-25
	 * @modificado:
	 * @descripción: {Lista los vértices}
	 * @param:idPlanManejo
	 * @param:tipoGeometria
	 */
	@Override
	public ResultClassEntity encontrarVerticesPor(Integer idPlanManejo, String tipoGeometria) {
		ResultClassEntity resultado = new ResultClassEntity();
		try {

			List<GeometriaEntity> items = repositorio.encontrarVerticesPor(dataSource, idPlanManejo, tipoGeometria);
			List<VerticeResponse> dtos = new ArrayList<>();

			GeometryJSON gjson = new GeometryJSON(15);
			FeatureJSON json = new FeatureJSON(gjson);
			ByteArrayOutputStream outputStream = null;
			ObjectMapper om = new ObjectMapper();
			if (items.isEmpty() == false) {
				for (GeometriaEntity item : items) {
					VerticeResponse dto = new VerticeResponse();
					if (item.getVertices() == null || item.getVertices().isEmpty()) {

						String claves = "";
						if (item.getPropiedades() != null)
							for (String key : item.getPropiedades().keySet()) {
								claves += "," + key + ":String";
							}
						if (item.getSridOriginal() == 0)
							item.setSridOriginal(item.getGeometria().getSRID());
						Geometry geometria = Projector.execute(item.getGeometria(), item.getSridOriginal());
						GeometryFactory gf = new GeometryFactory();
						SimpleFeatureType tipo = DataUtilities.createType("vertices",
								"the_geom:Point,FID:String,srid:Integer,sridOriginal:Integer,area:Double" + claves);
						for (Coordinate coordenada : geometria.getCoordinates()) {
							SimpleFeatureBuilder builder = new SimpleFeatureBuilder(tipo);
							Point punto = gf.createPoint(coordenada);
							punto.setSRID(geometria.getSRID());
							for (String key : item.getPropiedades().keySet()) {
								builder.set(key, item.getPropiedades().get(key));
							}
							builder.set("the_geom", punto);
							builder.set("srid", geometria.getSRID());
							builder.set("sridOriginal", item.getGeometria().getSRID());
							// builder.set("area", 0);
							SimpleFeature feature = builder.buildFeature("fid");
							// json = new FeatureJSON(gjson);
							outputStream = new ByteArrayOutputStream();
							json.writeFeature(feature, outputStream);
							Object o = om.readValue(outputStream.toByteArray(), Object.class);
							dto.getVertices().add(o);

						}
					} else
						dto.setVertices(item.getVertices());
					dto.setId(item.getId());
					dto.setArea(item.getArea());
					dtos.add(dto);
				}
			}
			resultado.setSuccess(true);
			resultado.setData(dtos);
			resultado.setMessage("Se ha obtenido correctamente los vértices");
		} catch (Exception e) {
			log.error(e);
			resultado.setSuccess(false);
			resultado.setMessage("Error al listar plan manejo geometria.");
		}
		return resultado;
	}

	/**
	 * @autor: Joguer Tacas Misaico / 2023-08-25
	 * @modificado:
	 * @descripción: {Lista los vértices}
	 * @param:idPlanManejo
	 * @param:tipoGeometria
	 */
	@Override
	public ResultClassEntity encontrarVerticesPorPropiedad(Integer idPlanManejo, String tipoGeometria,
			String clavePropiedad, String valoresPropiedad) {
		ResultClassEntity resultado = new ResultClassEntity();
		try {

			List<GeometriaEntity> items = repositorio.encontrarVerticesPorPropiedad(dataSource, idPlanManejo,
					tipoGeometria, clavePropiedad, valoresPropiedad);
			List<VerticeResponse> dtos = new ArrayList<>();
			GeometryJSON gjson = new GeometryJSON(15);
			FeatureJSON json = new FeatureJSON(gjson);
			ByteArrayOutputStream outputStream = null;
			ObjectMapper om = new ObjectMapper();
			if (items.isEmpty() == false) {
				for (GeometriaEntity item : items) {
					VerticeResponse dto = new VerticeResponse();
					if (item.getVertices() == null || item.getVertices().isEmpty()) {
						String claves = "";
						if (item.getPropiedades() != null)
							for (String key : item.getPropiedades().keySet()) {
								claves += "," + key + ":String";
							}
						if (item.getSridOriginal() == 0)
							item.setSridOriginal(item.getGeometria().getSRID());
						Geometry geometria = Projector.execute(item.getGeometria(), item.getSridOriginal());
						GeometryFactory gf = new GeometryFactory();
						SimpleFeatureType tipo = DataUtilities.createType("vertices",
								"the_geom:Point,FID:String,srid:Integer,sridOriginal:Integer,area:Double" + claves);
						for (Coordinate coordenada : geometria.getCoordinates()) {
							SimpleFeatureBuilder builder = new SimpleFeatureBuilder(tipo);
							Point punto = gf.createPoint(coordenada);
							punto.setSRID(geometria.getSRID());
							for (String key : item.getPropiedades().keySet()) {
								builder.set(key, item.getPropiedades().get(key));
							}
							builder.set("the_geom", punto);
							builder.set("srid", geometria.getSRID());
							builder.set("sridOriginal", item.getGeometria().getSRID());
							// builder.set("area", 0);
							SimpleFeature feature = builder.buildFeature("fid");
							// json = new FeatureJSON(gjson);
							outputStream = new ByteArrayOutputStream();
							json.writeFeature(feature, outputStream);
							Object o = om.readValue(outputStream.toByteArray(), Object.class);
							dto.getVertices().add(o);

						}
					} else
						dto.setVertices(item.getVertices());
					dto.setId(item.getId());
					dto.setArea(item.getArea());
					dtos.add(dto);
				}
			}
			resultado.setSuccess(true);
			resultado.setData(dtos);
			resultado.setMessage("Se ha obtenido correctamente los vértices");
		} catch (Exception e) {
			log.error(e);
			resultado.setSuccess(false);
			resultado.setMessage("Error al listar plan manejo geometria.");
		}
		return resultado;
	}

	/**
	 * @autor: Joguer Tacas Misaico / 2023-08-25
	 * @modificado:
	 * @descripción: {Obtener vértices de una geometria}
	 * @param:id
	 */
	@Override
	public ResultClassEntity encontrarVertice(Integer id) {
		ResultClassEntity resultado = new ResultClassEntity();
		try {

			GeometriaEntity item = repositorio.encontrarVertice(dataSource, id);
			if (item != null) {
				VerticeResponse dto = new VerticeResponse();
				// dto.setVertices(item.getVertices());
				dto.setId(item.getId());
				dto.setArea(item.getArea());
				resultado.setSuccess(true);
				resultado.setData(dto);
				resultado.setMessage("Se ha obtenido correctamente el vértice");
			} else {
				resultado.setSuccess(false);
				resultado.setMessage("No se ha encontrado el vértice");
			}

		} catch (Exception e) {
			log.error(e);
			resultado.setSuccess(false);
			resultado.setMessage("Error al listar plan manejo geometria.");
		}
		return resultado;
	}

	@Override
	public ResultClassEntity<?> encontrarGeometriasTH(Integer id, Boolean independiente) {
		ResultClassEntity resultado = new ResultClassEntity<>();
		try {
			independiente = independiente == null ? false : independiente;
			int sridMapa = PlanManejoGeometriaServiceImpl.SRIDMAPA;
			int sridBd = PlanManejoGeometriaServiceImpl.SRIDBD;
			List<TituloHabilitanteAreaEntity> items = repositorio.encontrarGeometriasTH(dataSource, id);

			if (items.isEmpty() == false) {
				Map<Object, Object> dtos = new HashMap<>();
				dtos.put("idPlanManejo", id);
				if (independiente == true) {
					Map<Integer, List<TituloHabilitanteAreaEntity>> gruposTitulo = items.stream()
							.collect(Collectors.groupingBy(t -> t.getIdTitulohabilitante()));

					for (Map.Entry<Integer, List<TituloHabilitanteAreaEntity>> grupoTitulo : gruposTitulo.entrySet()) {
						Map<String, Object> dtosGrupo = new HashMap<>();
						dtosGrupo.put("id", grupoTitulo.getKey());
						DistritoDto itemDist = new DistritoDto();
						itemDist.setCodigo(grupoTitulo.getValue().get(0).getDistrito().getCodigo());
						itemDist.setNombre(grupoTitulo.getValue().get(0).getDistrito().getNombre());
						dtosGrupo.put("distrito", itemDist);
						ProvinciaDto itemProv = new ProvinciaDto();
						itemProv.setCodigo(grupoTitulo.getValue().get(0).getProvincia().getCodigo());
						itemProv.setNombre(grupoTitulo.getValue().get(0).getProvincia().getNombre());
						dtosGrupo.put("provincia", itemProv);
						DepartamentoDto itemDep = new DepartamentoDto();
						itemDep.setCodigo(grupoTitulo.getValue().get(0).getDepartamento().getCodigo());
						itemDep.setNombre(grupoTitulo.getValue().get(0).getDepartamento().getNombre());
						dtosGrupo.put("departamento", itemDep);
						Map<String, List<TituloHabilitanteAreaEntity>> grupos = grupoTitulo.getValue().stream()
								.collect(Collectors.groupingBy(t -> t.getGeometria().getTipoCapa()));
						for (Map.Entry<String, List<TituloHabilitanteAreaEntity>> grupo : grupos.entrySet()) {
							TituloHabilitanteArea2Response dto = new TituloHabilitanteArea2Response();
							dto.getCabecera().setIdPlanManejo(grupo.getValue().get(0).getIdPlanManejo());
							dto.getCabecera().setId(grupo.getValue().get(0).getIdTitulohabilitante());
							dto.getCabecera().setAreaAprobadaTotal(grupo.getValue().stream()
									.map(t -> t.getSuperficieAprobada()).reduce(0D, (a, b) -> a + b));
							dto.getCabecera().setIdOrigen(grupo.getValue().get(0).getIdOrigen());
							dto.getCabecera().setTipoOrigen(grupo.getValue().get(0).getTipoOrigen());
							dto.getCabecera()
									.setIdUnidadAprovechamiento(grupo.getValue().get(0).getIdUnidadAprovechamiento());
							dto.getCabecera().setUbigeo(grupo.getValue().get(0).getUbigeo());
							dto.getCabecera().setEstadoUa(grupo.getValue().get(0).getEstadoUa());
							dto.getCabecera().setObservaciones(grupo.getValue().get(0).getObservaciones());
							dto.getCabecera().setColorCapa(grupo.getValue().get(0).getGeometria().getColor());
							dto.getCabecera().setNombreCapa(grupo.getValue().get(0).getGeometria().getNombre());
							dto.getCabecera().setIdArchivo(grupo.getValue().get(0).getIdArchivo());
							dto.getCabecera().setTipoGeometria(grupo.getKey());
							dto.getCabecera().setSridOriginal(grupo.getValue().get(0).getGeometria().getSridOriginal());
							dto.getCabecera().setSrid(sridBd);
							dto.getCabecera().setAreaTotal(
									grupo.getValue().stream().map(t -> t.getSuperficie()).reduce(0D, (a, b) -> a + b));
							List<GeometriaEntity> itemsGeometria = grupo.getValue().stream()
									.filter(t -> t.getGeometria() != null).map(t -> t.getGeometria())
									.collect(Collectors.toList());
							for (GeometriaEntity t : itemsGeometria) {
								TituloHabilitanteArea2Response.Detalle dtoDetalle = new TituloHabilitanteArea2Response.Detalle();
								dtoDetalle.setId(t.getId());
								dtoDetalle.setArea(t.getArea());
								dtoDetalle.setProperties(t.getPropiedades());
								dtoDetalle.setGeometry(t.getGeometria());
								dtoDetalle.setSrid(t.getGeometria().getSRID());
								dtoDetalle.setSridOriginal(t.getSridOriginal());
								dtoDetalle.setColor(t.getColor());
								dtoDetalle.setNombre(t.getNombre());
								dtoDetalle.setNombreTitular(t.getNombreTitular());
								dto.getFeatures().add(dtoDetalle);
							}
							PropertyMap<String, Object> propiedades = itemsGeometria.get(0).getPropiedades();
							Set<String> propiedadesClaves = null;
							if (propiedades != null)
								propiedadesClaves = propiedades.keySet();
							Object geoJson = this.crearGeoJson(itemsGeometria, propiedadesClaves, sridMapa);
							dto.setGeojson(geoJson);
							dtosGrupo.put(grupo.getKey(), dto);
						}
						dtos.put(grupoTitulo.getKey(), dtosGrupo);
					}
				} else {
					DistritoDto itemDist = new DistritoDto();
					itemDist.setCodigo(items.get(0).getDistrito().getCodigo());
					itemDist.setNombre(items.get(0).getDistrito().getNombre());
					dtos.put("distrito", itemDist);
					ProvinciaDto itemProv = new ProvinciaDto();
					itemProv.setCodigo(items.get(0).getProvincia().getCodigo());
					itemProv.setNombre(items.get(0).getProvincia().getNombre());
					dtos.put("provincia", itemProv);
					DepartamentoDto itemDep = new DepartamentoDto();
					itemDep.setCodigo(items.get(0).getDepartamento().getCodigo());
					itemDep.setNombre(items.get(0).getDepartamento().getNombre());
					dtos.put("departamento", itemDep);
					Map<String, List<TituloHabilitanteAreaEntity>> grupos = items.stream()
							.collect(Collectors.groupingBy(t -> t.getGeometria().getTipoCapa()));
					dtos.put("id", items.get(0).getIdTitulohabilitante());
					for (Map.Entry<String, List<TituloHabilitanteAreaEntity>> grupo : grupos.entrySet()) {
						TituloHabilitanteArea2Response dto = new TituloHabilitanteArea2Response();

						dto.getCabecera().setAreaAprobadaTotal(grupo.getValue().stream()
								.map(t -> t.getSuperficieAprobada()).reduce(0D, (a, b) -> a + b));
						dto.getCabecera().setIdOrigen(grupo.getValue().get(0).getIdOrigen());
						dto.getCabecera().setTipoOrigen(grupo.getValue().get(0).getTipoOrigen());
						dto.getCabecera()
								.setIdUnidadAprovechamiento(grupo.getValue().get(0).getIdUnidadAprovechamiento());
						dto.getCabecera().setUbigeo(grupo.getValue().get(0).getUbigeo());
						dto.getCabecera().setEstadoUa(grupo.getValue().get(0).getEstadoUa());
						dto.getCabecera().setObservaciones(grupo.getValue().get(0).getObservaciones());
						dto.getCabecera().setColorCapa(grupo.getValue().get(0).getGeometria().getColor());
						dto.getCabecera().setNombreCapa(grupo.getValue().get(0).getGeometria().getNombre());
						dto.getCabecera().setIdArchivo(grupo.getValue().get(0).getIdArchivo());
						dto.getCabecera().setTipoGeometria(grupo.getKey());
						dto.getCabecera().setSridOriginal(grupo.getValue().get(0).getGeometria().getSridOriginal());
						dto.getCabecera().setSrid(sridBd);
						dto.getCabecera().setAreaTotal(
								grupo.getValue().stream().map(t -> t.getSuperficie()).reduce(0D, (a, b) -> a + b));
						List<GeometriaEntity> itemsGeometria = grupo.getValue().stream()
								.filter(t -> t.getGeometria() != null).map(t -> t.getGeometria())
								.collect(Collectors.toList());
						for (GeometriaEntity t : itemsGeometria) {
							TituloHabilitanteArea2Response.Detalle dtoDetalle = new TituloHabilitanteArea2Response.Detalle();
							dtoDetalle.setId(t.getId());
							dtoDetalle.setArea(t.getArea());
							dtoDetalle.setProperties(t.getPropiedades());
							dtoDetalle.setGeometry(t.getGeometria());
							dtoDetalle.setSrid(t.getGeometria().getSRID());
							dtoDetalle.setSridOriginal(t.getSridOriginal());
							dtoDetalle.setColor(t.getColor());
							dtoDetalle.setNombre(t.getNombre());
							dtoDetalle.setNombreTitular(t.getNombreTitular());
							dto.getFeatures().add(dtoDetalle);
						}
						PropertyMap<String, Object> propiedades = itemsGeometria.get(0).getPropiedades();
						Set<String> propiedadesClaves = null;
						if (propiedades != null)
							propiedadesClaves = propiedades.keySet();
						Object geoJson = this.crearGeoJson(itemsGeometria, propiedadesClaves, sridMapa);
						dto.setGeojson(geoJson);
						dtos.put(grupo.getKey(), dto);
					}
				}
				resultado.setSuccess(true);
				resultado.setData(dtos);
				resultado.setMessage("Se ha obtenido correctamente la data");
			} else {
				resultado.setSuccess(false);
				resultado.setMessage("No existen geometrías cargadas");
			}

		} catch (Exception ex) {
			log.error(ex);
			resultado.setSuccess(false);
			resultado.setMessage("Error al obtener el area");
		}
		return resultado;
	}
/**
	 * @autor: Joguer Tacas Misaico / 2024-01-07
	 * @modificado:
	 * @descripción: {Actualizar propiedades}
	 * @param:idPlanManejo
	 * @param:tipoGeometria
	 */
	@Override
	public ResultClassEntity actualizarPropiedades(List<PropiedadRequest> dtos) {
		ResultClassEntity resultado = new ResultClassEntity();
		TransactionDefinition definition = null;
		TransactionStatus status = null;
		ObjectMapper om = new ObjectMapper();
		try {
			definition = new DefaultTransactionDefinition();
			status = this.transactionManager.getTransaction(definition);
			GeometriaEntity[] items = new GeometriaEntity[dtos.size()];
			int i = 0;
			for (PropiedadRequest dto : dtos) {
				items[i] = new GeometriaEntity();
				items[i].setId(dto.getId());
				items[i].setIdUsuario(dto.getIdUsuario());
				items[i].setPropiedades(dto.getPropiedades());
				i++;
			}
			for (GeometriaEntity item : items) {
				this.repositorio.actualizarPropiedad(dataSource, item);
			}
			this.transactionManager.commit(status);
			resultado.setSuccess(true);
			// resultado.setData(dtos);
			resultado.setMessage("Se ha registrado correctamente los vértices");
		} catch (Exception ex) {
			log.error(ex);
			resultado.setSuccess(false);
			resultado.setMessage("Error al registrar plan manejo geometria.");
			if (this.transactionManager != null) {
				if (status != null)
					this.transactionManager.rollback(status);
			}
		}
		return resultado;
	}

	/**
	 * @autor: Victor Rivas [2024-06-25]
	 * @modificado:
	 * @descripción: {guardar datos de la zonificación UMF}
	 * @param:List<VerticeRequest>
	 */
	@Override
	public ResultClassEntity guardarZonificacionUMF(List<PropiedadRequest> dtos) {
		ResultClassEntity resultado = new ResultClassEntity();
		TransactionDefinition definition = null;
		TransactionStatus status = null;
		ObjectMapper om = new ObjectMapper();
		try {
			definition = new DefaultTransactionDefinition();
			status = this.transactionManager.getTransaction(definition);
			GeometriaEntity[] items = new GeometriaEntity[dtos.size()];
			int i = 0;
			for (PropiedadRequest dto : dtos) {
				items[i] = new GeometriaEntity();
				items[i].setId(dto.getId());
				items[i].setIdPlanManejo(dto.getIdPlanManejo());
				items[i].setIdUsuario(dto.getIdUsuario());
				items[i].setPropiedades(dto.getPropiedades());
				i++;
			}
			for (GeometriaEntity item : items) {
				this.repositorio.guardarZonificacionUMF(dataSource, item);
			}
			this.transactionManager.commit(status);
			resultado.setSuccess(true);
			// resultado.setData(dtos);
			resultado.setMessage("Se han registrado correctamente los datos");
		} catch (Exception ex) {
			log.error(ex);
			resultado.setSuccess(false);
			resultado.setMessage("Error al registrar plan manejo zonificación UMF.");
			if (this.transactionManager != null) {
				if (status != null)
					this.transactionManager.rollback(status);
			}
		}
		return resultado;
	}

	@Override
	public ResultClassEntity<?> encontrarZonificacionUMF(GeometriaEspacialRequest item) {
		ResultClassEntity resultado = new ResultClassEntity<>();
		try {
			List<GeometriaEntity> items = repositorio.encontrarZonificacionUMF(dataSource, item);
			if (items.isEmpty() == false) {
				resultado.setSuccess(true);
				resultado.setData(items);
				resultado.setMessage("Se ha obtenido correctamente la data");
			} else {
				resultado.setSuccess(false);
				resultado.setMessage("No existen geometrías cargadas");
			}
		} catch (Exception e) {
			log.error(e);
			resultado.setSuccess(false);
			resultado.setMessage("Error al listar plan manejo geometria.");
		}
		return resultado;
	}
}
