package pe.gob.serfor.mcsniffs.repository.impl;

import com.fasterxml.jackson.annotation.JsonFormat;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.support.JdbcDaoSupport;
import org.springframework.stereotype.Repository;
import pe.gob.serfor.mcsniffs.dto.integracion.*;
import pe.gob.serfor.mcsniffs.entity.Dto.TituloHabilitante.TituloHabilitanteDTO;
import pe.gob.serfor.mcsniffs.entity.TituloHabilitanteEntity;
import pe.gob.serfor.mcsniffs.repository.IntegracionTituloHabilitanteRepository;
import pe.gob.serfor.mcsniffs.repository.util.SpUtil;

import javax.annotation.PostConstruct;
import javax.persistence.EntityManager;
import javax.persistence.ParameterMode;
import javax.persistence.PersistenceContext;
import javax.persistence.StoredProcedureQuery;
import javax.sql.DataSource;
import java.math.BigDecimal;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Repository
public class IntegracionTituloHabilitanteRepositoryImpl extends JdbcDaoSupport implements IntegracionTituloHabilitanteRepository {

    @Autowired
    @Qualifier("dataSourceBDMCSNIFFS")
    DataSource dataSource;

    private static final Logger log = LogManager.getLogger(TituloHabilitanteRepositoryImpl.class);

    @PersistenceContext
    private EntityManager entityManager;
    @PostConstruct
    private void initialize(){
        setDataSource(dataSource);
    }

