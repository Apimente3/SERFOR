package pe.gob.serfor.mcsniffs.entity;

import java.lang.reflect.ParameterizedType;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.json.JsonMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import lombok.Data;
import lombok.Getter;
import pe.gob.serfor.mcsniffs.entity.tipo.PropertyMap;
@Data
public abstract class BaseEntity {
	Integer idUsuario;
	@Getter
	LocalDate fechaActual;	
	String estado;
	public LocalDate getFechaActual() {
		return LocalDate.now();
	}
	public static <TEntity> TEntity fromObject(Object dto, TEntity... param) {
		try {
			Class classs = param.getClass().getComponentType();
			var mapper = new JsonMapper();
			mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
			mapper.registerModule(new JavaTimeModule());
			String json = mapper.writeValueAsString(dto);
			return (TEntity) mapper.readValue(json, classs);
		} catch (Exception ex) {
			return null;
		}
	}
	public static <TEntity> TEntity[] fromArray(Object dto, TEntity[]... param) {
		try {
			Class classs = param.getClass().getComponentType();
			var mapper = new JsonMapper();
			mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
			mapper.registerModule(new JavaTimeModule());
			String json = mapper.writeValueAsString(dto);
			return (TEntity[]) mapper.readValue(json, classs);
		} catch (Exception ex) {
			return null;
		}
	}
	public static <TEntity> TEntity[] fromList(Object dto, TEntity[]... param) {
		try {
			Class classs = param.getClass().getComponentType();
			var mapper = new JsonMapper();
			mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
			mapper.registerModule(new JavaTimeModule());
			String json = mapper.writeValueAsString(dto);
			return (TEntity[]) mapper.readValue(json, classs);
		} catch (Exception ex) {
			return null;
		}
	}
	public static <TEntity> TEntity[] fromList2(Object  dto, TEntity[]... param) {
		try {
			Class classs = param.getClass().getComponentType();
			var mapper = new JsonMapper();
			String json = mapper.writeValueAsString(dto);
			return (TEntity[]) mapper.readValue(json, classs);
		} catch (Exception ex) {
			return null;
		}
	}
}
