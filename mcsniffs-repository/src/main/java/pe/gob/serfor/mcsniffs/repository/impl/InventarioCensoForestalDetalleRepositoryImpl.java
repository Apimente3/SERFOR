package pe.gob.serfor.mcsniffs.repository.impl;

import com.microsoft.sqlserver.jdbc.*;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.eclipse.persistence.annotations.Structure;
import org.hibernate.Session;
import org.hibernate.procedure.ProcedureOutputs;
import org.jboss.jca.adapters.jdbc.WrappedConnection;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import pe.gob.serfor.mcsniffs.entity.*;
import pe.gob.serfor.mcsniffs.entity.CoreCentral.EspecieForestalDto;
import pe.gob.serfor.mcsniffs.entity.Dto.InventarioCenso.*;
import pe.gob.serfor.mcsniffs.entity.Dto.TituloHabilitante.TituloHabilitanteArchivoDTO;
import pe.gob.serfor.mcsniffs.repository.InformacionGeneralRepository;
import pe.gob.serfor.mcsniffs.repository.InventarioCensoForestalDetalleRepository;
import pe.gob.serfor.mcsniffs.repository.util.SpUtil;

import javax.persistence.EntityManager;
import javax.persistence.ParameterMode;
import javax.persistence.PersistenceContext;
import javax.persistence.StoredProcedureQuery;
import javax.sql.DataSource;

import java.io.*;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Types;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;


@Repository
public class InventarioCensoForestalDetalleRepositoryImpl implements InventarioCensoForestalDetalleRepository {
    private static final Logger log = LogManager.getLogger(InventarioCensoForestalDetalleRepositoryImpl.class);

    @PersistenceContext
    private EntityManager em;
    @Autowired
    DataSource datasource;

    @Override
    public ResultClassEntity listarEspeciesPorPlanManejo(Integer idPlanManejo, String tipoRegistro, String tipo) throws Exception {
        ResultClassEntity result = new ResultClassEntity();
        StoredProcedureQuery processStored = em.createStoredProcedureQuery("PlanManejo.pa_InventarioCenso_Especies_Listar ");
        processStored.registerStoredProcedureParameter("idPlanManejo", Integer.class, ParameterMode.IN);
        processStored.registerStoredProcedureParameter("tipoRegistro", String.class, ParameterMode.IN);
        processStored.registerStoredProcedureParameter("tipo", String.class, ParameterMode.IN);
        SpUtil.enableNullParams(processStored);
        processStored.setParameter("idPlanManejo", idPlanManejo);
        processStored.setParameter("tipoRegistro", tipoRegistro);
        processStored.setParameter("tipo", tipo);
        try {
            // Execute query
            processStored.execute();

            List<ActividadAprovechamientoEspecieEntity> lsEspeciesRegistradas = new ArrayList<>();
            List<Object[]> spResult = processStored.getResultList();
            if (spResult.size() >= 1) {
                ActividadAprovechamientoEspecieEntity es = null;
                for (Object[] row_ : spResult) {
                    es = new ActividadAprovechamientoEspecieEntity();
                    es.setIdActividadaprovechamientoEspecie(row_[0] == null ? null : (Integer) row_[0]);
                    es.setIdNombreComun(row_[1] == null ? null : (Integer) row_[1]);
                    es.setIdNombreCientifico(row_[2] == null ? null : (Integer) row_[2]);
                    es.setNombreComun(row_[3] == null ? null : (String) row_[3]);
                    es.setNombreCientifico(row_[4] == null ? null : (String) row_[4]);
                    es.setFamilia(row_[5] == null ? null : (String) row_[5]);
                    es.setDmc(row_[6] == null ? null : (BigDecimal) row_[6]);
                    es.setCodigoProductos(row_[7] == null ? null : (String) row_[7]);
                    es.setNombreProductos(row_[8] == null ? null : (String) row_[8]);
                    es.setCodigoTipoActividadAprovechamiento(row_[9] == null ? null : (String) row_[9]);
                    es.setCodigoSubTipoActividadAprovedhamiento(row_[10] == null ? null : (String) row_[10]);
                    lsEspeciesRegistradas.add(es);
                }
            }
            result.setData(lsEspeciesRegistradas);
            result.setSuccess(true);
            result.setMessage("Se lista la información correctamente.");
            return result;

        } finally {
            try {
                processStored.unwrap(ProcedureOutputs.class).release();
            } catch (Exception e) {
            }
        }
    }