    @Override
    public List<TitularResponse> listarTituloHabilitante(FiltroTituloHabilitante param) throws Exception {

        try {
            StoredProcedureQuery processStored = entityManager.createStoredProcedureQuery("Integracion.PA_TITULAR_CONSULTAR");
            processStored.registerStoredProcedureParameter("ID_TITULOHABILITANTE", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("TIPO_DOCUMENTO", String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("NUMERO_DOCUMENTO", String.class, ParameterMode.IN);
            SpUtil.enableNullParams(processStored);
            processStored.setParameter("ID_TITULOHABILITANTE", param.getIdTitulohabilitante());
            processStored.setParameter("TIPO_DOCUMENTO", param.getTipoDocumento());
            processStored.setParameter("NUMERO_DOCUMENTO", param.getNumeroDocumento());

            processStored.execute();
            List<TitularResponse> result = new ArrayList<>();
            List<Object[]> spResult = processStored.getResultList();

            List<TituloHabilitanteResponse> resultTitulosHab = new ArrayList<>();
            if (spResult.size() >= 1){
                TitularResponse th = null;
                for (Object[] row_: spResult){
                    th = new TitularResponse();

                    th.setNumeroRuc(row_[0]==null?null:(String) row_[0]);
                    th.setRazonSocial(row_[1]==null?null:(String) row_[1]);
                    th.setTipoPersona(row_[2]==null?null:(String) row_[2]);
                    th.setNuReguni(row_[3]==null?null:(String) row_[3]);
                    th.setTipoDocumento(row_[4]==null?null:(String) row_[4]);
                    th.setNumeroDocumento(row_[5]==null?null:(String) row_[5]);
                    th.setLicenciaConducirNumero(row_[6]==null?null:(String) row_[6]);
                    th.setNombreRep(row_[7]==null?null:(String) row_[7]);
                    th.setApePatRep(row_[8]==null?null:(String) row_[8]);
                    th.setApeMatRep(row_[9]==null?null:(String) row_[9]);
                    th.setDirecNotificacion(row_[10]==null?null:(String) row_[10]);
                    th.setCodDistRep(row_[11]==null?null:(String) row_[11]);
                    th.setCodProvRep(row_[12]==null?null:(String) row_[12]);
                    th.setCodDptoRep(row_[13]==null?null:(String) row_[13]);
                    th.setCodRubro(row_[14]==null?null:(String) row_[14]);
                    th.setCodGiro(row_[15]==null?null:(String) row_[15]);
                    th.setActividad(row_[16]==null?null:(String) row_[16]);
                    th.setDireccionNotificacion(row_[17]==null?null:(String) row_[17]);
                    th.setCodDist(row_[18]==null?null:(String) row_[18]);
                    th.setCodProv(row_[19]==null?null:(String) row_[19]);
                    th.setCodDpto(row_[20]==null?null:(String) row_[20]);
                    th.setUbigeoNotificacion(row_[21]==null?null:(String) row_[21]);
                    th.setIdAutoridadForestal(row_[22]==null?0:(Integer) row_[22]);
                    th.setTelefono(row_[23]==null?null:(String) row_[23]);
                    th.setTelefono2(row_[24]==null?null:(String) row_[24]);
                    th.setFax(row_[25]==null?null:(String) row_[25]);
                    th.setEmailNotificacion(row_[26]==null?null:(String) row_[26]);
                    th.setWeb(row_[27]==null?null:(String) row_[27]);
                    th.setAlianza(row_[28]==null?null:(String) row_[28]);
                    th.setNota(row_[29]==null?null:(String) row_[29]);
                    th.setEstado(row_[30]==null?null:(String) row_[30]);
                    th.setCodOfiTramite(row_[31]==null?null:(String) row_[31]);
                    th.setCodOfiCre(row_[32]==null?null:(String) row_[32]);
                    th.setCodOfiMod(row_[33]==null?null:(String) row_[33]);
                    th.setIdUsuarioRegistro(row_[34]==null?0:(Integer) row_[34]);
                    th.setFecRegistro(row_[35]==null?null:(Date) row_[35]);
                    th.setIdUsuarioModificacion(row_[36]==null?0:(Integer) row_[36]);
                    th.setFechaModificacion(row_[37]==null?null:(Date) row_[37]);
                    th.setFecRec(row_[38]==null?null:(Date) row_[38]);
                    th.setFecVal(row_[39]==null?null:(Date) row_[39]);
                    th.setDateTimestamp(row_[40]==null?null:(Date) row_[40]);
                    th.setReniecIsValidate(row_[41]==null?null:(String) row_[41]);
                    th.setReniecDateValidate(row_[42]==null?null:(Date) row_[42]);
                    th.setSunatIsValidate(row_[43]==null?null:(String) row_[43]);
                    th.setSunatDateValidate(row_[44]==null?null:(Date) row_[44]);
                    th.setSunatValidateBy(row_[45]==null?null:(String) row_[45]);
                    th.setSunatRucEstadoId(row_[46]==null?null:(String) row_[46]);
                    th.setSunatRucCondicionId(row_[47]==null?null:(String) row_[47]);
                    th.setBdOrigen(row_[48]==null?0:(Integer) row_[48]);
                    th.setTablaOrigen(row_[49]==null?null:(String) row_[49]);
                    th.setIdTablaOrigen(row_[50]==null?0:(Integer) row_[50]);
                    th.setFecCarga(row_[51]==null?null:(Date) row_[51]);
                    th.setIdEmpresa(row_[52]==null?null:(String) row_[52]);

                    th.setListTitulosHabilitante(resultTitulosHab);
                    result.add(th);


                }


                //CONSULTA TITULOS HABILITANTES

                StoredProcedureQuery processStoredTitHab = entityManager.createStoredProcedureQuery("Integracion.PA_TITULOHABILITANTE_CONSULTAR");
                processStoredTitHab.registerStoredProcedureParameter("ID_TITULOHABILITANTE", Integer.class, ParameterMode.IN);
                processStoredTitHab.registerStoredProcedureParameter("TIPO_DOCUMENTO", String.class, ParameterMode.IN);
                processStoredTitHab.registerStoredProcedureParameter("NUMERO_DOCUMENTO", String.class, ParameterMode.IN);
                SpUtil.enableNullParams(processStoredTitHab);
                processStoredTitHab.setParameter("ID_TITULOHABILITANTE", param.getIdTitulohabilitante());
                processStoredTitHab.setParameter("TIPO_DOCUMENTO", param.getTipoDocumento());
                processStoredTitHab.setParameter("NUMERO_DOCUMENTO", param.getNumeroDocumento());

                processStoredTitHab.execute();


                List<Object[]> spResultTitulosHab = processStoredTitHab.getResultList();

                if (spResultTitulosHab.size() >= 1) {
                    TituloHabilitanteResponse thx = null;
                    for (Object[] rowth_ : spResultTitulosHab) {
                        thx = new TituloHabilitanteResponse();

                        thx.setIdTituloHabilitante(rowth_[0]==null?0:(Integer) rowth_[0]);
                        thx.setNumeroTituloHabilitante(rowth_[1]==null?null:(String) rowth_[1]);
                        thx.setIdEmpresaForestal(rowth_[2]==null?null:(String) rowth_[2]);
                        thx.setNumeroDocumento(rowth_[3]==null?null:(String) rowth_[3]);
                        thx.setCodigoCuenca(rowth_[4]==null?null:(String) rowth_[4]);
                        thx.setCodActividad(rowth_[5]==null?null:(String) rowth_[5]);
                        thx.setCodigoModalidad(rowth_[6]==null?null:(String) rowth_[6]);
                        thx.setCodigoDistrito(rowth_[7]==null?null:(String) rowth_[7]);
                        thx.setCodigoProvincia(rowth_[8]==null?null:(String) rowth_[8]);
                        thx.setCodigoDepartamento(rowth_[9]==null?null:(String) rowth_[9]);
                        thx.setCodigoArffs(rowth_[10]==null?null:(String) rowth_[10]);
                        thx.setCodSede(rowth_[11]==null?null:(String) rowth_[11]);
                        thx.setCodPcon(rowth_[12]==null?null:(String) rowth_[12]);
                        thx.setCodigoRecurso(rowth_[13]==null?null:(String) rowth_[13]);
                        thx.setCodigoOficinaAsignada(rowth_[14]==null?null:(String) rowth_[14]);
                        thx.setCodigoOficinaEmite(rowth_[15]==null?null:(String) rowth_[15]);
                        thx.setArea(rowth_[16]==null?0:((BigDecimal)rowth_[16]).intValue());
                        thx.setNuDocumentoRep(rowth_[17]==null?null:(String) rowth_[17]);
                        thx.setRepresentanteLegal(rowth_[18]==null?null:(String) rowth_[18]);
                        thx.setFechaInicioVigencia(rowth_[19]==null?null:(Date) rowth_[19]);
                        thx.setFechaFinVigencia(rowth_[20]==null?null:(Date) rowth_[20]);
                        thx.setFecFirmaContrato(rowth_[21]==null?null:(Date) rowth_[21]);
                        thx.setCodigoContratoAnterior(rowth_[22]==null?null:(String) rowth_[22]);
                        thx.setNumeroOri(rowth_[23]==null?null:(String) rowth_[23]);
                        thx.setNumeroOrg(rowth_[24]==null?null:(String) rowth_[24]);
                        thx.setNumeroRors(rowth_[25]==null?null:(String) rowth_[25]);
                        thx.setMotivoSuspension(rowth_[26]==null?null:(String) rowth_[26]);
                        thx.setFechaPgmf(rowth_[27]==null?null:(Date) rowth_[27]);
                        thx.setMontoOfertado(rowth_[28]==null?null:(String) rowth_[28]);
                        thx.setNota(rowth_[29]==null?null:(String) rowth_[29]);
                        thx.setEstado(rowth_[30]==null?null:(String) rowth_[30]);
                        thx.setOk(rowth_[31]==null?null:(String) rowth_[31]);
                        thx.setCodigoOficinaTramite(rowth_[32]==null?null:(String) rowth_[32]);
                        thx.setCodigoOficinaCrea(rowth_[33]==null?null:(String) rowth_[33]);
                        thx.setCodigoOficinaModifica(rowth_[34]==null?null:(String) rowth_[34]);
                        thx.setCodigoUsuarioCrea(rowth_[35]==null?null:(String) rowth_[35]);
                        thx.setFeccre(rowth_[36]==null?null:(Date) rowth_[36]);
                        thx.setCodUsuMod(rowth_[37]==null?null:(String) rowth_[37]);
                        thx.setFecmod(rowth_[38]==null?null:(Date) rowth_[38]);
                        thx.setFecrec(rowth_[39]==null?null:(Date) rowth_[39]);
                        thx.setFecVal(rowth_[40]==null?null:(Date) rowth_[40]);
                        thx.setFecActual(rowth_[41]==null?null:(Date) rowth_[41]);
                        thx.setBdOrigen(rowth_[42]==null?0:(Integer) rowth_[42]);
                        thx.setTablaOrigen(rowth_[43]==null?null:(String) rowth_[43]);
                        thx.setIdTablaOrigen(rowth_[44]==null?0:(Integer) rowth_[44]);
                        thx.setFechaCarga(rowth_[45]==null?null:(Date) rowth_[45]);
                        thx.setDistritos(rowth_[46]==null?null:(String) rowth_[46]);
                        thx.setIdEmpresa(rowth_[47]==null?0:(Integer) rowth_[47]);
                        thx.setFechaRegistro(rowth_[48]==null?null:(Date) rowth_[48]);
                        thx.setIdUsuarioRegistro(rowth_[49]==null?0:(Integer) rowth_[49]);
                        thx.setFechaModificacion(rowth_[50]==null?null:(Date) rowth_[50]);
                        thx.setIdUsuarioModificacion(rowth_[51]==null?0:(Integer) rowth_[51]);
                        thx.setCodigoEstadoTh(rowth_[52]==null?null:(String) rowth_[52]);
                        thx.setEstadoQa(rowth_[53]==null?0:(Integer) rowth_[53]);
                        thx.setPlanConsolidado(rowth_[54]==null?0:(Integer) rowth_[54]);
                        thx.setNuRegLoth(rowth_[55]==null?null:(String) rowth_[55]);

                        resultTitulosHab.add(thx);
                    }

                }




            }

            return  result;

        } catch (Exception e) {
            log.error("IntegracionTituloHabilitanteRepositoryImpl - listarTituloHabilitante"+"Ocurrió un error :" + e.getMessage());
            throw e;
        }
    }

    @Override
    public List<PlanManejoResponse> listarPlanManejo(FiltroPlanManejo param) throws Exception {
        try {
            StoredProcedureQuery processStored = entityManager.createStoredProcedureQuery("Integracion.PA_PLAN_MANEJO_CONSULTAR");
            processStored.registerStoredProcedureParameter("ID_PLAN_MANEJO", Integer.class, ParameterMode.IN);
            SpUtil.enableNullParams(processStored);
            processStored.setParameter("ID_PLAN_MANEJO", param.getIdPlanManejo());

            processStored.execute();
            List<PlanManejoResponse> result = new ArrayList<>();
            List<Object[]> spResult = processStored.getResultList();

            List<EspecieResponse> resultEspecies = new ArrayList<>();
            List<ResolucionResponse> resultResoluciones = new ArrayList<>();
            List<RegenteResponse> resultRegendes = new ArrayList<>();


            if (spResult.size() >= 1) {
                PlanManejoResponse th = null;
                for (Object[] row_ : spResult) {
                    th = new PlanManejoResponse();

                    th.setIdPlanManejo(row_[0] == null ? null : (Integer) row_[0]);
                    th.setCorrelativoPmAprobado(row_[1] == null ? null : (String) row_[1]);
                    th.setIdTituloHabilitante(row_[2] == null ? 0 : (Integer) row_[2]);
                    th.setNuTituloHabilitante(row_[3] == null ? null : (String) row_[3]);
                    th.setIdPlanManejoPadre(row_[4] == null ? 0 : (Integer) row_[4]);
                    th.setNuDocumento(row_[5] == null ? null : (String) row_[5]);
                    th.setNPoa(row_[6] == null ? null : (String) row_[6]);
                    th.setFechaResolucion(row_[7] == null ? null : (Date) row_[7]);
                    th.setFechaInicio(row_[8] == null ? null : (Date) row_[8]);
                    th.setFechaFin(row_[9] == null ? null : (Date) row_[9]);
                    th.setCodigoTipoTh(row_[10] == null ? null : (String) row_[10]);
                    th.setCodSta(row_[11] == null ? null : (String) row_[11]);
                    th.setServicio(row_[12] == null ? null : (String) row_[12]);
                    th.setNumeroRegistro(row_[13] == null ? null : (String) row_[13]);
                    th.setZafra(row_[14] == null ? 0 : (Integer) row_[14]);
                    th.setParcelaCorta(row_[15] == null ? null : (String) row_[15]);
                    th.setFechaPresentacion(row_[16] == null ? null : (Date) row_[16]);
                    th.setArea(row_[17] == null ? null : (Double) row_[17]);
                    th.setMontoAnual(row_[18] == null ? null : (String) row_[18]);
                    th.setEstado(row_[19] == null ? null : (String) row_[19]);
                    th.setOk(row_[20] == null ? null : (String) row_[20]);
                    th.setCodigoOfiTra(row_[21] == null ? null : (String) row_[21]);
                    th.setCodigoOfiCrea(row_[22] == null ? null : (String) row_[22]);
                    th.setCodigoOfiModi(row_[23] == null ? null : (String) row_[23]);
                    th.setIdUsuarioRegistro(row_[24] == null ? 0 : (Integer) row_[24]);
                    th.setFechaCrea(row_[25] == null ? null : (Date) row_[25]);
                    th.setIdUsuarioModificacion(row_[26] == null ? null : (String) row_[26]);
                    th.setFechaModificacion(row_[27] == null ? null : (Date) row_[27]);
                    th.setFecRec(row_[28] == null ? null : (Date) row_[28]);
                    th.setFecVal(row_[29] == null ? null : (Date) row_[29]);
                    th.setIdTipoPlan(row_[30] == null ? 0 : (Integer) row_[30]);
                    th.setBdOrigen(row_[31] == null ? 0 : (Integer) row_[31]);
                    th.setTablaOrigen(row_[32] == null ? null : (String) row_[32]);
                    th.setFechaCarga(row_[33] == null ? null : (Date) row_[33]);
                    th.setIdEmpresa(row_[34] == null ? null : (String) row_[34]);

                    th.setListEspecie(resultEspecies);
                    th.setListRegente(resultRegendes);
                    th.setListResolucion(resultResoluciones);
                    result.add(th);

                }
            }

                //OBTIENE LIST ESPECIEE

                StoredProcedureQuery processStoredEspecie = entityManager.createStoredProcedureQuery("Integracion.PA_PLANMANEJO_ESPECIES_CONSULTAR");
                processStoredEspecie.registerStoredProcedureParameter("ID_PLAN_MANEJO", Integer.class, ParameterMode.IN);
                SpUtil.enableNullParams(processStoredEspecie);
                processStoredEspecie.setParameter("ID_PLAN_MANEJO", param.getIdPlanManejo());

                processStoredEspecie.execute();

                List<Object[]> spResultEspecies = processStoredEspecie.getResultList();

                if (spResultEspecies.size() >= 1) {
                    EspecieResponse especies = null;
                    for (Object[] row_ : spResultEspecies) {
                        especies = new EspecieResponse();

                        especies.setIdEspeciePlan(row_[0]==null?null:(String) row_[0]);
                        especies.setIdPlanManejo(row_[1]==null?0:(Integer) row_[1]);
                        especies.setNumeroTituloHabilitante(row_[2]==null?null:(String) row_[2]);
                        especies.setNumeroPmf(row_[3]==null?null:(String) row_[3]);
                        especies.setZafra(row_[4]==null?0:(Integer) row_[4]);
                        especies.setParcelaCorta(row_[5]==null?null:(String) row_[5]);
                        especies.setProductoTipo(row_[6]==null?null:(String) row_[6]);
                        especies.setIdCientifico(row_[7]==null?0:(Integer)row_[7]);
                        especies.setIdComun(row_[8]==null?0:(Integer) row_[8]);
                        especies.setNombreCientifico(row_[9]==null?null:(String) row_[9]);
                        especies.setNombreComun(row_[10]==null?null:(String) row_[10]);
                        especies.setVolumen(row_[11]==null?0:((BigDecimal) row_[11]).intValue());
                        especies.setMovilizado(row_[12]==null?0:(Integer) row_[12]);
                        especies.setArboles(row_[13]==null?0:(Integer) row_[13]);
                        especies.setDmc(row_[14]==null?0:((BigDecimal) row_[14]).intValue());
                        especies.setBdOrigen(row_[15]==null?0:(Integer) row_[15]);
                        especies.setTablaOrigen(row_[16]==null?null:(String)row_[16]);
                        especies.setIdTablaOrigen(row_[17]==null?0:(Integer) row_[17]);
                        especies.setFechaCarga(row_[18]==null?null:(Date) row_[18]);
                        especies.setParentTablaOrigen(row_[19]==null?null:(String) row_[19]);
                        especies.setIdParentTablaOrigen(row_[20]==null?0:(Integer) row_[20]);
                        especies.setEstado(row_[21]==null?null:(String) row_[21]);
                        especies.setIdContrato(row_[22]==null?0:(Integer) row_[22]);
                        resultEspecies.add(especies);


                    }
                }

                // FIN OBTIENE LIST ESPECIE

                // OBTIENE LISTA RESOLUCIONES

                StoredProcedureQuery processStoredResoluciones = entityManager.createStoredProcedureQuery("Integracion.PA_PLANMANEJO_RESOLUCIONES_CONSULTAR");
                processStoredResoluciones.registerStoredProcedureParameter("ID_PLAN_MANEJO", Integer.class, ParameterMode.IN);
                SpUtil.enableNullParams(processStoredResoluciones);
                processStoredResoluciones.setParameter("ID_PLAN_MANEJO", param.getIdPlanManejo());

                processStoredResoluciones.execute();

                List<Object[]> spResultResoluciones = processStoredResoluciones.getResultList();

                if (spResultResoluciones.size() >= 1) {
                    ResolucionResponse resolucion = null;
                    for (Object[] row_ : spResultResoluciones) {
                        resolucion = new ResolucionResponse();

                        resolucion.setIdPlanManejoResolucion(row_[0] == null ? 0 : (Integer) row_[0]);
                        resolucion.setIdPlanManejo(row_[1] == null ? 0 : (Integer) row_[1]);
                        resolucion.setDocumento(row_[2] == null ? null : (String) row_[2]);
                        resolucion.setTipoDocumento(row_[3] == null ? null : (String) row_[3]);
                        resolucion.setFechaResolucion(row_[4] == null ? null : (Date) row_[4]);
                        resolucion.setFechaInicio(row_[5] == null ? null : (Date) row_[5]);
                        resolucion.setFechaFin(row_[6] == null ? null : (Date) row_[6]);
                        resolucion.setDescripcion(row_[7] == null ? null : (String) row_[7]);
                        resolucion.setEstado(row_[8] == null ? null : (String) row_[8]);
                        resolucion.setIdUsuarioRegistro(row_[9] == null ? 0 : (Integer) row_[9]);
                        resolucion.setFechaRegistro(row_[10] == null ? null : (Date) row_[10]);
                        resolucion.setIdUsuarioModificacion(row_[11] == null ? null : (String) row_[11]);
                        resolucion.setFechaModificacion(row_[12] == null ? null : (Date) row_[12]);

                        resultResoluciones.add(resolucion);

                    }
                }
                // FIN RESOLUCIONES


                // OBTIENE LISTA REGENDE

                StoredProcedureQuery processStoredRegende = entityManager.createStoredProcedureQuery("Integracion.PA_PLANMANEJO_REGENTES_CONSULTAR");
                processStoredRegende.registerStoredProcedureParameter("ID_PLAN_MANEJO", Integer.class, ParameterMode.IN);
                SpUtil.enableNullParams(processStoredRegende);
                processStoredRegende.setParameter("ID_PLAN_MANEJO", param.getIdPlanManejo());

                processStoredRegende.execute();

                List<Object[]> spResultRegende = processStoredRegende.getResultList();

                if (spResultRegende.size() >= 1) {
                    RegenteResponse regente = null;
                    for (Object[] row_ : spResultRegende) {
                        regente = new RegenteResponse();

                        regente.setIdInfGeneral(row_[0] == null ? 0 : (Integer) row_[0]);
                        regente.setIdPlanManejo(row_[1] == null ? 0 : (Integer) row_[1]);
                        regente.setIdPersonaIngForestal(row_[2] == null ? null : (String) row_[2]);
                        regente.setApellidos(row_[3] == null ? null : (String) row_[3]);
                        regente.setNombres(row_[4] == null ? null : (String) row_[4]);
                        regente.setNumeroLicencia(row_[5] == null ? null : (String) row_[5]);
                        regente.setEstado(row_[6] == null ? null : (String) row_[6]);
                        regente.setFechaRegistro(row_[7] == null ? null : (Date) row_[7]);
                        regente.setFechaFin(row_[8] == null ? null : (Date) row_[8]);
                        regente.setIdUsuarioRegistro(row_[9] == null ? 0 : (Integer) row_[9]);
                        regente.setDatum(row_[10] == null ? null : (Date) row_[10]);
                        regente.setIdUsuarioModificacion(row_[11] == null ? 0 : (Integer) row_[11]);
                        regente.setFechaModificacion(row_[12] == null ? null : (Date) row_[12]);

                        resultRegendes.add(regente);


                    }
                }
                // FIN REGENDE


            return  result;

        } catch (Exception e) {
            log.error("IntegracionTituloHabilitanteRepositoryImpl - listarPlanManejo"+"Ocurrió un error :" + e.getMessage());
            throw e;
        }

    }

    @Override
    public List<CensoForestalResponse> listarPlanManejoCensoForestal(FiltroPlanManejo param) throws Exception {
        try {
            StoredProcedureQuery processStored = entityManager.createStoredProcedureQuery("Integracion.PA_PLANMANEJO_CENSOFORESTAL_CONSULTAR");
            processStored.registerStoredProcedureParameter("ID_PLAN_MANEJO", Integer.class, ParameterMode.IN);
            SpUtil.enableNullParams(processStored);
            processStored.setParameter("ID_PLAN_MANEJO", param.getIdPlanManejo());

            processStored.execute();
            List<CensoForestalResponse> result = new ArrayList<>();
            List<Object[]> spResult = processStored.getResultList();

            if (spResult.size() >= 1) {
                CensoForestalResponse th = null;
                for (Object[] row_ : spResult) {
                    th = new CensoForestalResponse();

                    th.setIdInventarioCensoForestalDet(row_[0] == null ? 0 : (Integer) row_[0]);
                    th.setIdPlanManejo(row_[1] == null ? 0 : (Integer) row_[1]);
                    th.setNumeroArbol(row_[2] == null ? null : (String) row_[2]);
                    th.setCodigoArbol(row_[3] == null ? null : (String) row_[3]);
                    th.setIdNombreCientifico(row_[4] == null ? 0 : (Integer) row_[4]);
                    th.setNombreCientifico(row_[5] == null ? null : (String) row_[5]);
                    th.setIdNombreComun(row_[6] == null ? 0 : (Integer) row_[6]);
                    th.setNombreComun(row_[7] == null ? null : (String) row_[7]);
                    th.setIdParcela(row_[8] == null ? 0 : (Integer) row_[8]);
                    th.setParcela(row_[9] == null ? null : (String) row_[9]);
                    th.setProductoTipo(row_[10] == null ? null : (String) row_[10]);
                    th.setDap(row_[11] == null ? BigDecimal.valueOf(0.00) : (BigDecimal) row_[11]);
                    th.setAlturaComercial(row_[12] == null ? BigDecimal.valueOf(0.00) :(BigDecimal) row_[12]);
                    th.setVolumen(row_[13] == null ? BigDecimal.valueOf(0.00) : (BigDecimal) row_[13]);
                    th.setFactorForma(row_[14] == null ? BigDecimal.valueOf(0.00) : (BigDecimal) row_[14]);
                    th.setIdCondicionaArbol(row_[15] == null ? 0 : (Integer) row_[15]);
                    th.setCondicionaArbol(row_[16] == null ? null : (String) row_[16]);
                    th.setCoordenadaEste(row_[17] == null ? null : (BigDecimal) row_[17]);
                    th.setCoordenadaNorte(row_[18] == null ? null : (BigDecimal) row_[18]);
                    th.setEstado(row_[19] == null ? null : (String) row_[19]);
                    th.setNota(row_[20] == null ? null : (String) row_[20]);
                    th.setIdEmpresa(row_[21] == null ? 0 : (Integer) row_[21]);
                    th.setIdUsuarioRegistro(row_[22] == null ? 0 : (Integer) row_[22]);
                    th.setFechaRegistro(row_[23] == null ? null : (Date) row_[23]);
                    th.setIdUsuarioModificacion(row_[24] == null ? 0 : (Integer) row_[24]);
                    th.setFechaModificacion(row_[25] == null ? null : (Date) row_[25]);
                    result.add(th);
                }
            }
            return  result;

        } catch (Exception e) {
            log.error("IntegracionTituloHabilitanteRepositoryImpl - listarCensoForestal"+"Ocurrió un error :" + e);
            throw e;
        }


    }


}
