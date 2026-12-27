package com.zyndex.auth;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping;
import java.net.URI;
import java.util.List;
import java.util.Set;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.request;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** Verify every servlet controller mapping is protected from direct service access. */
class GatewayPerimeterMappingTest {
    @Test void everyMappedApiRejectsMissingOrForgedGatewayCredential() throws Exception {
        List<Class<?>> types = List.of(AuthController.class, UserController.class, OtpController.class, LogController.class);
        Object[] controllers = new Object[types.size()];
        for (int i = 0; i < types.size(); i++) {
            var constructor = types.get(i).getDeclaredConstructors()[0];
            constructor.setAccessible(true);
            var parameters = constructor.getParameterTypes();
            Object[] dependencies = new Object[parameters.length];
            for (int j = 0; j < parameters.length; j++) dependencies[j] = mock(parameters[j]);
            controllers[i] = constructor.newInstance(dependencies);
        }
        MockMvc mvc = MockMvcBuilders.standaloneSetup(controllers)
                .addFilters(new GatewaySecretFilter()).build();
        var mapping = mvc.getDispatcherServlet().getWebApplicationContext()
                .getBean(RequestMappingHandlerMapping.class);
        int checked = 0;
        for (var entry : mapping.getHandlerMethods().entrySet()) {
            if (!types.contains(entry.getValue().getBeanType())) continue;
            for (String pattern : entry.getKey().getPatternValues()) {
                String path = pattern.replaceAll("\\{[^}]+}", "1").replace("**", "fixture").replace("*", "fixture");
                if (!path.startsWith("/api/") || path.equals("/api/health")) continue;
                Set<RequestMethod> methods = entry.getKey().getMethodsCondition().getMethods();
                if (methods.isEmpty()) methods = Set.of(RequestMethod.GET, RequestMethod.POST);
                for (RequestMethod method : methods) {
                    var verb = HttpMethod.valueOf(method.name());
                    mvc.perform(request(verb, URI.create(path)).header("X-User-Id", "1").header("X-User-Role", "admin")
                            .header("X-Internal-Service", "forged"))
                            .andExpect(status().isForbidden())
                            .andExpect(content().string(org.hamcrest.Matchers.containsString("Direct access bypass attempt rejected")));
                    mvc.perform(request(verb, URI.create(path)).header("X-User-Id", "1").header("X-User-Role", "admin")
                            .header("X-Gateway-Secret", "not-a-valid-service-credential"))
                            .andExpect(status().isForbidden());
                    checked++;
                }
            }
        }
        assertTrue(checked > 0, "No endpoint mappings exercised");
        System.out.println("Direct service perimeter method/path mappings checked: " + checked);
    }
}
