package pe.gob.serfor.mcsniffs.service.planmanejo.impl;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import javax.sql.DataSource;

//import jdk.swing.interop.SwingInterOpUtils;
import org.apache.logging.log4j.LogManager;
import org.locationtech.jts.geom.CoordinateSequence;
import org.locationtech.jts.geom.CoordinateXY;
import org.locationtech.jts.geom.Geometry;
import org.locationtech.jts.geom.GeometryFactory;
import org.locationtech.jts.geom.MultiPoint;
import org.locationtech.jts.geom.MultiPolygon;
import org.locationtech.jts.geom.Point;
import org.locationtech.jts.geom.Polygon;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.TransactionStatus;
import org.springframework.transaction.support.DefaultTransactionDefinition;
import org.springframework.util.StopWatch;
import org.springframework.web.multipart.MultipartFile;

import pe.gob.serfor.mcsniffs.dto.espacial.GeometriaResponse;
import pe.gob.serfor.mcsniffs.dto.planmanejo.*;
import pe.gob.serfor.mcsniffs.dto.planmanejo.InventarioCensoForestalValidarRequest.Parcela;
import pe.gob.serfor.mcsniffs.dto.planmanejo.InventarioCensoForestalValidarRequest.Registro;
import pe.gob.serfor.mcsniffs.entity.*;
import pe.gob.serfor.mcsniffs.entity.Dto.InventarioCenso.PotencialMaderableValoresPromedioDTO;
import pe.gob.serfor.mcsniffs.entity.Dto.InventarioCenso.PotencialMaderableValoresPromedioDetalleDTO;
import pe.gob.serfor.mcsniffs.entity.Dto.InventarioCenso.ResumenAprovechamientoForestalDTO;
import pe.gob.serfor.mcsniffs.entity.Dto.InventarioCenso.ResumenPotencialMaderableDTO;
import pe.gob.serfor.mcsniffs.entity.espacial.GeometriaEntity;
import pe.gob.serfor.mcsniffs.entity.planmanejo.AntecedenteEntity;
import pe.gob.serfor.mcsniffs.entity.planmanejo.DocumentoDetalleEntity;
import pe.gob.serfor.mcsniffs.entity.planmanejo.InventarioForestalEntity;
import pe.gob.serfor.mcsniffs.entity.planmanejo.PlanManejoGeometriaEntity;
import pe.gob.serfor.mcsniffs.entity.tipo.PropertyMap;
import pe.gob.serfor.mcsniffs.entity.util.spatial.Projector;
import pe.gob.serfor.mcsniffs.repository.PGMFArchivoRepository;
import pe.gob.serfor.mcsniffs.repository.planmanejo.InventarioCensoForestal2Repository;
import pe.gob.serfor.mcsniffs.repository.planmanejo.InventarioCensoForestalRepository;
import pe.gob.serfor.mcsniffs.repository.util.File_Util;
import pe.gob.serfor.mcsniffs.service.ArchivoService;
import pe.gob.serfor.mcsniffs.service.PlanManejoService;
import pe.gob.serfor.mcsniffs.service.impl.BaseService;
import pe.gob.serfor.mcsniffs.service.impl.InventarioCensoForestalDetalleServiceImpl;
import pe.gob.serfor.mcsniffs.service.planmanejo.InventarioCensoForestalService;

@Service
public class InventarioCensoForestalServiceImpl extends BaseService implements InventarioCensoForestalService {
	private static final org.apache.logging.log4j.Logger log = LogManager
			.getLogger(InventarioCensoForestalService.class);
	@Autowired
	private ArchivoService archivoService;
	@Autowired
	private InventarioCensoForestalRepository repositorio;

	@Autowired
	private InventarioCensoForestal2Repository repositorio2;

	@Autowired
	private PlanManejoService planManejoService;

	@Autowired
	PGMFArchivoRepository repoarchivo;

	@Autowired
	private pe.gob.serfor.mcsniffs.repository.planmanejo.PlanManejoGeometriaRepository repositorioPlanManejoGeometria;

