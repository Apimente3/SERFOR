package pe.gob.serfor.mcsniffs.repository.impl;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

import javax.annotation.PostConstruct;
import javax.persistence.EntityManager;
import javax.persistence.ParameterMode;
import javax.persistence.PersistenceContext;
import javax.persistence.StoredProcedureQuery;
import javax.sql.DataSource;

import com.google.gson.Gson;
import org.apache.logging.log4j.LogManager;
import org.hibernate.procedure.ProcedureOutputs;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.support.JdbcDaoSupport;
import org.springframework.stereotype.Repository;

import pe.gob.serfor.mcsniffs.entity.CoreCentral.UbigeoRequest;
import pe.gob.serfor.mcsniffs.entity.Dto.TituloHabilitante.TituloHabilitanteDTO;
import pe.gob.serfor.mcsniffs.entity.Dto.TituloHabilitante.TituloHabilitantePersonaDTO;
import pe.gob.serfor.mcsniffs.entity.ResultClassEntity;
import pe.gob.serfor.mcsniffs.entity.TituloHabilitanteEntity;
import pe.gob.serfor.mcsniffs.entity.TituloHabilitantePersona;
import pe.gob.serfor.mcsniffs.entity.TituloHabilitantePersonaInput;
import pe.gob.serfor.mcsniffs.repository.LogAuditoriaRepository;
import pe.gob.serfor.mcsniffs.repository.TituloHabilitantePersonaRepository;
import pe.gob.serfor.mcsniffs.repository.util.SpUtil;

@Repository
public class TituloHabilitantePersonaRepositoryImpl extends JdbcDaoSupport implements TituloHabilitantePersonaRepository {
    /**
     * @autor: JaquelineDB [13-06-2021]
     * @modificado:
     * @descripción: {Servicio de Proceso oferta en esta clase consultan
     * todo lo referente a esta tabla}
     *
     */

    @Autowired
    @Qualifier("dataSourceBDMCSNIFFS")
    DataSource dataSource;
    @Autowired
    LogAuditoriaRepository logAuditoriaRepository;

   private static final org.apache.logging.log4j.Logger log = LogManager.getLogger(TituloHabilitantePersonaRepositoryImpl.class);

    @PersistenceContext
    private EntityManager em;

    @PostConstruct
    private void initialize(){
        setDataSource(dataSource);
    }

    /**
     * @autor: Carlos Tang [14-02-2023]
     * @modificado:
     * @descripción: {Listar el proceso de unidad ofertable}
     * @param:consulta
     */
  
    @Override
    public ResultClassEntity listarTituloHabilitantePersona(TituloHabilitantePersonaInput obj) {
        ResultClassEntity result = new ResultClassEntity();
        try {

            StoredProcedureQuery processStored = em.createStoredProcedureQuery("TituloHabilitante.pa_TituloHabilitantePersona_Listar");
            processStored.registerStoredProcedureParameter("idPlanManejo", Integer.class, ParameterMode.IN);

            SpUtil.enableNullParams(processStored);
            processStored.setParameter("idPlanManejo", obj.getIdPlanManejo());
        
            processStored.execute();
            List<Object[]> spResult =processStored.getResultList();

            List<TituloHabilitantePersona> listaPlanManejoTH =new ArrayList<>();
    
            if (spResult!= null && !spResult.isEmpty()){
                for (Object[] row : spResult) {
                    TituloHabilitantePersona planManejoTHDto = new TituloHabilitantePersona();
                    planManejoTHDto.setIdPlanManejo((Integer) row[0]);
                    planManejoTHDto.setTipoPersona((String) row[1]);
                    planManejoTHDto.setDescTipoPersona((String) row[2]);
                    planManejoTHDto.setTipoDocumento((String) row[3]);
                    planManejoTHDto.setDescTipoDocumento((String) row[4]);
                    planManejoTHDto.setNumeroDocumento((String) row[5]);
                    planManejoTHDto.setRazonSocial((String) row[6]);
                    planManejoTHDto.setDomicilioLegal((String) row[7]);
                    planManejoTHDto.setEmail((String) row[8]);
                    planManejoTHDto.setDepartamento((String) row[9]);
                    planManejoTHDto.setProvincia((String) row[10]);
                    planManejoTHDto.setDistrito((String) row[11]);
                    planManejoTHDto.setCodigo((String) row[12]);
                    planManejoTHDto.setNombres((String) row[13]);
                    planManejoTHDto.setApellidoPaterno((String) row[14]);
                    planManejoTHDto.setApellidoMaterno((String) row[15]);
                    planManejoTHDto.setTituloHabilitante((String) row[16]);
                    planManejoTHDto.setSuperficie((BigDecimal) row[17]);
                    planManejoTHDto.setIdDepartamento((Integer)row[18]);
                    planManejoTHDto.setTituloPropiedad((String)row[19]);
                    planManejoTHDto.setCodigoUbigeo((String)row[20]);

                    listaPlanManejoTH.add(planManejoTHDto);

            }
        }

            result.setData(listaPlanManejoTH);
            result.setSuccess(true);
            result.setMessage("Se listo correctamente el Titulo Habilitante Persona.");
            return result;
        } catch (Exception e) {
            log.error("TituloHabilitantePersonaRepositoryImpl - listarTituloHabilitantePersona"+"Ocurrió un error :" + e.getMessage());
            result.setSuccess(false);
            result.setMessage("Ocurrió un error.");
           
            return result;
        }
        

    }

