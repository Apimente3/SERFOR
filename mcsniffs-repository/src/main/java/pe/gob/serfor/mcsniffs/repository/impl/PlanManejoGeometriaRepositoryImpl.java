package pe.gob.serfor.mcsniffs.repository.impl;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

import javax.annotation.PostConstruct;
import javax.persistence.EntityManager;
import javax.persistence.ParameterMode;
import javax.persistence.PersistenceContext;
import javax.persistence.StoredProcedureQuery;
import javax.sql.DataSource;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.geotools.geometry.jts.JTSFactoryFinder;
import org.locationtech.jts.geom.Geometry;
import org.locationtech.jts.geom.GeometryFactory;
import org.locationtech.jts.io.WKBReader;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.support.JdbcDaoSupport;
import org.springframework.stereotype.Repository;

import pe.gob.serfor.mcsniffs.dto.planmanejo.PlanManejoGeometriaAreaResponse;
import pe.gob.serfor.mcsniffs.entity.PlanManejoGeometriaEntity;
import pe.gob.serfor.mcsniffs.entity.ResultClassEntity;
import pe.gob.serfor.mcsniffs.entity.TipoBosqueEntity;
import pe.gob.serfor.mcsniffs.entity.Dto.PlanManejo.BloqueQuinquenalDto;
import pe.gob.serfor.mcsniffs.entity.Dto.PlanManejo.FrenteCortaDto;
import pe.gob.serfor.mcsniffs.entity.Dto.PlanManejo.ParcelaCortaDto;
import pe.gob.serfor.mcsniffs.entity.Dto.PlanManejo.PlanManejoGeometriaActualizarCatastroDto;
import pe.gob.serfor.mcsniffs.entity.Dto.PlanManejo.PlanManejoGeometriaParcelaCortaDto;
import pe.gob.serfor.mcsniffs.entity.Parametro.ParcelaCorteDto;
import pe.gob.serfor.mcsniffs.repository.PlanManejoGeometriaRepository;
import pe.gob.serfor.mcsniffs.repository.util.SpUtil;

@Repository("repositoryPlanManejoGeometria")
public class PlanManejoGeometriaRepositoryImpl extends JdbcDaoSupport implements PlanManejoGeometriaRepository {
    @Autowired
    @Qualifier("dataSourceBDMCSNIFFS")
    DataSource dataSource;

    private static final Logger log = LogManager.getLogger(PlanManejoGeometriaRepositoryImpl.class);
    @PersistenceContext
    private EntityManager entityManager;

    @PostConstruct
    private void initialize() {
        setDataSource(dataSource);
    }

