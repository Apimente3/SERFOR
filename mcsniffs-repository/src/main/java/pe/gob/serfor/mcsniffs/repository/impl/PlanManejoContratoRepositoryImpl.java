package pe.gob.serfor.mcsniffs.repository.impl;


import javax.annotation.PostConstruct;
import javax.persistence.EntityManager;
import javax.persistence.Parameter;
import javax.persistence.ParameterMode;
import javax.persistence.PersistenceContext;
import javax.persistence.StoredProcedureQuery;
import javax.sql.DataSource;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.hibernate.query.procedure.internal.ProcedureParameterImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.support.JdbcDaoSupport;
import org.springframework.stereotype.Repository;

import pe.gob.serfor.mcsniffs.entity.*;
import pe.gob.serfor.mcsniffs.entity.Dto.Contrato.ContratoDto;
import pe.gob.serfor.mcsniffs.entity.Dto.PlanManejo.PlanManejoGeometriaParcelaCortaDto;
import pe.gob.serfor.mcsniffs.entity.Dto.PlanManejo.PlanManejoObtenerContrato;
import pe.gob.serfor.mcsniffs.entity.Parametro.ContratoTHDto;
import pe.gob.serfor.mcsniffs.entity.Parametro.PlanManejoForestalContratoDto;
import pe.gob.serfor.mcsniffs.repository.PlanManejoContratoRepository;
import pe.gob.serfor.mcsniffs.repository.util.SpUtil;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * @autor: Carlos Tang [02-09-2021]
 * @modificado:
 * @descripción: {Repository plan manejo contrato}
 */
@Repository
public class PlanManejoContratoRepositoryImpl extends JdbcDaoSupport implements PlanManejoContratoRepository {

    @Autowired
    @Qualifier("dataSourceBDMCSNIFFS")
    DataSource dataSource;

    private static final Logger log = LogManager.getLogger(PlanManejoContratoRepositoryImpl.class);

    @PersistenceContext
    private EntityManager em;

    @PostConstruct
    private void initialize(){
        setDataSource(dataSource);
    }

