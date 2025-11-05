package pe.gob.serfor.mcsniffs.repository.impl;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.support.JdbcDaoSupport;
import org.springframework.stereotype.Repository;
import pe.gob.serfor.mcsniffs.entity.ParametroEntity;
import pe.gob.serfor.mcsniffs.entity.ParametroValorEntity;
import pe.gob.serfor.mcsniffs.entity.ResultClassEntity;
import pe.gob.serfor.mcsniffs.repository.ParametroRepository;
import pe.gob.serfor.mcsniffs.repository.util.SpUtil;

import javax.annotation.PostConstruct;
import javax.persistence.EntityManager;
import javax.persistence.ParameterMode;
import javax.persistence.PersistenceContext;
import javax.persistence.StoredProcedureQuery;
import javax.sql.DataSource;
import java.util.ArrayList;
import java.util.List;

@Repository
public class ParametroRepositoryImpl extends JdbcDaoSupport implements ParametroRepository {
    @Autowired
    @Qualifier("dataSourceBDMCSNIFFS")
    DataSource dataSource;
    private static final Logger log = LogManager.getLogger(ParametroRepositoryImpl.class);

    @PersistenceContext
    private EntityManager entityManager;

    @PostConstruct
    private void initialize(){
        setDataSource(dataSource);
    }

    /**
     * @autor: Julio Meza Vela [28-06-2021]
     * @modificado:
     * @descripción: {Método creada para consultar Parametros por código}
     * @param: Objeto ParametroValorEntity
     *
     * @return: List<ParametroValorEntity>
     */
    @Override
    public List<ParametroValorEntity> ListarPorCodigoParametroValor(ParametroValorEntity param) {
        List<ParametroValorEntity> result = new ArrayList<>();
        try{

            StoredProcedureQuery processStored = entityManager.createStoredProcedureQuery("dbo.pa_ParametroValor_ListarPorCodigo");
            processStored.registerStoredProcedureParameter("codigoParametro", String.class, ParameterMode.IN);
            SpUtil.enableNullParams(processStored);
            processStored.setParameter("codigoParametro",param.getPrefijo());
            processStored.execute();

            List<Object[]> spResult =processStored.getResultList();
            if(spResult!=null){
                if (spResult.size() >= 1) {
                    for (Object[] row : spResult) {
                        ParametroValorEntity temp = new ParametroValorEntity();
                        temp.setCodigo((String) row[0]);
                        temp.setValor1((String) row[1]);
                        result.add(temp);
                    }
                }
            }

            return result;
        }
        catch (Exception e){
            log.error("ParametroRepositoryImpl - listarPorCodigoParametroValor"+"Ocurrió un error :" + e.getMessage());
            return  null;
        }
    }

    @Override
    public ResultClassEntity  listarTipoParametroGeneralPorFiltro(ParametroEntity param) throws Exception{
        ResultClassEntity result = new ResultClassEntity();
        List<ParametroEntity> lista = new ArrayList<>();
        try{

            StoredProcedureQuery processStored = entityManager.createStoredProcedureQuery("dbo.pa_TipoParametro_General_Listar");

            SpUtil.enableNullParams(processStored);

            processStored.execute();

            List<Object[]> spResult =processStored.getResultList();
            if(spResult!=null){
                if (spResult.size() >= 1) {
                    for (Object[] row : spResult) {
                        ParametroEntity temp = new ParametroEntity();
                        temp.setIdTipoParametro((Integer) row[0]);
                        temp.setPrefijo((String) row[1]);
                        temp.setNombre((String) row[2]);
                        temp.setDescripcion((String) row[3]);
                        lista.add(temp);
                    }
                }
            }

            result.setData(lista);
            result.setSuccess(true);
            result.setMessage("Se realizó la acción Listar solicitud bosque local correctamente.");
            return result;
        } catch (Exception e) {
            log.error("ParametroRepositoryImpl - listarTipoParametroGeneralPorFiltro"+"Ocurrió un error :" + e.getMessage());
            result.setSuccess(false);
            result.setMessage("Ocurrió un error. No se pudo realizar la acción Listar solicitud bosque local");
            return  result;
        }

    }

