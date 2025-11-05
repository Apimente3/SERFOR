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

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.hibernate.procedure.ProcedureOutputs;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.support.JdbcDaoSupport;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import pe.gob.serfor.mcsniffs.entity.Dto.Persona.PersonaDTO;
import pe.gob.serfor.mcsniffs.entity.Dto.TituloHabilitante.TituloHabilitanteDTO;
import pe.gob.serfor.mcsniffs.entity.PersonaEntity;
import pe.gob.serfor.mcsniffs.entity.ResultClassEntity;
import pe.gob.serfor.mcsniffs.entity.TituloHabilitanteEntity;
import pe.gob.serfor.mcsniffs.repository.PersonaRepository;
import pe.gob.serfor.mcsniffs.repository.util.SpUtil;

@Repository("repositoryPersona")
public class PersonaRepositoryImpl extends JdbcDaoSupport implements PersonaRepository {
    @Autowired
    @Qualifier("dataSourceBDMCSNIFFS")
    DataSource dataSource;

    private static final Logger log = LogManager.getLogger(PersonaRepositoryImpl.class);
    @PersistenceContext
    private EntityManager entityManager;

    @PostConstruct
    private void initialize() {
        setDataSource(dataSource);
    }
    
    
    /**
     * @autor: JaquelineDB [06-07-2021]
     * @modificado: Abner Valdez [06-12-2021]
     * @descripción: {Registrar la oposicion hacia una postulacion}
     * @param:OposicionEntity
     */
    @Override
    public Integer registrarPersona(PersonaEntity item) throws Exception {
        try {
            StoredProcedureQuery processStored = entityManager
                    .createStoredProcedureQuery("dbo.pa_Persona_Registrar");
            processStored.registerStoredProcedureParameter("Nombres", String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("ApellidoMaterno", String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("ApellidoPaterno", String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("RazonSocialEmpresa", String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("Telefono", String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("tipoDocumento", String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("NumeroDocumento", String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("tipoPersona", String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("tipoActor", String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("idDistrito", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("Direccion", String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("tipoCNCC", String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("Correo", String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("esRepresentanteLegal", String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("personaQueRepresenta", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("IdUsuarioRegistro", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("IdSolicitudAcceso", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("IdPersona", Integer.class, ParameterMode.OUT);
            SpUtil.enableNullParams(processStored);
            processStored.setParameter("Nombres",item.getNombres());
            processStored.setParameter("ApellidoMaterno", item.getApellidoMaterno());
            processStored.setParameter("ApellidoPaterno", item.getApellidoPaterno());
            processStored.setParameter("RazonSocialEmpresa", item.getRazonSocialEmpresa());
            processStored.setParameter("Telefono", item.getTelefono());
            processStored.setParameter("tipoDocumento", item.getTipo_documento());
            processStored.setParameter("NumeroDocumento", item.getNumeroDocumento());
            processStored.setParameter("tipoPersona", item.getTipoPersona());
            processStored.setParameter("tipoActor", item.getTipoActor());
            processStored.setParameter("idDistrito", item.getIdDistrito());
            processStored.setParameter("Direccion", item.getDireccion());
            processStored.setParameter("tipoCNCC", item.getTipoCNCC());
            processStored.setParameter("Correo", item.getCorreo());
            processStored.setParameter("esRepresentanteLegal", item.getEs_repr_legal());
            processStored.setParameter("personaQueRepresenta", item.getPersonaQueRepresenta());
            processStored.setParameter("IdUsuarioRegistro", item.getIdUsuario());
            processStored.setParameter("IdSolicitudAcceso", item.getIdSolicitudAcceso());
            processStored.execute();
            Integer idOposicion = (Integer) processStored.getOutputParameterValue("IdPersona");
            return idOposicion;
        } catch (Exception e) {
            log.error("PersonaRepositoryImpl - registrarPersona"+"Ocurrió un error :" + e.getMessage());
            return 0;
        }
    }

    @Override
    public PersonaEntity ObtnerPersonaPorNumDocumento(String numDocumento) throws Exception {
        PersonaEntity persona = new PersonaEntity();
        try {
            StoredProcedureQuery processStored = entityManager.createStoredProcedureQuery("dbo.pa_Persona_ObtenerPorNumDocumento");
            processStored.registerStoredProcedureParameter("numDocumento", String.class, ParameterMode.IN);

            processStored.setParameter("numDocumento", numDocumento);
            processStored.execute();

            List<Object[]> spResult = processStored.getResultList();
            if(spResult!=null){
                if (spResult.size() >= 1){
                    for (Object[] row : spResult) {
                        persona.setIdPersona((Integer) row[0]);
                        persona.setNombres((String) row[1]);
                        persona.setRazonSocialEmpresa((String) row[2]);
                        persona.setTipo_documento((String) row[3]);
                        persona.setNumeroDocumento((String) row[4]);
                    }
                }
            }
            return persona;
        } catch (Exception e) {
            log.error("PersonaRepositoryImpl - obtnerPersonaPorNumDocumento"+"Ocurrió un error :" + e.getMessage());
            throw e;
        }
    }

    @Override
    public ResultClassEntity obtenerPorDocumento(String tipoDocumento, String numeroDocumento) {
        ResultClassEntity result = new ResultClassEntity();
        StoredProcedureQuery processStored = entityManager.createStoredProcedureQuery("General.pa_Persona_ListarByDocumento");
        processStored.registerStoredProcedureParameter("codigoDocumento", String.class, ParameterMode.IN);
        processStored.registerStoredProcedureParameter("numeroDocumento", String.class, ParameterMode.IN);
        SpUtil.enableNullParams(processStored);
        processStored.setParameter("codigoDocumento", tipoDocumento);
        processStored.setParameter("numeroDocumento", numeroDocumento);
        try {
            // Execute query
            processStored.execute();
            PersonaDTO persona = new PersonaDTO();
            List<Object[]> spResult = processStored.getResultList();
            if (spResult.size() == 1){
                PersonaDTO p = null;
                for (Object[] row_: spResult){
                    p = new PersonaDTO();
                    p.setIdPersona(row_[0]==null?null:(Integer) row_[0]);
                    p.setNombres(row_[1]==null?null:(String) row_[1]);
                    p.setApellidoMaterno(row_[2]==null?null:(String) row_[2]);
                    p.setApellidoPaterno(row_[3]==null?null:(String) row_[3]);
                    p.setCodigoTipopersona(row_[4]==null?null:(String) row_[4]);
                    p.setCodigoTipoDocumento(row_[5]==null?null:(String) row_[5]);
                    p.setNumeroDocumento(row_[6]==null?null:(String) row_[6]);
                    p.setUbigeoPersona(row_[7]==null?null:(String) row_[7]);
                    p.setDireccion(row_[8]==null?null:(String) row_[8]);
                    p.setTelefono(row_[9]==null?null:(String) row_[9]);
                    p.setEmail(row_[10]==null?null:(String) row_[10]);
                    p.setIdPersonaRepresentantelegal(row_[11]==null?null:(Integer) row_[11]);
                    p.setRazonSocial(row_[12]==null?null:(String) row_[12]);
                    p.setIdPersonaSeguridad(row_[13]==null?null: (Integer) row_[13]);
                    p.setEstado(row_[14]==null?null:(String) row_[14]);

                    persona = p;
                }
            }
            result.setData(persona);
            result.setSuccess(true);
            result.setMessage("Se muestra dos de la persina satisfactoriamente.");
            return result;

        } finally {
            try {
                processStored.unwrap(ProcedureOutputs.class).release();
            } catch (Exception e) {
            }
        }
    }

    @Override
    public ResultClassEntity obtenerPorId(Integer id) {
        ResultClassEntity result = new ResultClassEntity();
        StoredProcedureQuery processStored = entityManager.createStoredProcedureQuery("General.pa_Persona_ObtenerById");
        processStored.registerStoredProcedureParameter("id", Integer.class, ParameterMode.IN);
        SpUtil.enableNullParams(processStored);
        processStored.setParameter("id", id);
        try {
            // Execute query
            processStored.execute();
            PersonaDTO persona = new PersonaDTO();
            List<Object[]> spResult = processStored.getResultList();
            if (spResult.size() == 1){
                PersonaDTO p = null;
                for (Object[] row_: spResult){
                    p = new PersonaDTO();
                    p.setIdPersona(row_[0]==null?null:(Integer) row_[0]);
                    p.setNombres(row_[1]==null?null:(String) row_[1]);
                    p.setApellidoMaterno(row_[2]==null?null:(String) row_[2]);
                    p.setApellidoPaterno(row_[3]==null?null:(String) row_[3]);
                    p.setCodigoTipopersona(row_[4]==null?null:(String) row_[4]);
                    p.setCodigoTipoDocumento(row_[5]==null?null:(String) row_[5]);
                    p.setNumeroDocumento(row_[6]==null?null:(String) row_[6]);
                    p.setUbigeoPersona(row_[7]==null?null:(String) row_[7]);
                    p.setDireccion(row_[8]==null?null:(String) row_[8]);
                    p.setTelefono(row_[9]==null?null:(String) row_[9]);
                    p.setEmail(row_[10]==null?null:(String) row_[10]);
                    p.setIdPersonaRepresentantelegal(row_[11]==null?null:(Integer) row_[11]);
                    p.setRazonSocial(row_[12]==null?null:(String) row_[12]);
                    p.setIdPersonaSeguridad(row_[13]==null?null: (Integer) row_[13]);
                    p.setEstado(row_[14]==null?null:(String) row_[14]);

                    persona = p;
                }
            }
            result.setData(persona);
            result.setSuccess(true);
            result.setMessage("Se muestra dos de la persina satisfactoriamente.");
            return result;

        } finally {
            try {
                processStored.unwrap(ProcedureOutputs.class).release();
            } catch (Exception e) {
            }
        }
    }

    @Override
    public ResultClassEntity insertar(PersonaDTO personaDTO) {
        ResultClassEntity result = new ResultClassEntity();
        //TituloHabilitanteEntity th = new TituloHabilitanteEntity();
        try {
            StoredProcedureQuery sp = entityManager.createStoredProcedureQuery("General.pa_Persona_Registrar");

            sp.registerStoredProcedureParameter("TX_NOMBRES", String.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("TX_APELLIDO_MATERNO", String.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("TX_APELLIDO_PATERNO", String.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("TX_CODIGO_TIPOPERSONA", String.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("TX_CODIGO_TIPO_DOCUMENTO", String.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("TX_NUMERO_DOCUMENTO", String.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("TX_UBIGEO_PERSONA", String.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("TX_DIRECCION", String.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("TX_TELEFONO", String.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("TX_EMAIL", String.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("NU_ID_PERSONA_REPRESENTANTELEGAL", Integer.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("TX_RAZON_SOCIAL", String.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("NU_ID_PERSONA_SEGURIDAD", Integer.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("NU_ID_USUARIO_REGISTRO", Integer.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("idPersona", Integer.class, ParameterMode.INOUT);
            SpUtil.enableNullParams(sp);
            sp.setParameter("TX_NOMBRES", personaDTO.getNombres());
            sp.setParameter("TX_APELLIDO_MATERNO", personaDTO.getApellidoMaterno());
            sp.setParameter("TX_APELLIDO_PATERNO", personaDTO.getApellidoPaterno());
            sp.setParameter("TX_CODIGO_TIPOPERSONA", personaDTO.getCodigoTipopersona());
            sp.setParameter("TX_CODIGO_TIPO_DOCUMENTO", personaDTO.getCodigoTipoDocumento());
            sp.setParameter("TX_NUMERO_DOCUMENTO", personaDTO.getNumeroDocumento());
            sp.setParameter("TX_UBIGEO_PERSONA", personaDTO.getUbigeoPersona());
            sp.setParameter("TX_DIRECCION", personaDTO.getDireccion());
            sp.setParameter("TX_TELEFONO", personaDTO.getTelefono());
            sp.setParameter("TX_EMAIL", personaDTO.getEmail());
            sp.setParameter("NU_ID_PERSONA_REPRESENTANTELEGAL", personaDTO.getIdPersonaRepresentantelegal());
            sp.setParameter("TX_RAZON_SOCIAL", personaDTO.getRazonSocial());
            sp.setParameter("NU_ID_PERSONA_SEGURIDAD", personaDTO.getIdPersonaSeguridad());
            sp.setParameter("NU_ID_USUARIO_REGISTRO", personaDTO.getUsuarioRegistro());

            sp.execute();
            Integer idPersona = (Integer) sp.getOutputParameterValue("idPersona");
            personaDTO.setIdPersona(idPersona);
            result.setCodigo(idPersona);
            result.setSuccess(true);
            result.setData(personaDTO);
            result.setMessage("Se registró la persona correctamente.");
            return result;
        } catch (Exception e) {
            log.error("TituloHabilitantePersonaRepositoryImpl - registrarPersona"+"Ocurrió un error :" + e.getMessage());
            result.setSuccess(false);
            result.setMessage(e.getMessage());
            return result;
        }
    }
}
