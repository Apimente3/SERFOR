package pe.gob.serfor.mcsniffs.service.impl.aprovechamiento;

import org.apache.logging.log4j.LogManager;
import org.locationtech.jts.geom.CoordinateXY;
import org.locationtech.jts.geom.Geometry;
import org.locationtech.jts.geom.GeometryFactory;
import org.locationtech.jts.geom.Point;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.TransactionStatus;
import org.springframework.transaction.support.DefaultTransactionDefinition;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import pe.gob.serfor.mcsniffs.dto.planmanejo.EspacialRequest;
import pe.gob.serfor.mcsniffs.dto.planmanejo.GeometriaEspacialRequest;
import pe.gob.serfor.mcsniffs.entity.DMLEntity;
import pe.gob.serfor.mcsniffs.entity.PGMFArchivoEntity;
import pe.gob.serfor.mcsniffs.entity.ResultClassEntity;
import pe.gob.serfor.mcsniffs.entity.Aprovechamiento.ArbolProductoDetalleEntity;
import pe.gob.serfor.mcsniffs.entity.Aprovechamiento.ArbolProductoEntity;
import pe.gob.serfor.mcsniffs.entity.Dto.Aprovechamiento.ArbolProductoAprovecharResumenDto;
import pe.gob.serfor.mcsniffs.entity.Dto.Aprovechamiento.ArbolProductoQueryRequest;
import pe.gob.serfor.mcsniffs.entity.Dto.Aprovechamiento.ArbolProductoResponse;
import pe.gob.serfor.mcsniffs.entity.Dto.Aprovechamiento.ArbolProductoValidarRequest;
import pe.gob.serfor.mcsniffs.entity.Dto.InventarioCenso.InventarioCensoSincronizarDto;
import pe.gob.serfor.mcsniffs.entity.Dto.PlanManejoArchivo.PlanManejoArchivoDto;
import pe.gob.serfor.mcsniffs.entity.tipo.PropertyMap;
import pe.gob.serfor.mcsniffs.entity.util.spatial.Projector;
import pe.gob.serfor.mcsniffs.repository.PGMFArchivoRepository;
import pe.gob.serfor.mcsniffs.repository.PlanManejoRepository;
import pe.gob.serfor.mcsniffs.repository.aprovechamiento.ArbolProductoRepository;
import pe.gob.serfor.mcsniffs.repository.util.File_Util;
import pe.gob.serfor.mcsniffs.service.ArchivoService;
import pe.gob.serfor.mcsniffs.service.PlanManejoService;
import pe.gob.serfor.mcsniffs.service.aprovechamiento.ArbolProductoService;
import pe.gob.serfor.mcsniffs.service.impl.BaseService;
import pe.gob.serfor.mcsniffs.service.planmanejo.impl.PlanManejoGeometriaServiceImpl;

@Service("ArbolProductoService")
public class ArbolProductoServiceImpl extends BaseService implements ArbolProductoService {

    private static final org.apache.logging.log4j.Logger log = LogManager
            .getLogger(ArbolProductoServiceImpl.class);
    @Autowired
    private ArchivoService servicioArchivo;
    @Autowired
    private ArbolProductoRepository repositorio;

    @Autowired
    private PlanManejoService servicioPlanManejo;

    @Autowired
    PGMFArchivoRepository repositorioArchivo;

    @Autowired
    private PlanManejoRepository planManejoRepository;

    @Autowired
    private pe.gob.serfor.mcsniffs.repository.planmanejo.PlanManejoGeometriaRepository repositorioPlanManejoGeometria;

    public ResultClassEntity importarExcel(MultipartFile file, EspacialRequest dto, String tipodocumento,
            String codigoruta, String codigotipo, String tipoPlan, String token) {
        ResultClassEntity respuesta = new ResultClassEntity();
        if (tipoPlan.equals("REINGRESO")) {
            respuesta = this.importarReingreso(file, dto, tipodocumento, codigoruta, codigotipo, tipoPlan, token);
        } else if (tipoPlan.equals("MOVILIZACION")) {
            respuesta = this.importarMovilizacion(file, dto, tipodocumento, codigoruta, codigotipo, tipoPlan, token);
        }

        return respuesta;
    }

