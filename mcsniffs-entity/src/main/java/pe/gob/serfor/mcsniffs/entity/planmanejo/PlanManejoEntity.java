package pe.gob.serfor.mcsniffs.entity.planmanejo;

import java.util.List;

import lombok.Data;
import lombok.EqualsAndHashCode;
import pe.gob.serfor.mcsniffs.entity.BaseEntity;
import pe.gob.serfor.mcsniffs.entity.titulohabilitante.TituloHabilitanteEntity;

@Data
@EqualsAndHashCode(callSuper = false)
public class PlanManejoEntity extends BaseEntity {
	Integer id;
	PlanManejoEntity padre;
	String correlativo;
	Integer numeroAnios;
	String tipo;
	TituloHabilitanteEntity tituloHabilitante;
	List<TituloHabilitanteEntity> tituloHabilitantes;
	public PlanManejoEntity() {
		//this.tituloHabilitante= new TituloHabilitanteEntity();
	}
}
