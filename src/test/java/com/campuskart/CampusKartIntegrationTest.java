package com.campuskart;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class CampusKartIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private String registerAndGetToken(String email, String studentId, String fullName) throws Exception {
        String body = """
            {
              "fullName": "%s",
              "email": "%s",
              "studentId": "%s",
              "collegeName": "NIT Campus",
              "phoneNumber": "9876543210",
              "password": "password123"
            }
            """.formatted(fullName, email, studentId);

        MvcResult res = mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.token").isNotEmpty())
            .andExpect(jsonPath("$.student.password").doesNotExist())
            .andReturn();

        JsonNode json = objectMapper.readTree(res.getResponse().getContentAsString());
        return json.get("token").asText();
    }

    @Test
    void authRegisterDuplicateLoginAndLogoutFlow() throws Exception {
        String token = registerAndGetToken("riya.verma@campus.edu.in", "CK2026501", "Riya Verma");

        // Duplicate email must fail with 409
        String dupBody = """
            {
              "fullName": "Riya Duplicate",
              "email": "riya.verma@campus.edu.in",
              "studentId": "CK2026502",
              "collegeName": "NIT Campus",
              "phoneNumber": "9876543210",
              "password": "password123"
            }
            """;
        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(dupBody))
            .andExpect(status().isConflict());

        // Profile accessible with valid token
        mockMvc.perform(get("/api/users/profile")
                .header("Authorization", "Bearer " + token))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.email").value("riya.verma@campus.edu.in"))
            .andExpect(jsonPath("$.password").doesNotExist());

        // Logout revokes token
        mockMvc.perform(post("/api/auth/logout")
                .header("Authorization", "Bearer " + token))
            .andExpect(status().isOk());

        mockMvc.perform(get("/api/users/profile")
                .header("Authorization", "Bearer " + token))
            .andExpect(status().isUnauthorized());

        // Login succeeds again with valid credentials
        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"identifier\":\"riya.verma@campus.edu.in\",\"password\":\"password123\"}"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.token").isNotEmpty());
    }

    @Test
    void productOptionalImageAndValidationAndSearchFlow() throws Exception {
        String sellerToken = registerAndGetToken("seller1@campus.edu.in", "CK2026601", "Seller One");
        String otherToken = registerAndGetToken("other1@campus.edu.in", "CK2026602", "Other Student");

        // Unauthenticated create must fail with 401
        mockMvc.perform(multipart("/api/products")
                .param("title", "Unauth Book")
                .param("category", "Books")
                .param("description", "Clean textbook with all chapters intact.")
                .param("price", "150")
                .param("condition", "Good"))
            .andExpect(status().isUnauthorized());

        // 1. Create product WITHOUT image -> 201 Created, imageUrl is null
        MvcResult noImgRes = mockMvc.perform(multipart("/api/products")
                .header("Authorization", "Bearer " + sellerToken)
                .param("title", "Thermodynamics Textbook")
                .param("category", "Books")
                .param("description", "Clean engineering thermodynamics book used for one semester.")
                .param("price", "190")
                .param("condition", "Like New"))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.imageUrl").value(nullValue()))
            .andExpect(jsonPath("$.availabilityStatus").value("AVAILABLE"))
            .andReturn();

        long noImgId = objectMapper.readTree(noImgRes.getResponse().getContentAsString()).get("id").asLong();

        // 2. Create product WITH valid PNG image -> 201 Created, imageUrl starts with /uploads/products/
        byte[] validPng = new byte[]{(byte) 0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A, 0x00, 0x00};
        MockMultipartFile pngFile = new MockMultipartFile("image", "calc.png", "image/png", validPng);

        mockMvc.perform(multipart("/api/products")
                .file(pngFile)
                .header("Authorization", "Bearer " + sellerToken)
                .param("title", "Casio Scientific Calculator")
                .param("category", "Calculators")
                .param("description", "Mint condition exam-approved scientific calculator.")
                .param("price", "420")
                .param("condition", "Mint"))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.imageUrl", startsWith("/uploads/products/")))
            .andExpect(jsonPath("$.imageUrl", endsWith(".png")));

        // 3. Reject executable file upload
        MockMultipartFile exeFile = new MockMultipartFile("image", "virus.exe", "application/octet-stream", "MZtest".getBytes());
        mockMvc.perform(multipart("/api/products")
                .file(exeFile)
                .header("Authorization", "Bearer " + sellerToken)
                .param("title", "Bad Upload Item")
                .param("category", "Others")
                .param("description", "Should fail because exe files are blocked.")
                .param("price", "100")
                .param("condition", "Good"))
            .andExpect(status().isBadRequest());

        // 4. Reject spoofed .jpg with non-JPEG magic bytes
        MockMultipartFile fakeJpg = new MockMultipartFile("image", "spoof.jpg", "image/jpeg", "not-a-jpeg".getBytes());
        mockMvc.perform(multipart("/api/products")
                .file(fakeJpg)
                .header("Authorization", "Bearer " + sellerToken)
                .param("title", "Spoof Upload Item")
                .param("category", "Others")
                .param("description", "Should fail because magic bytes are not JPEG.")
                .param("price", "100")
                .param("condition", "Good"))
            .andExpect(status().isBadRequest());

        // 5. Search & filters
        mockMvc.perform(get("/api/products/search")
                .param("q", "Thermodynamics")
                .param("category", "Books")
                .param("minPrice", "100")
                .param("maxPrice", "300")
                .param("availableOnly", "true"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$", hasSize(1)))
            .andExpect(jsonPath("$[0].title").value("Thermodynamics Textbook"));

        // 6. Non-owner cannot edit or delete
        mockMvc.perform(delete("/api/products/" + noImgId)
                .header("Authorization", "Bearer " + otherToken))
            .andExpect(status().isForbidden());

        // 7. Owner can mark sold and delete
        mockMvc.perform(put("/api/products/" + noImgId)
                .header("Authorization", "Bearer " + sellerToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                      "title": "Thermodynamics Textbook",
                      "category": "Books",
                      "description": "Clean engineering thermodynamics book used for one semester.",
                      "price": 175,
                      "condition": "Like New",
                      "availabilityStatus": "SOLD"
                    }
                    """))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.availabilityStatus").value("SOLD"));

        mockMvc.perform(delete("/api/products/" + noImgId)
                .header("Authorization", "Bearer " + sellerToken))
            .andExpect(status().isOk());
    }

    @Test
    void buyingRequestOwnershipAndDuplicateGuards() throws Exception {
        String sellerToken = registerAndGetToken("seller2@campus.edu.in", "CK2026701", "Seller Two");
        String buyerToken = registerAndGetToken("buyer2@campus.edu.in", "CK2026702", "Buyer Two");

        MvcResult prodRes = mockMvc.perform(post("/api/products")
                .header("Authorization", "Bearer " + sellerToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                      "title": "Discrete Math Book",
                      "category": "Books",
                      "description": "Clean textbook for semester 3 CS students.",
                      "price": 160,
                      "condition": "Good"
                    }
                    """))
            .andExpect(status().isCreated())
            .andReturn();

        long productId = objectMapper.readTree(prodRes.getResponse().getContentAsString()).get("id").asLong();

        // Seller cannot request their own product
        mockMvc.perform(post("/api/requests")
                .header("Authorization", "Bearer " + sellerToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"productId\":" + productId + ",\"message\":\"Own test\"}"))
            .andExpect(status().isBadRequest());

        // Buyer sends request
        MvcResult reqRes = mockMvc.perform(post("/api/requests")
                .header("Authorization", "Bearer " + buyerToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"productId\":" + productId + ",\"message\":\"Can we meet at library?\",\"meetupSpot\":\"Library\"}"))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.requestStatus").value("PENDING"))
            .andReturn();

        long reqId = objectMapper.readTree(reqRes.getResponse().getContentAsString()).get("id").asLong();

        // Duplicate active request prevented
        mockMvc.perform(post("/api/requests")
                .header("Authorization", "Bearer " + buyerToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"productId\":" + productId + ",\"message\":\"Duplicate\"}"))
            .andExpect(status().isConflict());

        // Buyer cannot accept their own sent request
        mockMvc.perform(put("/api/requests/" + reqId + "/accept")
                .header("Authorization", "Bearer " + buyerToken))
            .andExpect(status().isForbidden());

        // Seller accepts request
        mockMvc.perform(put("/api/requests/" + reqId + "/accept")
                .header("Authorization", "Bearer " + sellerToken))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.requestStatus").value("ACCEPTED"));
    }
}
