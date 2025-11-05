package pe.gob.serfor.mcsniffs.repository.impl;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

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

import pe.gob.serfor.mcsniffs.entity.AprovechamientoGuiaTransporteForestalEntity;
import pe.gob.serfor.mcsniffs.entity.ResultClassEntity;
import pe.gob.serfor.mcsniffs.repository.AprovechamientoGuiaTransporteForestalRepository;
import pe.gob.serfor.mcsniffs.repository.util.SpUtil;

@Repository("AprovechamientoGuiaTransporteForestalRepository")
public class AprovechamientoGuiaTransporteForestalRepositoryImpl extends JdbcDaoSupport implements AprovechamientoGuiaTransporteForestalRepository{

    @Autowired
    @Qualifier("dataSourceBDMCSNIFFS")
    DataSource dataSource;

    private static final Logger log = LogManager.getLogger(OrdenProduccionRepositoryImpl.class);

    @PersistenceContext
    private EntityManager entityManager;
    @PostConstruct
    private void initialize() {
        setDataSource(dataSource);
    }

    
    @Override
    public ResultClassEntity listarGuiaTransporteForestal(AprovechamientoGuiaTransporteForestalEntity param) {
        ResultClassEntity result = new ResultClassEntity();
        try{
            List<AprovechamientoGuiaTransporteForestalEntity> list  = new ArrayList<AprovechamientoGuiaTransporteForestalEntity>();
            StoredProcedureQuery processStored = entityManager.createStoredProcedureQuery("Aprovechamiento.pa_GuiaTransporteForestal_Listar");
            processStored.registerStoredProcedureParameter("codigoGuidGTF", String.class, ParameterMode.IN);

            SpUtil.enableNullParams(processStored);
            processStored.setParameter("codigoGuidGTF", param.getCodigoGuidGTF());

            processStored.execute();
            List<Object[]> spResult = processStored.getResultList();
            int i = 0;
            if (spResult.size() >= 1) {
                for (Object[] row : spResult) {
                    System.out.println(i);
                    AprovechamientoGuiaTransporteForestalEntity obj = new AprovechamientoGuiaTransporteForestalEntity();

                    obj.setIdGuiaTransporteForestal(row[0]==null?null:(Integer) row[0]);
                    obj.setNroGuiaTransporte(row[1]==null?null:(String) row[1]);
                    obj.setNroResolucion(row[2]==null?null:(String) row[2]);
                    obj.setNroTalonario(row[3]==null?null:(String) row[3]);
                    obj.setAutoridadRegional(row[4]==null?null:(String) row[4]);
                    obj.setFechaExpedicion(row[5]==null?null:(Date) row[5]);
                    obj.setFechaVencimiento(row[6]==null?null:(Date) row[6]);
                    obj.setCodigoOrigenRecurso(row[7]==null?null:(String) row[7]);
                    obj.setOrigenRecursoOtros(row[8]==null?null:(String) row[8]);
                    obj.setTituloHabilitante(row[9]==null?null:(String) row[9]);
                    obj.setRuc(row[10]==null?null:(String) row[10]);
                    obj.setRazonSocial(row[11]==null?null:(String) row[11]);
                    obj.setRepLegal(row[12]==null?null:(String) row[12]);
                    obj.setCodigoTipoPlan(row[13]==null?null:(String) row[13]);
                    obj.setUbigeoRecurso(row[14]==null?null:(String) row[14]);
                    obj.setTipoComprobante(row[15]==null?null:(String) row[15]);
                    obj.setNumeroComprobante(row[16]==null?null:(String) row[16]);
                    obj.setNumeroGuiaRemision(row[17]==null?null:(String) row[17]);
                    obj.setTipoTransporte(row[18]==null?null:(String) row[18]);
                    obj.setTipoVehiculo(row[19]==null?null:(String) row[19]);
                    obj.setPlaca(row[20]==null?null:(String) row[20]);
                    obj.setLicencia(row[21]==null?null:(String) row[21]);
                    obj.setGuiaTransOrigen(row[22]==null?null:(String) row[22]);
                    obj.setObservacion(row[23]==null?null:(String) row[23]);                   
                    obj.setEmitido(row[24]==null?null:(Integer) row[24]);
                    obj.setPagoRegistrado(row[25]==null?null:(Integer) row[25]);
                    obj.setTotalDescuento(row[26]==null?null:((BigDecimal) row[26]).doubleValue());
                    obj.setMontoTotal(row[27]==null?null:((BigDecimal) row[27]).doubleValue());
                    obj.setFechaComprobante(row[28]==null?null:(Date) row[28]);
                    obj.setComentario(row[29]==null?null:(String) row[29]);
                    obj.setNombreArchivoOriginal(row[30]==null?null:(String) row[30]);
                    obj.setNombreArchivoGenerado(row[31]==null?null:(String) row[31]);
                    obj.setEstadoGuia(row[32]==null?null:(String) row[32]);
                    obj.setIdGuiaTransporteForestalGlobal(row[33]==null?null:(Integer) row[33]);
                    obj.setCodigoGuidGTF(row[34]==null?null:(String) row[34]);
                    obj.setIdPlanManejo(row[35]==null?null:(Integer) row[35]);
                    obj.setEstadoPagoDA(row[36]==null?null:(String) row[36]);

                    list.add(obj); 
                    i++;
                }
            }
            result.setData(list);
            result.setSuccess(true);
            result.setMessage("Se realizó la acción Listar Guia Transporte Forestal correctamente.");
            return  result;
        }
        catch (Exception e){
            log.error("AprovechamientoGuiaTransporteForestalRepositoryImpl - listarGuiaTransporteForestal"+"Ocurrió un error :" + e.getMessage());
            result.setSuccess(false);
            result.setMessage("Ocurrió un error. No se pudo realizar la acción Listar  Guia Transporte Forestal.");
            return  result;
        }
    } 
}
