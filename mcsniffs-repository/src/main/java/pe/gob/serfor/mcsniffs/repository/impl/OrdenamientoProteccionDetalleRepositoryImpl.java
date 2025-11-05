package pe.gob.serfor.mcsniffs.repository.impl;

import java.math.BigDecimal;
import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.Types;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;

import javax.annotation.PostConstruct;
import javax.persistence.*;
import javax.sql.DataSource;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.hibernate.query.procedure.internal.ProcedureParameterImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.support.JdbcDaoSupport;
import org.springframework.stereotype.Repository;

import pe.gob.serfor.mcsniffs.entity.*;
import pe.gob.serfor.mcsniffs.entity.Dto.N313_HU03.InfBasicaAereaDetalleDto;
import pe.gob.serfor.mcsniffs.entity.Dto.N313_HU04.OrdenamientoInternoDetalleDto;
import pe.gob.serfor.mcsniffs.entity.OrdenamientoProteccionUMF.OrdenProteccionCategoriaUMFEntity;
import pe.gob.serfor.mcsniffs.entity.OrdenamientoProteccionUMF.OrdenProteccionDivAdmUMFEntity;
import pe.gob.serfor.mcsniffs.entity.OrdenamientoProteccionUMF.OrdenProyecionVigilanciaUMFEntity;
import pe.gob.serfor.mcsniffs.repository.OrdenamientoProteccionDetalleRepository;
import pe.gob.serfor.mcsniffs.repository.OrdenamientoProteccionRepository;
import pe.gob.serfor.mcsniffs.repository.util.SpUtil;

/**
 * @autor: Harry Coa [18-07-2021]
 * @modificado:
 * @descripción: {Repositorio registrar y obtener un Ordenamiento Proteccion}
 *
 */

@Repository
public class OrdenamientoProteccionDetalleRepositoryImpl extends JdbcDaoSupport implements OrdenamientoProteccionDetalleRepository {

    @Autowired
    @Qualifier("dataSourceBDMCSNIFFS")
    DataSource dataSource;

    private static final Logger log = LogManager
            .getLogger(pe.gob.serfor.mcsniffs.repository.impl.OrdenamientoProteccionRepositoryImpl.class);

    @PersistenceContext
    private EntityManager entityManager;

    @PostConstruct
    private void initialize() {
        setDataSource(dataSource);
    }

