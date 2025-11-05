package pe.gob.serfor.mcsniffs.service.impl;

import java.io.IOException;
import java.nio.charset.Charset;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.gson.Gson;

import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;
import okhttp3.ResponseBody;
import okio.Buffer;
import okio.BufferedSource;
import pe.gob.serfor.mcsniffs.entity.ResultClassEntity;
import pe.gob.serfor.mcsniffs.entity.SeguridadEntity;
import pe.gob.serfor.mcsniffs.service.SeguridadService;
@Service
public class SeguridadServiceImpl implements SeguridadService,UserDetailsService {

	//@Autowired
	//private SeguridadRepository seguridadDao;

	/*@Override
	public SeguridadEntity LoginUser(SeguridadEntity obj_seguridad) {
		return seguridadDao.LoginUser(obj_seguridad);
	}*/

	@Override
	public UserDetails UserByUsername(String username) throws UsernameNotFoundException {
		SeguridadEntity usuariologueado = null;//seguridadDao.UserByUsername(username);
		return new User(usuariologueado.getUsername(), usuariologueado.getPassword(), new ArrayList<>());
	}

	@Override
	public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
		SeguridadEntity usuariologueado = null;//seguridadDao.UserByUsername(username);
        return new User(usuariologueado.getUsername(),usuariologueado.getPassword(),new ArrayList<>());
	}


	@Override
	public UserDetails servicioLoadUserByUsername(String url, String json, String token){
        Gson gson = new Gson();       
		ResultClassEntity<UserDetails> result = new ResultClassEntity<>();	
			OkHttpClient client = new OkHttpClient();
			MediaType mediaType = MediaType.parse("application/json");			
			RequestBody body = RequestBody.create(mediaType,  json);			
			Request request = new Request.Builder()
			.url(url)
			.method("POST", body)            
            .addHeader("Content-Type", "application/json")			
            .addHeader("Authorization", token)
			.build();
			try {
        	    final Response response = client.newCall(request).execute();               
                final ResponseBody authBody =response.body();
                BufferedSource source = authBody.source();
                source.request(Long.MAX_VALUE); // request the entire body.
                Buffer buffer = source.buffer();
                // clone buffer before reading from it
                String responseBodyString = buffer.clone().readString(Charset.forName("UTF-8"));
            
                authBody.close();
                if(response.code()==200){
					ObjectMapper mapper = new ObjectMapper(); 					
					TypeReference<HashMap<String,Object>> typeRef  = new TypeReference<HashMap<String,Object>>() {};

					HashMap<String,Object> o2 = new HashMap<>();
					HashMap<String,Object> o = mapper.readValue(responseBodyString, typeRef); 
			 

					for (Map.Entry<String, Object> entry : o.entrySet()) {
						if (entry.getKey().equals("data")) {
							o2 = (HashMap<String, Object>) entry.getValue();
						}					 
					}
				
					String usuario = "";
					String password = "";
					for (Map.Entry<String, Object> entry : o2.entrySet()) {					
						if (entry.getKey().equals("username")) {
							usuario = entry.getValue().toString();
						}
						if (entry.getKey().equals("password")) {
							password = entry.getValue().toString();
						}
					}

					UserDetails userDetails = new User(usuario, password,new ArrayList<>());
						 
					return userDetails;
                }else{
                    //result.setReponseBody(authBody);
					return null;
                }  
			} catch (IOException e) {
				e.printStackTrace();			 
				 
			}
			
		return null;
	}


}
