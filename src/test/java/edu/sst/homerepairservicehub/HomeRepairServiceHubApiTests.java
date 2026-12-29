package edu.sst.homerepairservicehub;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import edu.sst.homerepairservicehub.exception.GlobalExceptionHandler;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:homerepairlab3;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
@AutoConfigureMockMvc
class HomeRepairServiceHubApiTests {
    @Autowired private MockMvc mvc;
    @Autowired private ObjectMapper objectMapper;
    @Autowired private edu.sst.homerepairservicehub.repository.RepairRequestRepository repairRepository;
    @Autowired private edu.sst.homerepairservicehub.repository.CustomerProfileRepository profileRepository;
    @Autowired private GlobalExceptionHandler exceptionHandler;

    @BeforeEach
    void clearDatabase() {
        repairRepository.deleteAll();
        profileRepository.deleteAll();
    }

    @Test
    void paginatesAllCollectionsAndReturnsCorrectPageMetadata() throws Exception {
        long firstOwner = createProfile("Sam Patel", "sam@example.test", "North district customer", "north-district");
        long secondOwner = createProfile("Mia Shah", "mia@example.test", "Central district customer", "north-district");
        createListing(firstOwner, "Leaking kitchen tap", "Tap leaks at the base", "plumbing");
        createListing(firstOwner, "Loose cabinet hinge", "Cabinet door is loose", "carpentry");
        createListing(secondOwner, "Bathroom pipe leak", "Pipe leaks below the sink", "plumbing");

        mvc.perform(get("/api/profiles").param("page", "0").param("size", "1"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.content.length()").value(1))
                .andExpect(jsonPath("$.page").value(0)).andExpect(jsonPath("$.size").value(1))
                .andExpect(jsonPath("$.totalElements").value(2)).andExpect(jsonPath("$.totalPages").value(2))
                .andExpect(jsonPath("$.first").value(true)).andExpect(jsonPath("$.last").value(false));
        mvc.perform(get("/api/profiles").param("page", "9").param("size", "1"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.content.length()").value(0))
                .andExpect(jsonPath("$.totalElements").value(2)).andExpect(jsonPath("$.first").value(false))
                .andExpect(jsonPath("$.last").value(true));
        mvc.perform(get("/api/profiles/search").param("tag", "NORTH-DISTRICT").param("size", "1"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.content.length()").value(1))
                .andExpect(jsonPath("$.totalElements").value(2)).andExpect(jsonPath("$.totalPages").value(2));
        mvc.perform(get("/api/profiles/search").param("tag", "not-present"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.content.length()").value(0))
                .andExpect(jsonPath("$.totalElements").value(0)).andExpect(jsonPath("$.totalPages").value(0))
                .andExpect(jsonPath("$.first").value(true)).andExpect(jsonPath("$.last").value(true));
        mvc.perform(get("/api/profiles/search")).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.tag").exists());

        mvc.perform(get("/api/listings").param("size", "2"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.content.length()").value(2))
                .andExpect(jsonPath("$.totalElements").value(3)).andExpect(jsonPath("$.totalPages").value(2));
        mvc.perform(get("/api/listings/search").param("tag", "PLUMBING").param("size", "1"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.content.length()").value(1))
                .andExpect(jsonPath("$.totalElements").value(2)).andExpect(jsonPath("$.totalPages").value(2));
        mvc.perform(get("/api/listings/by-owner/" + firstOwner).param("size", "1"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.content.length()").value(1))
                .andExpect(jsonPath("$.totalElements").value(2)).andExpect(jsonPath("$.totalPages").value(2));
    }

    @Test
    void rejectsInvalidWritesAndParametersWithoutChangingExistingData() throws Exception {
        long profileId = createProfile("Sam Patel", "sam@example.test", "North district customer", "north-district");
        long listingId = createListing(profileId, "Leaking kitchen tap", "Kitchen tap leaks at the base", "plumbing");
        String original = mvc.perform(get("/api/profiles/" + profileId)).andReturn().getResponse().getContentAsString();
        String originalListing = mvc.perform(get("/api/listings/" + listingId)).andReturn().getResponse().getContentAsString();

        mvc.perform(post("/api/profiles").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"S\",\"email\":\"bad\",\"description\":\"tiny\",\"areaTags\":[\" \"]}"))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.errors.name").exists());
        mvc.perform(put("/api/profiles/" + profileId).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"S\",\"email\":\"sam@example.test\",\"description\":\"valid description\",\"areaTags\":[]}"))
                .andExpect(status().isBadRequest());
        mvc.perform(patch("/api/profiles/" + profileId).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":null}"))
                .andExpect(status().isBadRequest());
        mvc.perform(patch("/api/profiles/" + profileId).contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isOk());
        mvc.perform(post("/api/listings").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"L\",\"description\":\"tiny\",\"repairCategoryTags\":[],\"ownerId\":1}"))
                .andExpect(status().isBadRequest());
        mvc.perform(put("/api/listings/" + listingId).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"L\",\"description\":\"valid description\",\"repairCategoryTags\":[],\"ownerId\":1}"))
                .andExpect(status().isBadRequest());
        mvc.perform(patch("/api/listings/" + listingId).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"description\":null}"))
                .andExpect(status().isBadRequest());
        String after = mvc.perform(get("/api/profiles/" + profileId)).andReturn().getResponse().getContentAsString();
        assertThat(after).isEqualTo(original);
        String listingAfter = mvc.perform(get("/api/listings/" + listingId)).andReturn().getResponse().getContentAsString();
        assertThat(listingAfter).isEqualTo(originalListing);

        mvc.perform(post("/api/profiles").contentType(MediaType.APPLICATION_JSON)
                        .content(profileJson("Different Name", "SAM@EXAMPLE.TEST", "Another valid description", "central")))
                .andExpect(status().isConflict()).andExpect(jsonPath("$.errors").isMap());
        mvc.perform(get("/api/profiles/-1")).andExpect(status().isBadRequest());
        mvc.perform(get("/api/profiles").param("page", "-1")).andExpect(status().isBadRequest());
        mvc.perform(get("/api/listings").param("size", "101")).andExpect(status().isBadRequest());
        mvc.perform(get("/api/profiles").param("size", "not-a-number")).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.size").exists());
        mvc.perform(get("/api/profiles/search").param("tag", "  ")).andExpect(status().isBadRequest());
        mvc.perform(post("/api/profiles").contentType(MediaType.APPLICATION_JSON).content("{broken"))
                .andExpect(status().isBadRequest());
        mvc.perform(post("/api/profiles").contentType(MediaType.APPLICATION_XML).content("<profile/>"))
                .andExpect(status().isUnsupportedMediaType());
        mvc.perform(delete("/api/profiles")).andExpect(status().isMethodNotAllowed());
    }

    @Test
    void returnsTypedNotFoundResponsesAndHandlesUnexpectedErrorsSafely() throws Exception {
        mvc.perform(get("/api/profiles/99999")).andExpect(status().isNotFound())
                .andExpect(jsonPath("$.errors").isMap());
        mvc.perform(get("/api/listings/99999")).andExpect(status().isNotFound());
        mvc.perform(get("/api/listings/by-owner/99999")).andExpect(status().isNotFound());

        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setRequestURI("/api/test-failure");
        var response = exceptionHandler.catchAll(new IllegalStateException("internal secret"), request);
        assertThat(response.getStatusCode().value()).isEqualTo(500);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().message()).isEqualTo("Internal server error");
        assertThat(response.getBody().errors()).isEmpty();
    }

    private long createProfile(String name, String email, String description, String areaTag) throws Exception {
        String body = profileJson(name, email, description, areaTag);
        String response = mvc.perform(post("/api/profiles").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        JsonNode json = objectMapper.readTree(response);
        return json.get("id").asLong();
    }

    private long createListing(long ownerId, String title, String description, String tag) throws Exception {
        String body = "{\"title\":\"%s\",\"description\":\"%s\",\"repairCategoryTags\":[\"%s\"],\"ownerId\":%d}"
                .formatted(title, description, tag, ownerId);
        String response = mvc.perform(post("/api/listings").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        return objectMapper.readTree(response).get("id").asLong();
    }

    private String profileJson(String name, String email, String description, String areaTag) {
        return "{\"name\":\"%s\",\"email\":\"%s\",\"description\":\"%s\",\"areaTags\":[\"%s\"]}"
                .formatted(name, email, description, areaTag);
    }
}
