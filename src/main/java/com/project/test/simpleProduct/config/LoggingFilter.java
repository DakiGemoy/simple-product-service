package com.project.test.simpleProduct.config;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.apache.logging.log4j.ThreadContext;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.util.ContentCachingRequestWrapper;
import org.springframework.web.util.ContentCachingResponseWrapper;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;

@Log4j2
@Component
@RequiredArgsConstructor
public class LoggingFilter extends OncePerRequestFilter {

    private static final int MAX_PAYLOAD_LENGTH = 1024 * 50;

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        ContentCachingRequestWrapper requestWrapper =
                new ContentCachingRequestWrapper(request, MAX_PAYLOAD_LENGTH);

        ContentCachingResponseWrapper responseWrapper =
                new ContentCachingResponseWrapper(response);

        String trxId = UUID.randomUUID().toString().replace("-", "");
        long startTime = System.currentTimeMillis();

        ThreadContext.put("TRX_ID", trxId);
        responseWrapper.setHeader("trxId", trxId);

        try {
            log.info("Incoming request : Target [{} {}], Params [{}]",
                    request.getMethod(),
                    request.getRequestURI(),
                    flattenParamMap(request.getParameterMap())
            );

            filterChain.doFilter(requestWrapper, responseWrapper);
        } catch (Exception ex) {
            log.error("Unhandled exception", ex);
            throw ex;
        } finally {
            long duration = System.currentTimeMillis() - startTime;

            logRequestBody(requestWrapper);
            logResponseBody(responseWrapper);

            log.info("Request completed in {} ms", duration);

            responseWrapper.copyBodyToResponse();
            ThreadContext.remove("TRX_ID");
        }
    }

    private void logRequestBody(ContentCachingRequestWrapper request) {
        byte[] buf = request.getContentAsByteArray();
        if (buf.length > 0) {
            String body = new String(buf, StandardCharsets.UTF_8);
            try {
                String jsonbody = maskingRequestJson(body);

                log.info("[Request Body] : {}", body.isBlank() ? "-" : jsonbody);
            } catch (Exception e){
                log.info("[Request Body] : {}", body.isBlank() ? "-" : body);
            }
        }
    }

    private void logResponseBody(ContentCachingResponseWrapper response) {
        byte[] buf = response.getContentAsByteArray();
        if (buf.length > 0) {
            String contentType = response.getContentType();

            if (contentType != null && contentType.contains("application/octet-stream")) {
                log.info("[Response] : -");
                return;
            }

            String body = new String(buf, StandardCharsets.UTF_8);
            String output;
            if(body.length()>1000)
                output = body.substring(0,1000)+"--------";
            else
                output = body.isBlank() ? "-" : body;

            log.info("[Response] : {}", output);
        }
    }

    private String flattenParamMap(Map<String,String[]> params){
        StringBuilder build= new StringBuilder();
        if (params.isEmpty())
            return "";
        else{
            int counter=0;
            for (var m : params.entrySet()){
                build.append(m.getKey()).append("->");
                build.append(m.getValue()[0]);

                if (counter<(params.size()-1)){
                    build.append(", ");
                }

                counter++;
            }
        }
        return build.toString();
    }

    protected void maskNode(JsonNode node) {
        if (node.isObject()) {
            ObjectNode objectNode = (ObjectNode) node;
            Iterator<Map.Entry<String, JsonNode>> fields = objectNode.fields();

            while (fields.hasNext()) {
                Map.Entry<String, JsonNode> entry = fields.next();
                String fieldName = entry.getKey();

                if (fieldName.toLowerCase().contains("password")) {
                    objectNode.put(fieldName, "*************");
                } else {
                    maskNode(entry.getValue());
                }
            }
        } else if (node.isArray()) {
            for (JsonNode child : node) {
                maskNode(child);
            }
        }
    }

    private String maskingRequestJson(String jsonBody) {
        ObjectMapper mapper = new ObjectMapper();
        try {
            JsonNode node = mapper.readTree(jsonBody);
            maskNode(node);
            return mapper.writeValueAsString(node);
        } catch (Exception e){
            return jsonBody;
        }
    }
}