    @Override
    public ResultClassEntity registrarParametroGeneral(ParametroEntity param) throws Exception{
        ResultClassEntity result = new ResultClassEntity();
        try{
            StoredProcedureQuery processStored = entityManager.createStoredProcedureQuery("dbo.pa_Parametro_General_Registrar");
            processStored.registerStoredProcedureParameter("idTipoParametro", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("codigo", String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("valorPrimario", String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("valorSecundario", String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("idUsuarioRegistro", Integer.class, ParameterMode.IN);


            SpUtil.enableNullParams(processStored);
            processStored.setParameter("idTipoParametro", param.getIdTipoParametro());
            processStored.setParameter("codigo", param.getCodigo().toUpperCase());
            processStored.setParameter("valorPrimario", param.getValorPrimario());
            processStored.setParameter("valorSecundario", param.getValorSecundario());
            processStored.setParameter("idUsuarioRegistro", param.getIdUsuarioRegistro());


            processStored.execute();
            //Integer id = (Integer) processStored.getOutputParameterValue("idplanManejoRegente");
            //result.setCodigo(id);
            result.setMessage("se registró correctamente");
            result.setSuccess(true);
            return  result;
        }
        catch (Exception e){
            log.error("ParametroRepositoryImpl - registrarParametroGeneral"+"Ocurrió un error :" + e.getMessage());
            result.setSuccess(false);
            result.setMessage("Ocurrió un error.   - "+e.getMessage());
            return  result;
        }


    }

    @Override
    public ResultClassEntity actualizarParametroGeneral(ParametroEntity param) throws Exception {
        ResultClassEntity result = new ResultClassEntity();
        try{
            StoredProcedureQuery processStored = entityManager.createStoredProcedureQuery("dbo.pa_Parametro_General_Actualizar");
            processStored.registerStoredProcedureParameter("idParametro", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("valorPrimario", String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("valorSecundario", String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("idUsuarioModificacion", Integer.class, ParameterMode.IN);


            SpUtil.enableNullParams(processStored);
            processStored.setParameter("idParametro", param.getIdParametro());
            processStored.setParameter("valorPrimario", param.getValorPrimario());
            processStored.setParameter("valorSecundario", param.getValorSecundario());
            processStored.setParameter("idUsuarioModificacion", param.getIdUsuarioModificacion());


            processStored.execute();
            //Integer id = (Integer) processStored.getOutputParameterValue("idplanManejoRegente");
            //result.setCodigo(id);
            result.setMessage("se actualizó correctamente");
            result.setSuccess(true);
            return  result;
        }
        catch (Exception e){
            log.error("ParametroRepositoryImpl - actualizarParametroGeneral"+"Ocurrió un error :" + e.getMessage());
            result.setSuccess(false);
            result.setMessage("Ocurrió un error.   - "+e.getMessage());
            return  result;
        }
    }

    @Override
    public ResultClassEntity eliminarParametroGeneral(ParametroEntity param) throws Exception {
        ResultClassEntity result = new ResultClassEntity();
        try{
            StoredProcedureQuery processStored = entityManager.createStoredProcedureQuery("dbo.pa_Parametro_General_Eliminar");
            processStored.registerStoredProcedureParameter("idParametro", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("idUsuarioElimina", String.class, ParameterMode.IN);

            SpUtil.enableNullParams(processStored);
            processStored.setParameter("idParametro", param.getIdParametro());
            processStored.setParameter("idUsuarioElimina", param.getIdUsuarioElimina());


            processStored.execute();
            //Integer id = (Integer) processStored.getOutputParameterValue("idplanManejoRegente");
            //result.setCodigo(id);
            result.setMessage("se eliminó correctamente");
            result.setSuccess(true);
            return  result;
        }
        catch (Exception e){
            log.error("ParametroRepositoryImpl - eliminarParametroGeneral"+"Ocurrió un error :" + e.getMessage());
            result.setSuccess(false);
            result.setMessage("Ocurrió un error.   - "+e.getMessage());
            return  result;
        }
    }


}