    @Override
    public ResultClassEntity obtenerPlanManejoContrato(PlanManejoContratoEntity planManejoContratoEntity) throws Exception{
        ResultClassEntity result = new ResultClassEntity();
        List<ContratoResponseRequest> lista = new ArrayList<ContratoResponseRequest>();


        try {
            StoredProcedureQuery processStored = em.createStoredProcedureQuery("PlanManejo.pa_PlanManejo_TituloHabilitante_Obtener");
            processStored.registerStoredProcedureParameter("idPlanManejoContrato", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("idPlanManejo", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("idContrato", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("tituloHabilitante", String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("numeroDocumentos", String.class, ParameterMode.IN);

            SpUtil.enableNullParams(processStored);
            processStored.setParameter("idPlanManejoContrato", planManejoContratoEntity.getIdPlanManejoContrato());
            processStored.setParameter("idPlanManejo", planManejoContratoEntity.getIdPlanManejo());
            processStored.setParameter("idContrato", planManejoContratoEntity.getIdContrato());
            processStored.setParameter("tituloHabilitante", planManejoContratoEntity.getTituloHabilitante());
            processStored.setParameter("numeroDocumentos", planManejoContratoEntity.getNumeroDocumentos());

            processStored.execute();

            List<Object[]> spResult = processStored.getResultList();
            if(spResult!=null){

                if (spResult.size() >= 1){
                    for (Object[] row : spResult) {

                        ContratoResponseRequest c = new ContratoResponseRequest();
                        c.setIdPlanManejoContrato(row[0]!=null?(Integer) row[0]:0);
                        c.setIdPlanManejo(row[1]!=null?(Integer) row[1]:0);
                        c.setIdContrato(row[2]!=null?(Integer) row[2]:0);
                        c.setCodigoEstadoContrato(""+ row[3]);
                        c.setTituloHabilitante(""+ row[5]);
                        c.setAreaTotal(row[6] != null ? ((BigDecimal) row[6]).doubleValue(): 0);
                        c.setDescripcionUnidadAprovechamiento(""+ row[7]);
                        c.setDescripcionRegion(""+ row[8]);
                        c.setContratoPrincipal(row[9]!=null?(Boolean) row[9]:false);
                        c.setDescripcionContrato(c.getTituloHabilitante());
                        c.setCodigoEstadoTH(row[10]!=null?""+ row[10]:"");
                        c.setNumeroDocumentoTitular(row[11]!=null?(String) row[11]:"");
                        c.setFullNameTitular(row[12]!=null?""+ row[12]:"");
                        c.setIdPlanManejoPadre(row[13]!=null ? (Integer) row[13] : 0);
                        c.setRelacion(row[17]!=null ? ""+ row[17] : null);
                        c.setPrincipal(row[18]!=null? (boolean) row[18] : false);
                        c.setPartidaRegistral(row[19]!=null?(String) row[19]:"");
                        c.setTituloPropiedad(row[20]!=null?(String) row[20]:"");


                        StoredProcedureQuery sp = em
                            .createStoredProcedureQuery("PlanManejo.pa_PlanManejoGeometria_ListarParcelaCortaByContrato");
                        sp.registerStoredProcedureParameter("idPlanManejo", Integer.class, ParameterMode.IN);
                        sp.registerStoredProcedureParameter("idContrato", Integer.class, ParameterMode.IN);
                        SpUtil.enableNullParams(sp);
                        sp.setParameter("idPlanManejo", (Integer) row[1]);
                        sp.setParameter("idContrato", (Integer) row[2]);
                        sp.execute();
                        List<PlanManejoGeometriaParcelaCortaDto> itemsParcela = new ArrayList<>();
                        List<PlanManejoGeometriaParcelaCortaDto> itemsParcelaAux = new ArrayList<>();
                        List<Object[]> listaParcela = sp.getResultList();
                        if (!listaParcela.isEmpty()) {
                            for (Object[] row2 : listaParcela) {
                                if((String) row2[9] == null){
                                    PlanManejoGeometriaParcelaCortaDto item = new PlanManejoGeometriaParcelaCortaDto();
                                    PlanManejoGeometriaParcelaCortaDto itemAux = new PlanManejoGeometriaParcelaCortaDto();
                                    itemAux.setParcelaCorta("" + row2[6]);
                                    itemsParcelaAux.add( itemAux);

                                    item.setParcelaCorta("" + row2[6]);
                                    item.setIdPlanManejoGeometria(row2[0]!=null ? (Integer) row2[0] : null);
                                    item.setNombreCapa("" + row2[1]);
                                    //item.setGeometria((String) row2[2]);
                                    item.setArea(row2[7]!=null ? ((BigDecimal) row2[7]).doubleValue() : null);

                                    item.setBloqueQuinquenal("" + row2[5]);

                                    try{
                                        item.setTieneFrenteCorta(Integer.parseInt((String)row2[6])>0?false:true );
                                    }catch(NumberFormatException e){
                                        item.setTieneFrenteCorta(true);
                                    }
                                    item.setPropiedad("" + row2[8]);
                                    item.setSeleccionado("" + row2[9]);
                                    item.setIdPlanManejo(row2[10]!=null ? (Integer) row2[10] : null);
                                    itemsParcela.add(item);
                                }
                            }
                        }
                        for (PlanManejoGeometriaParcelaCortaDto parc : itemsParcelaAux) {
                            parc.setParcelaCorta(((String)parc.getParcelaCorta()).replace('A',' ').replace('B',' ').replace('C',' ').replace('D',' ').replace('E',' ').replace('F',' ').trim());
                        }
                        c.setCantidadParcela((int)itemsParcelaAux.stream().distinct().count());
                        c.setNroCorrelativoPlanManejo(row[14]!=null ? (Integer) row[14] : null);
                        c.setNroAnio(row[15]!=null ? (Integer) row[15] : null);
                        c.setDescripcion("" + row[16]);
                        lista.add(c);
                    }
                }
            }

            result.setData(lista);
            result.setSuccess(true);
            result.setMessage("Se obtuvo los contratos del plan de manejo correctamente.");
        } catch (Exception e) {
            log.error("PlanManejoContratoRepositoryImpl - obtenerPlanManejoContrato"+"Ocurrió un error :" + e.getMessage());
            result.setSuccess(false);
            result.setMessage("Ocurrió un error.");
        }

        return result;
    }
    @Override
    public ResultClassEntity obtenerPlanManejoAprobadoContrato(PlanManejoContratoEntity planManejoContratoEntity) throws Exception{
        ResultClassEntity result = new ResultClassEntity();
        List<ContratoResponseRequest> lista = new ArrayList<ContratoResponseRequest>();


        try {
            StoredProcedureQuery processStored = em.createStoredProcedureQuery("PlanManejo.pa_PlanManejoAprobado_TituloHabilitante_Obtener");
            processStored.registerStoredProcedureParameter("idPlanManejoContrato", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("idPlanManejo", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("idContrato", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("tituloHabilitante", String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("numeroDocumentos", String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("ubigeo", String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("idAutoridadDependencia", Integer.class, ParameterMode.IN);

            SpUtil.enableNullParams(processStored);
            processStored.setParameter("idPlanManejoContrato", planManejoContratoEntity.getIdPlanManejoContrato());
            processStored.setParameter("idPlanManejo", planManejoContratoEntity.getIdPlanManejo());
            processStored.setParameter("idContrato", planManejoContratoEntity.getIdContrato());
            processStored.setParameter("tituloHabilitante", planManejoContratoEntity.getTituloHabilitante());
            processStored.setParameter("numeroDocumentos", planManejoContratoEntity.getNumeroDocumentos());
            processStored.setParameter("ubigeo", planManejoContratoEntity.getUbigeo());
            processStored.setParameter("idAutoridadDependencia", planManejoContratoEntity.getIdAutoridadDependencia());
            processStored.execute();

            List<Object[]> spResult = processStored.getResultList();
            if(spResult!=null){

                if (spResult.size() >= 1){
                    for (Object[] row : spResult) {

                        ContratoResponseRequest c = new ContratoResponseRequest();
                        c.setIdPlanManejoContrato((Integer) row[0]);
                        c.setIdPlanManejo((Integer) row[1]);
                        c.setIdContrato((Integer) row[2]);
                        c.setCodigoEstadoContrato((String) row[3]);
                        c.setTituloHabilitante((String) row[5]);
                        c.setAreaTotal((BigDecimal) row[6] != null ? ((BigDecimal) row[6]).doubleValue(): 0);
                        c.setDescripcionUnidadAprovechamiento((String) row[7]);
                        c.setDescripcionRegion((String) row[8]);
                        c.setContratoPrincipal((Boolean) row[9]);
                        c.setDescripcionContrato(c.getTituloHabilitante());
                        c.setCodigoEstadoTH(row[10]!=null?(String) row[10]:"");
                        c.setNumeroDocumentoTitular(row[11]!=null?(String) row[11]:"");
                        c.setFullNameTitular(row[12]!=null?(String) row[12]:"");
                        c.setIdPlanManejoPadre((Integer) row[13]==null ? 0 : (Integer) row[13]);
                        c.setRelacion((String) row[17]==null ? "" : (String) row[17]);
                        c.setPrincipal((boolean) row[18]);
                        c.setTipoClasePlan((String) row[19]);
                        c.setEstado((String) row[20]);
                        c.setIdPlanManejoPadrePO((Integer) row[21]==null ? 0 : (Integer) row[21]);
                        c.setNroPlanOperativo((Integer) row[22]==null ? 0 : (Integer) row[22]);
                        c.setIdTipoPlan((Integer) row[23]==null ? 0 : (Integer) row[23]);
                        c.setTextoLargo((String) row[24]==null ? "" : (String) row[24]);
                        StoredProcedureQuery sp = em
                            .createStoredProcedureQuery("PlanManejo.pa_PlanManejoGeometria_ListarParcelaCortaByContrato");
                        sp.registerStoredProcedureParameter("idPlanManejo", Integer.class, ParameterMode.IN);
                        sp.registerStoredProcedureParameter("idContrato", Integer.class, ParameterMode.IN);
                        SpUtil.enableNullParams(sp);
                        sp.setParameter("idPlanManejo", (Integer) row[13]);
                        sp.setParameter("idContrato", (Integer) row[2]);
                        sp.execute();
                        List<PlanManejoGeometriaParcelaCortaDto> itemsParcela = new ArrayList<>();
                        List<Object[]> listaParcela = sp.getResultList();
                        if (!listaParcela.isEmpty()) {
                            for (Object[] row2 : listaParcela) {
                                if((String) row2[9] == null){
                                    PlanManejoGeometriaParcelaCortaDto item = new PlanManejoGeometriaParcelaCortaDto();
                                    item.setIdPlanManejoGeometria((Integer) row2[0]);
                                    item.setNombreCapa((String) row2[1]);
                                    //item.setGeometria((String) row2[2]);
                                    item.setArea(((BigDecimal) row2[7]).doubleValue());
                                    item.setBloqueQuinquenal((String) row2[5]);
                                    item.setParcelaCorta((String) row2[6]);
                                    item.setPropiedad((String) row2[8]);
                                    item.setSeleccionado((String) row2[9]);
                                    item.setIdPlanManejo((Integer) row2[10]);
                                    itemsParcela.add(item);
                                }
                            }
                        }
                        c.setCantidadParcela(itemsParcela.size());
                        c.setNroCorrelativoPlanManejo((Integer) row[14]);
                        c.setNroAnio((Integer) row[15]);
                        c.setDescripcion((String) row[16]);
                        lista.add(c);
                    }
                }
            }

            result.setData(lista);
            result.setSuccess(true);
            result.setMessage("Se obtuvo los contratos del plan de manejo correctamente.");
        } catch (Exception e) {
            log.error("PlanManejoContratoRepositoryImpl - obtenerPlanManejoAprobadoContrato"+"Ocurrió un error :" + e.getMessage());
            result.setSuccess(false);
            result.setMessage("Ocurrió un error.");
           
        }

        return result;
    }
    @Override
    public ResultClassEntity validarNroPlanOperativo(PlanManejoObtenerContrato request) throws Exception{
        ResultClassEntity result = new ResultClassEntity();
        List<ContratoResponseRequest> lista = new ArrayList<ContratoResponseRequest>();


        try {
            StoredProcedureQuery processStored = em.createStoredProcedureQuery("PlanManejo.pa_PlanManejoAprobado_TituloHabilitante_ObtenerNroPO");
            processStored.registerStoredProcedureParameter("tituloHabilitante", String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("nroPO", Integer.class, ParameterMode.IN);
            SpUtil.enableNullParams(processStored);
            processStored.setParameter("tituloHabilitante", request.getCodigoTitulo());
            processStored.setParameter("nroPO", request.getNroPO());
            processStored.execute();

            List<Object[]> spResult = processStored.getResultList();
            if(spResult!=null){

                if (spResult.size() >= 1){
                    for (Object[] row : spResult) {

                        ContratoResponseRequest c = new ContratoResponseRequest();
                        c.setIdPlanManejoContrato((Integer) row[0]);
                        c.setTituloHabilitante((String) row[1]);
                        c.setNroPlanOperativo((Integer) row[2]==null ? 0 : (Integer) row[2]);
                        lista.add(c);
                    }
                }
            }

            result.setData(lista);
            result.setSuccess(true);
            result.setMessage("Se obtuvo los contratos del plan de manejo correctamente.");
        } catch (Exception e) {
            log.error("PlanManejoContratoRepositoryImpl - validarNroPlanOperativo"+"Ocurrió un error :" + e.getMessage());
            result.setSuccess(false);
            result.setMessage("Ocurrió un error.");
           
        }

        return result;
    }
    @Override
    public ResultClassEntity RegistrarPlanManejoContrato(PlanManejoContratoEntity planManejoContratoEntity)
            throws Exception {
        ResultClassEntity result = new ResultClassEntity();
        
        try {
            StoredProcedureQuery processStored = em.createStoredProcedureQuery("PlanManejo.pa_PlanManejoContrato_registrar");
            processStored.registerStoredProcedureParameter("idContrato", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("idPlanManejo", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("idUsuarioRegistro", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("principal", Boolean.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("codigoEstadoTH", String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("duracion", Integer.class, ParameterMode.IN);
            setStoreProcedureEnableNullParameters(processStored);
            //System.out.println(planManejoContratoEntity.getPlanManejo().getInfoGeneral().getDuracion());
            processStored.setParameter("idContrato", planManejoContratoEntity.getIdContrato());
            processStored.setParameter("idPlanManejo", planManejoContratoEntity.getIdPlanManejo());
            processStored.setParameter("idUsuarioRegistro", planManejoContratoEntity.getIdUsuarioRegistro());
            processStored.setParameter("principal", planManejoContratoEntity.getContratoPrincipal());
            processStored.setParameter("codigoEstadoTH", planManejoContratoEntity.getCodigoEstadoTH());
            processStored.setParameter("duracion", planManejoContratoEntity.getPlanManejo().getInfoGeneral().getDuracion());
            processStored.execute();
            result.setSuccess(true);
            result.setMessage("Se registró plan manejo.");
        } catch (Exception e) {
            log.error("PlanManejoContratoRepositoryImpl - obtenerPlanManejoContrato"+"Ocurrió un error :" + e.getMessage());
            result.setSuccess(false);
            result.setMessage("Ocurrió un error.");
           
        }
        return result;   
    }

    @Override
    public ResultClassEntity registrarPlanManejoAprobadoContrato(PlanManejoContratoEntity planManejoContratoEntity)
            throws Exception {
        ResultClassEntity result = new ResultClassEntity();
        
        try {
            StoredProcedureQuery processStored = em.createStoredProcedureQuery("PlanManejo.pa_PlanManejoContratoAprobado_registrar");
            processStored.registerStoredProcedureParameter("idContrato", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("idPlanManejo", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("idUsuarioRegistro", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("principal", Boolean.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("codigoEstadoTH", String.class, ParameterMode.IN);
            setStoreProcedureEnableNullParameters(processStored);
            processStored.setParameter("idContrato", planManejoContratoEntity.getIdContrato());
            processStored.setParameter("idPlanManejo", planManejoContratoEntity.getIdPlanManejo());
            processStored.setParameter("idUsuarioRegistro", planManejoContratoEntity.getIdUsuarioRegistro());
            processStored.setParameter("principal", planManejoContratoEntity.getContratoPrincipal());
            processStored.setParameter("codigoEstadoTH", planManejoContratoEntity.getCodigoEstadoTH());
            processStored.execute();
            result.setSuccess(true);
            result.setMessage("Se registró plan manejo contrato.");
        } catch (Exception e) {
            log.error("PlanManejoContratoRepositoryImpl - registrarPlanManejoAprobadoContrato"+"Ocurrió un error :" + e.getMessage());
            result.setSuccess(false);
            result.setMessage("Ocurrió un error.");
           
        }
        return result;   
    }

    @Override
    public ResultClassEntity actualizarPlanManejoAprobadoContrato(PlanManejoContratoEntity planManejoContratoEntity)
            throws Exception {
        ResultClassEntity result = new ResultClassEntity();
        
        try {
            StoredProcedureQuery processStored = em.createStoredProcedureQuery("PlanManejo.pa_PlanManejoContratoAprobado_actualizar");
            processStored.registerStoredProcedureParameter("idContrato", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("idPlanManejo", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("idUsuario", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("principal", Boolean.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("codigoEstadoTH", String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("nroPlanOperativo", Integer.class, ParameterMode.IN);
            setStoreProcedureEnableNullParameters(processStored);
            processStored.setParameter("idContrato", planManejoContratoEntity.getIdContrato());
            processStored.setParameter("idPlanManejo", planManejoContratoEntity.getIdPlanManejo());
            processStored.setParameter("idUsuario", planManejoContratoEntity.getIdUsuarioModificacion());
            processStored.setParameter("principal", planManejoContratoEntity.getContratoPrincipal());
            processStored.setParameter("codigoEstadoTH", planManejoContratoEntity.getCodigoEstadoTH());
            processStored.setParameter("nroPlanOperativo", planManejoContratoEntity.getNroPlanOperativo());
            processStored.execute();
            result.setSuccess(true);
            result.setMessage("Se actualizó plan manejo contrato PO.");
        } catch (Exception e) {
            log.error("PlanManejoContratoRepositoryImpl - registrarPlanManejoAprobadoContrato"+"Ocurrió un error :" + e.getMessage());
            result.setSuccess(false);
            result.setMessage("Ocurrió un error.");
           
        }
        return result;   
    }
    @Override
    public ResultClassEntity EliminarPlanManejoContrato(PlanManejoContratoEntity planManejoContratoEntity) throws Exception {
        ResultClassEntity result = new ResultClassEntity();
        try {
            StoredProcedureQuery processStored = em.createStoredProcedureQuery("dbo.pa_PlanManejoContrato_Eliminar");
            processStored.registerStoredProcedureParameter("idPlanManejo", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("idPlanManejoContrato", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("idUsuarioElimina", Integer.class, ParameterMode.IN);
            processStored.setParameter("idPlanManejo", planManejoContratoEntity.getIdPlanManejo());
            processStored.setParameter("idPlanManejoContrato", planManejoContratoEntity.getIdPlanManejoContrato());
            processStored.setParameter("idUsuarioElimina", planManejoContratoEntity.getIdUsuarioElimina());
            processStored.execute();

        }
        catch (Exception e){
            log.error("PlanManejoContratoRepositoryImpl - eliminarPlanManejoContrato"+"Ocurrió un error :" + e.getMessage());
            result.setSuccess(false);
            result.setMessage("Ocurrió un error.");
            return  result;
        }
        result.setSuccess(true);
        result.setMessage("Se eliminó plan de manejo.");
        return  result;
    }

    /**
     * @autor: Danny Nazario [13-01-2022]
     * @modificado: Danny Nazario [21-03-2022]
     * @descripción: {Listar PlanManejo Contrato por filtro}
     * @param: ParametroEntity
     * @return: ResponseEntity<ResponseVO>
     */
    @Override
    public ResultClassEntity listarPorFiltroPlanManejoContrato(ContratoDto request) throws Exception {
        ResultClassEntity result = new ResultClassEntity();

        List<ContratoResponseRequest> list = new ArrayList<>();
        try {
            StoredProcedureQuery sp = em.createStoredProcedureQuery("dbo.pa_PlanManejoContrato_ListarPorFiltro");
            sp.registerStoredProcedureParameter("nroDocumento", String.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("codTipoPlan", String.class, ParameterMode.IN);

            SpUtil.enableNullParams(sp);
            sp.setParameter("nroDocumento", request.getNumeroDocumento());
            sp.setParameter("codTipoPlan", request.getCodigoTipoPlan());
            sp.execute();
            List<Object[]> spResult = sp.getResultList();
            if (spResult != null && !spResult.isEmpty()) {
                for (Object[] row : spResult) {
                    ContratoResponseRequest obj = new ContratoResponseRequest();
                    obj.setIdPlanManejoContrato(row[0] == null ? null : (Integer) row[0]);
                    obj.setIdPlanManejo(row[1] == null ? null : (Integer) row[1]);
                    obj.setIdContrato(row[2] == null ? null : (Integer) row[2]);
                    obj.setCodigoEstadoContrato(row[3] == null ? null : (String) row[3]);
                    obj.setTituloHabilitante(row[4] == null ? null : (String) row[4]);
                    obj.setAreaTotal(row[5] == null ? null : ((BigDecimal) row[5]).doubleValue());
                    obj.setDescripcionUnidadAprovechamiento(row[6] == null ? null : (String) row[6]);
                    obj.setDescripcionRegion(row[7] == null ? null : (String) row[7]);
                    obj.setContratoPrincipal(row[8] == null ? null : (Boolean) row[8]);
                    obj.setDescripcionContrato(obj.getIdContrato().toString().concat(" .. ").concat(obj.getTituloHabilitante()));

                    obj.setCodigoTipoPersonaTitular(row[9] == null ? null : (String) row[9]);
                    obj.setDescripcionTipoPersonaTitular(row[10] == null ? null : (String) row[10]);
                    obj.setCodigoTipoDocumentoTitular(row[11] == null ? null : (String) row[11]);
                    obj.setDescripcionTipoDocIdentidadTitular(row[12] == null ? null : (String) row[12]);
                    obj.setNumeroDocumentoTitular(row[13] == null ? null : (String) row[13]);
                    obj.setNombreTitular(row[14] == null ? null : (String) row[14]);
                    obj.setApePaternoTitular(row[15] == null ? null : (String) row[15]);
                    obj.setApeMaternoTitular(row[16] == null ? null : (String) row[16]);
                    obj.setRazonSocialTitular(row[17] == null ? null : (String) row[17]);
                    obj.setCorreoTitular(row[18] == null ? null : (String) row[18]);
                    obj.setDomicilioLegalTitular(row[19] == null ? null : (String) row[19]);
                    obj.setCodigoTipoDocIdentidadRepLegal(row[20] == null ? null : (String) row[20]);
                    obj.setDescripcionTipoDocIdentidadRepLegal(row[21] == null ? null : (String) row[21]);
                    obj.setNumeroDocumentoRepLegal(row[22] == null ? null : (String) row[22]);
                    obj.setNombreRepresentanteLegal(row[23] == null ? null : (String) row[23]);
                    obj.setApePaternoRepLegal(row[24] == null ? null : (String) row[24]);
                    obj.setApeMaternoRepLegal(row[25] == null ? null : (String) row[25]);
                    obj.setCorreoRepLegal(row[26] == null ? null : (String) row[26]);
                    obj.setDistrito(row[27] == null ? null : (String) row[27]);
                    obj.setProvincia(row[28] == null ? null : (String) row[28]);
                    obj.setDepartamento(row[29] == null ? null : (String) row[29]);
                    obj.setIdDistritoContrato(row[30] == null ? null : (Integer) row[30]);
                    obj.setIdProvinciaContrato(row[31] == null ? null : (Integer) row[31]);
                    obj.setIdDepartamentoContrato(row[32] == null ? null : (Integer) row[32]);
                    list.add(obj);
                }
            }
            result.setData(list);
            result.setSuccess(true);
            result.setMessage("Se listó plan manejo contrato correctamente.");
            return result;
        } catch (Exception e) {
            log.error("PlanManejoContratoRepositoryImpl - listarPorFiltroPlanManejoContrato"+"Ocurrió un error :" + e.getMessage());
            result.setSuccess(false);
            result.setMessage("Ocurrió un error.");
            return  result;
        }
    }

    @Override
    public ResultClassEntity obtenerContratoPlanManejoPorFiltro(PlanGeneralManejoForestalEntity planmanejo) throws Exception {
        ResultClassEntity result = new ResultClassEntity();
        try {
            StoredProcedureQuery sp = em.createStoredProcedureQuery("dbo.pa_PlanManejo_ObtenerContratoPorfiltro");
            sp.registerStoredProcedureParameter("idPlanManejo", Integer.class, ParameterMode.IN);

            SpUtil.enableNullParams(sp);
            sp.setParameter("idPlanManejo", planmanejo.getIdPlanManejo());
            sp.execute();
            List<Object[]> spResultDet = sp.getResultList();

            List<ContratoResponseRequest> resultDet = null;            
            if (spResultDet!= null && !spResultDet.isEmpty()){
                resultDet = new ArrayList<>();
                ContratoResponseRequest temp = null;
                for (Object[] item: spResultDet) {
                    temp = new ContratoResponseRequest();
                    temp.setIdContrato(item[0]==null?null:(Integer) item[0]);
                    temp.setTituloHabilitante(item[1]==null?null:(String) item[1]);
                    resultDet.add(temp);
                }
            }

            result.setData(resultDet);
            result.setSuccess(true);
            result.setMessage("Se obtuvo Contrato correctamente.");
            return result;
        } catch (Exception e) {
            log.error("PlanManejoContratoRepositoryImpl - obtenerContratoPlanManejoPorFiltro"+"Ocurrió un error :" + e.getMessage());
            result.setSuccess(false);
            result.setMessage("Ocurrió un error.");
            return  result;
        }
    }



    public void setStoreProcedureEnableNullParameters(StoredProcedureQuery storedProcedureQuery) {
        if (storedProcedureQuery == null || storedProcedureQuery.getParameters() == null)
            return;

        for (Parameter parameter : storedProcedureQuery.getParameters()) {
            ((ProcedureParameterImpl) parameter).enablePassingNulls(true);
        }

    }
}
