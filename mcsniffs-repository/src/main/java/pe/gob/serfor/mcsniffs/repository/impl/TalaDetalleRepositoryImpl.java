package pe.gob.serfor.mcsniffs.repository.impl;

import javax.annotation.PostConstruct;
import javax.persistence.EntityManager;
import javax.persistence.ParameterMode;
import javax.persistence.PersistenceContext;
import javax.persistence.StoredProcedureQuery;
import javax.sql.DataSource;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.support.JdbcDaoSupport;
import org.springframework.stereotype.Repository;

import pe.gob.serfor.mcsniffs.entity.ResultClassEntity;
import pe.gob.serfor.mcsniffs.entity.TalaDetalleEntity;
import pe.gob.serfor.mcsniffs.repository.TalaDetalleRepository;
import pe.gob.serfor.mcsniffs.repository.util.SpUtil;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Repository
public class TalaDetalleRepositoryImpl extends JdbcDaoSupport implements TalaDetalleRepository{

    @Autowired
    @Qualifier("dataSourceBDMCSNIFFS")
    DataSource dataSource;

    @PersistenceContext
    private EntityManager entityManager;

    @PostConstruct
    private void initialize() {
        setDataSource(dataSource);
    }

    private static final Logger log = LogManager.getLogger(TalaDetalleRepositoryImpl.class);

    @Override
    public ResultClassEntity listarTalaDetalle(TalaDetalleEntity obj){
        ResultClassEntity result = new ResultClassEntity();
        List<TalaDetalleEntity> lista = new ArrayList<>();

        try {
            StoredProcedureQuery processStored = entityManager
                    .createStoredProcedureQuery("Aprovechamiento.pa_TalaDetalle_ListarFiltro");

            processStored.registerStoredProcedureParameter("idTalaDetalle", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("idTala", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("idListaTroza", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("idSincronizacion", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("estadoTalaDetalle", String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("pageNum", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("pageSize", Integer.class, ParameterMode.IN);

            SpUtil.enableNullParams(processStored);
            processStored.setParameter("idTalaDetalle", obj.getIdTalaDetalle());
            processStored.setParameter("idTala", obj.getIdTala());
            processStored.setParameter("idListaTroza", obj.getIdListaTroza());
            processStored.setParameter("idSincronizacion", obj.getIdSincronizacion());
            processStored.setParameter("estadoTalaDetalle", obj.getEstadoTalaDetalle());
            processStored.setParameter("pageNum", obj.getPageNum());
            processStored.setParameter("pageSize", obj.getPageSize());

            processStored.execute();

            List<Object[]> spResult = processStored.getResultList();
            if (spResult != null && !spResult.isEmpty()) {
                TalaDetalleEntity  c = null;
                for (Object[] row : spResult) {
                    c = new TalaDetalleEntity();
                    c.setIdTalaDetalle(((Integer) row[0]));
                    c.setIdTalaDetalleDesktop((Integer) row[1]);
                    c.setIdTalaDetalleCab((Integer) row[2]);
                    c.setTipoTalaDetalle((String) row[3]);
                    c.setIdTala((Integer) row[4]);
                    c.setDiametroMa(((BigDecimal) row[5] == null ? 0 : (BigDecimal) row[5]).doubleValue());
                    c.setDiametroMe(((BigDecimal) row[6] == null ? 0 : (BigDecimal) row[6]).doubleValue());
                    c.setLongitud(((BigDecimal) row[7] == null ? 0 : (BigDecimal) row[7]).doubleValue());
                    c.setVolumen(((BigDecimal) row[8] == null ? 0 : (BigDecimal) row[8]).doubleValue());
                    c.setObservaciones((String) row[9]);
                    c.setNivelTrozado((Integer) row[10]);
                    c.setIdOrdenProduccion((Integer) row[11]);
                    c.setEstadoTalaDetalle((String) row[12]);
                    c.setIdSincronizacion((Integer) row[13]);
                    c.setIdTalaDesktop(((Integer) row[14]));
                    c.setFechaTala(row[15] == null ? null : (Date) row[15]);
                    c.setEstado(row[16] == null ? null : (String) row[16]);
                    lista.add(c);

                    result.setTotalRecord(row[17] == null ?null :(Integer) row[17]);
                }
            }
            result.setData(lista);
            result.setSuccess(true);
            result.setMessage("Se obtuvo la lista de tala detalle correctamente.");
            return result;
        }catch (Exception e) {
            log.error("TalaDetalleRepositoryImpl - listarTalaDetalle"+"Ocurrió un error :" + e.getMessage());
            result.setSuccess(false);
            result.setMessage("Ocurrió un error. No se pudo obtener la lista de tala detalle.");
            return result;
        }
    }
}
