package pe.gob.serfor.mcsniffs.repository.impl;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.support.JdbcDaoSupport;
import org.springframework.stereotype.Repository;
import pe.gob.serfor.mcsniffs.entity.*;
import pe.gob.serfor.mcsniffs.entity.Parametro.PlanManejoForestalContratoDto;
import pe.gob.serfor.mcsniffs.repository.ArchivoRepository;
import pe.gob.serfor.mcsniffs.repository.OtorgamientoRepository;
import pe.gob.serfor.mcsniffs.repository.RegenteRepository;
import pe.gob.serfor.mcsniffs.repository.util.SpUtil;

import javax.annotation.PostConstruct;
import javax.persistence.EntityManager;
import javax.persistence.ParameterMode;
import javax.persistence.PersistenceContext;
import javax.persistence.StoredProcedureQuery;
import javax.sql.DataSource;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Repository
public class OtorgamientoRepositoryImpl extends JdbcDaoSupport implements OtorgamientoRepository {

    private static final Logger log = LogManager.getLogger(OtorgamientoRepositoryImpl.class);

    @Autowired
    @Qualifier("dataSourceBDMCSNIFFS")
    DataSource dataSource;

    @PersistenceContext
    private EntityManager entityManager;

    @PostConstruct
    private void initialize(){
        setDataSource(dataSource);
    }

    @Autowired
    RegenteRepository regente;

    @Autowired
    private ArchivoRepository fileUp;

    /**
     * @autor: Danny Nazario [23-12-2021]
     * @modificado: Danny Nazario [21-01-2022]
     * @descripción: {Listar Otorgamiento por filtro}
     * @param: OtorgamientoEntity
     */
    @Override
    public ResultClassEntity listarPorFiltroOtorgamiento(ContratoEntity obj) throws Exception {
        ResultClassEntity result = new ResultClassEntity();
        List<OtorgamientoEntity> list = new ArrayList<>();
        try {
            StoredProcedureQuery sp = entityManager.createStoredProcedureQuery("TituloHabilitante.pa_TituloHabilitante_ListarPermiso");
            sp.registerStoredProcedureParameter("idContrato", Integer.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("idUsuarioTitularTH", Integer.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("codigoTipoContrato", String.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("codigoEstadoContrato", String.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("tituloHabilitante", String.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("numeroDocumentoTitular", String.class, ParameterMode.IN);
            SpUtil.enableNullParams(sp);

            sp.setParameter("idContrato", obj.getIdContrato());
            sp.setParameter("idUsuarioTitularTH", obj.getIdUsuarioTitularTH());
            sp.setParameter("codigoTipoContrato", obj.getCodigoTipoContrato());
            sp.setParameter("codigoEstadoContrato", obj.getCodigoEstadoContrato());
            sp.setParameter("tituloHabilitante", obj.getTituloHabilitante());
            sp.setParameter("numeroDocumentoTitular", obj.getNumeroDocumentoTitular());
            sp.execute();

            List<Object[]> spResult = sp.getResultList();

            if (spResult != null) {

                if (spResult.size() >= 1) {
                    for (Object[] row : spResult) {
                        OtorgamientoEntity itemOtorgamiento = new OtorgamientoEntity();
                        itemOtorgamiento.setIdOtorgamiento((Integer) row[0]);
                        itemOtorgamiento.setIdContrato((Integer) row[0]);
                        itemOtorgamiento.setCodPermiso(row[1] == null ? null : (String) row[1]);
                        itemOtorgamiento.setAreaComunidad(row[2] == null ? null : (BigDecimal) row[2]);
                        itemOtorgamiento.setCodigoDistritoComunidad((String) row[3]);
                        itemOtorgamiento.setNombreDistritoComunidad((String) row[4]);
                        itemOtorgamiento.setCodigoProvinciaComunidad((String) row[5]);
                        itemOtorgamiento.setNombreProvinciaComunidad((String) row[6]);
                        itemOtorgamiento.setCodigoDepartamentoComunidad((String) row[7]);
                        itemOtorgamiento.setNombreDepartamentoComunidad((String) row[8]);

                        //InformacionGeneralPermisoForestalEntity info = new InformacionGeneralPermisoForestalEntity();
                        //info.setCodTipoPersona((String) row[9]);
                        //info.setTipoPersona((String) row[10]);
                        //info.setRucComunidad((String) row[11]);
                        //info.setRazonSocialTitular((String) row[12]);
                        //info.setNombresTitular((String) row[13]);
                        //info.setApellidoPaternoTitular((String) row[14]);
                        //info.setApellidoMaternoTitular((String) row[15]);
                        //info.setCodTipoDocumentoElaborador((String) row[16]);
                        //info.setTipoDocumentoElaborador((String) row[17]);
                        //info.setDocumentoElaborador((String) row[18]);
                        //info.setNombreElaborador((String) row[19]);
                        //info.setApellidoPaternoElaborador((String) row[20]);
                        //info.setApellidoMaternoElaborador((String) row[21]);
                        //info.setUbigeoTitular(String.valueOf(row[22]));
                        //info.setDistritoTitular((String) row[23]);
                        //info.setProvinciaTitular((String) row[24]);
                        //info.setDepartamentoTitular((String) row[25]);
                        //info.setCodDistrito(String.valueOf(row[26]));
                        //info.setCodProvincia(String.valueOf(row[27]));
                        //info.setCodDepartamento(String.valueOf(row[28]));
                        //info.setFederacionComunidad((String) row[29]);
                        itemOtorgamiento.setTipoAprovechamiento((String) row[30]);
                        //itemOtorgamiento.setInformacionGeneral(info);
                        RegenteEntity regente = new RegenteEntity();
                        regente.setNumeroDocumento((String) row[31]);
                        regente.setNombres((String) row[32]);
                        regente.setApellidoPaterno((String) row[33]);
                        regente.setApellidoMaterno((String) row[34]);
                        itemOtorgamiento.setNroTituloPropiedad((String) row[35]);
                        itemOtorgamiento.setCodigoEstado((String) row[36]);
                        itemOtorgamiento.setDescCodigoEstado((String) row[37]);
                        itemOtorgamiento.setRegente(regente);
                        itemOtorgamiento.setCodTipoAprovechamiento((String) row[38]);
                        list.add(itemOtorgamiento);
                    }
                }
            }
            result.setData(list);
            result.setSuccess(true);
            result.setMessage("Se obtuvo la lista de contratos correctamente.");
        } catch (Exception e) {
            log.error("OtorgamientoRepositoryImpl - listarPorFiltroOtorgamiento"+"Ocurrió un error :" + e.getMessage());
            result.setSuccess(false);
            result.setMessage("Ocurrió un error.");
        }
        return result;
    }
}
