package pe.gob.serfor.mcsniffs.entity.titulohabilitante;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import lombok.Data;
import lombok.EqualsAndHashCode;
import pe.gob.serfor.mcsniffs.entity.BaseEntity;
import pe.gob.serfor.mcsniffs.entity.espacial.GeometriaEntity;
import pe.gob.serfor.mcsniffs.entity.espacial.UbigeoEntity;
import pe.gob.serfor.mcsniffs.entity.planmanejo.PlanManejoEntity;

@Data
@EqualsAndHashCode(callSuper = false)
public class TituloHabilitanteEntity extends BaseEntity {
	Integer id;
	String codigo;
	Double areaTotal;
	String estado;
	String tipo;
	String codigoEstaod;
	Boolean esPrincipal;
	Double superficieTotal;
	String nombreComunidad;
	String aprovechamiento;
	List<PersonaEntity> personas;
	List<GeometriaEntity> geometrias;
	List<DocumentoEntity> documentos;
	UbigeoEntity ubigeo;
	String departamento;
	String provincia;
	String distrito;

	PersonaEntity titular;
	PersonaEntity representanteLegal;
	PersonaEntity regente;
	PlanManejoEntity planManejo;
	public TituloHabilitanteEntity() {
		this.personas = new ArrayList<>();
		this.geometrias = new ArrayList<>();
		this.documentos = new ArrayList<>();
		this.planManejo = new PlanManejoEntity();
		this.titular = new PersonaEntity();
		this.representanteLegal = new PersonaEntity();
		this.regente = new PersonaEntity();
		
		this.setUbigeo(new UbigeoEntity());
		this.getUbigeo().setUbigeo(new UbigeoEntity());
		this.getUbigeo().getUbigeo().setUbigeo(new UbigeoEntity());
	}
}