    @Override
    public ResultClassEntity listarPorTHID(Integer idth) {
        ResultClassEntity result = new ResultClassEntity();
        List<TituloHabilitanteEntity> list = new ArrayList<>();
        StoredProcedureQuery processStored = em.createStoredProcedureQuery("TituloHabilitante.pa_TituloHabilitantePersona_ListarByTHID ");
        processStored.registerStoredProcedureParameter("idTituloHabilitante", Integer.class, ParameterMode.IN);
        processStored.registerStoredProcedureParameter("estado", String.class, ParameterMode.IN);
        SpUtil.enableNullParams(processStored);
        processStored.setParameter("idTituloHabilitante", idth);
        processStored.setParameter("estado", "A");
        try {
            // Execute query
            processStored.execute();
            list = processStored.getResultList();

            List<TituloHabilitantePersonaDTO> lsTituloHabilitantePersonas = new ArrayList<>();
            List<Object[]> spResult = processStored.getResultList();
            if (spResult.size() >= 1){
                TituloHabilitantePersonaDTO th = null;
                for (Object[] row_: spResult){
                    th = new TituloHabilitantePersonaDTO();
                    th.setIdTitulohabilitantepersona(row_[0]==null?null:(Integer) row_[0]);
                    th.setIdTitulohabilitante(row_[1]==null?null:(Integer) row_[1]);
                    th.setTipoPersona(row_[2]==null?null:(String) row_[2]);
                    th.setTipoDocumento(row_[3]==null?null:(String) row_[3]);
                    th.setNumeroDocumento(row_[4]==null?null:(String) row_[4]);
                    th.setNombres(row_[5]==null?null:(String) row_[5]);
                    th.setApellidoPaterno(row_[6]==null?null:(String) row_[6]);
                    th.setApellidoMaterno(row_[7]==null?null:(String) row_[7]);
                    th.setRazonSocial(row_[8]==null?null:(String) row_[8]);
                    th.setTipoRelacion(row_[9]==null?null:(String) row_[9]);
                    th.setIdPersona(row_[10]==null?null:(Integer) row_[10]);
                    th.setDireccionNotificacion(row_[11]==null?null:(String) row_[11]);
                    th.setUbigeoNotificacion(row_[12]==null?null: (String) row_[12]);
                    th.setEmailNotificacion(row_[13]==null?null:(String) row_[13]);
                    th.setTelefono(row_[14]==null?null:(String) row_[14]);
                    th.setCodigoRegente(row_[15]==null?null:(String) row_[15]);
                    th.setCodigoTiporegente(row_[16]==null?null:(String) row_[16]);
                    th.setCodigoCategoriaregente(row_[17]==null?null:(String) row_[17]);
                    th.setEstado(row_[18]==null?null:(String) row_[18]);
                    th.setDireccion(row_[19]==null?null:(String) row_[19]);
                    lsTituloHabilitantePersonas.add(th);
                }
            }
            result.setData(lsTituloHabilitantePersonas);
            result.setSuccess(true);
            result.setMessage("Se lista la información TH correctamente.");
            return result;

        } finally {
            try {
                processStored.unwrap(ProcedureOutputs.class).release();
            } catch (Exception e) {
                log.error("TituloHabilitantepERSONARepositoryImpl - listarPorTHID"+"Ocurrió un error :" + e.getMessage());
            }
        }
    }