    @Override
    public ResultClassEntity GuardarOrdenamientoProteccionDetalle(OrdenamientoProteccionDetalleEntity request) {
        ResultClassEntity result = new ResultClassEntity();
        List<OrdenamientoProteccionEntity> list_ = new ArrayList<>();
        try {
            
                StoredProcedureQuery processStored_ = entityManager.createStoredProcedureQuery("PlanManejo.pa_OrdenamientoProteccionDetalle_Registrar");

                processStored_.registerStoredProcedureParameter("idOrdenamientoProteccionDet", Integer.class,ParameterMode.INOUT);
                processStored_.registerStoredProcedureParameter("codigoTipoOrdenamientoDet", String.class,ParameterMode.IN);
                processStored_.registerStoredProcedureParameter("categoria", String.class,ParameterMode.IN);
                processStored_.registerStoredProcedureParameter("actividad", String.class,ParameterMode.IN);
                processStored_.registerStoredProcedureParameter("meta", String.class, ParameterMode.IN);
                processStored_.registerStoredProcedureParameter("areaHA", BigDecimal.class, ParameterMode.IN);
                processStored_.registerStoredProcedureParameter("areaHaPorcentaje", BigDecimal.class, ParameterMode.IN);
                processStored_.registerStoredProcedureParameter("descripcion", String.class, ParameterMode.IN);
                processStored_.registerStoredProcedureParameter("observacion", String.class, ParameterMode.IN);
                processStored_.registerStoredProcedureParameter("verticeBloque", String.class, ParameterMode.IN);
                processStored_.registerStoredProcedureParameter("coordenadaEste", BigDecimal.class, ParameterMode.IN);
                processStored_.registerStoredProcedureParameter("coordenadaNorte", BigDecimal.class, ParameterMode.IN);
                processStored_.registerStoredProcedureParameter("zonaUTM", String.class, ParameterMode.IN);
                processStored_.registerStoredProcedureParameter("observacionDetalle", String.class, ParameterMode.IN);
                processStored_.registerStoredProcedureParameter("idOrdenamientoProteccion", Integer.class, ParameterMode.IN);
                processStored_.registerStoredProcedureParameter("idUsuarioRegistro", Integer.class, ParameterMode.IN);
                processStored_.registerStoredProcedureParameter("usoPotencial", String.class, ParameterMode.IN);
                processStored_.registerStoredProcedureParameter("actividadesRealizar", String.class, ParameterMode.IN);
                processStored_.registerStoredProcedureParameter("accion", Boolean.class, ParameterMode.IN);
                processStored_.registerStoredProcedureParameter("tipoBosque", String.class, ParameterMode.IN);
                processStored_.registerStoredProcedureParameter("bloqueQuinquenal", String.class, ParameterMode.IN);
                processStored_.registerStoredProcedureParameter("parcelaCorta", String.class, ParameterMode.IN);
                processStored_.registerStoredProcedureParameter("idArchivo", Integer.class, ParameterMode.IN);
                processStored_.registerStoredProcedureParameter("actRealizar", String.class, ParameterMode.IN);
                processStored_.registerStoredProcedureParameter("periodoAprovechamiento", String.class, ParameterMode.IN);
                SpUtil.enableNullParams(processStored_);

                processStored_.setParameter("idOrdenamientoProteccionDet", request.getIdOrdenamientoProteccionDet());
                processStored_.setParameter("codigoTipoOrdenamientoDet", request.getCodigoTipoOrdenamientoDet());
                processStored_.setParameter("categoria", request.getCategoria());
                processStored_.setParameter("actividad", request.getActividad());
                processStored_.setParameter("meta", request.getMeta());
                processStored_.setParameter("areaHA", request.getAreaHA());
                processStored_.setParameter("areaHaPorcentaje", request.getAreaHAPorcentaje());
                processStored_.setParameter("descripcion",request.getDescripcion() );
                processStored_.setParameter("observacion", request.getObservacion());
                processStored_.setParameter("verticeBloque", request.getVerticeBloque() );
                processStored_.setParameter("coordenadaEste", request.getCoordenadaEste());
                processStored_.setParameter("coordenadaNorte", request.getCoordenadaNorte());
                processStored_.setParameter("zonaUTM",request.getZonaUTM());
                processStored_.setParameter("observacionDetalle",request.getObservacionDetalle());
                processStored_.setParameter("idOrdenamientoProteccion",request.getIdOrdenamientoProtecccion());
                processStored_.setParameter("idUsuarioRegistro", request.getIdUsuarioRegistro());  
                processStored_.setParameter("usoPotencial", request.getUsoPotencial());  
                processStored_.setParameter("actividadesRealizar", request.getActividadesRealizar()); 
                processStored_.setParameter("accion", request.getAccion()); 
                processStored_.setParameter("tipoBosque", request.getTipoBosque()); 
                processStored_.setParameter("bloqueQuinquenal", request.getBloqueQuinquenal()); 
                processStored_.setParameter("parcelaCorta", request.getParcelaCorta()); 
                processStored_.setParameter("idArchivo", request.getIdArchivo()); 
                processStored_.setParameter("actRealizar", request.getActRealizar()); 
                processStored_.setParameter("periodoAprovechamiento", request.getPeriodoAprovechamiento()); 

                processStored_.execute();

                Integer id = (Integer) processStored_.getOutputParameterValue("idOrdenamientoProteccionDet");
                request.setIdOrdenamientoProteccionDet(id);

        result.setSuccess(true);
        result.setMessage("Se registró el detalle ordenamiento protección correctamente.");
        return  result;

        } catch (Exception e) {
        log.error("OrdenamientoProteccionRepositoryImpl - registrarOrdenamientoProteccion"+"Ocurrió un error :" + e.getMessage());
        result.setSuccess(false);
        result.setMessage("Ocurrió un error.");
        return  result;
        }
    }
}