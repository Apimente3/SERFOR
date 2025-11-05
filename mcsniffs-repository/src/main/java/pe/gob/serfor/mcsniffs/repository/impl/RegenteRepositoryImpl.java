package pe.gob.serfor.mcsniffs.repository.impl;

import javax.annotation.PostConstruct;
import javax.persistence.*;
import javax.sql.DataSource;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.support.JdbcDaoSupport;
import org.springframework.stereotype.Repository;

import pe.gob.serfor.mcsniffs.entity.RegenteEntity;
import pe.gob.serfor.mcsniffs.repository.PlanManejoRepository;
import pe.gob.serfor.mcsniffs.repository.RegenteRepository;
import pe.gob.serfor.mcsniffs.repository.util.SpUtil;

/**
 * @autor: Harry Coa [31-07-2021]
 * @modificado:
 * @descripción: {Repositorio Regente}
 *
 */

@Repository
public class RegenteRepositoryImpl  extends JdbcDaoSupport implements RegenteRepository {

    @Autowired
    @Qualifier("dataSourceBDMCSNIFFS")
    DataSource dataSource;

    private static final Logger log = LogManager.getLogger(pe.gob.serfor.mcsniffs.repository.impl.RegenteRepositoryImpl.class);

    @PersistenceContext
    private EntityManager entityManager;

    @PostConstruct
    private void initialize(){
        setDataSource(dataSource);
    }

    @Autowired
    private PlanManejoRepository planManejoRepository;

     /**
     * @autor: Abner Valdez H. [13-12-2023]
     * @modificado:
     * @descripción: {Actualizar Regente del Título Habilitante}
     * @param:RegenteEntity
     */
    @Override
    public Boolean actualizarRegentePersona(RegenteEntity param) throws Exception {
        try{
            StoredProcedureQuery processStored = entityManager.createStoredProcedureQuery("TituloHabilitante.pa_Titulohabilitantepersona_Actualizar");
            processStored.registerStoredProcedureParameter("nombres", String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("apellidoPaterno", String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("numeroDocumento", String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("direccion", String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("numeroInscripcion", String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("idSolicitudPermiso", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("idUsuario", Integer.class, ParameterMode.IN);
            SpUtil.enableNullParams(processStored);
            processStored.setParameter("nombres", param.getNombres());
            processStored.setParameter("apellidoPaterno", param.getApellidos());
            processStored.setParameter("numeroDocumento", param.getNumeroDocumento());
            processStored.setParameter("direccion", param.getDomicilioLegal());
            processStored.setParameter("numeroInscripcion", param.getNumeroLicencia());
            processStored.setParameter("idSolicitudPermiso", param.getIdSolicitudPermiso());
            processStored.setParameter("idUsuario", param.getIdUsuario());
            processStored.execute(); 
            return true;
        }
        catch (Exception e){
            log.error("RegenteRepositoryImpl - actualizarRegentePersona"+"Ocurrió un error :" + e.getMessage());
            return  false;
        }
    }
}