    @Override
    public ResultClassEntity insertar(TituloHabilitantePersonaDTO thp) {
        ResultClassEntity result = new ResultClassEntity();
        //TituloHabilitanteEntity th = new TituloHabilitanteEntity();
        try {
            StoredProcedureQuery sp = em.createStoredProcedureQuery("TituloHabilitante.pa_TituloHabilitantePersona_Registrar");
            sp.registerStoredProcedureParameter("NU_ID_TITULOHABILITANTE", Integer.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("TX_TIPO_PERSONA", String.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("TX_TIPO_DOCUMENTO", String.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("TX_NUMERO_DOCUMENTO", String.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("TX_NOMBRES", String.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("TX_APELLIDO_PATERNO", String.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("TX_APELLIDO_MATERNO", String.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("TX_RAZON_SOCIAL", String.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("TX_TIPO_RELACION", String.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("NU_ID_PERSONA", Integer.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("TX_DIRECCION_NOTIFICACION", String.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("TX_UBIGEO_NOTIFICACION", String.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("TX_EMAIL_NOTIFICACION", String.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("TX_TELEFONO", String.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("TX_CODIGO_REGENTE", String.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("TX_CODIGO_TIPOREGENTE", String.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("TX_CODIGO_CATEGORIAREGENTE", String.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("NU_ID_USUARIO_REGISTRO", Integer.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("NU_ID_PERSONA_REPRESENTANTE", Integer.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("NU_ID_PERSONA_SEGURIDAD", Integer.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("TX_DIRECCION", String.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("idTituloHabilitantePersona", Integer.class, ParameterMode.INOUT);
            sp.registerStoredProcedureParameter("idPersona", Integer.class, ParameterMode.INOUT);
            sp.registerStoredProcedureParameter("departamento", String.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("provincia", String.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("distrito", String.class, ParameterMode.IN);
            SpUtil.enableNullParams(sp);
            sp.setParameter("NU_ID_TITULOHABILITANTE", thp.getIdTitulohabilitante());
            sp.setParameter("TX_TIPO_PERSONA", thp.getTipoPersona());
            sp.setParameter("TX_TIPO_DOCUMENTO", thp.getTipoDocumento());
            sp.setParameter("TX_NUMERO_DOCUMENTO", thp.getNumeroDocumento());
            sp.setParameter("TX_NOMBRES", thp.getNombres());
            sp.setParameter("TX_APELLIDO_PATERNO", thp.getApellidoPaterno());
            sp.setParameter("TX_APELLIDO_MATERNO", thp.getApellidoMaterno());
            sp.setParameter("TX_RAZON_SOCIAL", thp.getRazonSocial());
            sp.setParameter("TX_TIPO_RELACION", thp.getTipoRelacion());
            sp.setParameter("NU_ID_PERSONA", thp.getIdPersona());
            sp.setParameter("TX_DIRECCION_NOTIFICACION", thp.getDireccionNotificacion());
            sp.setParameter("TX_UBIGEO_NOTIFICACION", thp.getUbigeoNotificacion());
            sp.setParameter("TX_EMAIL_NOTIFICACION", thp.getEmailNotificacion());
            sp.setParameter("TX_TELEFONO", thp.getTelefono());
            sp.setParameter("TX_CODIGO_REGENTE", thp.getCodigoRegente());
            sp.setParameter("TX_CODIGO_TIPOREGENTE", thp.getCodigoTiporegente());
            sp.setParameter("TX_CODIGO_CATEGORIAREGENTE", thp.getCodigoCategoriaregente());
            sp.setParameter("NU_ID_USUARIO_REGISTRO", thp.getIdUsuarioRegistro());
            sp.setParameter("NU_ID_PERSONA_REPRESENTANTE", thp.getIdPersonaRepresentante());
            sp.setParameter("NU_ID_PERSONA_SEGURIDAD", thp.getIdPersonaSeguridad());
            sp.setParameter("TX_DIRECCION", thp.getDireccion());
            sp.setParameter("departamento", thp.getDepartamento());
            sp.setParameter("provincia", thp.getProvincia());
            sp.setParameter("distrito", thp.getDistrito());

            sp.execute();
            Integer idTituloHabilitantePersona = (Integer) sp.getOutputParameterValue("idTituloHabilitantePersona");
            Integer idPersona = (Integer) sp.getOutputParameterValue("idPersona");

            thp.setIdTitulohabilitantepersona(idTituloHabilitantePersona);
            thp.setIdPersona(idPersona);
            result.setCodigo(idTituloHabilitantePersona);
            result.setSuccess(true);
            result.setData(thp);
            result.setMessage("Se registró el titulo habilitante correctamente.");
            return result;
        } catch (Exception e) {
            log.error("TituloHabilitantepERSONARepositoryImpl - insertar"+"Ocurrió un error :" + e.getMessage());
            result.setSuccess(false);
            result.setMessage(e.getMessage());
            return result;
        }
    }

    @Override
    public ResultClassEntity actualizar(TituloHabilitantePersonaDTO thp) {
        ResultClassEntity result = new ResultClassEntity();
        //TituloHabilitanteEntity th = new TituloHabilitanteEntity();
        try {
            StoredProcedureQuery sp = em.createStoredProcedureQuery("TituloHabilitante.pa_TituloHabilitantePersona_Actualizar");
            sp.registerStoredProcedureParameter("NU_ID_TITULOHABILITANTEPERSONA", Integer.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("NU_ID_TITULOHABILITANTE", Integer.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("TX_TIPO_PERSONA", String.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("TX_TIPO_DOCUMENTO", String.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("TX_NUMERO_DOCUMENTO", String.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("TX_NOMBRES", String.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("TX_APELLIDO_PATERNO", String.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("TX_APELLIDO_MATERNO", String.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("TX_RAZON_SOCIAL", String.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("TX_TIPO_RELACION", String.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("NU_ID_PERSONA", Integer.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("TX_DIRECCION_NOTIFICACION", String.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("TX_UBIGEO_NOTIFICACION", String.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("TX_EMAIL_NOTIFICACION", String.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("TX_TELEFONO", String.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("TX_CODIGO_REGENTE", String.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("TX_CODIGO_TIPOREGENTE", String.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("TX_CODIGO_CATEGORIAREGENTE", String.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("NU_ID_USUARIO_MODIFICACION", Integer.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("NU_ID_PERSONA_REPRESENTANTE", Integer.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("NU_ID_PERSONA_SEGURIDAD", Integer.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("TX_DIRECCION", String.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("departamento", String.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("provincia", String.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("distrito", String.class, ParameterMode.IN);

            SpUtil.enableNullParams(sp);
            sp.setParameter("NU_ID_TITULOHABILITANTEPERSONA", thp.getIdTitulohabilitantepersona());
            sp.setParameter("NU_ID_TITULOHABILITANTE", thp.getIdTitulohabilitante());
            sp.setParameter("TX_TIPO_PERSONA", thp.getTipoPersona());
            sp.setParameter("TX_TIPO_DOCUMENTO", thp.getTipoDocumento());
            sp.setParameter("TX_NUMERO_DOCUMENTO", thp.getNumeroDocumento());
            sp.setParameter("TX_NOMBRES", thp.getNombres());
            sp.setParameter("TX_APELLIDO_PATERNO", thp.getApellidoPaterno());
            sp.setParameter("TX_APELLIDO_MATERNO", thp.getApellidoMaterno());
            sp.setParameter("TX_RAZON_SOCIAL", thp.getRazonSocial());
            sp.setParameter("TX_TIPO_RELACION", thp.getTipoRelacion());
            sp.setParameter("NU_ID_PERSONA", thp.getIdPersona());
            sp.setParameter("TX_DIRECCION_NOTIFICACION", thp.getDireccionNotificacion());
            sp.setParameter("TX_UBIGEO_NOTIFICACION", thp.getUbigeoNotificacion());
            sp.setParameter("TX_EMAIL_NOTIFICACION", thp.getEmailNotificacion());
            sp.setParameter("TX_TELEFONO", thp.getTelefono());
            sp.setParameter("TX_CODIGO_REGENTE", thp.getCodigoRegente());
            sp.setParameter("TX_CODIGO_TIPOREGENTE", thp.getCodigoTiporegente());
            sp.setParameter("TX_CODIGO_CATEGORIAREGENTE", thp.getCodigoCategoriaregente());
            sp.setParameter("NU_ID_USUARIO_MODIFICACION", thp.getIdUsuarioModificacion());
            sp.setParameter("NU_ID_PERSONA_REPRESENTANTE", thp.getIdPersonaRepresentante());
            sp.setParameter("NU_ID_PERSONA_SEGURIDAD", thp.getIdPersonaSeguridad());
            sp.setParameter("TX_DIRECCION", thp.getDireccion());
            sp.setParameter("departamento", thp.getDepartamento());
            sp.setParameter("provincia", thp.getProvincia());
            sp.setParameter("distrito", thp.getDistrito());

            sp.execute();
            result.setSuccess(true);
            result.setData(thp);
            result.setMessage("Se actualizó la evaluación de la solicitud de plantación forestal correctamente.");
            return result;
        } catch (Exception e) {
            log.error("TituloHabilitantepERSONARepositoryImpl - actualizar"+"Ocurrió un error :" + e.getMessage());
            result.setSuccess(false);
            result.setMessage(e.getMessage());
            return result;
        }
    }

}
