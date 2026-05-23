package org.sushi.server.network;

import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;


/**
 * Repräsentiert eine vollständige HTTP-Response, bestehend aus
 * Statuscode, Headern und Body.
 *
 * Die Klasse ist immutable und wird über den Builder erzeugt.
 */
public class HttpResponse {

    // ENUM: Statuscodes
    public enum Status {
        OK(200, "OK"),
        BAD_REQUEST(400, "Bad Request"),
        UNAUTHORIZED(401, "Unauthorized"),
        FORBIDDEN(403, "Forbidden"),
        NOT_FOUND(404, "Not Found"),
        INTERNAL_ERROR(500, "Internal Server Error");

        private final int code;
        private final String text;
        Status(int code, String text) {
            this.code = code;
            this.text = text;
        }
        public int getCode() {return this.code;}
        public String getText() {return this.text;}
    }
    private final Status status;
    private final Map<String, String> headers;
    private final String body;

    private HttpResponse(Status status, Map<String, String> headers, String body) {
        this.status = status;
        this.headers = headers;
        this.body = body;
    }

    /**
     * Wandelt die Response in ein gültiges HTTP-Response-Bytearray um
     * @return HTTP-Response-Bytearray
     */
    public byte[] toBytes(){
        StringBuilder sb = new StringBuilder();

        sb.append("HTTP/1.1 ")
                .append(status.getCode())
                .append(" ")
                .append(status.getText())
                .append("\r\n");
        headers.forEach((s,v) -> sb.append(s).append(": ").append(v));
        sb.append("\r\n");

        if(body != null){
            sb.append(body);
        }
        return sb.toString().getBytes(StandardCharsets.UTF_8);
    }


// ---------------Builder ---------------

    public static class Builder{
        private Status status = Status.OK;
        private final Map<String, String> headers = new HashMap<>();
        private String body = "";

        /**
         * Setzt den HTTP-Statuscode.
         */
        public Builder status(Status status){
            this.status = status;
            return this;
        }


        /**
         * Setzt den Body als JSON und fügt automatisch
         * Content-Type und Content-Length hinzu.
         */
        public Builder jsonBody(Map<String, Object> data){
            StringBuilder builder = new StringBuilder();
            int i = 0;
            for(Map.Entry<String, Object> entry : data.entrySet()){
                builder.append("\"").append(entry.getKey()).append("\":");
                if(entry.getValue() instanceof Number ||  entry.getValue() instanceof Boolean){
                    builder.append(entry.getValue());
                }
                else{
                    builder.append("\"").append(entry.getValue()).append("\"");
                }
                if(i < data.size() - 1) builder.append(",");
                i++;
            }
            builder.append("}");
            this.body = builder.toString();
            headers.put("Content-Type", "application/json");
            headers.put("Content-Length", String.valueOf(this.body.length()));
            return this;
        }


        /**
         * Setzt den Body als Text.
         */
        public Builder textBody(String text){
            this.body = text;
            headers.put("Content-Type", "text/plain; charset=utf-8");
            headers.put("Content-Length", String.valueOf(text.length()));
            return this;
        }
        /**
         * Fügt einen Header hinzu.
         */
        public Builder header(String key, String value){
            headers.put(key, value);
            return this;
        }
        /**
         * Baut die finale immutable HttpResponse.
         */
        public HttpResponse build(){
            return new HttpResponse(status, headers, body);
        }
    }

    public static Builder builder(){
        return new Builder();
    }
}