    @Override
    public ResultEntity GuardarInvenCensoFore(InventarioCensoForestalEntity inventario) throws Exception {
        ResultEntity result = new ResultEntity();
        try {
            StoredProcedureQuery processStored = em.createStoredProcedureQuery("PlanManejo.pa_InventarioCensoForestal_Guardar");
            processStored.registerStoredProcedureParameter("idUsuarioRegistro", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("codigoGeneral", String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("subCodigoGeneral", String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("idPlanManejo", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("idInvenCensoForestal", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("intenCosecha", BigDecimal.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("porceSemill", BigDecimal.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("porceAprove", BigDecimal.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("dcmPromedio", BigDecimal.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("ticIncremento", BigDecimal.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("codigoMetodocarga", Character.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("idArchivo", Integer.class, ParameterMode.IN);

            SpUtil.enableNullParams(processStored);
            processStored.setParameter("idUsuarioRegistro", inventario.getIdUsuarioRegistro());
            processStored.setParameter("codigoGeneral", inventario.getCodigoGeneral());
            processStored.setParameter("subCodigoGeneral", inventario.getSubCodigoGeneral());
            processStored.setParameter("idPlanManejo", inventario.getIdPlanManejo());
            processStored.setParameter("idInvenCensoForestal", inventario.getIdInvenCensoForestal());
            processStored.setParameter("intenCosecha", inventario.getIntenCosecha());
            processStored.setParameter("porceSemill", inventario.getPorceSemill());
            processStored.setParameter("porceAprove", inventario.getPorceAprove());
            processStored.setParameter("dcmPromedio", inventario.getDcmPromedio());
            processStored.setParameter("ticIncremento", inventario.getTicIncremento());
            processStored.setParameter("codigoMetodocarga", inventario.getCodigoMetodocarga());
            processStored.setParameter("idArchivo", inventario.getIdArchivo());
            processStored.execute();

            List<Object[]> spResult = processStored.getResultList();
            if (spResult.size() >= 1) {
                for (Object row : spResult) {
                    result.setCodigo(SpUtil.toInteger(row));
                }
            }

            result.setIsSuccess(true);
            result.setMessage("Se registro correctamente");
            return result;
        } catch (Exception e) {
            log.error("CensoForestalRepositoryImpl - registrarCensoForestal" + "Ocurrió un error :" + e.getMessage());
            result.setCodigo(-1);
            result.setIsSuccess(false);
            result.setMessage(e.getMessage());
            throw e;
        }
    }

    @Override
    public ResultEntity ListarInvenCensoFore(InventarioCensoForestalEntity inventario) throws Exception {
        ResultEntity result = new ResultEntity();
        List<InventarioCensoForestalEntity> lista = new ArrayList<InventarioCensoForestalEntity>();
        try {
            StoredProcedureQuery processStored = em.createStoredProcedureQuery("PlanManejo.pa_InventarioCensoForestal_Listar");
            processStored.registerStoredProcedureParameter("codigoGeneral", String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("subCodigoGeneral", String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("idPlanManejo", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("idInvenCensoForestal", Integer.class, ParameterMode.IN);
            SpUtil.enableNullParams(processStored);
            processStored.setParameter("codigoGeneral", inventario.getCodigoGeneral());
            processStored.setParameter("subCodigoGeneral", inventario.getSubCodigoGeneral());
            processStored.setParameter("idPlanManejo", inventario.getIdPlanManejo());
            processStored.setParameter("idInvenCensoForestal", inventario.getIdInvenCensoForestal());
            processStored.execute();
            List<Object[]> spResult = processStored.getResultList();
            if (spResult.size() >= 1) {
                for (Object[] row : spResult) {
                    InventarioCensoForestalEntity temp = new InventarioCensoForestalEntity();
                    temp.setIdInvenCensoForestal(SpUtil.toInteger(row[0]));
                    temp.setIntenCosecha(SpUtil.toBigDecimal(row[1]));
                    temp.setPorceSemill(SpUtil.toBigDecimal(row[2]));
                    temp.setPorceAprove(SpUtil.toBigDecimal(row[3]));
                    temp.setDcmPromedio(SpUtil.toBigDecimal(row[4]));
                    temp.setTicIncremento(SpUtil.toBigDecimal(row[5]));
                    temp.setCodigoGeneral(SpUtil.toString(row[6]));
                    temp.setSubCodigoGeneral(SpUtil.toString(row[7]));

                    lista.add(temp);
                }
            }
            result.setData(lista);
            result.setIsSuccess(true);
            result.setMessage(lista.size() > 0 ? "Se listo correctamente" : "No se encontraron registros");
            return result;
        } catch (Exception e) {
            log.error("CensoForestalRepositoryImpl - ListarTipoBosque" + "Ocurrió un error :" + e.getMessage());
            result.setCodigo(-1);
            result.setIsSuccess(false);
            result.setMessage(e.getMessage());
            throw e;
        }
    }

    @Override
    public ResultClassEntity listarEspeciesProtegerPorPlanManejo(Integer idPlanManejo, String tipoRegistro) throws Exception {
        ResultClassEntity result = new ResultClassEntity();
        StoredProcedureQuery processStored = em.createStoredProcedureQuery("PlanManejo.pa_InventarioCenso_EspeciesProteger_Listar ");
        processStored.registerStoredProcedureParameter("idPlanManejo", Integer.class, ParameterMode.IN);
        processStored.registerStoredProcedureParameter("tipoRegistro", String.class, ParameterMode.IN);
        SpUtil.enableNullParams(processStored);
        processStored.setParameter("idPlanManejo", idPlanManejo);
        processStored.setParameter("tipoRegistro", tipoRegistro);
        try {
            // Execute query
            processStored.execute();

            List<InventarioCensoDetalleDTO> lsEspeciesRegistradas = new ArrayList<>();
            List<Object[]> spResult = processStored.getResultList();
            if (spResult.size() >= 1) {
                InventarioCensoDetalleDTO es = null;
                for (Object[] row_ : spResult) {
                    es = new InventarioCensoDetalleDTO();
                    es.setIdInventariocensoforestalDetalle(row_[0] == null ? null : (Integer) row_[0]);
                    es.setIdNombreComun(row_[1] == null ? null : (Integer) row_[1]);
                    es.setIdNombreCientifico(row_[2] == null ? null : (Integer) row_[2]);
                    es.setNombreComun(row_[3] == null ? null : (String) row_[3]);
                    es.setNombreCientifico(row_[4] == null ? null : (String) row_[4]);
                    lsEspeciesRegistradas.add(es);
                }
            }
            result.setData(lsEspeciesRegistradas);
            result.setSuccess(true);
            result.setMessage("Se lista la información correctamente.");
            return result;

        } catch (Exception e) {
            log.error("InventarioCensoForestalRepositoryImpl - listarEspeciesProtegerPorPlanManejo" + "Ocurrió un error :" + e.getMessage());
            throw e;
        }
    }

    @Override
    public ResultClassEntity listarEspeciesManejarPorPlanManejo(Integer idPlanManejo, String tipoRegistro) throws Exception {
        ResultClassEntity result = new ResultClassEntity();
        StoredProcedureQuery processStored = em.createStoredProcedureQuery("PlanManejo.pa_InventarioCenso_EspeciesManejar_Listar ");
        processStored.registerStoredProcedureParameter("idPlanManejo", Integer.class, ParameterMode.IN);
        processStored.registerStoredProcedureParameter("tipoRegistro", String.class, ParameterMode.IN);
        SpUtil.enableNullParams(processStored);
        processStored.setParameter("idPlanManejo", idPlanManejo);
        processStored.setParameter("tipoRegistro", tipoRegistro);
        try {
            // Execute query
            processStored.execute();

            List<InventarioCensoDetalleDTO> lsEspeciesRegistradas = new ArrayList<>();
            List<Object[]> spResult = processStored.getResultList();
            if (spResult.size() >= 1) {
                InventarioCensoDetalleDTO es = null;
                for (Object[] row_ : spResult) {
                    es = new InventarioCensoDetalleDTO();
                    es.setIdInventariocensoforestalDetalle(row_[0] == null ? null : (Integer) row_[0]);
                    es.setIdNombreComun(row_[1] == null ? null : (Integer) row_[1]);
                    es.setIdNombreCientifico(row_[2] == null ? null : (Integer) row_[2]);
                    es.setNombreComun(row_[3] == null ? null : (String) row_[3]);
                    es.setNombreCientifico(row_[4] == null ? null : (String) row_[4]);
                    es.setDmc(row_[5] == null ? null : (BigDecimal) row_[5]);
                    es.setDmcPropuesto(row_[6] == null ? null : (BigDecimal) row_[6]);
                    es.setCategoria(row_[7] == null ? null : (String) row_[7]);
                    lsEspeciesRegistradas.add(es);
                }
            }
            result.setData(lsEspeciesRegistradas);
            result.setSuccess(true);
            result.setMessage("Se lista la información correctamente.");
            return result;

        } catch (Exception e) {
            log.error("InventarioCensoForestalRepositoryImpl - listarEspeciesManejarPorPlanManejo" + "Ocurrió un error :" + e.getMessage());
            throw e;
        }
    }

    @Override
    public List<InventarioForestalAnexo3DTO> ListarInventarioForestalAnexo3(Integer idPlanManejo) {
        StoredProcedureQuery processStored = em.createStoredProcedureQuery("PlanManejo.PA_INVENTARIO_ANEXO3_POTENCIAL ");
        processStored.registerStoredProcedureParameter("idPlanManejo", Integer.class, ParameterMode.IN);
        SpUtil.enableNullParams(processStored);
        processStored.setParameter("idPlanManejo", idPlanManejo);
        try {
            // Execute query
            processStored.execute();

            List<InventarioForestalAnexo3DTO> lstInventarioForestalAnexo3 = new ArrayList<>();
            List<Object[]> spResult = processStored.getResultList();
            if (spResult.size() >= 1) {
                InventarioForestalAnexo3DTO inv = null;
                for (Object[] row_ : spResult) {
                    inv = new InventarioForestalAnexo3DTO();
                    inv.setIdPlanManejo(row_[0] == null ? null : (Integer) row_[0]);
                    inv.setIdBloque(row_[1] == null ? null : (Integer) row_[1]);
                    inv.setTxBloque(row_[2] == null ? null : (String) row_[2]);
                    inv.setAreaBloque(row_[3] == null ? null : (BigDecimal) row_[3]);
                    inv.setIdTipoBosque(row_[4] == null ? null : (Integer) row_[4]);
                    inv.setTxTipoBosque(row_[5] == null ? null : (String) row_[5]);
                    inv.setAreaTipoBosque(row_[6] == null ? null : (BigDecimal) row_[6]);
                    inv.setNombreBloque(row_[7] == null ? null : (String) row_[7]);
                    lstInventarioForestalAnexo3.add(inv);
                }
            }
            return lstInventarioForestalAnexo3;
        } catch (Exception e) {
            log.error("InventarioCensoForestalRepositoryImpl - ListarInventarioForestalAnexo3" + "Ocurrió un error :" + e.getMessage());
            //throw e;
            return new ArrayList<>();
        }
    }

    @Override
    public List<InventarioForestalAnexo3DetalleDTO> ListarInventarioForestalAnexo3Detalle(Integer idPlanManejo, Integer idBloque, Integer idTipoBosque, BigDecimal areaTipoBosque) {
        ResultClassEntity result = new ResultClassEntity();
        StoredProcedureQuery processStored = em.createStoredProcedureQuery("PlanManejo.PA_INVENTARIO_ANEXO3_POTENCIAL_DETALLE ");
        processStored.registerStoredProcedureParameter("idPlanManejo", Integer.class, ParameterMode.IN);
        processStored.registerStoredProcedureParameter("idBloque", Integer.class, ParameterMode.IN);
        processStored.registerStoredProcedureParameter("idTipoBosque", Integer.class, ParameterMode.IN);
        processStored.registerStoredProcedureParameter("areaTipoBosque", BigDecimal.class, ParameterMode.IN);
        SpUtil.enableNullParams(processStored);
        processStored.setParameter("idPlanManejo", idPlanManejo);
        processStored.setParameter("idBloque", idBloque);
        processStored.setParameter("idTipoBosque", idTipoBosque);
        processStored.setParameter("areaTipoBosque", areaTipoBosque);
        System.out.println("idPlanManejo: " + idPlanManejo);
        System.out.println("idBloque: " + idBloque);
        System.out.println("idTipoBosque: " + idTipoBosque);
        try {
            // Execute query
            processStored.execute();

            List<InventarioForestalAnexo3DetalleDTO> lstInventarioForestalAnexo3Detalle = new ArrayList<>();
            List<Object[]> spResult = processStored.getResultList();
            if (spResult.size() >= 1) {
                InventarioForestalAnexo3DetalleDTO invd = null;
                for (Object[] row_ : spResult) {
                    invd = new InventarioForestalAnexo3DetalleDTO();
                    invd.setIdNombrecomun(row_[0] == null ? null : (Integer) row_[0]);
                    invd.setNombreComun(row_[1] == null ? null : (String) row_[1]);
                    invd.setIdBloque(row_[2] == null ? null : (Integer) row_[2]);
                    invd.setBloque(row_[3] == null ? null : (String) row_[3]);
                    invd.setIdTipoBosque(row_[4] == null ? null : (Integer) row_[4]);
                    invd.setN20a30(row_[5] == null ? null : (BigDecimal) row_[5]);
                    invd.setN30a40(row_[6] == null ? null : (BigDecimal) row_[6]);
                    invd.setN40a50(row_[7] == null ? null : (BigDecimal) row_[7]);
                    invd.setN50a60(row_[8] == null ? null : (BigDecimal) row_[8]);
                    invd.setN60a70(row_[9] == null ? null : (BigDecimal) row_[9]);
                    invd.setN70amas(row_[10] == null ? null : (BigDecimal) row_[10]);
                    invd.setAb20a30(row_[11] == null ? null : (BigDecimal) row_[11]);
                    invd.setAb30a40(row_[12] == null ? null : (BigDecimal) row_[12]);
                    invd.setAb40a50(row_[13] == null ? null : (BigDecimal) row_[13]);
                    invd.setAb50a60(row_[14] == null ? null : (BigDecimal) row_[14]);
                    invd.setAb60a70(row_[15] == null ? null : (BigDecimal) row_[15]);
                    invd.setAb70amas(row_[16] == null ? null : (BigDecimal) row_[16]);
                    invd.setV20a30(row_[17] == null ? null : (BigDecimal) row_[17]);
                    invd.setV30a40(row_[18] == null ? null : (BigDecimal) row_[18]);
                    invd.setV40a50(row_[19] == null ? null : (BigDecimal) row_[19]);
                    invd.setV50a60(row_[20] == null ? null : (BigDecimal) row_[20]);
                    invd.setV60a70(row_[21] == null ? null : (BigDecimal) row_[21]);
                    invd.setV70amas(row_[22] == null ? null : (BigDecimal) row_[22]);
                    invd.setTotalN(row_[23] == null ? null : (BigDecimal) row_[23]);
                    invd.setTotalAb(row_[24] == null ? null : (BigDecimal) row_[24]);
                    invd.setTotalV(row_[25] == null ? null : (BigDecimal) row_[25]);
                    invd.setTotalNha(row_[26] == null ? null : (BigDecimal) row_[26]);
                    invd.setTotalAbha(row_[27] == null ? null : (BigDecimal) row_[27]);
                    invd.setTotalVha(row_[28] == null ? null : (BigDecimal) row_[28]);
                    lstInventarioForestalAnexo3Detalle.add(invd);
                }
            }
            System.out.println("lstInventarioForestalAnexo3Detalle: " + lstInventarioForestalAnexo3Detalle.size());
            return lstInventarioForestalAnexo3Detalle;

        } catch (Exception e) {
            log.error("InventarioCensoForestalRepositoryImpl - ListarInventarioForestalAnexo3Detalle" + "Ocurrió un error :" + e.getMessage());
            throw e;
        }

    }

    @Override
    public List<InventarioForestalAnexo3DetalleDTO> ListarInventarioForestalFustalConcesionDetalle(Integer idPlanManejo, Integer idBloque, Integer idTipoBosque, BigDecimal areaTipoBosque) {
        ResultClassEntity result = new ResultClassEntity();
        StoredProcedureQuery processStored = em.createStoredProcedureQuery("PlanManejo.PA_INVENTARIO_CONCESION_FUSTAL_DETALLE ");
        processStored.registerStoredProcedureParameter("idPlanManejo", Integer.class, ParameterMode.IN);
        processStored.registerStoredProcedureParameter("idBloque", Integer.class, ParameterMode.IN);
        processStored.registerStoredProcedureParameter("idTipoBosque", Integer.class, ParameterMode.IN);
        processStored.registerStoredProcedureParameter("areaTipoBosque", BigDecimal.class, ParameterMode.IN);
        SpUtil.enableNullParams(processStored);
        processStored.setParameter("idPlanManejo", idPlanManejo);
        processStored.setParameter("idBloque", idBloque);
        processStored.setParameter("idTipoBosque", idTipoBosque);
        processStored.setParameter("areaTipoBosque", areaTipoBosque);
        System.out.println("idPlanManejo: " + idPlanManejo);
        System.out.println("idBloque: " + idBloque);
        System.out.println("idTipoBosque: " + idTipoBosque);
        try {
            // Execute query
            processStored.execute();

            List<InventarioForestalAnexo3DetalleDTO> lstInventarioForestalAnexo3Detalle = new ArrayList<>();
            List<Object[]> spResult = processStored.getResultList();
            if (spResult.size() >= 1) {
                InventarioForestalAnexo3DetalleDTO invd = null;
                for (Object[] row_ : spResult) {
                    invd = new InventarioForestalAnexo3DetalleDTO();
                    invd.setIdNombrecomun(row_[0] == null ? null : (Integer) row_[0]);
                    invd.setNombreComun(row_[1] == null ? null : (String) row_[1]);
                    invd.setIdBloque(row_[2] == null ? null : (Integer) row_[2]);
                    invd.setBloque(row_[3] == null ? null : (String) row_[3]);
                    invd.setIdTipoBosque(row_[4] == null ? null : (Integer) row_[4]);

                    invd.setN10a15(row_[5] == null ? null : (BigDecimal) row_[5]);
                    invd.setN15a20(row_[6] == null ? null : (BigDecimal) row_[6]);

                    invd.setAb10a15(row_[7] == null ? null : (BigDecimal) row_[7]);
                    invd.setAb15a20(row_[8] == null ? null : (BigDecimal) row_[8]);

                    //invd.setV10a15(row_[9] == null ? null : (BigDecimal) row_[9]);
                    //invd.setV15a20(row_[10] == null ? null : (BigDecimal) row_[10]);

                    invd.setTotalN(row_[9] == null ? null : (BigDecimal) row_[9]);
                    invd.setTotalAb(row_[10] == null ? null : (BigDecimal) row_[10]);
                    //invd.setTotalV(row_[25] == null ? null : (BigDecimal) row_[25]);
                    invd.setTotalNha(row_[11] == null ? null : (BigDecimal) row_[11]);
                    invd.setTotalAbha(row_[12] == null ? null : (BigDecimal) row_[12]);
                    //invd.setTotalVha(row_[28] == null ? null : (BigDecimal) row_[28]);

                    lstInventarioForestalAnexo3Detalle.add(invd);
                }
            }
            System.out.println("lstInventarioForestalAnexo3Detalle: " + lstInventarioForestalAnexo3Detalle.size());
            return lstInventarioForestalAnexo3Detalle;

        } catch (Exception e) {
            log.error("InventarioCensoForestalRepositoryImpl - ListarInventarioForestalAnexo3Detalle" + "Ocurrió un error :" + e.getMessage());
            throw e;
        }

    }

    //PERMISOS
    @Override
    public List<InventarioForestalAnexo3DetalleDTO> ListarInventarioForestalPotencialPermisosDetalle(Integer idPlanManejo, Integer idBloque, Integer idTipoBosque) {
        ResultClassEntity result = new ResultClassEntity();
        StoredProcedureQuery processStored = em.createStoredProcedureQuery("PlanManejo.PA_INVENTARIO_PERMISOS_POTENCIAL_DETALLE ");
        processStored.registerStoredProcedureParameter("idPlanManejo", Integer.class, ParameterMode.IN);
        processStored.registerStoredProcedureParameter("idBloque", Integer.class, ParameterMode.IN);
        processStored.registerStoredProcedureParameter("idTipoBosque", Integer.class, ParameterMode.IN);
        SpUtil.enableNullParams(processStored);
        processStored.setParameter("idPlanManejo", idPlanManejo);
        processStored.setParameter("idBloque", idBloque);
        processStored.setParameter("idTipoBosque", idTipoBosque);
        System.out.println("idPlanManejo: " + idPlanManejo);
        System.out.println("idBloque: " + idBloque);
        System.out.println("idTipoBosque: " + idTipoBosque);
        try {
            // Execute query
            processStored.execute();

            List<InventarioForestalAnexo3DetalleDTO> lstInventarioForestalAnexo3Detalle = new ArrayList<>();
            List<Object[]> spResult = processStored.getResultList();
            if (spResult.size() >= 1) {
                InventarioForestalAnexo3DetalleDTO invd = null;
                for (Object[] row_ : spResult) {
                    invd = new InventarioForestalAnexo3DetalleDTO();
                    invd.setIdNombrecomun(row_[0] == null ? null : (Integer) row_[0]);
                    invd.setNombreComun(row_[1] == null ? null : (String) row_[1]);
                    invd.setIdBloque(row_[2] == null ? null : (Integer) row_[2]);
                    invd.setBloque(row_[3] == null ? null : (String) row_[3]);
                    invd.setIdTipoBosque(row_[4] == null ? null : (Integer) row_[4]);
                    //invd.setN20a30(row_[5] == null ? null : (BigDecimal) row_[5]);
                    invd.setN30a40(row_[5] == null ? null : (BigDecimal) row_[5]);
                    invd.setN40a50(row_[6] == null ? null : (BigDecimal) row_[6]);
                    invd.setN50a60(row_[7] == null ? null : (BigDecimal) row_[7]);
                    invd.setN60a70(row_[8] == null ? null : (BigDecimal) row_[8]);
                    invd.setN70a80(row_[9] == null ? null : (BigDecimal) row_[9]);
                    invd.setN80a90(row_[10] == null ? null : (BigDecimal) row_[10]);
                    invd.setN90amas(row_[11] == null ? null : (BigDecimal) row_[11]);
                    //invd.setAb20a30(row_[11] == null ? null : (BigDecimal) row_[11]);
                    invd.setAb30a40(row_[12] == null ? null : (BigDecimal) row_[12]);
                    invd.setAb40a50(row_[13] == null ? null : (BigDecimal) row_[13]);
                    invd.setAb50a60(row_[14] == null ? null : (BigDecimal) row_[14]);
                    invd.setAb60a70(row_[15] == null ? null : (BigDecimal) row_[15]);
                    invd.setAb70a80(row_[16] == null ? null : (BigDecimal) row_[16]);
                    invd.setAb80a90(row_[17] == null ? null : (BigDecimal) row_[17]);
                    invd.setAb90amas(row_[18] == null ? null : (BigDecimal) row_[18]);
                    //invd.setV20a30(row_[17] == null ? null : (BigDecimal) row_[17]);
                    invd.setV30a40(row_[19] == null ? null : (BigDecimal) row_[19]);
                    invd.setV40a50(row_[20] == null ? null : (BigDecimal) row_[20]);
                    invd.setV50a60(row_[21] == null ? null : (BigDecimal) row_[21]);
                    invd.setV60a70(row_[22] == null ? null : (BigDecimal) row_[22]);
                    invd.setV70a80(row_[23] == null ? null : (BigDecimal) row_[23]);
                    invd.setV80a90(row_[24] == null ? null : (BigDecimal) row_[24]);
                    invd.setV90amas(row_[25] == null ? null : (BigDecimal) row_[25]);
                    lstInventarioForestalAnexo3Detalle.add(invd);
                }
            }
            System.out.println("lstInventarioForestalAnexo3Detalle: " + lstInventarioForestalAnexo3Detalle.size());
            return lstInventarioForestalAnexo3Detalle;

        } catch (Exception e) {
            log.error("InventarioCensoForestalRepositoryImpl - ListarInventarioForestalAnexo3Detalle" + "Ocurrió un error :" + e.getMessage());
            throw e;
        }

    }

    @Override
    public List<InventarioForestalAnexo3DetalleDTO> ListarInventarioForestalFustalPermisosDetalle(Integer idPlanManejo, Integer idBloque, Integer idTipoBosque) {
        ResultClassEntity result = new ResultClassEntity();
        StoredProcedureQuery processStored = em.createStoredProcedureQuery("PlanManejo.PA_INVENTARIO_PERMISOS_FUSTAL_DETALLE ");
        processStored.registerStoredProcedureParameter("idPlanManejo", Integer.class, ParameterMode.IN);
        processStored.registerStoredProcedureParameter("idBloque", Integer.class, ParameterMode.IN);
        processStored.registerStoredProcedureParameter("idTipoBosque", Integer.class, ParameterMode.IN);
        SpUtil.enableNullParams(processStored);
        processStored.setParameter("idPlanManejo", idPlanManejo);
        processStored.setParameter("idBloque", idBloque);
        processStored.setParameter("idTipoBosque", idTipoBosque);
        System.out.println("idPlanManejo: " + idPlanManejo);
        System.out.println("idBloque: " + idBloque);
        System.out.println("idTipoBosque: " + idTipoBosque);
        try {
            // Execute query
            processStored.execute();

            List<InventarioForestalAnexo3DetalleDTO> lstInventarioForestalAnexo3Detalle = new ArrayList<>();
            List<Object[]> spResult = processStored.getResultList();
            if (spResult.size() >= 1) {
                InventarioForestalAnexo3DetalleDTO invd = null;
                for (Object[] row_ : spResult) {
                    invd = new InventarioForestalAnexo3DetalleDTO();
                    invd.setIdNombrecomun(row_[0] == null ? null : (Integer) row_[0]);
                    invd.setNombreComun(row_[1] == null ? null : (String) row_[1]);
                    invd.setIdBloque(row_[2] == null ? null : (Integer) row_[2]);
                    invd.setBloque(row_[3] == null ? null : (String) row_[3]);
                    invd.setIdTipoBosque(row_[4] == null ? null : (Integer) row_[4]);

                    invd.setN10a20(row_[5] == null ? null : (BigDecimal) row_[5]);
                    invd.setN20a30(row_[6] == null ? null : (BigDecimal) row_[6]);

                    invd.setAb10a20(row_[7] == null ? null : (BigDecimal) row_[7]);
                    invd.setAb20a30(row_[8] == null ? null : (BigDecimal) row_[8]);

                    invd.setV10a20(row_[9] == null ? null : (BigDecimal) row_[9]);
                    invd.setV20a30(row_[10] == null ? null : (BigDecimal) row_[10]);

                    lstInventarioForestalAnexo3Detalle.add(invd);
                }
            }
            System.out.println("lstInventarioForestalAnexo3Detalle: " + lstInventarioForestalAnexo3Detalle.size());
            return lstInventarioForestalAnexo3Detalle;

        } catch (Exception e) {
            log.error("InventarioCensoForestalRepositoryImpl - ListarInventarioForestalAnexo3Detalle" + "Ocurrió un error :" + e.getMessage());
            throw e;
        }

    }
    //FIN PERMISOS

    public ResultEntity GuardarInventarioCensoForestalDetalle(InventarioCensoForestalDetalleEntity inventario) throws Exception {
        ResultEntity result = new ResultEntity();
        try {
            StoredProcedureQuery processStored = em.createStoredProcedureQuery("PlanManejo.pa_InventarioCensoForestalDetalle_Guardar");
            processStored.setHint("javax.persistence.query.timeout", 50000);
            processStored.registerStoredProcedureParameter("idInventarioCensoForestal", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("idParcela", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("parcela", String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("idBloque", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("bloque", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("unidadTrabajo", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("faja", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("idTipoBosque", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("idTipoRecurso", String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("idNombreComun", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("idNombreCientifico", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("nombreComun", String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("nombreCientifico", String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("nombreNativo", String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("nombreComercial", String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("nombreAlterno", String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("familia", String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("descripcion", String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("numeroArbol", String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("codigoArbol", String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("codigoArbolMc", String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("dmc", Double.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("dmcPropuesto", Double.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("dap", Double.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("alturaComercial", Double.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("alturaTotal", Double.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("codigoCalidadFuste", String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("calidadFuste", String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("volumen", Double.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("factorForma", Double.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("categoriaDiametrica", Double.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("idCategoriaVegetacion", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("categoriaVegetacion", String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("idCondicionArbol", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("condicionArbol", String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("mortandad", Boolean.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("codigoEstadoFitoSanitario", String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("estadoFitoSanitario", String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("zona", String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("coordenadaEste", Double.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("coordenaddNorte", Double.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("categoria", String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("codigoEstadoArbol", String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("cantidad", Double.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("codigoUnidadMedida", String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("productoTipo", String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("fechaTala", Date.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("volumenTala", Double.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("fechaTrozado", Date.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("volumenTrozado", Double.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("nota", String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("geometria", String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("imagen", String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("audio", String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("areaBasal", Double.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("arbolesHa", Double.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("areaBasalHa", Double.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("volumenHa", Double.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("idUsuarioRegistro", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("tipoBosque", String.class, ParameterMode.IN);

            SpUtil.enableNullParams(processStored);
            processStored.setParameter("idInventarioCensoForestal", inventario.getIdInventarioCensoForestal());
            processStored.setParameter("idParcela", inventario.getIdParcela());
            processStored.setParameter("parcela", inventario.getParcela());
            processStored.setParameter("idBloque", inventario.getIdBloque());
            processStored.setParameter("bloque", inventario.getBloque());
            processStored.setParameter("unidadTrabajo", inventario.getUnidadTrabajo());
            processStored.setParameter("faja", inventario.getFaja());
            processStored.setParameter("idTipoBosque", inventario.getIdTipoBosque());
            processStored.setParameter("idTipoRecurso", inventario.getIdTipoRecurso());
            processStored.setParameter("idNombreComun", inventario.getIdNombreComun());
            processStored.setParameter("idNombreCientifico", inventario.getIdNombreCientifico());
            processStored.setParameter("nombreComun", inventario.getNombreComun());
            processStored.setParameter("nombreCientifico", inventario.getNombreCientifico());
            processStored.setParameter("nombreNativo", inventario.getNombreNativo());
            processStored.setParameter("nombreComercial", inventario.getNombreComercial());
            processStored.setParameter("nombreAlterno", inventario.getNombreAlterno());
            processStored.setParameter("familia", inventario.getFamilia());
            processStored.setParameter("descripcion", inventario.getDescripcion());
            processStored.setParameter("numeroArbol", inventario.getNumeroArbol());
            processStored.setParameter("codigoArbol", inventario.getCodigoArbol());
            processStored.setParameter("codigoArbolMc", inventario.getCodigoArbolMc());
            processStored.setParameter("dmc", inventario.getDmc());
            processStored.setParameter("dmcPropuesto", inventario.getDmcPropuesto());
            processStored.setParameter("dap", inventario.getDap());
            processStored.setParameter("alturaComercial", inventario.getAlturaComercial());
            processStored.setParameter("alturaTotal", inventario.getAlturaTotal());
            processStored.setParameter("codigoCalidadFuste", inventario.getCodigoCalidadFuste());
            processStored.setParameter("calidadFuste", inventario.getCalidadFuste());
            processStored.setParameter("volumen", inventario.getVolumen());
            processStored.setParameter("factorForma", inventario.getFactorForma());
            processStored.setParameter("categoriaDiametrica", inventario.getCategoriaDiametrica());
            processStored.setParameter("idCategoriaVegetacion", inventario.getIdCategoriaVegetacion());
            processStored.setParameter("categoriaVegetacion", inventario.getCategoriaVegetacion());
            processStored.setParameter("idCondicionArbol", inventario.getIdCondicionArbol());
            processStored.setParameter("condicionArbol", inventario.getCondicionArbol());
            processStored.setParameter("mortandad", inventario.getMortandad());
            processStored.setParameter("codigoEstadoFitoSanitario", inventario.getCodigoEstadoFitoSanitario());
            processStored.setParameter("estadoFitoSanitario", inventario.getEstadoFitoSanitario());
            processStored.setParameter("zona", inventario.getZona());
            processStored.setParameter("coordenadaEste", inventario.getCoordenadaEste());
            processStored.setParameter("coordenaddNorte", inventario.getCoordenaddNorte());
            processStored.setParameter("categoria", inventario.getCategoria());
            processStored.setParameter("codigoEstadoArbol", inventario.getCodigoEstadoArbol());
            processStored.setParameter("cantidad", inventario.getCantidad());
            processStored.setParameter("codigoUnidadMedida", inventario.getCodigoUnidadMedida());
            processStored.setParameter("productoTipo", inventario.getProductoTipo());
            processStored.setParameter("fechaTala", inventario.getFechaTala());
            processStored.setParameter("volumenTala", inventario.getVolumenTala());
            processStored.setParameter("fechaTrozado", inventario.getFechaTrozado());
            processStored.setParameter("volumenTrozado", inventario.getVolumenTrozado());
            processStored.setParameter("nota", inventario.getNota());
            processStored.setParameter("geometria", inventario.getGeometria());
            processStored.setParameter("imagen", inventario.getImagen());
            processStored.setParameter("audio", inventario.getAudio());
            processStored.setParameter("areaBasal", inventario.getAreaBasal());
            processStored.setParameter("arbolesHa", inventario.getArbolesHa());
            processStored.setParameter("areaBasalHa", inventario.getAreaBasalHa());
            processStored.setParameter("volumenHa", inventario.getVolumenHa());
            processStored.setParameter("idUsuarioRegistro", inventario.getIdUsuarioRegistro());
            processStored.setParameter("tipoBosque", inventario.getTipoBosque());
            processStored.execute();

            List<Object[]> spResult = processStored.getResultList();
            if (spResult.size() >= 1) {
                for (Object row : spResult) {
                    result.setCodigo(SpUtil.toInteger(row));
                }
            }

            result.setIsSuccess(true);
            result.setMessage("Se registro correctamente");
            System.out.println("Se registro correctamente: " + result.getCodigo());
            return result;
        } catch (Exception e) {
            log.error("CensoForestalRepositoryImpl - registrarCensoForestalDetalle" + "Ocurrió un error :" + e.getMessage());
            result.setCodigo(-1);
            result.setIsSuccess(false);
            result.setMessage(e.getMessage());
            throw e;
        }
    }


    @Override
    public RecursosForestalesMaderablesDTO recursosForestalesMaderablesResumen(Integer idPlanManejo, String tipoGeometria) {
        StoredProcedureQuery processStored = em.createStoredProcedureQuery("PlanManejo.PA_CENSO_RECURSOSFORESTALES_MADERABLES_RESUMEN ");
        processStored.registerStoredProcedureParameter("idPlanManejo", Integer.class, ParameterMode.IN);
        processStored.registerStoredProcedureParameter("tipoGeometria", String.class, ParameterMode.IN);
        SpUtil.enableNullParams(processStored);
        processStored.setParameter("idPlanManejo", idPlanManejo);
        processStored.setParameter("tipoGeometria", tipoGeometria);
        try {
            // Execute query
            processStored.execute();

            List<RecursosForestalesMaderablesDTO> recursosForestalesMaderables = new ArrayList<>();
            List<Object[]> spResult = processStored.getResultList();
            if (spResult.size() >= 1) {
                RecursosForestalesMaderablesDTO cen = null;
                for (Object[] row_ : spResult) {
                    cen = new RecursosForestalesMaderablesDTO();
                    cen.setAreaTotalCensada(row_[0] == null ? null : (BigDecimal) row_[0]);
                    cen.setEspeciesCensadas(row_[1] == null ? null : (Integer) row_[1]);
                    cen.setArbolesCensados(row_[2] == null ? null : (Integer) row_[2]);
                    recursosForestalesMaderables.add(cen);
                }
            }
            return recursosForestalesMaderables.get(0);
        } catch (Exception e) {

            log.error("InventarioCensoForestalRepositoryImpl - recursosForestalesMaderablesResumen" + "Ocurrió un error :" + e.getMessage());
            //throw e;
            return new RecursosForestalesMaderablesDTO();
        }
    }

    @Override
    public List<RecursosForestalesMaderablesParcelaDTO> recursosForestalesMaderables(Integer idPlanManejo) {
        StoredProcedureQuery processStored = em.createStoredProcedureQuery("PlanManejo.PA_CENSO_RECURSOSFORESTALES_MADERABLES ");
        processStored.registerStoredProcedureParameter("idPlanManejo", Integer.class, ParameterMode.IN);
        SpUtil.enableNullParams(processStored);
        processStored.setParameter("idPlanManejo", idPlanManejo);
        List<RecursosForestalesMaderablesParcelaDTO> recursosForestalesMaderablesParcelas = new ArrayList<>();
        try {
            // Execute query
            processStored.execute();

            recursosForestalesMaderablesParcelas = new ArrayList<>();
            List<Object[]> spResult = processStored.getResultList();
            if (spResult.size() >= 1) {
                RecursosForestalesMaderablesParcelaDTO inv = null;
                for (Object[] row_ : spResult) {
                    inv = new RecursosForestalesMaderablesParcelaDTO();
                    inv.setIdPlanManejo(row_[0] == null ? null : (Integer) row_[0]);
                    inv.setIdParcela(row_[1] == null ? null : (String) row_[1]);
                    inv.setParcela(row_[2] == null ? null : (String) row_[2]);
                    inv.setAreaParcela(row_[3] == null ? null : (BigDecimal) row_[3]);
                    recursosForestalesMaderablesParcelas.add(inv);
                }
            }
            return recursosForestalesMaderablesParcelas;
        } catch (Exception e) {
            log.error("InventarioCensoForestalRepositoryImpl - recursosForestalesMaderables" + "Ocurrió un error :" + e.getMessage());
            //throw e;
            return recursosForestalesMaderablesParcelas = new ArrayList<>();
        }
    }

    @Override
    public List<RecursosForestalesMaderablesParcelaDetalleDTO> recursosForestalesMaderablesDetalle(Integer idPlanManejo, String idParcela, BigDecimal areaParcela) {
        ResultClassEntity result = new ResultClassEntity();
        StoredProcedureQuery processStored = em.createStoredProcedureQuery("PlanManejo.PA_CENSO_RECURSOSFORESTALES_MADERABLES_DETALLE ");
        processStored.registerStoredProcedureParameter("idPlanManejo", Integer.class, ParameterMode.IN);
        processStored.registerStoredProcedureParameter("parcela", String.class, ParameterMode.IN);
        processStored.registerStoredProcedureParameter("areaParcela", BigDecimal.class, ParameterMode.IN);
        SpUtil.enableNullParams(processStored);
        processStored.setParameter("idPlanManejo", idPlanManejo);
        processStored.setParameter("parcela", idParcela);
        processStored.setParameter("areaParcela", areaParcela);
        try {
            // Execute query
            processStored.execute();

            List<RecursosForestalesMaderablesParcelaDetalleDTO> recursosForestalesMaderablesParcelaDetalles = new ArrayList<>();
            List<Object[]> spResult = processStored.getResultList();
            if (spResult.size() >= 1) {
                RecursosForestalesMaderablesParcelaDetalleDTO invd = null;
                for (Object[] row_ : spResult) {
                    invd = new RecursosForestalesMaderablesParcelaDetalleDTO();
                    invd.setIdNombreComun(row_[0] == null ? null : (Integer) row_[0]);
                    invd.setNombreComun(row_[1] == null ? null : (String) row_[1]);
                    invd.setIdParcela(row_[2] == null ? null : (Integer) row_[2]);
                    invd.setParcela(row_[3] == null ? null : (String) row_[3]);
                    invd.setN30a40(row_[4] == null ? null : (Integer) row_[4]);
                    invd.setN40a50(row_[5] == null ? null : (Integer) row_[5]);
                    invd.setN50a60(row_[6] == null ? null : (Integer) row_[6]);
                    invd.setN60a70(row_[7] == null ? null : (Integer) row_[7]);
                    invd.setN70a80(row_[8] == null ? null : (Integer) row_[8]);
                    invd.setN80a90(row_[9] == null ? null : (Integer) row_[9]);
                    invd.setN90amas(row_[10] == null ? null : (Integer) row_[10]);
                    invd.setTotalArboles(row_[11] == null ? null : (Integer) row_[11]);
                    invd.setTotalArbolesHa(row_[12] == null ? null : (BigDecimal) row_[12]);
                    invd.setV30a40(row_[13] == null ? null : (BigDecimal) row_[13]);
                    invd.setV40a50(row_[14] == null ? null : (BigDecimal) row_[14]);
                    invd.setV50a60(row_[15] == null ? null : (BigDecimal) row_[15]);
                    invd.setV60a70(row_[16] == null ? null : (BigDecimal) row_[16]);
                    invd.setV70a80(row_[17] == null ? null : (BigDecimal) row_[17]);
                    invd.setV80a90(row_[18] == null ? null : (BigDecimal) row_[18]);
                    invd.setV90amas(row_[19] == null ? null : (BigDecimal) row_[19]);
                    invd.setTotalVolumen(row_[20] == null ? null : (BigDecimal) row_[20]);
                    invd.setTotalVolumenHa(row_[21] == null ? null : (BigDecimal) row_[21]);
                    recursosForestalesMaderablesParcelaDetalles.add(invd);
                }
            }
            System.out.println("recursosForestalesMaderablesParcelaDetalles: " + recursosForestalesMaderablesParcelaDetalles.size());
            return recursosForestalesMaderablesParcelaDetalles;

        } catch (Exception e) {
            log.error("InventarioCensoForestalRepositoryImpl - recursosForestalesMaderablesDetalle" + "Ocurrió un error :" + e.getMessage());
            throw e;
        }
    }

    @Override
    public List<PotencialMaderableValoresPromedioDTO> potencialMaderableValoresPromedio(Integer idPlanManejo) {
        StoredProcedureQuery processStored = em.createStoredProcedureQuery("PlanManejo.PA_INVENTARIO_VALORES_PROMEDIO");
        processStored.registerStoredProcedureParameter("idPlanManejo", Integer.class, ParameterMode.IN);
        SpUtil.enableNullParams(processStored);
        processStored.setParameter("idPlanManejo", idPlanManejo);
        try {
            // Execute query
            processStored.execute();

            List<PotencialMaderableValoresPromedioDTO> potencialMaderableValoresPromedioList = new ArrayList<>();
            List<Object[]> spResult = processStored.getResultList();
            if (spResult.size() >= 1) {
                PotencialMaderableValoresPromedioDTO vp = null;
                for (Object[] row_ : spResult) {
                    vp = new PotencialMaderableValoresPromedioDTO();
                    vp.setIdTipoBosque((Integer) row_[0]);
                    vp.setNombreTipoBosque((String) row_[1]);
                    vp.setArea((BigDecimal) row_[2]);
                    potencialMaderableValoresPromedioList.add(vp);
                }
            }
            return potencialMaderableValoresPromedioList;
        } catch (Exception e) {
            log.error("InventarioCensoForestalRepositoryImpl - potencialMaderableValoresPromedio" + "Ocurrió un error :" + e.getMessage());
            throw e;
        }
    }

    @Override
    public List<PotencialMaderableValoresPromedioDetalleDTO> potencialMaderableValoresPromedioDetalle(Integer idPlanManejo, Integer idTipoBosque, BigDecimal areaTipobosque) {
        StoredProcedureQuery processStored = em.createStoredProcedureQuery("PlanManejo.PA_INVENTARIO_VALORES_PROMEDIO_DETALLE ");
        processStored.registerStoredProcedureParameter("idPlanManejo", Integer.class, ParameterMode.IN);
        processStored.registerStoredProcedureParameter("idTipoBosque", Integer.class, ParameterMode.IN);
        processStored.registerStoredProcedureParameter("areaTipobosque", BigDecimal.class, ParameterMode.IN);
        SpUtil.enableNullParams(processStored);
        processStored.setParameter("idPlanManejo", idPlanManejo);
        processStored.setParameter("idTipoBosque", idTipoBosque);
        processStored.setParameter("areaTipobosque", areaTipobosque);
        try {
            // Execute query
            processStored.execute();

            List<PotencialMaderableValoresPromedioDetalleDTO> potencialMaderableValoresPromedioDetalleList = new ArrayList<>();
            List<Object[]> spResult = processStored.getResultList();
            if (spResult.size() >= 1) {
                PotencialMaderableValoresPromedioDetalleDTO vpd = null;
                for (Object[] row_ : spResult) {
                    vpd = new PotencialMaderableValoresPromedioDetalleDTO();
                    vpd.setNombreEspecie(row_[0] == null ? null : (String) row_[0]);
                    vpd.setArbolesHa(row_[1] == null ? null : (BigDecimal) row_[1]);
                    vpd.setAreabasalHa(row_[2] == null ? null : (BigDecimal) row_[2]);
                    vpd.setVolumenHa(row_[3] == null ? null : (BigDecimal) row_[3]);
                    vpd.setArbolesTipobosque(row_[4] == null ? null : (BigDecimal) row_[4]);
                    vpd.setAreabasalTipobosque(row_[5] == null ? null : (BigDecimal) row_[5]);
                    vpd.setVolumenTipobosque(row_[6] == null ? null : (BigDecimal) row_[6]);
                    potencialMaderableValoresPromedioDetalleList.add(vpd);
                }
            }
            return potencialMaderableValoresPromedioDetalleList;
        } catch (Exception e) {
            log.error("InventarioCensoForestalRepositoryImpl - potencialMaderableValoresPromedioDetalle" + "Ocurrió un error :" + e.getMessage());
            throw e;
        }
    }

    @Override
    public List<PotencialMaderableValoresPromedioDetalleDTO> fustalMaderableValoresPromedioDetalle(Integer idPlanManejo, Integer idTipoBosque, BigDecimal areaTipobosque) {
        StoredProcedureQuery processStored = em.createStoredProcedureQuery("PlanManejo.PA_INVENTARIO_VALORES_PROMEDIOFUSTAL_DETALLE ");
        processStored.registerStoredProcedureParameter("idPlanManejo", Integer.class, ParameterMode.IN);
        processStored.registerStoredProcedureParameter("idTipoBosque", Integer.class, ParameterMode.IN);
        processStored.registerStoredProcedureParameter("areaTipobosque", BigDecimal.class, ParameterMode.IN);
        SpUtil.enableNullParams(processStored);
        processStored.setParameter("idPlanManejo", idPlanManejo);
        processStored.setParameter("idTipoBosque", idTipoBosque);
        processStored.setParameter("areaTipobosque", areaTipobosque);
        try {
            // Execute query
            processStored.execute();

            List<PotencialMaderableValoresPromedioDetalleDTO> fustalMaderableValoresPromedioDetalleList = new ArrayList<>();
            List<Object[]> spResult = processStored.getResultList();
            if (spResult.size() >= 1) {
                PotencialMaderableValoresPromedioDetalleDTO vpd = null;
                for (Object[] row_ : spResult) {
                    vpd = new PotencialMaderableValoresPromedioDetalleDTO();
                    vpd.setNombreEspecie(row_[0] == null ? null : (String) row_[0]);
                    vpd.setN10a15(row_[1] == null ? null : (BigDecimal) row_[1]);
                    vpd.setN15a20(row_[2] == null ? null : (BigDecimal) row_[2]);
                    vpd.setAb10a15(row_[3] == null ? null : (BigDecimal) row_[3]);
                    vpd.setAb15a20(row_[4] == null ? null : (BigDecimal) row_[4]);
                    vpd.setArbolesHa(row_[5] == null ? null : (BigDecimal) row_[5]);
                    vpd.setAreabasalHa(row_[6] == null ? null : (BigDecimal) row_[6]);
                    vpd.setVolumenHa(row_[7] == null ? null : (BigDecimal) row_[7]);
                    vpd.setArbolesTipobosque(row_[8] == null ? null : (BigDecimal) row_[8]);
                    vpd.setAreabasalTipobosque(row_[9] == null ? null : (BigDecimal) row_[9]);
                    vpd.setVolumenTipobosque(row_[10] == null ? null : (BigDecimal) row_[10]);
                    fustalMaderableValoresPromedioDetalleList.add(vpd);
                }
            }
            return fustalMaderableValoresPromedioDetalleList;
        } catch (Exception e) {
            log.error("InventarioCensoForestalRepositoryImpl - potencialMaderableValoresPromedioDetalle" + "Ocurrió un error :" + e.getMessage());
            throw e;
        }
    }

    @Override
    public List<PotencialMaderableValoresPromedioDetalleDTO> resultadosMaderableValoresPromedioDetalle(Integer idPlanManejo, Integer idTipoBosque, BigDecimal areaTipobosque, String categoria) {
        StoredProcedureQuery processStored = em.createStoredProcedureQuery("PlanManejo.PA_INVENTARIO_VALORES_PROMEDIO_DETALLE_RESUMEN ");
        processStored.registerStoredProcedureParameter("idPlanManejo", Integer.class, ParameterMode.IN);
        processStored.registerStoredProcedureParameter("idTipoBosque", Integer.class, ParameterMode.IN);
        processStored.registerStoredProcedureParameter("areaTipobosque", BigDecimal.class, ParameterMode.IN);
        processStored.registerStoredProcedureParameter("categoria", String.class, ParameterMode.IN);
        SpUtil.enableNullParams(processStored);
        processStored.setParameter("idPlanManejo", idPlanManejo);
        processStored.setParameter("idTipoBosque", idTipoBosque);
        processStored.setParameter("areaTipobosque", areaTipobosque);
        processStored.setParameter("categoria", categoria);
        try {
            // Execute query
            processStored.execute();

            List<PotencialMaderableValoresPromedioDetalleDTO> potencialMaderableValoresPromedioDetalleList = new ArrayList<>();
            List<Object[]> spResult = processStored.getResultList();
            if (spResult.size() >= 1) {
                PotencialMaderableValoresPromedioDetalleDTO vpd = null;
                for (Object[] row_ : spResult) {
                    vpd = new PotencialMaderableValoresPromedioDetalleDTO();
                    vpd.setNombreEspecie(row_[0] == null ? null : (String) row_[0]);
                    vpd.setArbolesHa(row_[1] == null ? null : (BigDecimal) row_[1]);
                    vpd.setAreabasalHa(row_[2] == null ? null : (BigDecimal) row_[2]);
                    vpd.setVolumenHa(row_[3] == null ? null : (BigDecimal) row_[3]);
                    vpd.setArbolesTipobosque(row_[4] == null ? null : (BigDecimal) row_[4]);
                    vpd.setAreabasalTipobosque(row_[5] == null ? null : (BigDecimal) row_[5]);
                    vpd.setVolumenTipobosque(row_[6] == null ? null : (BigDecimal) row_[6]);
                    potencialMaderableValoresPromedioDetalleList.add(vpd);
                }
            }
            return potencialMaderableValoresPromedioDetalleList;
        } catch (Exception e) {
            log.error("InventarioCensoForestalRepositoryImpl - potencialMaderableValoresPromedioDetalle" + "Ocurrió un error :" + e.getMessage());
            throw e;
        }
    }

    @Override
    public List<InventarioEspeciesAbundantesDTO> inventarioEspeciesAbundantes(Integer idPlanManejo, String categoria) {
        StoredProcedureQuery processStored = em.createStoredProcedureQuery("PlanManejo.PA_INVENTARIO_ESPECIES_ABUNDANTES ");
        processStored.registerStoredProcedureParameter("idPlanManejo", Integer.class, ParameterMode.IN);
        processStored.registerStoredProcedureParameter("categoria", String.class, ParameterMode.IN);
        SpUtil.enableNullParams(processStored);
        processStored.setParameter("idPlanManejo", idPlanManejo);
        processStored.setParameter("categoria", categoria);
        try {
            // Execute query
            processStored.execute();

            List<InventarioEspeciesAbundantesDTO> inventarioEspeciesAbundantesList = new ArrayList<>();
            List<Object[]> spResult = processStored.getResultList();
            if (spResult.size() >= 1) {
                InventarioEspeciesAbundantesDTO ea = null;
                for (Object[] row_ : spResult) {
                    ea = new InventarioEspeciesAbundantesDTO();
                    ea.setNombreEspecie(row_[0] == null ? null : (String) row_[0]);
                    ea.setTotalArbolesHa(row_[1] == null ? null : (BigDecimal) row_[1]);
                    ea.setPorcentajeArboles(row_[2] == null ? null : (BigDecimal) row_[2]);
                    inventarioEspeciesAbundantesList.add(ea);
                }
            }
            return inventarioEspeciesAbundantesList;
        } catch (Exception e) {
            log.error("InventarioCensoForestalRepositoryImpl - inventarioEspeciesAbundantes" + "Ocurrió un error :" + e.getMessage());
            throw e;
        }
    }

    @Override
    public List<VolumenCortaDTO> volumenCorta(Integer idPlanManejo) {
        StoredProcedureQuery processStored = em.createStoredProcedureQuery("PlanManejo.pa_INVENTARIOCENSO_FORESTAL_VolumenCorta ");
        processStored.registerStoredProcedureParameter("idPlanManejo", Integer.class, ParameterMode.IN);
        SpUtil.enableNullParams(processStored);
        processStored.setParameter("idPlanManejo", idPlanManejo);
        try {
            // Execute query
            processStored.execute();

            List<VolumenCortaDTO> volumenCortaList = new ArrayList<>();
            List<Object[]> spResult = processStored.getResultList();
            if (spResult.size() >= 1) {
                VolumenCortaDTO ea = null;
                for (Object[] row_ : spResult) {
                    ea = new VolumenCortaDTO();
                    ea.setIdInventariocensoForestal(row_[0] == null ? null : (Integer) row_[0]);
                    ea.setIdParcela(row_[1] == null ? null : (Integer) row_[1]);
                    ea.setParcela(row_[2] == null ? null : (String) row_[2]);
                    ea.setAreaParcela(row_[3] == null ? null : (BigDecimal) row_[3]);
                    ea.setFrenteCorta(row_[4] == null ? null : (String) row_[4]);
                    ea.setIdFrenteCorta(row_[5] == null ? null : (Integer) row_[5]);
                    ea.setAreaFrenteCorta(row_[6] == null ? null : (BigDecimal) row_[6]);
                    volumenCortaList.add(ea);
                }
            }
            return volumenCortaList;
        } catch (Exception e) {
            log.error("InventarioCensoForestalRepositoryImpl - volumenCorta" + "Ocurrió un error :" + e.getMessage());
            throw e;
        }
    }

    @Override
    public List<VolumenCortaDetalleDTO> volumenCortaDetalle(Integer idPlanManejo) {
        StoredProcedureQuery processStored = em.createStoredProcedureQuery("PlanManejo.pa_INVENTARIOCENSOFORESTAL_DETALLE_VolumenCorta ");
        processStored.registerStoredProcedureParameter("idPlanManejo", Integer.class, ParameterMode.IN);
        SpUtil.enableNullParams(processStored);
        processStored.setParameter("idPlanManejo", idPlanManejo);
        try {
            // Execute query
            processStored.execute();

            List<VolumenCortaDetalleDTO> volumenCortaDetalleList = new ArrayList<>();
            List<Object[]> spResult = processStored.getResultList();
            if (spResult.size() >= 1) {
                VolumenCortaDetalleDTO ea = null;
                for (Object[] row_ : spResult) {
                    ea = new VolumenCortaDetalleDTO();
                    ea.setArbolParcela1(row_[0] == null ? null : (Integer) row_[0]);
                    ea.setArbolParcela2(row_[1] == null ? null : (Integer) row_[1]);
                    ea.setArbolParcela3(row_[2] == null ? null : (Integer) row_[2]);
                    ea.setVolumenParcela1(row_[3] == null ? null : (BigDecimal) row_[3]);
                    ea.setVolumenParcela2(row_[4] == null ? null : (BigDecimal) row_[4]);
                    ea.setVolumenParcela3(row_[5] == null ? null : (BigDecimal) row_[5]);
                    ea.setTotalArboles(row_[6] == null ? null : (Integer) row_[6]);
                    ea.setTotalVolumen(row_[7] == null ? null : (BigDecimal) row_[7]);
                    ea.setArbolPC1FC1(row_[8] == null ? null : (Integer) row_[8]);
                    ea.setArbolPC1FC2(row_[9] == null ? null : (Integer) row_[9]);
                    ea.setArbolPC1FC3(row_[10] == null ? null : (Integer) row_[10]);
                    ea.setArbolPC2FC1(row_[11] == null ? null : (Integer) row_[11]);
                    ea.setArbolPC2FC2(row_[12] == null ? null : (Integer) row_[12]);
                    ea.setArbolPC2FC3(row_[13] == null ? null : (Integer) row_[13]);
                    ea.setArbolPC3FC1(row_[14] == null ? null : (Integer) row_[14]);
                    ea.setArbolPC3FC2(row_[15] == null ? null : (Integer) row_[15]);
                    ea.setArbolPC3FC3(row_[16] == null ? null : (Integer) row_[16]);
                    ea.setVolumenPC1FC1(row_[17] == null ? null : (BigDecimal) row_[17]);
                    ea.setVolumenPC1FC2(row_[18] == null ? null : (BigDecimal) row_[18]);
                    ea.setVolumenPC1FC3(row_[19] == null ? null : (BigDecimal) row_[19]);
                    ea.setVolumenPC2FC1(row_[20] == null ? null : (BigDecimal) row_[20]);
                    ea.setVolumenPC2FC2(row_[21] == null ? null : (BigDecimal) row_[21]);
                    ea.setVolumenPC2FC3(row_[22] == null ? null : (BigDecimal) row_[22]);
                    ea.setVolumenPC3FC1(row_[23] == null ? null : (BigDecimal) row_[23]);
                    ea.setVolumenPC3FC2(row_[24] == null ? null : (BigDecimal) row_[24]);
                    ea.setVolumenPC3FC3(row_[25] == null ? null : (BigDecimal) row_[25]);
                    ea.setIdNombreCientifico(row_[26] == null ? null : (Integer) row_[26]);
                    ea.setIdNombrecomun(row_[27] == null ? null : (Integer) row_[27]);
                    ea.setNombreCientifico(row_[28] == null ? null : (String) row_[28]);
                    ea.setNombreComun(row_[29] == null ? null : (String) row_[29]);

                    volumenCortaDetalleList.add(ea);
                }
            }
            return volumenCortaDetalleList;
        } catch (Exception e) {
            log.error("InventarioCensoForestalRepositoryImpl - volumenCortaDetalle" + "Ocurrió un error :" + e.getMessage());
            throw e;
        }
    }

    @Override
    public Integer inventarioCensoCalcular(Integer idPlanManejo, Integer idInventarioCenso) {
        StoredProcedureQuery processStored = em.createStoredProcedureQuery("PlanManejo.PA_INVENTARIOCENSOFORESTAL_DETALLE_Calcular ");
        processStored.setHint("javax.persistence.query.timeout", 50000);
        processStored.registerStoredProcedureParameter("idPlanManejo", Integer.class, ParameterMode.IN);
        processStored.registerStoredProcedureParameter("idInventariocensoForestal", Integer.class, ParameterMode.IN);
        SpUtil.enableNullParams(processStored);
        System.out.println("DAO idPlanManejo: " + idPlanManejo);
        System.out.println("DAO idInventariocensoForestal: " + idInventarioCenso);
        processStored.setParameter("idPlanManejo", idPlanManejo);
        processStored.setParameter("idInventariocensoForestal", idInventarioCenso);
        try {
            // Execute query
            processStored.execute();

            /*List<PotencialMaderableValoresPromedioDetalleDTO> potencialMaderableValoresPromedioDetalleList = new ArrayList<>();
            List<Object[]> spResult = processStored.getResultList();
            if (spResult.size() >= 1){
                PotencialMaderableValoresPromedioDetalleDTO vpd = null;
                for (Object[] row_: spResult){
                    vpd = new PotencialMaderableValoresPromedioDetalleDTO();
                    vpd.setNombreEspecie(row_[0]==null?null:(String) row_[0]);
                    vpd.setArbolesHa(row_[1]==null?null:(BigDecimal) row_[1]);
                    vpd.setAreabasalHa(row_[2]==null?null:(BigDecimal) row_[2]);
                    vpd.setVolumenHa(row_[3]==null?null:(BigDecimal) row_[3]);
                    vpd.setArbolesTipobosque(row_[4]==null?null:(BigDecimal) row_[4]);
                    vpd.setAreabasalTipobosque(row_[5]==null?null:(BigDecimal) row_[5]);
                    vpd.setVolumenTipobosque(row_[6]==null?null:(BigDecimal) row_[6]);
                    potencialMaderableValoresPromedioDetalleList.add(vpd);
                }
            }*/
            return 1;//potencialMaderableValoresPromedioDetalleList;
        } catch (Exception e) {
            log.error("InventarioCensoForestalRepositoryImpl - inventarioCensoCalcular" + "Ocurrió un error :" + e.getMessage());
            throw e;
        }
    }

    @Override
    public Integer registrarGeometriaEspecie(Integer idPlanManejo) {
        StoredProcedureQuery processStored = em.createStoredProcedureQuery("PlanManejo.pa_RegistraGeometriaEspecie ");
        processStored.registerStoredProcedureParameter("idPlanManejo", Integer.class, ParameterMode.IN);
        SpUtil.enableNullParams(processStored);
        processStored.setParameter("idPlanManejo", idPlanManejo);
        try {
            // Execute query
            processStored.execute();
            return 1;//potencialMaderableValoresPromedioDetalleList;
        } catch (Exception e) {
            log.error("InventarioCensoForestalRepositoryImpl - registrarGeometriaEspecie" + "Ocurrió un error :" + e.getMessage());
            throw e;
        }
    }

    @Override
    //@Transactional
    public ResultEntity GuardarInventarioCensoForestalDetalleType(List<InventarioCensoForestalDetalleEntity> inventarios, Integer idPlanManejo) throws Exception {
        ResultEntity result = new ResultEntity();
        result.setIsSuccess(true);
        try {
            SQLServerDataTable inventarioDetalle = new SQLServerDataTable();
            //inventarioDetalle.setTvpName("dbo.TYPE_INVENTARIOCENSOFORESTAL_DETALLE");
            log.info("GUARDARDO TYPE DAO");
            inventarioDetalle.addColumnMetadata("idInventarioCensoForestal", java.sql.Types.INTEGER);
            inventarioDetalle.addColumnMetadata("idParcela", java.sql.Types.INTEGER);
            inventarioDetalle.addColumnMetadata("parcela", Types.VARCHAR);
            inventarioDetalle.addColumnMetadata("idBloque", java.sql.Types.INTEGER);
            inventarioDetalle.addColumnMetadata("bloque", java.sql.Types.VARCHAR);
            inventarioDetalle.addColumnMetadata("unidadTrabajo", Types.VARCHAR);
            inventarioDetalle.addColumnMetadata("faja", java.sql.Types.VARCHAR);
            inventarioDetalle.addColumnMetadata("idTipoBosque", java.sql.Types.INTEGER);
            inventarioDetalle.addColumnMetadata("idTipoRecurso", Types.VARCHAR);
            inventarioDetalle.addColumnMetadata("idNombreComun", java.sql.Types.INTEGER);
            inventarioDetalle.addColumnMetadata("idNombreCientifico", java.sql.Types.INTEGER);
            inventarioDetalle.addColumnMetadata("nombreComun", Types.VARCHAR);
            inventarioDetalle.addColumnMetadata("nombreCientifico", Types.VARCHAR);
            inventarioDetalle.addColumnMetadata("nombreNativo", Types.VARCHAR);
            inventarioDetalle.addColumnMetadata("nombreComercial", Types.VARCHAR);
            inventarioDetalle.addColumnMetadata("nombreAlterno", Types.VARCHAR);
            inventarioDetalle.addColumnMetadata("familia", Types.VARCHAR);
            inventarioDetalle.addColumnMetadata("descripcion", Types.VARCHAR);
            inventarioDetalle.addColumnMetadata("numeroArbol", Types.VARCHAR);
            inventarioDetalle.addColumnMetadata("codigoArbol", Types.VARCHAR);
            inventarioDetalle.addColumnMetadata("codigoArbolMc", Types.VARCHAR);
            inventarioDetalle.addColumnMetadata("dmc", Types.DOUBLE);
            inventarioDetalle.addColumnMetadata("dmcPropuesto", Types.DOUBLE);
            inventarioDetalle.addColumnMetadata("dap", Types.DOUBLE);
            inventarioDetalle.addColumnMetadata("alturaComercial", Types.DOUBLE);
            inventarioDetalle.addColumnMetadata("alturaTotal", Types.DOUBLE);
            inventarioDetalle.addColumnMetadata("codigoCalidadFuste", Types.VARCHAR);
            inventarioDetalle.addColumnMetadata("calidadFuste", Types.VARCHAR);
            inventarioDetalle.addColumnMetadata("volumen", Types.DOUBLE);
            inventarioDetalle.addColumnMetadata("factorForma", Types.DOUBLE);
            inventarioDetalle.addColumnMetadata("categoriaDiametrica", Types.DOUBLE);
            inventarioDetalle.addColumnMetadata("idCategoriaVegetacion", Types.INTEGER);
            inventarioDetalle.addColumnMetadata("categoriaVegetacion", Types.VARCHAR);
            inventarioDetalle.addColumnMetadata("idCondicionArbol", Types.INTEGER);
            inventarioDetalle.addColumnMetadata("condicionArbol", Types.VARCHAR);
            inventarioDetalle.addColumnMetadata("mortandad", Types.BIT);
            inventarioDetalle.addColumnMetadata("codigoEstadoFitoSanitario", Types.VARCHAR);
            inventarioDetalle.addColumnMetadata("estadoFitoSanitario", Types.VARCHAR);
            inventarioDetalle.addColumnMetadata("zona", Types.VARCHAR);
            inventarioDetalle.addColumnMetadata("coordenadaEste", Types.DOUBLE);
            inventarioDetalle.addColumnMetadata("coordenaddNorte", Types.DOUBLE);
            inventarioDetalle.addColumnMetadata("categoria", Types.VARCHAR);
            inventarioDetalle.addColumnMetadata("codigoEstadoArbol", Types.VARCHAR);
            inventarioDetalle.addColumnMetadata("cantidad", Types.DOUBLE);
            inventarioDetalle.addColumnMetadata("codigoUnidadMedida", Types.VARCHAR);
            inventarioDetalle.addColumnMetadata("productoTipo", Types.VARCHAR);
            inventarioDetalle.addColumnMetadata("fechaTala", Types.DATE);
            inventarioDetalle.addColumnMetadata("volumenTala", Types.DOUBLE);
            inventarioDetalle.addColumnMetadata("fechaTrozado", Types.DATE);
            inventarioDetalle.addColumnMetadata("volumenTrozado", Types.DOUBLE);
            inventarioDetalle.addColumnMetadata("nota", Types.VARCHAR);
            inventarioDetalle.addColumnMetadata("geometria", Types.VARCHAR);
            inventarioDetalle.addColumnMetadata("imagen", Types.VARCHAR);
            inventarioDetalle.addColumnMetadata("audio", Types.VARCHAR);
            inventarioDetalle.addColumnMetadata("areaBasal", Types.DOUBLE);
            inventarioDetalle.addColumnMetadata("arbolesHa", Types.DOUBLE);
            inventarioDetalle.addColumnMetadata("areaBasalHa", Types.DOUBLE);
            inventarioDetalle.addColumnMetadata("volumenHa", Types.DOUBLE);
            inventarioDetalle.addColumnMetadata("idUsuarioRegistro", Types.INTEGER);
            inventarioDetalle.addColumnMetadata("tipoBosque", Types.VARCHAR);

            for (InventarioCensoForestalDetalleEntity inventario : inventarios) {
                inventarioDetalle.addRow(
                    inventario.getIdInventarioCensoForestal(),
                    inventario.getIdParcela(),
                    inventario.getParcela(),
                    inventario.getIdBloque(),
                    inventario.getBloque(),
                    inventario.getUnidadTrabajo(),
                    inventario.getFaja(),
                    inventario.getIdTipoBosque(),
                    inventario.getIdTipoRecurso(),
                    inventario.getIdNombreComun(),
                    inventario.getIdNombreCientifico(),
                    inventario.getNombreComun(),
                    inventario.getNombreCientifico(),
                    inventario.getNombreNativo(),
                    inventario.getNombreComercial(),
                    inventario.getNombreAlterno(),
                    inventario.getFamilia(),
                    inventario.getDescripcion(),
                    inventario.getNumeroArbol(),
                    inventario.getCodigoArbol(),
                    inventario.getCodigoArbolMc(),
                    inventario.getDmc(),
                    inventario.getDmcPropuesto(),
                    inventario.getDap(),
                    inventario.getAlturaComercial(),
                    inventario.getAlturaTotal(),
                    inventario.getCodigoCalidadFuste(),
                    inventario.getCalidadFuste(),
                    inventario.getVolumen(),
                    inventario.getFactorForma(),
                    inventario.getCategoriaDiametrica(),
                    inventario.getIdCategoriaVegetacion(),
                    inventario.getCategoriaVegetacion(),
                    inventario.getIdCondicionArbol(),
                    inventario.getCondicionArbol(),
                    inventario.getMortandad(),
                    inventario.getCodigoEstadoFitoSanitario(),
                    inventario.getEstadoFitoSanitario(),
                    inventario.getZona(),
                    inventario.getCoordenadaEste(),
                    inventario.getCoordenaddNorte(),
                    inventario.getCategoria(),
                    inventario.getCodigoEstadoArbol(),
                    inventario.getCantidad(),
                    inventario.getCodigoUnidadMedida(),
                    inventario.getProductoTipo(),
                    inventario.getFechaTala(),
                    inventario.getVolumenTala(),
                    inventario.getFechaTrozado(),
                    inventario.getVolumenTrozado(),
                    inventario.getNota(),
                    inventario.getGeometria(),
                    inventario.getImagen(),
                    inventario.getAudio(),
                    inventario.getAreaBasal(),
                    inventario.getArbolesHa(),
                    inventario.getAreaBasalHa(),
                    inventario.getVolumenHa(),
                    inventario.getIdUsuarioRegistro(),
                    inventario.getTipoBosque()
                );
            }

            log.info("PRE TYPE DAO 0");

            Session session = em.unwrap(Session.class);
            session.doWork(connection -> {
                WrappedConnection wc = (WrappedConnection)connection;
                Connection c = wc.getUnderlyingConnection();
                try (SQLServerPreparedStatement  stmt =
                             c.prepareStatement("EXEC PlanManejo.pa_InventarioCensoForestalDetalle_GuardarType ?,?").unwrap(SQLServerPreparedStatement .class)) {
                    stmt.setStructured(1,"PlanManejo.TYPE_INVENTARIOCENSOFORESTAL_DETALLE", inventarioDetalle);
                    stmt.setInt(2, idPlanManejo);
                    stmt.execute();

                    ResultSet rs = stmt.getResultSet();
                    Integer cont = 1;

                    String[] parts;
                    if (rs.next()) {
                        // do stuff
                    }

                    String resultado = rs.getString(1);
                    System.out.println(resultado);
                    parts = resultado.split(":-:");

                    String coRespuesta = parts[0];
                    String deRespuesta = parts[1];

                    if("OK".equals(coRespuesta)) {
                        result.setCodigo(Integer.parseInt(deRespuesta));
                        result.setIsSuccess(true);
                        System.out.println("aqui 1");
                    }else{
                        result.setIsSuccess(false);
                        result.setCodigo(0);
                        log.error("InventarioCensoForestalDetalleRepositoryImpl - GuardarInventarioCensoForestalDetalleType" + "Ocurrió un error :" + deRespuesta);
                        System.out.println("aqui 2");
                    }


                    //System.out.println(rs.getString(1));
                    //System.out.println(rs.getString(2));
                    /*System.out.println(rs.getString(3));
                    System.out.println(rs.getString(4));*/
                    log.info("CORRECTO TYPE DAO 1");
                } catch (Exception e) {
                    log.info("ERROR TYPE DAO 1");
                    log.error("InventarioCensoForestalDetalleRepositoryImpl - GuardarInventarioCensoForestalDetalleType" + "Ocurrió un error :" + e.getMessage());
                    result.setCodigo(-1);
                    result.setIsSuccess(false);
                    result.setMessage(e.getMessage());
                    throw e;

                }
            });

            //result.setIsSuccess(true);
            //result.setMessage("Se registro correctamente");
            return result;
        } catch (Exception e) {
            log.info("ERROR TYPE DAO 1");
            log.error("InventarioCensoForestalDetalleRepositoryImpl - GuardarInventarioCensoForestalDetalleType" + "Ocurrió un error :" + e.getMessage());
            result.setCodigo(-1);
            result.setIsSuccess(false);
            result.setMessage(e.getMessage());
            throw e;
        }
    }

    @Override
    //@Transactional
    public ResultEntity GuardarInventarioCensoForestalDetallePOType(List<InventarioCensoForestalDetalleEntity> censos, Integer idPlanManejo) throws Exception {
        ResultEntity result = new ResultEntity();
        SQLServerDataTable inventarioDetalle = new SQLServerDataTable();
        //inventarioDetalle.setTvpName("dbo.TYPE_INVENTARIOCENSOFORESTAL_DETALLE");
        log.info("GUARDARDO TYPE DAO");
        inventarioDetalle.addColumnMetadata("idInventarioCensoForestal", java.sql.Types.INTEGER);
        inventarioDetalle.addColumnMetadata("idParcela", java.sql.Types.INTEGER);
        inventarioDetalle.addColumnMetadata("parcela", Types.VARCHAR);
        inventarioDetalle.addColumnMetadata("idBloque", java.sql.Types.INTEGER);
        inventarioDetalle.addColumnMetadata("bloque", java.sql.Types.VARCHAR);
        inventarioDetalle.addColumnMetadata("unidadTrabajo", Types.INTEGER);
        inventarioDetalle.addColumnMetadata("faja", java.sql.Types.INTEGER);
        inventarioDetalle.addColumnMetadata("idTipoBosque", java.sql.Types.INTEGER);
        inventarioDetalle.addColumnMetadata("idTipoRecurso", Types.VARCHAR);
        inventarioDetalle.addColumnMetadata("idNombreComun", java.sql.Types.INTEGER);
        inventarioDetalle.addColumnMetadata("idNombreCientifico", java.sql.Types.INTEGER);
        inventarioDetalle.addColumnMetadata("nombreComun", Types.VARCHAR);
        inventarioDetalle.addColumnMetadata("nombreCientifico", Types.VARCHAR);
        inventarioDetalle.addColumnMetadata("nombreNativo", Types.VARCHAR);
        inventarioDetalle.addColumnMetadata("nombreComercial", Types.VARCHAR);
        inventarioDetalle.addColumnMetadata("nombreAlterno", Types.VARCHAR);
        inventarioDetalle.addColumnMetadata("familia", Types.VARCHAR);
        inventarioDetalle.addColumnMetadata("descripcion", Types.VARCHAR);
        inventarioDetalle.addColumnMetadata("numeroArbol", Types.VARCHAR);
        inventarioDetalle.addColumnMetadata("codigoArbol", Types.VARCHAR);
        inventarioDetalle.addColumnMetadata("codigoArbolMc", Types.VARCHAR);
        inventarioDetalle.addColumnMetadata("dmc", Types.DOUBLE);
        inventarioDetalle.addColumnMetadata("dmcPropuesto", Types.DOUBLE);
        inventarioDetalle.addColumnMetadata("dap", Types.DOUBLE);
        inventarioDetalle.addColumnMetadata("alturaComercial", Types.DOUBLE);
        inventarioDetalle.addColumnMetadata("alturaTotal", Types.DOUBLE);
        inventarioDetalle.addColumnMetadata("codigoCalidadFuste", Types.VARCHAR);
        inventarioDetalle.addColumnMetadata("calidadFuste", Types.VARCHAR);
        inventarioDetalle.addColumnMetadata("volumen", Types.DOUBLE);
        inventarioDetalle.addColumnMetadata("factorForma", Types.DOUBLE);
        inventarioDetalle.addColumnMetadata("categoriaDiametrica", Types.DOUBLE);
        inventarioDetalle.addColumnMetadata("idCategoriaVegetacion", Types.INTEGER);
        inventarioDetalle.addColumnMetadata("categoriaVegetacion", Types.VARCHAR);
        inventarioDetalle.addColumnMetadata("idCondicionArbol", Types.INTEGER);
        inventarioDetalle.addColumnMetadata("condicionArbol", Types.VARCHAR);
        inventarioDetalle.addColumnMetadata("mortandad", Types.BIT);
        inventarioDetalle.addColumnMetadata("codigoEstadoFitoSanitario", Types.VARCHAR);
        inventarioDetalle.addColumnMetadata("estadoFitoSanitario", Types.VARCHAR);
        inventarioDetalle.addColumnMetadata("zona", Types.VARCHAR);
        inventarioDetalle.addColumnMetadata("coordenadaEste", Types.DECIMAL);
        inventarioDetalle.addColumnMetadata("coordenaddNorte", Types.DECIMAL);
        inventarioDetalle.addColumnMetadata("categoria", Types.VARCHAR);
        inventarioDetalle.addColumnMetadata("codigoEstadoArbol", Types.VARCHAR);
        inventarioDetalle.addColumnMetadata("cantidad", Types.DOUBLE);
        inventarioDetalle.addColumnMetadata("codigoUnidadMedida", Types.VARCHAR);
        inventarioDetalle.addColumnMetadata("productoTipo", Types.VARCHAR);
        inventarioDetalle.addColumnMetadata("fechaTala", Types.DATE);
        inventarioDetalle.addColumnMetadata("volumenTala", Types.DOUBLE);
        inventarioDetalle.addColumnMetadata("fechaTrozado", Types.DATE);
        inventarioDetalle.addColumnMetadata("volumenTrozado", Types.DOUBLE);
        inventarioDetalle.addColumnMetadata("nota", Types.VARCHAR);
        inventarioDetalle.addColumnMetadata("geometria", Types.VARCHAR);
        inventarioDetalle.addColumnMetadata("imagen", Types.VARCHAR);
        inventarioDetalle.addColumnMetadata("audio", Types.VARCHAR);
        inventarioDetalle.addColumnMetadata("areaBasal", Types.DOUBLE);
        inventarioDetalle.addColumnMetadata("arbolesHa", Types.DOUBLE);
        inventarioDetalle.addColumnMetadata("areaBasalHa", Types.DOUBLE);
        inventarioDetalle.addColumnMetadata("volumenHa", Types.DOUBLE);
        inventarioDetalle.addColumnMetadata("idUsuarioRegistro", Types.INTEGER);
        inventarioDetalle.addColumnMetadata("tipoBosque", Types.VARCHAR);

        for (InventarioCensoForestalDetalleEntity censo : censos) {
            inventarioDetalle.addRow(
                    censo.getIdInventarioCensoForestal(),
                    censo.getIdParcela(),
                    censo.getParcela(),
                    censo.getIdBloque(),
                    censo.getBloque(),
                    censo.getUnidadTrabajo(),
                    censo.getFaja(),
                    censo.getIdTipoBosque(),
                    censo.getIdTipoRecurso(),
                    censo.getIdNombreComun(),
                    censo.getIdNombreCientifico(),
                    censo.getNombreComun(),
                    censo.getNombreCientifico(),
                    censo.getNombreNativo(),
                    censo.getNombreComercial(),
                    censo.getNombreAlterno(),
                    censo.getFamilia(),
                    censo.getDescripcion(),
                    censo.getNumeroArbol(),
                    censo.getCodigoArbol(),
                    censo.getCodigoArbolMc(),
                    censo.getDmc(),
                    censo.getDmcPropuesto(),
                    censo.getDap(),
                    censo.getAlturaComercial(),
                    censo.getAlturaTotal(),
                    censo.getCodigoCalidadFuste(),
                    censo.getCalidadFuste(),
                    censo.getVolumen(),
                    censo.getFactorForma(),
                    censo.getCategoriaDiametrica(),
                    censo.getIdCategoriaVegetacion(),
                    censo.getCategoriaVegetacion(),
                    censo.getIdCondicionArbol(),
                    censo.getCondicionArbol(),
                    censo.getMortandad(),
                    censo.getCodigoEstadoFitoSanitario(),
                    censo.getEstadoFitoSanitario(),
                    censo.getZona(),
                    censo.getCoordenadaEste(),
                    censo.getCoordenaddNorte(),
                    censo.getCategoria(),
                    censo.getCodigoEstadoArbol(),
                    censo.getCantidad(),
                    censo.getCodigoUnidadMedida(),
                    censo.getProductoTipo(),
                    censo.getFechaTala(),
                    censo.getVolumenTala(),
                    censo.getFechaTrozado(),
                    censo.getVolumenTrozado(),
                    censo.getNota(),
                    censo.getGeometria(),
                    censo.getImagen(),
                    censo.getAudio(),
                    censo.getAreaBasal(),
                    censo.getArbolesHa(),
                    censo.getAreaBasalHa(),
                    censo.getVolumenHa(),
                    censo.getIdUsuarioRegistro(),
                    censo.getTipoBosque()
            );
        }

        log.info("PRE TYPE DAO 0");
        try {
            Session session = em.unwrap(Session.class);
            session.doWork(connection -> {
                WrappedConnection wc = (WrappedConnection)connection;
                Connection c = wc.getUnderlyingConnection();
                try (SQLServerPreparedStatement  stmt =
                             c.prepareStatement("EXEC PlanManejo.pa_InventarioCensoForestalDetallePO_GuardarType ?,?").unwrap(SQLServerPreparedStatement .class)) {
                    stmt.setStructured(1,"PlanManejo.TYPE_INVENTARIOCENSOFORESTAL_DETALLE", inventarioDetalle);
                    stmt.setInt(2, idPlanManejo);
                    stmt.execute();
                    log.info("CORRECTO TYPE DAO 1");
                } catch (Exception e) {
                    log.info("ERROR TYPE DAO 1");
                    log.error("InventarioCensoForestalDetalleRepositoryImpl - GuardarInventarioCensoForestalDetallePOType" + "Ocurrió un error :" + e.getMessage());
                    result.setCodigo(-1);
                    result.setIsSuccess(false);
                    result.setMessage(e.getMessage());
                    throw e;

                }
            });

            result.setIsSuccess(true);
            result.setMessage("Se registro correctamente");
            return result;
        } catch (Exception e) {
            log.info("ERROR TYPE DAO 1");
            log.error("InventarioCensoForestalDetalleRepositoryImpl - GuardarInventarioCensoForestalDetalleType" + "Ocurrió un error :" + e.getMessage());
            result.setCodigo(-1);
            result.setIsSuccess(false);
            result.setMessage(e.getMessage());
            throw e;
        }
    }

    @Override
    public ResultEntity listarIventarioCensoAprovechamientoDetalle(Integer idPlanManejo, String tipoRegistro) throws Exception {
        //ResultClassEntity result = new ResultClassEntity();
        ResultEntity result = new ResultEntity();

        StoredProcedureQuery processStored = em.createStoredProcedureQuery("PlanManejo.pa_INVENTARIOCENSOAPROVECHAMIENTO_LISTAR");
        processStored.registerStoredProcedureParameter("idPlanManejo", Integer.class, ParameterMode.IN);
        processStored.registerStoredProcedureParameter("tipoRegistro", String.class, ParameterMode.IN);
        SpUtil.enableNullParams(processStored);
        processStored.setParameter("idPlanManejo", idPlanManejo);
        processStored.setParameter("tipoRegistro", tipoRegistro);
        try{
            List<InventarioCensoForestalDTO> inventarioCensoForestalListDTO = new ArrayList<>();
            List<Object[]> spResultBase = processStored.getResultList();
            if (spResultBase.size() >= 1) {
                for(Object[] row_ : spResultBase) {
                    InventarioCensoForestalDTO inventarioCensoForestalDTO = new InventarioCensoForestalDTO();
                    inventarioCensoForestalDTO.setIdInventarioCensoForestal(row_[0] == null ? null : (Integer) row_[0]);
                    inventarioCensoForestalDTO.setNuIdPlanManejo(row_[1] == null ? null : (Integer) row_[1]);

                    StoredProcedureQuery processStoredDetalle = em.createStoredProcedureQuery("PlanManejo.pa_INVENTARIOCENSOAPROVECHAMIENTO_DETALLE_LISTAR ");
                    processStoredDetalle.registerStoredProcedureParameter("idInventarioCensoForestal", Integer.class, ParameterMode.IN);
                    SpUtil.enableNullParams(processStoredDetalle);
                    processStoredDetalle.setParameter("idInventarioCensoForestal", inventarioCensoForestalDTO.getIdInventarioCensoForestal());
                    try {
                        // Execute query
                        processStoredDetalle.execute();

                        List<InventarioCensoAprovechamientoDetalleDto> lstInventarioAprovechamiento = new ArrayList<>();
                        List<Object[]> spResult = processStoredDetalle.getResultList();
                        if (spResult.size() >= 1) {
                            InventarioCensoAprovechamientoDetalleDto es = null;

                            for (Object[] row2_ : spResult) {
                                es = new InventarioCensoAprovechamientoDetalleDto();
                                es.setIdInventariocensoForestal(row2_[0] == null ? null : (Integer) row2_[0]);
                                es.setIdInventariocensoAprovechamientolDetalle(row2_[1] == null ? null : (Integer) row2_[1]);
                                es.setIdNombreComun(row_[2] == null ? null : (Integer) row2_[2]);
                                es.setIdNombreCientifico(row2_[3] == null ? null : (Integer) row2_[3]);
                                es.setNombreComun(row2_[4] == null ? null : (String) row2_[4]);
                                es.setNombreCientifico(row2_[5] == null ? null : (String) row2_[5]);
                                es.setNumeroArbolPc2(row2_[6] == null ? null : (BigDecimal) row2_[6]);
                                es.setNumeroVolumenPc2(row2_[7] == null ? null : (BigDecimal) row2_[7]);
                                es.setNumeroRamas(row2_[8] == null ? null : (BigDecimal) row2_[8]);
                                es.setNumeroTocon(row2_[9] == null ? null : (BigDecimal) row2_[9]);
                                es.setNumeroCulata(row2_[10] == null ? null : (BigDecimal) row2_[10]);
                                es.setNumeroArbolTotal(row2_[11] == null ? null : (BigDecimal) row2_[11]);
                                es.setNumeroVolumenTotal(row2_[12] == null ? null : (BigDecimal) row2_[12]);
                                es.setEstado(row2_[13] == null ? null : (String) row2_[13]);
                                lstInventarioAprovechamiento.add(es);
                            }

                            inventarioCensoForestalDTO.setAprovechamientoDetalle(lstInventarioAprovechamiento);
                        }

                    } catch (Exception e) {
                        log.error("listarIventarioCensoAprovechamiento_detalle - listarIventarioCensoAprovechamiento_detalle" + "Ocurrió un error :" + e.getMessage());
                        throw e;
                    }

                    inventarioCensoForestalListDTO.add(inventarioCensoForestalDTO);
                }
            }

            result.setData(inventarioCensoForestalListDTO);
            result.setIsSuccess(true);
            result.setMessage("Se lista la información correctamente.");
            return result;

        } catch (Exception e) {
            log.error("listarIventarioCensoAprovechamiento_detalle - listarIventarioCensoAprovechamiento_detalle" + "Ocurrió un error :" + e.getMessage());
            throw e;
        }


    }

    @Override
    public ResultEntity guardarIventarioCensoAprovechamientoDetalle(InventarioCensoAprovechamientoDetalleDto inventario) throws Exception {
        ResultEntity result = new ResultEntity();
        try {
            StoredProcedureQuery processStored = em.createStoredProcedureQuery("PlanManejo.pa_INVENTARIOCENSOAPROVECHAMIENTO_DETALLE_GUARDAR");
            processStored.registerStoredProcedureParameter("idInventarioForestal", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("idInventarioAprovechamientoDetalle", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("idNombreComun", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("idNombreCientifico", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("txNombreComun", String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("txNombreCientifico", String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("numeroArbolPc2", BigDecimal.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("numeroVolumenPc2", BigDecimal.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("numeroRamas", BigDecimal.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("numeroTocon", BigDecimal.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("numeroCulata", BigDecimal.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("numeroArbolTotal", BigDecimal.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("numeroVolumenTotal", BigDecimal.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("idUsuario", Integer.class, ParameterMode.IN);

            SpUtil.enableNullParams(processStored);
            processStored.setParameter("idInventarioForestal", inventario.getIdInventariocensoForestal());
            processStored.setParameter("idInventarioAprovechamientoDetalle", inventario.getIdInventariocensoAprovechamientolDetalle());
            processStored.setParameter("idNombreComun", inventario.getIdNombreComun());
            processStored.setParameter("idNombreCientifico", inventario.getIdNombreCientifico());
            processStored.setParameter("txNombreComun", inventario.getNombreComun());
            processStored.setParameter("txNombreCientifico", inventario.getNombreCientifico());
            processStored.setParameter("numeroArbolPc2", inventario.getNumeroArbolPc2());
            processStored.setParameter("numeroVolumenPc2", inventario.getNumeroVolumenPc2());
            processStored.setParameter("numeroRamas", inventario.getNumeroRamas());
            processStored.setParameter("numeroTocon", inventario.getNumeroTocon());
            processStored.setParameter("numeroCulata", inventario.getNumeroCulata());
            processStored.setParameter("numeroArbolTotal", inventario.getNumeroArbolTotal());
            processStored.setParameter("numeroVolumenTotal", inventario.getNumeroVolumenTotal());
            processStored.setParameter("idUsuario", inventario.getIdUsuario());
            processStored.execute();

            List<Object[]> spResult = processStored.getResultList();
            if (spResult.size() >= 1) {
                for (Object row : spResult) {
                    result.setCodigo(SpUtil.toInteger(row));
                }
            }

            result.setIsSuccess(true);
            result.setMessage("Se registro correctamente");
            return result;
        } catch (Exception e) {
            log.error("CensoForestalRepositoryImpl - registrarCensoForestal" + "Ocurrió un error :" + e.getMessage());
            result.setCodigo(-1);
            result.setIsSuccess(false);
            result.setMessage(e.getMessage());
            throw e;
        }
    }
    //@Transactional
    public ResultEntity GuardarInventarioCensoForestalDetalleTypeNM(List<InventarioCensoForestalDetalleEntity> inventarios, Integer idPlanManejo) throws Exception {
        ResultEntity result = new ResultEntity();
        result.setIsSuccess(true);
        try {
            SQLServerDataTable inventarioDetalle = new SQLServerDataTable();
            //inventarioDetalle.setTvpName("dbo.TYPE_INVENTARIOCENSOFORESTAL_DETALLE");
            log.info("GUARDARDO TYPE DAO");
            inventarioDetalle.addColumnMetadata("idInventarioCensoForestal", java.sql.Types.INTEGER);
            inventarioDetalle.addColumnMetadata("idParcela", java.sql.Types.INTEGER);
            inventarioDetalle.addColumnMetadata("parcela", Types.VARCHAR);
            inventarioDetalle.addColumnMetadata("idBloque", java.sql.Types.INTEGER);
            inventarioDetalle.addColumnMetadata("bloque", java.sql.Types.VARCHAR);
            inventarioDetalle.addColumnMetadata("unidadTrabajo", Types.VARCHAR);
            inventarioDetalle.addColumnMetadata("faja", java.sql.Types.INTEGER);
            inventarioDetalle.addColumnMetadata("idTipoBosque", java.sql.Types.INTEGER);
            inventarioDetalle.addColumnMetadata("idTipoRecurso", Types.VARCHAR);
            inventarioDetalle.addColumnMetadata("idNombreComun", java.sql.Types.INTEGER);
            inventarioDetalle.addColumnMetadata("idNombreCientifico", java.sql.Types.INTEGER);
            inventarioDetalle.addColumnMetadata("nombreComun", Types.VARCHAR);
            inventarioDetalle.addColumnMetadata("nombreCientifico", Types.VARCHAR);
            inventarioDetalle.addColumnMetadata("nombreNativo", Types.VARCHAR);
            inventarioDetalle.addColumnMetadata("nombreComercial", Types.VARCHAR);
            inventarioDetalle.addColumnMetadata("nombreAlterno", Types.VARCHAR);
            inventarioDetalle.addColumnMetadata("familia", Types.VARCHAR);
            inventarioDetalle.addColumnMetadata("descripcion", Types.VARCHAR);
            inventarioDetalle.addColumnMetadata("numeroArbol", Types.VARCHAR);
            inventarioDetalle.addColumnMetadata("codigoArbol", Types.VARCHAR);
            inventarioDetalle.addColumnMetadata("codigoArbolMc", Types.VARCHAR);
            inventarioDetalle.addColumnMetadata("dmc", Types.DOUBLE);
            inventarioDetalle.addColumnMetadata("dmcPropuesto", Types.DOUBLE);
            inventarioDetalle.addColumnMetadata("dap", Types.DOUBLE);
            inventarioDetalle.addColumnMetadata("alturaComercial", Types.DOUBLE);
            inventarioDetalle.addColumnMetadata("alturaTotal", Types.DOUBLE);
            inventarioDetalle.addColumnMetadata("codigoCalidadFuste", Types.VARCHAR);
            inventarioDetalle.addColumnMetadata("calidadFuste", Types.VARCHAR);
            inventarioDetalle.addColumnMetadata("volumen", Types.DOUBLE);
            inventarioDetalle.addColumnMetadata("factorForma", Types.DOUBLE);
            inventarioDetalle.addColumnMetadata("categoriaDiametrica", Types.DOUBLE);
            inventarioDetalle.addColumnMetadata("idCategoriaVegetacion", Types.INTEGER);
            inventarioDetalle.addColumnMetadata("categoriaVegetacion", Types.VARCHAR);
            inventarioDetalle.addColumnMetadata("idCondicionArbol", Types.INTEGER);
            inventarioDetalle.addColumnMetadata("condicionArbol", Types.VARCHAR);
            inventarioDetalle.addColumnMetadata("mortandad", Types.BIT);
            inventarioDetalle.addColumnMetadata("codigoEstadoFitoSanitario", Types.VARCHAR);
            inventarioDetalle.addColumnMetadata("estadoFitoSanitario", Types.VARCHAR);
            inventarioDetalle.addColumnMetadata("zona", Types.VARCHAR);
            inventarioDetalle.addColumnMetadata("coordenadaEste", Types.DOUBLE);
            inventarioDetalle.addColumnMetadata("coordenaddNorte", Types.DOUBLE);
            inventarioDetalle.addColumnMetadata("categoria", Types.VARCHAR);
            inventarioDetalle.addColumnMetadata("codigoEstadoArbol", Types.VARCHAR);
            inventarioDetalle.addColumnMetadata("cantidad", Types.DOUBLE);
            inventarioDetalle.addColumnMetadata("codigoUnidadMedida", Types.VARCHAR);
            inventarioDetalle.addColumnMetadata("productoTipo", Types.VARCHAR);
            inventarioDetalle.addColumnMetadata("fechaTala", Types.DATE);
            inventarioDetalle.addColumnMetadata("volumenTala", Types.DOUBLE);
            inventarioDetalle.addColumnMetadata("fechaTrozado", Types.DATE);
            inventarioDetalle.addColumnMetadata("volumenTrozado", Types.DOUBLE);
            inventarioDetalle.addColumnMetadata("nota", Types.VARCHAR);
            inventarioDetalle.addColumnMetadata("geometria", Types.VARCHAR);
            inventarioDetalle.addColumnMetadata("imagen", Types.VARCHAR);
            inventarioDetalle.addColumnMetadata("audio", Types.VARCHAR);
            inventarioDetalle.addColumnMetadata("areaBasal", Types.DOUBLE);
            inventarioDetalle.addColumnMetadata("arbolesHa", Types.DOUBLE);
            inventarioDetalle.addColumnMetadata("areaBasalHa", Types.DOUBLE);
            inventarioDetalle.addColumnMetadata("volumenHa", Types.DOUBLE);
            inventarioDetalle.addColumnMetadata("idUsuarioRegistro", Types.INTEGER);
            inventarioDetalle.addColumnMetadata("tipoBosque", Types.VARCHAR);
            inventarioDetalle.addColumnMetadata("unidadMedida", Types.VARCHAR);
 
            

            for (InventarioCensoForestalDetalleEntity inventario : inventarios) {
                inventarioDetalle.addRow(
                    inventario.getIdInventarioCensoForestal(),
                    inventario.getIdParcela(),
                    inventario.getParcela(),
                    inventario.getIdBloque(),
                    inventario.getBloque(),
                    inventario.getUnidadTrabajo(),
                    1,
                    inventario.getIdTipoBosque(),
                    inventario.getIdTipoRecurso(),
                    inventario.getIdNombreComun(),
                    inventario.getIdNombreCientifico(),
                    inventario.getNombreComun(),
                    inventario.getNombreCientifico(),
                    inventario.getNombreNativo(),
                    inventario.getNombreComercial(),
                    inventario.getNombreAlterno(),
                    inventario.getFamilia(),
                    inventario.getDescripcion(),
                    inventario.getNumeroArbol(),
                    inventario.getCodigoArbol(),
                    inventario.getCodigoArbolMc(),
                    inventario.getDmc(),
                    inventario.getDmcPropuesto(),
                    inventario.getDap(),
                    inventario.getAlturaComercial(),
                    inventario.getAlturaTotal(),
                    inventario.getCodigoCalidadFuste(),
                    inventario.getCalidadFuste(),
                    inventario.getVolumen(),
                    inventario.getFactorForma(),
                    inventario.getCategoriaDiametrica(),
                    inventario.getIdCategoriaVegetacion(),
                    inventario.getCategoriaVegetacion(),
                    inventario.getIdCondicionArbol(),
                    inventario.getCondicionArbol(),
                    inventario.getMortandad(),
                    inventario.getCodigoEstadoFitoSanitario(),
                    inventario.getEstadoFitoSanitario(),
                    inventario.getZona(),
                    inventario.getCoordenadaEste(),
                    inventario.getCoordenaddNorte(),
                    inventario.getCategoria(),
                    inventario.getCodigoEstadoArbol(),
                    inventario.getCantidad(),
                    inventario.getCodigoUnidadMedida(),
                    inventario.getProductoTipo(),
                    inventario.getFechaTala(),
                    inventario.getVolumenTala(),
                    inventario.getFechaTrozado(),
                    inventario.getVolumenTrozado(),
                    inventario.getNota(),
                    inventario.getGeometria(),
                    inventario.getImagen(),
                    inventario.getAudio(),
                    inventario.getAreaBasal(),
                    inventario.getArbolesHa(),
                    inventario.getAreaBasalHa(),
                    inventario.getVolumenHa(),
                    inventario.getIdUsuarioRegistro(),
                    inventario.getTipoBosque(),
                    inventario.getUnidadMedida()
                );
            }

            log.info("PRE TYPE DAO 0");

            Session session = em.unwrap(Session.class);
            session.doWork(connection -> {
                WrappedConnection wc = (WrappedConnection)connection;
                Connection c = wc.getUnderlyingConnection();
                try (SQLServerPreparedStatement  stmt =
                             c.prepareStatement("EXEC PlanManejo.pa_InventarioCensoForestalDetalle_GuardarNm ?,?").unwrap(SQLServerPreparedStatement .class)) {
                    stmt.setStructured(1,"PlanManejo.TYPE_INVENTARIOCENSOFORESTAL_DETALLENM", inventarioDetalle);
                    stmt.setInt(2, idPlanManejo);

                    log.info("PRE TYPE DAO 1");
                    stmt.execute();
                    log.info("PRE TYPE DAO 2");
                    ResultSet rs = stmt.getResultSet();
                    Integer cont = 1;

                    String[] parts;
                    if (rs.next()) {
                        // do stuff
                    }

                    log.info("PRE TYPE DAO 3");
                    result.setCodigo(1);
                    result.setIsSuccess(true);
                    String resultado = rs.getString(1);
                    System.out.println(resultado);
                    parts = resultado.split(":-:");

                    String coRespuesta = parts[0];
                    String deRespuesta = parts[1];

                    if("OK".equals(coRespuesta)) {
                        result.setCodigo(Integer.parseInt(deRespuesta));
                        result.setIsSuccess(true);
                        System.out.println("aqui 1");
                    }else{
                        result.setIsSuccess(false);
                        result.setCodigo(0);
                        log.error("InventarioCensoForestalDetalleRepositoryImpl - GuardarInventarioCensoForestalDetalleType" + "Ocurrió un error :" + deRespuesta);
                        System.out.println("aqui 2");
                    }

 
                    log.info("CORRECTO TYPE DAO 1");
                } catch (Exception e) {
                    log.info("ERROR TYPE DAO 1");
                    log.error("InventarioCensoForestalDetalleRepositoryImpl - GuardarInventarioCensoForestalDetalleTypeNM" + "Ocurrió un error2 :" + e.getMessage());
                    result.setCodigo(-1);
                    result.setIsSuccess(false);
                    result.setMessage(e.getMessage());
                    throw e;

                }
            });

           
            return result;
        } catch (Exception e) {
            log.info("ERROR TYPE DAO 1");
            log.error("InventarioCensoForestalDetalleRepositoryImpl - GuardarInventarioCensoForestalDetalleTypeNM" + "Ocurrió un error :" + e.getMessage());
            result.setCodigo(-1);
            result.setIsSuccess(false);
            result.setMessage(e.getMessage());
            throw e;
        }
    }

    @Override
    public List<InventarioCensoForestalDetalleEntity> listarInventarioCensoForestalDetalle(Integer idInventarioCensoForestal) {
        ResultClassEntity result = new ResultClassEntity();
        StoredProcedureQuery processStored = em.createStoredProcedureQuery("PlanManejo.pa_InventarioCensoForestalDetalle_Listar ");
        processStored.registerStoredProcedureParameter("idInventarioCensoForestal", Integer.class, ParameterMode.IN); 
        SpUtil.enableNullParams(processStored);
        processStored.setParameter("idInventarioCensoForestal", idInventarioCensoForestal);
 
        try {
            // Execute query
            processStored.execute();

            List<InventarioCensoForestalDetalleEntity> lstInventarioForestalAnexo3Detalle = new ArrayList<>();
            List<Object[]> spResult = processStored.getResultList();
            if (spResult.size() >= 1) {
                InventarioCensoForestalDetalleEntity invd = null;
                for (Object[] row_ : spResult) {
                    invd = new InventarioCensoForestalDetalleEntity();
                    invd.setIdInventarioCensoForestalDetalle(row_[0] == null ? null : (Integer) row_[0]);
                    invd.setIdInventarioCensoForestal(row_[1] == null ? null : (Integer) row_[1]);
                    invd.setParcela(row_[2] == null ? null : (String) row_[2]);
                    invd.setUnidadTrabajo(row_[3] == null ? null : (String) row_[3]);
                    invd.setFaja(row_[4] == null ? null : (String) row_[4]);
                    invd.setNumeroArbol(row_[5] == null ? null : (String) row_[5]);
                    invd.setCodigoArbol(row_[6] == null ? null : (String) row_[6]);
                    invd.setCodigoArbolMc(row_[7] == null ? null : (String) row_[7]);
                    invd.setIdNombreComun(row_[8] == null ? null : (Integer) row_[8]);
                    invd.setIdNombreCientifico(row_[9] == null ? null : (Integer) row_[9]);
                    invd.setNombreComun(row_[10] == null ? null : (String) row_[10]);
                    invd.setNombreCientifico(row_[11] == null ? null : (String) row_[11]);
                    invd.setNombreNativo(row_[12] == null ? null : (String) row_[12]);
                    invd.setFamilia(row_[13] == null ? null : (String) row_[13]);
                    invd.setProductoTipo(row_[14] == null ? null : (String) row_[14]);
                    invd.setUnidadMedida(row_[15] == null ? null : (String) row_[15]);
                  
                    invd.setCantidad(row_[16] == null ? null : new BigDecimal(row_[16].toString()).doubleValue());
                    invd.setIdCondicionArbol(row_[17] == null ? null : (Integer) row_[17]);
                    invd.setCondicionArbol(row_[18] == null ? null : (String) row_[18]);
                    invd.setDescripcion(row_[19] == null ? null : (String) row_[19]);
                    invd.setDap(row_[20] == null ? null : new BigDecimal(row_[20].toString()).doubleValue());
                    invd.setCalidadFuste(row_[21] == null ? null : (String) row_[21]);
                    invd.setCoordenadaEste(row_[22] == null ? null : (BigDecimal) row_[22]);
                    invd.setAlturaComercial(row_[23] == null ? null : new BigDecimal(row_[23].toString()).doubleValue());
                    invd.setCoordenaddNorte(row_[24] == null ? null : (BigDecimal) row_[24]);
                    invd.setZona(row_[25] == null ? null : (String) row_[25]);
                    invd.setVolumen(row_[26] == null ? null : new BigDecimal(row_[26].toString()).doubleValue());
                    
                    lstInventarioForestalAnexo3Detalle.add(invd);
                }
            }
            System.out.println("listarInventarioCensoForestalDetalle: " + lstInventarioForestalAnexo3Detalle.size());
            return lstInventarioForestalAnexo3Detalle;

        } catch (Exception e) {
            log.error("InventarioCensoForestalRepositoryImpl - listarInventarioCensoForestalDetalle" + "Ocurrió un error :" + e.getMessage());
            throw e;
        }

    }

    @Override
    public RecursosForestalesMaderablesDTO recursosForestalesMaderablesResumenSinParcela(Integer idPlanManejo, String tipoGeometria) {
        StoredProcedureQuery processStored = em.createStoredProcedureQuery("PlanManejo.PA_CENSO_RECURSOSFORESTALES_MADERABLES_RESUMEN_SINPC");
        processStored.registerStoredProcedureParameter("idPlanManejo", Integer.class, ParameterMode.IN);
        processStored.registerStoredProcedureParameter("tipoGeometria", String.class, ParameterMode.IN);
        SpUtil.enableNullParams(processStored);
        processStored.setParameter("idPlanManejo", idPlanManejo);
        processStored.setParameter("tipoGeometria", tipoGeometria);
        try {
            // Execute query
            processStored.execute();

            List<RecursosForestalesMaderablesDTO> recursosForestalesMaderables = new ArrayList<>();
            List<Object[]> spResult = processStored.getResultList();
            if (spResult.size() >= 1) {
                RecursosForestalesMaderablesDTO cen = null;
                for (Object[] row_ : spResult) {
                    cen = new RecursosForestalesMaderablesDTO();
                    cen.setAreaTotalCensada(row_[0] == null ? null : (BigDecimal) row_[0]);
                    cen.setEspeciesCensadas(row_[1] == null ? null : (Integer) row_[1]);
                    cen.setArbolesCensados(row_[2] == null ? null : (Integer) row_[2]);
                    recursosForestalesMaderables.add(cen);
                }
            }
            return recursosForestalesMaderables.get(0);
        } catch (Exception e) {

            log.error("InventarioCensoForestalRepositoryImpl - recursosForestalesMaderablesResumenSinParcela" + "Ocurrió un error :" + e.getMessage());
            //throw e;
            return new RecursosForestalesMaderablesDTO();
        }
    }

    @Override
    public List<RecursosForestalesMaderablesParcelaDTO> recursosForestalesMaderablesSinParcela(Integer idPlanManejo) {
        StoredProcedureQuery processStored = em.createStoredProcedureQuery("PlanManejo.PA_CENSO_RECURSOSFORESTALES_MADERABLES_SINPC");
        processStored.registerStoredProcedureParameter("idPlanManejo", Integer.class, ParameterMode.IN);
        SpUtil.enableNullParams(processStored);
        processStored.setParameter("idPlanManejo", idPlanManejo);
        List<RecursosForestalesMaderablesParcelaDTO> recursosForestalesMaderablesParcelas = new ArrayList<>();
        try {
            // Execute query
            processStored.execute();

            recursosForestalesMaderablesParcelas = new ArrayList<>();
            List<Object[]> spResult = processStored.getResultList();
            if (spResult.size() >= 1) {
                RecursosForestalesMaderablesParcelaDTO inv = null;
                for (Object[] row_ : spResult) {
                    inv = new RecursosForestalesMaderablesParcelaDTO();
                    inv.setIdPlanManejo(row_[0] == null ? null : (Integer) row_[0]);
                    inv.setIdParcela(row_[1] == null ? null : (String) row_[1]);
                    inv.setParcela(row_[2] == null ? null : (String) row_[2]);
                    inv.setAreaParcela(row_[3] == null ? null : (BigDecimal) row_[3]);
                    recursosForestalesMaderablesParcelas.add(inv);
                }
            }
            return recursosForestalesMaderablesParcelas;
        } catch (Exception e) {
            log.error("InventarioCensoForestalRepositoryImpl - recursosForestalesMaderablesSinParcela" + "Ocurrió un error :" + e.getMessage());
            //throw e;
            return recursosForestalesMaderablesParcelas = new ArrayList<>();
        }
    }

}
