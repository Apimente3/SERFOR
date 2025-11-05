package pe.gob.serfor.mcsniffs.entity.tipo;

import java.util.HashMap;
import java.util.Map;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.ObjectMapper;

public class PropertyMap<K, V> extends HashMap<K, V> {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	private ObjectMapper mapper;

	public PropertyMap() {
		super();
		this.mapper = new ObjectMapper();
	}

	public static <K, V> PropertyMap<K, V> from(String value) {
		ObjectMapper mapper = new ObjectMapper();
		PropertyMap<K, V> item = null;
		try {
			if (value != null)
				item = mapper.readValue(value, PropertyMap.class);
			return item;
		} catch (JsonMappingException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		} catch (JsonProcessingException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		return null;
	}

	@Override
	public String toString() {
		try {
			return mapper.writeValueAsString(this);
		} catch (JsonProcessingException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		return null;
	}

}
