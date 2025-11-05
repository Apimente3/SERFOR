package pe.gob.serfor.mcsniffs.rest;

import java.io.IOException;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.json.JsonMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import pe.gob.serfor.mcsniffs.dto.BaseDTO;

public abstract class BaseController {
	protected <TDTO extends BaseDTO> TDTO fromJson(String dto, TDTO... param) throws IOException {
		try {
			Class classs = param.getClass().getComponentType();
			var mapper = new JsonMapper();
			mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
			mapper.registerModule(new JavaTimeModule());
			String json = mapper.writeValueAsString(dto);
			return (TDTO) mapper.readValue(json, classs);
		} catch (Exception ex) {
			return null;
		}
	}
}
