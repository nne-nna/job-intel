package com.jobintel.shared.json;

import org.springframework.stereotype.Component;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.json.JsonMapper;

@Component
public class JsonCodec{

    private final JsonMapper mapper = JsonMapper.builder().build();

    public String toJson(Object value){
        try{
            return mapper.writeValueAsString(value);
        }catch(JacksonException ex){
            throw new IllegalStateException("Could not convert object to JSON", ex);
        }
    }

    public <T> T fromJson(String json, Class<T> type){
        try{
            return mapper.readValue(json, type);
        }catch(JacksonException ex){
            throw new JsonReadException("Could not read JSON", ex);
        }
    }
}
