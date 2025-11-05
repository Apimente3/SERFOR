package pe.gob.serfor.mcsniffs.dto;

import java.io.IOException;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.json.JsonMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

public class BaseDTO {
	public static <TDTO extends BaseDTO> TDTO fromString(String dto, TDTO... param) throws IOException {
		try {
			Class classs = param.getClass().getComponentType();
			var mapper = new JsonMapper();
			mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
			mapper.registerModule(new JavaTimeModule());
			return (TDTO) mapper.readValue(dto, classs);
		} catch (Exception ex) {
			return null;
		}
	}
}