    private ResultClassEntity importarReingreso(MultipartFile file, EspacialRequest dto, String tipodocumento,
            String codigoruta, String codigotipo, String tipoPlan, String token) {
        ResultClassEntity respuesta = new ResultClassEntity();
        ArbolProductoEntity item = new ArbolProductoEntity();

        ArbolProductoDetalleEntity detalle;
        int filaCelda = 1;
        TransactionDefinition definition = null;
        TransactionStatus status = null;
        try {

            File_Util fl = new File_Util();
            int fila = 0;
            boolean validate = false;
            String nombreHoja = "Censo";
            int numeroFila = 2;
            List<ArrayList<String>> listaExcel = fl.getExcelOne(file, nombreHoja, numeroFila, 1);
            String mensaje = "";

            GeometryFactory gf = new GeometryFactory();
            int sridBd = ArbolProductoServiceImpl.SRIDBD;

            ResultClassEntity resultCities = servicioPlanManejo.validarcitePorPlanManejo(dto.getIdPlanManejo(), token);

            for (ArrayList obj : listaExcel) {
                fila++;
                if (obj.size() == 0)
                    break;
                if (obj.get(0).equals("") && obj.get(2).equals("") && obj.get(3).equals(""))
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

                detalle = new ArbolProductoDetalleEntity();
                detalle.setIdParcela(("" + obj.get(2)).isEmpty() ? null
                        : Integer.parseInt(detalle.cadenaRetificadaEnteros("" + obj.get(2))));
                detalle.setParcela(
                        ("" + obj.get(2)).isEmpty() ? null : detalle.cadenaRetificadaEnteros("" + obj.get(2)));
                detalle.setUnidadTrabajo(("" + obj.get(3)).isEmpty() ? null : detalle.corrigeEntero("" + obj.get(3)));
                detalle.setFaja(("" + obj.get(4)).isEmpty() ? null : detalle.corrigeEntero("" + obj.get(4)));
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
                    detalle.setObservacion(("" + obj.get(29)).isEmpty() ? null : "" + obj.get(29));
                } else {
                    detalle.setObservacion(null);
                }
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
                ResultClassEntity resultadoValidacion = this.validarExcelReingreso(dto.getIdPlanManejo(), tipoPlan,
                        item.getDetalles());
                if (resultadoValidacion.getSuccess() == true) {
                    if (validate == false && item.getDetalles().size() > 0) {
                        respuesta = servicioArchivo.registrarArchivoGeneralCod(file, item.getIdUsuario(), tipodocumento,
                                codigoruta);
                        if (respuesta.getSuccess()) {
                            PGMFArchivoEntity archivo = new PGMFArchivoEntity();
                            archivo.setCodigoTipoPGMF(tipoPlan);
                            archivo.setIdPlanManejo(dto.getIdPlanManejo());
                            archivo.setIdArchivo(respuesta.getCodigo());
                            archivo.setIdUsuarioRegistro(item.getIdUsuario());
                            repositorioArchivo.registrarPlanManejoArchivo(archivo);
                        }
                        ArbolProductoEntity censo = new ArbolProductoEntity();
                        if (respuesta.getSuccess()) {
                            censo.setIdArchivo(respuesta.getCodigo());
                        } else {
                            censo.setIdArchivo(0);
                        }
                        censo.setId(0);
                        censo.getPlanManejo().setId(dto.getIdPlanManejo());
                        censo.setIdUsuario(item.getIdUsuario());
                        censo.setCodigoMetodoCarga("P");

                        long cantidadRegistrados = 0;
                        definition = new DefaultTransactionDefinition();
                        status = this.transactionManager.getTransaction(definition);
                        DMLEntity respuesta2 = this.repositorio.inac(this.dataSource, censo);
                        respuesta2 = this.repositorio.insertarDetalleLote(this.dataSource, respuesta2.getId(),
                                item.getDetalles());
                        cantidadRegistrados = Arrays.stream(respuesta2.getIds()).boxed().collect(Collectors.toList())
                                .stream()
                                .filter(t -> t == 1).count();
                        if (cantidadRegistrados == item.getDetalles().size())
                            this.transactionManager.commit(status);
                        else
                            this.transactionManager.rollback(status);
                        if (cantidadRegistrados == item.getDetalles().size()) {
                            if (mensaje.equals("")) {
                                mensaje = "Se registró correctamente.";
                            } else {
                                mensaje = "Se registró correctamente, con las siguientes alertas; " + mensaje;
                            }
                            respuesta.setData(resultadoValidacion.getData());
                            respuesta.setSuccess(true);
                            respuesta.setMessage(mensaje);
                        } else {
                            respuesta.setSuccess(false);
                            respuesta.setMessage("No se pudo registrar");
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

    private ResultClassEntity importarMovilizacion(MultipartFile file, EspacialRequest dto, String tipodocumento,
            String codigoruta, String codigotipo, String tipoPlan, String token) {
        ResultClassEntity respuesta = new ResultClassEntity();
        ArbolProductoEntity item = new ArbolProductoEntity();

        ArbolProductoDetalleEntity detalle;
        int filaCelda = 1;
        TransactionDefinition definition = null;
        TransactionStatus status = null;
        try {

            File_Util fl = new File_Util();
            int fila = 0;
            boolean validate = false;
            String nombreHoja = "Censo";
            int numeroFila = 2;
            List<ArrayList<String>> listaExcel = fl.getExcelOne(file, nombreHoja, numeroFila, 1);
            String mensaje = "";

            GeometryFactory gf = new GeometryFactory();
            int sridBd = ArbolProductoServiceImpl.SRIDBD;

            ResultClassEntity resultCities = servicioPlanManejo.validarcitePorPlanManejo(dto.getIdPlanManejo(), token);

            for (ArrayList obj : listaExcel) {
                fila++;
                if (obj.size() == 0)
                    break;
                if (obj.get(0).equals("") && obj.get(2).equals("") && obj.get(3).equals(""))
                    break;
                if (obj.get(0) == null || obj.get(0).equals("")) {
                    mensaje = "No se encontró información en la columna Código de N°";
                    break;
                }

                if (obj.get(2) == null || obj.get(2).equals("")) {
                    mensaje = "No se encontró información en la columna Parcela de corta";
                    break;
                }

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

                detalle = new ArbolProductoDetalleEntity();
                detalle.setNroRegistroExcel(("" + obj.get(0)).isEmpty() ? null
                        : Integer.parseInt(detalle.cadenaRetificadaEnteros("" + obj.get(0))));
                detalle.setIdParcela(("" + obj.get(2)).isEmpty() ? null
                        : Integer.parseInt(detalle.cadenaRetificadaEnteros("" + obj.get(2))));
                detalle.setParcela(
                        ("" + obj.get(2)).isEmpty() ? null : detalle.cadenaRetificadaEnteros("" + obj.get(2)));
                detalle.setUnidadTrabajo(("" + obj.get(3)).isEmpty() ? null : detalle.corrigeEntero("" + obj.get(3)));
                detalle.setNombreCientifico(("" + obj.get(4)).isEmpty() ? null : "" + obj.get(4));
                detalle.setIdNombreCientifico(("" + obj.get(5)).isEmpty() ? null
                        : Integer.parseInt(detalle.cadenaRetificadaEnteros("" + obj.get(5))));
                detalle.setNombreComun(("" + obj.get(6)).isEmpty() ? null : "" + obj.get(6));
                detalle.setIdNombreComun(("" + obj.get(7)).isEmpty() ? null
                        : Integer.parseInt(detalle.cadenaRetificadaEnteros("" + obj.get(7))));
                detalle.setNombreNativo(("" + obj.get(8)).isEmpty() ? null : "" + obj.get(8));
                detalle.setFamilia(("" + obj.get(9)).isEmpty() ? null : "" + obj.get(9));
                detalle.setDmc(("" + obj.get(10)).isEmpty() ? null : Double.parseDouble("" + obj.get(10)));
                detalle.setNombreComercial(("" + obj.get(11)).isEmpty() ? null : "" + obj.get(11));
                detalle.setProductoTipo(("" + obj.get(12)).isEmpty() ? null : "" + obj.get(12));
                detalle.setSubProductoTipo(("" + obj.get(13)).isEmpty() ? null : "" + obj.get(13));
                detalle.setVolumen(("" + obj.get(14)).isEmpty() ? null : Double.parseDouble("" + obj.get(14)));
                detalle.setLugarUbica(("" + obj.get(15)).isEmpty() ? null : "" + obj.get(15));
                detalle.setX(("" + obj.get(16)).isEmpty() ? null : Double.parseDouble("" + obj.get(16)));
                detalle.setY(("" + obj.get(17)).isEmpty() ? null : Double.parseDouble("" + obj.get(17)));
                Double zona = Double.parseDouble("" + obj.get(18));
                detalle.setZona(("" + obj.get(18)).isEmpty() ? null : "" + zona.intValue());
                detalle.setDensidad(("" + obj.get(19)).isEmpty() ? null : Double.parseDouble("" + obj.get(19)));
                if (obj.size() == 21) {
                    detalle.setObservacion(("" + obj.get(20)).isEmpty() ? null : "" + obj.get(20));
                } else {
                    detalle.setObservacion(null);
                }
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
                ResultClassEntity resultadoValidacion = this.validarExcelMovilizacion(dto.getIdPlanManejo(), tipoPlan,
                        item.getDetalles());
                if (resultadoValidacion.getSuccess() == true) {
                    if (validate == false && item.getDetalles().size() > 0) {
                        respuesta = servicioArchivo.registrarArchivoGeneralCod(file, item.getIdUsuario(), tipodocumento,
                                codigoruta);
                        if (respuesta.getSuccess()) {
                            PGMFArchivoEntity archivo = new PGMFArchivoEntity();
                            archivo.setCodigoTipoPGMF(tipoPlan);
                            archivo.setIdPlanManejo(dto.getIdPlanManejo());
                            archivo.setIdArchivo(respuesta.getCodigo());
                            archivo.setIdUsuarioRegistro(item.getIdUsuario());
                            repositorioArchivo.registrarPlanManejoArchivo(archivo);
                        }
                        ArbolProductoEntity censo = new ArbolProductoEntity();
                        if (respuesta.getSuccess()) {
                            censo.setIdArchivo(respuesta.getCodigo());
                        } else {
                            censo.setIdArchivo(0);
                        }
                        censo.setId(0);
                        censo.getPlanManejo().setId(dto.getIdPlanManejo());
                        censo.setIdUsuario(item.getIdUsuario());
                        censo.setCodigoMetodoCarga("P");

                        long cantidadRegistrados = 0;
                        definition = new DefaultTransactionDefinition();
                        status = this.transactionManager.getTransaction(definition);
                        DMLEntity respuesta2 = this.repositorio.inac(this.dataSource, censo);
                        respuesta2 = this.repositorio.insertarDetalleLote(this.dataSource, respuesta2.getId(),
                                item.getDetalles());
                        cantidadRegistrados = Arrays.stream(respuesta2.getIds()).boxed().collect(Collectors.toList())
                                .stream()
                                .filter(t -> t == 1).count();
                        if (cantidadRegistrados == item.getDetalles().size())
                            this.transactionManager.commit(status);
                        else
                            this.transactionManager.rollback(status);
                        if (cantidadRegistrados == item.getDetalles().size()) {
                            if (mensaje.equals("")) {
                                mensaje = "Se registró correctamente.";
                            } else {
                                mensaje = "Se registró correctamente, con las siguientes alertas; " + mensaje;
                            }
                            respuesta.setData(resultadoValidacion.getData());
                            respuesta.setSuccess(true);
                            respuesta.setMessage(mensaje);
                        } else {
                            respuesta.setSuccess(false);
                            respuesta.setMessage("No se pudo registrar");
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

    @Override
    public ResultClassEntity listarArbolAprovechar(ArbolProductoQueryRequest request) {
        ResultClassEntity resultado = new ResultClassEntity<>();
        resultado.setSuccess(true);
        try {
            int sridMapa = PlanManejoGeometriaServiceImpl.SRIDMAPA;
            int sridBd = PlanManejoGeometriaServiceImpl.SRIDBD;
            ArbolProductoEntity item = new ArbolProductoEntity();
            item.getPlanManejo().setId(request.getIdPlanManejo());
            item.setTipoProducto(request.getTipoProducto());
            List<ArbolProductoEntity> items = this.repositorio.listarArbolAprovechar(dataSource, item);
            Map<String, Object> dtos = new HashMap<>();
            if (items.isEmpty() == false) {
                Map<String, List<ArbolProductoEntity>> grupos = items.stream()
                        .collect(Collectors.groupingBy(t -> t.getDetalle().getGeometria().getTipoCapa()));
                dtos.put("id", items.get(0).getId());
                for (Map.Entry<String, List<ArbolProductoEntity>> grupo : grupos.entrySet()) {
                    ArbolProductoResponse dto = new ArbolProductoResponse();
                    dto.getCabecera().setColorCapa(grupo.getValue().get(0).getDetalle().getGeometria().getColor());
                    dto.getCabecera().setNombreCapa(grupo.getValue().get(0).getDetalle().getGeometria().getNombre());
                    dto.getCabecera().setIdArchivo(grupo.getValue().get(0).getIdArchivo());
                    dto.getCabecera().setTipoCapa(grupo.getKey());
                    dto.getCabecera().setNombreArchivo(grupo.getValue().get(0).getNombreArchivo());
                    dto.getCabecera()
                            .setSridOriginal(grupo.getValue().get(0).getDetalle().getGeometria().getSridOriginal());
                    dto.getCabecera().setSrid(sridBd);
                    dto.getCabecera().setAreaTotal(grupo.getValue().stream()
                            .map(t -> t.getDetalle().getGeometria().getArea()).reduce(0D, (a, b) -> a + b));
                    List<ArbolProductoDetalleEntity> itemsDetalle = grupo.getValue()
                            .stream().filter(t -> t.getDetalle() != null).map(t -> t.getDetalle())
                            .collect(Collectors.toList());
                    int i = 0;
                    for (ArbolProductoDetalleEntity t : itemsDetalle) {
                        ArbolProductoResponse.Detalle dtoDetalle = new ArbolProductoResponse.Detalle();
                        dtoDetalle.setId(t.getId());
                        dtoDetalle.setParcela(t.getParcela());
                        dtoDetalle.setUnidadTrabajo(t.getUnidadTrabajo());
                        dtoDetalle.setFaja(t.getFaja());
                        dtoDetalle.setNumeroArbol(t.getNumeroArbol());
                        dtoDetalle.setCodigo(t.getCodigoArbol());
                        dtoDetalle.setDap(t.getDap());
                        dtoDetalle.setAlturaComercial(t.getAlturaComercial());
                        dtoDetalle.setVolumen(t.getVolumen());
                        dtoDetalle.setFuste(t.getCalidadFuste());
                        if (t.getCondicionArbol() == null)
                            dtoDetalle.setCondicion(t.getCondicionArbol());
                        else {
                            if (t.getCondicionArbol().equals("A"))
                                dtoDetalle.setCondicion("Aprovechable");
                            else if (t.getCondicionArbol().equals("S"))
                                dtoDetalle.setCondicion("Semillero");
                            else if (t.getCondicionArbol().equals("P"))
                                dtoDetalle.setCondicion("En pie");
                            else
                                dtoDetalle.setCondicion(t.getCondicionArbol());
                        }
                        dtoDetalle.setNombreComun(t.getNombreComun());
                        dtoDetalle.setNombreNativo(t.getNombreNativo());
                        dtoDetalle.setNombreCientifico(t.getNombreCientifico());
                        dtoDetalle.setTipoProducto(t.getProductoTipo());

                        dtoDetalle.setDescripcion(t.getDescripcion());
                        dtoDetalle.setObservacion(t.getObservacion());
                        dtoDetalle.setIdParcela(t.getIdParcela());
                        dtoDetalle.setX(t.getX());
                        dtoDetalle.setY(t.getY());
                        dtoDetalle.setId(t.getId());

                        dtoDetalle.setCantidad(t.getCantidad());
                        dtoDetalle.setAlturaTotal(t.getAlturalTotal());
                        dtoDetalle.setIdNombreCientifico(t.getIdNombreCientifico());
                        dtoDetalle.setTipoProducto(t.getProductoTipo());
                        dtoDetalle.setSubTipoProducto(t.getSubProductoTipo());
                        dtoDetalle.setLugarUbica(t.getLugarUbica());
                        dtoDetalle.setDensidad(t.getDensidad());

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
        } catch (

        Exception ex) {
            log.error("listarArbolAprovechar", ex);
            resultado.setSuccess(false);
            resultado.setMessage("Ocurrió un error al obtener datos.");
            return resultado;
        }
        return resultado;
    }

    @Override
    public ResultClassEntity listarArbolAprovecharResumen(ArbolProductoQueryRequest request) {
        ResultClassEntity resultado = new ResultClassEntity<>();
        resultado.setSuccess(true);
        try {
            List<ArbolProductoAprovecharResumenDto> items = new ArrayList<>();
            ArbolProductoEntity requestArbol = new ArbolProductoEntity();
            requestArbol.getPlanManejo().setId(request.getIdPlanManejo());
            requestArbol.setTipoProducto(request.getTipoProducto());
            List<ArbolProductoEntity> itemsEntity = this.repositorio.listarArbolAprovecharResumen(dataSource,
                    requestArbol);
            if (itemsEntity.isEmpty() == false) {
                for (ArbolProductoEntity item : itemsEntity) {
                    ArbolProductoAprovecharResumenDto arbol = new ArbolProductoAprovecharResumenDto();
                    arbol.setNombreCientifico(item.getDetalle().getNombreCientifico());
                    arbol.setNombreComun(item.getDetalle().getNombreComun());
                    arbol.setCantidad(item.getDetalle().getCantidad());
                    arbol.setVolumen(item.getDetalle().getVolumen());
                    items.add(arbol);
                }
                resultado.setSuccess(true);
                resultado.setData(items);
                resultado.setMessage("Se ha obtenido correctamente la data");
            } else {
                resultado.setSuccess(false);
            }
        } catch (

        Exception ex) {
            log.error("listarArbolAprovecharResumen", ex);
            resultado.setSuccess(false);
            resultado.setMessage("Ocurrió un error al obtener datos.");
            return resultado;
        }
        return resultado;
    }

    @Override
    public ResultClassEntity eliminarCensoArbol(Integer idArchivo, Integer idUsuario) {
        ResultClassEntity resultado = new ResultClassEntity<>();
        resultado.setSuccess(true);
        TransactionDefinition definition = null;
        TransactionStatus status = null;
        try {
            definition = new DefaultTransactionDefinition();
            status = this.transactionManager.getTransaction(definition);
            this.repositorio.eliminar(this.dataSource, idArchivo, idUsuario);
            this.repositorioArchivo.eliminarDetalleArchivo(idArchivo, idUsuario);
            this.transactionManager.commit(status);
            resultado.setSuccess(true);
            resultado.setMessage("Se ha eliminado correctamente");
        } catch (Exception ex) {
            log.error("eliminarCensoArbol", ex);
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
    public ResultClassEntity registrarSincronizacion(List<InventarioCensoSincronizarDto> dtos) {
        ResultClassEntity respuesta = new ResultClassEntity();
        try {
            ArbolProductoEntity item = new ArbolProductoEntity();
            ArbolProductoDetalleEntity detalle;
            for (InventarioCensoSincronizarDto dto : dtos) {
                detalle = new ArbolProductoDetalleEntity();
                detalle.setId(dto.getIdInventarioCensoForestalDetalle());
                detalle.setIdUsuario(dto.getIdUsuario());
                item.getDetalles().add(detalle);
            }
            ArbolProductoEntity censo = new ArbolProductoEntity();
            censo.setId(0);
            censo.setIdArchivo(0);
            censo.getPlanManejo().setId(dtos.get(0).getIdPlanManejo());
            censo.setIdUsuario(dtos.get(0).getIdUsuario());
            censo.setCodigoMetodoCarga("S");
            this.repositorio.eliminarArbolDetalle(this.dataSource, dtos.get(0).getIdPlanManejo(), dtos.get(0).getIdUsuario());
            long cantidadRegistrados = 0;
            DMLEntity respuesta2 = this.repositorio.inac(this.dataSource, censo);
            respuesta2 = this.repositorio.insertarDetalleLoteSincronizado(this.dataSource, respuesta2.getId(),
                    item.getDetalles());
            cantidadRegistrados = Arrays.stream(respuesta2.getIds()).boxed().collect(Collectors.toList())
                    .stream()
                    .filter(t -> t == 1).count();
            if (cantidadRegistrados == item.getDetalles().size()) {
                respuesta.setSuccess(true);
                respuesta.setMessage("Se registró correctamente.");
            } else {
                respuesta.setSuccess(false);
                respuesta.setMessage("No se pudo registrar");
            }
        } catch (Exception ex) {
            log.error("registrarSincronizacion", ex);
            respuesta.setSuccess(false);
            respuesta.setMessage("Ocurrió un error");
        }
        return respuesta;
    }

    private ResultClassEntity validarExcelReingreso(Integer idPlanManejo, String tipoPlan,
            List<ArbolProductoDetalleEntity> detalle) {
        ArbolProductoValidarRequest item = new ArbolProductoValidarRequest();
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
        int sridBd = ArbolProductoServiceImpl.SRIDBD;
        try {

            GeometryFactory gf = new GeometryFactory();
            /* fin - ItemsUMF */
            Geometry geometriaParcela = null;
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
                    .encontrarGeometriasOrdenamientoPadre(this.dataSource, request);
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

                Geometry geometriaIntersectado = geometriaParcela.intersection(geometriaOrdenamiento).buffer(0.001);
                ;

                geometriaIntersectado.setSRID(sridBd);

                List<Boolean> listaInterseccionOrdenamiento = new ArrayList<>();
                for (ArbolProductoDetalleEntity t : detalle) {
                    if (this.codigoRepetido(t.getCodigoArbol(), detalle)) {
                        item.getCodigosRepetidos().add(t.getCodigoArbol());
                        item.setResultadoFinal(false);
                    }

                    if (this.coordenadaRepetido(t.getZona() + "-" + t.getX() + "-" + t.getY(), detalle)) {
                        item.getCoordenadasRepetidos().add(t.getCodigoArbol());
                        item.setResultadoFinal(false);
                    }
                    if (geometriaIntersectado.intersects(t.getGeometria().getGeometria().buffer(0.001)) == false) {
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
                        if (geometriaIntersectado.intersects(t.getGeometria().getGeometria().buffer(0.001)) == false) {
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
                        resultado.setMessage("Los registros ingresados no se intersectan con las parcelas y/o ordenamiento.");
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
            log.error("validarExcelReingreso", ex);
            resultado.setSuccess(false);
            resultado.setMessage("Ocurrió un error al validar la información del excel.");
            return resultado;
        }
        return resultado;
    }

    private ResultClassEntity validarExcelMovilizacion(Integer idPlanManejo, String tipoPlan,
            List<ArbolProductoDetalleEntity> detalle) {
        ArbolProductoValidarRequest item = new ArbolProductoValidarRequest();
        item.setResultadosInterseccionOrdenamiento(new ArrayList<>());
        item.setResultadosInterseccionUMF(new ArrayList<>());
        item.setCodigosRepetidos(new ArrayList<>());
        item.setCoordenadasRepetidos(new ArrayList<>());
        item.setMenoresDeDmc(new ArrayList<>());
        item.setCodigosRepetidos(new ArrayList<>());

        ResultClassEntity resultado = new ResultClassEntity<>();
        resultado.setSuccess(true);
        item.setResultadoFinal(true);
        int sridBd = ArbolProductoServiceImpl.SRIDBD;
        try {

            GeometryFactory gf = new GeometryFactory();
            /* fin - ItemsUMF */
            Geometry geometriaParcela = null;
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
                    .encontrarGeometriasOrdenamientoPadre(this.dataSource, request);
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

                Geometry geometriaIntersectado = geometriaParcela.intersection(geometriaOrdenamiento).buffer(0.001);
                ;

                geometriaIntersectado.setSRID(sridBd);

                List<Boolean> listaInterseccionOrdenamiento = new ArrayList<>();
                for (ArbolProductoDetalleEntity t : detalle) {

                    if (this.coordenadaRepetido(t.getZona() + "-" + t.getX() + "-" + t.getY(), detalle)) {
                        item.getCoordenadasRepetidos().add("" + t.getNroRegistroExcel());
                        item.setResultadoFinal(false);
                    }
                    if (geometriaIntersectado.intersects(t.getGeometria().getGeometria().buffer(0.001)) == false) {
                        item.getResultadosInterseccionUMF().add("" + t.getNroRegistroExcel());
                        item.setResultadoFinal(false);
                    }
                    if (item.getResultadoFinal() == true) {
                        if (geometriaIntersectado.intersects(t.getGeometria().getGeometria().buffer(0.001)) == false) {
                            item.getResultadosInterseccionOrdenamiento().add("" + t.getNroRegistroExcel());
                            listaInterseccionOrdenamiento.add(false);
                        } else {
                            listaInterseccionOrdenamiento.add(true);
                        }
                    }
                }

                if (item.getMenoresDeDmc().size() > 0) {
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
                        resultado.setMessage("Los registros ingresados no se intersectan con las parcelas y/o los ordenamientos.");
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
            log.error("validarExcelReingreso", ex);
            resultado.setSuccess(false);
            resultado.setMessage("Ocurrió un error al validar la información del excel.");
            return resultado;
        }
        return resultado;
    }

    private Boolean codigoRepetido(String codigo,
            List<ArbolProductoDetalleEntity> registros) {
        Boolean codigoRepetido = false;
        Integer contadorCodigo = 0;
        for (ArbolProductoDetalleEntity r : registros) {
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

    private Boolean coordenadaRepetido(String codigo,
            List<ArbolProductoDetalleEntity> registros) {
        Boolean codigoRepetido = false;
        Integer contadorCodigo = 0;
        for (ArbolProductoDetalleEntity r : registros) {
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

}
