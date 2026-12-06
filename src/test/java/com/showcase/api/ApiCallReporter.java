package com.showcase.api;

import static io.qameta.allure.AttachmentOptions.withFileExtension;

import io.qameta.allure.Allure;
import io.restassured.filter.Filter;
import io.restassured.filter.FilterContext;
import io.restassured.http.Cookie;
import io.restassured.http.Header;
import io.restassured.response.Response;
import io.restassured.specification.FilterableRequestSpecification;
import io.restassured.specification.FilterableResponseSpecification;
import java.util.Set;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * WHY THIS EXISTS: when an API test fails, the first question is "what exactly
 * did we send?". Every call is logged and attached to Allure as a curl command
 * that a developer can paste into a terminal to reproduce it - plus the response
 * status, headers and body (the body as pretty JSON when it is JSON).
 *
 * Tokens and passwords are masked: the report is shared, secrets are not.
 */
public class ApiCallReporter implements Filter {

    private static final Logger log = LoggerFactory.getLogger(ApiCallReporter.class);
    private static final Set<String> SENSITIVE_HEADERS = Set.of("authorization", "cookie", "set-cookie");
    private static final String MASK = "*****";

    @Override
    public Response filter(
            FilterableRequestSpecification request,
            FilterableResponseSpecification responseSpec,
            FilterContext context) {
        String curl = toCurl(request);
        log.info("API call:\n{}", curl);

        long start = System.nanoTime();
        Response response = context.next(request, responseSpec);
        long millis = (System.nanoTime() - start) / 1_000_000;

        log.info("{} {} -> {} in {} ms", request.getMethod(), request.getURI(), response.statusCode(), millis);
        String title = request.getMethod() + " " + request.getUserDefinedPath();
        Allure.attachment("Request (curl): " + title, "text/plain", curl, withFileExtension("txt"));
        Allure.attachment(
                "Response " + response.statusCode() + " (" + millis + " ms): " + title,
                "text/plain",
                statusAndHeaders(response),
                withFileExtension("txt"));
        attachBody(response);
        return response;
    }

    /** The body as its own attachment, typed as JSON when it is JSON, so Allure shows it pretty-printed. */
    private void attachBody(Response response) {
        String body = maskToken(response.getBody().asString());
        if (body.isBlank()) {
            return;
        }
        String contentType = response.getContentType() == null ? "" : response.getContentType();
        boolean json = contentType.contains("json");
        Allure.attachment(
                "Response body",
                json ? "application/json" : "text/plain",
                json ? response.getBody().asPrettyString().transform(ApiCallReporter::maskToken) : body,
                withFileExtension(json ? "json" : "txt"));
    }

    private String toCurl(FilterableRequestSpecification request) {
        StringBuilder curl = new StringBuilder("curl -X ")
                .append(request.getMethod())
                .append(" '")
                .append(request.getURI())
                .append('\'');
        for (Header header : request.getHeaders()) {
            curl.append(" \\\n  -H '")
                    .append(header.getName())
                    .append(": ")
                    .append(safeValue(header))
                    .append('\'');
        }
        if (!request.getCookies().asList().isEmpty()) {
            String cookies = request.getCookies().asList().stream()
                    .map(Cookie::getName)
                    .map(name -> name + "=" + MASK)
                    .collect(Collectors.joining("; "));
            curl.append(" \\\n  -b '").append(cookies).append('\'');
        }
        Object body = request.getBody();
        if (body != null) {
            curl.append(" \\\n  -d '")
                    .append(maskPassword(body.toString()).replace("'", "'\\''"))
                    .append('\'');
        }
        return curl.toString();
    }

    private String statusAndHeaders(Response response) {
        String headers = response.getHeaders().asList().stream()
                .map(header -> header.getName() + ": " + safeValue(header))
                .collect(Collectors.joining("\n"));
        return response.getStatusLine() + "\n" + headers;
    }

    private String safeValue(Header header) {
        return SENSITIVE_HEADERS.contains(header.getName().toLowerCase()) ? MASK : header.getValue();
    }

    private static String maskPassword(String json) {
        return json.replaceAll("(\"password\"\\s*:\\s*\")[^\"]*\"", "$1" + MASK + "\"");
    }

    private static String maskToken(String json) {
        return json.replaceAll("(\"token\"\\s*:\\s*\")[^\"]*\"", "$1" + MASK + "\"");
    }
}