    /**
     * @autor: Abner Valdez [15-12-2021]
     * @modificado:
     * @descripción: {Registrar la geometria}
     * @param:PlanManejoGeometriaEntity
     */
    @Override
    public Integer registrarPlanManejoGeometria(PlanManejoGeometriaEntity item) throws Exception {
        try {

            StoredProcedureQuery processStored = entityManager
                    .createStoredProcedureQuery("PlanManejo.pa_PlanManejoGeometria_Registrar");
            processStored.registerStoredProcedureParameter("IdPlanManejo", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("IdArchivo", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("TipoGeometria", String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("CodigoGeometria", String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("CodigoSeccion", String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("CodigoSubSeccion", String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("NombreCapa", String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("ColorCapa", String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("GeometriaWKT", String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("Srid", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("Propiedad", String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("IdUsuarioRegistro", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("IdPlanManejoGeometria", Integer.class, ParameterMode.OUT);
            SpUtil.enableNullParams(processStored);
            processStored.setParameter("IdPlanManejo", item.getIdPlanManejo());
            processStored.setParameter("IdArchivo", item.getIdArchivo());
            processStored.setParameter("TipoGeometria", item.getTipoGeometria());
            processStored.setParameter("CodigoGeometria", item.getCodigoGeometria());
            processStored.setParameter("CodigoSeccion", item.getCodigoSeccion());
            processStored.setParameter("CodigoSubSeccion", item.getCodigoSubSeccion());
            processStored.setParameter("NombreCapa", item.getNombreCapa());
            processStored.setParameter("ColorCapa", item.getColorCapa());
            processStored.setParameter("GeometriaWKT", item.getGeometry_wkt());
            processStored.setParameter("Srid", item.getSrid());
            processStored.setParameter("Propiedad", item.getPropiedad());
            processStored.setParameter("IdUsuarioRegistro", item.getIdUsuarioRegistro());
            processStored.execute();
            return (Integer) processStored.getOutputParameterValue("IdPlanManejoGeometria");
        } catch (Exception e) {
            log.error("PlanManejoEvaluacionSubDetalleRepositoryImpl - registrarPlanManejoGeometria"
                    + "Ocurrió un error :" + e.getMessage());
            throw e;
        }
    }


    /**
     * @autor: Abner Valdez [07-06-2023]
     * @modificado:
     * @descripción: {Registrar la geometria}
     * @param:PlanManejoGeometriaEntity
     */
    @Override
    public Boolean eliminarPlanManejoGeometria(PlanManejoGeometriaEntity item) throws Exception {
        Boolean esValido = false;
        try {

            StoredProcedureQuery processStored = entityManager
                    .createStoredProcedureQuery("PlanManejo.pa_PlanManejoGeometria_Eliminar");
            processStored.registerStoredProcedureParameter("IdUsuarioRegistro", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("IdPlanManejoGeometria", Integer.class, ParameterMode.IN);
            SpUtil.enableNullParams(processStored);
            processStored.setParameter("IdUsuarioRegistro", item.getIdUsuarioRegistro());
            processStored.setParameter("IdPlanManejoGeometria", item.getIdPlanManejoGeometria());
            processStored.execute();
            esValido = true;
            return esValido;
        } catch (Exception e) {
            log.error("PlanManejoGeometriaRepositoryImpl - eliminarPlanManejoGeometria"
                    + "Ocurrió un error :" + e.getMessage());
            throw e;
        }
    }


    /**
     * @autor: Abner Valdez [15-12-2021]
     * @modificado:
     * @descripción: {Obtener las geometrias por filtro}
     * @param:PlanManejoGeometriaEntity
     */
    @Override
    public ResultClassEntity listarPlanManejoGeometria(PlanManejoGeometriaEntity item) {
        ResultClassEntity result = new ResultClassEntity();
        List<PlanManejoGeometriaEntity> objList = new ArrayList<PlanManejoGeometriaEntity>();
        try {

            StoredProcedureQuery processStored = entityManager
                    .createStoredProcedureQuery("PlanManejo.pa_PlanManejoGeometria_Listar");
            processStored.registerStoredProcedureParameter("IdPlanManejo", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("TipoGeometria", String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("CodigoGeometria", String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("CodigoSeccion", String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("CodigoSubSeccion", String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("numeroCapa", String.class, ParameterMode.IN);
            SpUtil.enableNullParams(processStored);
            processStored.setParameter("IdPlanManejo", item.getIdPlanManejo());
            processStored.setParameter("TipoGeometria", item.getTipoGeometria());
            processStored.setParameter("CodigoGeometria", item.getCodigoGeometria());
            processStored.setParameter("CodigoSeccion", item.getCodigoSeccion());
            processStored.setParameter("CodigoSubSeccion", item.getCodigoSubSeccion());
            processStored.setParameter("numeroCapa", item.getNumeroCapa());

            processStored.execute();
            List<Object[]> spResult = processStored.getResultList();

            if (spResult.size() >= 1) {
                for (Object[] row : spResult) {
                    PlanManejoGeometriaEntity item2 = new PlanManejoGeometriaEntity();
                    item2.setIdPlanManejo((Integer) row[0]);
                    item2.setIdArchivo((Integer) row[1]);
                    item2.setTipoGeometria((String) row[2]);
                    item2.setCodigoGeometria((String) row[3]);
                    item2.setCodigoSeccion((String) row[4]);
                    item2.setCodigoSubSeccion((String) row[5]);
                    item2.setNombreCapa((String) row[6]);
                    item2.setColorCapa((String) row[7]);
                    item2.setGeometry_wkt((String) row[8]);
                    item2.setDescripcion((String) row[9]);
                    item2.setPropiedad((String) row[10]);
                    item2.setObservacion(row[11] == null ? null : (String) row[11]);
                    item2.setConforme(row[12] == null ? null : (Boolean) row[12]);
                    item2.setDetalle(row[13] == null ? null : (String) row[13]);
                    item2.setAsunto(row[14] == null ? null : (String) row[14]);
                    item2.setAcapite(row[15] == null ? null : (String) row[15]);
                    item2.setIdsCatastro(row[16] == null ? null : (String) row[16]);
                    item2.setIdPlanManejoGeometria(row[17] == null ? null : (Integer) row[17]);
                    item2.setIdPlanManejoGeometriaPadre(row[18] == null ? null : (Integer) row[18]);
                    item2.setArea(row[19] == null ? null : (Double) row[19]); 
                    item2.setNumeroCapa(row[20] == null ? null : (String) row[20]);
                    item2.setVertices(row[21] == null ? null : (String) row[21]);
                    objList.add(item2);
                }
            }
            result.setData(objList);
            result.setSuccess(true);
            return result;
        } catch (Exception e) {
            log.error("PlanManejoGeometriaRepository - listarPlanManejoGeometria" + "Ocurrió un error :"
                    + e.getMessage());
            result.setSuccess(false);
            result.setMessage("Ocurrió un error.");
            return result;
        }
    }

    ///
    /**
     * @autor: Ramiro Luque [01-06-2023]
     * @modificado:
     * @descripción: {Obtener las geometrias por filtro}
     * @param:PlanManejoGeometriaEntity
     */
    @Override
    public ResultClassEntity validarExistenciaPlanManejoGeometria(PlanManejoGeometriaEntity item) {
        ResultClassEntity result = new ResultClassEntity();
        List<PlanManejoGeometriaEntity> objList = new ArrayList<PlanManejoGeometriaEntity>();
        try {

            StoredProcedureQuery processStored = entityManager
                    .createStoredProcedureQuery("PlanManejo.pa_PlanManejoGeometria_ValidarExistencia");
            processStored.registerStoredProcedureParameter("IdPlanManejo", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("TipoGeometria", String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("CodigoGeometria", String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("CodigoSeccion", String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("CodigoSubSeccion", String.class, ParameterMode.IN);
            SpUtil.enableNullParams(processStored);
            processStored.setParameter("IdPlanManejo", item.getIdPlanManejo());
            processStored.setParameter("TipoGeometria", item.getTipoGeometria());
            processStored.setParameter("CodigoGeometria", item.getCodigoGeometria());
            processStored.setParameter("CodigoSeccion", item.getCodigoSeccion());
            processStored.setParameter("CodigoSubSeccion", item.getCodigoSubSeccion());

            processStored.execute();
            List<Object[]> spResult = processStored.getResultList();

            if (spResult.size() >= 1) {
                for (Object[] row : spResult) {
                    PlanManejoGeometriaEntity item2 = new PlanManejoGeometriaEntity();
                    item2.setIdPlanManejo((Integer) row[0]);
                    item2.setIdPlanManejoGeometria((Integer) row[1]);
                    item2.setIdArchivo((Integer) row[2]);
                    item2.setTipoGeometria((String) row[3]);
                    item2.setCodigoGeometria((String) row[4]);
                    item2.setCodigoSeccion((String) row[5]);
                    item2.setCodigoSubSeccion((String) row[6]);
                    objList.add(item2);
                }
            }
            result.setData(objList);
            result.setSuccess(true);
            return result;
        } catch (Exception e) {
            log.error("PlanManejoGeometriaRepository - validarExistenciaPlanManejoGeometria" + "Ocurrió un error :"
                    + e.getMessage());
            result.setSuccess(false);
            result.setMessage("Ocurrió un error.");
            return result;
        }
    }
    ///

    /**
     * @autor: Abner Valdez [15-12-2021]
     * @modificado:
     * @descripción: {Obtener las geometrias por filtro}
     * @param:PlanManejoGeometriaEntity
     */
    @Override
    public List<PlanManejoGeometriaEntity> obtenerAreaGeometria(PlanManejoGeometriaEntity item) {
        List<PlanManejoGeometriaEntity> objList = new ArrayList<PlanManejoGeometriaEntity>();
        try {

            StoredProcedureQuery processStored = entityManager
                    .createStoredProcedureQuery("dbo.pa_PlanManejoGeometria_ObtenerArea");
            processStored.registerStoredProcedureParameter("IdPlanManejo", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("TipoGeometria", String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("CodigoGeometria", String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("CodigoSeccion", String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("CodigoSubSeccion", String.class, ParameterMode.IN);
            SpUtil.enableNullParams(processStored);
            processStored.setParameter("IdPlanManejo", item.getIdPlanManejo());
            processStored.setParameter("TipoGeometria", item.getTipoGeometria());
            processStored.setParameter("CodigoGeometria", item.getCodigoGeometria());
            processStored.setParameter("CodigoSeccion", item.getCodigoSeccion());
            processStored.setParameter("CodigoSubSeccion", item.getCodigoSubSeccion());

            processStored.execute();
            List<Object[]> spResult = processStored.getResultList();

            if (spResult.size() >= 1) {
                for (Object[] row : spResult) {
                    PlanManejoGeometriaEntity item2 = new PlanManejoGeometriaEntity();
                    int srid = (Integer) row[1];
                    byte[] bytes = (byte[]) row[0];

                    GeometryFactory geometryFactory = JTSFactoryFinder.getGeometryFactory();
                    WKBReader reader = new WKBReader(geometryFactory);
                    Geometry geometry = reader.read(bytes);
                    geometry.setSRID(srid);
                    item2.setGeometry(geometry);
                    objList.add(item2);
                }
            }
            return objList;
        } catch (Exception e) {
            log.error("PlanManejoEvaluacionSubDetalleRepositoryImpl - obtenerAreaGeometria" + "Ocurrió un error :"
                    + e.getMessage());
            return null;
        }
    }

    /**
     * @autor: Abner Valdez [17-12-2021]
     * @modificado:
     * @descripción: {Eliminar PlanManejoGeometria archivo y/o capa}
     * @param:idArchivo,idUsuario
     */
    @Override
    public ResultClassEntity eliminarPlanManejoGeometriaArchivo(Integer idArchivo, Integer idUsuario) {
        ResultClassEntity result = new ResultClassEntity();
        try {

            StoredProcedureQuery processStored = entityManager
                    .createStoredProcedureQuery("PlanManejo.pa_PlanManejoGeometriaArchivo_Eliminar");
            processStored.registerStoredProcedureParameter("IdArchivo", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("IdUsuario", Integer.class, ParameterMode.IN);
            SpUtil.enableNullParams(processStored);
            processStored.setParameter("IdArchivo", idArchivo);
            processStored.setParameter("IdUsuario", idUsuario);

            processStored.execute();
            result.setData(idArchivo);
            result.setSuccess(true);
            result.setMessage("Se eliminó correctamente el archivo.");
            return result;
        } catch (Exception e) {
            log.error("PlanManejoEvaluacionSubDetalleRepositoryImpl - eliminarPlanManejoGeometriaArchivo"
                    + "Ocurrió un error :" + e.getMessage());
            result.setSuccess(false);
            result.setMessage("Ocurrió un error.");
            return result;
        }
    }

    /**
     * @autor: Abner Valdez [06-04-2022]
     * @modificado:
     * @descripción: {Actualiza el campo de Catastro de la tabla
     *               planmanejogeometria}
     * @param:PlanManejoGeometriaActualizarCatastroDto
     */
    @Override
    public ResultClassEntity actualizarCatastroPlanManejoGeometria(PlanManejoGeometriaActualizarCatastroDto item)
            throws Exception {

        ResultClassEntity result = new ResultClassEntity();
        try {
            StoredProcedureQuery processStored = entityManager
                    .createStoredProcedureQuery("dbo.pa_PlanManejoGeometria_ActualizarCatastro");
            processStored.registerStoredProcedureParameter("IdPlanManejo", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("IdsCatastro", String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("IdUsuarioRegistro", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("IdPlanManejoGeometria", Integer.class, ParameterMode.IN);
            SpUtil.enableNullParams(processStored);
            processStored.setParameter("IdPlanManejo", item.getIdPlanManejo());
            processStored.setParameter("IdsCatastro", item.getIdsCatastro());
            processStored.setParameter("IdUsuarioRegistro", item.getIdUsuarioRegistro());
            processStored.setParameter("IdPlanManejoGeometria", item.getIdPlanManejoGeometria());
            processStored.execute();
            result.setSuccess(true);
            result.setMessage("Se realizó el proceso correctamente.");
            return result;
        } catch (Exception e) {
            log.error("PlanManejoGeometriaRepositoryImpl - actualizarCatastroPlanManejoGeometria"
                    + "Ocurrió un error :" + e.getMessage());
            result.setSuccess(false);
            result.setMessage(
                    "Ocurrió un error. No se pudo actualizar el campo de catastro.");
            result.setInnerException(e.getMessage());
            return result;
        }
    }

    public List<Geometry> buscarGeometrias(Integer idPlanManejo, String codigoSeccion, String codigoSubSeccion)
            throws Exception {
        try {
            List<Geometry> items = new ArrayList<>();
            StoredProcedureQuery processStored = entityManager
                    .createStoredProcedureQuery("planManejo.pa_PlanManejoGeometria_BuscarGeometrias");
            processStored.registerStoredProcedureParameter("IdPlanManejo", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("CodigoSeccion", String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("CodigoSubSeccion", String.class, ParameterMode.IN);
            SpUtil.enableNullParams(processStored);
            processStored.setParameter("IdPlanManejo", idPlanManejo);
            processStored.setParameter("CodigoSeccion", codigoSeccion);
            processStored.setParameter("CodigoSubSeccion", codigoSubSeccion);

            processStored.execute();
            List<Object[]> results = processStored.getResultList();

            if (!results.isEmpty()) {
                for (Object[] row : results) {
                    int srid = (Integer) row[1];
                    byte[] bytes = (byte[]) row[0];
                    WKBReader reader = new WKBReader(JTSFactoryFinder.getGeometryFactory());
                    Geometry geometry = reader.read(bytes);
                    geometry.setSRID(srid);
                    items.add(geometry);
                }
            }
            return items;
        } catch (Exception ex) {
            log.error("PlanManejoEvaluacionSubDetalleRepositoryImpl - buscarGeometrias" 
            + "Ocurrió un error :" + ex.getMessage());
            throw ex;
        }
    }

    @Override
    public List<BloqueQuinquenalDto> listarNodoPrincipal(Integer idPlanManejo, String codigoSeccion, String codigoSubSeccion,String codigoTipoGeometria) throws Exception {
        try {
            List<BloqueQuinquenalDto> items = new ArrayList<>();
            StoredProcedureQuery processStored = entityManager
                    .createStoredProcedureQuery("PlanManejo.pa_PlanManejoGeometria_ListarBloqueQuinquenal");
            processStored.registerStoredProcedureParameter("idPlanManejo", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("codigoSeccion", String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("codigoSubSeccion", String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("tipoGeometria", String.class, ParameterMode.IN);
            SpUtil.enableNullParams(processStored);
            processStored.setParameter("idPlanManejo", idPlanManejo);
            processStored.setParameter("codigoSeccion", codigoSeccion);
            processStored.setParameter("codigoSubSeccion", codigoSubSeccion);
            processStored.setParameter("tipoGeometria", codigoTipoGeometria);
            processStored.execute();
            List<Object[]> results = processStored.getResultList();

            if (!results.isEmpty()) {
                for (Object[] row : results) {
                    BloqueQuinquenalDto item = new BloqueQuinquenalDto();
                    item.setId((Integer) row[0]);
                    item.setDescripcion((String) row[1]);
                    items.add(item);
                }
            }
            return items;
        } catch (Exception ex) {
            log.error("PlanManejoGeometriaRepositoryImpl - listarBloqueQuinquenal"
                    + "Ocurrió un error :" + ex.getMessage());
            throw ex;
        }
    }

    @Override
    public List<ParcelaCorteDto> listarParcelaCorta(Integer idPlanManejo, String codigoSeccion, String codigoSubSeccion,Integer idPlanManejoGeometria) throws Exception {
        try {
            List<ParcelaCorteDto> items = new ArrayList<>();
            StoredProcedureQuery processStored = entityManager
                    .createStoredProcedureQuery("PlanManejo.pa_PlanManejoGeometria_ListarParcelaCorta");
            processStored.registerStoredProcedureParameter("idPlanManejo", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("codigoSeccion", String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("codigoSubSeccion", String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("idPlanManejoGeometria", Integer.class, ParameterMode.IN);
            SpUtil.enableNullParams(processStored);
            processStored.setParameter("idPlanManejo", idPlanManejo);
            processStored.setParameter("codigoSeccion", codigoSeccion);
            processStored.setParameter("codigoSubSeccion", codigoSubSeccion);
            processStored.setParameter("idPlanManejoGeometria", idPlanManejoGeometria);
            processStored.execute();
            List<Object[]> results = processStored.getResultList();

            if (!results.isEmpty()) {
                for (Object[] row : results) {
                    ParcelaCorteDto item = new ParcelaCorteDto();
                    item.setId((Integer) row[0]);
                    item.setDescripcion((String) row[1]);
                    items.add(item);
                }
            }
            return items;
        } catch (Exception ex) {
            log.error("PlanManejoGeometriaRepositoryImpl - listarParcelaCorta"
                    + "Ocurrió un error :" + ex.getMessage());
            throw ex;
        }
    }

    @Override
    public List<TipoBosqueEntity> listarTipoBosque(Integer idPlanManejo, String codigoSeccion, String codigoSubSeccion,Integer idPlanManejoGeometria) throws Exception {
        try {
            List<TipoBosqueEntity> items = new ArrayList<>();
            StoredProcedureQuery processStored = entityManager
                    .createStoredProcedureQuery("PlanManejo.pa_PlanManejoGeometria_ListarTipoBosque");
            processStored.registerStoredProcedureParameter("idPlanManejo", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("codigoSeccion", String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("codigoSubSeccion", String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("idPlanManejoGeometria", Integer.class, ParameterMode.IN);
            SpUtil.enableNullParams(processStored);
            processStored.setParameter("idPlanManejo", idPlanManejo);
            processStored.setParameter("codigoSeccion", codigoSeccion);
            processStored.setParameter("codigoSubSeccion", codigoSubSeccion);
            processStored.setParameter("idPlanManejoGeometria", idPlanManejoGeometria);
            processStored.execute();
            List<Object[]> results = processStored.getResultList();

            if (!results.isEmpty()) {
                for (Object[] row : results) {
                    TipoBosqueEntity item = new TipoBosqueEntity();
                    item.setId((Integer) row[0]);
                    item.setDescripcion((String) row[1]);
                    item.setArea(((Double) row[2]).doubleValue());
                    //item.setGeometriaIntersectada((String) row[3]);
                    //item.setGeometria((String) row[4]);
                    items.add(item);
                }
            }
            return items;
        } catch (Exception ex) {
            log.error("PlanManejoGeometriaRepositoryImpl - listarTipoBosque"
                    + "Ocurrió un error :" + ex.getMessage());
            throw ex;
        }
    }
    
    @Override
    public List<TipoBosqueEntity> listarCatOrdenamiento(Integer idPlanManejo, String codigoSeccion, String codigoSubSeccion,Integer idPlanManejoGeometria,Integer idPlanManejoGeometriaBloque) throws Exception {
        try {
            List<TipoBosqueEntity> items = new ArrayList<>();
            StoredProcedureQuery processStored = entityManager
                    .createStoredProcedureQuery("PlanManejo.pa_PlanManejoGeometria_ListarCatOrdenamiento");
            processStored.registerStoredProcedureParameter("idPlanManejo", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("codigoSeccion", String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("codigoSubSeccion", String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("idPlanManejoGeometria", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("idPlanManejoGeometriaBloque", Integer.class, ParameterMode.IN);
            SpUtil.enableNullParams(processStored);
            processStored.setParameter("idPlanManejo", idPlanManejo);
            processStored.setParameter("codigoSeccion", codigoSeccion);
            processStored.setParameter("codigoSubSeccion", codigoSubSeccion);
            processStored.setParameter("idPlanManejoGeometria", idPlanManejoGeometria);
            processStored.setParameter("idPlanManejoGeometriaBloque", idPlanManejoGeometriaBloque);
            processStored.execute();
            List<Object[]> results = processStored.getResultList();

            if (!results.isEmpty()) {
                for (Object[] row : results) {
                    TipoBosqueEntity item = new TipoBosqueEntity();
                    item.setId((Integer) row[0]);
                    item.setDescripcion((String) row[1]);
                    item.setArea(((Double) row[2]).doubleValue());
                    items.add(item);
                }
            }
            return items;
        } catch (Exception ex) {
            log.error("PlanManejoGeometriaRepositoryImpl - listarCatOrdenamiento"
                    + "Ocurrió un error :" + ex.getMessage());
            throw ex;
        }
    }

    @Override
    public List<PlanManejoGeometriaParcelaCortaDto> listarParcelaCortabyContrato(Integer idContrato,Integer idPlanManejo) throws Exception {
        try {
            List<PlanManejoGeometriaParcelaCortaDto> items = new ArrayList<>();
            StoredProcedureQuery processStored = entityManager
                    .createStoredProcedureQuery("PlanManejo.pa_PlanManejoGeometria_ListarParcelaCortaByContrato");
            processStored.registerStoredProcedureParameter("idContrato", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("idPlanManejo", Integer.class, ParameterMode.IN);
            SpUtil.enableNullParams(processStored);
            processStored.setParameter("idContrato", idContrato);
            processStored.setParameter("idPlanManejo", idPlanManejo);
            processStored.execute();
            List<Object[]> results = processStored.getResultList();

            if (!results.isEmpty()) {
                for (Object[] row : results) {
                    PlanManejoGeometriaParcelaCortaDto item = new PlanManejoGeometriaParcelaCortaDto();
                    item.setIdPlanManejoGeometria((Integer) row[0]);
                    item.setNombreCapa((String) row[1]);
                    //item.setGeometria((String) row[2]);
                    item.setArea((Double) row[3]);
                    item.setBloqueQuinquenal((String) row[4]);
                    item.setParcelaCorta((String) row[5]);
                    item.setPropiedad((String) row[6]);
                    item.setSeleccionado((String) row[7]);
                    item.setIdPlanManejo((Integer) row[8]);
                    items.add(item);
                }
            }
            return items;
        } catch (Exception ex) {
            log.error("PlanManejoGeometriaRepositoryImpl - listarParcelaCortabyContrato"
                    + "Ocurrió un error :" + ex.getMessage());
            throw ex;
        }
    }

    @Override
    public Integer registrarPlanManejoGeometriaParcela(ParcelaCortaDto item) throws Exception {
        try {

            StoredProcedureQuery processStored = entityManager
                    .createStoredProcedureQuery("PlanManejo.pa_PlanManejoGeometriaParcela_Registrar");
            processStored.registerStoredProcedureParameter("idPlanManejo", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("idUsuarioRegistro", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("idPlanManejoGeometria", Integer.class, ParameterMode.IN);
            SpUtil.enableNullParams(processStored);
            processStored.setParameter("idPlanManejo", item.getIdPlanManejo());
            processStored.setParameter("idUsuarioRegistro", item.getIdUsuarioRegistro());
            processStored.setParameter("idPlanManejoGeometria", item.getIdPlanManejoGeometria());
            processStored.execute();
            return 0;
        } catch (Exception e) {
            log.error("PlanManejoGeometriaRepository - registrarPlanManejoGeometriaParcela"
                    + "Ocurrió un error :" + e.getMessage());
            return 0;
        }
    }

    @Override
    public Boolean eliminarPlanManejoGeometriaParcela(ParcelaCortaDto item) throws Exception {
        try {

            StoredProcedureQuery processStored = entityManager
                    .createStoredProcedureQuery("PlanManejo.pa_PlanManejoGeometriaParcela_Eliminar");
            processStored.registerStoredProcedureParameter("idPlanManejo", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("idUsuarioElimina", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("idPlanManejoGeometria", Integer.class, ParameterMode.IN);
            SpUtil.enableNullParams(processStored);
            processStored.setParameter("idPlanManejo", item.getIdPlanManejo());
            processStored.setParameter("idUsuarioElimina", item.getIdUsuarioRegistro());
            processStored.setParameter("idPlanManejoGeometria", item.getIdPlanManejoGeometria());
            processStored.execute();
            return true;
        } catch (Exception e) {
            log.error("PlanManejoGeometriaRepository - eliminarPlanManejoGeometriaParcela"
                    + "Ocurrió un error :" + e.getMessage());
            return false;
        }
    }
    @Override
    public List<FrenteCortaDto> listarFrenteCorta(Integer idPlanManejo,Integer idPlanManejoGeometria) throws Exception {
        try {
            List<FrenteCortaDto> items = new ArrayList<>();
            StoredProcedureQuery processStored = entityManager
                    .createStoredProcedureQuery("PlanManejo.pa_PlanManejoGeometria_ListarFrenteCorta");
            processStored.registerStoredProcedureParameter("idPlanManejo", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("idPlanManejoGeometria", Integer.class, ParameterMode.IN);
            SpUtil.enableNullParams(processStored);
            processStored.setParameter("idPlanManejo", idPlanManejo);
            processStored.setParameter("idPlanManejoGeometria", idPlanManejoGeometria);
            processStored.execute();
            List<Object[]> results = processStored.getResultList();

            if (!results.isEmpty()) {
                for (Object[] row : results) {
                    FrenteCortaDto item = new FrenteCortaDto();
                    item.setId((Integer) row[0]);
                    item.setDescripcion((String) row[1]);
                    //item.setGeometria((String) row[2]);
                    item.setArea((Double) row[3]);
                    items.add(item);
                }
            }
            return items;
        } catch (Exception ex) {
            log.error("PlanManejoGeometriaRepositoryImpl - listarFrenteCorta"
                    + "Ocurrió un error :" + ex.getMessage());
            throw ex;
        }
    }

    @Override
    public List<PlanManejoGeometriaParcelaCortaDto> listarParcelaPO(Integer idPlanManejoPO, String tipoGeometria) throws Exception {
        try {
            List<PlanManejoGeometriaParcelaCortaDto> items = new ArrayList<>();
            StoredProcedureQuery processStored = entityManager
                    .createStoredProcedureQuery("PlanManejo.pa_PlanManejoGeometria_ListarParcelaPO");
            processStored.registerStoredProcedureParameter("idPlanManejo", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("tipoGeometria", String.class, ParameterMode.IN);
            SpUtil.enableNullParams(processStored);
            processStored.setParameter("idPlanManejo", idPlanManejoPO);
            processStored.setParameter("tipoGeometria", tipoGeometria);
            processStored.execute();
            List<Object[]> results = processStored.getResultList();

            if (!results.isEmpty()) {
                for (Object[] row : results) {
                    PlanManejoGeometriaParcelaCortaDto item = new PlanManejoGeometriaParcelaCortaDto();
                    item.setIdPlanManejoGeometria((Integer) row[0]);
                    item.setIdPlanManejoGeometriaPadre((Integer) row[1]);
                    item.setIdPlanManejo((Integer) row[2]);
                    item.setIdPlanManejoPadre((Integer) row[3]);
                    item.setNroAnio((Integer) row[4]);
                    items.add(item);
                }
            }
            return items;
        } catch (Exception ex) {
            log.error("PlanManejoGeometriaRepositoryImpl - listarParcelaPO"
                    + "Ocurrió un error :" + ex.getMessage());
            throw ex;
        }
    }

    @Override
    public List<PlanManejoGeometriaAreaResponse> listarGeometriaPorArea(Integer idPlanManejo, String tipoGeometria) throws Exception {

        List<PlanManejoGeometriaAreaResponse> lista = new ArrayList<PlanManejoGeometriaAreaResponse>();

        try {
            StoredProcedureQuery processStored = entityManager.createStoredProcedureQuery("planmanejo.pa_geometria_ListarPorPlanManejo");
            processStored.registerStoredProcedureParameter("idPlanManejo", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("tipoGeometria", String.class, ParameterMode.IN);

            SpUtil.enableNullParams(processStored);
            processStored.setParameter("idPlanManejo",idPlanManejo);
            processStored.setParameter("tipoGeometria",tipoGeometria);

            processStored.execute();
            Double areaPorcentaje;
            BigDecimal area,areaTotal;
            List<Object[]> spResult = processStored.getResultList();
            if(spResult!=null){
                PlanManejoGeometriaAreaResponse temp = null;
                if (spResult.size() >= 1){
                    for (Object[] row : spResult) {

                        temp = new PlanManejoGeometriaAreaResponse();
                        temp.setDescripcion(row[0]==null?null:(String) row[0]);
                        temp.setArea(row[1]==null?BigDecimal.ZERO:(BigDecimal) row[1]);
                        temp.setAreaTotal(row[2]==null?BigDecimal.ZERO:(BigDecimal) row[2]);
                        area=row[1]==null?BigDecimal.ZERO:(BigDecimal) row[1];
                        areaTotal=row[2]==null?BigDecimal.ZERO:(BigDecimal) row[2];
                        areaPorcentaje= !areaTotal.equals(BigDecimal.ZERO) ?(area.multiply (BigDecimal.valueOf(100))).divide(areaTotal, 2, RoundingMode.DOWN).doubleValue():0.0;
                        temp.setAreaPorcentaje(BigDecimal.valueOf(areaPorcentaje));
                        lista.add(temp);
                    }
                }
            }

            return lista;
        } catch (Exception e) {
            log.error("PlanManejoGeometriaRepositoryImpl- listarGeometriaPorArea"+"Ocurrió un error :" + e.getMessage());
            throw e;
        }
    }


    @Override
    public boolean validarExistenciaTipoGeometria(Integer idPlanManejo, String tipoGeometria) throws Exception {
        boolean noExiste = true;
        try {

            StoredProcedureQuery processStored = entityManager
                    .createStoredProcedureQuery("PlanManejo.pa_PlanManejoGeometria_ValidarTipoGeometria");
            processStored.registerStoredProcedureParameter("idPlanManejo", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("tipoGeometria", String.class, ParameterMode.IN);
            SpUtil.enableNullParams(processStored);
            processStored.setParameter("idPlanManejo", idPlanManejo);
            processStored.setParameter("tipoGeometria",tipoGeometria);
            processStored.execute();
            List<Object[]> spResult = processStored.getResultList();
            if(spResult!=null){
                if (spResult.size() >= 1){
                    noExiste =  false;
                }
            }
            
        } catch (Exception e) {
            log.error("PlanManejoGeometriaRepository - validarExistenciaTipoGeometria"
                    + "Ocurrió un error :" + e.getMessage());
        }
        return noExiste;
    }
}
