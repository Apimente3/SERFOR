package pe.gob.serfor.mcsniffs.repository.impl;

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
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.support.JdbcDaoSupport;
import org.springframework.stereotype.Repository;

import pe.gob.serfor.mcsniffs.entity.ResultClassEntity;
import pe.gob.serfor.mcsniffs.entity.Parametro.EvaluacionResultadoCauDto;
import pe.gob.serfor.mcsniffs.repository.EvaluacionResultadoCauRepository;
import pe.gob.serfor.mcsniffs.repository.util.FileServerConexion;
import pe.gob.serfor.mcsniffs.repository.util.SpUtil;

@Repository
public class EvaluacionResultadoCauRepositoryImpl extends JdbcDaoSupport implements EvaluacionResultadoCauRepository {
	@Autowired
	@Qualifier("dataSourceBDMCSNIFFS")
	DataSource dataSource;
	private static final Logger log = LogManager.getLogger(EvaluacionResultadoCauRepositoryImpl.class);
	@Value("${smb.file.server.path}")
	private String fileServerPath;

	private static final String SEPARADOR_ARCHIVO = ".";

	@Autowired
	private FileServerConexion fileServerConexion;

	@PersistenceContext
	private EntityManager entityManager;

	@PostConstruct
	private void initialize() {
		setDataSource(dataSource);
	}

	@Override
	public List<EvaluacionResultadoCauDto> ListarEvaluacionResultadoCau(EvaluacionResultadoCauDto dto) throws Exception {
		List<EvaluacionResultadoCauDto> lista = new ArrayList<EvaluacionResultadoCauDto>();
		try {
			StoredProcedureQuery processStored = entityManager
					.createStoredProcedureQuery("PlanManejo.pa_EvaluacionResultadoCau_Listar");
			processStored.registerStoredProcedureParameter("idEvaluacionResultadoCau", Integer.class, ParameterMode.IN);
			processStored.registerStoredProcedureParameter("idEvaluacionResultado", Integer.class, ParameterMode.IN);
			SpUtil.enableNullParams(processStored);
			processStored.setParameter("idEvaluacionResultadoCau", dto.getIdEvaluacionResultadoCau());
			processStored.setParameter("idEvaluacionResultado", dto.getIdEvaluacionResultado());
			processStored.execute();

			List<Object[]> spResult = processStored.getResultList();
			if (spResult != null) {

				if (spResult.size() >= 1) {
					EvaluacionResultadoCauDto temp = new EvaluacionResultadoCauDto();
					for (Object[] row : spResult) {

						temp = new EvaluacionResultadoCauDto();
						temp.setIdEvaluacionResultadoCau(row[0]==null ? null : (Integer) row[0]); 
						temp.setIdEvaluacionResultado(row[1]==null ? null : (Integer) row[1]);
						temp.setCodigo(row[2]==null ? null : (String) row[2]);
						temp.setCheck(row[3]==null ? null : (Boolean) row[3]);
						temp.setCodigoDescripcion(row[4]==null ? null : (String) row[4]);
						lista.add(temp);
					}
				}
			}
			return lista;
		} catch (Exception e) {
			log.error("EvaluacionResultadoRepository - listarEvaluacionResultado" + "Ocurrió un error :"
					+ e.getMessage());
			throw e;
		}
	}

	@Override
	public ResultClassEntity registrarEvaluacionResultadoCau(EvaluacionResultadoCauDto p) throws Exception {
			ResultClassEntity result = new ResultClassEntity();

			try {

				StoredProcedureQuery sp = entityManager.createStoredProcedureQuery("planmanejo.pa_EvaluacionResultadoCau_Registrar");
				sp.registerStoredProcedureParameter("idEvaluacionResultadoCau", Integer.class, ParameterMode.IN);
				sp.registerStoredProcedureParameter("idEvaluacionResultado", Integer.class, ParameterMode.IN);
				sp.registerStoredProcedureParameter("codigo", String.class, ParameterMode.IN);
				sp.registerStoredProcedureParameter("check", Boolean.class, ParameterMode.IN);
				sp.registerStoredProcedureParameter("idUsuarioRegistro", Integer.class, ParameterMode.IN);
	
				SpUtil.enableNullParams(sp);
				sp.setParameter("idEvaluacionResultadoCau", p.getIdEvaluacionResultadoCau());
				sp.setParameter("idEvaluacionResultado", p.getIdEvaluacionResultado());
				sp.setParameter("codigo", p.getCodigo());
				sp.setParameter("check", p.getCheck());
				sp.setParameter("idUsuarioRegistro", p.getIdUsuarioRegistro());
	
				sp.execute();
				
				result.setSuccess(true);
				result.setMessage("Se registró resultado.");
				
				return result;
			} catch (Exception e) {
				log.error("EvaluacionResultadoCauRepositoryImpl - registrarEvaluacionResultadoCau"+"Ocurrió un error :" + e.getMessage());
				result.setSuccess(false);
				result.setMessage("Ocurrió un error.");
				return  result;
			}

		 
		 
	}
 
}
