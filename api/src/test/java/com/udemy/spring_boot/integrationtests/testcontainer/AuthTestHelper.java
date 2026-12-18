package com.udemy.spring_boot.integrationtests.testcontainer;

import com.udemy.spring_boot.config.TestConfigs;
import com.udemy.spring_boot.integrationtests.dto.AccountCredentialsDTO;
import com.udemy.spring_boot.integrationtests.dto.TokenDTO;
import org.springframework.http.MediaType;

import static io.restassured.RestAssured.given;

public class AuthTestHelper {

    private AuthTestHelper() {} // impede que a classe seja instanciada

    public static TokenDTO authenticate() {
        AccountCredentialsDTO credentialsDTO = new AccountCredentialsDTO("leandro", "admin123");

        return given()
                .basePath("/auth/signin")
                .port(TestConfigs.SERVER_PORT)
                .contentType(MediaType.APPLICATION_JSON_VALUE)
                .body(credentialsDTO)
                .when()
                .post()
                .then()
                .statusCode(200)
                .extract()
                .body()
                .as(TokenDTO.class);
    }
}
