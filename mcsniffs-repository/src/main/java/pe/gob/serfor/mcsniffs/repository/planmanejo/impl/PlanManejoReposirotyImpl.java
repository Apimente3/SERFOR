package pe.gob.serfor.mcsniffs.repository.planmanejo.impl;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.sql.DataSource;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;


import pe.gob.serfor.mcsniffs.entity.planmanejo.PlanManejoEntity;
import pe.gob.serfor.mcsniffs.entity.titulohabilitante.TituloHabilitanteEntity;
import pe.gob.serfor.mcsniffs.repository.BaseRepository;
import pe.gob.serfor.mcsniffs.repository.planmanejo.PlanManejoRepository;
@Repository("PlanManejoRepositoryNuevo")
@Qualifier("PlanManejoRepositoryNuevo")
public class PlanManejoReposirotyImpl extends BaseRepository<PlanManejoEntity> implements PlanManejoRepository {

	@Override
	public List<TituloHabilitanteEntity> encontrarTituloHabilitantes(DataSource ds, Integer id) throws Exception {
		try {
			Map<String, Object> parametros = new HashMap<>();
			parametros.put("id", id);
			var self = this;
			return super.findOtherBy(ds, "PlanManejo.pa_PlanManejo_encontrartitulohabilitantes", parametros,
					new RowMapper<TituloHabilitanteEntity>() {

						@Override
						public TituloHabilitanteEntity mapRow(ResultSet rs, int rowNum) throws SQLException {
							TituloHabilitanteEntity item = new TituloHabilitanteEntity();
							item.getPlanManejo().setPadre(new PlanManejoEntity());
							item.setId(rs.getInt("id"));
							item.setAreaTotal(rs.getDouble("areaTotal"));
							
							item.setEstado(rs.getString("estado"));
							item.setCodigo(rs.getString("codigo"));
							item.setTipo(rs.getString("tipo"));
							item.setCodigoEstaod(rs.getString("codigoestado"));
							item.getTitular().setNumeroDocumento(rs.getString("personanumerodocumento"));
							item.getTitular().setNombreCompleto(rs.getString("titularnombrecompleto"));
							item.getTitular().setTipoRelacion(rs.getString("personatiporelacion"));
							item.setAprovechamiento(rs.getString("aprovechamiento"));
							item.setEsPrincipal(rs.getBoolean("principal"));
							item.getUbigeo().setNombre(rs.getString("departamento"));
							item.getUbigeo().getUbigeo().setNombre(rs.getString("provincia"));
							item.getUbigeo().getUbigeo().getUbigeo().setNombre(rs.getString("distrito"));
							item.getUbigeo().getUbigeo().getUbigeo().setCodigo(rs.getString("codigoubigeo"));
							item.getPlanManejo().setId(rs.getInt("planmanejoid"));
							item.getPlanManejo().getPadre().setId(rs.getInt("planmanejopadreid"));
							item.getPlanManejo().setCorrelativo(rs.getString("correlativo"));
							item.getPlanManejo().setNumeroAnios(rs.getInt("anio"));
							item.getPlanManejo().setTipo(rs.getString("descripcion"));
							
							return item;
						}
					});

		} catch (Exception ex) {
			throw ex;
		}
	}

}