	@Override
	public ResultClassEntity encontrarPor(InventarioCensoForestalQueryRequest request) {
		ResultClassEntity resultado = new ResultClassEntity<>();
		resultado.setSuccess(true);
		try {
			int sridMapa = PlanManejoGeometriaServiceImpl.SRIDMAPA;
			int sridBd = PlanManejoGeometriaServiceImpl.SRIDBD;
			InventarioForestalEntity item = new InventarioForestalEntity();
			item.getPlanManejo().setId(request.getIdPlanManejo());
			item.setCorrelativo(
					request.getTipoPlan() == null || request.getTipoPlan().equals("") ? null : request.getTipoPlan());
			item.setTipoRegistro(request.getTipo() == null || request.getTipo().equals("") ? null : request.getTipo());
			item.getDetalle()
					.setTipoRecurso(request.getTipoRecurso() == null || request.getTipoRecurso().equals("") ? null
							: request.getTipoRecurso());
			List<InventarioForestalEntity> items = this.repositorio.encontrarPor(dataSource, item);
			Map<String, Object> dtos = new HashMap<>();
			if (items.isEmpty() == false) {
				Map<String, List<InventarioForestalEntity>> grupos = items.stream()
						.collect(Collectors.groupingBy(t -> t.getDetalle().getGeometria().getTipoCapa()));
				dtos.put("id", items.get(0).getId());
				for (Map.Entry<String, List<InventarioForestalEntity>> grupo : grupos.entrySet()) {
					InventarioForestalResponse dto = new InventarioForestalResponse();
					dto.getCabecera().setColorCapa(grupo.getValue().get(0).getDetalle().getGeometria().getColor());
					dto.getCabecera().setNombreCapa(grupo.getValue().get(0).getDetalle().getGeometria().getNombre());
					dto.getCabecera().setIdArchivo(grupo.getValue().get(0).getIdArchivo());
					dto.getCabecera().setTipoCapa(grupo.getKey());
					dto.getCabecera()
							.setSridOriginal(grupo.getValue().get(0).getDetalle().getGeometria().getSridOriginal());
					dto.getCabecera().setSrid(sridBd);
					dto.getCabecera().setAreaTotal(grupo.getValue().stream()
							.map(t -> t.getDetalle().getGeometria().getArea()).reduce(0D, (a, b) -> a + b));

					// List<GeometriaEntity> itemsGeometria =
					// grupo.getValue().stream().filter(t->t.getDetalle().getGeometria()!=null).map(t->t.getDetalle().getGeometria()).collect(Collectors.toList());
					List<InventarioForestalEntity.InventarioForestalDetalleEntity> itemsDetalle = grupo.getValue()
							.stream().filter(t -> t.getDetalle() != null).map(t -> t.getDetalle())
							.collect(Collectors.toList());
					List<GeometriaResponse> dtosEspacial = new ArrayList<>();
					int i = 0;
					for (InventarioForestalEntity.InventarioForestalDetalleEntity t : itemsDetalle) {
						InventarioForestalResponse.Detalle dtoDetalle = new InventarioForestalResponse.Detalle();
						dtoDetalle.setId(t.getId());
						dtoDetalle.setParcela(t.getParcela());
						dtoDetalle.setUnidadTrabajo(t.getUnidadTrabajo());
						dtoDetalle.setFaja(t.getFaja());
						dtoDetalle.setNumeroArbol(t.getNumeroArbol());
						dtoDetalle.setCodigo(t.getCodigoArbol());
						dtoDetalle.setEspecie(t.getEspecie());
						dtoDetalle.setDap(t.getDap());
						dtoDetalle.setAlturaComercial(t.getAlturaComercial());
						dtoDetalle.setVolumen(t.getVolumen());
						dtoDetalle.setFuste(t.getCalidadFuste());
						dtoDetalle.setCategoria(t.getCategoria());
						dtoDetalle.setCondicion(t.getCondicionArbol());
						dtoDetalle.setNombreComun(t.getNombreComun());
						dtoDetalle.setNombreNativo(t.getNombreNativo());
						dtoDetalle.setNombreCientifico(t.getNombreCientifico());
						dtoDetalle.setDiametro(t.getDiametro());
						dtoDetalle.setTipoProducto(t.getTipoProducto());
						dtoDetalle.setDescripcion(t.getDescripcion());
						dtoDetalle.setObservacion(t.getObservacion());
						dtoDetalle.setIdParcela(t.getIdParcela());
						dtoDetalle.setX(t.getX());
						dtoDetalle.setY(t.getY());
						dtoDetalle.setId(t.getId());
						dtoDetalle.setArea(t.getGeometria().getArea());
						dtoDetalle.setProperties(t.getGeometria().getPropiedades());
						dtoDetalle.setGeometry(t.getGeometria().getGeometria());
						dtoDetalle.setSrid(t.getGeometria().getGeometria().getSRID());
						dtoDetalle.setSridOriginal(t.getGeometria().getSridOriginal());
						dtoDetalle.setColor(t.getGeometria().getColor());
						dtoDetalle.setNombre(t.getGeometria().getNombre());

						i++;
						dto.getFeatures().add(dtoDetalle);
					}
					PropertyMap<String, Object> propiedades = itemsDetalle.get(0).getGeometria().getPropiedades();
					Set<String> propiedadesClaves = null;
					if (propiedades != null)
						propiedadesClaves = propiedades.keySet();
					Object geoJson = this.crearGeoJson(
							itemsDetalle.stream().map(t -> t.getGeometria()).collect(Collectors.toList()),
							propiedadesClaves, sridMapa);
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
		} catch (Exception ex) {
			log.error("encontrarPor", ex);
			resultado.setSuccess(false);
			resultado.setMessage("Ocurrió un error");
			return resultado;
		}
		return resultado;
	}

	@Override
	public ResultClassEntity validarData(InventarioCensoForestalValidarRequest item) {
		ResultClassEntity resultado = new ResultClassEntity<>();
		resultado.setSuccess(true);
		item.setResultadoFinal(true);
		int sridBd = InventarioCensoForestalServiceImpl.SRIDBD;
		try {
			GeometryFactory gf = new GeometryFactory();
			MultiPolygon multiPoligono = gf.createMultiPolygon(item.getParcelas().stream().map(t -> t.getGeometria())
					.collect(Collectors.toList()).toArray(new Polygon[item.getParcelas().size()]));
			multiPoligono.setSRID(item.getParcelas().get(0).getSrid());
			Geometry geometriaParcela = Projector.execute(multiPoligono, sridBd);
			geometriaParcela = geometriaParcela.buffer(0);
			for (InventarioCensoForestalValidarRequest.Parcela t : item.getParcelas()) {
				t.getGeometria().setSRID(geometriaParcela.getSRID());
			}
			List<String> itemsParcelas = item.getParcelas().stream().map(t -> t.getNumero())
					.collect(Collectors.toList());
			/*
			 * for (Parcela parcela : item.getParcelas()) {
			 * parcela.getGeometria().setSRID(parcela.getSrid());
			 * parcela.setGeometria(Projector.execute(parcela.getGeometria(), sridBd));
			 * parcela.setSrid(parcela.getGeometria().getSRID());
			 */
			for (Registro t : item.getRegistros()) {
				if (this.codigoRepetido(t.getCodigoArbol(), item.getRegistros())) {
					item.getCodigosRepetidos().add(t.getCodigoArbol());
					item.setResultadoFinal(false);
				}

				if (this.coordenadaRepetido(t.getSrid() + "-" + t.getGeometria().getCoordinates()[0].x + "-"
						+ t.getGeometria().getCoordinates()[0].y, item.getRegistros())) {
					item.getCoordenadasRepetidos().add(t.getCodigoArbol());
					item.setResultadoFinal(false);
				}

				t.getGeometria().setSRID(t.getSrid());
				if (!itemsParcelas.contains(t.getParcelaHojaCalculo())) {
					item.getFueraDeParcelas().add(t.getCodigoArbol());
					item.setResultadoFinal(false);
				} else if (itemsParcelas.contains(t.getParcelaHojaCalculo())) {
					if (t.getFactorForma() == null) {
						item.getNullFactorForma().add(t.getCodigoArbol());
						item.setAlertResultadoFinal(false);
					}
					if (t.getDap() != null) {
						if (t.getDap() > 200) {
							item.getDapMayores().add(t.getCodigoArbol());
							item.setAlertResultadoFinal(false);
						}
					} else {
						item.getNullDap().add(t.getCodigoArbol());
						item.setAlertResultadoFinal(false);
					}
					if (t.getAlturaComercial() != null) {
						if (t.getAlturaComercial() > 35) {
							item.getAlturaComercialmayores().add(t.getCodigoArbol());
							item.setAlertResultadoFinal(false);
						}
					} else {
						item.getNullAlturacomercial().add(t.getCodigoArbol());
						item.setAlertResultadoFinal(false);
					}
					if (t.getDap() != null) {
						if (t.getDap() < t.getDmc()
								&& ((t.getCondicion().equals("A")) || (t.getCondicion().equals("S")))) {
							item.getMenoresDeDmc().add(t.getCodigoArbol());
							item.setResultadoFinal(false);
						}
					}
					t.setGeometria(Projector.execute(t.getGeometria(), sridBd));
					t.setSrid(t.getGeometria().getSRID());
					if (geometriaParcela.intersects(t.getGeometria()) == false) {
						item.getResultados().add(t.getCodigoArbol());
						item.setResultadoFinal(false);
					}
				}
			}
			/*
			 * if (item.getResultadoFinal() == false) {
			 * item.setErrorParcela(parcela.getNumero()); break; }
			 */
			// }
			resultado.setSuccess(true);
			resultado.setData(item);
		} catch (Exception ex) {
			log.error("validarData", ex);
			resultado.setSuccess(false);
			resultado.setMessage("Ocurrió un error");
			return resultado;
		}
		return resultado;
	}

	private Boolean codigoRepetido(String codigo, List<Registro> registros) {
		Boolean codigoRepetido = false;
		Integer contadorCodigo = 0;
		for (Registro r : registros) {
			if (r.getCodigoArbol().equals(codigo)) {
				contadorCodigo = contadorCodigo + 1;
				r.setContadorCodigo(contadorCodigo);
				if (r.getContadorCodigo() > 1) {
					codigoRepetido = true;
					return codigoRepetido;
				}
			}
		}
		return codigoRepetido;
	}

	private Boolean coordenadaRepetido(String codigo, List<Registro> registros) {
		Boolean codigoRepetido = false;
		Integer contadorCodigo = 0;
		for (Registro r : registros) {
			if ((r.getSrid() + "-" + r.getGeometria().getCoordinates()[0].x + "-"
					+ r.getGeometria().getCoordinates()[0].y).equals(codigo)) {
				contadorCodigo = contadorCodigo + 1;
				r.setContadorCodigo(contadorCodigo);
				if (r.getContadorCodigo() > 1) {
					codigoRepetido = true;
					return codigoRepetido;
				}
			}
		}
		return codigoRepetido;
	}

	@Override
	public ResultClassEntity importar(MultipartFile file, EspacialRequest dto) {
		InventarioForestalEntity item = new InventarioForestalEntity();
		InventarioForestalEntity.InventarioForestalDetalleEntity detalle;

		ResultClassEntity<Integer> respuesta = new ResultClassEntity();
		String tipoDocumento = "TDOCCENSO";
		String codigo = "RUTCACONPGMF";
		int filaCelda = 1;
		TransactionDefinition definition = null;
		TransactionStatus status = null;
		try {
			respuesta = archivoService.registrarArchivoGeneralCod(file, item.getIdUsuario(), tipoDocumento, codigo);
			File_Util fl = new File_Util();
			int fila = 0;
			boolean validate = false;
			String nombreHoja = "Censo";
			Integer idUsuarioRegistroWeb = 0;
			int numeroFila = 2;
			List<ArrayList<String>> listaExcel = fl.getExcelOne(file, nombreHoja, numeroFila, 1);
			java.text.DateFormat fecha = new java.text.SimpleDateFormat("yyyyMMddHHmmss");
			String codigofecha = "" + fecha.format(new java.util.Date());
			String mensaje = "";
			InventarioForestalEntity censo = new InventarioForestalEntity();
			if (respuesta.getSuccess()) {
				censo.setIdArchivo(respuesta.getCodigo());
			} else {
				censo.setIdArchivo(0);
			}
			censo.setId(0);
			censo.setCorrelativo(dto.getTipoPlan());
			censo.getPlanManejo().setId(dto.getIdPlanManejo());
			censo.setTipoRegistro("TCENCEN");// TCENINV
			censo.setIdUsuario(item.getIdUsuario());
			censo.setMetodologiaCarga('P');

			GeometryFactory gf = new GeometryFactory();
			int sridBd = InventarioCensoForestalDetalleServiceImpl.SRIDBD;
			for (ArrayList obj : listaExcel) {
				fila++;
				if (obj.get(0) == null || obj.get(0).equals(""))
					break;
				if (obj.get(2) == null || obj.get(2).equals(""))
					break;

				detalle = new InventarioForestalEntity.InventarioForestalDetalleEntity();
				detalle.setParcela(("" + obj.get(2)).isEmpty() ? null : detalle.corrigeEntero("" + obj.get(2)));
				detalle.setUnidadTrabajo(("" + obj.get(3)).isEmpty() ? null : "" + obj.get(3));
				// : Integer.parseInt(
				// detalle.cadenaRetificadaEnteros("" + obj.get(3))));
				detalle.setFaja(("" + obj.get(4)).isEmpty() ? null : "" + obj.get(4));
				// : Integer.parseInt(detalle
				// .cadenaRetificadaEnteros("" + obj.get(4))));
				detalle.setNumeroArbol(("" + obj.get(5)).isEmpty() ? null : "" + obj.get(5));
				detalle.setCodigoArbol(("" + obj.get(6)).isEmpty() ? null : "" + obj.get(6));/** add **/
				detalle.setCodigoArbolMc(("" + obj.get(7)).isEmpty() ? null : "" + obj.get(7));/** add **/
				detalle.setNombreCientifico(("" + obj.get(8)).isEmpty() ? null : "" + obj.get(8));
				detalle.setIdNombreCientifico(("" + obj.get(9)).isEmpty() ? null
						: Integer.parseInt(detalle.cadenaRetificadaEnteros("" + obj.get(9))));
				detalle.setNombreComun(("" + obj.get(10)).isEmpty() ? null : "" + obj.get(10));
				detalle.setIdNombreComun(("" + obj.get(11)).isEmpty() ? null
						: Integer.parseInt(detalle.cadenaRetificadaEnteros("" + obj.get(11))));
				detalle.setNombreNativo(("" + obj.get(12)).isEmpty() ? null : "" + obj.get(12));
				detalle.setFamilia(("" + obj.get(13)).isEmpty() ? null : "" + obj.get(13));
				detalle.setDmc(("" + obj.get(14)).isEmpty() ? null : Double.parseDouble("" + obj.get(14)));
				detalle.setNombreComercial(("" + obj.get(15)).isEmpty() ? null : "" + obj.get(15));
				detalle.setDap(("" + obj.get(16)).isEmpty() ? null : Double.parseDouble("" + obj.get(16)));// Double.parseDouble(""+obj.get(18))
				detalle.setAlturaComercial(("" + obj.get(17)).isEmpty() ? null : Double.parseDouble("" + obj.get(17)));
				detalle.setFactorForma(("" + obj.get(18)).isEmpty() ? null : Double.parseDouble("" + obj.get(18)));
				detalle.setVolumen(("" + obj.get(19)).isEmpty() ? null : Double.parseDouble("" + obj.get(19)));
				detalle.setCodigoCalidadFuste(("" + obj.get(20)).isEmpty() ? null : "" + obj.get(20));
				detalle.setCalidadFuste(("" + obj.get(21)).isEmpty() ? null : "" + obj.get(21));
				detalle.setCodigoEstadoFitoSanitario(("" + obj.get(22)).isEmpty() ? null : "" + obj.get(22));
				detalle.setEstadoFitoSanitario(("" + obj.get(23)).isEmpty() ? null : "" + obj.get(23));
				detalle.setIdCondicionArbol(("" + obj.get(24)).isEmpty() ? null
						: Integer.parseInt(detalle.cadenaRetificadaEnteros("" + obj.get(24))));
				detalle.setCondicionArbol(("" + obj.get(25)).isEmpty() ? null : "" + obj.get(25));
				detalle.setX(("" + obj.get(26)).isEmpty() ? null : Double.parseDouble("" + obj.get(26)));
				detalle.setY(("" + obj.get(27)).isEmpty() ? null : Double.parseDouble("" + obj.get(27)));
				// Integer zona = Integer.parseInt("" + obj.get(28));
				Double zona = Double.parseDouble("" + obj.get(28));
				detalle.setZona(("" + obj.get(28)).isEmpty() ? null : "" + zona.intValue());
				if (obj.size() == 30) {
					detalle.setDescripcion(("" + obj.get(29)).isEmpty() ? null : "" + obj.get(29));
				} else {
					detalle.setDescripcion(null);
				}
				detalle.setVolumen(null);
				// Double areaBasal = 0.7854 * detalle.getDap();
				detalle.setAreaBasal(null);
				detalle.setAreaArboles(null);
				detalle.setIdUsuario(item.getIdUsuario());

				int srid = detalle.getSridOriginal();
				Point punto = gf.createPoint(new CoordinateXY(detalle.getX(), detalle.getY()));
				punto.setSRID(srid);
				Geometry geometria = Projector.execute(punto, sridBd);

				PropertyMap propiedades = new PropertyMap();
				propiedades.put("srid", sridBd);
				propiedades.put("sridOriginal", srid);
				propiedades.put("area", 0);
				propiedades.put("condicion", detalle.getCondicionArbol());

				detalle.setVolumen(0.7854 * Math.pow(detalle.getDap() / 100, 2) * detalle.getAlturaComercial()
						* detalle.getFactorForma());
				detalle.getGeometria().setTipoCapa(dto.getTipoGeometria());
				detalle.getGeometria().setNombre(dto.getNombre());
				detalle.getGeometria().setColor(dto.getColor());
				detalle.getGeometria().setPropiedades(propiedades);
				detalle.getGeometria().setSridOriginal(srid);
				detalle.getGeometria().setArea(0D);
				detalle.getGeometria().setGeometria(geometria);
				detalle.setIdUsuario(dto.getIdUsuario());
				item.getDetalles().add(detalle);
				filaCelda++;
			}
			if (validate == false && item.getDetalles().size() > 0) {
				long cantidadRegistrados = 0;
				definition = new DefaultTransactionDefinition();
				status = this.transactionManager.getTransaction(definition);
				DMLEntity respuesta2 = this.repositorio.inac(this.dataSource, censo);
				// StopWatch timer = new StopWatch();
				// timer.start();
				respuesta2 = this.repositorio.insertarDetalleLote2(this.dataSource, respuesta2.getId(),
						item.getDetalles());
				// timer.stop();
				// System.out.println(timer.getTotalTimeSeconds());
				cantidadRegistrados = Arrays.stream(respuesta2.getIds()).boxed().collect(Collectors.toList()).stream()
						.filter(t -> t == 1).count();
				if (cantidadRegistrados == item.getDetalles().size())
					this.transactionManager.commit(status);
				else
					this.transactionManager.rollback(status);
				if (cantidadRegistrados == item.getDetalles().size()) {
					if (mensaje.equals("")) {
						mensaje = "El censo se registró correctamente.";
					} else {
						mensaje = "El censo se registró correctamente, con las siguientes alertas; " + mensaje;
					}
					respuesta.setSuccess(true);
					respuesta.setMessage(mensaje);
				} else {
					respuesta.setSuccess(false);
					respuesta.setMessage("No se pudo registrar el censo");
				}
			} else {
				respuesta.setSuccess(false);
				respuesta.setMessage("" + mensaje);
			}
		} catch (Exception e) {
			respuesta.setSuccess(false);
			respuesta.setMessage("Ocurrió un error al cargar la data");
			log.error(e);
			if (this.transactionManager != null) {
				if (status != null)
					this.transactionManager.rollback(status);
			}
		}
		return respuesta;
	}
	//EPB: Utilizado por POPAC
	@Override
	public ResultClassEntity validarImportar(MultipartFile file, EspacialRequest dto,
			InventarioCensoForestalValidarRequest validacionDto) {
		InventarioForestalEntity item = new InventarioForestalEntity();
		InventarioForestalEntity.InventarioForestalDetalleEntity detalle;

		ResultClassEntity respuesta = new ResultClassEntity();
		String tipoDocumento = "TDOCCENSO";
		String codigo = "RUTCACONPGMF";
		int filaCelda = 1;
		TransactionDefinition definition = null;
		TransactionStatus status = null;

		validacionDto.setResultadoFinal(true);
		validacionDto.setResultadosInterseccionOrdenamiento(new ArrayList<>());
		validacionDto.setFustalesPorcentajeminimo(new ArrayList<>());
		int sridBd = InventarioCensoForestalServiceImpl.SRIDBD;
		List<Registro> registros = new ArrayList<>();

		try {

			GeometryFactory gf = new GeometryFactory();
			MultiPolygon multiPoligono = gf
					.createMultiPolygon(validacionDto.getParcelas().stream().map(t -> t.getGeometria())
							.collect(Collectors.toList()).toArray(new Polygon[validacionDto.getParcelas().size()]));
			multiPoligono.setSRID(validacionDto.getParcelas().get(0).getSrid());
			Geometry geometriaParcela = Projector.execute(multiPoligono, sridBd);
			geometriaParcela = geometriaParcela.buffer(0);
			geometriaParcela.setSRID(sridBd);
			/*
			 * Inicio - Obtener las geometrias de ordenamiento y convertir en multipoligonos
			 */
			GeometriaEspacialRequest request = new GeometriaEspacialRequest();
			request.setIdPlanManejo(dto.getIdPlanManejo());
			request.setTipoGeometria("TPORD");
			List<pe.gob.serfor.mcsniffs.entity.planmanejo.PlanManejoGeometriaEntity> itemsOrdenamiento = repositorioPlanManejoGeometria
					.encontrarGeometriasOrdenamientoPadre(dataSource, request);
			if (itemsOrdenamiento.size() == 0) {
				respuesta.setSuccess(false);
				respuesta.setMessage("Primero cargue los ordenamientos");
				return respuesta;
			}
			Geometry unirGeometria = null;
			for (pe.gob.serfor.mcsniffs.entity.planmanejo.PlanManejoGeometriaEntity itemOrden : itemsOrdenamiento) {
				unirGeometria = unirGeometria == null ? itemOrden.getGeometria().getGeometria()
						: unirGeometria.union(itemOrden.getGeometria().getGeometria().buffer(0));
			}
			if (itemsOrdenamiento.size() > 0) {
				unirGeometria.setSRID(itemsOrdenamiento.get(0).getGeometria().getGeometria().getSRID());
			}
			// MultiPolygon multiPoligonoOrdenamiento =
			// gf.createMultiPolygon(itemsOrdenamiento.stream().map(t ->
			// t.getGeometria().getGeometria()).collect(Collectors.toList()).toArray(new
			// Polygon[itemsOrdenamiento.size()]));
			// multiPoligonoOrdenamiento.setSRID(itemsOrdenamiento.get(0).getGeometria().getGeometria().getSRID());
			Geometry geometriaOrdenamiento = Projector.execute(unirGeometria, sridBd);
			geometriaOrdenamiento = geometriaOrdenamiento.buffer(0);
			geometriaOrdenamiento.setSRID(sridBd);
			/* fin - */
			for (InventarioCensoForestalValidarRequest.Parcela t : validacionDto.getParcelas()) {
				t.getGeometria().setSRID(geometriaParcela.getSRID());
			}
			List<String> itemsParcelas = validacionDto.getParcelas().stream().map(t -> t.getNumero())
					.collect(Collectors.toList());

			respuesta = archivoService.registrarArchivoGeneralCod(file, item.getIdUsuario(), tipoDocumento, codigo);
			respuesta.setSuccess(true);
			File_Util fl = new File_Util();
			int fila = 0;
			boolean validate = false;
			String nombreHoja = "Censo";
			Integer idUsuarioRegistroWeb = 0;
			int numeroFila = 2;
			List<ArrayList<String>> listaExcel = fl.getExcelOne(file, nombreHoja, numeroFila, 1);
			java.text.DateFormat fecha = new java.text.SimpleDateFormat("yyyyMMddHHmmss");
			String codigofecha = "" + fecha.format(new java.util.Date());
			String mensaje = "";
			InventarioForestalEntity censo = new InventarioForestalEntity();
			if (respuesta.getSuccess()) {
				censo.setIdArchivo(respuesta.getCodigo());
			} else {
				censo.setIdArchivo(0);
			}
			censo.setId(0);
			censo.setCorrelativo(dto.getTipoPlan());
			censo.getPlanManejo().setId(dto.getIdPlanManejo());
			censo.setTipoRegistro("TCENCEN");// TCENINV
			censo.setIdUsuario(item.getIdUsuario());
			censo.setMetodologiaCarga('P');

			// GeometryFactory gf = new GeometryFactory();
			// int sridBd = InventarioCensoForestalDetalleServiceImpl.SRIDBD;
			List<ResumenCenso> resumenCensos = new ArrayList<>();
			List<Boolean> listaInterseccionOrdenamiento = new ArrayList<>();
			for (ArrayList obj : listaExcel) {

				fila++;
				if (obj.get(0) == null || obj.get(0).equals(""))
					break;
				if (obj.get(2) == null || obj.get(2).equals(""))
					break;

				detalle = new InventarioForestalEntity.InventarioForestalDetalleEntity();
				detalle.setParcela(("" + obj.get(2)).isEmpty() ? null : detalle.corrigeEntero("" + obj.get(2)));
				detalle.setUnidadTrabajo(("" + obj.get(3)).isEmpty() ? null : "" + obj.get(3));
				// : Integer.parseInt(
				// detalle.cadenaRetificadaEnteros("" + obj.get(3))));
				detalle.setFaja(("" + obj.get(4)).isEmpty() ? null : detalle.corrigeEntero("" + obj.get(4)));
				// : Integer.parseInt(detalle
				// .cadenaRetificadaEnteros("" + obj.get(4))));
				detalle.setNumeroArbol(("" + obj.get(5)).isEmpty() ? null : detalle.corrigeEntero("" + obj.get(5)));
				detalle.setCodigoArbol(("" + obj.get(6)).isEmpty() ? null : "" + obj.get(6));/** add **/
				detalle.setCodigoArbolMc(("" + obj.get(7)).isEmpty() ? null : "" + obj.get(7));/** add **/
				detalle.setNombreCientifico(("" + obj.get(8)).isEmpty() ? null : "" + obj.get(8));
				detalle.setIdNombreCientifico(("" + obj.get(9)).isEmpty() ? null
						: Integer.parseInt(detalle.cadenaRetificadaEnteros("" + obj.get(9))));
				detalle.setNombreComun(("" + obj.get(10)).isEmpty() ? null : "" + obj.get(10));
				detalle.setIdNombreComun(("" + obj.get(11)).isEmpty() ? null
						: Integer.parseInt(detalle.cadenaRetificadaEnteros("" + obj.get(11))));
				detalle.setNombreNativo(("" + obj.get(12)).isEmpty() ? null : "" + obj.get(12));
				detalle.setFamilia(("" + obj.get(13)).isEmpty() ? null : "" + obj.get(13));
				detalle.setDmc(("" + obj.get(14)).isEmpty() ? null : Double.parseDouble("" + obj.get(14)));
				detalle.setNombreComercial(("" + obj.get(15)).isEmpty() ? null : "" + obj.get(15));
				detalle.setDap(("" + obj.get(16)).isEmpty() ? null : Double.parseDouble("" + obj.get(16)));// Double.parseDouble(""+obj.get(18))
				detalle.setAlturaComercial(("" + obj.get(17)).isEmpty() ? null : Double.parseDouble("" + obj.get(17)));
				detalle.setFactorForma(("" + obj.get(18)).isEmpty() ? null : Double.parseDouble("" + obj.get(18)));
				detalle.setVolumen(("" + obj.get(19)).isEmpty() ? null : Double.parseDouble("" + obj.get(19)));
				detalle.setCodigoCalidadFuste(
						("" + obj.get(20)).isEmpty() ? null : detalle.corrigeEntero("" + obj.get(20)));
				detalle.setCalidadFuste(("" + obj.get(21)).isEmpty() ? null : "" + obj.get(21));
				detalle.setCodigoEstadoFitoSanitario(
						("" + obj.get(22)).isEmpty() ? null : detalle.corrigeEntero("" + obj.get(22)));
				detalle.setEstadoFitoSanitario(("" + obj.get(23)).isEmpty() ? null : "" + obj.get(23));
				detalle.setIdCondicionArbol(("" + obj.get(24)).isEmpty() ? null
						: Integer.parseInt(detalle.cadenaRetificadaEnteros("" + obj.get(24))));
				detalle.setCondicionArbol(("" + obj.get(25)).isEmpty() ? null : "" + obj.get(25));
				detalle.setX(("" + obj.get(26)).isEmpty() ? null : Double.parseDouble("" + obj.get(26)));
				detalle.setY(("" + obj.get(27)).isEmpty() ? null : Double.parseDouble("" + obj.get(27)));
				// Integer zona = Integer.parseInt("" + obj.get(28));
				Double zona = Double.parseDouble("" + obj.get(28));
				detalle.setZona(("" + obj.get(28)).isEmpty() ? null : "" + zona.intValue());
				if (obj.size() == 30) {
					detalle.setDescripcion(("" + obj.get(29)).isEmpty() ? null : "" + obj.get(29));
				} else {
					detalle.setDescripcion(null);
				}
				detalle.setVolumen(null);
				// Double areaBasal = 0.7854 * detalle.getDap();
				detalle.setAreaBasal(null);
				detalle.setAreaArboles(null);
				detalle.setIdUsuario(item.getIdUsuario());

				int srid = detalle.getZona().equals("17") ? 32717
						: detalle.getZona().equals("18") ? 32718 : detalle.getZona().equals("19") ? 32719 : 0;// detalle.getSridOriginal();
				Point punto = gf.createPoint(new CoordinateXY(detalle.getX(), detalle.getY()));
				punto.setSRID(srid);
				Geometry geometria = Projector.execute(punto, sridBd);

				PropertyMap propiedades = new PropertyMap();
				propiedades.put("srid", sridBd);
				propiedades.put("sridOriginal", srid);
				propiedades.put("area", 0);
				propiedades.put("condicion", detalle.getCondicionArbol());

				detalle.setVolumen(0.7854 * Math.pow(detalle.getDap() / 100, 2) * detalle.getAlturaComercial()
						* detalle.getFactorForma());
				detalle.getGeometria().setTipoCapa(dto.getTipoGeometria());
				detalle.getGeometria().setNombre(dto.getNombre());
				detalle.getGeometria().setColor(dto.getColor());
				detalle.getGeometria().setPropiedades(propiedades);
				detalle.getGeometria().setSridOriginal(srid);
				detalle.getGeometria().setArea(0D);
				detalle.getGeometria().setGeometria(geometria);
				detalle.setIdUsuario(dto.getIdUsuario());
				item.getDetalles().add(detalle);

				Registro registro = new Registro();
				registro.setCodigoArbol(detalle.getCodigoArbol());
				registro.setSrid(srid);
				registro.setGeometria(detalle.getGeometria().getGeometria());
				registros.add(registro);

				// INICIO VALIDACION DE CENSO
				String codigoEspecie = detalle.getIdNombreCientifico().toString()
						+ detalle.getIdNombreComun().toString();
				boolean agregado = false;
				for (ResumenCenso rc : resumenCensos) {
					if (rc.getCodigoEspecie().equals(codigoEspecie)) {
						if (detalle.getCondicionArbol().equals("A")) {
							rc.setCantidadPotencial(
									rc.getCantidadPotencial() == null ? 0 : rc.getCantidadPotencial() + 1);
						} else if (detalle.getCondicionArbol().equals("S")) {
							rc.setCantidadFustal(rc.getCantidadFustal() == null ? 0 : rc.getCantidadFustal() + 1);
						}
						agregado = true;
					}
				}

				if (!agregado) {
					ResumenCenso resumencenso = new ResumenCenso();
					resumencenso.setCodigoEspecie(codigoEspecie);
					resumencenso.setIdNombreCientifico(detalle.getIdNombreCientifico());
					resumencenso.setIdNombreComun(detalle.getIdNombreComun());
					resumencenso.setNombreCientifico(detalle.getNombreCientifico());
					resumencenso.setNombreComun(detalle.getNombreComun());
					if (detalle.getCondicionArbol().equals("A")) {
						resumencenso.setCantidadPotencial(1);
						resumencenso.setCantidadFustal(0);
					} else if (detalle.getCondicionArbol().equals("S")) {
						resumencenso.setCantidadFustal(1);
						resumencenso.setCantidadPotencial(0);
					}
					resumenCensos.add(resumencenso);
				}

				if (this.codigoRepetido(detalle.getCodigoArbol(), registros)) {
					validacionDto.getCodigosRepetidos().add(detalle.getCodigoArbol());
					validacionDto.setResultadoFinal(false);
				}
				// Integer sridArbol = srid; //detalle.getZona().equals("17") ? 32717 :
				// detalle.getZona().equals("18") ? 32718 : detalle.getZona().equals("19") ?
				// 32719 : 0;
				if (this.coordenadaRepetido(srid + "-" + detalle.getX() + "-"
						+ detalle.getY(), registros)) {
					validacionDto.getCoordenadasRepetidos().add(detalle.getCodigoArbol());
					validacionDto.setResultadoFinal(false);
				}

				// registro.getGeometria().setSRID(t.getSrid());
				if (!itemsParcelas.contains(detalle.getParcela())) {
					validacionDto.getFueraDeParcelas().add(detalle.getCodigoArbol());
					validacionDto.setResultadoFinal(false);
				} else if (itemsParcelas.contains(detalle.getParcela())) {
					if (detalle.getFactorForma() == null) {
						validacionDto.getNullFactorForma().add(detalle.getCodigoArbol());
						validacionDto.setAlertResultadoFinal(false);
					}
					if (detalle.getDap() != null) {
						if (detalle.getDap() > 500) {
							validacionDto.getDapMayores().add(detalle.getCodigoArbol());
							validacionDto.setResultadoFinal(false);
						} else if (detalle.getDap() >= 400 && detalle.getDap() <= 500) {
							validacionDto.getDapMayoresAlerta().add(detalle.getCodigoArbol());
							validacionDto.setAlertResultadoFinal(false);
						}
					} else {
						validacionDto.getNullDap().add(detalle.getCodigoArbol());
						validacionDto.setResultadoFinal(false);
					}
					if (detalle.getAlturaComercial() != null) {
						if (detalle.getAlturaComercial() > 50) {
							validacionDto.getAlturaComercialmayores().add(detalle.getCodigoArbol());
							validacionDto.setResultadoFinal(false);
						} else if (detalle.getAlturaComercial() >= 40 && detalle.getAlturaComercial() <= 50) {
							validacionDto.getAlturaComercialmayoresAlerta().add(detalle.getCodigoArbol());
							validacionDto.setAlertResultadoFinal(false);
						}
					} else {
						validacionDto.getNullAlturacomercial().add(detalle.getCodigoArbol());
						validacionDto.setResultadoFinal(false);
					}
					if (detalle.getDap() != null) {
						if (detalle.getDap() < detalle.getDmc()
								&& ((detalle.getCondicionArbol().equals("A"))
										|| (detalle.getCondicionArbol().equals("S")))) {
							validacionDto.getMenoresDeDmc().add(detalle.getCodigoArbol());
							validacionDto.setResultadoFinal(false);
						}
					}
					if (geometriaParcela.intersects(detalle.getGeometria().getGeometria().buffer(0.001)) == false) {
						validacionDto.getResultados().add(detalle.getCodigoArbol());
						validacionDto.setResultadoFinal(false);
					}
					/* Validar intersección de ordenamiento (protección) */
					if (geometriaOrdenamiento
							.intersects(detalle.getGeometria().getGeometria().buffer(0.001)) == false) {
						validacionDto.getResultadosInterseccionOrdenamiento().add(detalle.getCodigoArbol());
						listaInterseccionOrdenamiento.add(false);
					} else {
						listaInterseccionOrdenamiento.add(true);
					}
				}
				// FIN VALIDACION DE CENSO

				filaCelda++;
			}
			for (ResumenCenso resultadoCenso : resumenCensos) {
				if (resultadoCenso.getCantidadPotencial() == null)
					resultadoCenso.setCantidadPotencial(0);
				if (resultadoCenso.getCantidadFustal() == null)
					resultadoCenso.setCantidadFustal(0);
				if (resultadoCenso.getPorcentajeFustal() == null) {
				}
				resultadoCenso.setPorcentajeFustal(0.00);

				Integer total = resultadoCenso.getCantidadPotencial() + resultadoCenso.getCantidadFustal();
				resultadoCenso.setPorcentajePotencial(resultadoCenso.getCantidadPotencial() * 100.00 / total);
				resultadoCenso.setPorcentajeFustal(resultadoCenso.getCantidadFustal() * 100.00 / total);
				if (resultadoCenso.getPorcentajeFustal() < 20) {
					validacionDto.getFustalesPorcentajeminimo()
							.add("la especie: " + resultadoCenso.getNombreCientifico() + " ("
									+ resultadoCenso.getNombreComun()
									+ ") no cumple con el minimo de 20% de arboles semilleros");
					validacionDto.setResultadoFinal(false);
				}
			}
			if (listaInterseccionOrdenamiento.stream().filter(p -> p.equals(false)).count() > 0) {
				validacionDto.setResultadoFinal(false);
			} else {
				validacionDto.setResultadoFinal(true);
			}

			if (validacionDto.getMenoresDeDmc().size() > 0) {
				validacionDto.setResultadoFinal(false);
			}
			if (validacionDto.getAlturaComercialmayores().size() > 0) {
				validacionDto.setResultadoFinal(false);
			}
			if (validacionDto.getDapMayores().size() > 0) {
				validacionDto.setResultadoFinal(false);
			}
			if (validacionDto.getCodigosRepetidos().size() > 0) {
				validacionDto.setResultadoFinal(false);
			}
			if (validacionDto.getCoordenadasRepetidos().size() > 0) {
				validacionDto.setResultadoFinal(false);
			}

			if (validacionDto.getResultadoFinal() == true && item.getDetalles().size() > 0) {
				long cantidadRegistrados = 0;
				definition = new DefaultTransactionDefinition();
				status = this.transactionManager.getTransaction(definition);
				DMLEntity respuesta2 = this.repositorio.inac(this.dataSource, censo);
				// StopWatch timer = new StopWatch();
				// timer.start();
				respuesta2 = this.repositorio.insertarDetalleLote2(this.dataSource, respuesta2.getId(),
						item.getDetalles());
				// timer.stop();
				// System.out.println(timer.getTotalTimeSeconds());
				cantidadRegistrados = Arrays.stream(respuesta2.getIds()).boxed().collect(Collectors.toList()).stream()
						.filter(t -> t == 1).count();
				if (cantidadRegistrados == item.getDetalles().size())
					this.transactionManager.commit(status);
				else
					this.transactionManager.rollback(status);
				if (cantidadRegistrados == item.getDetalles().size()) {
					if (mensaje.equals("")) {
						mensaje = "El censo se registró correctamente.";
					} else {
						mensaje = "El censo se registró correctamente, con las siguientes alertas; " + mensaje;
					}
					respuesta.setSuccess(true);
					respuesta.setMessage(mensaje);
				} else {
					respuesta.setSuccess(false);
					respuesta.setMessage("No se pudo registrar el censo");
				}
			} else {
				mensaje = "Se alertaron datos que requieren ser subsanados, revise los datos ingresados, elimine el archivo y cargue nuevamente.";
				respuesta.setSuccess(false);
				respuesta.setMessage("" + mensaje);
			}
		} catch (Exception e) {
			respuesta.setSuccess(false);
			validacionDto.setAlertResultadoFinal(true);
			validacionDto.setResultadoFinal(true);
			respuesta.setMessage("Ocurrió un error al cargar la data, comuníquese con el administardor del sistema.");

			log.error("InventarioCensoForestalServiceImpl - validarImportar" + "Ocurrió un error :" + e.getMessage());
			if (this.transactionManager != null) {
				if (status != null)
					this.transactionManager.rollback(status);
			}
		}
		respuesta.setData(validacionDto);
		return respuesta;
	}

	@Override
	public ResultClassEntity importarDema(MultipartFile file, EspacialRequest dto, String tipodocumento,
			String codigoruta, String codigotipo) {
		InventarioForestalEntity item = new InventarioForestalEntity();
		InventarioForestalEntity.InventarioForestalDetalleEntity detalle;

		ResultClassEntity<Integer> respuesta = new ResultClassEntity();

		int filaCelda = 1;
		TransactionDefinition definition = null;
		TransactionStatus status = null;
		try {
			respuesta = archivoService.registrarArchivoGeneralCod(file, item.getIdUsuario(), tipodocumento, codigoruta);
			File_Util fl = new File_Util();
			int fila = 0;
			boolean validate = false;
			String nombreHoja = "Censo";
			Integer idUsuarioRegistroWeb = 0;
			int numeroFila = 2;
			List<ArrayList<String>> listaExcel = fl.getExcelOne(file, nombreHoja, numeroFila, 1);
			java.text.DateFormat fecha = new java.text.SimpleDateFormat("yyyyMMddHHmmss");
			String codigofecha = "" + fecha.format(new java.util.Date());
			String mensaje = "";
			InventarioForestalEntity censo = new InventarioForestalEntity();
			if (respuesta.getSuccess()) {
				censo.setIdArchivo(respuesta.getCodigo());
			} else {
				censo.setIdArchivo(0);
			}
			censo.setId(0);
			censo.setCorrelativo("DEMA");
			censo.getPlanManejo().setId(dto.getIdPlanManejo());
			censo.setTipoRegistro("TCENCEN");// TCENINV
			censo.setIdUsuario(item.getIdUsuario());
			censo.setMetodologiaCarga('P');

			GeometryFactory gf = new GeometryFactory();
			int sridBd = InventarioCensoForestalDetalleServiceImpl.SRIDBD;
			for (ArrayList obj : listaExcel) {
				fila++;
				if (obj.size() == 0)
					break;
				if (obj.get(0) == null || obj.get(0).equals(""))
					break;
				if (obj.get(2) == null || obj.get(2).equals(""))
					break;

				detalle = new InventarioForestalEntity.InventarioForestalDetalleEntity();
				detalle.setIdParcela(("" + obj.get(2)).isEmpty() ? null
						: Integer.parseInt(detalle.cadenaRetificadaEnteros("" + obj.get(2))));
				detalle.setUnidadTrabajo(("" + obj.get(3)).isEmpty() ? null : "" + obj.get(3));
				detalle.setTipoRecurso(("" + codigotipo).isEmpty() ? null : "" + codigotipo);
				// : Integer.parseInt(
				// detalle.cadenaRetificadaEnteros("" + obj.get(3))));
				detalle.setFaja(("" + obj.get(4)).isEmpty() ? null : "" + obj.get(4));
				// : Integer.parseInt(detalle
				// .cadenaRetificadaEnteros("" + obj.get(4))));

				detalle.setNumeroArbol(("" + obj.get(5)).isEmpty() ? null : "" + obj.get(5));
				detalle.setCodigoArbol(("" + obj.get(6)).isEmpty() ? null : "" + obj.get(6));/** add **/
				detalle.setCodigoArbolMc(("" + obj.get(7)).isEmpty() ? null : "" + obj.get(7));/** add **/
				detalle.setNombreCientifico(("" + obj.get(8)).isEmpty() ? null : "" + obj.get(8));
				detalle.setIdNombreCientifico(("" + obj.get(9)).isEmpty() ? null
						: Integer.parseInt(detalle.cadenaRetificadaEnteros("" + obj.get(9))));
				detalle.setNombreComun(("" + obj.get(10)).isEmpty() ? null : "" + obj.get(10));
				detalle.setIdNombreComun(("" + obj.get(11)).isEmpty() ? null
						: Integer.parseInt(detalle.cadenaRetificadaEnteros("" + obj.get(11))));
				detalle.setNombreNativo(("" + obj.get(12)).isEmpty() ? null : "" + obj.get(12));
				detalle.setFamilia(("" + obj.get(13)).isEmpty() ? null : "" + obj.get(13));
				detalle.setDmc(("" + obj.get(14)).isEmpty() ? null : Double.parseDouble("" + obj.get(14)));
				detalle.setNombreComercial(("" + obj.get(15)).isEmpty() ? null : "" + obj.get(15));
				detalle.setDap(("" + obj.get(16)).isEmpty() ? null : Double.parseDouble("" + obj.get(16)));// Double.parseDouble(""+obj.get(18))
				detalle.setAlturaComercial(("" + obj.get(17)).isEmpty() ? null : Double.parseDouble("" + obj.get(17)));
				detalle.setFactorForma(("" + obj.get(18)).isEmpty() ? null : Double.parseDouble("" + obj.get(18)));
				detalle.setVolumen(("" + obj.get(19)).isEmpty() ? null : Double.parseDouble("" + obj.get(19)));
				detalle.setCodigoCalidadFuste(("" + obj.get(20)).isEmpty() ? null : "" + obj.get(20));
				detalle.setCalidadFuste(("" + obj.get(21)).isEmpty() ? null : "" + obj.get(21));
				detalle.setCodigoEstadoFitoSanitario(("" + obj.get(22)).isEmpty() ? null : "" + obj.get(22));
				detalle.setEstadoFitoSanitario(("" + obj.get(23)).isEmpty() ? null : "" + obj.get(23));
				detalle.setIdCondicionArbol(("" + obj.get(24)).isEmpty() ? null
						: Integer.parseInt(detalle.cadenaRetificadaEnteros("" + obj.get(24))));
				detalle.setCondicionArbol(("" + obj.get(25)).isEmpty() ? null : "" + obj.get(25));
				detalle.setX(("" + obj.get(26)).isEmpty() ? null : Double.parseDouble("" + obj.get(26)));
				detalle.setY(("" + obj.get(27)).isEmpty() ? null : Double.parseDouble("" + obj.get(27)));
				// Integer zona = Integer.parseInt("" + obj.get(28));
				Double zona = Double.parseDouble("" + obj.get(28));
				detalle.setZona(("" + obj.get(28)).isEmpty() ? null : "" + zona.intValue());
				if (obj.size() == 30) {
					detalle.setDescripcion(("" + obj.get(29)).isEmpty() ? null : "" + obj.get(29));
				} else {
					detalle.setDescripcion(null);
				}
				detalle.setVolumen(null);
				// Double areaBasal = 0.7854 * detalle.getDap();
				detalle.setAreaBasal(null);
				detalle.setAreaArboles(null);
				detalle.setIdUsuario(item.getIdUsuario());

				int srid = detalle.getSridOriginal();
				Point punto = gf.createPoint(new CoordinateXY(detalle.getX(), detalle.getY()));
				punto.setSRID(srid);
				Geometry geometria = Projector.execute(punto, sridBd);

				PropertyMap propiedades = new PropertyMap();
				propiedades.put("srid", sridBd);
				propiedades.put("sridOriginal", srid);
				propiedades.put("area", 0);
				propiedades.put("condicion", detalle.getCondicionArbol());

				detalle.setVolumen(0.7854 * Math.pow(detalle.getDap() / 100, 2) * detalle.getAlturaComercial()
						* detalle.getFactorForma());
				detalle.getGeometria().setTipoCapa(dto.getTipoGeometria());
				detalle.getGeometria().setNombre(dto.getNombre());
				detalle.getGeometria().setColor(dto.getColor());
				detalle.getGeometria().setPropiedades(propiedades);
				detalle.getGeometria().setSridOriginal(srid);
				detalle.getGeometria().setArea(0D);
				detalle.getGeometria().setGeometria(geometria);
				detalle.setIdUsuario(dto.getIdUsuario());
				item.getDetalles().add(detalle);
				filaCelda++;
			}

			if (validate == false && item.getDetalles().size() > 0) {
				long cantidadRegistrados = 0;
				definition = new DefaultTransactionDefinition();
				status = this.transactionManager.getTransaction(definition);
				DMLEntity respuesta2 = this.repositorio.inac(this.dataSource, censo);
				// StopWatch timer = new StopWatch();
				// timer.start();
				respuesta2 = this.repositorio.insertarDetalleLote2DEMA(this.dataSource, respuesta2.getId(),
						item.getDetalles(), codigotipo);
				// timer.stop();
				// System.out.println(timer.getTotalTimeSeconds());
				cantidadRegistrados = Arrays.stream(respuesta2.getIds()).boxed().collect(Collectors.toList()).stream()
						.filter(t -> t == 1).count();
				if (cantidadRegistrados == item.getDetalles().size())
					this.transactionManager.commit(status);
				else
					this.transactionManager.rollback(status);
				if (cantidadRegistrados == item.getDetalles().size()) {
					if (mensaje.equals("")) {
						mensaje = "El censo se registró correctamente.";
					} else {
						mensaje = "El censo se registró correctamente, con las siguientes alertas; " + mensaje;
					}
					respuesta.setSuccess(true);
					respuesta.setMessage(mensaje);
				} else {
					respuesta.setSuccess(false);
					respuesta.setMessage("No se pudo registrar el censo");
				}
			} else {
				respuesta.setSuccess(false);
				respuesta.setMessage("" + mensaje);
			}
		} catch (Exception e) {
			respuesta.setSuccess(false);
			respuesta.setMessage("Ocurrió un error al cargar la data");
			log.error(e);
			if (this.transactionManager != null) {
				if (status != null)
					this.transactionManager.rollback(status);
			}
		}
		return respuesta;
	}

	public ResultClassEntity cargaCensoExcel(MultipartFile file, EspacialRequest dto, String tipodocumento,
			String codigoruta, String codigotipo, String tipoPlan, String token) {
		InventarioForestalEntity item = new InventarioForestalEntity();
		InventarioForestalEntity.InventarioForestalDetalleEntity detalle;

		ResultClassEntity<Integer> respuesta = new ResultClassEntity();

		int filaCelda = 1;
		TransactionDefinition definition = null;
		TransactionStatus status = null;
		try {
			respuesta = archivoService.registrarArchivoGeneralCod(file, item.getIdUsuario(), tipodocumento, codigoruta);
			if (respuesta.getSuccess()) {
				PGMFArchivoEntity archivo = new PGMFArchivoEntity();
				archivo.setCodigoTipoPGMF(tipoPlan);
				archivo.setIdPlanManejo(dto.getIdPlanManejo());
				archivo.setIdArchivo(respuesta.getCodigo());
				archivo.setIdUsuarioRegistro(item.getIdUsuario());
				ResultClassEntity<PGMFArchivoEntity> result = repoarchivo.registrarPlanManejoArchivo(archivo);
			}
			File_Util fl = new File_Util();
			int fila = 0;
			boolean validate = false;
			String nombreHoja = "Censo";
			Integer idUsuarioRegistroWeb = 0;
			int numeroFila = 2;
			List<ArrayList<String>> listaExcel = fl.getExcelOne(file, nombreHoja, numeroFila, 1);
			java.text.DateFormat fecha = new java.text.SimpleDateFormat("yyyyMMddHHmmss");
			String codigofecha = "" + fecha.format(new java.util.Date());
			String mensaje = "";
			InventarioForestalEntity censo = new InventarioForestalEntity();
			if (respuesta.getSuccess()) {
				censo.setIdArchivo(respuesta.getCodigo());
			} else {
				censo.setIdArchivo(0);
			}
			censo.setId(0);
			censo.setCorrelativo(tipoPlan);
			censo.getPlanManejo().setId(dto.getIdPlanManejo());
			censo.setTipoRegistro("TCENCEN");// TCENINV
			censo.setIdUsuario(item.getIdUsuario());
			censo.setMetodologiaCarga('P');

			GeometryFactory gf = new GeometryFactory();
			int sridBd = InventarioCensoForestalDetalleServiceImpl.SRIDBD;

			ResultClassEntity resultCities = planManejoService.validarcitePorPlanManejo(dto.getIdPlanManejo(), token);

			for (ArrayList obj : listaExcel) {
				fila++;
				if (obj.get(0) == null || obj.get(0).equals(""))
					break;
				if (obj.get(2) == null || obj.get(2).equals(""))
					break;
				String nombre = obj.get(10).toString();
				boolean validar = obj.get(10).toString().contains("cedro");
				List<String> listaCites = new ArrayList<>();
				listaCites.add("cedro");
				listaCites.add("kanu");
				listaCites.add("seetrú");
				listaCites.add("aguano");
				listaCites.add("caoba");
				listaCites.add("ebano");
				listaCites.add("mara");
				listaCites.add("mahogani");
				listaCites.add("pasich");
				if (resultCities.getCodigo() == 0) {
					for (String cite : listaCites) {
						if (obj.get(10).toString().contains(cite)) {
							respuesta.setSuccess(false);
							respuesta.setMessage("No está permitido el aprovechamiento de Especies CITES");
							return respuesta;
						}
					}
				}

				detalle = new InventarioForestalEntity.InventarioForestalDetalleEntity();
				detalle.setIdParcela(("" + obj.get(2)).isEmpty() ? null
						: Integer.parseInt(detalle.cadenaRetificadaEnteros("" + obj.get(2))));
				detalle.setUnidadTrabajo(("" + obj.get(3)).isEmpty() ? null : "" + obj.get(3));
				detalle.setTipoRecurso(("" + codigotipo).isEmpty() ? null : "" + codigotipo);
				// : Integer.parseInt(
				// detalle.cadenaRetificadaEnteros("" + obj.get(3))));
				detalle.setFaja(("" + obj.get(4)).isEmpty() ? null : "" + obj.get(4));
				// : Integer.parseInt(detalle
				// .cadenaRetificadaEnteros("" + obj.get(4))));

				detalle.setNumeroArbol(("" + obj.get(5)).isEmpty() ? null : "" + obj.get(5));
				detalle.setCodigoArbol(("" + obj.get(6)).isEmpty() ? null : "" + obj.get(6));/** add **/
				detalle.setCodigoArbolMc(("" + obj.get(7)).isEmpty() ? null : "" + obj.get(7));/** add **/
				detalle.setNombreCientifico(("" + obj.get(8)).isEmpty() ? null : "" + obj.get(8));
				detalle.setIdNombreCientifico(("" + obj.get(9)).isEmpty() ? null
						: Integer.parseInt(detalle.cadenaRetificadaEnteros("" + obj.get(9))));
				detalle.setNombreComun(("" + obj.get(10)).isEmpty() ? null : "" + obj.get(10));
				detalle.setIdNombreComun(("" + obj.get(11)).isEmpty() ? null
						: Integer.parseInt(detalle.cadenaRetificadaEnteros("" + obj.get(11))));
				detalle.setNombreNativo(("" + obj.get(12)).isEmpty() ? null : "" + obj.get(12));
				detalle.setFamilia(("" + obj.get(13)).isEmpty() ? null : "" + obj.get(13));
				detalle.setDmc(("" + obj.get(14)).isEmpty() ? null : Double.parseDouble("" + obj.get(14)));
				detalle.setNombreComercial(("" + obj.get(15)).isEmpty() ? null : "" + obj.get(15));
				detalle.setDap(("" + obj.get(16)).isEmpty() ? null : Double.parseDouble("" + obj.get(16)));// Double.parseDouble(""+obj.get(18))
				detalle.setAlturaComercial(("" + obj.get(17)).isEmpty() ? null : Double.parseDouble("" + obj.get(17)));
				detalle.setFactorForma(("" + obj.get(18)).isEmpty() ? null : Double.parseDouble("" + obj.get(18)));
				detalle.setVolumen(("" + obj.get(19)).isEmpty() ? null : Double.parseDouble("" + obj.get(19)));
				detalle.setCodigoCalidadFuste(("" + obj.get(20)).isEmpty() ? null : "" + obj.get(20));
				detalle.setCalidadFuste(("" + obj.get(21)).isEmpty() ? null : "" + obj.get(21));
				detalle.setCodigoEstadoFitoSanitario(("" + obj.get(22)).isEmpty() ? null : "" + obj.get(22));
				detalle.setEstadoFitoSanitario(("" + obj.get(23)).isEmpty() ? null : "" + obj.get(23));
				detalle.setIdCondicionArbol(("" + obj.get(24)).isEmpty() ? null
						: Integer.parseInt(detalle.cadenaRetificadaEnteros("" + obj.get(24))));
				detalle.setCondicionArbol(("" + obj.get(25)).isEmpty() ? null : "" + obj.get(25));
				detalle.setX(("" + obj.get(26)).isEmpty() ? null : Double.parseDouble("" + obj.get(26)));
				detalle.setY(("" + obj.get(27)).isEmpty() ? null : Double.parseDouble("" + obj.get(27)));
				// Integer zona = Integer.parseInt("" + obj.get(28));
				Double zona = Double.parseDouble("" + obj.get(28));
				detalle.setZona(("" + obj.get(28)).isEmpty() ? null : "" + zona.intValue());
				if (obj.size() == 30) {
					detalle.setDescripcion(("" + obj.get(29)).isEmpty() ? null : "" + obj.get(29));
				} else {
					detalle.setDescripcion(null);
				}
				detalle.setVolumen(null);
				// Double areaBasal = 0.7854 * detalle.getDap();
				detalle.setAreaBasal(null);
				detalle.setAreaArboles(null);
				detalle.setIdUsuario(item.getIdUsuario());

				int srid = detalle.getSridOriginal();
				Point punto = gf.createPoint(new CoordinateXY(detalle.getX(), detalle.getY()));
				punto.setSRID(srid);
				Geometry geometria = Projector.execute(punto, sridBd);

				PropertyMap propiedades = new PropertyMap();
				propiedades.put("srid", sridBd);
				propiedades.put("sridOriginal", srid);
				propiedades.put("area", 0);
				propiedades.put("condicion", detalle.getCondicionArbol());

				detalle.setVolumen(0.7854 * Math.pow(detalle.getDap() / 100, 2) * detalle.getAlturaComercial()
						* detalle.getFactorForma());
				detalle.getGeometria().setTipoCapa(dto.getTipoGeometria());
				detalle.getGeometria().setNombre(dto.getNombre());
				detalle.getGeometria().setColor(dto.getColor());
				detalle.getGeometria().setPropiedades(propiedades);
				detalle.getGeometria().setSridOriginal(srid);
				detalle.getGeometria().setArea(0D);
				detalle.getGeometria().setGeometria(geometria);
				detalle.setIdUsuario(dto.getIdUsuario());
				item.getDetalles().add(detalle);
				filaCelda++;
			}

			if (validate == false && item.getDetalles().size() > 0) {
				long cantidadRegistrados = 0;
				definition = new DefaultTransactionDefinition();
				status = this.transactionManager.getTransaction(definition);
				DMLEntity respuesta2 = this.repositorio.inac(this.dataSource, censo);
				// StopWatch timer = new StopWatch();
				// timer.start();
				respuesta2 = this.repositorio.insertarDetalleLote2DEMA(this.dataSource, respuesta2.getId(),
						item.getDetalles(), codigotipo);
				// timer.stop();
				// System.out.println(timer.getTotalTimeSeconds());
				cantidadRegistrados = Arrays.stream(respuesta2.getIds()).boxed().collect(Collectors.toList()).stream()
						.filter(t -> t == 1).count();
				if (cantidadRegistrados == item.getDetalles().size())
					this.transactionManager.commit(status);
				else
					this.transactionManager.rollback(status);
				if (cantidadRegistrados == item.getDetalles().size()) {
					if (mensaje.equals("")) {
						mensaje = "El censo se registró correctamente.";
					} else {
						mensaje = "El censo se registró correctamente, con las siguientes alertas; " + mensaje;
					}
					respuesta.setSuccess(true);
					respuesta.setMessage(mensaje);
				} else {
					respuesta.setSuccess(false);
					respuesta.setMessage("No se pudo registrar el censo");
				}
			} else {
				if (item.getDetalles().size() > 0) {
					respuesta.setMessage(
							"Ocurrió un error, revise la información ingresada en cada columna de la plantilla, y vuelve a cargar.");
				} else {
					respuesta.setSuccess(false);
					respuesta.setMessage("" + mensaje);
				}
			}
		} catch (Exception e) {
			respuesta.setSuccess(false);
			respuesta.setMessage("Ocurrió un error al cargar la data");
			log.error(e);
			if (this.transactionManager != null) {
				if (status != null)
					this.transactionManager.rollback(status);
			}
		}
		return respuesta;
	}

	public ResultClassEntity cargaCensoExcelNOMAD(MultipartFile file, EspacialRequest dto, String tipodocumento,
			String codigoruta, String codigotipo, String tipoPlan) {
		List<InventarioForestalEntity.InventarioForestalDetalleEntity> listCensoForestal = new ArrayList<>();
		InventarioForestalEntity.InventarioForestalDetalleEntity detalle;
		TransactionDefinition definition = null;
		TransactionStatus status = null;
		ResultClassEntity<Integer> respuesta = new ResultClassEntity();
		try {

			File_Util fl = new File_Util();
			int fila = 0;
			boolean validate = false;
			String nombreHoja = "Inventario";
			int numeroFila = 2;
			List<ArrayList<String>> listaExcel = fl.getExcelOne(file, nombreHoja, numeroFila, 1);
			String mensaje = "";
			for (ArrayList obj : listaExcel) {
				fila++;
				if (obj.size() == 0)
					break;
				if (obj.get(0) == null || obj.get(0).equals("")) {
					mensaje = "No se encontró información para la columna N° del Excel.";
					break;
				}

				if (obj.get(2) == null || obj.get(2).equals("")) {
					mensaje = "No se encontró información para la columna Nº Arbol/Individuo del Excel.";
					break;
				}
				if (obj.get(3) == null || obj.get(3).equals("")) {
					mensaje = "No se encontró información para la columna Nombre Científico/especie del Excel.";
					break;
				}

				detalle = new InventarioForestalEntity.InventarioForestalDetalleEntity();

				// detalle.setIdInventarioCensoForestal(responseCenso.getCodigo());
				// detalle.setParcela(("" + obj.get(2)).isEmpty() ? null :
				// detalle.corrigeEntero("" + obj.get(2)));
				// detalle.setUnidadTrabajo(("" + obj.get(3)).isEmpty() ? null : "" +
				// obj.get(3));
				// detalle.setFaja(("" + obj.get(4)).isEmpty() ? null : "" + obj.get(4));
				detalle.setNumeroArbol(("" + obj.get(2)).isEmpty() ? null : "" + obj.get(2));

				detalle.setCodigoArbol(("" + obj.get(3)).isEmpty() ? null : "" + obj.get(3));
				detalle.setCodigoArbolMc(("" + obj.get(4)).isEmpty() ? null : "" + obj.get(4));
				detalle.setNombreCientifico(("" + obj.get(5)).isEmpty() ? null : "" + obj.get(5));
				detalle.setIdNombreCientifico(("" + obj.get(6)).isEmpty() ? null
						: Integer.parseInt(detalle.cadenaRetificadaEnteros("" + obj.get(6))));
				detalle.setNombreComun(("" + obj.get(7)).isEmpty() ? null : "" + obj.get(7));
				detalle.setIdNombreComun(("" + obj.get(8)).isEmpty() ? null
						: Integer.parseInt(detalle.cadenaRetificadaEnteros("" + obj.get(8))));
				detalle.setNombreNativo(("" + obj.get(9)).isEmpty() ? null : "" + obj.get(9));
				detalle.setFamilia(("" + obj.get(10)).isEmpty() ? null : "" + obj.get(10));
				detalle.setProductoTipo(("" + obj.get(11)).isEmpty() ? null : "" + obj.get(11));
				detalle.setUnidadMedida(("" + obj.get(12)).isEmpty() ? null : "" + obj.get(12));
				detalle.setCantidad(("" + obj.get(13)).isEmpty() ? null : Double.parseDouble("" + obj.get(13)));
				detalle.setIdCondicionArbol(("" + obj.get(14)).isEmpty() ? null
						: Integer.parseInt(detalle.cadenaRetificadaEnteros("" + obj.get(14))));
				detalle.setCondicionArbol(("" + obj.get(15)).isEmpty() ? null : "" + obj.get(15));
				//detalle.setDescripcion(("" + obj.get(16)).isEmpty() ? null : "" + obj.get(16));
				detalle.setX(("" + obj.get(16)).isEmpty() ? null : Double.parseDouble("" + obj.get(16)));
				detalle.setY(("" + obj.get(17)).isEmpty() ? null : Double.parseDouble("" + obj.get(17)));
				// Usamos corrigeEntero por si el Excel lee la zona como "18.0"
				detalle.setZona(("" + obj.get(18)).isEmpty() ? null : detalle.corrigeEntero("" + obj.get(18)));

				detalle.setVolumen(null);
				detalle.setAreaBasal(null);
				detalle.setAreaArboles(null);
				detalle.setIdUsuario(dto.getIdUsuario());
				listCensoForestal.add(detalle);
				fila++;
			}

			if (validate == false && listCensoForestal.size() > 0) {

				respuesta = archivoService.registrarArchivoGeneralCod(file, dto.getIdUsuario(), tipodocumento,
						codigoruta);
				InventarioForestalEntity censo = new InventarioForestalEntity();
				if (respuesta.getSuccess()) {
					censo.setIdArchivo(respuesta.getCodigo());
				} else {
					censo.setIdArchivo(0);
				}
				censo.setId(0);
				censo.setCorrelativo(tipoPlan);
				censo.getPlanManejo().setId(dto.getIdPlanManejo());
				censo.setTipoRegistro("TCENCENNM");// TCENINV
				censo.setIdUsuario(dto.getIdUsuario());
				censo.setMetodologiaCarga('P');

				long cantidadRegistrados = 0;
				definition = new DefaultTransactionDefinition();
				status = this.transactionManager.getTransaction(definition);
				DMLEntity respuesta2 = this.repositorio.inac(this.dataSource, censo);

				for (InventarioForestalEntity.InventarioForestalDetalleEntity item2 : listCensoForestal) {
					item2.setIdInventarioCensoForestal(respuesta2.getId());
				}
				respuesta2 = this.repositorio.insertarDetalleNoMaderablePorLote(this.dataSource, dto.getIdUsuario(),
						listCensoForestal);

				cantidadRegistrados = Arrays.stream(respuesta2.getIds()).boxed().collect(Collectors.toList()).stream()
						.filter(t -> t == 1 || t == -2).count();
				if (cantidadRegistrados == listCensoForestal.size())
					this.transactionManager.commit(status);
				else
					this.transactionManager.rollback(status);
				if (cantidadRegistrados == listCensoForestal.size()) {
					if (mensaje.equals("")) {
						mensaje = "El censo se registró correctamente.";
					} else {
						mensaje = "El censo se registró correctamente, con las siguientes alertas; " + mensaje;
					}
					respuesta.setSuccess(true);
					respuesta.setMessage(mensaje);
				} else {
					respuesta.setSuccess(false);
					respuesta.setMessage(
							"No se pudo registrar el censo, verifique la información ingresada en el excel.");
				}
			} else {
				respuesta.setSuccess(false);
				if (mensaje.equals("")) {
					respuesta.setMessage(
							"No se logró leer los registros para el censo no maderable, verifique la información ingresada en el excel.");
				} else {
					respuesta.setMessage(mensaje);
				}

			}
		} catch (Exception e) {
			respuesta.setSuccess(false);
			respuesta.setMessage("Ocurrió un error al cargar la data, contacte con el administrador del sistema.");
			log.error("cargaCensoExcelNOMAD", e);
			if (this.transactionManager != null) {
				if (status != null)
					this.transactionManager.rollback(status);
			}
		}
		return respuesta;
	}

	@Override
	public ResultClassEntity validarDataDema(InventarioCensoForestalValidarRequest item) {
		ResultClassEntity resultado = new ResultClassEntity<>();

		resultado.setSuccess(true);
		item.setResultadoFinal(true);
		int sridBd = InventarioCensoForestalServiceImpl.SRIDBD;
		try {

			GeometryFactory gf = new GeometryFactory();

			MultiPolygon multiPoligono = gf.createMultiPolygon(item.getAreaUMF().stream().map(t -> t.getGeometria())
					.collect(Collectors.toList()).toArray(new Polygon[item.getAreaUMF().size()]));
			multiPoligono.setSRID(item.getAreaUMF().get(0).getSrid());

			Geometry geometriaAreaUMF = Projector.execute(multiPoligono, sridBd);
			geometriaAreaUMF = geometriaAreaUMF.buffer(0);

			for (Registro t : item.getRegistros()) {
				if (this.codigoRepetido(t.getCodigoArbol(), item.getRegistros())) {
					item.getCodigosRepetidos().add(t.getCodigoArbol());
					item.setResultadoFinal(false);
				}

				if (this.coordenadaRepetido(t.getSrid() + "-" + t.getGeometria().getCoordinates()[0].x + "-"
						+ t.getGeometria().getCoordinates()[0].y, item.getRegistros())) {
					item.getCoordenadasRepetidos().add(t.getCodigoArbol());
					item.setResultadoFinal(false);
				}

				t.getGeometria().setSRID(t.getSrid());

				t.setGeometria(Projector.execute(t.getGeometria(), sridBd));
				t.setSrid(t.getGeometria().getSRID());
				if (geometriaAreaUMF.intersects(t.getGeometria()) == false) {
					item.getResultados().add(t.getCodigoArbol());
					item.setResultadoFinal(false);
				}

			}

			resultado.setSuccess(true);
			resultado.setData(item);
		} catch (Exception ex) {
			log.error("validarDataDema", ex);
			resultado.setSuccess(false);
			resultado.setMessage("Ocurrió un error : " + ex.getMessage());
			return resultado;
		}
		return resultado;
	}

	@Override
	public ResultClassEntity encontrarDataPor(InventarioCensoForestalQueryRequest request) {
		ResultClassEntity resultado = new ResultClassEntity<>();
		resultado.setSuccess(true);
		try {
			int sridMapa = PlanManejoGeometriaServiceImpl.SRIDMAPA;
			int sridBd = PlanManejoGeometriaServiceImpl.SRIDBD;
			InventarioForestalEntity item = new InventarioForestalEntity();
			item.getPlanManejo().setId(request.getIdPlanManejo());
			item.setCorrelativo(
					request.getTipoPlan() == null || request.getTipoPlan().equals("") ? null : request.getTipoPlan());
			item.setTipoRegistro(request.getTipo() == null || request.getTipo().equals("") ? null : request.getTipo());
			item.getDetalle()
					.setTipoRecurso(request.getTipoRecurso() == null || request.getTipoRecurso().equals("") ? null
							: request.getTipoRecurso());
			List<InventarioForestalEntity> items = this.repositorio.encontrarDataPor(dataSource, item);
			Map<String, Object> dtos = new HashMap<>();
			if (items.isEmpty() == false) {
				Map<String, List<InventarioForestalEntity>> grupos = items.stream()
						.collect(Collectors.groupingBy(t -> t.getDetalle().getGeometria().getTipoCapa()));
				dtos.put("id", items.get(0).getId());
				for (Map.Entry<String, List<InventarioForestalEntity>> grupo : grupos.entrySet()) {
					// grupo.getValue().stream().collect(Collectors.groupingBy(t ->
					// t.getIdTitulohabilitante()));

					// Map<Object, Long> M =
					// grupo.getValue().stream().collect(Collectors.groupingBy(p->
					// Arrays.asList(p.getDetalle().getAlturaComercial()),Collectors.counting()));
					InventarioForestalResponse dto = new InventarioForestalResponse();

					dto.getCabecera().setTipoCapa(grupo.getKey());
					List<InventarioForestalEntity.InventarioForestalDetalleEntity> itemsDetalle = grupo.getValue()
							.stream().filter(t -> t.getDetalle() != null).map(t -> t.getDetalle())
							.collect(Collectors.toList());
					List<GeometriaResponse> dtosEspacial = new ArrayList<>();
					int i = 0;

					for (InventarioForestalEntity.InventarioForestalDetalleEntity t : itemsDetalle) {
						InventarioForestalResponse.Detalle dtoDetalle = new InventarioForestalResponse.Detalle();
						dtoDetalle.setId(t.getId());
						dtoDetalle.setParcela(t.getParcela());
						dtoDetalle.setUnidadTrabajo(t.getUnidadTrabajo());
						dtoDetalle.setFaja(t.getFaja());
						dtoDetalle.setNumeroArbol(t.getNumeroArbol());
						dtoDetalle.setCodigo(t.getCodigoArbol());
						dtoDetalle.setEspecie(t.getEspecie());
						dtoDetalle.setDap(t.getDap());
						dtoDetalle.setAlturaComercial(t.getAlturaComercial());
						dtoDetalle.setVolumen(t.getVolumen());
						dtoDetalle.setFuste(t.getCalidadFuste());
						dtoDetalle.setCategoria(t.getCategoria());
						if (t.getCondicionArbol() == null)
							dtoDetalle.setCondicion(t.getCondicionArbol());
						else {
							if (t.getCondicionArbol().equals("A"))
								dtoDetalle.setCondicion("Aprovechable");
							else if (t.getCondicionArbol().equals("S"))
								dtoDetalle.setCondicion("Semillero");
							else
								dtoDetalle.setCondicion(t.getCondicionArbol());
						}
						dtoDetalle.setNombreComun(t.getNombreComun());
						dtoDetalle.setNombreNativo(t.getNombreNativo());
						dtoDetalle.setNombreCientifico(t.getNombreCientifico());
						dtoDetalle.setDiametro(t.getDiametro());
						dtoDetalle.setTipoProducto(t.getTipoProducto());
						dtoDetalle.setDescripcion(t.getDescripcion());
						dtoDetalle.setObservacion(t.getObservacion());
						dtoDetalle.setIdParcela(t.getIdParcela());
						dtoDetalle.setX(t.getX());
						dtoDetalle.setY(t.getY());
						dtoDetalle.setId(t.getId());
						dtoDetalle.setTipoBosque(t.getTipoBosque());
						if (t.getTipoRecurso() == null)
							dtoDetalle.setTipoRecurso("Maderable");
						else {
							if (t.getTipoRecurso().equals("RECTNOMA"))
								dtoDetalle.setTipoRecurso("No maderable");
							else
								dtoDetalle.setTipoRecurso("Maderable");
						}
						dtoDetalle.setCantidad(t.getCantidad());
						dtoDetalle.setAlturaTotal(t.getAlturalTotal());
						dtoDetalle.setIdNombreCientifico(t.getIdNombreCientifico());
						dtoDetalle.setUnidadMedida(t.getUnidadMedida());
						i++;
						dto.getFeatures().add(dtoDetalle);
					}
					dtos.put(grupo.getKey(), dto);
				}
				resultado.setSuccess(true);
				resultado.setData(dtos);
				resultado.setMessage("Se ha obtenido correctamente la data");
			} else {
				resultado.setSuccess(false);
				resultado.setMessage("No existen geometrías cargadas");
			}
		} catch (Exception ex) {
			log.error("encontrarDataPor", ex);
			resultado.setSuccess(false);
			resultado.setMessage("Ocurrió un error");
			return resultado;
		}
		return resultado;
	}

	@Override
	public ResultClassEntity listarAprovechamientoForestal(Integer idPlanManejo) throws Exception {
		ResultClassEntity result = new ResultClassEntity();
		ResumenAprovechamientoForestalDTO resumen = new ResumenAprovechamientoForestalDTO();
		List<InventarioForestalEntity> items = this.repositorio.listarAprovechamientoForestal(dataSource, idPlanManejo);
		if (items.isEmpty() == false) {
			/* Filtro para Aprovechamiento Forestal Maderable */
			List<InventarioForestalEntity> filtroMaderable = items
					.stream().filter(t -> t.getTipoRegistro().equals("TCENCEN"))
					.collect(Collectors.toList());
			/* Filtro para Maderable Aprovechamiento */
			List<InventarioForestalEntity.InventarioForestalDetalleEntity> itemsAprovechable = filtroMaderable.stream()
					.filter(t -> t.getDetalle() != null && t.getDetalle().getCondicionArbol().equals("A"))
					.map(t -> t.getDetalle())
					.collect(Collectors.toList());
			resumen.setTotalArbolesMaderableAprovechar(itemsAprovechable.size());
			/* Filtro para Maderable Semillero */
			List<InventarioForestalEntity.InventarioForestalDetalleEntity> itemsSemillero = filtroMaderable.stream()
					.filter(t -> t.getDetalle() != null && t.getDetalle().getCondicionArbol().equals("S"))
					.map(t -> t.getDetalle())
					.collect(Collectors.toList());
			resumen.setTotalArbolMaderableSemillero(itemsSemillero.size());
			/* Filtro para sumar volumen para Maderable Aprovechable */
			resumen.setTotalVolumenMaderable(itemsAprovechable.stream().mapToDouble(t -> t.getVolumen()).sum());

			/* Filtro para Aprovechamiento Forestal NoMaderable */
			List<InventarioForestalEntity> filtroNoMaderable = items
					.stream().filter(t -> t.getTipoRegistro().equals("TCENCENNM"))
					.collect(Collectors.toList());
			/* Filtro para No Maderable Aprovechamiento */
			List<InventarioForestalEntity.InventarioForestalDetalleEntity> itemsAprovechableNM = filtroNoMaderable
					.stream()
					.filter(t -> t.getDetalle() != null && t.getDetalle().getCondicionArbol().equals("A"))
					.map(t -> t.getDetalle())
					.collect(Collectors.toList());
			resumen.setTotalArbolesNoMaderableAprovechar(itemsAprovechableNM.size());
			/* Filtro para No Maderable Semillero */
			List<InventarioForestalEntity.InventarioForestalDetalleEntity> itemsSemilleroNM = filtroNoMaderable.stream()
					.filter(t -> t.getDetalle() != null && t.getDetalle().getCondicionArbol().equals("S"))
					.map(t -> t.getDetalle())
					.collect(Collectors.toList());
			resumen.setTotalArbolNoMaderableSemillero(itemsSemilleroNM.size());

			/* VolumenUnidad para No Maderable */
			List<InventarioForestalEntity> itemsVU = this.repositorio.obtenerVolumenUnidad(dataSource, idPlanManejo,
					"TCENCENNM");
			if (itemsVU.get(0).getDetalle().getDescripcion() != null) {
				resumen.setVolumenNoMaderable(itemsVU.get(0).getDetalle().getDescripcion());
			}
		}
		result.setData(resumen);
		result.setSuccess(true);
		result.setMessage("Se lista la información correctamente.");
		return result;
	}

	public ResultClassEntity importarExcelDema(MultipartFile file, EspacialRequest dto, String tipodocumento,
			String codigoruta, String codigotipo, String tipoPlan, String token) {
		InventarioForestalEntity item = new InventarioForestalEntity();

		InventarioForestalEntity.InventarioForestalDetalleEntity detalle;

		ResultClassEntity respuesta = new ResultClassEntity();

		int filaCelda = 1;
		TransactionDefinition definition = null;
		TransactionStatus status = null;
		try {

			File_Util fl = new File_Util();
			int fila = 0;
			boolean validate = false;
			String nombreHoja = "Censo";
			Integer idUsuarioRegistroWeb = 0;
			int numeroFila = 2;
			List<ArrayList<String>> listaExcel = fl.getExcelOne(file, nombreHoja, numeroFila, 1);
			java.text.DateFormat fecha = new java.text.SimpleDateFormat("yyyyMMddHHmmss");
			String codigofecha = "" + fecha.format(new java.util.Date());
			String mensaje = "";

			GeometryFactory gf = new GeometryFactory();
			int sridBd = InventarioCensoForestalDetalleServiceImpl.SRIDBD;

			ResultClassEntity resultCities = planManejoService.validarcitePorPlanManejo(dto.getIdPlanManejo(), token);

			for (ArrayList obj : listaExcel) {
				fila++;
				if (obj.size() == 0)
					break;
				if (obj.get(0) == null || obj.get(0).equals("")) {
					mensaje = "No se encontró información en la columna Código de N°";
					break;
				}

				if (obj.get(2) == null || obj.get(2).equals("")) {
					mensaje = "No se encontró información en la columna Código de Árbol de Usuario";
					break;
				}

				String nombre = obj.get(5).toString();
				boolean validar = obj.get(5).toString().contains("cedro");
				List<String> listaCites = new ArrayList<>();
				listaCites.add("cedro");
				listaCites.add("kanu");
				listaCites.add("seetrú");
				listaCites.add("aguano");
				listaCites.add("caoba");
				listaCites.add("ebano");
				listaCites.add("mara");
				listaCites.add("mahogani");
				listaCites.add("pasich");
				if (resultCities.getCodigo() == 0) {
					for (String cite : listaCites) {
						if (obj.get(5).toString().contains(cite)) {
							respuesta.setSuccess(false);
							respuesta.setMessage("No está permitido el aprovechamiento de Especies CITES");
							return respuesta;
						}
					}
				}

				detalle = new InventarioForestalEntity.InventarioForestalDetalleEntity();
				detalle.setCodigoArbol(
						("" + obj.get(2)).isEmpty() ? null : "" + detalle.corrigeEntero("" + obj.get(2)));
				detalle.setNombreCientifico(("" + obj.get(3)).isEmpty() ? null : "" + obj.get(3));
				detalle.setIdNombreCientifico(("" + obj.get(4)).isEmpty() ? null
						: Integer.parseInt(detalle.cadenaRetificadaEnteros("" + obj.get(4))));
				detalle.setNombreComun(("" + obj.get(5)).isEmpty() ? null : "" + obj.get(5));
				detalle.setIdNombreComun(("" + obj.get(6)).isEmpty() ? null
						: Integer.parseInt(detalle.cadenaRetificadaEnteros("" + obj.get(6))));
				detalle.setNombreNativo(("" + obj.get(7)).isEmpty() ? null : "" + obj.get(7));
				detalle.setFamilia(("" + obj.get(8)).isEmpty() ? null : "" + obj.get(8));
				detalle.setDmc(("" + obj.get(9)).isEmpty() ? null : Double.parseDouble("" + obj.get(9)));
				detalle.setDap(("" + obj.get(10)).isEmpty() ? null : Double.parseDouble("" + obj.get(10)));
				detalle.setAlturaComercial(("" + obj.get(11)).isEmpty() ? null : Double.parseDouble("" + obj.get(11)));
				detalle.setFactorForma(("" + obj.get(12)).isEmpty() ? null : Double.parseDouble("" + obj.get(12)));
				detalle.setVolumen(("" + obj.get(13)).isEmpty() ? null : Double.parseDouble("" + obj.get(13)));
				detalle.setCodigoCalidadFuste(("" + obj.get(14)).isEmpty() ? null : "" + obj.get(14));
				detalle.setCalidadFuste(("" + obj.get(15)).isEmpty() ? null : "" + obj.get(15));
				detalle.setCodigoEstadoFitoSanitario(("" + obj.get(16)).isEmpty() ? null : "" + obj.get(16));
				detalle.setEstadoFitoSanitario(("" + obj.get(17)).isEmpty() ? null : "" + obj.get(17));
				detalle.setIdCondicionArbol(("" + obj.get(18)).isEmpty() ? null
						: Integer.parseInt(detalle.cadenaRetificadaEnteros("" + obj.get(18))));
				detalle.setCondicionArbol(("" + obj.get(19)).isEmpty() ? null : "" + obj.get(19));
				detalle.setX(("" + obj.get(20)).isEmpty() ? null : Double.parseDouble("" + obj.get(20)));
				detalle.setY(("" + obj.get(21)).isEmpty() ? null : Double.parseDouble("" + obj.get(21)));

				Double zona = Double.parseDouble("" + obj.get(22));
				detalle.setZona(("" + obj.get(22)).isEmpty() ? null : "" + zona.intValue());
				if (obj.size() == 24) {
					detalle.setDescripcion(("" + obj.get(23)).isEmpty() ? null : "" + obj.get(23));
				} else {
					detalle.setDescripcion(null);
				}
				detalle.setVolumen(null);

				detalle.setAreaBasal(null);
				detalle.setAreaArboles(null);
				detalle.setIdUsuario(item.getIdUsuario());

				int srid = detalle.getSridOriginal();
				Point punto = gf.createPoint(new CoordinateXY(detalle.getX(), detalle.getY()));
				punto.setSRID(srid);
				Geometry geometria = Projector.execute(punto, sridBd);

				PropertyMap propiedades = new PropertyMap();
				propiedades.put("srid", sridBd);
				propiedades.put("sridOriginal", srid);
				propiedades.put("area", 0);
				propiedades.put("condicion", detalle.getCondicionArbol());

				detalle.setVolumen(0.7854 * Math.pow(detalle.getDap() / 100, 2) * detalle.getAlturaComercial()
						* detalle.getFactorForma());
				detalle.getGeometria().setTipoCapa(dto.getTipoGeometria());
				detalle.getGeometria().setNombre(dto.getNombre());
				detalle.getGeometria().setColor(dto.getColor());
				detalle.getGeometria().setPropiedades(propiedades);
				detalle.getGeometria().setSridOriginal(srid);
				detalle.getGeometria().setArea(0D);
				detalle.getGeometria().setGeometria(geometria);
				detalle.setIdUsuario(dto.getIdUsuario());
				item.getDetalles().add(detalle);
				filaCelda++;
			}
			if (mensaje.equals("")) {
				ResultClassEntity resultadoValidacion = this.validarExcelDema(dto.getIdPlanManejo(), tipoPlan,
						item.getDetalles());
				if (resultadoValidacion.getSuccess() == true) {
					if (validate == false && item.getDetalles().size() > 0) {
						respuesta = archivoService.registrarArchivoGeneralCod(file, item.getIdUsuario(), tipodocumento,
								codigoruta);
						if (respuesta.getSuccess()) {
							PGMFArchivoEntity archivo = new PGMFArchivoEntity();
							archivo.setCodigoTipoPGMF(tipoPlan);
							archivo.setIdPlanManejo(dto.getIdPlanManejo());
							archivo.setIdArchivo(respuesta.getCodigo());
							archivo.setIdUsuarioRegistro(item.getIdUsuario());
							ResultClassEntity<PGMFArchivoEntity> result = repoarchivo
									.registrarPlanManejoArchivo(archivo);
						}
						InventarioForestalEntity censo = new InventarioForestalEntity();
						if (respuesta.getSuccess()) {
							censo.setIdArchivo(respuesta.getCodigo());
						} else {
							censo.setIdArchivo(0);
						}
						censo.setId(0);
						censo.setCorrelativo(tipoPlan);
						censo.getPlanManejo().setId(dto.getIdPlanManejo());
						censo.setTipoRegistro("TCENCEN");
						censo.setIdUsuario(item.getIdUsuario());
						censo.setMetodologiaCarga('P');

						long cantidadRegistrados = 0;
						definition = new DefaultTransactionDefinition();
						status = this.transactionManager.getTransaction(definition);
						DMLEntity respuesta2 = this.repositorio.inac(this.dataSource, censo);
						respuesta2 = this.repositorio.insertarDetalleLote2DEMA(this.dataSource, respuesta2.getId(),
								item.getDetalles(), codigotipo);
						cantidadRegistrados = Arrays.stream(respuesta2.getIds()).boxed().collect(Collectors.toList())
								.stream()
								.filter(t -> t == 1).count();
						if (cantidadRegistrados == item.getDetalles().size())
							this.transactionManager.commit(status);
						else
							this.transactionManager.rollback(status);
						if (cantidadRegistrados == item.getDetalles().size()) {
							if (mensaje.equals("")) {
								mensaje = "El censo se registró correctamente.";
							} else {
								mensaje = "El censo se registró correctamente, con las siguientes alertas; " + mensaje;
							}
							respuesta.setData(resultadoValidacion.getData());
							respuesta.setSuccess(true);
							respuesta.setMessage(mensaje);
						} else {
							respuesta.setSuccess(false);
							respuesta.setMessage("No se pudo registrar el censo");
						}
					} else {
						respuesta.setSuccess(false);
						respuesta.setMessage("Ocurrió un error al verficar la plantilla, revise y vuelva a cargar.");
					}
				} else {
					respuesta.setData(resultadoValidacion.getData());
					respuesta.setSuccess(false);
					respuesta.setMessage(resultadoValidacion.getMessage());
				}
			} else {
				respuesta.setSuccess(false);
				respuesta.setMessage(mensaje);
			}

		} catch (Exception e) {
			respuesta.setSuccess(false);
			respuesta.setMessage("Ocurrió un error al cargar la data, revise la información del excel.");
			log.error(e);
			if (this.transactionManager != null) {
				if (status != null)
					this.transactionManager.rollback(status);
			}
		}
		return respuesta;
	}

	private ResultClassEntity validarExcelDema(Integer idPlanManejo, String tipoPlan,
			List<InventarioForestalEntity.InventarioForestalDetalleEntity> detalle) {
		InventarioCensoForestalValidarRequest item = new InventarioCensoForestalValidarRequest();
		item.setResultadosInterseccionOrdenamiento(new ArrayList<>());
		item.setResultadosInterseccionUMF(new ArrayList<>());
		item.setCodigosRepetidos(new ArrayList<>());
		item.setCoordenadasRepetidos(new ArrayList<>());
		item.setNullFactorForma(new ArrayList<>());
		item.setDapMayores(new ArrayList<>());
		item.setNullDap(new ArrayList<>());
		item.setNullAlturacomercial(new ArrayList<>());
		item.setAlturaComercialmayores(new ArrayList<>());
		item.setMenoresDeDmc(new ArrayList<>());
		ResultClassEntity resultado = new ResultClassEntity<>();
		resultado.setSuccess(true);
		item.setResultadoFinal(true);
		int sridBd = InventarioCensoForestalServiceImpl.SRIDBD;
		try {

			GeometryFactory gf = new GeometryFactory();
			/* Inicio - Obtener las geometrias de ItemsTH y convertir en multipoligonos */
			List<pe.gob.serfor.mcsniffs.entity.titulohabilitante.TituloHabilitanteAreaEntity> itemsTH = this.repositorioPlanManejoGeometria
					.encontrarGeometriasTH(this.dataSource, idPlanManejo);
			Geometry unirGeometria = null;
			Geometry geometriaUMF = null;
			if (itemsTH.size() > 0) {
				for (pe.gob.serfor.mcsniffs.entity.titulohabilitante.TituloHabilitanteAreaEntity itemTH : itemsTH) {
					if (itemTH.getGeometria().getTipoCapa().equals("TPAREAUMFCOMUNIDAD")
							|| itemTH.getGeometria().getTipoCapa().equals("TPAREAUMF")) {
						unirGeometria = unirGeometria == null ? itemTH.getGeometria().getGeometria()
								: unirGeometria.union(itemTH.getGeometria().getGeometria().buffer(0));
					}
				}
				if (itemsTH.size() > 0) {
					unirGeometria.setSRID(itemsTH.get(0).getGeometria().getGeometria().getSRID());
				}

				geometriaUMF = Projector.execute(unirGeometria, sridBd);
				geometriaUMF = geometriaUMF.buffer(0);
				geometriaUMF.setSRID(sridBd);

			} else {
				item.setResultadoFinal(false);
				resultado.setSuccess(false);
				resultado.setMessage("No se encontró el área UMF.");
			}

			/* fin - ItemsTH */
			/*
			 * Inicio - Obtener las geometrias de ordenamiento y convertir en multipoligonos
			 */
			String tipoGeometria = null;
			String descripcionMensaje = null;
			if (tipoPlan.equals("DEMAC")) {
				tipoGeometria = "TPORD";
				descripcionMensaje = "Categoría de ordenamiento";
			} else if (tipoPlan.equals("DEMA")) {
				tipoGeometria = "TPZOINTAREA";
				descripcionMensaje = "Zonificación";
			}
			GeometriaEspacialRequest request = new GeometriaEspacialRequest();
			request.setIdPlanManejo(idPlanManejo);
			request.setTipoGeometria(tipoGeometria);
			List<pe.gob.serfor.mcsniffs.entity.planmanejo.PlanManejoGeometriaEntity> itemsOrdenamiento = repositorioPlanManejoGeometria
					.encontrarGeometriasOrdenamiento(this.dataSource, request);
			Geometry unirGeometriaOrd = null;
			if (itemsOrdenamiento.size() > 0) {
				for (pe.gob.serfor.mcsniffs.entity.planmanejo.PlanManejoGeometriaEntity itemOrden : itemsOrdenamiento) {
					unirGeometriaOrd = unirGeometriaOrd == null ? itemOrden.getGeometria().getGeometria()
							: unirGeometriaOrd.union(itemOrden.getGeometria().getGeometria().buffer(0));
				}
				if (itemsOrdenamiento.size() > 0) {
					unirGeometriaOrd.setSRID(itemsOrdenamiento.get(0).getGeometria().getGeometria().getSRID());
				}
				Geometry geometriaOrdenamiento = Projector.execute(unirGeometriaOrd, sridBd);
				geometriaOrdenamiento = geometriaOrdenamiento.buffer(0);
				geometriaOrdenamiento.setSRID(sridBd);
				/* fin - */
				List<Boolean> listaInterseccionOrdenamiento = new ArrayList<>();
				for (InventarioForestalEntity.InventarioForestalDetalleEntity t : detalle) {
					if (this.codigoRepetidoDema(t.getCodigoArbol(), detalle)) {
						item.getCodigosRepetidos().add(t.getCodigoArbol());
						item.setResultadoFinal(false);
					}

					if (this.coordenadaRepetidoDema(t.getZona() + "-" + t.getX() + "-" + t.getY(), detalle)) {
						item.getCoordenadasRepetidos().add(t.getCodigoArbol());
						item.setResultadoFinal(false);
					}
					if (geometriaUMF.intersects(t.getGeometria().getGeometria().buffer(0.001)) == false) {
						item.getResultadosInterseccionUMF().add(t.getCodigoArbol());
						item.setResultadoFinal(false);
					} else {
						/*
						 * if (t.getFactorForma() == null) {
						 * item.getNullFactorForma().add(t.getCodigoArbol());
						 * item.setAlertResultadoFinal(false);
						 * }
						 * if (t.getDap() != null) {
						 * if (t.getDap() > 200) {
						 * item.getDapMayores().add(t.getCodigoArbol());
						 * item.setAlertResultadoFinal(false);
						 * }
						 * } else {
						 * item.getNullDap().add(t.getCodigoArbol());
						 * item.setResultadoFinal(false);
						 * }
						 * if (t.getAlturaComercial() != null) {
						 * if (t.getAlturaComercial() > 35) {
						 * item.getAlturaComercialmayores().add(t.getCodigoArbol());
						 * item.setAlertResultadoFinal(false);
						 * }
						 * } else {
						 * item.getNullAlturacomercial().add(t.getCodigoArbol());
						 * item.setResultadoFinal(false);
						 * }
						 * if (t.getDap() != null) {
						 * if (t.getDap() < t.getDmc()
						 * && ((t.getCondicionArbol().equals("A"))
						 * || (t.getCondicionArbol().equals("S")))) {
						 * item.getMenoresDeDmc().add(t.getCodigoArbol());
						 * item.setResultadoFinal(false);
						 * }
						 * }
						 */
					}
					if (geometriaOrdenamiento.intersects(t.getGeometria().getGeometria().buffer(0.001)) == false) {
						item.getResultadosInterseccionOrdenamiento().add(t.getCodigoArbol());
						listaInterseccionOrdenamiento.add(false);
					} else {
						listaInterseccionOrdenamiento.add(true);
					}
				}

				if (item.getCodigosRepetidos().size() > 0) {
					resultado.setSuccess(false);
				}
				if (item.getCoordenadasRepetidos().size() > 0) {
					resultado.setSuccess(false);
				} else {
					if (item.getResultadosInterseccionUMF().size() > 0) {
						resultado.setMessage("Los registros ingresados no se intersectan con el área UMF");
						resultado.setSuccess(false);
					} else {
						if (listaInterseccionOrdenamiento.stream().filter(p -> p.equals(false)).count() > 0) {
							item.setResultadoFinal(false);
						} else if (listaInterseccionOrdenamiento.stream().filter(p -> p.equals(true)).count() == 0) {
							resultado.setMessage("Ninguno de los registros se intersectan con el área de "
									+ descripcionMensaje + "");
							resultado.setSuccess(false);
						} else {
							item.setResultadoFinal(true);
							resultado.setSuccess(true);
						}
					}
				}
			} else {
				resultado.setMessage("No se encontró áreas de categoría de ordenamiento.");
				resultado.setSuccess(false);
				item.setResultadoFinal(false);
			}
			if (detalle.size() == 0) {
				resultado.setMessage(
						"No se puedo leer ningún registro, revise cada columna que contenga los datos necesarios.");
				resultado.setSuccess(false);
			}
			resultado.setData(item);
		} catch (Exception ex) {
			log.error("validarExcelDema", ex);
			resultado.setSuccess(false);
			resultado.setMessage("Ocurrió un error al validar la información del excel.");
			return resultado;
		}
		return resultado;
	}

	private Boolean codigoRepetidoDema(String codigo,
			List<InventarioForestalEntity.InventarioForestalDetalleEntity> registros) {
		Boolean codigoRepetido = false;
		Integer contadorCodigo = 0;
		for (InventarioForestalEntity.InventarioForestalDetalleEntity r : registros) {
			if (r.getCodigoArbol().equals(codigo)) {
				contadorCodigo = contadorCodigo + 1;
				r.setContadorCodigo(contadorCodigo);
				if (r.getContadorCodigo() > 1) {
					codigoRepetido = true;
					return codigoRepetido;
				}
			}
		}
		return codigoRepetido;
	}

	private Boolean coordenadaRepetidoDema(String codigo,
			List<InventarioForestalEntity.InventarioForestalDetalleEntity> registros) {
		Boolean codigoRepetido = false;
		Integer contadorCodigo = 0;
		for (InventarioForestalEntity.InventarioForestalDetalleEntity r : registros) {
			if ((r.getZona() + "-" + r.getX() + "-" + r.getY()).equals(codigo)) {
				contadorCodigo = contadorCodigo + 1;
				r.setContadorCodigo(contadorCodigo);
				if (r.getContadorCodigo() > 1) {
					codigoRepetido = true;
					return codigoRepetido;
				}
			}
		}
		return codigoRepetido;
	}

	public ResultClassEntity importarCensoExcelPMFI(MultipartFile file, EspacialRequest dto, String tipodocumento,
			String codigoruta, String codigotipo, String tipoPlan, String token) {
		InventarioForestalEntity item = new InventarioForestalEntity();

		InventarioForestalEntity.InventarioForestalDetalleEntity detalle;

		ResultClassEntity respuesta = new ResultClassEntity();

		int filaCelda = 1;
		TransactionDefinition definition = null;
		TransactionStatus status = null;
		try {

			File_Util fl = new File_Util();
			int fila = 0;
			boolean validate = false;
			String nombreHoja = "Censo";
			Integer idUsuarioRegistroWeb = 0;
			int numeroFila = 2;
			List<ArrayList<String>> listaExcel = fl.getExcelOne(file, nombreHoja, numeroFila, 1);
			java.text.DateFormat fecha = new java.text.SimpleDateFormat("yyyyMMddHHmmss");
			String codigofecha = "" + fecha.format(new java.util.Date());
			String mensaje = "";

			GeometryFactory gf = new GeometryFactory();
			int sridBd = InventarioCensoForestalDetalleServiceImpl.SRIDBD;

			ResultClassEntity resultCities = planManejoService.validarcitePorPlanManejo(dto.getIdPlanManejo(), token);
			for (ArrayList obj : listaExcel) {
				fila++;
				int registro = (fila++) + 1;
				if (obj.size() == 0)
					break;
				if (obj.get(0) == null || obj.get(0).equals("")) {
					mensaje = String.format("No se encontró información en el registro Nro  %s de la Columna N°",
							registro);
					break;
				}
				if (obj.get(5) == null || obj.get(5).equals("")) {
					mensaje = String.format(
							"No se encontró información en el registro Nro  %s de la Columna Nº Arbol/ Individuo",
							registro);
					break;
				}
				if (obj.get(5) == null || obj.get(5).equals("")) {
					mensaje = String.format(
							"No se encontró información en el registro Nro  %s de la Columna Nº Arbol/ Individuo",
							registro);
					break;
				}
				if (obj.get(8) == null || obj.get(8).equals("")) {
					mensaje = String.format(
							"No se encontró información en el registro Nro  %s de la Columna Nombre Científico/ especie",
							registro);
					break;
				}
				if (obj.get(14) == null || obj.get(14).equals("")) {
					mensaje = String.format("No se encontró información en el registro Nro  %s de la Columna DMC",
							registro);
					break;
				}
				if (obj.get(16) == null || obj.get(16).equals("")) {
					mensaje = String.format("No se encontró información en el registro Nro  %s de la Columna DAP (cm)",
							registro);
					break;
				}
				if (obj.get(17) == null || obj.get(17).equals("")) {
					mensaje = String.format(
							"No se encontró información en el registro Nro  %s de la Columna Altura Comercial (m)",
							registro);
					break;
				}
				if (obj.get(18) == null || obj.get(18).equals("")) {
					mensaje = String.format(
							"No se encontró información en el registro Nro  %s de la Columna Factor de Forma",
							registro);
					break;
				}
				if (obj.get(20) == null || obj.get(20).equals("")) {
					mensaje = String.format(
							"No se encontró información en el registro Nro  %s de la Columna ID Calidad de Fuste",
							registro);
					break;
				}
				if (obj.get(21) == null || obj.get(21).equals("")) {
					mensaje = String.format(
							"No se encontró información en el registro Nro  %s de la Columna Calidad de Fuste",
							registro);
					break;
				}
				if (obj.get(22) == null || obj.get(22).equals("")) {
					mensaje = String.format(
							"No se encontró información en el registro Nro  %s de la Columna ID Estado fitoanitario",
							registro);
					break;
				}
				if (obj.get(23) == null || obj.get(23).equals("")) {
					mensaje = String.format(
							"No se encontró información en el registro Nro  %s de la Columna Estado Fitosanitario",
							registro);
					break;
				}
				if (obj.get(24) == null || obj.get(24).equals("")) {
					mensaje = String.format(
							"No se encontró información en el registro Nro  %s de la Columna ID Condición/ Tipo de árbol",
							registro);
					break;
				}
				if (obj.get(25) == null || obj.get(25).equals("")) {
					mensaje = String.format(
							"No se encontró información en el registro Nro  %s de la Columna Condición/ Tipo de árbol",
							registro);
					break;
				}
				if (obj.get(26) == null || obj.get(26).equals("")) {
					mensaje = String.format("No se encontró información en el registro Nro  %s de la Columna Este / X",
							registro);
					break;
				}
				if (obj.get(27) == null || obj.get(27).equals("")) {
					mensaje = String.format("No se encontró información en el registro Nro  %s de la Columna Norte / Y",
							registro);
					break;
				}
				if (obj.get(28) == null || obj.get(28).equals("")) {
					mensaje = String.format("No se encontró información en el registro Nro  %s de la Columna Zona UTM",
							registro);
					break;
				}
				/*
				 * if (obj.get(2) == null || obj.get(2).equals(""))
				 * break;
				 */
				String nombre = obj.get(5).toString();
				boolean validar = obj.get(5).toString().contains("cedro");
				List<String> listaCites = new ArrayList<>();
				listaCites.add("cedro");
				listaCites.add("kanu");
				listaCites.add("seetrú");
				listaCites.add("aguano");
				listaCites.add("caoba");
				listaCites.add("ebano");
				listaCites.add("mara");
				listaCites.add("mahogani");
				listaCites.add("pasich");
				if (resultCities.getCodigo() == 0) {
					for (String cite : listaCites) {
						if (obj.get(5).toString().contains(cite)) {
							respuesta.setSuccess(false);
							respuesta.setMessage("No está permitido el aprovechamiento de Especies CITES");
							return respuesta;
						}
					}
				}

				detalle = new InventarioForestalEntity.InventarioForestalDetalleEntity();
				detalle.setIdParcela(("" + obj.get(2)).isEmpty() ? null
						: Integer.parseInt(detalle.cadenaRetificadaEnteros("" + obj.get(2))));
				detalle.setParcela(
						("" + obj.get(2)).isEmpty() ? null : detalle.cadenaRetificadaEnteros("" + obj.get(2)));
				detalle.setUnidadTrabajo(("" + obj.get(3)).isEmpty() ? null : "" + obj.get(3));
				detalle.setTipoRecurso(("" + codigotipo).isEmpty() ? null : "" + codigotipo);
				detalle.setFaja(("" + obj.get(4)).isEmpty() ? null : "" + obj.get(4));
				detalle.setNumeroArbol(("" + obj.get(5)).isEmpty() ? null : "" + obj.get(5));
				detalle.setCodigoArbol(("" + obj.get(6)).isEmpty() ? null : "" + obj.get(6));
				detalle.setCodigoArbolMc(("" + obj.get(7)).isEmpty() ? null : "" + obj.get(7));
				detalle.setNombreCientifico(("" + obj.get(8)).isEmpty() ? null : "" + obj.get(8));
				detalle.setIdNombreCientifico(("" + obj.get(9)).isEmpty() ? null
						: Integer.parseInt(detalle.cadenaRetificadaEnteros("" + obj.get(9))));
				detalle.setNombreComun(("" + obj.get(10)).isEmpty() ? null : "" + obj.get(10));
				detalle.setIdNombreComun(("" + obj.get(11)).isEmpty() ? null
						: Integer.parseInt(detalle.cadenaRetificadaEnteros("" + obj.get(11))));
				detalle.setNombreNativo(("" + obj.get(12)).isEmpty() ? null : "" + obj.get(12));
				detalle.setFamilia(("" + obj.get(13)).isEmpty() ? null : "" + obj.get(13));
				detalle.setDmc(("" + obj.get(14)).isEmpty() ? null : Double.parseDouble("" + obj.get(14)));
				detalle.setNombreComercial(("" + obj.get(15)).isEmpty() ? null : "" + obj.get(15));
				detalle.setDap(("" + obj.get(16)).isEmpty() ? null : Double.parseDouble("" + obj.get(16)));// Double.parseDouble(""+obj.get(18))
				detalle.setAlturaComercial(("" + obj.get(17)).isEmpty() ? null : Double.parseDouble("" + obj.get(17)));
				detalle.setFactorForma(("" + obj.get(18)).isEmpty() ? null : Double.parseDouble("" + obj.get(18)));
				detalle.setVolumen(("" + obj.get(19)).isEmpty() ? null : Double.parseDouble("" + obj.get(19)));
				detalle.setCodigoCalidadFuste(("" + obj.get(20)).isEmpty() ? null : "" + obj.get(20));
				detalle.setCalidadFuste(("" + obj.get(21)).isEmpty() ? null : "" + obj.get(21));
				detalle.setCodigoEstadoFitoSanitario(("" + obj.get(22)).isEmpty() ? null : "" + obj.get(22));
				detalle.setEstadoFitoSanitario(("" + obj.get(23)).isEmpty() ? null : "" + obj.get(23));
				detalle.setIdCondicionArbol(("" + obj.get(24)).isEmpty() ? null
						: Integer.parseInt(detalle.cadenaRetificadaEnteros("" + obj.get(24))));
				detalle.setCondicionArbol(("" + obj.get(25)).isEmpty() ? null : "" + obj.get(25));
				detalle.setX(("" + obj.get(26)).isEmpty() ? null : Double.parseDouble("" + obj.get(26)));
				detalle.setY(("" + obj.get(27)).isEmpty() ? null : Double.parseDouble("" + obj.get(27)));
				Double zona = Double.parseDouble("" + obj.get(28));
				detalle.setZona(("" + obj.get(28)).isEmpty() ? null : "" + zona.intValue());
				if (obj.size() == 30) {
					detalle.setDescripcion(("" + obj.get(29)).isEmpty() ? null : "" + obj.get(29));
				} else {
					detalle.setDescripcion(null);
				}
				detalle.setVolumen(null);
				detalle.setAreaBasal(null);
				detalle.setAreaArboles(null);
				detalle.setIdUsuario(item.getIdUsuario());

				int srid = detalle.getSridOriginal();
				Point punto = gf.createPoint(new CoordinateXY(detalle.getX(), detalle.getY()));
				punto.setSRID(srid);
				Geometry geometria = Projector.execute(punto, sridBd);

				PropertyMap propiedades = new PropertyMap();
				propiedades.put("srid", sridBd);
				propiedades.put("sridOriginal", srid);
				propiedades.put("area", 0);
				propiedades.put("condicion", detalle.getCondicionArbol());

				detalle.setVolumen(0.7854 * Math.pow(detalle.getDap() / 100, 2) * detalle.getAlturaComercial()
						* detalle.getFactorForma());
				detalle.getGeometria().setTipoCapa(dto.getTipoGeometria());
				detalle.getGeometria().setNombre(dto.getNombre());
				detalle.getGeometria().setColor(dto.getColor());
				detalle.getGeometria().setPropiedades(propiedades);
				detalle.getGeometria().setSridOriginal(srid);
				detalle.getGeometria().setArea(0D);
				detalle.getGeometria().setGeometria(geometria);
				detalle.setIdUsuario(dto.getIdUsuario());
				item.getDetalles().add(detalle);
				filaCelda++;
			}

			if (mensaje.equals("")) {
				ResultClassEntity resultadoValidacion = this.validarCensoExcelPMFI(dto.getIdPlanManejo(), tipoPlan,
						item.getDetalles());
				if (resultadoValidacion.getSuccess() == true) {
					if (validate == false && item.getDetalles().size() > 0) {
						respuesta = archivoService.registrarArchivoGeneralCod(file, item.getIdUsuario(), tipodocumento,
								codigoruta);
						if (respuesta.getSuccess()) {
							PGMFArchivoEntity archivo = new PGMFArchivoEntity();
							archivo.setCodigoTipoPGMF(tipoPlan);
							archivo.setIdPlanManejo(dto.getIdPlanManejo());
							archivo.setIdArchivo(respuesta.getCodigo());
							archivo.setIdUsuarioRegistro(item.getIdUsuario());
							ResultClassEntity<PGMFArchivoEntity> result = repoarchivo
									.registrarPlanManejoArchivo(archivo);
						}
						InventarioForestalEntity censo = new InventarioForestalEntity();
						if (respuesta.getSuccess()) {
							censo.setIdArchivo(respuesta.getCodigo());
						} else {
							censo.setIdArchivo(0);
						}
						censo.setId(0);
						censo.setCorrelativo(tipoPlan);
						censo.getPlanManejo().setId(dto.getIdPlanManejo());
						censo.setTipoRegistro("TCENCEN");
						censo.setIdUsuario(item.getIdUsuario());
						censo.setMetodologiaCarga('P');

						long cantidadRegistrados = 0;
						definition = new DefaultTransactionDefinition();
						status = this.transactionManager.getTransaction(definition);
						DMLEntity respuesta2 = this.repositorio.inac(this.dataSource, censo);
						respuesta2 = this.repositorio.insertarDetalleLote2DEMA(this.dataSource, respuesta2.getId(),
								item.getDetalles(), codigotipo);
						cantidadRegistrados = Arrays.stream(respuesta2.getIds()).boxed().collect(Collectors.toList())
								.stream()
								.filter(t -> t == 1).count();
						if (cantidadRegistrados == item.getDetalles().size())
							this.transactionManager.commit(status);
						else
							this.transactionManager.rollback(status);
						if (cantidadRegistrados == item.getDetalles().size()) {
							if (mensaje.equals("")) {
								mensaje = "El censo se registró correctamente.";
							} else {
								mensaje = "El censo se registró correctamente, con las siguientes alertas; " + mensaje;
							}
							respuesta.setData(resultadoValidacion.getData());
							respuesta.setSuccess(true);
							respuesta.setMessage(mensaje);
						} else {
							respuesta.setSuccess(false);
							respuesta.setMessage("No se pudo registrar el censo");
						}
					} else {
						respuesta.setSuccess(false);
						respuesta.setMessage("Ocurrió un error al verficar la plantilla, revise y vuelva a cargar.");
					}
				} else {
					respuesta.setData(resultadoValidacion.getData());
					respuesta.setSuccess(false);
					respuesta.setMessage(resultadoValidacion.getMessage());
				}
			} else {
				respuesta.setSuccess(false);
				respuesta.setMessage(mensaje);
			}

		} catch (Exception e) {
			respuesta.setSuccess(false);
			respuesta.setMessage("Ocurrió un error al cargar la data, revise la información del excel.");
			log.error(e);
			if (this.transactionManager != null) {
				if (status != null)
					this.transactionManager.rollback(status);
			}
		}
		return respuesta;
	}

	private ResultClassEntity validarCensoExcelPMFI(Integer idPlanManejo, String tipoPlan,
			List<InventarioForestalEntity.InventarioForestalDetalleEntity> detalle) {
		InventarioCensoForestalValidarRequest item = new InventarioCensoForestalValidarRequest();
		item.setResultadosInterseccionOrdenamiento(new ArrayList<>());
		item.setResultadosInterseccionUMF(new ArrayList<>());
		item.setCodigosRepetidos(new ArrayList<>());
		item.setCoordenadasRepetidos(new ArrayList<>());
		item.setNullFactorForma(new ArrayList<>());
		item.setDapMayores(new ArrayList<>());
		item.setDapMayoresAlerta(new ArrayList<>());
		item.setNullDap(new ArrayList<>());
		item.setNullAlturacomercial(new ArrayList<>());
		item.setAlturaComercialmayoresAlerta(new ArrayList<>());
		item.setAlturaComercialmayores(new ArrayList<>());
		item.setMenoresDeDmc(new ArrayList<>());
		item.setCoordenadasRepetidos(new ArrayList<>());
		item.setCodigosRepetidos(new ArrayList<>());

		ResultClassEntity resultado = new ResultClassEntity<>();
		resultado.setSuccess(true);
		item.setResultadoFinal(true);
		int sridBd = InventarioCensoForestalServiceImpl.SRIDBD;
		try {

			GeometryFactory gf = new GeometryFactory();
			/* Inicio - Obtener las geometrias de UMF */
			GeometriaEspacialRequest requestGeometriaRequest = new GeometriaEspacialRequest();
			requestGeometriaRequest.setIdPlanManejo(idPlanManejo);
			requestGeometriaRequest.setTipoGeometria("TPAREAUMF");
			List<pe.gob.serfor.mcsniffs.entity.planmanejo.PlanManejoGeometriaEntity> itemsUMF = this.repositorioPlanManejoGeometria
					.encontrarGeometrias(this.dataSource, requestGeometriaRequest);
			Geometry unirGeometria = null;
			Geometry geometriaUMF = null;
			if (itemsUMF.size() > 0) {
				for (pe.gob.serfor.mcsniffs.entity.planmanejo.PlanManejoGeometriaEntity itemUMF : itemsUMF) {
					unirGeometria = unirGeometria == null ? itemUMF.getGeometria().getGeometria()
							: unirGeometria.union(itemUMF.getGeometria().getGeometria().buffer(0));
				}
				if (itemsUMF.size() > 0) {
					unirGeometria.setSRID(itemsUMF.get(0).getGeometria().getGeometria().getSRID());
				}

				geometriaUMF = Projector.execute(unirGeometria, sridBd);
				geometriaUMF = geometriaUMF.buffer(0);
				geometriaUMF.setSRID(sridBd);

			} else {
				item.setResultadoFinal(false);
				resultado.setSuccess(false);
				resultado.setMessage("No se encontró el área UMF.");
				return resultado;
			}

			/* fin - ItemsUMF */
			Geometry geometriaParcela = null;
			if (detalle.get(0).getParcela() == null) {
				GeometriaEspacialRequest requestGeometriaRequestParc = new GeometriaEspacialRequest();
				requestGeometriaRequestParc.setIdPlanManejo(idPlanManejo);
				requestGeometriaRequestParc.setTipoGeometria("TPPARC");
				List<pe.gob.serfor.mcsniffs.entity.planmanejo.PlanManejoGeometriaEntity> itemsParcela = this.repositorioPlanManejoGeometria
						.encontrarGeometrias(this.dataSource, requestGeometriaRequestParc);
				Geometry unirGeometriaParcela = null;
				if (itemsParcela.size() > 0) {
					for (pe.gob.serfor.mcsniffs.entity.planmanejo.PlanManejoGeometriaEntity itemPC : itemsParcela) {
						unirGeometriaParcela = unirGeometriaParcela == null ? itemPC.getGeometria().getGeometria()
								: unirGeometriaParcela.union(itemPC.getGeometria().getGeometria().buffer(0));
					}
					if (itemsParcela.size() > 0) {
						unirGeometriaParcela.setSRID(itemsParcela.get(0).getGeometria().getGeometria().getSRID());
					}

					geometriaParcela = Projector.execute(unirGeometriaParcela, sridBd);
					geometriaParcela = geometriaParcela.buffer(0);
					geometriaParcela.setSRID(sridBd);
				}
			}
			/* Inicio - Obtener las geometrias de Parcelas */

			/* fin - ItemsParcela */
			/*
			 * Inicio - Obtener las geometrias de ordenamiento y convertir en multipoligonos
			 */

			String descripcionMensaje = "Categoría de ordenamiento";

			GeometriaEspacialRequest request = new GeometriaEspacialRequest();
			request.setIdPlanManejo(idPlanManejo);
			request.setTipoGeometria("TPORD");
			List<pe.gob.serfor.mcsniffs.entity.planmanejo.PlanManejoGeometriaEntity> itemsOrdenamiento = repositorioPlanManejoGeometria
					.encontrarGeometriasOrdenamiento(this.dataSource, request);
			Geometry unirGeometriaOrd = null;
			if (itemsOrdenamiento.size() > 0) {
				for (pe.gob.serfor.mcsniffs.entity.planmanejo.PlanManejoGeometriaEntity itemOrden : itemsOrdenamiento) {
					unirGeometriaOrd = unirGeometriaOrd == null ? itemOrden.getGeometria().getGeometria()
							: unirGeometriaOrd.union(itemOrden.getGeometria().getGeometria().buffer(0));
				}
				if (itemsOrdenamiento.size() > 0) {
					unirGeometriaOrd.setSRID(itemsOrdenamiento.get(0).getGeometria().getGeometria().getSRID());
				}
				Geometry geometriaOrdenamiento = Projector.execute(unirGeometriaOrd, sridBd);
				geometriaOrdenamiento = geometriaOrdenamiento.buffer(0);
				geometriaOrdenamiento.setSRID(sridBd);
				/* fin - */

				Geometry geometriaIntetsectado = null;

				if (geometriaParcela == null) {
					geometriaIntetsectado = geometriaUMF.intersection(geometriaOrdenamiento.buffer(0.001));
				} else {
					geometriaIntetsectado = geometriaParcela.intersection(geometriaOrdenamiento).buffer(0.001);
				}
				geometriaIntetsectado.setSRID(sridBd);

				List<Boolean> listaInterseccionOrdenamiento = new ArrayList<>();
				for (InventarioForestalEntity.InventarioForestalDetalleEntity t : detalle) {
					if (this.codigoRepetidoDema(t.getCodigoArbol(), detalle)) {
						item.getCodigosRepetidos().add(t.getCodigoArbol());
						item.setResultadoFinal(false);
					}

					if (this.coordenadaRepetidoDema(t.getZona() + "-" + t.getX() + "-" + t.getY(), detalle)) {
						item.getCoordenadasRepetidos().add(t.getCodigoArbol());
						item.setResultadoFinal(false);
					}
					if (geometriaUMF.intersects(t.getGeometria().getGeometria().buffer(0.001)) == false) {
						item.getResultadosInterseccionUMF().add(t.getCodigoArbol());
						item.setResultadoFinal(false);
					} else {

						if (t.getFactorForma() == null) {
							item.getNullFactorForma().add(t.getCodigoArbol());
							item.setAlertResultadoFinal(false);
						}
						if (t.getDap() != null) {
							if (t.getDap() > 500) {
								item.getDapMayores().add(t.getCodigoArbol());
								item.setResultadoFinal(false);
							} else if (t.getDap() >= 400 && t.getDap() <= 500) {
								item.getDapMayoresAlerta().add(t.getCodigoArbol());
								item.setAlertResultadoFinal(true);
							}
						} else {
							item.getNullDap().add(t.getCodigoArbol());
							item.setResultadoFinal(false);
						}
						if (t.getAlturaComercial() != null) {
							if (t.getAlturaComercial() > 50) {
								item.getAlturaComercialmayores().add(t.getCodigoArbol());
								item.setResultadoFinal(false);
							} else if (t.getAlturaComercial() >= 40 && t.getAlturaComercial() <= 50) {
								item.getAlturaComercialmayoresAlerta().add(t.getCodigoArbol());
								item.setAlertResultadoFinal(true);
							}
						} else {
							item.getNullAlturacomercial().add(t.getCodigoArbol());
							item.setResultadoFinal(false);
						}
						if (t.getDap() != null) {
							if (t.getDap() < t.getDmc()
									&& ((t.getCondicionArbol().equals("A"))
											|| (t.getCondicionArbol().equals("S")))) {
								item.getMenoresDeDmc().add(t.getCodigoArbol());
								item.setResultadoFinal(false);
							}
						}

					}
					if (item.getResultadoFinal() == true) {
						if (geometriaIntetsectado.intersects(t.getGeometria().getGeometria().buffer(0.001)) == false) {
							item.getResultadosInterseccionOrdenamiento().add(t.getCodigoArbol());
							listaInterseccionOrdenamiento.add(false);
						} else {
							listaInterseccionOrdenamiento.add(true);
						}
					}
				}

				if (item.getMenoresDeDmc().size() > 0) {
					resultado.setSuccess(false);
				}
				if (item.getAlturaComercialmayores().size() > 0) {
					resultado.setSuccess(false);
				}
				if (item.getDapMayores().size() > 0) {
					resultado.setSuccess(false);
				}
				if (item.getCodigosRepetidos().size() > 0) {
					resultado.setSuccess(false);
				}
				if (item.getCoordenadasRepetidos().size() > 0) {
					resultado.setSuccess(false);
				}
				if (resultado.getSuccess() == true) {
					if (item.getResultadosInterseccionUMF().size() > 0) {
						resultado.setMessage("Los registros ingresados no se intersectan con el área UMF");
						resultado.setSuccess(false);
					} else {
						if (listaInterseccionOrdenamiento.stream().filter(p -> p.equals(false)).count() > 0) {
							item.setResultadoFinal(false);
						} else if (listaInterseccionOrdenamiento.stream().filter(p -> p.equals(true))
								.count() == 0) {
							resultado.setMessage("Ninguno de los registros se intersectan con el área de "
									+ descripcionMensaje + "");
							resultado.setSuccess(false);
							return resultado;
						} else {
							item.setResultadoFinal(true);
							resultado.setSuccess(true);
						}
					}
				}
			} else {
				resultado.setMessage("No se encontró áreas de categoría de ordenamiento.");
				resultado.setSuccess(false);
				item.setResultadoFinal(false);
			}
			if (detalle.size() == 0) {
				resultado.setMessage(
						"No se puedo leer ningún registro, revise cada columna que contenga los datos necesarios.");
				resultado.setSuccess(false);
			}
			resultado.setData(item);
		} catch (Exception ex) {
			log.error("validarExcelDema", ex);
			resultado.setSuccess(false);
			resultado.setMessage("Ocurrió un error al validar la información del excel.");
			return resultado;
		}
		return resultado;
	}

	@Override
	public ResultClassEntity<?> actualizarObservacion(List<InventarioCensoForestalObervacionRequest> dto) {
		ResultClassEntity resultado = new ResultClassEntity<>();
		resultado.setSuccess(true);
		TransactionDefinition definition = null;
		TransactionStatus status = null;
		try {
			definition = new DefaultTransactionDefinition();
			status = this.transactionManager.getTransaction(definition);
			InventarioForestalEntity.InventarioForestalDetalleEntity[] items = BaseEntity.fromList(dto);
			for (InventarioForestalEntity.InventarioForestalDetalleEntity item : items) {
				this.repositorio.actualizarObservacion(this.dataSource, item);
			}
			this.transactionManager.commit(status);
			resultado.setSuccess(true);
			resultado.setMessage("Se ha actualizado correctamente");
		} catch (Exception ex) {
			log.error("actualizarObservacion", ex);
			resultado.setSuccess(false);
			resultado.setMessage("Ocurrió un error");
			if (this.transactionManager != null) {
				if (status != null)
					this.transactionManager.rollback(status);
			}
		}
		return resultado;
	}

	@Override
	public ResultClassEntity validarImportarPMFI(MultipartFile file, EspacialRequest dto, InventarioCensoForestalValidarRequest validacionDto) {

		InventarioForestalEntity item = new InventarioForestalEntity();
		InventarioForestalEntity.InventarioForestalDetalleEntity detalle;

		ResultClassEntity respuesta = new ResultClassEntity();
		String tipoDocumento = "TDOCCENSO";
		String codigo = "RUTCACONPGMF";
		int filaCelda = 1;
		TransactionDefinition definition = null;
		TransactionStatus status = null;

		validacionDto.setResultadoFinal(true);
		validacionDto.setResultadosInterseccionOrdenamiento(new ArrayList<>());
		validacionDto.setFustalesPorcentajeminimo(new ArrayList<>());
		int sridBd = InventarioCensoForestalServiceImpl.SRIDBD;
		List<Registro> registros = new ArrayList<>();

		try {

			GeometryFactory gf = new GeometryFactory();
//
//			MultiPolygon multiPoligono = gf
//					.createMultiPolygon(validacionDto.getParcelas().stream().map(t -> t.getGeometria())
//							.collect(Collectors.toList()).toArray(new Polygon[validacionDto.getParcelas().size()]));
//			multiPoligono.setSRID(validacionDto.getParcelas().get(0).getSrid());
//			Geometry geometriaParcela = Projector.execute(multiPoligono, sridBd);
//			geometriaParcela = geometriaParcela.buffer(0);
//			geometriaParcela.setSRID(sridBd);
			/*
			 * Inicio - Obtener las geometrias de ordenamiento y convertir en multipoligonos
			 */
//			GeometriaEspacialRequest request = new GeometriaEspacialRequest();
//			request.setIdPlanManejo(dto.getIdPlanManejo());
//			request.setTipoGeometria("TPORD");
//			List<pe.gob.serfor.mcsniffs.entity.planmanejo.PlanManejoGeometriaEntity> itemsOrdenamiento = repositorioPlanManejoGeometria
//					.encontrarGeometriasOrdenamientoPadre(dataSource, request);
//			if (itemsOrdenamiento.size() == 0) {
//				respuesta.setSuccess(false);
//				respuesta.setMessage("Primero cargue los ordenamientos");
//				return respuesta;
//			}
//			Geometry unirGeometria = null;
//			for (pe.gob.serfor.mcsniffs.entity.planmanejo.PlanManejoGeometriaEntity itemOrden : itemsOrdenamiento) {
//				unirGeometria = unirGeometria == null ? itemOrden.getGeometria().getGeometria()
//						: unirGeometria.union(itemOrden.getGeometria().getGeometria().buffer(0));
//			}
//			if (itemsOrdenamiento.size() > 0) {
//				unirGeometria.setSRID(itemsOrdenamiento.get(0).getGeometria().getGeometria().getSRID());
//			}
			// MultiPolygon multiPoligonoOrdenamiento =
			// gf.createMultiPolygon(itemsOrdenamiento.stream().map(t ->
			// t.getGeometria().getGeometria()).collect(Collectors.toList()).toArray(new
			// Polygon[itemsOrdenamiento.size()]));
			// multiPoligonoOrdenamiento.setSRID(itemsOrdenamiento.get(0).getGeometria().getGeometria().getSRID());
//			Geometry geometriaOrdenamiento = Projector.execute(unirGeometria, sridBd);
//			geometriaOrdenamiento = geometriaOrdenamiento.buffer(0);
//			geometriaOrdenamiento.setSRID(sridBd);
			/* fin - */
//			for (InventarioCensoForestalValidarRequest.Parcela t : validacionDto.getParcelas()) {
//				t.getGeometria().setSRID(geometriaParcela.getSRID());
//			}
//			List<String> itemsParcelas = validacionDto.getParcelas().stream().map(t -> t.getNumero())
//					.collect(Collectors.toList());

			respuesta = archivoService.registrarArchivoGeneralCod(file, item.getIdUsuario(), tipoDocumento, codigo);
			respuesta.setSuccess(true);


			//archivo

			File_Util fl = new File_Util();
			int fila = 0;
			boolean validate = false;
			String nombreHoja = "Censo";
			Integer idUsuarioRegistroWeb = 0;
			int numeroFila = 2;
			List<ArrayList<String>> listaExcel = fl.getExcelOne(file, nombreHoja, numeroFila, 1);
			java.text.DateFormat fecha = new java.text.SimpleDateFormat("yyyyMMddHHmmss");
			String codigofecha = "" + fecha.format(new java.util.Date());
			String mensaje = "";
			InventarioForestalEntity censo = new InventarioForestalEntity();
			if (respuesta.getSuccess()) {
				censo.setIdArchivo(respuesta.getCodigo());
			} else {
				censo.setIdArchivo(0);
			}
			censo.setId(0);
			censo.setCorrelativo(dto.getTipoPlan());
			censo.getPlanManejo().setId(dto.getIdPlanManejo());
			censo.setTipoRegistro("TCENCEN");// TCENINV
			censo.setIdUsuario(item.getIdUsuario());
			censo.setMetodologiaCarga('P');

			// GeometryFactory gf = new GeometryFactory();
			// int sridBd = InventarioCensoForestalDetalleServiceImpl.SRIDBD;
			List<ResumenCenso> resumenCensos = new ArrayList<>();
			List<Boolean> listaInterseccionOrdenamiento = new ArrayList<>();
			for (ArrayList obj : listaExcel) {

				fila++;
				if (obj.get(0) == null || obj.get(0).equals(""))
					break;
				if (obj.get(2) == null || obj.get(2).equals(""))
					break;

				detalle = new InventarioForestalEntity.InventarioForestalDetalleEntity();
				detalle.setParcela(("" + obj.get(2)).isEmpty() ? null : detalle.corrigeEntero("" + obj.get(2)));
				detalle.setUnidadTrabajo(("" + obj.get(3)).isEmpty() ? null : "" + obj.get(3));
				// : Integer.parseInt(
				// detalle.cadenaRetificadaEnteros("" + obj.get(3))));
				detalle.setFaja(("" + obj.get(4)).isEmpty() ? null : detalle.corrigeEntero("" + obj.get(4)));
				// : Integer.parseInt(detalle
				// .cadenaRetificadaEnteros("" + obj.get(4))));
				detalle.setNumeroArbol(("" + obj.get(5)).isEmpty() ? null : detalle.corrigeEntero("" + obj.get(5)));
				detalle.setCodigoArbol(("" + obj.get(6)).isEmpty() ? null : "" + obj.get(6));/** add **/
				detalle.setCodigoArbolMc(("" + obj.get(7)).isEmpty() ? null : "" + obj.get(7));/** add **/
				detalle.setNombreCientifico(("" + obj.get(8)).isEmpty() ? null : "" + obj.get(8));
				detalle.setIdNombreCientifico(("" + obj.get(9)).isEmpty() ? null
						: Integer.parseInt(detalle.cadenaRetificadaEnteros("" + obj.get(9))));
				detalle.setNombreComun(("" + obj.get(10)).isEmpty() ? null : "" + obj.get(10));
				detalle.setIdNombreComun(("" + obj.get(11)).isEmpty() ? null
						: Integer.parseInt(detalle.cadenaRetificadaEnteros("" + obj.get(11))));
				detalle.setNombreNativo(("" + obj.get(12)).isEmpty() ? null : "" + obj.get(12));
				detalle.setFamilia(("" + obj.get(13)).isEmpty() ? null : "" + obj.get(13));
				detalle.setDmc(("" + obj.get(14)).isEmpty() ? null : Double.parseDouble("" + obj.get(14)));
				detalle.setNombreComercial(("" + obj.get(15)).isEmpty() ? null : "" + obj.get(15));
				detalle.setDap(("" + obj.get(16)).isEmpty() ? null : Double.parseDouble("" + obj.get(16)));// Double.parseDouble(""+obj.get(18))
				detalle.setAlturaComercial(("" + obj.get(17)).isEmpty() ? null : Double.parseDouble("" + obj.get(17)));
				detalle.setFactorForma(("" + obj.get(18)).isEmpty() ? null : Double.parseDouble("" + obj.get(18)));
				detalle.setVolumen(("" + obj.get(19)).isEmpty() ? null : Double.parseDouble("" + obj.get(19)));
				detalle.setCodigoCalidadFuste(
						("" + obj.get(20)).isEmpty() ? null : detalle.corrigeEntero("" + obj.get(20)));
				detalle.setCalidadFuste(("" + obj.get(21)).isEmpty() ? null : "" + obj.get(21));
				detalle.setCodigoEstadoFitoSanitario(
						("" + obj.get(22)).isEmpty() ? null : detalle.corrigeEntero("" + obj.get(22)));
				detalle.setEstadoFitoSanitario(("" + obj.get(23)).isEmpty() ? null : "" + obj.get(23));
				detalle.setIdCondicionArbol(("" + obj.get(24)).isEmpty() ? null
						: Integer.parseInt(detalle.cadenaRetificadaEnteros("" + obj.get(24))));
				detalle.setCondicionArbol(("" + obj.get(25)).isEmpty() ? null : "" + obj.get(25));
				detalle.setX(("" + obj.get(26)).isEmpty() ? null : Double.parseDouble("" + obj.get(26)));
				detalle.setY(("" + obj.get(27)).isEmpty() ? null : Double.parseDouble("" + obj.get(27)));
				// Integer zona = Integer.parseInt("" + obj.get(28));
				Double zona = Double.parseDouble("" + obj.get(28));
				detalle.setZona(("" + obj.get(28)).isEmpty() ? null : "" + zona.intValue());
				if (obj.size() == 30) {
					detalle.setDescripcion(("" + obj.get(29)).isEmpty() ? null : "" + obj.get(29));
				} else {
					detalle.setDescripcion(null);
				}
				detalle.setVolumen(null);
				// Double areaBasal = 0.7854 * detalle.getDap();
				detalle.setAreaBasal(null);
				detalle.setAreaArboles(null);
				detalle.setIdUsuario(item.getIdUsuario());

				int srid = detalle.getZona().equals("17") ? 32717
						: detalle.getZona().equals("18") ? 32718 : detalle.getZona().equals("19") ? 32719 : 0;// detalle.getSridOriginal();
				//parcela
				Point punto = gf.createPoint(new CoordinateXY(detalle.getX(), detalle.getY()));
				punto.setSRID(srid);
				Geometry geometria = Projector.execute(punto, sridBd);

				PropertyMap propiedades = new PropertyMap();
				propiedades.put("srid", sridBd);
				propiedades.put("sridOriginal", srid);
				propiedades.put("area", 0);
				propiedades.put("condicion", detalle.getCondicionArbol());

				detalle.setVolumen(0.7854 * Math.pow(detalle.getDap() / 100, 2) * detalle.getAlturaComercial()
						* detalle.getFactorForma());
				detalle.getGeometria().setTipoCapa(dto.getTipoGeometria());
				detalle.getGeometria().setNombre(dto.getNombre());
				detalle.getGeometria().setColor(dto.getColor());
				detalle.getGeometria().setPropiedades(propiedades);
				detalle.getGeometria().setSridOriginal(srid);
				detalle.getGeometria().setArea(0D);
				detalle.getGeometria().setGeometria(geometria);  // descomentar cuando tiene parcela
				detalle.setIdUsuario(dto.getIdUsuario());
				item.getDetalles().add(detalle);

				Registro registro = new Registro();
				registro.setCodigoArbol(detalle.getCodigoArbol());
				registro.setSrid(srid);
				registro.setGeometria(detalle.getGeometria().getGeometria());
				registros.add(registro);

				// INICIO VALIDACION DE CENSO
				String codigoEspecie = detalle.getIdNombreCientifico().toString()
						+ detalle.getIdNombreComun().toString();
				boolean agregado = false;
				for (ResumenCenso rc : resumenCensos) {
					if (rc.getCodigoEspecie().equals(codigoEspecie)) {
						if (detalle.getCondicionArbol().equals("A")) {
							rc.setCantidadPotencial(
									rc.getCantidadPotencial() == null ? 0 : rc.getCantidadPotencial() + 1);
						} else if (detalle.getCondicionArbol().equals("S")) {
							rc.setCantidadFustal(rc.getCantidadFustal() == null ? 0 : rc.getCantidadFustal() + 1);
						}
						agregado = true;
					}
				}

				if (!agregado) {
					ResumenCenso resumencenso = new ResumenCenso();
					resumencenso.setCodigoEspecie(codigoEspecie);
					resumencenso.setIdNombreCientifico(detalle.getIdNombreCientifico());
					resumencenso.setIdNombreComun(detalle.getIdNombreComun());
					resumencenso.setNombreCientifico(detalle.getNombreCientifico());
					resumencenso.setNombreComun(detalle.getNombreComun());
					if (detalle.getCondicionArbol().equals("A")) {
						resumencenso.setCantidadPotencial(1);
						resumencenso.setCantidadFustal(0);
					} else if (detalle.getCondicionArbol().equals("S")) {
						resumencenso.setCantidadFustal(1);
						resumencenso.setCantidadPotencial(0);
					}
					resumenCensos.add(resumencenso);
				}

				if (this.codigoRepetido(detalle.getCodigoArbol(), registros)) {
					validacionDto.getCodigosRepetidos().add(detalle.getCodigoArbol());
					validacionDto.setResultadoFinal(false);
				}
				// Integer sridArbol = srid; //detalle.getZona().equals("17") ? 32717 :
				// detalle.getZona().equals("18") ? 32718 : detalle.getZona().equals("19") ?
				// 32719 : 0;

				//parcela coordenada
//				if (this.coordenadaRepetido(srid + "-" + detalle.getX() + "-"
//						+ detalle.getY(), registros)) {
//					validacionDto.getCoordenadasRepetidos().add(detalle.getCodigoArbol());
//					validacionDto.setResultadoFinal(false);
//				}

				// registro.getGeometria().setSRID(t.getSrid());
				//parcelas
//				if (!itemsParcelas.contains(detalle.getParcela())) {
//					validacionDto.getFueraDeParcelas().add(detalle.getCodigoArbol());
//					validacionDto.setResultadoFinal(false);
//				} else if (itemsParcelas.contains(detalle.getParcela())) {
//					if (detalle.getFactorForma() == null) {
//						validacionDto.getNullFactorForma().add(detalle.getCodigoArbol());
//						validacionDto.setAlertResultadoFinal(false);
//					}
//					if (detalle.getDap() != null) {
//						if (detalle.getDap() > 500) {
//							validacionDto.getDapMayores().add(detalle.getCodigoArbol());
//							validacionDto.setResultadoFinal(false);
//						} else if (detalle.getDap() >= 400 && detalle.getDap() <= 500) {
//							validacionDto.getDapMayoresAlerta().add(detalle.getCodigoArbol());
//							validacionDto.setAlertResultadoFinal(false);
//						}
//					} else {
//						validacionDto.getNullDap().add(detalle.getCodigoArbol());
//						validacionDto.setResultadoFinal(false);
//					}
//					if (detalle.getAlturaComercial() != null) {
//						if (detalle.getAlturaComercial() > 50) {
//							validacionDto.getAlturaComercialmayores().add(detalle.getCodigoArbol());
//							validacionDto.setResultadoFinal(false);
//						} else if (detalle.getAlturaComercial() >= 40 && detalle.getAlturaComercial() <= 50) {
//							validacionDto.getAlturaComercialmayoresAlerta().add(detalle.getCodigoArbol());
//							validacionDto.setAlertResultadoFinal(false);
//						}
//					} else {
//						validacionDto.getNullAlturacomercial().add(detalle.getCodigoArbol());
//						validacionDto.setResultadoFinal(false);
//					}
//					if (detalle.getDap() != null) {
//						if (detalle.getDap() < detalle.getDmc()
//								&& ((detalle.getCondicionArbol().equals("A"))
//								|| (detalle.getCondicionArbol().equals("S")))) {
//							validacionDto.getMenoresDeDmc().add(detalle.getCodigoArbol());
//							validacionDto.setResultadoFinal(false);
//						}
//					}
//					if (geometriaParcela.intersects(detalle.getGeometria().getGeometria().buffer(0.001)) == false) {
//						validacionDto.getResultados().add(detalle.getCodigoArbol());
//						validacionDto.setResultadoFinal(false);
//					}
//					/* Validar intersección de ordenamiento (protección) */
//					if (geometriaOrdenamiento
//							.intersects(detalle.getGeometria().getGeometria().buffer(0.001)) == false) {
//						validacionDto.getResultadosInterseccionOrdenamiento().add(detalle.getCodigoArbol());
//						listaInterseccionOrdenamiento.add(false);
//					} else {
//						listaInterseccionOrdenamiento.add(true);
//					}
//				}
				// FIN VALIDACION DE CENSO

				filaCelda++;
			}

			//

			for (ResumenCenso resultadoCenso : resumenCensos) {
				if (resultadoCenso.getCantidadPotencial() == null)
					resultadoCenso.setCantidadPotencial(0);
				if (resultadoCenso.getCantidadFustal() == null)
					resultadoCenso.setCantidadFustal(0);
				if (resultadoCenso.getPorcentajeFustal() == null) {
				}
				resultadoCenso.setPorcentajeFustal(0.00);

				Integer total = resultadoCenso.getCantidadPotencial() + resultadoCenso.getCantidadFustal();
				resultadoCenso.setPorcentajePotencial(resultadoCenso.getCantidadPotencial() * 100.00 / total);
				resultadoCenso.setPorcentajeFustal(resultadoCenso.getCantidadFustal() * 100.00 / total);
				if (resultadoCenso.getPorcentajeFustal() < 20) {
					validacionDto.getFustalesPorcentajeminimo()
							.add("la especie: " + resultadoCenso.getNombreCientifico() + " ("
									+ resultadoCenso.getNombreComun()
									+ ") no cumple con el minimo de 20% de arboles semilleros");
					validacionDto.setResultadoFinal(false);
				}
			}
			if (listaInterseccionOrdenamiento.stream().filter(p -> p.equals(false)).count() > 0) {
				validacionDto.setResultadoFinal(false);
			} else {
				validacionDto.setResultadoFinal(true);
			}

			if (validacionDto.getMenoresDeDmc().size() > 0) {
				validacionDto.setResultadoFinal(false);
			}
			if (validacionDto.getAlturaComercialmayores().size() > 0) {
				validacionDto.setResultadoFinal(false);
			}
			if (validacionDto.getDapMayores().size() > 0) {
				validacionDto.setResultadoFinal(false);
			}
			if (validacionDto.getCodigosRepetidos().size() > 0) {
				validacionDto.setResultadoFinal(false);
			}
			if (validacionDto.getCoordenadasRepetidos().size() > 0) {
				validacionDto.setResultadoFinal(false);
			}

			if (validacionDto.getResultadoFinal() == true && item.getDetalles().size() > 0) {
				long cantidadRegistrados = 0;
				definition = new DefaultTransactionDefinition();
				status = this.transactionManager.getTransaction(definition);
				DMLEntity respuesta2 = this.repositorio.inac(this.dataSource, censo);
				// StopWatch timer = new StopWatch();
				// timer.start();
				//validar con parcela
				respuesta2 = this.repositorio.insertarDetalleLote2(this.dataSource, respuesta2.getId(), item.getDetalles());
				// timer.stop();
				// System.out.println(timer.getTotalTimeSeconds());
				cantidadRegistrados = Arrays.stream(respuesta2.getIds()).boxed().collect(Collectors.toList()).stream()
						.filter(t -> t == 1).count();
				if (cantidadRegistrados == item.getDetalles().size())
					this.transactionManager.commit(status);
				else this.transactionManager.rollback(status);
				if (cantidadRegistrados == item.getDetalles().size()) {
					if (mensaje.equals("")) {
						mensaje = "El censo se registró correctamente.";
					} else {
						mensaje = "El censo se registró correctamente, con las siguientes alertas; " + mensaje;
					}
					respuesta.setSuccess(true);
					respuesta.setMessage(mensaje);
				} else {
					respuesta.setSuccess(false);
					respuesta.setMessage("No se pudo registrar el censo");
				}
			} else {
				mensaje = "Se alertaron datos que requieren ser subsanados, revise los datos ingresados, elimine el archivo y cargue nuevamente.";
				respuesta.setSuccess(false);
				respuesta.setMessage("" + mensaje);
			}
		} catch (Exception e) {
			respuesta.setSuccess(false);
			validacionDto.setAlertResultadoFinal(true);
			validacionDto.setResultadoFinal(true);
			respuesta.setMessage("Ocurrió un error al cargar la data, comuníquese con el administardor del sistema.");

			log.error("InventarioCensoForestalServiceImpl - validarImportar" + "Ocurrió un error :" + e.getMessage());
			if (this.transactionManager != null) {
				if (status != null)
					this.transactionManager.rollback(status);
			}
		}
		respuesta.setData(validacionDto);
		return respuesta;
	}

	@Override
	public ResultClassEntity<List<EspecieAgrupadaResponse>> listarcensoinventarioresultado(Integer idPlanManejo) {
		ResultClassEntity<List<EspecieAgrupadaResponse>> result = new ResultClassEntity<>();
		try {
			List<InventarioCensoForestalRptResponse> listaOriginal =
					repositorio2.listarcensoinventarioresultado(this.dataSource, idPlanManejo);

			// Agrupar por especie
			Map<String, List<DetalleEspecieResponse>> agrupadoPorEspecie = listaOriginal.stream()
					.collect(Collectors.groupingBy(
							InventarioCensoForestalRptResponse::getESPECIE,
							Collectors.mapping(item -> {
								DetalleEspecieResponse detalle = new DetalleEspecieResponse();
								detalle.setParcela(item.getPARCELA());
								detalle.setTotalA(item.getTOTAL_A());
								detalle.setTotalS(item.getTOTAL_S());
								detalle.setProducto(item.getPRODUCTO());
								detalle.setUnidadMedida(item.getUNIDAD_MEDIDA());
								detalle.setTotal(item.getTOTAL());
								detalle.setCantidadAprov(item.getCANT_APROV());
								detalle.setTotalGeneral(item.getTOTAL_GENERAL());
								detalle.setCantidad(item.getCANTIDAD());
								return detalle;
							}, Collectors.toList())
					));

			// Transformar a la estructura final
			List<EspecieAgrupadaResponse> respuesta = agrupadoPorEspecie.entrySet().stream()
					.map(entry -> {
						EspecieAgrupadaResponse especie = new EspecieAgrupadaResponse();
						especie.setEspecie(entry.getKey());
						especie.setDetalles(entry.getValue());
						return especie;
					})
					.collect(Collectors.toList());

			result.setSuccess(true);
			result.setData(respuesta);
			result.setMessage("Se ha obtenido correctamente la lista agrupada por especie");
			return result;
		} catch (Exception e) {
			result.setError("Error al agrupar los datos de inventario forestal.", e);
			return result;
		}
	}

	@Override
	public ResultClassEntity<InventarioCensoForestalRptResponse> listarcensoinventarioresumen(Integer idPlanManejo) {
		ResultClassEntity result = new ResultClassEntity();
		try {
			List<InventarioCensoForestalRptResponse> list = repositorio2.listarcensoinventarioresumen(this.dataSource, idPlanManejo);
			result.setSuccess(true);
			result.setData(list);
			result.setMessage("Se ha obtenido correctamente la lista");
			return result;
		} catch (Exception e) {
			result.setError("Error al actualizar protección UMF.", e);
			return result;
		}
	}

	@Override
	public ResultClassEntity<InventarioCensoForestalInvRptResponse> listarcensoinventarioespecie(Integer idPlanManejo) {
		ResultClassEntity result = new ResultClassEntity();
		try {
			List<InventarioCensoForestalInvRptResponse> list = repositorio2.listarcensoinventarioespecie(this.dataSource, idPlanManejo);
			result.setSuccess(true);
			result.setData(list);
			result.setMessage("Se ha obtenido correctamente la lista");
			return result;
		} catch (Exception e) {
			result.setError("Error al actualizar protección UMF.", e);
			return result;
		}
	}
}
