package pe.gob.serfor.mcsniffs.entity.planmanejo;

import java.util.List;

import javax.persistence.Entity;

import lombok.Data;
import pe.gob.serfor.mcsniffs.entity.BaseEntity;

@Entity
@Data
public class CaracterizacionEntity extends BaseEntity {
	Integer id;
	PlanManejoEntity planManejo;
	String codigo;
	String nombre;
	Boolean seleccionado;
	String detalle;
	CaracterizacionEntity padre;
	List<CaracterizacionEntity> hijos;
	public CaracterizacionEntity() {
		this.planManejo = new PlanManejoEntity();
	}
}
