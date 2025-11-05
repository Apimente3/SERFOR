package pe.gob.serfor.mcsniffs.repository.impl.aprovechamiento;


import javax.annotation.PostConstruct;
import javax.persistence.EntityManager;
import javax.persistence.ParameterMode;
import javax.persistence.PersistenceContext;
import javax.persistence.StoredProcedureQuery;
import javax.sql.DataSource;

import java.util.Date;
import java.util.List;
import java.util.ArrayList;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.support.JdbcDaoSupport;
import org.springframework.stereotype.Repository;

import pe.gob.serfor.mcsniffs.entity.Dto.Aprovechamiento.ReingresoEvalBandejaDto;
import pe.gob.serfor.mcsniffs.entity.Parametro.Page;
import pe.gob.serfor.mcsniffs.entity.Parametro.Pageable;
import pe.gob.serfor.mcsniffs.repository.LogAuditoriaRepository;
import pe.gob.serfor.mcsniffs.repository.aprovechamiento.ReingresoEvalRepository;
import pe.gob.serfor.mcsniffs.repository.impl.PlanManejoRepositoryImpl;
import pe.gob.serfor.mcsniffs.repository.util.SpUtil;

@Repository("reingresoEvalRepository")
public class ReingresoEvalRepositoryImpl extends JdbcDaoSupport implements ReingresoEvalRepository {
@Autowired
    @Qualifier("dataSourceBDMCSNIFFS")
    DataSource dataSource;

    @Autowired
    LogAuditoriaRepository logAuditoriaRepository;

    private static final Logger log = LogManager.getLogger(PlanManejoRepositoryImpl.class);

    @PersistenceContext
    private EntityManager em;

    @PostConstruct
    private void initialize() {
        setDataSource(dataSource);
    }

    @Override
    public Pageable<List<ReingresoEvalBandejaDto>> listarBandeja(String razonSocial,Integer idTipoPlan, Integer nroSolicitud,
    String codigoEstado, String ubigeos,String nroDocumento, Page p) throws Exception {

        try {

            StoredProcedureQuery sp = em.createStoredProcedureQuery("PlanManejo.pa_PlanManejo_ListarReingresoEvalPorFiltro");
            sp.registerStoredProcedureParameter("RazonSocial", String.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("IdTipoPlan", Integer.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("NroSolicitud", Integer.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("CodigoEstado", String.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("Ubigeos", String.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("NroDocumento", String.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("Offset", Long.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("PageSize", Long.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("SortField", String.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("SortType", String.class, ParameterMode.IN);

            SpUtil.enableNullParams(sp);
            sp.setParameter("RazonSocial", razonSocial);
            sp.setParameter("IdTipoPlan", idTipoPlan);
            sp.setParameter("NroSolicitud", nroSolicitud);
            sp.setParameter("CodigoEstado", codigoEstado);
            sp.setParameter("Ubigeos", ubigeos);
            sp.setParameter("NroDocumento", nroDocumento);
            sp.setParameter("Offset", p.getOffset());
            sp.setParameter("PageSize", p.getPageSize());
            sp.setParameter("SortField", p.getSortField());
            sp.setParameter("SortType", p.getSortType());
            sp.execute();
            return this.setBandeja(p, sp.getResultList());
        } catch (Exception e) {
            log.error("ReingresoEvalRepositoryImpl - listarBandeja" + "Ocurrió un error :" + e.getMessage());
            return this.setBandeja(p, null);
        }
    }
    private Pageable<List<ReingresoEvalBandejaDto>> setBandeja(Page page, List<Object[]> dataDb)
            throws Exception {
        Pageable<List<ReingresoEvalBandejaDto>> pageable = new Pageable<>(page);
        List<ReingresoEvalBandejaDto> items = new ArrayList<>();
        for (Object[] row : dataDb) {
            ReingresoEvalBandejaDto item = new ReingresoEvalBandejaDto();
            item.setNumeroDocumento(row[0] != null ? (String) row[0] : null);
            item.setRazonSocial(row[1] != null ? (String) row[1] : null);
            item.setIdTituloHabilitante(row[2] != null ? (Integer) row[2] : null);
            item.setDescripcionTituloHabilitante(row[3] != null ? (String) row[3] : null);
            item.setNumeroCorrelativo(row[4] != null ? (Integer) row[4] : null);
            item.setIdPlanManejo(row[5] != null ? (Integer) row[5] : null);
            item.setDescripcionPlanManejo(row[6] != null ? (String) row[6] : null);
            item.setIdPlanManejoPadre(row[7] != null ? (Integer) row[7] : null);
            item.setFechaRegistro(row[8] == null ? null : (Date) row[8]);
            item.setFechaRegistroMesadepartes(row[9] == null ? null : (Date) row[9]);
            item.setDescripcionEstado(row[10] != null ? (String) row[10] : null);
            item.setCodigoEstado(row[11] != null ? (String) row[11] : null);
            item.setCodigoTramite(row[12] != null ? (String) row[12] : null);
            items.add(item);
            pageable.setTotalRecords(SpUtil.toLong(row[13]));
        }
        pageable.setData(items);
        pageable.setSuccess(true);
        if (!items.isEmpty()) {
            pageable.setMessage("Se obtuvo registros.");
        } else {
            pageable.setMessage("No se encontró registros.");
            pageable.setTotalRecords(Long.valueOf(0));
        }

        return pageable;
    }
}
